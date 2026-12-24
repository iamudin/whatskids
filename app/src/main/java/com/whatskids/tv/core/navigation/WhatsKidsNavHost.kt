package com.whatskids.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.domain.model.CatalogId
import com.whatskids.tv.domain.model.CatalogItem
import com.whatskids.tv.domain.usecase.ObserveCatalogRowsUseCase
import com.whatskids.tv.feature.comingsoon.ComingSoonScreen
import com.whatskids.tv.feature.comingsoon.ComingSoonViewModel
import com.whatskids.tv.feature.comingsoon.ParentComingSoonScreen
import com.whatskids.tv.feature.home.HomeActions
import com.whatskids.tv.feature.home.HomeScreen
import com.whatskids.tv.feature.home.HomeViewModel
import com.whatskids.tv.feature.learning.LearningScreen
import com.whatskids.tv.feature.learning.LearningViewModel
import com.whatskids.tv.feature.lesson.LessonScreen
import com.whatskids.tv.feature.lesson.LessonViewModel
import com.whatskids.tv.feature.profile.AddProfileScreen
import com.whatskids.tv.feature.profile.AddProfileViewModel
import com.whatskids.tv.feature.profile.ProfilesScreen
import com.whatskids.tv.feature.profile.ProfilesViewModel
import com.whatskids.tv.feature.splash.SplashScreen
import com.whatskids.tv.feature.splash.SplashViewModel
import com.whatskids.tv.feature.welcome.WelcomeScreen

@Composable
fun WhatsKidsNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = SplashRoute,
        modifier = modifier,
    ) {
        openingDestinations(container, navController)
        profileDestinations(container, navController)
        homeDestinations(container, navController)
        learningDestinations(container, navController)
    }
}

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
                onStartLearning = { navController.navigateOnce(LearningRoute(profileId)) },
                onSwitchProfile = { navController.popBackStack(ProfilesRoute, inclusive = false) },
                onOpenParentMode = { navController.navigateOnce(ParentRoute) },
            ),
        )
    }
    composable<ComingSoonRoute> { entry ->
        ComingSoonScreen(
            viewModel = viewModel(
                factory = ComingSoonViewModel.factory(
                    itemKey = entry.toRoute<ComingSoonRoute>().itemKey,
                    catalog = container.catalogRepository,
                    logger = container.logger,
                ),
            ),
            onBack = { navController.close<ComingSoonRoute>() },
        )
    }
    composable<ParentRoute> {
        ParentComingSoonScreen(onBack = { navController.close<ParentRoute>() })
    }
}

private fun NavGraphBuilder.learningDestinations(container: AppContainer, navController: NavHostController) {
    composable<LearningRoute> { entry ->
        val profileId = entry.toRoute<LearningRoute>().profileId
        LearningScreen(
            viewModel = viewModel(
                factory = LearningViewModel.factory(
                    profileId = profileId,
                    profiles = container.profileRepository,
                    catalogRows = container.catalogRows(),
                    logger = container.logger,
                ),
            ),
            onOpenItem = { item -> navController.openItem(profileId, item) },
            onBack = { navController.close<LearningRoute>() },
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

private fun AppContainer.catalogRows() =
    ObserveCatalogRowsUseCase(catalogRepository, lessonRepository, progressRepository)

private fun NavHostController.openItem(profileId: Long, item: CatalogItem) = navigateOnce(
    when {
        item.id == CatalogId.LEARNING -> LearningRoute(profileId)
        item.plannedPhase == null -> LessonRoute(profileId, item.id.key)
        else -> ComingSoonRoute(item.id.key)
    },
)

/** launchSingleTop: menekan OK berkali-kali tidak menumpuk layar yang sama. */
private fun NavHostController.navigateOnce(route: Any) {
    navigate(route) { launchSingleTop = true }
}

/** Menutup layar [T] saja. Bila sudah tertutup, layar di bawahnya tidak ikut tertutup. */
private inline fun <reified T : Any> NavHostController.close() {
    popBackStack<T>(inclusive = true)
}
