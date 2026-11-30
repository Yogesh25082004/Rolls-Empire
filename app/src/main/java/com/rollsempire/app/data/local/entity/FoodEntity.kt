package com.rollsempire.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "food_items")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true)
    val foodId: Long = 0,
    val name: String,
    val category: String,
    val description: String,
    val price: Double,
    val imageResName: String,
    val isAvailable: Boolean = true,
    val isVeg: Boolean = true,
    val halfPrice: Double? = null,
    val fullPrice: Double? = null
)
