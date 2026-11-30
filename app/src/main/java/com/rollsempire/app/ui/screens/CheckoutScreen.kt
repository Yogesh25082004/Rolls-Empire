package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.*
import com.rollsempire.app.viewmodel.CheckoutViewModel

@Composable
fun CheckoutScreen(
    navController: NavController,
    checkoutViewModel: CheckoutViewModel
) {
    val uiState by checkoutViewModel.uiState.collectAsStateWithLifecycle()
    val cartItems by checkoutViewModel.cartItems.collectAsStateWithLifecycle()
    val cartTotal by checkoutViewModel.cartTotal.collectAsStateWithLifecycle()

    val packagingFee = if (cartItems.isNotEmpty()) 15.0 else 0.0
    val grandTotal = cartTotal + packagingFee

    Scaffold(
        topBar = {
            RollsTopBar(
                title = "Checkout & Delivery Details",
                showBackButton = true,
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
                        Text("Total Payable", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                        Text(
                            text = "₹${grandTotal.toInt()}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkMaroon
                            )
                        )
                    }

                    Button(
                        onClick = {
                            checkoutViewModel.placeOrder { orderId ->
                                navController.navigate(Screen.OrderTracking.createRoute(orderId)) {
                                    popUpTo(Screen.Home.route) { inclusive = false }
                                }
                            }
                        },
                        enabled = !uiState.isSubmitting && cartItems.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkMaroon,
                            contentColor = GoldAccent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GoldAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PLACE ORDER",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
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
                .padding(20.dp)
        ) {
            Text(
                text = "1. Customer & Delivery Address",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepBrown
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Name Field
            OutlinedTextField(
                value = uiState.customerName,
                onValueChange = { checkoutViewModel.onNameChanged(it) },
                label = { Text("Customer Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = DarkMaroon) },
                isError = uiState.nameError != null,
                supportingText = {
                    uiState.nameError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftCream,
                    unfocusedContainerColor = SoftCream
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Phone Field
            OutlinedTextField(
                value = uiState.phoneNumber,
                onValueChange = { checkoutViewModel.onPhoneChanged(it) },
                label = { Text("Phone Number") },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = DarkMaroon) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = uiState.phoneError != null,
                supportingText = {
                    uiState.phoneError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftCream,
                    unfocusedContainerColor = SoftCream
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Address Field
            OutlinedTextField(
                value = uiState.deliveryAddress,
                onValueChange = { checkoutViewModel.onAddressChanged(it) },
                label = { Text("Complete Delivery Address") },
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = DarkMaroon) },
                minLines = 3,
                isError = uiState.addressError != null,
                supportingText = {
                    uiState.addressError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SoftCream,
                    unfocusedContainerColor = SoftCream
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "2. Order Summary",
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
                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${item.quantity}x ${item.foodName}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    color = DeepBrown
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹${(item.unitPrice * item.quantity).toInt()}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroon
                                )
                            )
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorderCream)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = TextSecondary)
                        Text("₹${cartTotal.toInt()}", color = DeepBrown)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Packaging Fee", color = TextSecondary)
                        Text("₹${packagingFee.toInt()}", color = DeepBrown)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Grand Total", fontWeight = FontWeight.Bold, color = DeepBrown)
                        Text("₹${grandTotal.toInt()}", fontWeight = FontWeight.Bold, color = DarkMaroon)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Simulation note banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkMaroon.copy(alpha = 0.1f))
            ) {
                Text(
                    text = "💡 Academic Demo Note: Payment is simulated for course demonstration.",
                    color = DarkMaroon,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
