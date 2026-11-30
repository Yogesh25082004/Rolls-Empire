package com.rollsempire.app

import android.app.Application
import com.rollsempire.app.data.local.database.RollsEmpireDatabase
import com.rollsempire.app.data.repository.CartRepository
import com.rollsempire.app.data.repository.FoodRepository
import com.rollsempire.app.data.repository.OrderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RollsEmpireApplication : Application() {

    val database by lazy { RollsEmpireDatabase.getInstance(this) }
    val foodRepository by lazy { FoodRepository(database.foodDao()) }
    val cartRepository by lazy { CartRepository(database.cartDao()) }
    val orderRepository by lazy { OrderRepository(database.orderDao(), database.cartDao()) }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            foodRepository.ensureMenuInitialized()
        }
    }
}
