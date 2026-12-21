package com.example.swiss_auto.ui.accueil

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.swiss_auto.R
import com.example.swiss_auto.data.ProductRepository
import com.example.swiss_auto.ui.panier.PanierScreen
import com.example.swiss_auto.ui.panier.CartStep
import com.example.swiss_auto.ui.panier.removeCartProduct
import com.example.swiss_auto.ui.catalogue.CatalogueScreen
import com.example.swiss_auto.ui.theme.AppBackground
import com.example.swiss_auto.ui.theme.Border
import com.example.swiss_auto.ui.theme.Burgundy
import com.example.swiss_auto.ui.theme.CardSurface
import com.example.swiss_auto.ui.theme.IconBackground
import com.example.swiss_auto.ui.theme.Ink
import com.example.swiss_auto.ui.theme.Muted
import com.example.swiss_auto.ui.theme.SwissRed

private val VehicleBackground = Color(0xFF34262B)
private val VehicleIconBackground = Color(0xFF58313E)
private val VehicleAccent = Color(0xFFEED4DA)

internal data class Category(val id: String, val label: String, @DrawableRes val icon: Int)

internal val categories = listOf(
    Category("freinage", "Freinage", R.drawable.ic_accueil_brakes),
    Category("vidange", "Vidange", R.drawable.ic_accueil_oil),
    Category("suspension", "Suspension", R.drawable.ic_accueil_suspension),
    Category("electricite", "Électricité", R.drawable.ic_accueil_electrical),
    Category("distribution", "Distribution", R.drawable.ic_accueil_timing),
    Category("filtres", "Filtres", R.drawable.ic_accueil_filters),
    Category("allumage", "Allumage", R.drawable.ic_accueil_ignition),
    Category("climatisation", "Climatisation", R.drawable.ic_accueil_climate),
)

internal data class Vehicle(
    val id: String, val make: String, val model: String, val year: String, val engine: String,
) {
    val name get() = "$make $model"
    val details get() = "$year · $engine"
}

private val vehicles = listOf(
    Vehicle("lexus-is-f-2008", "Lexus", "IS F", "2008", "5.0 V8"),
    Vehicle("toyota-corolla-2020", "Toyota", "Corolla", "2020", "1.8 Hybride"),
)

private enum class Panel { Notifications, Barcode }
private const val ACCUEIL_ROUTE = "accueil"
private const val CART_ROUTE = "panier"
private const val CATALOGUE_ROUTE = "catalogue"
private const val VEHICLES_ROUTE = "vehicules"
private const val ADD_VEHICLE_ROUTE = "vehicules/ajouter"

