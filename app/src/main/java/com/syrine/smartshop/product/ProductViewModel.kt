package com.syrine.smartshop.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ProductState {
    object Idle : ProductState()
    object Loading : ProductState()
    object Success : ProductState()
    data class Error(val message: String) : ProductState()
}

class ProductViewModel(
    private val repo: ProductRepository = ProductRepository()
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _state = MutableStateFlow<ProductState>(ProductState.Idle)
    val state: StateFlow<ProductState> = _state

    private var listener: ListenerRegistration? = null

    init {
        listener = repo.listenProducts { list ->
            _products.value = list
        }
    }

    fun addProduct(
        name: String,
        description: String,
        price: Double,
        quantity: Int,
        imageUrl: String
    ) {
        viewModelScope.launch {
            try {
                _state.value = ProductState.Loading
                val product = Product(
                    name = name,
                    description = description,
                    price = price,
                    quantity = quantity,
                    imageUrl = imageUrl
                )
                val id = repo.addProduct(product)
                repo.updateProduct(id, mapOf("id" to id))
                _state.value = ProductState.Success
            } catch (e: Exception) {
                _state.value = ProductState.Error(e.message ?: "Error adding product")
            }
        }
    }

    fun updateProduct(
        id: String,
        name: String,
        description: String,
        price: Double,
        quantity: Int,
        imageUrl: String
    ) {
        viewModelScope.launch {
            try {
                _state.value = ProductState.Loading
                val updated = mapOf(
                    "name" to name,
                    "description" to description,
                    "price" to price,
                    "quantity" to quantity,
                    "imageUrl" to imageUrl
                )
                repo.updateProduct(id, updated)
                _state.value = ProductState.Success
            } catch (e: Exception) {
                _state.value = ProductState.Error(e.message ?: "Error updating product")
            }
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            try {
                _state.value = ProductState.Loading
                repo.deleteProduct(id)
                _state.value = ProductState.Success
            } catch (e: Exception) {
                _state.value = ProductState.Error(e.message ?: "Error deleting product")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
    fun decreaseStockAfterOrder(cartItems: List<com.syrine.smartshop.cart.CartItem>) {
        viewModelScope.launch {
            try {
                _state.value = ProductState.Loading

                cartItems.forEach { item ->
                    repo.decreaseProductQuantity(
                        productId = item.product.id,
                        quantityToRemove = item.quantity
                    )
                }

                _state.value = ProductState.Success
            } catch (e: Exception) {
                _state.value = ProductState.Error(e.message ?: "Stock update failed")
            }
        }
    }

}
