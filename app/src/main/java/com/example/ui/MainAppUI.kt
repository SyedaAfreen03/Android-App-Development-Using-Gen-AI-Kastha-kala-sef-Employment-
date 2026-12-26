package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import android.content.Intent
import com.example.util.WoodPricingHelper
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppUI(viewModel: KashtaKalaViewModel) {
    val context = LocalContext.current
    val systemUiController = MaterialTheme.colorScheme

    // Check if logged in first, otherwise render full-screen Auth UI
    if (!viewModel.isLoggedIn) {
        LoginScreen(viewModel = viewModel)
        return
    }

    var showCartDialog by remember { mutableStateOf(false) }
    val cartItems by viewModel.allCartItems.collectAsStateWithLifecycle()
    val cartCount = cartItems.sumOf { it.quantity }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Handyman, 
                            contentDescription = "Kashta-Kala Logo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = viewModel.t("app_title").uppercase(),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Serif
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    // Language Switcher Dropdown Menu
                    var showLangMenu by remember { mutableStateOf(false) }
                    IconButton(onClick = { showLangMenu = true }) {
                        Icon(Icons.Default.Language, contentDescription = "Select Language", tint = MaterialTheme.colorScheme.primary)
                    }
                    DropdownMenu(
                        expanded = showLangMenu,
                        onDismissRequest = { showLangMenu = false }
                    ) {
                        KashtaKalaViewModel.AppLanguage.values().forEach { lang ->
                            val isSelected = viewModel.currentLanguage == lang
                            DropdownMenuItem(
                                text = { 
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(text = lang.displayName, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                        Text(text = "(${lang.nativeName})", color = MaterialTheme.colorScheme.outline)
                                    }
                                },
                                onClick = {
                                    viewModel.currentLanguage = lang
                                    showLangMenu = false
                                }
                            )
                        }
                    }

                    // Cart Icon Button with dynamic helper Badger
                    Box(modifier = Modifier.padding(end = 4.dp)) {
                        IconButton(onClick = { showCartDialog = true }) {
                            Icon(
                                imageVector = if (cartCount > 0) Icons.Filled.ShoppingCart else Icons.Outlined.ShoppingCart,
                                contentDescription = "View Cart",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (cartCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = 4.dp)
                            ) {
                                Text(text = cartCount.toString(), fontSize = 10.sp)
                            }
                        }
                    }

                    // Sign Out Action
                    IconButton(onClick = {
                        viewModel.isLoggedIn = false
                        Toast.makeText(context, "Successfully signed out", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign Out", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                NavigationBarItem(
                    selected = viewModel.currentTab == KashtaKalaViewModel.AppTab.CATALOG,
                    onClick = { viewModel.currentTab = KashtaKalaViewModel.AppTab.CATALOG },
                    icon = { Icon(if (viewModel.currentTab == KashtaKalaViewModel.AppTab.CATALOG) Icons.Default.MenuBook else Icons.Outlined.MenuBook, contentDescription = "Catalog") },
                    label = { Text(viewModel.t("nav_catalog"), fontSize = 11.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = viewModel.currentTab == KashtaKalaViewModel.AppTab.ESTIMATOR,
                    onClick = { viewModel.currentTab = KashtaKalaViewModel.AppTab.ESTIMATOR },
                    icon = { Icon(if (viewModel.currentTab == KashtaKalaViewModel.AppTab.ESTIMATOR) Icons.Default.Calculate else Icons.Outlined.Calculate, contentDescription = "Estimator") },
                    label = { Text(viewModel.t("nav_estimator"), fontSize = 11.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = viewModel.currentTab == KashtaKalaViewModel.AppTab.QUOTE_MAKER,
                    onClick = { viewModel.currentTab = KashtaKalaViewModel.AppTab.QUOTE_MAKER },
                    icon = { Icon(if (viewModel.currentTab == KashtaKalaViewModel.AppTab.QUOTE_MAKER) Icons.Default.RequestQuote else Icons.Outlined.RequestQuote, contentDescription = "Quotes") },
                    label = { Text(viewModel.t("nav_quotes"), fontSize = 11.sp, maxLines = 1) }
                )
                NavigationBarItem(
                    selected = viewModel.currentTab == KashtaKalaViewModel.AppTab.PORTFOLIO,
                    onClick = { viewModel.currentTab = KashtaKalaViewModel.AppTab.PORTFOLIO },
                    icon = { Icon(if (viewModel.currentTab == KashtaKalaViewModel.AppTab.PORTFOLIO) Icons.Default.Star else Icons.Outlined.Star, contentDescription = "Portfolio") },
                    label = { Text(viewModel.t("nav_portfolio"), fontSize = 11.sp, maxLines = 1) }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (viewModel.currentTab) {
                KashtaKalaViewModel.AppTab.CATALOG -> CatalogScreen(viewModel)
                KashtaKalaViewModel.AppTab.ESTIMATOR -> EstimatorScreen(viewModel)
                KashtaKalaViewModel.AppTab.QUOTE_MAKER -> QuoteScreen(viewModel)
                KashtaKalaViewModel.AppTab.PORTFOLIO -> PortfolioScreen(viewModel)
            }
        }
    }

    // Modal Cart Dialog
    if (showCartDialog) {
        CartManagerDialog(
            viewModel = viewModel,
            onDismiss = { showCartDialog = false }
        )
    }
}

// ---------------- CATALOG SCREEN ----------------
@Composable
fun CatalogScreen(viewModel: KashtaKalaViewModel) {
    val context = LocalContext.current
    val favorites by viewModel.favoriteIdsSet.collectAsStateWithLifecycle()
    var selectedDesignForDetail by remember { mutableStateOf<FurnitureDesign?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        
        // Introductory Craftsman Banner
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Storefront,
                        contentDescription = "Shop",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Digital Catalog Center",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Show modern carvings and modular templates to customers in real-time.",
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Category Filter Bar
        val categories = listOf("All", "Sofa", "Bed", "Cabinet", "Dining Table")
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(categories) { category ->
                val selected = viewModel.selectedCategoryFilter == category
                FilterChip(
                    selected = selected,
                    onClick = { viewModel.selectedCategoryFilter = category },
                    label = { Text(category) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        // Favorites quick switcher row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (viewModel.showOnlyFavorites) "Favorited Templates" else "Modern Catalogue Design",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
            
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { viewModel.showOnlyFavorites = !viewModel.showOnlyFavorites }
            ) {
                Checkbox(
                    checked = viewModel.showOnlyFavorites,
                    onCheckedChange = { viewModel.showOnlyFavorites = it },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                )
                Text("Show Favorites Only", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        Spacer(modifier = Modifier.height(8.dp))

        // Grid of Designs
        val filteredDesigns = CatalogDatabase.designs.filter {
            val categoryMatches = viewModel.selectedCategoryFilter == "All" || it.category == viewModel.selectedCategoryFilter
            val favoritesMatches = !viewModel.showOnlyFavorites || favorites.contains(it.id)
            categoryMatches && favoritesMatches
        }

        if (filteredDesigns.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FavoriteBorder,
                        contentDescription = "Empty",
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "No matching designs found.",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "Try switching category filters or favorite stars.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(filteredDesigns) { design ->
                    val isFav = favorites.contains(design.id)
                    DesignGridItem(
                        design = design,
                        isFavorite = isFav,
                        onFavoriteToggle = { viewModel.toggleFavorite(design.id) },
                        onSelectDetail = { selectedDesignForDetail = design }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }

    // Detail Dialog Modal
    selectedDesignForDetail?.let { design ->
        DetailDialog(
            viewModel = viewModel,
            design = design,
            isFavorite = favorites.contains(design.id),
            onFavoriteToggle = { viewModel.toggleFavorite(design.id) },
            onDismiss = { selectedDesignForDetail = null },
            onLoadToEstimator = {
                // Populate estimator dimensions based on template
                viewModel.currentTab = KashtaKalaViewModel.AppTab.ESTIMATOR
                viewModel.estQuantityStr = "1"
                
                // Parse standard dimension string, e.g. "6.5ft (L) x 6.0ft (W)" or "6.0ft (L) x 2.8ft"
                val lengthVal = design.standardDimensions.substringBefore("ft").trim().toDoubleOrNull()
                if (lengthVal != null) {
                    viewModel.estLengthStr = lengthVal.toString()
                }
                
                // Try and parse width from dimensions (usually after x)
                if (design.standardDimensions.contains("x")) {
                    val partAfterX = design.standardDimensions.split("x")[1]
                    val widthVal = partAfterX.substringBefore("ft").trim().toDoubleOrNull()
                    if (widthVal != null) {
                        viewModel.estWidthStr = widthVal.toString()
                    }
                }
                
                val matchedPreset = WoodPresets.presets.firstOrNull { 
                    design.woodTypeRecommendation.contains(it.name.substringBefore(" "), ignoreCase = true) 
                } ?: WoodPresets.presets[0]
                viewModel.selectedWoodType = matchedPreset

                Toast.makeText(context, "${design.title} parameters loaded into Estimator!", Toast.LENGTH_SHORT).show()
                selectedDesignForDetail = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesignGridItem(
    design: FurnitureDesign,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onSelectDetail: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
            .clickable { onSelectDetail() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
            ) {
                // Blueprint graphics generator
                FurnitureBlueprint(
                    category = design.category,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Complexity Tag Overlay
                Box(
                    modifier = Modifier
                        .padding(8.dp)
                        .background(
                            color = when (design.complexityLevel.lowercase()) {
                                "simple" -> Color(0xFF4C7B58)
                                "medium" -> Color(0xFFC7812B)
                                else -> Color(0xFF9E4A3F)
                            },
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Text(
                        text = design.complexityLevel,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Favorite Overlay Action
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = design.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontFamily = FontFamily.Serif
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = design.category,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = design.aestheticTag.split(" ").last(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Scale, contentDescription = "Area", modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.outline)
                    Text(
                        text = "Estimate: ${design.estimatedWoodSqFt.toInt()} Sq.Ft",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun DetailDialog(
    viewModel: KashtaKalaViewModel,
    design: FurnitureDesign,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onDismiss: () -> Unit,
    onLoadToEstimator: () -> Unit
) {
    val context = LocalContext.current
    var selectedWoodPreset by remember { 
        mutableStateOf(
            WoodPresets.presets.firstOrNull { 
                design.woodTypeRecommendation.contains(it.name.substringBefore(" "), ignoreCase = true) 
            } ?: WoodPresets.presets[0]
        )
    }
    var quantityOrder by remember { mutableIntStateOf(1) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Expanded Blueprint Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    FurnitureBlueprint(
                        category = design.category,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    // Exit Button
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                            .size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }

                    // Large Complexity Tag
                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .align(Alignment.BottomStart)
                    ) {
                        Text(
                            text = "${design.complexityLevel} Build",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = design.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            Text(
                                text = "Category: ${design.category} (${design.aestheticTag})",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        
                        IconButton(onClick = onFavoriteToggle) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color.Red else MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Design Description & Joining Specifications:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = design.description,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick specifications details
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Standard Dimensions", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text(design.standardDimensions, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Recommended Wood", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text(design.woodTypeRecommendation, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Approx Wood Needed", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("${design.estimatedWoodSqFt.toInt()} Sq. Ft", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Estimated Difficulty", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text(if (design.complexityLevel == "Complex") "Expert Required" else "Standard Craft", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = viewModel.t("add_to_cart") + ":",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Wood Preset Selector for Cart Item
                    Text(text = viewModel.t("wood_type") + ":", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    var showWoodDropdown by remember { mutableStateOf(false) }
                    
                
                      Box(modifier = Modifier.fillMaxWidth()) {
                          OutlinedButton(
                            onClick = { showWoodDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = selectedWoodPreset.name + " ($${selectedWoodPreset.averageRatePerSqFt.toInt()}/Sq.Ft)", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "")
                        }
                        DropdownMenu(
                            expanded = showWoodDropdown,
                            onDismissRequest = { showWoodDropdown = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            WoodPresets.presets.forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset.name + " (" + preset.localName + ")") },
                                    onClick = {
                                        selectedWoodPreset = preset
                                        showWoodDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Quantity adjustments stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = viewModel.t("quantity") + ":", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (quantityOrder > 1) quantityOrder-- }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Decrease")
                            }
                            Text(text = quantityOrder.toString(), fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 12.dp))
                            IconButton(onClick = { quantityOrder++ }) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = "Increase")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Primary Add to Cart Button
                    Button(
                        onClick = {
                            viewModel.addToCart(
                                design = design,
                                qty = quantityOrder,
                                woodType = selectedWoodPreset.name,
                                rate = selectedWoodPreset.averageRatePerSqFt
                            )
                            Toast.makeText(context, viewModel.t("added_to_cart_msg"), Toast.LENGTH_SHORT).show()
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_to_cart_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = "", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(viewModel.t("add_to_cart"), fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Secondary load to estimator button
                    OutlinedButton(
                        onClick = onLoadToEstimator,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("load_estimator_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = "", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Load Spec into Estimator", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


// ---------------- ESTIMATOR SCREEN ----------------
@Composable
fun EstimatorScreen(viewModel: KashtaKalaViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Calculator Type Segments
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            Button(
                onClick = { viewModel.estModeByArea = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewModel.estModeByArea) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (viewModel.estModeByArea) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.ViewCompact, contentDescription = "", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Area (Sq. Ft.)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { viewModel.estModeByArea = false },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!viewModel.estModeByArea) MaterialTheme.colorScheme.primary else Color.Transparent,
                    contentColor = if (!viewModel.estModeByArea) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(Icons.Default.CoffeeMaker, contentDescription = "", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Volume (Cu. Ft.)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Enter Wood Timber Dimensions",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (viewModel.estModeByArea) "Great for flat panels, doors, backing plywood and sheets." else "Great for heavy solid timber blocks, table-legs, framing and posts.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Dimension input textfields
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = viewModel.estLengthStr,
                onValueChange = { viewModel.estLengthStr = it },
                label = { Text("Length (Feet)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )

            OutlinedTextField(
                value = viewModel.estWidthStr,
                onValueChange = { viewModel.estWidthStr = it },
                label = { Text("Width (Feet)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = viewModel.estHeightThicknessStr,
                onValueChange = { viewModel.estHeightThicknessStr = it },
                label = { Text(if (viewModel.estModeByArea) "Thickness (Inches)" else "Height/Depth (Feet)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )

            OutlinedTextField(
                value = viewModel.estQuantityStr,
                onValueChange = { viewModel.estQuantityStr = it },
                label = { Text("Quantity") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Selected Wood Type and Description Block
        Text(
            text = "Timber Material Selector",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text("Wood choice alters cost and structural integrity.", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)

        Spacer(modifier = Modifier.height(8.dp))

        // Horizontal Row of Wood presets in cards
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(WoodPresets.presets) { preset ->
                val selected = viewModel.selectedWoodType == preset
                Card(
                    modifier = Modifier
                        .width(180.dp)
                        .height(105.dp)
                        .clickable { viewModel.selectedWoodType = preset },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = preset.name.substringBefore(" "),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = if (selected) Icons.Default.CheckCircle else Icons.Outlined.Forest,
                                contentDescription = "",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = preset.localName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "$${preset.averageRatePerSqFt.toInt()}/${if (viewModel.estModeByArea) "Sq.Ft" else "Cu.Ft"}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = preset.durability.split(" ")[0],
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Custom wood rate input if carpenter wants to adjust
        OutlinedTextField(
            value = viewModel.userCustomWoodRateStr,
            onValueChange = { viewModel.userCustomWoodRateStr = it },
            placeholder = { Text("Overwrite standard price rule (Current: $${viewModel.selectedWoodType.averageRatePerSqFt}/unit)") },
            label = { Text("Custom Wood Rate ($ per Unit)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ESTIMATION RESULT PANEL
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Live Carpentry Estimation",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                // Formula block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Formula Applied:", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    Text(
                        text = if (viewModel.estModeByArea) {
                            "Length (${viewModel.estLengthStr}ft) × Width (${viewModel.estWidthStr}ft) × Qty (${viewModel.estQuantityStr})"
                        } else {
                            "Length × Width × Height × Qty (${viewModel.estQuantityStr})"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Timber Needed",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = String.format(Locale.US, "%.2f %s", viewModel.calculatedWoodSqFt, if (viewModel.estModeByArea) "Sq. Ft." else "Cu. Ft."),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Serif
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Estimated Wood Cost",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = String.format(Locale.US, "$%.2f", viewModel.calculatedWoodCost),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF4C7B58),
                            fontFamily = FontFamily.Serif
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "*Calculated utilizing premium seasoned moisture-proof ${viewModel.selectedWoodType.name} grain structures with average density of ${viewModel.selectedWoodType.density}.",
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // LOAD TO PRICE QUOTE CTA
        Button(
            onClick = {
                viewModel.loadEstimatorResultsIntoQuote()
                viewModel.currentTab = KashtaKalaViewModel.AppTab.QUOTE_MAKER
                Toast.makeText(context, "Calculated dimensions loaded into Quote Sheet!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("load_estimator_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("✨ Create Client Price Quote", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "")
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}


// ---------------- PRICE QUOTE SCREEN ----------------
@Composable
fun QuoteScreen(viewModel: KashtaKalaViewModel) {
    val context = LocalContext.current
    val quotesList by viewModel.allQuotes.collectAsStateWithLifecycle()
    var showHistoryDialog by remember { mutableStateOf(false) }
                        val finishOptions = listOf("Raw / Unfinished", "Natural Varnish (+5%)", "Glossy Laminate (+10%)", "Matte PU Polish (+15%)")
                        var selectedFinish by remember { mutableStateOf(finishOptions[0]) }
                        val finishKey = selectedFinish.substringBefore(" (")
                        val adjustedMaterialCost = WoodPricingHelper.calculateAdjustedMaterialCost(viewModel.finalQuoteMaterialCost, finishKey)
                        val finishExtraCost = adjustedMaterialCost - viewModel.finalQuoteMaterialCost
                        val adjustedGrandTotal = viewModel.finalQuoteTotal + finishExtraCost
    

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Client Quote Generator",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Serif
            )
            
            // View Saved History Button
            FilledTonalButton(
                onClick = { showHistoryDialog = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = "History", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Saved (${quotesList.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Customer Info Card
        Text("1. Customer Identity", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        OutlinedTextField(
            value = viewModel.quoteCustomerName,
            onValueChange = { viewModel.quoteCustomerName = it },
            label = { Text("Customer Name") },
            placeholder = { Text("e.g. Ramesh Chandra") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.quoteContactNumber,
            onValueChange = { viewModel.quoteContactNumber = it },
            label = { Text("Contact Number") },
            placeholder = { Text("e.g. +91 98765 43210") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Furniture Type & Component Rate Setup
        Text("2. Billable Specifications & Labor", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val furnitureCategories = listOf("Sofa", "Bed", "Cabinet", "Dining Table", "Frames", "Doors", "Modular")
            var expandedCategoryDropdown by remember { mutableStateOf(false) }

            Box(modifier = Modifier.weight(1.2f)) {
                OutlinedTextField(
                    value = viewModel.quoteFurnitureType,
                    onValueChange = { viewModel.quoteFurnitureType = it },
                    label = { Text("Furniture Item") },
                    trailingIcon = {
                        IconButton(onClick = { expandedCategoryDropdown = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                DropdownMenu(
                    expanded = expandedCategoryDropdown,
                    onDismissRequest = { expandedCategoryDropdown = false }
                ) {
                    furnitureCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                viewModel.quoteFurnitureType = cat
                                expandedCategoryDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = viewModel.quoteLaborCostStr,
                onValueChange = { viewModel.quoteLaborCostStr = it },
                label = { Text("Labor/Chisel ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.2f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = viewModel.quoteHardwareCostStr,
                onValueChange = { viewModel.quoteHardwareCostStr = it },
                label = { Text("Hardware fittings ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = viewModel.quotePolishCostStr,
                onValueChange = { viewModel.quotePolishCostStr = it },
                label = { Text("Polish Coating ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            OutlinedTextField(
                value = viewModel.quoteDiscountPercentStr,
                onValueChange = { viewModel.quoteDiscountPercentStr = it },
                label = { Text("Discount (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.8f),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.quoteNotes,
            onValueChange = { viewModel.quoteNotes = it },
            label = { Text("Artisan Custom Notes") },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("e.g. Includes wooden hinges; 40% advance required.") }
        )

        Spacer(modifier = Modifier.height(20.dp))
        Text("3. Surface Finish Selection (New Feature)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(finishOptions) { finish ->
                FilterChip(
                    selected = (selectedFinish == finish),
                    onClick = { selectedFinish = finish },
                    label = { Text(finish, fontSize = 11.sp) }
                )
            }
        }
        

        // FINAL QUOTE TOTAL BILL DISPLAY
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Estimate Summary Receipt",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 15.sp
                    )
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = "Bill",
                        tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))

                val lineItemColors = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                
                // Item details
                InvoiceLineItem("Timber Material Cost (${viewModel.selectedWoodType.name.substringBefore(" ")})", viewModel.finalQuoteMaterialCost, lineItemColors)
                InvoiceLineItem("Surface Finish ($finishKey)", finishExtraCost, lineItemColors) // NEW LINE: Shows extra finish cost
                InvoiceLineItem("Premium Handcraft Labor", viewModel.finalQuoteLaborCost, lineItemColors)
                InvoiceLineItem("Hardware Accessories", viewModel.finalQuoteHardwareCost, lineItemColors)
                InvoiceLineItem("Polishing & Wax Coat", viewModel.finalQuotePolishCost, lineItemColors)
                
                if (viewModel.finalQuoteDiscountPercent > 0.0) {
                    InvoiceLineItem("Client Special Discount (-${viewModel.finalQuoteDiscountPercent}%)", -(viewModel.finalQuoteSubtotal * viewModel.finalQuoteDiscountPercent / 100.0), Color(0xFFC4DFAA))
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "FINAL ESTIMATE TOTAL",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 14.sp
                    )
                    // UPDATED: Now displays adjustedGrandTotal instead of viewModel.finalQuoteTotal
                    Text(
                        text = String.format(Locale.US, "$%.2f", adjustedGrandTotal),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // BUTTON ACTIONS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Save Quote Persistent (Unchanged)
            Button(
                onClick = {
                    viewModel.saveCurrentQuote {
                        Toast.makeText(context, "Price Quote saved successfully!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_quote_button"),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4C7B58))
            ) {
                Icon(Icons.Default.Save, contentDescription = "Save")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Quote", fontWeight = FontWeight.Bold)
            }
        

            // UPDATED BUTTON: Opens Android Share Menu (WhatsApp / SMS / Email)
            Button(
                onClick = {
                    val receiptMsg = formatReceiptString(viewModel) +
                        "\nSurface Finish: $selectedFinish (+$${String.format(Locale.US, "%.2f", finishExtraCost)})" +
                        "\nADJUSTED TOTAL WITH FINISH: $${String.format(Locale.US, "%.2f", adjustedGrandTotal)}"

                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Kashta-Kala Quotation - ${viewModel.quoteFurnitureType}")
                        putExtra(Intent.EXTRA_TEXT, receiptMsg)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Quotation with Customer"))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_quote_button"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = "Share")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Quote", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(40.dp))
}

    // Historical quotes Dialog
    if (showHistoryDialog) {
        Dialog(onDismissRequest = { showHistoryDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Historical Saved Quotes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif
                        )
                        IconButton(onClick = { showHistoryDialog = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (quotesList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No quotes saved yet.",
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(quotesList) { quote ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(quote.customerName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                String.format(Locale.US, "$%.2f", quote.totalCost),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontSize = 13.sp
                                            )
                                        }
                                        Text(
                                            text = "Item: ${quote.furnitureType} (${quote.woodType})",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = "Dim: ${quote.lengthFeet}ft × ${quote.widthFeet}ft | Vol: ${quote.calculatedSqFt} sqft",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(quote.timestamp))
                                            Text(dateStr, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)

                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                IconButton(
                                                    onClick = {
                                                        val details = formatIndividualQuote(quote)
                                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                        val clip = android.content.ClipData.newPlainText("individual_quote", details)
                                                        clipboard.setPrimaryClip(clip)
                                                        Toast.makeText(context, "Quote copied to Clipboard!", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
                                                }
                                                IconButton(
                                                    onClick = { viewModel.deleteQuote(quote) },
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InvoiceLineItem(label: String, valAmount: Double, tint: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = tint, fontSize = 12.sp)
        Text(text = String.format(Locale.US, "$%.2f", valAmount), color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatReceiptString(viewModel: KashtaKalaViewModel): String {
    val dateStr = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
    return """
        ===================================
                KASHTA-KALA EST. RECEIPT
        ==================================
        Date: $dateStr
        Customer: ${viewModel.quoteCustomerName.ifEmpty { "Walk-In Artisan Client" }}
        Contact: ${viewModel.quoteContactNumber.ifEmpty { "N/A" }}
        Furniture Item: ${viewModel.quoteFurnitureType}
        ===================================
        Timber Used: ${viewModel.selectedWoodType.name}
        Spec Area/Vol: ${String.format(Locale.US, "%.2f", viewModel.calculatedWoodSqFt)} sqft/cuft
        ===================================
        Material Base Cost: $${String.format(Locale.US, "%.2f", viewModel.finalQuoteMaterialCost)}
        Carpentry Handcraft: $${String.format(Locale.US, "%.2f", viewModel.finalQuoteLaborCost)}
        Accessories Hardware: $${String.format(Locale.US, "%.2f", viewModel.finalQuoteHardwareCost)}
        melamine Polish wax:  $${String.format(Locale.US, "%.2f", viewModel.finalQuotePolishCost)}
        Special discount:    ${viewModel.quoteDiscountPercentStr}%
        -----------------------------------
        GRAND ESTIMATED TOTAL: $${String.format(Locale.US, "%.2f", viewModel.finalQuoteTotal)}
        ===================================
        Artisan Workshop Notes:
        ${viewModel.quoteNotes}
        ===================================
        Handcrafted with pride in Bharat. 
        Powered by Kashta-Kala Digital Tool
    """.trimIndent()
}

private fun formatIndividualQuote(quote: PriceQuote): String {
    val dateStr = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date(quote.timestamp))
    return """
        ===================================
                KASHTA-KALA EST. RECEIPT
        ==================================
        Date: $dateStr
        Customer: ${quote.customerName}
        Contact: ${quote.contactNumber.ifEmpty { "N/A" }}
        Furniture Item: ${quote.furnitureType}
        ===================================
        Timber Used: ${quote.woodType}
        Spec Area: ${String.format(Locale.US, "%.2f", quote.calculatedSqFt)} sqft
        ===================================
        Material Base Cost: $${String.format(Locale.US, "%.2f", quote.woodCost)}
        Carpentry Handcraft: $${String.format(Locale.US, "%.2f", quote.laborCost)}
        Accessories Hardware: $${String.format(Locale.US, "%.2f", quote.hardwareCost)}
        melamine Polish wax:  $${String.format(Locale.US, "%.2f", quote.polishCost)}
        Discount:             ${quote.discountPercent}%
        -----------------------------------
        GRAND ESTIMATED TOTAL: $${String.format(Locale.US, "%.2f", quote.totalCost)}
        ===================================
        Artisan Workshop Notes:
        ${quote.notes}
        ===================================
        Handcrafted with pride in Bharat. 
        Powered by Kashta-Kala Digital Tool
    """.trimIndent()
}


// ---------------- WORKPORTFOLIO SCREEN ----------------
@Composable
fun PortfolioScreen(viewModel: KashtaKalaViewModel) {
    val portfolioItems by viewModel.allPortfolio.collectAsStateWithLifecycle()
    var expandedForm by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "My Handcraft Album",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = FontFamily.Serif
                )
                Text(
                    text = "Show custom portfolio to new walk-in clients.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            
            // Toggle form expansion
            FilledTonalButton(
                onClick = { expandedForm = !expandedForm },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Icon(
                    imageVector = if (expandedForm) Icons.Default.Close else Icons.Default.AddAPhoto, 
                    contentDescription = "Add"
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (expandedForm) "Close" else "Add Work", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Slide-down Expandable form
        AnimatedVisibility(
            visible = expandedForm,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text("Add Masterpiece Project Details", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = viewModel.portTitle,
                        onValueChange = { viewModel.portTitle = it },
                        label = { Text("Project / Custom Frame Name") },
                        placeholder = { Text("e.g. Modern Teak Mandir / Partition") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = viewModel.portCategory,
                            onValueChange = { viewModel.portCategory = it },
                            label = { Text("Category (Bed/Sofa...)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.portWoodUsed,
                            onValueChange = { viewModel.portWoodUsed = it },
                            label = { Text("Wood/Timber Material") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = viewModel.portCostStr,
                            onValueChange = { viewModel.portCostStr = it },
                            label = { Text("Client Final Cost ($)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = viewModel.portDimensions,
                            onValueChange = { viewModel.portDimensions = it },
                            label = { Text("Standard Size (L x W)") },
                            placeholder = { Text("e.g. 6ft x 4ft") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = viewModel.portDetails,
                        onValueChange = { viewModel.portDetails = it },
                        label = { Text("Project Crafting Specifications") },
                        placeholder = { Text("Specific interlocking, oil-polish counts or joint details") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = viewModel.portFeedback,
                        onValueChange = { viewModel.portFeedback = it },
                        label = { Text("Customer Review Feedback") },
                        placeholder = { Text("e.g. Outstanding fitment, absolute masterpiece.") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            viewModel.savePortfolioItem {
                                expandedForm = false
                                Toast.makeText(context, "Added to Portfolio Catalog!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("save_portfolio_btn"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Icon(Icons.Default.Done, contentDescription = "")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Handcraft Catalog", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
        Spacer(modifier = Modifier.height(8.dp))

        // Portfolio Listing List
        if (portfolioItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No projects added to album yet.",
                    color = MaterialTheme.colorScheme.outline
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(portfolioItems) { item ->
                    PortfolioCard(item = item)
                }
            }
        }
    }
}

@Composable
fun PortfolioCard(item: PortfolioItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Blueprint Header image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                FurnitureBlueprint(
                    category = item.furnitureCategory,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Completed stamp
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .background(Color(0xFF4C7B58), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "", tint = Color.White, modifier = Modifier.size(12.dp))
                        Text(
                            text = "COMPLETED",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Cost Badge overlay bottom-left
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.BottomStart)
                ) {
                    Text(
                        text = String.format(Locale.US, "$%.2f", item.overallCost),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Serif
                    )
                }

                Text(
                    text = "Wood Details: ${item.woodUsed} | Size: ${item.dimensions}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = item.details,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                if (item.customerFeedback.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Customer Review Quote bubbles
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "", tint = Color(0xFFE5C158), modifier = Modifier.size(14.dp))
                                Icon(Icons.Default.Star, contentDescription = "", tint = Color(0xFFE5C158), modifier = Modifier.size(14.dp))
                                Icon(Icons.Default.Star, contentDescription = "", tint = Color(0xFFE5C158), modifier = Modifier.size(14.dp))
                                Icon(Icons.Default.Star, contentDescription = "", tint = Color(0xFFE5C158), modifier = Modifier.size(14.dp))
                                Icon(Icons.Default.Star, contentDescription = "", tint = Color(0xFFE5C158), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Client Review", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\"${item.customerFeedback}\"",
                                fontSize = 12.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper icons defined as standard variables if needed.
val CarpenterMockIcon = Icons.Default.Handyman


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: KashtaKalaViewModel) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .safeDrawingPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Quick Language Switcher Bar on Login
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .align(Alignment.End)
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Language, contentDescription = "Language", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                Text(text = viewModel.t("select_language"), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    KashtaKalaViewModel.AppLanguage.values().forEach { lang ->
                        val active = viewModel.currentLanguage == lang
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable { viewModel.currentLanguage = lang }
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = lang.displayName.take(3),
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Carpenter Handyman icon
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Handyman,
                contentDescription = "Carpenter Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = viewModel.t("app_title"),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            fontFamily = FontFamily.Serif,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Text(
            text = viewModel.t("app_tagline"),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.outline,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Login inputs container
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (viewModel.isRegisterMode) viewModel.t("register_title") else viewModel.t("login_title"),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = viewModel.t("login_subtitle"),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email"),
                    label = { Text(viewModel.t("email_label")) },
                    isError = emailError,
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = "") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )
                if (emailError) {
                    Text(
                        text = viewModel.t("validation_err"),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        passwordError = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password"),
                    label = { Text(viewModel.t("password_label")) },
                    isError = passwordError,
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "") },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )
                if (passwordError) {
                    Text(
                        text = viewModel.t("validation_err"),
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (email.isEmpty() || email.length < 3) {
                            emailError = true
                        } else if (password.isEmpty() || password.length < 4) {
                            passwordError = true
                        } else {
                            viewModel.loggedInUsername = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                            viewModel.loggedInUserEmail = email
                            viewModel.isLoggedIn = true
                            Toast.makeText(context, "${viewModel.t("welcome")}, ${viewModel.loggedInUsername}!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_login_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (viewModel.isRegisterMode) viewModel.t("signup_btn") else viewModel.t("login_button"),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewModel.isRegisterMode) viewModel.t("already_acct") else viewModel.t("no_acct"),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = " " + (if (viewModel.isRegisterMode) viewModel.t("login_button") else viewModel.t("signup_btn")),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { viewModel.isRegisterMode = !viewModel.isRegisterMode }
                            .padding(4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // One-tap Quick Demo shortcuts
        Text(
            text = viewModel.t("quick_login"),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.demoAccounts.forEach { demo ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            email = demo.first
                            password = "demo_password"
                            viewModel.loggedInUsername = demo.second
                            viewModel.loggedInUserEmail = demo.first
                            viewModel.isLoggedIn = true
                            Toast.makeText(context, "${viewModel.t("welcome")}, ${demo.second}!", Toast.LENGTH_SHORT).show()
                        },
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = demo.second.substringBefore(" "),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Carpenter",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Guest Login Override option
        OutlinedButton(
            onClick = {
                viewModel.loggedInUsername = "Guest User"
                viewModel.loggedInUserEmail = "guest@kashtakala.com"
                viewModel.isLoggedIn = true
                Toast.makeText(context, "Logged in as Guest Explorer", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("guest_login_button"),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.SentimentSatisfied, contentDescription = "")
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = viewModel.t("login_guest"), fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartManagerDialog(
    viewModel: KashtaKalaViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val cartItems by viewModel.allCartItems.collectAsStateWithLifecycle()
    var customerNameInput by remember { mutableStateOf("") }
    var contactNoInput by remember { mutableStateOf("") }
    var notesInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Title Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.ShoppingBag, contentDescription = "Cart", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = viewModel.t("cart_title"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))

                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Empty",
                                modifier = Modifier.size(72.dp),
                                tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                            Text(
                                text = viewModel.t("cart_empty"),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.outline,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Cart List items
                        cartItems.forEach { item ->
                            val itemSubtotal = item.quantity * item.estimatedWoodSqFt * item.ratePerSqFt
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(6.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.category.take(2).uppercase(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(text = "${item.woodType} • ${item.estimatedWoodSqFt.toInt()} Sq.Ft / item", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                        Text(text = "$${item.ratePerSqFt.toInt()} per Sq.Ft", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(text = "$${itemSubtotal.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        // +/- Quantity Stepper
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(4.dp))
                                                .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.decrementCartQty(item) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Remove, contentDescription = "Minus", modifier = Modifier.size(12.dp))
                                            }
                                            Text(
                                                text = item.quantity.toString(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp)
                                            )
                                            IconButton(
                                                onClick = { viewModel.incrementCartQty(item) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = "Plus", modifier = Modifier.size(12.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Customer Details Segment for checkout
                        Text(
                            text = viewModel.t("checkout_header"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                        Spacer(modifier = Modifier.height(8.dp))

                        val grandTotal = cartItems.sumOf { it.quantity * it.estimatedWoodSqFt * it.ratePerSqFt }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = viewModel.t("cart_total"), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(text = "$${grandTotal.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = customerNameInput,
                            onValueChange = { customerNameInput = it },
                            label = { Text(viewModel.t("customer_name") + " *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = contactNoInput,
                            onValueChange = { contactNoInput = it },
                            label = { Text(viewModel.t("contact_no")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = notesInput,
                            onValueChange = { notesInput = it },
                            label = { Text(viewModel.t("details") + " / " + viewModel.t("feedback")) },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Joint Checkout buttons
                        Button(
                            onClick = {
                                if (customerNameInput.isEmpty()) {
                                    Toast.makeText(context, "Please enter Customer Name to persist quotation.", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.checkOutAndGenerateQuote(
                                        customerName = customerNameInput,
                                        contactNumber = contactNoInput,
                                        customNotes = notesInput,
                                        onSuccess = {
                                            Toast.makeText(context, viewModel.t("quote_created"), Toast.LENGTH_LONG).show()
                                            onDismiss()
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = "")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = viewModel.t("checkout_btn"), fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                viewModel.clearCart()
                                Toast.makeText(context, "Cart cleared successfully", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Clear All Selections")
                        }
                    }
                }
            }
        }
    }
}
