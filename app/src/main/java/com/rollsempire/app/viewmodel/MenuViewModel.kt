package com.rollsempire.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rollsempire.app.data.local.entity.FoodEntity
import com.rollsempire.app.data.repository.CartRepository
import com.rollsempire.app.data.repository.FoodRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MenuViewModel(
    private val foodRepository: FoodRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories = listOf(
        "All",
        "Basic Rolls",
        "Chaap Rolls",
        "Paneer Rolls",
        "Mushroom Rolls",
        "Customised Rolls",
        "Additional Chaap"
    )

    val foodItems: StateFlow<List<FoodEntity>> = combine(
        foodRepository.getAllFoodItems(),
        _searchQuery,
        _selectedCategory
    ) { items, query, category ->
        items.filter { item ->
            val matchesCategory = (category == "All" || item.category.equals(category, ignoreCase = true))
            val matchesSearch = query.isBlank() ||
                    item.name.contains(query, ignoreCase = true) ||
                    item.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val popularItems: StateFlow<List<FoodEntity>> = foodRepository.getAllFoodItems().map { items ->
        items.filter { it.price >= 75.0 && it.price <= 105.0 }.take(6)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bestSellingRolls: StateFlow<List<FoodEntity>> = foodRepository.getAllFoodItems().map { items ->
        items.filter { it.category.contains("Rolls") }.take(4)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cartCount: StateFlow<Int> = cartRepository.cartCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelected(category: String) {
        _selectedCategory.value = category
    }

    fun addToCart(foodItem: FoodEntity, quantity: Int = 1, customization: String = "") {
        viewModelScope.launch {
            cartRepository.addToCart(
                foodId = foodItem.foodId,
                foodName = foodItem.name,
                unitPrice = foodItem.price,
                quantity = quantity,
                customization = customization,
                imageResName = foodItem.imageResName
            )
        }
    }
}
