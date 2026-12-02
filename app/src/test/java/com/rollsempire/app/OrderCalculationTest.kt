package com.rollsempire.app

import com.rollsempire.app.data.local.entity.OrderItemEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderCalculationTest {

    @Test
    fun testOrderGrandTotalWithPackagingFee() {
        val items = listOf(
            OrderItemEntity(orderItemId = 1, orderId = "RE-1001", foodId = 1, foodName = "Aloo Tikki Roll", quantity = 2, price = 55.0),
            OrderItemEntity(orderItemId = 2, orderId = "RE-1001", foodId = 2, foodName = "Mushroom Roll", quantity = 1, price = 75.0),
            OrderItemEntity(orderItemId = 3, orderId = "RE-1001", foodId = 3, foodName = "Malai Chaap Roll", quantity = 1, price = 65.0)
        )

        val itemsTotal = items.sumOf { it.price * it.quantity } // 110 + 75 = 185.0
        val packagingFee = 15.0
        val grandTotal = itemsTotal + packagingFee

        assertEquals(265.0, grandTotal, 0.001)
    }
}
