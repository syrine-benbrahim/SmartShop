package com.syrine.smartshop.cart

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CartViewModel : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems

    fun addToCart(product: com.syrine.smartshop.product.Product) {
        val current = _cartItems.value.toMutableList()
        val existing = current.find { it.product.id == product.id }

        if (existing != null) {
            // ✅ Créer une nouvelle copie avec quantité augmentée
            val index = current.indexOf(existing)
            current[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(CartItem(product, quantity = 1))
        }
        _cartItems.value = current
    }

    fun increaseQuantity(item: CartItem) {
        // ✅ Créer une nouvelle liste avec l'item modifié
        _cartItems.value = _cartItems.value.map {
            if (it.product.id == item.product.id) {
                it.copy(quantity = it.quantity + 1)
            } else {
                it
            }
        }
    }

    fun decreaseQuantity(item: CartItem) {
        // ✅ Créer une nouvelle liste avec l'item modifié ou supprimé
        if (item.quantity > 1) {
            _cartItems.value = _cartItems.value.map {
                if (it.product.id == item.product.id) {
                    it.copy(quantity = it.quantity - 1)
                } else {
                    it
                }
            }
        } else {
            removeItem(item)
        }
    }

    fun removeItem(item: CartItem) {
        _cartItems.value = _cartItems.value.filter { it.product.id != item.product.id }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun totalPrice(): Double =
        _cartItems.value.sumOf { it.product.price * it.quantity }
}