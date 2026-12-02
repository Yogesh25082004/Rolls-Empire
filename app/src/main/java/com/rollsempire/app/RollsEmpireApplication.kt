package com.rollsempire.app

import android.app.Application
import com.rollsempire.app.data.local.database.RollsEmpireDatabase
import com.rollsempire.app.data.repository.CartRepository
import com.rollsempire.app.data.repository.FoodRepository
import com.rollsempire.app.data.repository.OrderRepository
import com.rollsempire.app.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RollsEmpireApplication : Application() {

    val database by lazy { RollsEmpireDatabase.getInstance(this) }
    val foodRepository by lazy { FoodRepository(database.foodDao()) }
    val cartRepository by lazy { CartRepository(database.cartDao()) }
    val orderRepository by lazy { OrderRepository(database.orderDao(), database.cartDao()) }
    val userRepository by lazy { UserRepository(this, database.userDao()) }

    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            foodRepository.ensureMenuInitialized()
        }
    }
}
