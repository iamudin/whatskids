package com.whatskids.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.model.CatalogKind
import com.whatskids.tv.domain.usecase.CatalogSources
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.domain.usecase.ObserveTimeLeftUseCase
import com.whatskids.tv.feature.activities.MoveScreen
import com.whatskids.tv.feature.activities.MoveViewModel
import com.whatskids.tv.feature.browse.BrowseScreen
import com.whatskids.tv.feature.browse.BrowseViewModel
import com.whatskids.tv.feature.cinema.VideoScreen
import com.whatskids.tv.feature.cinema.VideoViewModel
import com.whatskids.tv.feature.creative.ArtworkScreen
import com.whatskids.tv.feature.creative.ArtworkSource
import com.whatskids.tv.feature.creative.ArtworkViewModel
import com.whatskids.tv.feature.creative.GalleryScreen
import com.whatskids.tv.feature.creative.GalleryViewModel
import com.whatskids.tv.feature.games.GameScreen
import com.whatskids.tv.feature.games.GameViewModel
import com.whatskids.tv.feature.home.HomeActions
import com.whatskids.tv.feature.home.HomeScreen
import com.whatskids.tv.feature.home.HomeViewModel
import com.whatskids.tv.feature.lesson.LessonScreen
import com.whatskids.tv.feature.lesson.LessonViewModel
import com.whatskids.tv.feature.parental.ParentGate
import com.whatskids.tv.feature.parental.ParentScreen
import com.whatskids.tv.feature.parental.ParentViewModel
import com.whatskids.tv.feature.parental.PinViewModel
import com.whatskids.tv.feature.parental.ProfileFormSource
import com.whatskids.tv.feature.profile.AddProfileScreen
import com.whatskids.tv.feature.profile.AddProfileViewModel
import com.whatskids.tv.feature.profile.ProfilesScreen
import com.whatskids.tv.feature.profile.ProfilesViewModel
import com.whatskids.tv.feature.screentime.ScreenTimeHost
import com.whatskids.tv.feature.screentime.ScreenTimeMonitor
import com.whatskids.tv.feature.screentime.TimeUpScreen
import com.whatskids.tv.feature.screentime.TimeUpViewModel
import com.whatskids.tv.feature.splash.SplashScreen
import com.whatskids.tv.feature.splash.SplashViewModel
import com.whatskids.tv.feature.stories.StoryScreen
import com.whatskids.tv.feature.stories.StoryViewModel
import com.whatskids.tv.feature.welcome.WelcomeScreen

@Composable
fun WhatsKidsNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val entry by navController.currentBackStackEntryAsState()
    val timeLeft = remember(container) {
        ObserveTimeLeftUseCase(container.childSettingsRepository, container.usageRepository)
    }
    ScreenTimeHost(
        profileId = entry?.playingProfileId(),
        monitor = remember(container) { ScreenTimeMonitor(container.usageRepository, timeLeft, container.logger) },
        // Menutup semua layar anak itu; posisi terakhir tersimpan oleh setiap layar.
        onTimeUp = { id -> navController.navigate(TimeUpRoute(id)) { popUpTo<ProfilesRoute>() } },
    ) {
        NavHost(
            navController = navController,
            startDestination = SplashRoute,
            modifier = modifier,
        ) {
            openingDestinations(container, navController)
            profileDestinations(container, navController)
            homeDestinations(container, navController)
            parentDestinations(container, navController, timeLeft)
            activityDestinations(container, navController)
            storyAndArtDestinations(container, navController)
            videoAndMoveDestinations(container, navController)
        }
    }
}

/** Semua layar bermain membawa argumen bernama profileId; layar orang tua sengaja tidak. */
private fun NavBackStackEntry.playingProfileId(): Long? =
    arguments?.takeIf { it.containsKey("profileId") }?.getLong("profileId")

private fun NavGraphBuilder.openingDestinations(container: AppContainer, navController: NavHostController) {
    composable<SplashRoute> {
        SplashScreen(
            viewModel = viewModel(
                factory = SplashViewModel.factory(container.profileRepository, container.logger),
            ),
            onFinished = { hasProfiles ->
                val next: Any = if (hasProfiles) ProfilesRoute else WelcomeRoute
                navController.navigate(next) { popUpTo(SplashRoute) { inclusive = true } }
            },
        )
    }
    composable<WelcomeRoute> {
        WelcomeScreen(onStart = { navController.navigateOnce(AddProfileRoute) })
    }
}

