package com.example.nole.features.marketplace.presentation.sell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nole.core.media.isImageUri
import com.example.nole.core.media.rememberImageBitmapFromUri
import com.example.nole.core.media.rememberImagePicker
import com.example.nole.core.ui.noleTextFieldColors
import com.example.nole.features.marketplace.domain.model.MarketplaceSection
import com.example.nole.features.marketplace.presentation.resolveDrawableResource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@Composable
fun SellItemScreenRoot(
    viewModel: SellItemViewModel,
    onBackClick: () -> Unit = {},
    onPublished: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            launch { snackbarHostState.showSnackbar("Artículo publicado") }
            delay(900)
            onPublished()
            viewModel.onAction(SellItemAction.SuccessHandled)
        }
    }

    SellItemScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when (action) {
                SellItemAction.OnBackClick -> onBackClick()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SellItemScreen(
    state: SellItemUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onAction: (SellItemAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fieldColors = noleTextFieldColors()
    val pickFromGallery = rememberImagePicker { uri ->
        onAction(SellItemAction.ImageSelected(uri))
    }
    val gallerySelected = state.imageName.isImageUri()
    val galleryBitmap = rememberImageBitmapFromUri(
        uri = if (gallerySelected) state.imageName else "",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeContentPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onAction(SellItemAction.OnBackClick) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = colors.onBackground,
                    )
                }
                Text(
                    text = "Vender / Publicar",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Publica un artículo en el catálogo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = state.title,
                        onValueChange = { onAction(SellItemAction.TitleChanged(it)) },
                        label = { Text("Título") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    OutlinedTextField(
                        value = state.description,
                        onValueChange = { onAction(SellItemAction.DescriptionChanged(it)) },
                        label = { Text("Descripción") },
                        minLines = 3,
                        maxLines = 6,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    FieldLabel("Sección")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MarketplaceSection.entries.forEach { section ->
                            ChoiceChip(
                                text = section.title,
                                selected = state.section == section,
                                onClick = { onAction(SellItemAction.SectionSelected(section)) },
                            )
                        }
                    }

                    FieldLabel("Categoría")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.availableSubCategories.forEach { category ->
                            ChoiceChip(
                                text = category,
                                selected = state.subCategory == category,
                                onClick = { onAction(SellItemAction.SubCategorySelected(category)) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.priceInput,
                        onValueChange = { onAction(SellItemAction.PriceChanged(it)) },
                        label = { Text("Precio (€)") },
                        singleLine = true,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    FieldLabel("Estado")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.availableConditions.forEach { condition ->
                            ChoiceChip(
                                text = condition,
                                selected = state.condition == condition,
                                onClick = { onAction(SellItemAction.ConditionSelected(condition)) },
                            )
                        }
                    }

                    FieldLabel("Imagen")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = pickFromGallery,
                            modifier = Modifier.heightIn(min = 44.dp),
                        ) {
                            Text(
                                text = "Seleccionar de galería",
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (gallerySelected) 2.dp else 1.dp,
                                    color = if (gallerySelected) colors.primary else colors.outline,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .background(colors.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                galleryBitmap != null -> {
                                    Image(
                                        bitmap = galleryBitmap,
                                        contentDescription = "Imagen de galería",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                gallerySelected -> {
                                    Icon(
                                        imageVector = Icons.Filled.Image,
                                        contentDescription = "Imagen de galería",
                                        tint = colors.primary,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = Icons.Filled.Image,
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "O elige una foto de ejemplo",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        state.availableImages.forEach { imageName ->
                            val selected = !gallerySelected && state.imageName == imageName
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) colors.primary else colors.outline,
                                        shape = RoundedCornerShape(12.dp),
                                    )
                                    .clickable { onAction(SellItemAction.ImageSelected(imageName)) },
                            ) {
                                Image(
                                    painter = painterResource(resolveDrawableResource(imageName)),
                                    contentDescription = imageName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }

                    state.errorMessage?.let { error ->
                        Text(
                            text = error,
                            color = colors.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }

                    Button(
                        onClick = { onAction(SellItemAction.Submit) },
                        enabled = !state.isSubmitting && !state.isSuccess,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = colors.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = if (state.isSubmitting) "Publicando..." else "Publicar artículo",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        AnimatedVisibility(
            visible = state.isSuccess,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        ) {
            Text(
                text = "Artículo publicado",
                color = colors.onPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primary)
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
                containerColor = colors.surface,
                contentColor = colors.secondary,
                shape = RoundedCornerShape(12.dp),
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    if (selected) {
        Button(
            onClick = onClick,
            modifier = Modifier.heightIn(min = 36.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
            ),
        ) {
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.heightIn(min = 36.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, colors.outline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colors.surfaceVariant,
                contentColor = colors.primary,
            ),
        ) {
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
