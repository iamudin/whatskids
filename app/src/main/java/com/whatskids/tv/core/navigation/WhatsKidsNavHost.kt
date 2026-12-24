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
import com.whatskids.tv.feature.comingsoon.ComingSoonScreen
import com.whatskids.tv.feature.comingsoon.ComingSoonViewModel
import com.whatskids.tv.feature.comingsoon.ParentComingSoonScreen
import com.whatskids.tv.feature.home.HomeActions
import com.whatskids.tv.feature.home.HomeScreen
import com.whatskids.tv.feature.home.HomeViewModel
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
        val route = entry.toRoute<HomeRoute>()
        HomeScreen(
            viewModel = viewModel(
                factory = HomeViewModel.factory(
                    profileId = route.profileId,
                    profiles = container.profileRepository,
                    catalog = container.catalogRepository,
                    logger = container.logger,
                ),
            ),
            actions = HomeActions(
                onOpenItem = { id -> navController.navigateOnce(ComingSoonRoute(id.key)) },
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
            onBack = { navController.popBackStack<HomeRoute>(inclusive = false) },
        )
    }
    composable<ParentRoute> {
        ParentComingSoonScreen(onBack = { navController.popBackStack<HomeRoute>(inclusive = false) })
    }
}

/** launchSingleTop: menekan OK berkali-kali tidak menumpuk layar yang sama. */
private fun NavHostController.navigateOnce(route: Any) {
    navigate(route) { launchSingleTop = true }
}
