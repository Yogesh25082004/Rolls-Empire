package com.rollsempire.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rollsempire.app.data.local.entity.CartEntity
import com.rollsempire.app.data.repository.CartRepository
import com.rollsempire.app.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CheckoutUiState(
    val customerName: String = "",
    val phoneNumber: String = "",
    val deliveryAddress: String = "",
    val nameError: String? = null,
    val phoneError: String? = null,
    val addressError: String? = null,
    val isSubmitting: Boolean = false,
    val orderPlacedId: String? = null
)

class CheckoutViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    val cartItems: StateFlow<List<CartEntity>> = cartRepository.cartItems.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val cartTotal: StateFlow<Double> = cartRepository.cartTotal.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    fun onNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(
            customerName = name,
            nameError = if (name.isBlank()) "Name is required" else null
        )
    }

    fun onPhoneChanged(phone: String) {
        _uiState.value = _uiState.value.copy(
            phoneNumber = phone,
            phoneError = if (phone.length < 10) "Enter valid 10-digit phone number" else null
        )
    }

    fun onAddressChanged(address: String) {
        _uiState.value = _uiState.value.copy(
            deliveryAddress = address,
            addressError = if (address.isBlank()) "Delivery address is required" else null
        )
    }

    fun placeOrder(onSuccess: (String) -> Unit) {
        val currentState = _uiState.value
        var isValid = true

        val nameErr = if (currentState.customerName.isBlank()) {
            isValid = false
            "Customer name is required"
        } else null

        val phoneErr = if (currentState.phoneNumber.trim().length < 10) {
            isValid = false
            "Valid 10-digit phone number required"
        } else null

        val addressErr = if (currentState.deliveryAddress.isBlank()) {
            isValid = false
            "Delivery address is required"
        } else null

        _uiState.value = currentState.copy(
            nameError = nameErr,
            phoneError = phoneErr,
            addressError = addressErr
        )

        if (!isValid) return

        val items = cartItems.value
        val total = cartTotal.value
        if (items.isEmpty()) return

        _uiState.value = _uiState.value.copy(isSubmitting = true)

        viewModelScope.launch {
            try {
                val orderId = orderRepository.placeOrder(
                    customerName = currentState.customerName.trim(),
                    phoneNumber = currentState.phoneNumber.trim(),
                    deliveryAddress = currentState.deliveryAddress.trim(),
                    cartItems = items,
                    totalAmount = total
                )
                _uiState.value = _uiState.value.copy(
                    isSubmitting = false,
                    orderPlacedId = orderId
                )
                onSuccess(orderId)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSubmitting = false)
            }
        }
    }
}
