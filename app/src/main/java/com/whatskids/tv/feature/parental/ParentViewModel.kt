package com.whatskids.tv.feature.parental

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.whatskids.tv.core.common.Logger
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.AccountProblem
import com.whatskids.tv.domain.model.AccountResult
import com.whatskids.tv.domain.model.CatalogCard
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.model.ChildProfile
import com.whatskids.tv.domain.model.ChildSettings
import com.whatskids.tv.domain.model.DailyUsage
import com.whatskids.tv.domain.model.LearningLanguage
import com.whatskids.tv.domain.model.ParentAccount
import com.whatskids.tv.domain.model.SyncStatus
import com.whatskids.tv.domain.repository.AccountRepository
import com.whatskids.tv.domain.repository.AppSettings
import com.whatskids.tv.domain.repository.ChildSettingsRepository
import com.whatskids.tv.domain.repository.HabitRepository
import com.whatskids.tv.domain.repository.ProfileRepository
import com.whatskids.tv.domain.repository.UsageRepository
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.feature.common.stateInViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val REPORT_DAYS = 7

enum class ParentPage { TIME, LEARNING, HISTORY, CONTENT, PROFILE, LANGUAGE, OFFLINE, ACCOUNT, PIN }

enum class AccountForm { SIGN_IN, REGISTER, RESET_PASSWORD, DELETE_ACCOUNT }

/** Layar penuh di atas menu Parent Mode. */
sealed interface ParentOverlay {
    data object AddChild : ParentOverlay
    data class EditChild(val child: ChildProfile) : ParentOverlay
    data class ConfirmDeleteChild(val child: ChildProfile) : ParentOverlay
    data object ConfirmSignOut : ParentOverlay
    data object Privacy : ParentOverlay
    data class Account(
        val form: AccountForm,
        val isBusy: Boolean = false,
        val problem: AccountProblem? = null,
    ) : ParentOverlay
}

enum class ParentNotice { SAVE_FAILED, RESET_EMAIL_SENT, ACCOUNT_DELETED }

/** Data satu anak yang sedang dilihat orang tua. [days] selalu berisi 7 hari, dari yang terlama. */
data class ChildReport(
    val child: ChildProfile,
    val settings: ChildSettings,
    val days: List<DailyUsage>,
    val activities: List<CatalogCard>,
    val videos: List<CatalogCard>,
    val habitsThisWeek: Int,
)

data class ParentUiState(
    val children: List<ChildProfile> = emptyList(),
    val report: ChildReport? = null,
    val page: ParentPage = ParentPage.TIME,
    val overlay: ParentOverlay? = null,
    val notice: ParentNotice? = null,
)

class ParentSources(
    val profiles: ProfileRepository,
    val settings: ChildSettingsRepository,
    val usage: UsageRepository,
    val habits: HabitRepository,
    val catalog: ObserveCatalogRowsUseCase,
    val account: AccountRepository,
    val app: AppSettings,
)

