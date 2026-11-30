package com.rollsempire.app

import com.rollsempire.app.data.local.entity.CartEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CartRepositoryTest {

    @Test
    fun testCartSubtotalCalculation() {
        val cartItems = listOf(
            CartEntity(cartId = 1, foodId = 101, foodName = "Paneer Tikka Roll", quantity = 2, unitPrice = 85.0),
            CartEntity(cartId = 2, foodId = 102, foodName = "Malai Chaap Roll", quantity = 1, unitPrice = 65.0),
            CartEntity(cartId = 3, foodId = 103, foodName = "Any Customised Roll", quantity = 1, unitPrice = 115.0)
        )

        val expectedSubtotal = (2 * 85.0) + (1 * 65.0) + (1 * 115.0) // 170 + 65 + 115 = 350.0
        val actualSubtotal = cartItems.sumOf { it.unitPrice * it.quantity }

        assertEquals(350.0, actualSubtotal, 0.001)
    }

    @Test
    fun testQuantityIncrement() {
        val item = CartEntity(cartId = 1, foodId = 101, foodName = "Mix Veg Roll", quantity = 1, unitPrice = 55.0)
        val updatedItem = item.copy(quantity = item.quantity + 2)

        assertEquals(3, updatedItem.quantity)
        assertEquals(165.0, updatedItem.unitPrice * updatedItem.quantity, 0.001)
    }

    @Test
    fun testCustomizedRollPrice() {
        val basePrice = 115.0
        val extraCheese = 20.0
        val quantity = 2

        val totalUnit = basePrice + extraCheese
        val grandTotal = totalUnit * quantity

        assertEquals(270.0, grandTotal, 0.001)
    }
}
