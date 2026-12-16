package com.example.swiss_auto.ui.catalogue

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.swiss_auto.R
import com.example.swiss_auto.data.Product
import com.example.swiss_auto.ui.accueil.DesignIcon
import com.example.swiss_auto.ui.accueil.SearchField
import com.example.swiss_auto.ui.accueil.Vehicle
import com.example.swiss_auto.ui.accueil.categories

private val rouge = Color(0xFFC8102E)
private val noir = Color(0xFF20242A)
private val gris = Color(0xFF545B65)
private val grisClair = Color(0xFFF4F5F7)
private val fondIcone = Color(0xFFE8EBEF)
private val bordure = Color(0xFFDCE0E5)

@Composable
internal fun ColumnScope.CatalogueScreen(
    produits: List<Product>,
    categorieId: String?,
    recherche: String,
    vehicule: Vehicle?,
    marque: String,
    tri: String,
    onCategorie: (String?) -> Unit,
    onRecherche: (String) -> Unit,
    onMarque: (String) -> Unit,
    onTri: (String) -> Unit,
    onVehicule: () -> Unit,
    onCodeBarres: () -> Unit,
    onRetour: () -> Unit,
    onAjouter: (Product) -> Unit
) {
    val categorie = categories.find { it.id == categorieId }
    val titre = categorie?.label ?: "Catalogue"
    val resultats = filtrerProduits(produits, categorieId, recherche, vehicule?.id, marque, tri)
    var afficherFiltres by remember { mutableStateOf(false) }
    var afficherTri by remember { mutableStateOf(false) }

    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp, 44.dp).clickable { onRetour() }, contentAlignment = Alignment.CenterStart) {
            Text("<", fontSize = 22.sp, color = gris)
        }
        Spacer(Modifier.width(4.dp))
        Text(titre, fontSize = 29.sp, fontWeight = FontWeight.Bold, color = noir)
    }
    if (categorie == null) {
        Spacer(Modifier.height(10.dp))
        Text(
            if (vehicule == null) "Toutes les pièces du catalogue" else "Pièces compatibles avec votre véhicule",
            fontSize = 14.sp, color = gris
        )
    }
    Spacer(Modifier.height(if (categorie == null) 12.dp else 24.dp))
    SearchField(
        recherche, onRecherche, {}, onCodeBarres,
        placeholder = if (categorie == null) "Rechercher une pièce, une référence..." else "Rechercher dans $titre..."
    )
    Spacer(Modifier.height(12.dp))
    SelecteurVehicule(vehicule, onVehicule)
    Spacer(Modifier.height(12.dp))
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoutonCategorie("Toutes", categorieId == null) { onCategorie(null) }
        categories.forEach { cat ->
            BoutonCategorie(cat.label, categorieId == cat.id) { onCategorie(cat.id) }
        }
    }
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (categorie != null) "Pièces disponibles" else if (vehicule != null) "Pièces compatibles" else "Toutes les pièces",
            modifier = Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = noir
        )
        Box {
            BoutonOption(if (marque.isEmpty()) "Filtres" else "Filtres •", R.drawable.catalogue_filtres) { afficherFiltres = true }
            DropdownMenu(expanded = afficherFiltres, onDismissRequest = { afficherFiltres = false }) {
                DropdownMenuItem(text = { Text("Toutes les marques") }, onClick = {
                    onMarque("")
                    afficherFiltres = false
                })
                produits.map { it.brand }.distinct().forEach { nom ->
                    DropdownMenuItem(text = { Text(nom) }, onClick = {
                        onMarque(nom)
                        afficherFiltres = false
                    })
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        Box {
            BoutonOption(if (tri == "") "Trier" else "Trier •", R.drawable.catalogue_trier) { afficherTri = true }
            DropdownMenu(expanded = afficherTri, onDismissRequest = { afficherTri = false }) {
                listOf("Ordre du catalogue", "Prix croissant", "Prix décroissant", "Nom A-Z").forEach { choix ->
                    DropdownMenuItem(text = { Text(choix) }, onClick = {
                        onTri(if (choix == "Ordre du catalogue") "" else choix)
                        afficherTri = false
                    })
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    // Seule la liste des pièces défile : les filtres restent visibles.
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (resultats.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                if (vehicule != null) "Aucune pièce compatible" else "Aucune pièce trouvée",
                fontSize = 19.sp, fontWeight = FontWeight.Bold, color = noir
            )
            Text(
                if (vehicule != null) "Aucun résultat pour la ${vehicule.name} dans le catalogue de démonstration."
                else "Essayez une autre recherche ou modifiez les filtres.",
                fontSize = 14.sp, color = gris
            )
        }
        resultats.forEach { produit ->
            CarteProduit(produit, vehicule) { onAjouter(produit) }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun SelecteurVehicule(vehicule: Vehicle?, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, bordure)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 54.dp).padding(horizontal = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Card(shape = RoundedCornerShape(9.dp), colors = CardDefaults.cardColors(containerColor = fondIcone)) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                    DesignIcon(R.drawable.ic_accueil_car)
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("Votre véhicule", fontSize = 11.sp, color = gris, lineHeight = 13.sp)
                Text(vehicule?.name ?: "Aucun véhicule sélectionné", fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, color = noir, lineHeight = 16.sp)
                if (vehicule != null) {
                    Text(vehicule.details, fontSize = 12.sp, color = gris, lineHeight = 14.sp)
                }
            }
            DesignIcon(R.drawable.ic_accueil_vehicle_chevron)
        }
    }
}

@Composable
private fun BoutonCategorie(titre: String, selectionne: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(if (titre == "Climatisation") 92.dp else 76.dp).height(34.dp).clickable { onClick() },
        shape = RoundedCornerShape(11.dp),
        colors = CardDefaults.cardColors(containerColor = if (selectionne) rouge else grisClair)
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(titre, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                color = if (selectionne) Color.White else noir)
        }
    }
}

