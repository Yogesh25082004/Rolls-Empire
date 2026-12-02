package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Receipt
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
import com.rollsempire.app.data.local.entity.OrderWithItems
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.components.StatusChip
import com.rollsempire.app.ui.theme.*
import com.rollsempire.app.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderTrackingScreen(
    orderIdParam: String,
    navController: NavController,
    orderViewModel: OrderViewModel
) {
    val allOrders by orderViewModel.allOrders.collectAsStateWithLifecycle()

    LaunchedEffect(orderIdParam) {
        if (orderIdParam != "all") {
            orderViewModel.selectOrder(orderIdParam)
        }
    }

    val selectedOrder by orderViewModel.selectedOrder.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            RollsTopBar(
                title = if (orderIdParam == "all") "My Orders" else "Track Order #${orderIdParam}",
                showBackButton = true,
                navController = navController
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (allOrders.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Orders Placed Yet",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeepBrown
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Place your first order to track its progress here!",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }
            } else if (orderIdParam == "all" || selectedOrder == null) {
                // Display List of All Orders
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(allOrders, key = { it.order.orderId }) { orderWithItems ->
                        OrderItemCard(
                            orderWithItems = orderWithItems,
                            onClick = {
                                orderViewModel.selectOrder(orderWithItems.order.orderId)
                                navController.navigate("order_tracking/${orderWithItems.order.orderId}")
                            }
                        )
                    }
                }
            } else {
                // Display Tracking Details for Single Order
                val order = selectedOrder!!.order
                val items = selectedOrder!!.items

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // Header Status Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(GoldAccent))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Order #${order.orderId}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkMaroon
                                    )
                                )
                                StatusChip(status = order.orderStatus)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.orderDate))
                            Text(text = "Placed on: $dateStr", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                            Text(text = "Customer: ${order.customerName} (${order.phoneNumber})", style = MaterialTheme.typography.bodySmall.copy(color = DeepBrown))
                            Text(text = "Address: ${order.deliveryAddress}", style = MaterialTheme.typography.bodySmall.copy(color = DeepBrown))
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Live Status Timeline
                    Text(
                        text = "Live Order Progress",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepBrown
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OrderStatusTimeline(currentStatus = order.orderStatus)

                    Spacer(modifier = Modifier.height(20.dp))

                    // Simulated Status Progression Buttons (Academic requirement)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Simulate Status Update (Demo Feature)",
                                fontWeight = FontWeight.Bold,
                                color = DarkMaroon,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val statuses = listOf("Pending Confirmation", "Order Placed", "Preparing", "Ready for Pickup", "Completed")
                                statuses.forEach { st ->
                                    val isCurrent = order.orderStatus == st
                                    Button(
                                        onClick = { orderViewModel.updateOrderStatus(order.orderId, st) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isCurrent) DarkMaroon else MediumBrown.copy(alpha = 0.2f),
                                            contentColor = if (isCurrent) GoldAccent else DeepBrown
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(st, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Items List Summary
                    Text(
                        text = "Ordered Items",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepBrown
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${item.quantity}x ${item.foodName}", fontWeight = FontWeight.SemiBold, color = DeepBrown)
                                        if (item.customization.isNotEmpty()) {
                                            Text(item.customization, fontSize = 11.sp, color = TextSecondary)
                                        }
                                    }
                                    Text("₹${(item.price * item.quantity).toInt()}", fontWeight = FontWeight.Bold, color = DarkMaroon)
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorderCream)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Paid", fontWeight = FontWeight.Bold, color = DeepBrown)
                                Text("₹${order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = DarkMaroon, fontSize = 18.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun OrderItemCard(
    orderWithItems: OrderWithItems,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream)),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Order #${orderWithItems.order.orderId}", fontWeight = FontWeight.Bold, color = DarkMaroon)
                    StatusChip(status = orderWithItems.order.orderStatus)
                }

                Spacer(modifier = Modifier.height(6.dp))

                val itemsSummary = orderWithItems.items.joinToString(", ") { "${it.quantity}x ${it.foodName}" }
                Text(itemsSummary, fontSize = 13.sp, color = DeepBrown, maxLines = 2)

                Spacer(modifier = Modifier.height(6.dp))

                Text("₹${orderWithItems.order.totalAmount.toInt()}", fontWeight = FontWeight.Bold, color = DarkMaroon)
            }

            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}

@Composable
fun OrderStatusTimeline(currentStatus: String) {
    val steps = listOf("Pending Confirmation", "Order Placed", "Preparing", "Ready for Pickup", "Completed")
    val currentIndex = when (currentStatus) {
        "Pending Confirmation" -> 0
        "Order Placed" -> 1
        "Preparing" -> 2
        "Ready for Pickup" -> 3
        "Completed" -> 4
        else -> 0
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            steps.forEachIndexed { index, stepName ->
                val isCompleted = index <= currentIndex
                val isCurrent = index == currentIndex

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = if (isCompleted) DarkMaroon else Color.LightGray,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = stepName,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCompleted) DarkMaroon else TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
