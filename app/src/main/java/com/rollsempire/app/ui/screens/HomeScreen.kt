package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rollsempire.app.data.local.entity.FoodEntity
import com.rollsempire.app.ui.components.FoodCard
import com.rollsempire.app.ui.components.FoodImage
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.CardBorderCream
import com.rollsempire.app.ui.theme.DarkMaroon
import com.rollsempire.app.ui.theme.DeepBrown
import com.rollsempire.app.ui.theme.GoldAccent
import com.rollsempire.app.ui.theme.SoftCream
import com.rollsempire.app.ui.theme.TextSecondary
import com.rollsempire.app.viewmodel.MenuViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    menuViewModel: MenuViewModel
) {
    val foodItems by menuViewModel.foodItems.collectAsStateWithLifecycle()
    val popularItems by menuViewModel.popularItems.collectAsStateWithLifecycle()
    val bestSellingRolls by menuViewModel.bestSellingRolls.collectAsStateWithLifecycle()
    val cartCount by menuViewModel.cartCount.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            RollsTopBar(
                title = "Rolls Empire",
                cartCount = cartCount,
                navController = navController,
                onAdminClick = { navController.navigate(Screen.Admin.route) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Welcome Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(DarkMaroon, DeepBrown)
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Welcome to Rolls Empire! 👋",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Fresh & Authentic Rolls, Paneer & Chaap",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SoftCream
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Search Trigger Box
                    OutlinedTextField(
                        value = "",
                        onValueChange = {
                            menuViewModel.onSearchQueryChanged(it)
                            navController.navigate(Screen.Menu.route)
                        },
                        placeholder = {
                            Text("Search rolls, paneer, chaap...", color = TextSecondary)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = DarkMaroon)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate(Screen.Menu.route) },
                        enabled = false,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledContainerColor = SoftCream,
                            disabledBorderColor = GoldAccent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Promotional Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SoftCream),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(GoldAccent))
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = "Offer",
                        tint = DarkMaroon,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SPECIAL OFFER - 20% OFF",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = DarkMaroon,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Get 20% OFF on any Customised Roll (₹115)! Code: ROLLS20",
                            style = MaterialTheme.typography.bodySmall.copy(color = DeepBrown)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Categories Grid Shortcuts
            PaddingSectionTitle(title = "Explore Categories") {
                navController.navigate(Screen.Menu.route)
            }

            val categoryList = listOf(
                Pair("Basic Rolls", "ic_mix_veg_roll"),
                Pair("Chaap Rolls", "ic_malai_chaap_roll"),
                Pair("Paneer Rolls", "ic_paneer_tikka_roll"),
                Pair("Mushroom Rolls", "ic_mushroom_roll"),
                Pair("Customised Rolls", "ic_customised_roll")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categoryList) { (catName, resName) ->
                    CategoryHomeCard(
                        categoryName = catName,
                        imageResName = resName,
                        onClick = {
                            menuViewModel.onCategorySelected(catName)
                            navController.navigate(Screen.Menu.route)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Best-Selling Rolls Section
            PaddingSectionTitle(title = "Best Selling Rolls 🔥") {
                navController.navigate(Screen.Menu.route)
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                bestSellingRolls.take(4).forEach { item ->
                    FoodCard(
                        foodItem = item,
                        onItemClick = {
                            navController.navigate(Screen.FoodDetail.createRoute(item.foodId))
                        },
                        onAddToCartClick = {
                            menuViewModel.addToCart(item)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Restaurant Location Preview Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { navController.navigate(Screen.Location.route) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkMaroon)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = GoldAccent,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Visit Rolls Empire Outlet",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Booth 42, Sector 35-C, City Center",
                            color = SoftCream,
                            fontSize = 13.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Go to location",
                        tint = SoftCream
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PaddingSectionTitle(
    title: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = DeepBrown
            )
        )
        TextTextButton(onClick = onSeeAllClick) {
            Text(
                text = "View All",
                color = DarkMaroon,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun CategoryHomeCard(
    categoryName: String,
    imageResName: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FoodImage(category = categoryName, imageResName = imageResName, size = 64.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = categoryName,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepBrown,
                    fontSize = 12.sp
                ),
                maxLines = 1
            )
        }
    }
}
