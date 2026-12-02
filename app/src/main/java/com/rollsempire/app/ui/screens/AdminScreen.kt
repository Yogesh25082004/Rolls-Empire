package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rollsempire.app.data.local.entity.FoodEntity
import com.rollsempire.app.data.local.entity.OrderWithItems
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.components.StatusChip
import com.rollsempire.app.ui.theme.*
import com.rollsempire.app.viewmodel.AdminViewModel

@Composable
fun AdminScreen(
    navController: NavController,
    adminViewModel: AdminViewModel
) {
    val foodItems by adminViewModel.allFoodItems.collectAsStateWithLifecycle()
    val orders by adminViewModel.allOrders.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf("Manage Menu (${foodItems.size})", "Manage Orders (${orders.size})")

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            RollsTopBar(
                title = "Restaurant Admin Console",
                showBackButton = true,
                navController = navController
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = DarkMaroon,
                    contentColor = GoldAccent
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = SoftCream,
                contentColor = DarkMaroon
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            if (selectedTabIndex == 0) {
                // Manage Menu Tab
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(foodItems, key = { it.foodId }) { item ->
                        AdminFoodItemCard(
                            foodItem = item,
                            onToggleAvailability = {
                                adminViewModel.toggleFoodAvailability(item.foodId, item.isAvailable)
                            },
                            onDelete = {
                                adminViewModel.deleteFoodItem(item)
                            }
                        )
                    }
                }
            } else {
                // Manage Orders Tab
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(orders, key = { it.order.orderId }) { orderWithItems ->
                        AdminOrderCard(
                            orderWithItems = orderWithItems,
                            onStatusChange = { newStatus ->
                                adminViewModel.updateOrderStatus(orderWithItems.order.orderId, newStatus)
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFoodItemDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newItem ->
                adminViewModel.addOrUpdateFoodItem(newItem)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun AdminFoodItemCard(
    foodItem: FoodEntity,
    onToggleAvailability: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(foodItem.name, fontWeight = FontWeight.Bold, color = DeepBrown)
                Text("Category: ${foodItem.category} | Price: ₹${foodItem.price.toInt()}", fontSize = 12.sp, color = TextSecondary)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (foodItem.isAvailable) "In Stock" else "Sold Out",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (foodItem.isAvailable) VegGreen else MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(end = 4.dp)
                )
                Switch(
                    checked = foodItem.isAvailable,
                    onCheckedChange = { onToggleAvailability() },
                    colors = SwitchDefaults.colors(checkedThumbColor = DarkMaroon, checkedTrackColor = GoldAccent)
                )

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AdminOrderCard(
    orderWithItems: OrderWithItems,
    onStatusChange: (String) -> Unit
) {
    val order = orderWithItems.order
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Order #${order.orderId}", fontWeight = FontWeight.Bold, color = DarkMaroon)
                StatusChip(status = order.orderStatus)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Customer: ${order.customerName} (${order.phoneNumber})", fontSize = 13.sp, color = DeepBrown)
            Text("Address: ${order.deliveryAddress}", fontSize = 12.sp, color = TextSecondary)
            Text("Total: ₹${order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = DarkMaroon)

            Spacer(modifier = Modifier.height(10.dp))
            Text("Update Status:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DeepBrown)
            Spacer(modifier = Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val statuses = listOf("Pending Confirmation", "Order Placed", "Preparing", "Ready for Pickup", "Completed")
                statuses.forEach { st ->
                    val isSelected = order.orderStatus == st
                    FilterChip(
                        selected = isSelected,
                        onClick = { onStatusChange(st) },
                        label = { Text(st, fontSize = 10.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DarkMaroon,
                            selectedLabelColor = GoldAccent
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AddFoodItemDialog(
    onDismiss: () -> Unit,
    onSave: (FoodEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Basic Rolls") }
    var description by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Menu Item", fontWeight = FontWeight.Bold, color = DarkMaroon) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") })
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Price (₹)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = priceStr.toDoubleOrNull() ?: 55.0
                    if (name.isNotBlank()) {
                        onSave(
                            FoodEntity(
                                name = name.trim(),
                                category = category.trim(),
                                description = description.trim(),
                                price = p,
                                imageResName = "ic_mix_veg_roll",
                                isVeg = true
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkMaroon, contentColor = GoldAccent)
            ) {
                Text("ADD ITEM", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = DeepBrown)
            }
        }
    )
}
