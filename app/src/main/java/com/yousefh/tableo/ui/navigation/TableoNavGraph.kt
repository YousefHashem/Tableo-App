package com.yousefh.tableo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.yousefh.tableo.domain.model.ReservationConfirmation
import com.yousefh.tableo.ui.confirmation.ConfirmationScreen
import com.yousefh.tableo.ui.home.HomeScreen
import com.yousefh.tableo.ui.reservation.ReservationScreen
import com.yousefh.tableo.ui.splash.SplashScreen
import kotlinx.serialization.json.Json

@kotlinx.serialization.Serializable
data object SplashRoute

@kotlinx.serialization.Serializable
data object HomeRoute

@kotlinx.serialization.Serializable
data class ReservationRoute(val restaurantId: String)

@kotlinx.serialization.Serializable
data class ConfirmationRoute(val confirmationJson: String)

@Composable
fun TableoNavGraph() {
    val navController = rememberNavController()
    val navJson = remember { Json { ignoreUnknownKeys = true } }

    NavHost(
        navController = navController,
        startDestination = SplashRoute,
    ) {
        composable<SplashRoute> {
            SplashScreen(
                onGetStartedClick = {
                    navController.navigate(HomeRoute) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }

        composable<HomeRoute> {
            HomeScreen(
                onRestaurantClick = { restaurantId ->
                    navController.navigate(ReservationRoute(restaurantId = restaurantId))
                },
            )
        }

        composable<ReservationRoute> {
            ReservationScreen(
                onBackClick = { navController.popBackStack() },
                onReservationConfirmed = { confirmation ->
                    val encoded = navJson.encodeToString(confirmation)
                    navController.navigate(ConfirmationRoute(confirmationJson = encoded)) {
                        popUpTo(HomeRoute) { inclusive = false }
                    }
                },
            )
        }

        composable<ConfirmationRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ConfirmationRoute>()
            val confirmation = remember(route.confirmationJson) {
                navJson.decodeFromString<ReservationConfirmation>(route.confirmationJson)
            }
            ConfirmationScreen(
                confirmation = confirmation,
                onDoneClick = {
                    navController.popBackStack(
                        route = HomeRoute,
                        inclusive = false,
                    )
                },
            )
        }
    }
}