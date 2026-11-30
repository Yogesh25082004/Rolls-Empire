package com.rollsempire.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true)
    val orderItemId: Long = 0,
    val orderId: String,
    val foodId: Long,
    val foodName: String,
    val quantity: Int,
    val price: Double,
    val customization: String = ""
)