/** Hanya dibuat setelah PIN benar, karena seluruh layarnya berada di dalam ParentGate. */
class ParentViewModel(
    private val sources: ParentSources,
    private val logger: Logger,
    private val requestSync: () -> Unit,
    val syncStatus: StateFlow<SyncStatus>?,
    initialChildId: Long,
) : ViewModel() {

    private val selectedId = MutableStateFlow(initialChildId)
    private val local = MutableStateFlow(ParentUiState())

    val account: StateFlow<ParentAccount?> = sources.account.account
    val isAccountAvailable: Boolean = sources.account.isAvailable
    val interfaceLanguage: StateFlow<LearningLanguage> = sources.app.interfaceLanguage
    val mayDownloadVideos: StateFlow<Boolean> = sources.app.mayDownloadVideos

    @OptIn(ExperimentalCoroutinesApi::class)
    private val reports: Flow<Pair<List<ChildProfile>, ChildReport?>> =
        combine(sources.profiles.observeProfiles(), selectedId) { children, id ->
            children to (children.find { it.id == id } ?: children.firstOrNull())
        }.flatMapLatest { (children, child) ->
            if (child == null) flowOf(children to null) else combineReport(children, child)
        }.catch { cause ->
            logger.error("Gagal memuat laporan", cause)
            local.update { it.copy(notice = ParentNotice.SAVE_FAILED) }
        }

    val uiState: StateFlow<ParentUiState?> = combine(reports, local) { (children, report), state ->
        state.copy(children = children, report = report)
    }.stateInViewModel(this, null)

    private val _languageChanged = MutableStateFlow(false)

    /** True setelah bahasa antarmuka diganti dan layar perlu dimuat ulang. */
    val languageChanged: StateFlow<Boolean> = _languageChanged.asStateFlow()

    fun onPage(page: ParentPage) = local.update { it.copy(page = page, notice = null) }

    fun onChild(id: Long) {
        selectedId.value = id
    }

    fun onOverlay(overlay: ParentOverlay) = local.update { it.copy(overlay = overlay, notice = null) }

    fun onCloseOverlay() = local.update {
        if ((it.overlay as? ParentOverlay.Account)?.isBusy == true) it else it.copy(overlay = null)
    }

    fun onProfileSaved(id: Long) {
        selectedId.value = id
        local.update { it.copy(overlay = null) }
        requestSync()
    }

    fun onDailyLimit(minutes: Int?) = save { sources.settings.setDailyLimit(it, minutes) }

    fun onExtraTime() = save { sources.usage.addBonus(it, ChildSettings.EXTRA_MINUTES * 60) }

    /** Paling sedikit satu bagian harus tetap terbuka. */
    fun onToggleSection(section: CatalogId) {
        val hidden = uiState.value?.report?.settings?.hiddenSections ?: return
        val changed = if (section in hidden) hidden - section else hidden + section
        val sections = CatalogId.entries.filter { it.kind == CatalogKind.SECTION }
        if (changed.containsAll(sections)) return
        save { sources.settings.setHiddenSections(it, changed) }
    }

    fun onDeleteChild(child: ChildProfile) {
        local.update { it.copy(overlay = null) }
        viewModelScope.launch {
            attempt { sources.profiles.deleteProfile(child.id) }
            requestSync()
        }
    }

    fun onInterfaceLanguage(language: LearningLanguage) {
        if (language == interfaceLanguage.value) return
        sources.app.setInterfaceLanguage(language)
        _languageChanged.value = true
    }

    fun onLanguageApplied() {
        _languageChanged.value = false
    }

    fun onToggleDownloads() {
        sources.app.setMayDownloadVideos(!mayDownloadVideos.value)
        requestSync()
    }

    fun onSignOut() {
        sources.account.signOut()
        local.update { it.copy(overlay = null) }
    }

    fun onSubmitAccount(email: String, password: String) {
        val overlay = local.value.overlay as? ParentOverlay.Account ?: return
        if (overlay.isBusy) return
        local.update { it.copy(overlay = overlay.copy(isBusy = true, problem = null)) }
        viewModelScope.launch {
            val result = when (overlay.form) {
                AccountForm.SIGN_IN -> sources.account.signIn(email, password)
                AccountForm.REGISTER -> sources.account.register(email, password)
                AccountForm.RESET_PASSWORD -> sources.account.sendPasswordReset(email)
                AccountForm.DELETE_ACCOUNT -> sources.account.deleteAccount(password)
            }
            local.update { state ->
                when (result) {
                    AccountResult.Success -> state.copy(overlay = null, notice = overlay.form.doneNotice())
                    is AccountResult.Failed ->
                        state.copy(overlay = overlay.copy(isBusy = false, problem = result.problem))
                }
            }
        }
    }

    private fun AccountForm.doneNotice(): ParentNotice? = when (this) {
        AccountForm.SIGN_IN, AccountForm.REGISTER -> null
        AccountForm.RESET_PASSWORD -> ParentNotice.RESET_EMAIL_SENT
        AccountForm.DELETE_ACCOUNT -> ParentNotice.ACCOUNT_DELETED
    }

    private fun combineReport(
        children: List<ChildProfile>,
        child: ChildProfile,
    ): Flow<Pair<List<ChildProfile>, ChildReport?>> = combine(
        sources.settings.observeSettings(child.id),
        sources.usage.observeUsage(child.id),
        sources.catalog.history(child),
        sources.habits.observeChecks(child.id),
    ) { settings, usage, history, habits ->
        val today = sources.usage.today()
        val firstDay = today - REPORT_DAYS + 1
        val (videos, activities) = history.partition { it.item.id.kind == CatalogKind.VIDEO }
        children to ChildReport(
            child = child,
            settings = settings,
            days = (firstDay..today).map { day -> usage.find { it.epochDay == day } ?: DailyUsage(day, 0) },
            activities = activities,
            videos = videos,
            habitsThisWeek = habits.count { it.epochDay in firstDay..today },
        )
    }

    private fun save(block: suspend (profileId: Long) -> Unit) {
        val id = uiState.value?.report?.child?.id ?: return
        viewModelScope.launch { attempt { block(id) } }
    }

    private suspend fun attempt(block: suspend () -> Unit) {
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (cause: Exception) {
            logger.error("Gagal menyimpan pengaturan", cause)
            local.update { it.copy(notice = ParentNotice.SAVE_FAILED) }
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            catalog: ObserveCatalogRowsUseCase,
            initialChildId: Long,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ParentViewModel(
                    sources = ParentSources(
                        profiles = container.profileRepository,
                        settings = container.childSettingsRepository,
                        usage = container.usageRepository,
                        habits = container.habitRepository,
                        catalog = catalog,
                        account = container.accountRepository,
                        app = container.appSettings,
                    ),
                    logger = container.logger,
                    requestSync = { container.sync?.request() },
                    syncStatus = container.sync?.status,
                    initialChildId = initialChildId,
                )
            }
        }
    }
}
