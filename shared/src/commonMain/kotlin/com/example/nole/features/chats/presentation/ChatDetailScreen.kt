package com.example.nole.features.chats.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nole.core.ui.noleTextFieldColors
import com.example.nole.features.chats.domain.model.ChatMessage
import com.example.nole.features.marketplace.presentation.CatalogItemImage
import nole.shared.generated.resources.Res
import nole.shared.generated.resources.ic_send
import org.jetbrains.compose.resources.painterResource

// CONECTA EL VIEWMODEL CON LA PANTALLA DE DETALLE DEL CHAT (PATRÓN MVI)
@Composable
fun ChatDetailScreenRoot(
    viewModel: ChatDetailViewModel,
    onBackClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChatDetailScreen(
        state = state,
        onAction = { action ->
            when (action) {
                ChatDetailAction.OnBackClick -> onBackClick()
                else -> viewModel.onAction(action)
            }
        },
    )
}

// PANTALLA PRINCIPAL DE LA CONVERSACIÓN DE UN PRODUCTO
@Composable
fun ChatDetailScreen(
    state: ChatDetailUiState,
    onAction: (ChatDetailAction) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // MUESTRA UN AVISO TEMPORAL (SNACKBAR) CUANDO LLEGA UN FEEDBACK DEL VIEWMODEL
    LaunchedEffect(state.feedbackMessage) {
        val message = state.feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onAction(ChatDetailAction.FeedbackConsumed)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding()
            .imePadding()
            .navigationBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TextButton(
                onClick = { onAction(ChatDetailAction.OnBackClick) },
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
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

            if (state.isMissing) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Conversación no disponible",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            } else {
                ProductChatHeader(state = state)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                )
                // LISTA DESPLAZABLE CON TODOS LOS MENSAJES DE LA CONVERSACIÓN
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.isOwnListing && state.messages.isEmpty()) {
                        Text(
                            text = "No puedes iniciar un chat en tu propio anuncio.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    state.messages.forEach { message ->
                        ChatDetailMessageBubble(message)
                    }
                }
                // BLOQUEA EL ENVÍO SI EL ANUNCIO ES PROPIO Y NO TIENE MENSAJES PREVIOS
                if (state.canCompose) {
                    ChatDetailComposer(
                        draft = state.draftMessage,
                        fieldColors = noleTextFieldColors(),
                        onDraftChanged = { onAction(ChatDetailAction.DraftChanged(it)) },
                        onSend = { onAction(ChatDetailAction.SendMessage) },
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
}

// CABECERA CON LA MINIATURA, TÍTULO, PRECIO Y VENDEDOR DEL ARTÍCULO
@Composable
private fun ProductChatHeader(state: ChatDetailUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CatalogItemImage(
            imageName = state.imageName,
            contentDescription = state.title,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFF3F5F8))
                .padding(4.dp),
            contentScale = ContentScale.Fit,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = state.title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = state.priceLabel,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = if (state.isOwnListing) "Tu anuncio · ${state.sellerUsername}" else state.sellerUsername,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// BURBUJA DE MENSAJE: ALINEADA A LA DERECHA SI ES PROPIO Y A LA IZQUIERDA SI ES DEL VENDEDOR
@Composable
private fun ChatDetailMessageBubble(message: ChatMessage) {
    val colors = MaterialTheme.colorScheme
    val ownMessage = !message.fromSeller
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromSeller) Arrangement.Start else Arrangement.End,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (ownMessage) colors.tertiaryContainer else colors.surfaceVariant)
                .border(
                    width = 1.dp,
                    color = if (ownMessage) colors.tertiary else colors.outline,
                    shape = RoundedCornerShape(12.dp),
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Text(
                text = message.text,
                color = if (ownMessage) colors.onTertiaryContainer else colors.onSurface,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

// BARRA INFERIOR DE ESCRITURA CON CAMPO DE TEXTO Y BOTÓN DE ENVÍO
@Composable
private fun ChatDetailComposer(
    draft: String,
    fieldColors: TextFieldColors,
    onDraftChanged: (String) -> Unit,
    onSend: () -> Unit,
) {
    val canSend = draft.isNotBlank()
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth().background(colors.surface)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(colors.outline),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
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
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (canSend) colors.primary else colors.outline)
                    .clickable(enabled = canSend, onClick = onSend),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_send),
                    contentDescription = "Enviar mensaje",
                    tint = if (canSend) colors.onPrimary else colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}