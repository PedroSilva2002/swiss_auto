package com.example.swiss_auto

import com.example.swiss_auto.data.Product
import com.example.swiss_auto.ui.catalogue.prixCatalogue
import com.example.swiss_auto.ui.panier.cartLines
import com.example.swiss_auto.ui.panier.removeCartProduct
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartTest {
    private val discs = Product("front-brake-discs", "freinage", "Disques", "Brembo", 18990, "CHF", emptyList())
    private val oil = Product("engine-oil-5w30", "vidange", "Huile", "Castrol EDGE", 5490, "CHF", emptyList())
    private val products = listOf(discs, oil)

    @Test
    fun repeatedItemsShareOneLineAndAreIncludedInTotal() {
        val lines = cartLines(products, listOf(discs.id, oil.id, discs.id))
        assertEquals(2, lines.size)
        val brakes = lines.single { it.product == discs }
        assertEquals(2, brakes.quantity)
        assertEquals(37980, brakes.subtotal)
        assertEquals("434.70 CHF", prixCatalogue(lines.sumOf { it.subtotal }, "CHF"))
    }

    @Test
    fun removalClearsAllUnitsOfOneProduct() {
        val remaining = removeCartProduct(listOf(discs.id, oil.id, discs.id), discs.id)
        assertEquals(listOf(oil.id), remaining)
        assertTrue(removeCartProduct(remaining, oil.id).isEmpty())
    }

    @Test
    fun emptyCartHasNoLines() {
        assertTrue(cartLines(products, emptyList()).isEmpty())
    }

    @Test
    fun unavailableProductsAreExcluded() {
        val lines = cartLines(products, listOf("unavailable", oil.id))
        assertEquals(oil, lines.single().product)
        assertEquals(5490, lines.single().subtotal)
    }
}
