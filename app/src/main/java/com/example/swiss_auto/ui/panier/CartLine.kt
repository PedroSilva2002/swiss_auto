package com.example.swiss_auto.ui.panier

import com.example.swiss_auto.data.Product

internal data class CartLine(val product: Product, val quantity: Int) {
    val subtotal = product.priceMinorUnits * quantity
}

internal fun removeCartProduct(productIds: List<String>, productId: String): ArrayList<String> =
    productIds.filterTo(arrayListOf()) { it != productId }

internal fun cartLines(products: List<Product>, productIds: List<String>): List<CartLine> {
    val quantities = productIds.groupingBy { it }.eachCount()
    return products.mapNotNull { product ->
        quantities[product.id]?.let { CartLine(product, it) }
    }
}