@Composable
fun AccueilScreen() {
    var query by rememberSaveable { mutableStateOf("") }
    var vehicleId by rememberSaveable { mutableStateOf<String?>(null) }
    var categoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var search by rememberSaveable { mutableStateOf("") }
    var marque by rememberSaveable { mutableStateOf("") }
    var tri by rememberSaveable { mutableStateOf("") }
    var panierIds by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var cartStep by rememberSaveable { mutableStateOf(CartStep.Cart) }
    val assets = LocalContext.current.assets
    val produits = remember(assets) { ProductRepository(assets).loadProducts() }
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val cartActive = backStackEntry?.destination?.route == CART_ROUTE
    val catalogueActive = backStackEntry?.destination?.route == CATALOGUE_ROUTE
    var savedVehicleIds by rememberSaveable { mutableStateOf(arrayListOf(vehicles.first().id)) }
    val vehicle = vehicles.find { it.id == vehicleId }
    val focus = LocalFocusManager.current

    fun goHome() {
        navController.popBackStack(ACCUEIL_ROUTE, inclusive = false)
    }

    fun openVehicles() {
        focus.clearFocus()
        navController.navigate(VEHICLES_ROUTE) { launchSingleTop = true }
    }

    fun openCatalogue(category: String? = null, term: String = "") {
        focus.clearFocus()
        categoryId = category
        search = term.trim()
        marque = ""
        tri = ""
        navController.navigate(CATALOGUE_ROUTE) {
            popUpTo(ACCUEIL_ROUTE)
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = AppBackground,
        contentColor = Ink,
        bottomBar = {
            HomeNavigation(
                cartActive = cartActive,
                catalogueActive = catalogueActive,
                nombreArticles = panierIds.size,
                onHome = ::goHome,
                onCatalogue = { if (!catalogueActive) openCatalogue() },
                onCart = {
                    cartStep = CartStep.Cart
                    if (!cartActive) {
                        focus.clearFocus()
                        navController.navigate(CART_ROUTE) {
                            popUpTo(ACCUEIL_ROUTE)
                            launchSingleTop = true
                        }
                    }
                },
            )
        },
    ) { insets ->
        NavHost(
            navController = navController,
            startDestination = ACCUEIL_ROUTE,
            modifier = Modifier.fillMaxSize().padding(insets),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
        ) {
            composable(ACCUEIL_ROUTE) {
                PageContent(::goHome, onNotifications = { panel = Panel.Notifications }) {
                    AccueilContent(
                        query = query,
                        onQueryChange = { query = it },
                        vehicle = vehicle,
                        onVehicle = ::openVehicles,
                        onCatalogue = ::openCatalogue,
                        onBarcode = { panel = Panel.Barcode },
                    )
                }
            }
            composable(CATALOGUE_ROUTE) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(12.dp))
                    SwissAutoHeader(::goHome, onNotifications = { panel = Panel.Notifications })
                    CatalogueScreen(
                        produits = produits,
                        categorieId = categoryId,
                        recherche = search,
                        vehicule = vehicle,
                        marque = marque,
                        tri = tri,
                        onCategorie = { categoryId = it },
                        onRecherche = { search = it },
                        onMarque = { marque = it },
                        onTri = { tri = it },
                        onVehicule = ::openVehicles,
                        onCodeBarres = { panel = Panel.Barcode },
                        onRetour = { focus.clearFocus(); navController.popBackStack() },
                        onAjouter = { panierIds = ArrayList(panierIds + it.id) }
                    )
                }
            }
            composable(CART_ROUTE) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(12.dp))
                    SwissAutoHeader(::goHome, onNotifications = { panel = Panel.Notifications })
                    PanierScreen(
                        step = cartStep,
                        products = produits,
                        productIds = panierIds,
                        vehicle = vehicle,
                        onExplore = { openCatalogue() },
                        onRemove = { id -> panierIds = removeCartProduct(panierIds, id) },
                        onReview = { cartStep = CartStep.Review },
                        onReturn = { cartStep = CartStep.Cart },
                        onPay = {
                            panierIds = arrayListOf()
                            cartStep = CartStep.Confirmed
                        }
                    )
                }
            }
            composable(VEHICLES_ROUTE) {
                PageContent(::goHome, onNotifications = { panel = Panel.Notifications }) {
                    VehiclePicker(
                        savedVehicles = vehicles.filter { it.id in savedVehicleIds },
                        selectedId = vehicleId,
                        onSelect = {
                            vehicleId = it.id
                            navController.popBackStack()
                        },
                        onRemove = {
                            savedVehicleIds = ArrayList(savedVehicleIds - it.id)
                            if (vehicleId == it.id) vehicleId = null
                        },
                        onAdd = { navController.navigate(ADD_VEHICLE_ROUTE) { launchSingleTop = true } },
                    )
                }
            }
            composable(ADD_VEHICLE_ROUTE) {
                PageContent(::goHome, onNotifications = { panel = Panel.Notifications }) {
                    AddVehicle(
                        candidates = vehicles.filter { it.id !in savedVehicleIds },
                        onSave = {
                            savedVehicleIds = ArrayList(savedVehicleIds + it.id)
                            navController.popBackStack()
                        },
                        onCancel = { navController.popBackStack() },
                    )
                }
            }
        }
    }

    when (panel) {
        Panel.Notifications -> MessageDialog("Notifications", "Aucune notification.") { panel = null }
        Panel.Barcode -> MessageDialog(
            "Code-barres",
            "Saisissez la référence de la pièce dans le champ de recherche.",
        ) { panel = null }
        null -> Unit
    }
}