@Composable
private fun BoutonOption(titre: String, icone: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.height(30.dp).clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFAFA)),
        border = BorderStroke(1.dp, bordure)
    ) {
        Row(Modifier.fillMaxHeight().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            DesignIcon(icone)
            Spacer(Modifier.width(5.dp))
            Text(titre, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = noir)
        }
    }
}

@Composable
private fun CarteProduit(produit: Product, vehicule: Vehicle?, onAjouter: () -> Unit) {
    val icone = productIcon(produit)
    Card(
        modifier = Modifier.fillMaxWidth().heightIn(min = 128.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = grisClair)
    ) {
        Row(Modifier.fillMaxWidth().heightIn(min = 128.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = fondIcone)) {
                Box(Modifier.size(86.dp), contentAlignment = Alignment.Center) { DesignIcon(icone) }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).height(104.dp)) {
                Text(produit.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = noir, lineHeight = 18.sp)
                Text(produit.brand, fontSize = 12.sp, color = gris, lineHeight = 14.sp)
                if (vehicule != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        if (vehicule.id == "toyota-corolla-2020") "✓  Compatibilité simulée" else "✓  Pour ${vehicule.name} ${vehicule.year}",
                        fontSize = 12.sp, color = gris, lineHeight = 14.sp
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(prixCatalogue(produit.priceMinorUnits, produit.currency),
                        modifier = Modifier.weight(1f), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = noir)
                    Card(
                        modifier = Modifier.size(34.dp).clickable { onAjouter() },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = rouge)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            DesignIcon(R.drawable.catalogue_plus, "Ajouter ${produit.name} au panier")
                        }
                    }
                }
            }
        }
    }
}

internal fun productIcon(produit: Product): Int = when (produit.id) {
    "front-brake-pads" -> R.drawable.catalogue_plaquettes
    "engine-oil-5w30" -> R.drawable.catalogue_huile
    "engine-air-filter" -> R.drawable.catalogue_filtre_air
    "spark-plug" -> R.drawable.catalogue_bougie
    else -> R.drawable.catalogue_disque
}
