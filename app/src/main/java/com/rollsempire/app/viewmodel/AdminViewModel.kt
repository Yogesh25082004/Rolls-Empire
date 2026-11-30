package com.rollsempire.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rollsempire.app.data.local.entity.FoodEntity
import com.rollsempire.app.data.local.entity.OrderWithItems
import com.rollsempire.app.data.repository.FoodRepository
import com.rollsempire.app.data.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(
    private val foodRepository: FoodRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    val allFoodItems: StateFlow<List<FoodEntity>> = foodRepository.getAllFoodItems().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allOrders: StateFlow<List<OrderWithItems>> = orderRepository.allOrders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun toggleFoodAvailability(foodId: Long, currentAvailability: Boolean) {
        viewModelScope.launch {
            foodRepository.updateAvailability(foodId, !currentAvailability)
        }
    }

    fun addOrUpdateFoodItem(foodItem: FoodEntity) {
        viewModelScope.launch {
            if (foodItem.foodId == 0L) {
                foodRepository.insertFoodItem(foodItem)
            } else {
                foodRepository.updateFoodItem(foodItem)
            }
        }
    }

    fun deleteFoodItem(foodItem: FoodEntity) {
        viewModelScope.launch {
            foodRepository.deleteFoodItem(foodItem)
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            orderRepository.updateOrderStatus(orderId, newStatus)
        }
    }
}
