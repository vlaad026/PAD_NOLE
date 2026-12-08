package com.example.nole.features.marketplace.presentation.dashboard


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxColors
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberSupportingPaneScaffoldNavigator
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nole.core.ui.noleTextFieldColors
import com.example.nole.features.marketplace.domain.model.CatalogItem
import com.example.nole.features.marketplace.domain.model.MarketplaceSection
import com.example.nole.features.marketplace.presentation.resolveDrawableResource
import kotlinx.coroutines.launch
import nole.shared.generated.resources.Res
import nole.shared.generated.resources.ic_bag
import nole.shared.generated.resources.ic_chat
import nole.shared.generated.resources.ic_person
import nole.shared.generated.resources.ic_search
import nole.shared.generated.resources.nole_azul
import org.jetbrains.compose.resources.painterResource


@Composable
fun DashboardScreenRoot(
    viewModel: DashboardViewModel,
    onNavigateToLogin: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToSell: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onProductClick: (String) -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DashboardScreen(
        state = state,
        onAction = { action ->
            when (action) {
                DashboardAction.OnNavigateToLogin -> onNavigateToLogin()
                DashboardAction.OnNavigateToChats -> onNavigateToChats()
                DashboardAction.OnNavigateToSell -> onNavigateToSell()
                DashboardAction.OnNavigateToSettings -> onNavigateToSettings()
                is DashboardAction.OnProductClick -> onProductClick(action.productId)
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onAction: (DashboardAction) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding(),
    ) {
        val isCompact = maxWidth < 600.dp
        if (isCompact) {
            CompactDashboard(
                state = state,
                onAction = onAction,
            )
        } else {
            WideDashboard(
                state = state,
                onAction = onAction,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompactDashboard(
    state: DashboardUiState,
    onAction: (DashboardAction) -> Unit,
) {
    var showFiltersSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(modifier = Modifier.fillMaxSize()) {
        MarketplaceHeader(
            state = state,
            onSectionSelected = { onAction(DashboardAction.SectionSelected(it)) },
            onSearchChanged = { onAction(DashboardAction.SearchChanged(it)) },
            onNavigateToChats = { onAction(DashboardAction.OnNavigateToChats) },
            onNavigateToSell = { onAction(DashboardAction.OnNavigateToSell) },
            onNavigateToLogin = { onAction(DashboardAction.OnNavigateToLogin) },
            onNavigateToSettings = { onAction(DashboardAction.OnNavigateToSettings) },
            showFiltersButton = true,
            onFiltersClick = { showFiltersSheet = true },
        )
        ProductGrid(
            products = state.visibleProducts,
            currentUserId = state.currentUserId,
            currentUsername = state.currentUsername,
            onProductClick = { onAction(DashboardAction.OnProductClick(it)) },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        )
    }

    if (showFiltersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFiltersSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            FilterPanel(
                state = state,
                onCategoryChecked = { category, checked ->
                    onAction(DashboardAction.CategoryChecked(category, checked))
                },
                onConditionChecked = { condition, checked ->
                    onAction(DashboardAction.ConditionChecked(condition, checked))
                },
                onPriceFromChanged = { onAction(DashboardAction.PriceFromChanged(it)) },
                onPriceToChanged = { onAction(DashboardAction.PriceToChanged(it)) },
                onApplyFilters = {
                    val from = state.priceFromInput.toIntOrNull()
                    val to = state.priceToInput.toIntOrNull()
                    val invalidRange = from != null && to != null && from > to
                    onAction(DashboardAction.ApplyFilters)
                    if (!invalidRange) {
                        showFiltersSheet = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun WideDashboard(
    state: DashboardUiState,
    onAction: (DashboardAction) -> Unit,
) {
    val navigator = rememberSupportingPaneScaffoldNavigator<Nothing>()
    val scope = rememberCoroutineScope()
    val filtersHidden =
        navigator.scaffoldValue[SupportingPaneScaffoldRole.Supporting] == PaneAdaptedValue.Hidden

    Column(modifier = Modifier.fillMaxSize()) {
        MarketplaceHeader(
            state = state,
            onSectionSelected = { onAction(DashboardAction.SectionSelected(it)) },
            onSearchChanged = { onAction(DashboardAction.SearchChanged(it)) },
            onNavigateToChats = { onAction(DashboardAction.OnNavigateToChats) },
            onNavigateToSell = { onAction(DashboardAction.OnNavigateToSell) },
            onNavigateToLogin = { onAction(DashboardAction.OnNavigateToLogin) },
            onNavigateToSettings = { onAction(DashboardAction.OnNavigateToSettings) },
            showFiltersButton = false,
        )
        SupportingPaneScaffold(
            directive = navigator.scaffoldDirective,
            value = navigator.scaffoldValue,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            mainPane = {
                AnimatedPane {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (filtersHidden) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            navigator.navigateTo(SupportingPaneScaffoldRole.Supporting)
                                        }
                                    },
                                    modifier = Modifier.height(40.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FilterList,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Filtros",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                    )
                                }
                            }
                        }
                        ProductGrid(
                            products = state.visibleProducts,
                            currentUserId = state.currentUserId,
                            currentUsername = state.currentUsername,
                            onProductClick = { onAction(DashboardAction.OnProductClick(it)) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        )
                    }
                }
            },
            supportingPane = {
                AnimatedPane {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (filtersHidden.not() &&
                            navigator.scaffoldValue[SupportingPaneScaffoldRole.Main] == PaneAdaptedValue.Hidden
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = {
                                        scope.launch { navigator.navigateBack() }
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Volver al catálogo",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Text(
                                    text = "Filtros",
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                        FilterPanel(
                            state = state,
                            onCategoryChecked = { category, checked ->
                                onAction(DashboardAction.CategoryChecked(category, checked))
                            },
                            onConditionChecked = { condition, checked ->
                                onAction(DashboardAction.ConditionChecked(condition, checked))
                            },
                            onPriceFromChanged = { onAction(DashboardAction.PriceFromChanged(it)) },
                            onPriceToChanged = { onAction(DashboardAction.PriceToChanged(it)) },
                            onApplyFilters = {
                                onAction(DashboardAction.ApplyFilters)
                                if (navigator.scaffoldValue[SupportingPaneScaffoldRole.Main] ==
                                    PaneAdaptedValue.Hidden
                                ) {
                                    scope.launch { navigator.navigateBack() }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 320.dp),
                        )
                    }
                }
            },
        )
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarketplaceHeader(
    state: DashboardUiState,
    onSectionSelected: (MarketplaceSection) -> Unit,
    onSearchChanged: (String) -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToSell: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToSettings: () -> Unit,
    showFiltersButton: Boolean = false,
    onFiltersClick: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(Res.drawable.nole_azul),
                contentDescription = "NOLE",
                modifier = Modifier.size(36.dp)
            )
            SectionButton(
                text = MarketplaceSection.FUTBOL.title,
                selected = state.section == MarketplaceSection.FUTBOL,
                onClick = { onSectionSelected(MarketplaceSection.FUTBOL) },
            )
            SectionButton(
                text = MarketplaceSection.COCHES.title,
                selected = state.section == MarketplaceSection.COCHES,
                onClick = { onSectionSelected(MarketplaceSection.COCHES) },
            )
            Spacer(modifier = Modifier.weight(1f))
            HeaderActions(
                state = state,
                onNavigateToChats = onNavigateToChats,
                onNavigateToSell = onNavigateToSell,
                onNavigateToLogin = onNavigateToLogin,
                onNavigateToSettings = onNavigateToSettings,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChanged,
                placeholder = { Text(state.searchHint) },
                leadingIcon = {
                    Icon(
                        painter = painterResource(Res.drawable.ic_search),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                singleLine = true,
                colors = noleFieldColors(),
                modifier = Modifier.weight(1f)
            )
            if (showFiltersButton) {
                FiltersButton(
                    activeCount = state.activeFilterCount,
                    onClick = onFiltersClick,
                )
            }
        }
    }
}

@Composable
private fun FiltersButton(
    activeCount: Int,
    onClick: () -> Unit,
) {
    BadgedBox(
        badge = {
            if (activeCount > 0) {
                Badge {
                    Text(
                        text = activeCount.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
    ) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.height(56.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Filtros",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}


@Composable
private fun HeaderActions(
    state: DashboardUiState,
    onNavigateToChats: () -> Unit,
    onNavigateToSell: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    HeaderActionButton(
        text = "Publicar",
        icon = painterResource(Res.drawable.ic_bag),
        onClick = onNavigateToSell,
    )
    Spacer(modifier = Modifier.width(8.dp))
    HeaderActionButton(
        text = "Chats",
        icon = painterResource(Res.drawable.ic_chat),
        onClick = onNavigateToChats
    )
    Spacer(modifier = Modifier.width(8.dp))
    if (state.currentUsername != null) {
        HeaderActionButton(
            text = "Ajustes",
            icon = painterResource(Res.drawable.ic_person),
            onClick = onNavigateToSettings,
        )
    } else {
        HeaderActionButton(
            text = "Iniciar sesión",
            icon = painterResource(Res.drawable.ic_person),
            onClick = onNavigateToLogin
        )
    }
}


@Composable
private fun HeaderActionButton(
    text: String,
    icon: Painter,
    onClick: () -> Unit,
    contentColor: Color = MaterialTheme.colorScheme.primary,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(40.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        border = BorderStroke(1.dp, contentColor),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}


@Composable
private fun SectionButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = @Composable {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            maxLines = 1,
            softWrap = false,
        )
    }
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            label()
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary,
            )
        ) {
            label()
        }
    }
}


@Composable
private fun FilterPanel(
    state: DashboardUiState,
    onCategoryChecked: (String, Boolean) -> Unit,
    onConditionChecked: (String, Boolean) -> Unit,
    onPriceFromChanged: (String) -> Unit,
    onPriceToChanged: (String) -> Unit,
    onApplyFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val checkboxColors = CheckboxDefaults.colors(
        checkedColor = MaterialTheme.colorScheme.primary,
        uncheckedColor = MaterialTheme.colorScheme.outline,
        checkmarkColor = MaterialTheme.colorScheme.onPrimary
    )

    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Filtros",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.primary)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Categorías",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        state.filterCategories.forEach { category ->
            FilterCheckRow(
                label = category,
                checked = category in state.selectedCategories,
                checkboxColors = checkboxColors,
                onCheckedChange = { checked -> onCategoryChecked(category, checked) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Estado",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        ProductConditions.forEach { condition ->
            FilterCheckRow(
                label = condition,
                checked = condition in state.selectedConditions,
                checkboxColors = checkboxColors,
                onCheckedChange = { checked -> onConditionChecked(condition, checked) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Precio",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.priceFromInput,
                onValueChange = onPriceFromChanged,
                label = { Text("Desde") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = noleFieldColors(),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = state.priceToInput,
                onValueChange = onPriceToChanged,
                label = { Text("Hasta") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = noleFieldColors(),
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }

        state.filterError?.let { error ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onApplyFilters,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(text = "Aplicar filtros", fontWeight = FontWeight.Bold)
        }
    }
}


@Composable
private fun FilterCheckRow(
    label: String,
    checked: Boolean,
    checkboxColors: CheckboxColors,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = checkboxColors
        )
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


@Composable
private fun ProductGrid(
    products: List<CatalogItem>,
    currentUserId: String?,
    currentUsername: String?,
    onProductClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (products.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "No hay artículos con esos filtros",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(168.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                isOwnListing = product.isOwnedBy(currentUserId, currentUsername),
                onClick = { onProductClick(product.id) }
            )
        }
    }
}


@Composable
private fun ProductCard(
    product: CatalogItem,
    isOwnListing: Boolean,
    onClick: () -> Unit,
) {
    val image = resolveDrawableResource(product.gallery.firstOrNull() ?: product.imageName)

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(width = 1.dp, color = MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .background(Color(0xFFF3F5F8)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(image),
                contentDescription = product.title,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )
            if (isOwnListing) {
                Text(
                    text = "Tu anuncio",
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = product.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = product.priceLabel,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            if (isOwnListing) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sin compra ni chat propio",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}


@Composable
private fun noleFieldColors() = noleTextFieldColors()
