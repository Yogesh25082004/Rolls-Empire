package com.rollsempire.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rollsempire.app.data.local.entity.CartEntity
import com.rollsempire.app.ui.components.FoodImage
import com.rollsempire.app.ui.components.QuantitySelector
import com.rollsempire.app.ui.components.RollsTopBar
import com.rollsempire.app.ui.navigation.Screen
import com.rollsempire.app.ui.theme.*
import com.rollsempire.app.viewmodel.CartViewModel

@Composable
fun CartScreen(
    navController: NavController,
    cartViewModel: CartViewModel
) {
    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()
    val cartTotal by cartViewModel.cartTotal.collectAsStateWithLifecycle()
    val cartCount by cartViewModel.cartCount.collectAsStateWithLifecycle()

    val packagingFee = if (cartItems.isNotEmpty()) 15.0 else 0.0
    val grandTotal = cartTotal + packagingFee

    Scaffold(
        topBar = {
            RollsTopBar(
                title = "Your Shopping Cart",
                showBackButton = true,
                cartCount = cartCount,
                navController = navController
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
                Surface(
                    shadowElevation = 12.dp,
                    color = SoftCream,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", color = TextSecondary)
                            Text("₹${cartTotal.toInt()}", fontWeight = FontWeight.SemiBold, color = DeepBrown)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Packaging & Taxes", color = TextSecondary)
                            Text("₹${packagingFee.toInt()}", fontWeight = FontWeight.SemiBold, color = DeepBrown)
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorderCream)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Grand Total", style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                                Text(
                                    text = "₹${grandTotal.toInt()}",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DarkMaroon
                                    )
                                )
                            }

                            Button(
                                onClick = { navController.navigate(Screen.Checkout.route) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DarkMaroon,
                                    contentColor = GoldAccent
                                ),
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                            ) {
                                Text(
                                    text = "PROCEED TO CHECKOUT",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = GoldAccent)
                            }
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
        ) {
            if (cartItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RemoveShoppingCart,
                            contentDescription = "Empty cart",
                            tint = TextSecondary,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Your Cart is Empty",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeepBrown
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add delicious rolls, paneer or chaap from our fresh menu!",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { navController.navigate(Screen.Menu.route) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkMaroon,
                                contentColor = GoldAccent
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text("EXPLORE MENU", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(cartItems, key = { it.cartId }) { cartItem ->
                        CartItemRow(
                            cartItem = cartItem,
                            onQuantityChange = { newQty ->
                                cartViewModel.updateQuantity(cartItem, newQty)
                            },
                            onRemoveClick = {
                                cartViewModel.removeItem(cartItem)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(
    cartItem: CartEntity,
    onQuantityChange: (Int) -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SoftCream),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorderCream))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FoodImage(
                category = cartItem.foodName,
                imageResName = cartItem.imageResName,
                size = 64.dp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cartItem.foodName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepBrown
                    )
                )

                if (cartItem.customization.isNotEmpty()) {
                    Text(
                        text = cartItem.customization,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DarkMaroon,
                            fontSize = 11.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "₹${(cartItem.unitPrice * cartItem.quantity).toInt()}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkMaroon
                    )
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                IconButton(onClick = onRemoveClick, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Remove",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                QuantitySelector(
                    quantity = cartItem.quantity,
                    onQuantityChange = onQuantityChange
                )
            }
        }
    }
}
