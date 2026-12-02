package com.rollsempire.app.data.repository

import com.rollsempire.app.data.local.dao.CartDao
import com.rollsempire.app.data.local.dao.OrderDao
import com.rollsempire.app.data.local.entity.CartEntity
import com.rollsempire.app.data.local.entity.OrderEntity
import com.rollsempire.app.data.local.entity.OrderItemEntity
import com.rollsempire.app.data.local.entity.OrderWithItems
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class OrderRepository(
    private val orderDao: OrderDao,
    private val cartDao: CartDao
) {

    val allOrders: Flow<List<OrderWithItems>> = orderDao.getAllOrders()

    fun getOrderById(orderId: String): Flow<OrderWithItems?> = orderDao.getOrderById(orderId)

    suspend fun placeOrder(
        customerName: String,
        phoneNumber: String,
        deliveryAddress: String,
        cartItems: List<CartEntity>,
        totalAmount: Double
    ): String {
        val timestamp = System.currentTimeMillis()
        val orderNumber = (1000..9999).random()
        val orderId = "RE-$orderNumber"

        val orderEntity = OrderEntity(
            orderId = orderId,
            customerName = customerName,
            phoneNumber = phoneNumber,
            deliveryAddress = deliveryAddress,
            totalAmount = totalAmount,
            orderStatus = "Pending Confirmation",
            orderDate = timestamp
        )

        val orderItemEntities = cartItems.map { cart ->
            OrderItemEntity(
                orderId = orderId,
                foodId = cart.foodId,
                foodName = cart.foodName,
                quantity = cart.quantity,
                price = cart.unitPrice,
                customization = cart.customization
            )
        }

        orderDao.insertOrder(orderEntity)
        orderDao.insertOrderItems(orderItemEntities)
        cartDao.clearCart()

        return orderId
    }

    suspend fun updateOrderStatus(orderId: String, newStatus: String) {
        orderDao.updateOrderStatus(orderId, newStatus)
    }
}
