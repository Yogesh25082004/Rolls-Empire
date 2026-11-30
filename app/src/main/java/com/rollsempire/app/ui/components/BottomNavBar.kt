package com.rollsempire.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.DarkMaroon
import com.rollsempire.app.ui.theme.GoldAccent
import com.rollsempire.app.ui.theme.SoftCream

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BottomNavBar(
    navController: NavController,
    cartCount: Int = 0
) {
    val items = listOf(
        BottomNavItem(Screen.Home, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem(Screen.Menu, "Menu", Icons.Filled.Fastfood, Icons.Outlined.Fastfood),
        BottomNavItem(Screen.OrderTracking, "Orders", Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
        BottomNavItem(Screen.Location, "Location", Icons.Filled.LocationOn, Icons.Outlined.LocationOn),
        BottomNavItem(Screen.Profile, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
    )

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    // Don't show bottom bar on splash, detail, checkout screens
    if (currentRoute == Screen.Splash.route ||
        currentRoute?.startsWith("food_detail") == true ||
        currentRoute == Screen.Checkout.route
    ) {
        return
    }

    NavigationBar(
        containerColor = DarkMaroon,
        contentColor = SoftCream
    ) {
        items.forEach { item ->
            val routeToMatch = if (item.screen == Screen.OrderTracking) "order_tracking" else item.screen.route
            val isSelected = currentRoute == item.screen.route || (currentRoute?.startsWith(routeToMatch) == true)

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    val targetRoute = if (item.screen == Screen.OrderTracking) {
                        Screen.OrderTracking.createRoute("all")
                    } else {
                        item.screen.route
                    }

                    if (currentRoute != targetRoute) {
                        navController.navigate(targetRoute) {
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label,
                        tint = if (isSelected) GoldAccent else SoftCream
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        color = if (isSelected) GoldAccent else SoftCream,
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = DarkMaroon.copy(alpha = 0.3f)
                )
            )
        }
    }
}
