package com.rollsempire.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.DarkMaroon
import com.rollsempire.app.ui.theme.GoldAccent
import com.rollsempire.app.ui.theme.SoftCream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RollsTopBar(
    title: String = "Rolls Empire",
    showBackButton: Boolean = false,
    cartCount: Int = 0,
    navController: NavController,
    onAdminClick: (() -> Unit)? = null
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = SoftCream
            )
        },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = { navController.navigateUp() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = SoftCream
                    )
                }
            }
        },
        actions = {
            if (onAdminClick != null) {
                IconButton(onClick = onAdminClick) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Mode",
                        tint = GoldAccent
                    )
                }
            }

            IconButton(onClick = { navController.navigate(Screen.Cart.route) }) {
                BadgedBox(
                    badge = {
                        if (cartCount > 0) {
                            Badge(
                                containerColor = GoldAccent,
                                contentColor = DarkMaroon
                            ) {
                                Text(
                                    text = cartCount.toString(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart",
                        tint = SoftCream
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = DarkMaroon,
            titleContentColor = SoftCream
        )
    )
}
