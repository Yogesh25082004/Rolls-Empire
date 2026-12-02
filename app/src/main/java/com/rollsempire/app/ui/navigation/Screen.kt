package com.rollsempire.app.ui.navigation

sealed class Screen(val route: String, val title: String = "") {
    object Splash : Screen("splash", "Splash")
    object Auth : Screen("auth", "Login")
    object Home : Screen("home", "Home")
    object Menu : Screen("menu", "Menu")
    object FoodDetail : Screen("food_detail/{foodId}", "Food Detail") {
        fun createRoute(foodId: Long) = "food_detail/$foodId"
    }
    object Cart : Screen("cart", "Cart")
    object Checkout : Screen("checkout", "Checkout")
    object OrderTracking : Screen("order_tracking/{orderId}", "Order Tracking") {
        fun createRoute(orderId: String) = "order_tracking/$orderId"
    }
    object Location : Screen("location", "Location")
    object Profile : Screen("profile", "Profile")
    object Admin : Screen("admin", "Restaurant Management")
}
