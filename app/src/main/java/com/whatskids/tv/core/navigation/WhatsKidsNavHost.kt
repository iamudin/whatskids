package com.whatskids.tv.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.whatskids.tv.di.AppContainer
import com.whatskids.tv.feature.home.HomeScreen
import com.whatskids.tv.feature.home.HomeViewModel
import com.whatskids.tv.feature.section.SectionScreen
import com.whatskids.tv.feature.section.SectionViewModel

@Composable
fun WhatsKidsNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        composable<HomeRoute> {
            HomeScreen(
                viewModel = viewModel(
                    factory = HomeViewModel.factory(container.sectionRepository, container.logger),
                ),
                onOpenSection = { id ->
                    // launchSingleTop: menekan OK berkali-kali tidak menumpuk layar yang sama.
                    navController.navigate(SectionRoute(id.key)) { launchSingleTop = true }
                },
            )
        }
        composable<SectionRoute> { entry ->
            val route = entry.toRoute<SectionRoute>()
            SectionScreen(
                viewModel = viewModel(
                    factory = SectionViewModel.factory(
                        sectionKey = route.sectionKey,
                        repository = container.sectionRepository,
                        logger = container.logger,
                    ),
                ),
                // Kembali ke Home secara eksplisit, sehingga Home sendiri tidak pernah ikut tertutup.
                onBack = { navController.popBackStack(HomeRoute, inclusive = false) },
            )
        }
    }
}
