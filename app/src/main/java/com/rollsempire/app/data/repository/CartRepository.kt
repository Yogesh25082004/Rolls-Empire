package com.rollsempire.app.data.repository

import com.rollsempire.app.data.local.dao.CartDao
import com.rollsempire.app.data.local.entity.CartEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepository(private val cartDao: CartDao) {

    val cartItems: Flow<List<CartEntity>> = cartDao.getCartItems()

    val cartTotal: Flow<Double> = cartDao.getCartTotal().map { it ?: 0.0 }

    val cartCount: Flow<Int> = cartDao.getCartItemCount().map { it ?: 0 }

    suspend fun addToCart(
        foodId: Long,
        foodName: String,
        unitPrice: Double,
        quantity: Int = 1,
        customization: String = "",
        imageResName: String = ""
    ) {
        val existingItem = cartDao.getCartItemByFoodAndCustomization(foodId, customization)
        if (existingItem != null) {
            val updated = existingItem.copy(quantity = existingItem.quantity + quantity)
            cartDao.updateCartItem(updated)
        } else {
            val newItem = CartEntity(
                foodId = foodId,
                foodName = foodName,
                quantity = quantity,
                unitPrice = unitPrice,
                customization = customization,
                imageResName = imageResName
            )
            cartDao.insertCartItem(newItem)
        }
    }

    suspend fun updateQuantity(item: CartEntity, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteCartItem(item)
        } else {
            cartDao.updateCartItem(item.copy(quantity = newQuantity))
        }
    }

    suspend fun removeCartItem(item: CartEntity) {
        cartDao.deleteCartItem(item)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}