private fun NavGraphBuilder.profileDestinations(container: AppContainer, navController: NavHostController) {
    composable<ProfilesRoute> {
        ProfilesScreen(
            viewModel = viewModel(
                factory = ProfilesViewModel.factory(container.profileRepository, container.logger),
            ),
            onSelect = { id -> navController.navigateOnce(HomeRoute(id)) },
            onAdd = { navController.navigateOnce(AddProfileRoute) },
        )
    }
    composable<AddProfileRoute> {
        // Sebelum orang tua membuat PIN, menambah profil tetap bebas supaya penggunaan pertama mudah.
        ParentGate(
            viewModel = viewModel(factory = PinViewModel.factory(container, isPinRequired = false)),
            onBack = { navController.close<AddProfileRoute>() },
        ) {
            AddProfileScreen(
                viewModel = viewModel(
                    factory = AddProfileViewModel.factory(container.profileRepository, container.logger),
                ),
                onSaved = { id ->
                    // Pemilihan profil selalu berada di bawah Home, sehingga Back dari Home ke sana.
                    navController.navigate(ProfilesRoute) { popUpTo(navController.graph.id) { inclusive = true } }
                    navController.navigate(HomeRoute(id))
                },
            )
        }
    }
}

private fun NavGraphBuilder.homeDestinations(container: AppContainer, navController: NavHostController) {
    composable<HomeRoute> { entry ->
        val profileId = entry.toRoute<HomeRoute>().profileId
        HomeScreen(
            viewModel = viewModel(
                factory = HomeViewModel.factory(
                    profileId = profileId,
                    profiles = container.profileRepository,
                    catalogRows = container.catalogRows(),
                    logger = container.logger,
                ),
            ),
            actions = HomeActions(
                onOpenItem = { item -> navController.openItem(profileId, item) },
                onOpenSection = { navController.navigateOnce(BrowseRoute(profileId, it.key)) },
                onSwitchProfile = { navController.popBackStack(ProfilesRoute, inclusive = false) },
                onOpenParentMode = { navController.navigateOnce(ParentRoute(profileId)) },
            ),
        )
    }
}

private fun NavGraphBuilder.parentDestinations(
    container: AppContainer,
    navController: NavHostController,
    timeLeft: ObserveTimeLeftUseCase,
) {
    composable<ParentRoute> { entry ->
        val pin: PinViewModel = viewModel(factory = PinViewModel.factory(container, isPinRequired = true))
        ParentGate(viewModel = pin, onBack = { navController.close<ParentRoute>() }) {
            ParentScreen(
                viewModel = viewModel(
                    factory = ParentViewModel.factory(
                        container = container,
                        catalog = container.catalogRows(),
                        initialChildId = entry.toRoute<ParentRoute>().childId,
                    ),
                ),
                profileForm = ProfileFormSource(container.profileRepository, container.logger),
                onChangePin = pin::onChangePin,
            )
        }
    }
    composable<TimeUpRoute> { entry ->
        val childId = entry.toRoute<TimeUpRoute>().childId
        TimeUpScreen(
            viewModel = viewModel(factory = TimeUpViewModel.factory(childId, timeLeft)),
            onPlayAgain = { navController.navigate(HomeRoute(childId)) { popUpTo<ProfilesRoute>() } },
            onSwitchProfile = { navController.popBackStack(ProfilesRoute, inclusive = false) },
            onOpenParentMode = { navController.navigateOnce(ParentRoute(childId)) },
        )
    }
}