@Composable
private fun PageContent(
    onHome: () -> Unit,
    onNotifications: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        SwissAutoHeader(onHome, onNotifications)
        content()
    }
}

@Composable
private fun AccueilContent(
    query: String,
    onQueryChange: (String) -> Unit,
    vehicle: Vehicle?,
    onVehicle: () -> Unit,
    onCatalogue: (String?, String) -> Unit,
    onBarcode: () -> Unit,
) {
    Spacer(Modifier.height(24.dp))
    Text(
        text = buildAnnotatedString {
            append("Trouvez les pièces\n")
            withStyle(SpanStyle(color = Burgundy)) { append("pour votre voiture") }
        },
        modifier = Modifier.semantics { heading() },
        style = TextStyle(
            color = Ink,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 38.sp,
            letterSpacing = (-0.8).sp,
        ),
    )
    Spacer(Modifier.height(20.dp))
    SearchField(query, onQueryChange, { onCatalogue(null, query) }, onBarcode)

    Spacer(Modifier.height(12.dp))
    VehicleCard(vehicle, onVehicle)

    Spacer(Modifier.height(20.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        HomeText(
            "Catégories populaires", 20, Modifier.weight(1f).semantics { heading() },
            bold = true, lineHeight = 24,
        )
        Row(
            Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(10.dp))
                .clickable(role = Role.Button) { onCatalogue(null, "") }.padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeText("Voir tout", 13, bold = true, color = Burgundy)
            Spacer(Modifier.width(4.dp))
            Icon(painterResource(R.drawable.ic_accueil_category_chevron), null, tint = Burgundy)
        }
    }

    Spacer(Modifier.height(6.dp))
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 700.dp) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            categories.chunked(columns).forEach { row ->
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { category ->
                        CategoryCard(category, Modifier.weight(1f)) { onCatalogue(category.id, "") }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(20.dp))
}

@Composable
internal fun CatalogueButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().height(48.dp)
            .clip(RoundedCornerShape(12.dp)).background(SwissRed)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HomeText(label, 15, bold = true, color = Color.White)
        DesignIcon(
            R.drawable.ic_accueil_catalogue_arrow,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 17.dp),
        )
    }
}

@Composable
private fun SwissAutoHeader(onHome: () -> Unit, onNotifications: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(32.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.clickable(role = Role.Button, onClick = onHome), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).background(SwissRed, RoundedCornerShape(7.dp)),
                contentAlignment = Alignment.Center,
            ) {
                DesignIcon(R.drawable.ic_accueil_swiss_cross)
            }
            Spacer(Modifier.width(8.dp))
            HomeText("SwissAuto", 22, bold = true)
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(32.dp).clickable(role = Role.Button, onClick = onNotifications),
            contentAlignment = Alignment.Center,
        ) {
            DesignIcon(R.drawable.ic_accueil_notifications, "Notifications")
        }
    }
}

@Composable
private fun VehiclePicker(
    savedVehicles: List<Vehicle>,
    selectedId: String?,
    onSelect: (Vehicle) -> Unit,
    onRemove: (Vehicle) -> Unit,
    onAdd: () -> Unit,
) {
    Spacer(Modifier.height(24.dp))
    HomeText("Choisir votre véhicule", 29, bold = true, lineHeight = 36)
    Spacer(Modifier.height(28.dp))
    val shape = RoundedCornerShape(12.dp)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (savedVehicles.isEmpty()) {
            HomeText("Aucun véhicule enregistré", 16, color = Muted, lineHeight = 22)
        }
        savedVehicles.forEach { vehicle ->
            Row(
                Modifier.fillMaxWidth().heightIn(min = 62.dp).clip(shape)
                    .background(CardSurface).border(1.dp, Border, shape),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.weight(1f).heightIn(min = 62.dp)
                        .selectable(vehicle.id == selectedId, role = Role.RadioButton) { onSelect(vehicle) }
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(40.dp).background(IconBackground, RoundedCornerShape(9.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        DesignIcon(R.drawable.ic_accueil_car)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HomeText(vehicle.name, 14, bold = true)
                        HomeText(vehicle.details, 12, color = Muted)
                    }
                    if (vehicle.id == selectedId) HomeText("✓", 20, bold = true, color = SwissRed)
                }
                IconButton(onClick = { onRemove(vehicle) }) {
                    Icon(
                        painterResource(R.drawable.ic_vehicle_delete),
                        contentDescription = "Supprimer ${vehicle.name}",
                        tint = SwissRed,
                    )
                }
            }
        }
        VehicleAction("+ Ajouter un véhicule", primary = true, onClick = onAdd)
    }
}

