package com.example.nole.features.marketplace.presentation.exchange


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffold
import androidx.compose.material3.adaptive.layout.SupportingPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberSupportingPaneScaffoldNavigator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nole.core.ui.noleTextFieldColors
import com.example.nole.features.chats.domain.model.ChatMessage
import com.example.nole.features.marketplace.presentation.CatalogItemImage
import kotlinx.coroutines.launch
import nole.shared.generated.resources.Res
import nole.shared.generated.resources.ic_arrow_left
import nole.shared.generated.resources.ic_arrow_right
import nole.shared.generated.resources.ic_bag
import nole.shared.generated.resources.ic_chat
import nole.shared.generated.resources.ic_person
import nole.shared.generated.resources.ic_send
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource


private const val DefaultDeliveryLabel = "A acordar"


@Composable
fun ExchangeScreenRoot(
    viewModel: ExchangeViewModel,
    onBackClick: () -> Unit = {},
    onNavigateToChats: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onOpenChat: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ExchangeScreen(
        state = state,
        onAction = { action ->
            when (action) {
                ExchangeAction.OnBackClick -> onBackClick()
                ExchangeAction.OnNavigateToChats -> onNavigateToChats()
                ExchangeAction.OnNavigateToSettings -> onNavigateToSettings()
                ExchangeAction.OnOpenChat -> onOpenChat()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun ExchangeScreen(
    state: ExchangeUiState,
    onAction: (ExchangeAction) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val purchaseBanner = state.purchaseMessage

    LaunchedEffect(state.purchaseMessage) {
        val message = state.purchaseMessage ?: return@LaunchedEffect
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        snackbarHostState.showSnackbar(message)
        onAction(ExchangeAction.PurchaseMessageConsumed)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding(),
    ) {
        val isCompact = maxWidth < 600.dp

        Column(modifier = Modifier.fillMaxSize()) {
            ExchangeHeader(
                onBackClick = { onAction(ExchangeAction.OnBackClick) },
                onNavigateToChats = { onAction(ExchangeAction.OnNavigateToChats) },
                onNavigateToSettings = { onAction(ExchangeAction.OnNavigateToSettings) },
            )

            if (state.isMissing) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Artículo no disponible",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else if (isCompact) {
                CompactExchangeContent(
                    state = state,
                    onAction = onAction,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            } else {
                WideExchangeContent(
                    state = state,
                    onAction = onAction,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }

        AnimatedVisibility(
            visible = purchaseBanner != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        ) {
            Text(
                text = purchaseBanner.orEmpty(),
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.secondary,
                shape = RoundedCornerShape(12.dp),
            )
        }
    }

    if (state.showPurchaseDialog) {
        AlertDialog(
            onDismissRequest = { onAction(ExchangeAction.DismissPurchase) },
            confirmButton = {
                TextButton(onClick = { onAction(ExchangeAction.ConfirmPurchase) }) {
                    Text(
                        text = "Aceptar",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(ExchangeAction.DismissPurchase) }) {
                    Text(text = "Cancelar", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            title = {
                Text(text = "Confirmar compra", color = MaterialTheme.colorScheme.onSurface)
            },
            text = {
                Text(
                    text = "¿Quieres comprar \"${state.title}\" por ${state.priceLabel}?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
        )
    }
}

@Composable
private fun CompactExchangeContent(
    state: ExchangeUiState,
    onAction: (ExchangeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!state.isOwnListing) {
                CompactExchangeBottomBar(
                    isSold = state.isSold,
                    onBuyClick = { onAction(ExchangeAction.BuyClick) },
                    onOpenChat = { onAction(ExchangeAction.OnOpenChat) },
                )
            }
        },
    ) { innerPadding ->
        ProductPane(
            state = state,
            onPreviousImage = { onAction(ExchangeAction.PreviousImage) },
            onNextImage = { onAction(ExchangeAction.NextImage) },
            onSelectImage = { onAction(ExchangeAction.SelectImage(it)) },
            onBuyClick = { onAction(ExchangeAction.BuyClick) },
            showInlinePurchaseAction = false,
            showSellerCard = true,
            showAttributeChips = true,
            imageHeight = 260.dp,
            imageContentScale = ContentScale.Crop,
            imageInset = 0.dp,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}

@Composable
private fun CompactExchangeBottomBar(
    isSold: Boolean,
    onBuyClick: () -> Unit,
    onOpenChat: () -> Unit,
) {
    Surface(
        tonalElevation = 3.dp,
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (isSold) {
                Text(
                    text = "Vendido",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
            } else {
                Button(
                    onClick = onBuyClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_bag),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Comprar",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            OutlinedButton(
                onClick = onOpenChat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_chat),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Abrir chat",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun WideExchangeContent(
    state: ExchangeUiState,
    onAction: (ExchangeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val navigator = rememberSupportingPaneScaffoldNavigator<Nothing>()
    val scope = rememberCoroutineScope()
    val chatHidden =
        navigator.scaffoldValue[SupportingPaneScaffoldRole.Supporting] == PaneAdaptedValue.Hidden

    SupportingPaneScaffold(
        directive = navigator.scaffoldDirective,
        value = navigator.scaffoldValue,
        modifier = modifier,
        mainPane = {
            AnimatedPane {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProductPane(
                        state = state,
                        onPreviousImage = { onAction(ExchangeAction.PreviousImage) },
                        onNextImage = { onAction(ExchangeAction.NextImage) },
                        onSelectImage = { onAction(ExchangeAction.SelectImage(it)) },
                        onBuyClick = { onAction(ExchangeAction.BuyClick) },
                        showOpenChatAction = false,
                        modifier = Modifier.fillMaxSize(),
                    )
                    val showChatFab = chatHidden &&
                        (!state.isOwnListing || state.messages.isNotEmpty())
                    if (showChatFab) {
                        FloatingActionButton(
                            onClick = {
                                scope.launch {
                                    navigator.navigateTo(SupportingPaneScaffoldRole.Supporting)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(16.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_chat),
                                contentDescription = if (state.isOwnListing) {
                                    "Abrir chat del anuncio"
                                } else {
                                    "Abrir chat con el vendedor"
                                },
                            )
                        }
                    }
                }
            }
        },
        supportingPane = {
            AnimatedPane {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (navigator.scaffoldValue[SupportingPaneScaffoldRole.Main] ==
                        PaneAdaptedValue.Hidden
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    scope.launch { navigator.navigateBack() }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver al artículo",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "Chat",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                    ChatPane(
                        sellerUsername = state.sellerUsername,
                        messages = state.messages,
                        draft = state.draftMessage,
                        isOwnListing = state.isOwnListing,
                        onDraftChanged = { onAction(ExchangeAction.DraftChanged(it)) },
                        onSend = { onAction(ExchangeAction.SendMessage) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .imePadding()
                            .navigationBarsPadding(),
                    )
                }
            }
        },
    )
}


@Composable
private fun ExchangeHeader(
    onBackClick: () -> Unit,
    onNavigateToChats: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onBackClick,
            modifier = Modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        ) {
            Text(
                text = "❮ Volver",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        OutlinedButton(
            onClick = onNavigateToChats,
            modifier = Modifier.height(40.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_chat),
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Chats",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
            onClick = onNavigateToSettings,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_person),
                contentDescription = "Ajustes",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductPane(
    state: ExchangeUiState,
    onPreviousImage: () -> Unit,
    onNextImage: () -> Unit,
    onSelectImage: (Int) -> Unit,
    onBuyClick: () -> Unit,
    onOpenChat: () -> Unit = {},
    showOpenChatAction: Boolean = false,
    showInlinePurchaseAction: Boolean = true,
    showSellerCard: Boolean = false,
    showAttributeChips: Boolean = false,
    imageHeight: Dp = 360.dp,
    imageContentScale: ContentScale = ContentScale.Fit,
    imageInset: Dp = 12.dp,
    modifier: Modifier = Modifier,
) {
    val images = state.images.ifEmpty { listOf(state.imageName).filter { it.isNotBlank() } }
    val index = if (images.isEmpty()) 0 else state.imageIndex.mod(images.size)
    val hasGallery = images.size > 1
    val pagerState = rememberPagerState(initialPage = index, pageCount = { images.size.coerceAtLeast(1) })

    LaunchedEffect(index, images.size) {
        if (images.isNotEmpty() && pagerState.currentPage != index) {
            pagerState.scrollToPage(index)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (hasGallery && pagerState.currentPage != index) {
            onSelectImage(pagerState.currentPage)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF3F5F8))
        ) {
            if (images.isEmpty()) {
                Box(Modifier.fillMaxSize())
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    userScrollEnabled = hasGallery,
                ) { page ->
                    CatalogItemImage(
                        imageName = images[page],
                        contentDescription = state.title,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(imageInset),
                        contentScale = imageContentScale,
                    )
                }
            }
            if (hasGallery) {
                GalleryArrow(
                    icon = Res.drawable.ic_arrow_left,
                    description = "Imagen anterior",
                    onClick = onPreviousImage,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
                )
                GalleryArrow(
                    icon = Res.drawable.ic_arrow_right,
                    description = "Imagen siguiente",
                    onClick = onNextImage,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                )
                Text(
                    text = "${index + 1} / ${images.size}",
                    color = Color(0xFFF1F5F9),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC0F172A))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        if (hasGallery) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                images.forEachIndexed { imagePosition, _ ->
                    val selected = imagePosition == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            )
                            .clickable { onSelectImage(imagePosition) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                images.forEachIndexed { imagePosition, name ->
                    val selected = imagePosition == index
                    CatalogItemImage(
                        imageName = name,
                        contentDescription = "Foto ${imagePosition + 1}",
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF3F5F8))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                },
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable { onSelectImage(imagePosition) }
                            .padding(4.dp),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }

        Text(
            text = state.title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        if (state.isOwnListing) {
            Text(
                text = "Tu anuncio",
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Text(
            text = state.priceLabel,
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        if (showSellerCard) {
            SellerCard(sellerUsername = state.sellerUsername)
        }
        if (showAttributeChips) {
            AttributeChipsRow(
                category = state.subCategory.ifBlank { state.section.title },
                condition = state.condition,
                delivery = DefaultDeliveryLabel,
            )
        } else {
            Text(
                text = listOf(state.subCategory, state.condition).filter { it.isNotBlank() }.joinToString(" · "),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Text(
            text = state.description,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
        if (showInlinePurchaseAction) {
            PurchaseAction(
                isSold = state.isSold,
                isOwnListing = state.isOwnListing,
                showOpenChatAction = showOpenChatAction,
                onBuyClick = onBuyClick,
                onOpenChat = onOpenChat,
            )
        }
    }
}

@Composable
private fun SellerCard(
    sellerUsername: String,
) {
    val initial = sellerUsername.firstOrNull()?.uppercase().orEmpty().ifBlank { "?" }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initial,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = sellerUsername.ifBlank { "Vendedor" },
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Vendedor verificado",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttributeChipsRow(
    category: String,
    condition: String,
    delivery: String,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AttributeChip(label = "Categoría", value = category)
        AttributeChip(label = "Estado", value = condition)
        AttributeChip(label = "Entrega", value = delivery)
    }
}

@Composable
private fun AttributeChip(
    label: String,
    value: String,
) {
    val display = value.ifBlank { "—" }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = display,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}


@Composable
private fun PurchaseAction(
    isSold: Boolean,
    isOwnListing: Boolean,
    showOpenChatAction: Boolean,
    onBuyClick: () -> Unit,
    onOpenChat: () -> Unit,
) {
    when {
        isOwnListing -> {
            // En móvil Comprar/Abrir chat quedan ocultos; en desktop se mantiene el aviso.
            if (!showOpenChatAction) {
                Text(
                    text = "No puedes comprar tu propio anuncio",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        else -> {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isSold) {
                    Text(
                        text = "Vendido",
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                } else {
                    Button(
                        onClick = onBuyClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_bag),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Comprar",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
                if (showOpenChatAction) {
                    OutlinedButton(
                        onClick = onOpenChat,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                        ),
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_chat),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Abrir chat",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun GalleryArrow(
    icon: DrawableResource,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(0xE6F3F5F8)),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = description,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
    }
}


@Composable
private fun ChatPane(
    sellerUsername: String,
    messages: List<ChatMessage>,
    draft: String,
    isOwnListing: Boolean,
    onDraftChanged: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldColors = noleFieldColors()
    val initial = sellerUsername.firstOrNull()?.uppercase().orEmpty()
    val canStartSelfChat = !isOwnListing || messages.isNotEmpty()

    Column(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isOwnListing) "Tu anuncio" else sellerUsername,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                if (isOwnListing) {
                    Text(
                        text = sellerUsername,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isOwnListing && messages.isEmpty()) {
                Text(
                    text = "No puedes iniciar un chat en tu propio anuncio.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            messages.forEach { message ->
                MessageBubble(message)
            }
        }
        if (canStartSelfChat) {
            MessageComposer(
                draft = draft,
                fieldColors = fieldColors,
                onDraftChanged = onDraftChanged,
                onSend = onSend
            )
        } else {
            Text(
                text = "Chat deshabilitado en tus anuncios",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}


@Composable
private fun MessageBubble(
    message: ChatMessage,
    maxBubbleWidth: Dp? = null,
) {
    val colors = MaterialTheme.colorScheme
    val ownMessage = !message.fromSeller
    val bubbleModifier = if (maxBubbleWidth == null) {
        Modifier.fillMaxWidth(0.92f)
    } else {
        Modifier.widthIn(max = maxBubbleWidth)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromSeller) Arrangement.Start else Arrangement.End
    ) {
        Box(
            modifier = bubbleModifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (ownMessage) colors.tertiaryContainer else colors.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = if (ownMessage) colors.tertiary else colors.outline,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.text,
                color = if (ownMessage) colors.onTertiaryContainer else colors.onSurface,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


@Composable
private fun MessageComposer(
    draft: String,
    fieldColors: TextFieldColors,
    onDraftChanged: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canSend = draft.isNotBlank()
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth().background(colors.surface)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.outline)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftChanged,
                placeholder = {
                    Text(
                        text = "Envía un mensaje...",
                        maxLines = 1,
                        softWrap = false,
                    )
                },
                singleLine = true,
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = { if (canSend) onSend() },
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (canSend) colors.primary else colors.outline)
                    .clickable(enabled = canSend, onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_send),
                    contentDescription = "Enviar mensaje",
                    tint = if (canSend) colors.onPrimary else colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


@Composable
private fun noleFieldColors() = noleTextFieldColors()
