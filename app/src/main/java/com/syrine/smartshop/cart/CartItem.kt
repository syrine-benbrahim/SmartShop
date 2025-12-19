package com.syrine.smartshop.cart

import com.syrine.smartshop.product.Product

data class CartItem(
    val product: Product,
    var quantity: Int = 1
)
