package com.rollsempire.app.data.local.dao

import androidx.room.*
import com.rollsempire.app.data.local.entity.FoodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodDao {
    @Query("SELECT * FROM food_items ORDER BY category, name")
    fun getAllFoodItems(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food_items WHERE foodId = :id")
    fun getFoodItemById(id: Long): Flow<FoodEntity?>

    @Query("SELECT * FROM food_items WHERE category = :category ORDER BY name")
    fun getFoodItemsByCategory(category: String): Flow<List<FoodEntity>>

    @Query("SELECT * FROM food_items WHERE name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'")
    fun searchFoodItems(query: String): Flow<List<FoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodEntity>)

    @Update
    suspend fun updateFoodItem(item: FoodEntity)

    @Delete
    suspend fun deleteFoodItem(item: FoodEntity)

    @Query("UPDATE food_items SET isAvailable = :isAvailable WHERE foodId = :foodId")
    suspend fun updateAvailability(foodId: Long, isAvailable: Boolean)

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun getFoodCount(): Int
}