@Composable
private fun AddVehicle(candidates: List<Vehicle>, onSave: (Vehicle) -> Unit, onCancel: () -> Unit) {
    var candidateId by rememberSaveable { mutableStateOf(candidates.lastOrNull()?.id) }
    var showMakes by remember { mutableStateOf(false) }
    val candidate = candidates.find { it.id == candidateId }
    Spacer(Modifier.height(14.dp))
    HomeText("Ajouter un véhicule", 29, bold = true, lineHeight = 38)
    Spacer(Modifier.height(20.dp))
    if (candidate == null) {
        HomeText("Tous les véhicules disponibles sont déjà enregistrés.", 16, color = Muted)
        Spacer(Modifier.height(12.dp))
    } else {
        Box {
            VehicleField("Marque", candidate.make, if (candidates.size > 1) {
                { showMakes = true }
            } else null)
            DropdownMenu(expanded = showMakes, onDismissRequest = { showMakes = false }) {
                candidates.forEach { option ->
                    DropdownMenuItem(text = { Text(option.make) }, onClick = {
                        candidateId = option.id
                        showMakes = false
                    })
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        VehicleField("Modèle", candidate.model)
        Spacer(Modifier.height(11.dp))
        VehicleField("Année", candidate.year)
        Spacer(Modifier.height(11.dp))
        VehicleField("Motorisation", candidate.engine)
        Spacer(Modifier.height(29.dp))
        VehicleAction("Enregistrer", primary = true) { onSave(candidate) }
        Spacer(Modifier.height(12.dp))
    }
    VehicleAction("Annuler", primary = false, onClick = onCancel)
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun VehicleField(label: String, value: String, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(11.dp)
    Column {
        HomeText(label, 14, bold = true, lineHeight = 20)
        Spacer(Modifier.height(3.dp))
        Row(
            Modifier.fillMaxWidth().heightIn(min = 44.dp).clip(shape).border(1.dp, Border, shape)
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HomeText(value, 16, Modifier.weight(1f))
            if (onClick != null) DesignIcon(R.drawable.ic_accueil_vehicle_chevron)
        }
    }
}

@Composable
private fun VehicleAction(label: String, primary: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
            .then(if (primary) Modifier.background(SwissRed) else Modifier.border(1.dp, Border, shape))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        HomeText(label, 15, bold = true, color = if (primary) Color.White else Ink)
    }
}

@Composable
internal fun SearchField(
    query: String, onChange: (String) -> Unit, onSearch: () -> Unit, onBarcode: () -> Unit,
    placeholder: String = "Rechercher une pièce, une référence..."
) {
    val focus = LocalFocusManager.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 50.dp).clip(shape)
            .background(CardSurface).border(1.dp, Border, shape).padding(start = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_accueil_search), null, tint = Muted)
        Spacer(Modifier.width(9.dp))
        BasicTextField(
            value = query,
            onValueChange = onChange,
            modifier = Modifier.weight(1f).semantics { contentDescription = "Rechercher une pièce ou une référence" },
            singleLine = true,
            textStyle = TextStyle(color = Ink, fontSize = 13.sp),
            cursorBrush = SolidColor(SwissRed),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); onSearch() }),
            decorationBox = { input ->
                Box(Modifier.fillMaxWidth()) {
                    if (query.isEmpty()) {
                        HomeText(placeholder, 13, color = Muted, singleLine = true)
                    }
                    input()
                }
            },
        )
        IconButton(onClick = onBarcode) {
            Icon(painterResource(R.drawable.ic_accueil_barcode), "Code-barres", tint = Burgundy)
        }
    }
}

