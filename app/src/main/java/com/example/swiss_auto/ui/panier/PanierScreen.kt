package com.example.swiss_auto.ui.panier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.swiss_auto.R
import com.example.swiss_auto.data.Product
import com.example.swiss_auto.ui.catalogue.prixCatalogue
import com.example.swiss_auto.ui.accueil.CatalogueButton
import com.example.swiss_auto.ui.accueil.DesignIcon
import com.example.swiss_auto.ui.accueil.HomeText
import com.example.swiss_auto.ui.accueil.IconBackground
import com.example.swiss_auto.ui.accueil.Muted
import com.example.swiss_auto.ui.accueil.Tile

@Composable
internal fun ColumnScope.PanierScreen(onExplore: () -> Unit, produitsAjoutes: List<Product> = emptyList()) {
    Spacer(Modifier.height(14.dp))
    HomeText("Mon panier", 29, bold = true, lineHeight = 34)
    Spacer(Modifier.height(5.dp))
    HomeText("Retrouvez vos pièces sélectionnées", 14, color = Muted)
    // Raccord minimal avec le catalogue : le panier vide reste inchangé.
    if (produitsAjoutes.isNotEmpty()) {
        Spacer(Modifier.height(20.dp))
        produitsAjoutes.distinctBy { it.id }.forEach { produit ->
            val quantite = produitsAjoutes.count { it.id == produit.id }
            HomeText("$quantite × ${produit.name}", 16, bold = true)
            HomeText(prixCatalogue(produit.priceMinorUnits * quantite, produit.currency), 14, color = Muted)
            Spacer(Modifier.height(12.dp))
        }
        HomeText("Total : ${prixCatalogue(produitsAjoutes.sumOf { it.priceMinorUnits }, "CHF")}", 18, bold = true)
        Spacer(Modifier.height(20.dp))
        CatalogueButton("Explorer le catalogue", onClick = onExplore)
        Spacer(Modifier.height(16.dp))
        return
    }
    Spacer(Modifier.height(70.dp))
    Box(
        Modifier.align(Alignment.CenterHorizontally).size(112.dp).background(Tile, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(72.dp).background(IconBackground, CircleShape))
        DesignIcon(R.drawable.ic_panier_vide)
    }
    Spacer(Modifier.height(20.dp))
    Column(
        Modifier.align(Alignment.CenterHorizontally).widthIn(max = 296.dp).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        HomeText("Votre panier est vide", 22, bold = true, lineHeight = 26, align = TextAlign.Center)
        HomeText(
            "Vous n'avez pas encore ajouté de pièces à votre panier.",
            14, Modifier.widthIn(max = 258.dp), color = Muted, align = TextAlign.Center,
        )
        HomeText(
            "Explorez notre catalogue pour trouver les pièces adaptées à votre véhicule.",
            14, Modifier.widthIn(max = 274.dp), color = Muted, align = TextAlign.Center,
        )
    }
    Spacer(Modifier.height(42.dp))
    CatalogueButton("Explorer le catalogue", onClick = onExplore)
    Spacer(Modifier.height(16.dp))
}