private fun NavGraphBuilder.activityDestinations(container: AppContainer, navController: NavHostController) {
    composable<BrowseRoute> { entry ->
        val route = entry.toRoute<BrowseRoute>()
        BrowseScreen(
            viewModel = viewModel(
                factory = BrowseViewModel.factory(
                    profileId = route.profileId,
                    sectionKey = route.sectionKey,
                    profiles = container.profileRepository,
                    catalogRows = container.catalogRows(),
                    logger = container.logger,
                ),
            ),
            onOpenItem = { item -> navController.openItem(route.profileId, item) },
            onBack = { navController.close<BrowseRoute>() },
        )
    }
    composable<GameRoute> { entry ->
        val route = entry.toRoute<GameRoute>()
        GameScreen(
            viewModel = viewModel(factory = GameViewModel.factory(route.profileId, route.gameKey, container)),
            onClose = { navController.close<GameRoute>() },
        )
    }
    composable<LessonRoute> { entry ->
        val route = entry.toRoute<LessonRoute>()
        LessonScreen(
            viewModel = viewModel(
                factory = LessonViewModel.factory(route.profileId, route.topicKey, container),
            ),
            onClose = { navController.close<LessonRoute>() },
        )
    }
}

private fun NavGraphBuilder.storyAndArtDestinations(container: AppContainer, navController: NavHostController) {
    composable<StoryRoute> { entry ->
        val route = entry.toRoute<StoryRoute>()
        StoryScreen(
            viewModel = viewModel(factory = StoryViewModel.factory(route.profileId, route.storyKey, container)),
            onClose = { navController.close<StoryRoute>() },
        )
    }
    composable<ArtworkRoute> { entry ->
        val route = entry.toRoute<ArtworkRoute>()
        val source = ArtworkSource(route.templateKey, route.artworkId)
        ArtworkScreen(
            viewModel = viewModel(factory = ArtworkViewModel.factory(route.profileId, source, container)),
            onClose = { navController.close<ArtworkRoute>() },
        )
    }
    composable<GalleryRoute> { entry ->
        val profileId = entry.toRoute<GalleryRoute>().profileId
        GalleryScreen(
            viewModel = viewModel(
                factory = GalleryViewModel.factory(profileId, container.artworkRepository, container.logger),
            ),
            onOpen = { navController.navigateOnce(ArtworkRoute(profileId, it.template.key, it.id)) },
            onBack = { navController.close<GalleryRoute>() },
        )
    }
}

private fun NavGraphBuilder.videoAndMoveDestinations(container: AppContainer, navController: NavHostController) {
    composable<VideoRoute> { entry ->
        val route = entry.toRoute<VideoRoute>()
        VideoScreen(
            viewModel = viewModel(factory = VideoViewModel.factory(route.profileId, route.videoKey, container)),
            onClose = { navController.close<VideoRoute>() },
        )
    }
    composable<MoveRoute> { entry ->
        val route = entry.toRoute<MoveRoute>()
        MoveScreen(
            viewModel = viewModel(factory = MoveViewModel.factory(route.profileId, route.routineKey, container)),
            onClose = { navController.close<MoveRoute>() },
        )
    }
}

private fun AppContainer.catalogRows() = ObserveCatalogRowsUseCase(
    CatalogSources(
        catalog = catalogRepository,
        lessons = lessonRepository,
        stories = storyRepository,
        progress = progressRepository,
        videos = videoHistoryRepository,
        habits = habitRepository,
        settings = childSettingsRepository,
    ),
)

private fun NavHostController.openItem(profileId: Long, item: CatalogItem) {
    val key = item.id.key
    val route: Any = when (item.id.kind) {
        CatalogKind.SECTION -> BrowseRoute(profileId, key)
        CatalogKind.TOPIC -> LessonRoute(profileId, key)
        CatalogKind.GAME -> GameRoute(profileId, key)
        CatalogKind.STORY, CatalogKind.HABIT -> StoryRoute(profileId, key)
        CatalogKind.COLORING -> ArtworkRoute(profileId, key)
        CatalogKind.STUDIO ->
            if (item.id == CatalogId.GALLERY) GalleryRoute(profileId) else ArtworkRoute(profileId, key)
        CatalogKind.VIDEO -> VideoRoute(profileId, key)
        CatalogKind.MOVE -> MoveRoute(profileId, key)
    }
    navigateOnce(route)
}

/** launchSingleTop: menekan OK berkali-kali tidak menumpuk layar yang sama. */
private fun NavHostController.navigateOnce(route: Any) {
    navigate(route) { launchSingleTop = true }
}

/** Menutup layar [T] saja. Bila sudah tertutup, layar di bawahnya tidak ikut tertutup. */
private inline fun <reified T : Any> NavHostController.close() {
    popBackStack<T>(inclusive = true)
}
