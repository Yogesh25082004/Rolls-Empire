package com.rollsempire.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rollsempire.app.ui.components.BottomNavBar
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.screens.*
import com.rollsempire.app.ui.theme.RollsEmpireTheme
import com.rollsempire.app.viewmodel.*

class MainActivity : ComponentActivity() {

    private val menuViewModel: MenuViewModel by viewModels { ViewModelFactory(application) }
    private val cartViewModel: CartViewModel by viewModels { ViewModelFactory(application) }
    private val checkoutViewModel: CheckoutViewModel by viewModels { ViewModelFactory(application) }
    private val orderViewModel: OrderViewModel by viewModels { ViewModelFactory(application) }
    private val locationViewModel: LocationViewModel by viewModels { ViewModelFactory(application) }
    private val adminViewModel: AdminViewModel by viewModels { ViewModelFactory(application) }
    private val authViewModel: AuthViewModel by viewModels { ViewModelFactory(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RollsEmpireTheme {
                MainAppScreen(
                    menuViewModel = menuViewModel,
                    cartViewModel = cartViewModel,
                    checkoutViewModel = checkoutViewModel,
                    orderViewModel = orderViewModel,
                    locationViewModel = locationViewModel,
                    adminViewModel = adminViewModel,
                    authViewModel = authViewModel
                )
            }
        }
    }
}

@Composable
fun MainAppScreen(
    menuViewModel: MenuViewModel,
    cartViewModel: CartViewModel,
    checkoutViewModel: CheckoutViewModel,
    orderViewModel: OrderViewModel,
    locationViewModel: LocationViewModel,
    adminViewModel: AdminViewModel,
    authViewModel: AuthViewModel
) {
    val navController = rememberNavController()
    val cartCount by menuViewModel.cartCount.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            BottomNavBar(navController = navController, cartCount = cartCount)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(navController = navController, authViewModel = authViewModel)
            }
            
            composable(Screen.Auth.route) {
                AuthScreen(
                    authViewModel = authViewModel,
                    onAuthSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(navController = navController, menuViewModel = menuViewModel)
            }

            composable(Screen.Menu.route) {
                MenuScreen(navController = navController, menuViewModel = menuViewModel)
            }

            composable(
                route = Screen.FoodDetail.route,
                arguments = listOf(navArgument("foodId") { type = NavType.LongType })
            ) { backStackEntry ->
                val foodId = backStackEntry.arguments?.getLong("foodId") ?: 0L
                FoodDetailScreen(
                    foodId = foodId,
                    navController = navController,
                    menuViewModel = menuViewModel
                )
            }

            composable(Screen.Cart.route) {
                CartScreen(navController = navController, cartViewModel = cartViewModel)
            }

            composable(Screen.Checkout.route) {
                CheckoutScreen(navController = navController, checkoutViewModel = checkoutViewModel)
            }

            composable(
                route = Screen.OrderTracking.route,
                arguments = listOf(navArgument("orderId") { type = NavType.StringType })
            ) { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId") ?: "all"
                OrderTrackingScreen(
                    orderIdParam = orderId,
                    navController = navController,
                    orderViewModel = orderViewModel
                )
            }

            composable(Screen.Location.route) {
                LocationScreen(navController = navController, locationViewModel = locationViewModel)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }

            composable(Screen.Admin.route) {
                AdminScreen(navController = navController, adminViewModel = adminViewModel)
            }
        }
    }
}
