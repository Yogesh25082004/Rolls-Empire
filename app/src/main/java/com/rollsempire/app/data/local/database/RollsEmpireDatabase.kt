package com.rollsempire.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rollsempire.app.data.local.dao.CartDao
import com.rollsempire.app.data.local.dao.FoodDao
import com.rollsempire.app.data.local.dao.OrderDao
import com.rollsempire.app.data.local.dao.UserDao
import com.rollsempire.app.data.local.entity.CartEntity
import com.rollsempire.app.data.local.entity.FoodEntity
import com.rollsempire.app.data.local.entity.OrderEntity
import com.rollsempire.app.data.local.entity.OrderItemEntity
import com.rollsempire.app.data.local.entity.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        FoodEntity::class,
        CartEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        UserEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RollsEmpireDatabase : RoomDatabase() {

    abstract fun foodDao(): FoodDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: RollsEmpireDatabase? = null

        fun getInstance(context: Context): RollsEmpireDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RollsEmpireDatabase::class.java,
                    "rolls_empire_db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        database.foodDao().insertFoodItems(InitialData.initialMenuItems)
                    }
                }
            }
        }
    }
}