@Composable
private fun VehicleCard(vehicle: Vehicle?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 76.dp).clip(RoundedCornerShape(16.dp))
            .background(VehicleBackground).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(44.dp).background(VehicleIconBackground, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_accueil_car), null, tint = VehicleAccent)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            HomeText("Votre véhicule", 16, bold = true, color = CardSurface)
            HomeText(
                vehicle?.let { "${it.name} · ${it.details}" } ?: "Choisir un véhicule",
                13, color = VehicleAccent,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(painterResource(R.drawable.ic_accueil_vehicle_chevron), null, tint = VehicleAccent)
    }
}

@Composable
private fun CategoryCard(category: Category, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier.heightIn(min = 84.dp).fillMaxHeight().clip(shape)
            .background(CardSurface).border(1.dp, Border, shape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).background(IconBackground, RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(category.icon), null, Modifier.size(25.dp), tint = Burgundy)
        }
        Spacer(Modifier.width(9.dp))
        HomeText(category.label, 14, bold = true, lineHeight = 18)
    }
}

@Composable
private fun HomeNavigation(
    cartActive: Boolean,
    catalogueActive: Boolean,
    nombreArticles: Int,
    onHome: () -> Unit,
    onCatalogue: () -> Unit,
    onCart: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().background(CardSurface).navigationBarsPadding()) {
        HorizontalDivider(color = Border)
        Row(Modifier.fillMaxWidth().height(66.dp).selectableGroup()) {
            HomeTab("Accueil", R.drawable.ic_accueil_home, !cartActive && !catalogueActive, Modifier.weight(1f), onHome)
            HomeTab("Catalogue", R.drawable.ic_accueil_catalogue, catalogueActive, Modifier.weight(1f), onCatalogue)
            HomeTab("Panier", R.drawable.ic_accueil_cart, cartActive, Modifier.weight(1f), onCart, nombreArticles)
        }
    }
}

@Composable
private fun HomeTab(label: String, @DrawableRes icon: Int, active: Boolean, modifier: Modifier, onClick: () -> Unit, nombreArticles: Int = 0) {
    Column(
        modifier.fillMaxHeight().selectable(active, role = Role.Tab, onClick = onClick).padding(top = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(56.dp, 31.dp).background(
                if (active) IconBackground else Color.Transparent,
                RoundedCornerShape(15.dp),
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(icon), contentDescription = null, tint = if (active) Burgundy else Muted)
            if (nombreArticles > 0) {
                Box(
                    Modifier.align(Alignment.TopEnd).size(17.dp)
                        .background(SwissRed, RoundedCornerShape(9.dp)).border(1.dp, CardSurface, RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    HomeText(if (nombreArticles > 99) "99+" else nombreArticles.toString(), 9, bold = true, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        HomeText(label, 11, bold = active, color = if (active) Burgundy else Muted)
    }
}

@Composable
private fun MessageDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fermer") } },
    )
}

@Composable
internal fun DesignIcon(@DrawableRes icon: Int, description: String? = null, modifier: Modifier = Modifier) {
    Image(painterResource(icon), contentDescription = description, modifier = modifier)
}

@Composable
internal fun HomeText(
    text: String,
    size: Int,
    modifier: Modifier = Modifier,
    bold: Boolean = false,
    color: Color = Ink,
    lineHeight: Int = size + 2,
    align: TextAlign = TextAlign.Start,
    singleLine: Boolean = false,
) {
    Text(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            lineHeight = lineHeight.sp,
            textAlign = align,
        ),
        maxLines = if (singleLine) 1 else Int.MAX_VALUE,
        overflow = TextOverflow.Ellipsis,
    )
}
