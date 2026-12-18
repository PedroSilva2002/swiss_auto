package com.example.swiss_auto.ui.panier

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.swiss_auto.R
import com.example.swiss_auto.data.Product
import com.example.swiss_auto.ui.accueil.*
import com.example.swiss_auto.ui.catalogue.prixCatalogue
import com.example.swiss_auto.ui.catalogue.productIcon
import com.example.swiss_auto.ui.theme.Border
import com.example.swiss_auto.ui.theme.CardSurface
import com.example.swiss_auto.ui.theme.IconBackground
import com.example.swiss_auto.ui.theme.Muted
import com.example.swiss_auto.ui.theme.SwissRed

internal enum class CartStep { Cart, Review, Confirmed }

@Composable
internal fun PanierScreen(
    step: CartStep,
    products: List<Product>,
    productIds: List<String>,
    vehicle: Vehicle?,
    onExplore: () -> Unit,
    onRemove: (String) -> Unit,
    onReview: () -> Unit,
    onReturn: () -> Unit,
    onPay: () -> Unit,
) {
    BackHandler(enabled = step != CartStep.Cart, onBack = onReturn)
    val lines = remember(products, productIds) { cartLines(products, productIds) }
    val reviewing = step == CartStep.Review

    if (lines.isEmpty()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            if (step == CartStep.Confirmed) {
                CartTitle("Commande confirmée")
                CartIllustration(confirmed = true)
                HomeText(
                    "Merci pour votre commande", 22, Modifier.fillMaxWidth(),
                    bold = true, lineHeight = 26, align = TextAlign.Center,
                )
                Spacer(Modifier.height(126.dp))
                CartButton("Retour au panier", onReturn)
            } else {
                CartTitle("Mon panier")
                CartIllustration(confirmed = false)
                EmptyCart(onExplore)
            }
            Spacer(Modifier.height(16.dp))
        }
        return
    }

    val total = prixCatalogue(lines.sumOf { it.subtotal }, "CHF")
    key(step) {
        CartSummary(lines, vehicle, reviewing, total, onRemove, onReview, onReturn, onPay)
    }
}

@Composable
private fun CartSummary(
    lines: List<CartLine>,
    vehicle: Vehicle?,
    reviewing: Boolean,
    total: String,
    onRemove: (String) -> Unit,
    onReview: () -> Unit,
    onReturn: () -> Unit,
    onPay: () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = maxHeight
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = viewport)) {
            if (reviewing) {
                Spacer(Modifier.height(14.dp))
                HomeText("Récapitulatif de commande", 25, bold = true, lineHeight = 32)
                Spacer(Modifier.height(28.dp))
            } else {
                CartTitle("Mon panier")
                Spacer(Modifier.height(14.dp))
            }
            HomeText("Articles sélectionnés", 14, bold = true, lineHeight = 20)
            Spacer(Modifier.height(9.dp))
            val reservedHeight = if (reviewing) 304.dp else 292.dp
            Column(
                Modifier.fillMaxWidth().height((viewport - reservedHeight).coerceAtLeast(138.dp))
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                lines.forEach { line ->
                    CartCard(line, vehicle, reviewing, onRemove)
                }
            }
            Spacer(Modifier.height(if (reviewing) 28.dp else 19.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Border))
            Spacer(Modifier.height(15.dp))
            Row(Modifier.fillMaxWidth()) {
                HomeText("Total", 20, Modifier.weight(1f), bold = true, lineHeight = 27)
                HomeText(total, 20, bold = true, lineHeight = 27)
            }
            if (reviewing) {
                Spacer(Modifier.height(1.dp))
                CartButton("Payer $total", onPay)
                Spacer(Modifier.height(14.dp))
                CartButton("Retour au panier", onReturn, outlined = true)
            } else {
                Spacer(Modifier.height(15.dp))
                CartButton("Passer commande", onReview)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CartTitle(title: String) {
    Spacer(Modifier.height(14.dp))
    HomeText(title, 29, bold = true, lineHeight = 34)
}

@Composable
private fun ColumnScope.CartIllustration(confirmed: Boolean) {
    Spacer(Modifier.height(70.dp))
    Box(
        Modifier.align(Alignment.CenterHorizontally).size(112.dp).background(CardSurface, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(72.dp).background(IconBackground, CircleShape))
        if (confirmed) {
            Icon(painterResource(R.drawable.cart_check), null, Modifier.size(36.dp), tint = SwissRed)
        } else {
            DesignIcon(R.drawable.ic_panier_vide)
        }
    }
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun CartButton(label: String, onClick: () -> Unit, outlined: Boolean = false) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
            .background(if (outlined) CardSurface else SwissRed)
            .border(1.dp, SwissRed, shape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HomeText(label, 15, bold = true, color = if (outlined) SwissRed else Color.White)
    }
}

@Composable
private fun CartCard(line: CartLine, vehicle: Vehicle?, reviewing: Boolean, onRemove: (String) -> Unit) {
    val product = line.product
    val compatibility = if (vehicle != null && vehicle.id in product.compatibleVehicleIds) {
        "Pour ${vehicle.name} ${vehicle.year}"
    } else {
        "Vérifier compatibilité"
    }
    val shape = RoundedCornerShape(12.dp)
    Box(Modifier.fillMaxWidth().background(CardSurface, shape).border(1.dp, Border, shape)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 128.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(86.dp).background(IconBackground, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                DesignIcon(productIcon(product))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f).padding(top = 12.dp, bottom = if (reviewing) 15.dp else 8.dp)) {
                HomeText(
                    product.name, 15,
                    Modifier.padding(end = if (reviewing) 0.dp else 36.dp)
                        .heightIn(min = if (reviewing) 18.dp else 36.dp),
                    bold = true, lineHeight = 18,
                )
                Spacer(Modifier.height(3.dp))
                HomeText(product.brand, 12, color = Muted)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(painterResource(R.drawable.cart_check), null, Modifier.size(12.dp), tint = Muted)
                    Spacer(Modifier.width(4.dp))
                    HomeText(compatibility, 12, color = Muted)
                }
                Spacer(Modifier.height(if (reviewing) 28.dp else 16.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    val amount = if (reviewing) line.subtotal else product.priceMinorUnits
                    HomeText(prixCatalogue(amount, product.currency), 17, Modifier.weight(1f), bold = true, lineHeight = 20)
                    if (!reviewing) {
                        HomeText("x${line.quantity}", 17, bold = true, lineHeight = 20)
                    }
                }
            }
        }
        if (!reviewing) {
            IconButton(
                onClick = { onRemove(product.id) },
                modifier = Modifier.align(Alignment.TopEnd).size(48.dp),
            ) {
                Icon(
                    painterResource(R.drawable.ic_vehicle_delete),
                    "Retirer ${product.name}",
                    tint = Muted,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.EmptyCart(onExplore: () -> Unit) {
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
}
