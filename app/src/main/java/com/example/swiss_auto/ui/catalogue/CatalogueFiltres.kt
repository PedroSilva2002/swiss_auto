package com.example.swiss_auto.ui.catalogue

import com.example.swiss_auto.data.Product

// Les pièces viennent du fichier products.json déjà présent dans le projet.
internal fun filtrerProduits(
    produits: List<Product>,
    categorieId: String?,
    recherche: String,
    vehiculeId: String?,
    marque: String,
    tri: String
): List<Product> {
    val resultats = produits.filter { produit ->
        (categorieId == null || produit.categoryId == categorieId) &&
            (vehiculeId == null || vehiculeId in produit.compatibleVehicleIds) &&
            (marque.isEmpty() || produit.brand == marque) &&
            (produit.name.contains(recherche.trim(), ignoreCase = true) ||
                produit.brand.contains(recherche.trim(), ignoreCase = true) ||
                produit.id.contains(recherche.trim(), ignoreCase = true))
    }
    return when (tri) {
        "Prix croissant" -> resultats.sortedBy { it.priceMinorUnits }
        "Prix décroissant" -> resultats.sortedByDescending { it.priceMinorUnits }
        "Nom A-Z" -> resultats.sortedBy { it.name }
        else -> resultats
    }
}

internal fun prixCatalogue(centimes: Int, monnaie: String): String {
    val francs = centimes / 100
    val reste = centimes % 100
    return "$francs.${if (reste < 10) "0$reste" else reste.toString()} $monnaie"
}
