package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rollsempire.app.data.local.entity.FoodEntity
import com.rollsempire.app.ui.components.FoodImage
import com.rollsempire.app.ui.components.QuantitySelector
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.components.VegIndicator
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.*
import com.rollsempire.app.viewmodel.MenuViewModel

@Composable
fun FoodDetailScreen(
    foodId: Long,
    navController: NavController,
    menuViewModel: MenuViewModel
) {
    val foodItems by menuViewModel.foodItems.collectAsStateWithLifecycle()
    val cartCount by menuViewModel.cartCount.collectAsStateWithLifecycle()
    val foodItem = foodItems.find { it.foodId == foodId }

    var quantity by remember { mutableStateOf(1) }
    var selectedPortion by remember { mutableStateOf("Full") } // "Half" or "Full"

    // Customization states for Customised Roll (₹115)
    var selectedBase by remember { mutableStateOf("Paneer Tikka") }
    var selectedSauces by remember { mutableStateOf(setOf("Creamy Garlic Mayo", "Mint Chutney")) }
    var extraCheese by remember { mutableStateOf(false) }

    if (foodItem == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = DarkMaroon)
        }
        return
    }

    val isCustomizedRoll = foodItem.category.equals("Customised Rolls", ignoreCase = true) ||
            foodItem.name.contains("Customised", ignoreCase = true)

    val basePrice = if (foodItem.halfPrice != null && foodItem.fullPrice != null) {
        if (selectedPortion == "Half") foodItem.halfPrice else foodItem.fullPrice
    } else {
        foodItem.price
    }

    val extraCost = if (extraCheese) 20.0 else 0.0
    val itemUnitPrice = basePrice + extraCost
    val calculatedTotal = itemUnitPrice * quantity

    Scaffold(
        topBar = {
            RollsTopBar(
                title = foodItem.name,
                showBackButton = true,
                cartCount = cartCount,
                navController = navController
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 12.dp,
                color = SoftCream,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Total Amount",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                        Text(
                            text = "₹${calculatedTotal.toInt()}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkMaroon
                            )
                        )
                    }

                    Button(
                        onClick = {
                            val customizationText = buildString {
                                if (foodItem.halfPrice != null) append("Portion: $selectedPortion. ")
                                if (isCustomizedRoll) {
                                    append("Base: $selectedBase. ")
                                    append("Sauces: ${selectedSauces.joinToString(", ")}. ")
                                    if (extraCheese) append("Extra Cheese (+₹20).")
                                }
                            }
                            menuViewModel.addToCart(
                                foodItem = foodItem,
                                quantity = quantity,
                                customization = customizationText.trim()
                            )
                            navController.navigate(Screen.Cart.route)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkMaroon,
                            contentColor = GoldAccent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ADD TO CART",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
        ) {
            // Food Image Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(SoftCream),
                contentAlignment = Alignment.Center
            ) {
                FoodImage(
                    category = foodItem.category,
                    imageResName = foodItem.imageResName,
                    size = 140.dp
                )
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Title and Veg indicator
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VegIndicator(size = 20.dp, modifier = Modifier.padding(end = 8.dp))
                    Text(
                        text = foodItem.name,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepBrown
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Category Chip
                Surface(
                    color = DarkMaroon.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = foodItem.category,
                        color = DarkMaroon,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Price display
                Text(
                    text = "₹${basePrice.toInt()}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkMaroon
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = foodItem.description,
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Portion selector for Additional Chaap
                if (foodItem.halfPrice != null && foodItem.fullPrice != null) {
                    Text(
                        text = "Select Portion Size",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepBrown
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FilterChip(
                            selected = selectedPortion == "Half",
                            onClick = { selectedPortion = "Half" },
                            label = { Text("Half (₹${foodItem.halfPrice.toInt()})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkMaroon,
                                selectedLabelColor = GoldAccent
                            )
                        )

                        FilterChip(
                            selected = selectedPortion == "Full",
                            onClick = { selectedPortion = "Full" },
                            label = { Text("Full (₹${foodItem.fullPrice.toInt()})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkMaroon,
                                selectedLabelColor = GoldAccent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Customisation Section for Customised Roll (₹115)
                if (isCustomizedRoll) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(GoldAccent))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Customize Your Signature Roll (₹115)",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroon
                                )
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "1. Choose Your Main Filling Base:",
                                fontWeight = FontWeight.SemiBold,
                                color = DeepBrown,
                                fontSize = 14.sp
                            )

                            val bases = listOf("Paneer Tikka", "Malai Soya Chaap", "Sautéed Mushroom", "Mix Veggie Patty")
                            bases.forEach { base ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = (selectedBase == base),
                                            onClick = { selectedBase = base }
                                        )
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (selectedBase == base),
                                        onClick = { selectedBase = base },
                                        colors = RadioButtonDefaults.colors(selectedColor = DarkMaroon)
                                    )
                                    Text(text = base, color = DeepBrown, modifier = Modifier.padding(start = 8.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "2. Select Sauces (Multiple Choices):",
                                fontWeight = FontWeight.SemiBold,
                                color = DeepBrown,
                                fontSize = 14.sp
                            )

                            val sauces = listOf("Creamy Garlic Mayo", "Mint Chutney", "Fiery Red Chilli", "Tangy Achari Sauce")
                            sauces.forEach { sauce ->
                                val isChecked = selectedSauces.contains(sauce)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = {
                                            selectedSauces = if (isChecked) {
                                                selectedSauces - sauce
                                            } else {
                                                selectedSauces + sauce
                                            }
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = DarkMaroon)
                                    )
                                    Text(text = sauce, color = DeepBrown, modifier = Modifier.padding(start = 8.dp))
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "3. Add Extra Toppings:",
                                fontWeight = FontWeight.SemiBold,
                                color = DeepBrown,
                                fontSize = 14.sp
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = extraCheese,
                                    onCheckedChange = { extraCheese = it },
                                    colors = CheckboxDefaults.colors(checkedColor = DarkMaroon)
                                )
                                Text(
                                    text = "Extra Molten Cheese (+₹20)",
                                    color = DeepBrown,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }

                // Quantity Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quantity",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepBrown
                        )
                    )

                    QuantitySelector(
                        quantity = quantity,
                        onQuantityChange = { if (it >= 1) quantity = it }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
