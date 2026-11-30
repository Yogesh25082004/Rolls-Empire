package com.rollsempire.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartEntity(
    @PrimaryKey(autoGenerate = true)
    val cartId: Long = 0,
    val foodId: Long,
    val foodName: String,
    val quantity: Int,
    val unitPrice: Double,
    val customization: String = "",
    val imageResName: String = ""
)
