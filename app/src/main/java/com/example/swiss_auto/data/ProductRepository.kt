package com.example.swiss_auto.data

import android.content.res.AssetManager
import org.json.JSONArray

data class Product(
    val id: String,
    val categoryId: String,
    val name: String,
    val brand: String,
    val priceMinorUnits: Int,
    val currency: String,
    val compatibleVehicleIds: List<String>,
)

class ProductRepository(private val assets: AssetManager) {
    fun loadProducts(): List<Product> {
        val json = assets.open("products.json").bufferedReader().use { it.readText() }
        val entries = JSONArray(json)
        return List(entries.length()) { index ->
            val entry = entries.getJSONObject(index)
            val vehicles = entry.getJSONArray("compatibleVehicleIds")
            Product(
                id = entry.getString("id"),
                categoryId = entry.getString("categoryId"),
                name = entry.getString("name"),
                brand = entry.getString("brand"),
                priceMinorUnits = entry.getInt("priceMinorUnits"),
                currency = entry.getString("currency"),
                compatibleVehicleIds = List(vehicles.length()) { vehicles.getString(it) },
            )
        }
    }
}
