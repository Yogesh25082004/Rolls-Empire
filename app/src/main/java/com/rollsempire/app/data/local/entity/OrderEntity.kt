package com.rollsempire.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey
    val orderId: String,
    val customerName: String,
    val phoneNumber: String,
    val deliveryAddress: String,
    val totalAmount: Double,
    val orderStatus: String, // "Pending Confirmation", "Order Placed", "Preparing", "Ready for Pickup", "Completed"
    val orderDate: Long
)
