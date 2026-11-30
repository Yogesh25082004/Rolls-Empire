package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rollsempire.app.ui.components.CategoryChip
import com.rollsempire.app.ui.components.FoodCard
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.DarkMaroon
import com.rollsempire.app.ui.theme.DeepBrown
import com.rollsempire.app.ui.theme.SoftCream
import com.rollsempire.app.ui.theme.TextSecondary
import com.rollsempire.app.viewmodel.MenuViewModel

@Composable
fun MenuScreen(
    navController: NavController,
    menuViewModel: MenuViewModel
) {
    val foodItems by menuViewModel.foodItems.collectAsStateWithLifecycle()
    val searchQuery by menuViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by menuViewModel.selectedCategory.collectAsStateWithLifecycle()
    val cartCount by menuViewModel.cartCount.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            RollsTopBar(
                title = "Menu - Rolls Empire",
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
        ) {
            // Search Bar Component
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { menuViewModel.onSearchQueryChanged(it) },
                placeholder = { Text("Search rolls, paneer, chaap...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = DarkMaroon) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { menuViewModel.onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = DarkMaroon)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftCream,
                    unfocusedContainerColor = SoftCream,
                    focusedBorderColor = DarkMaroon,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            // Category Horizontal Filter Bar
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(menuViewModel.categories) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = selectedCategory.equals(category, ignoreCase = true),
                        onCategoryClick = { menuViewModel.onCategorySelected(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Food Items List
            if (foodItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No food items found",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeepBrown
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try searching with a different term or category",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(foodItems, key = { it.foodId }) { item ->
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
            }
        }
    }
}
