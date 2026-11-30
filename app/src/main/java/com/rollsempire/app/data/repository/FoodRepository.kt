package com.rollsempire.app.data.repository

import com.rollsempire.app.data.local.dao.FoodDao
import com.rollsempire.app.data.local.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

class FoodRepository(private val foodDao: FoodDao) {

    fun getAllFoodItems(): Flow<List<FoodEntity>> = foodDao.getAllFoodItems()

    fun getFoodItemById(id: Long): Flow<FoodEntity?> = foodDao.getFoodItemById(id)

    fun getFoodItemsByCategory(category: String): Flow<List<FoodEntity>> =
        foodDao.getFoodItemsByCategory(category)

    fun searchFoodItems(query: String): Flow<List<FoodEntity>> =
        foodDao.searchFoodItems(query)

    suspend fun insertFoodItem(item: FoodEntity): Long = foodDao.insertFoodItem(item)

    suspend fun updateFoodItem(item: FoodEntity) = foodDao.updateFoodItem(item)

    suspend fun deleteFoodItem(item: FoodEntity) = foodDao.deleteFoodItem(item)

    suspend fun updateAvailability(foodId: Long, isAvailable: Boolean) =
        foodDao.updateAvailability(foodId, isAvailable)

    suspend fun ensureMenuInitialized() {
        if (foodDao.getFoodCount() == 0) {
            foodDao.insertFoodItems(com.rollsempire.app.data.local.database.InitialData.initialMenuItems)
        }
    }
}
