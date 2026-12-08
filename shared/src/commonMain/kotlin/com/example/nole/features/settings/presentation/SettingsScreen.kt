package com.example.nole.features.settings.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nole.core.ui.noleTextFieldColors
import nole.shared.generated.resources.Res
import nole.shared.generated.resources.ic_person
import org.jetbrains.compose.resources.painterResource

// CONECTA EL VIEWMODEL CON LA PANTALLA DE AJUSTES Y GESTIONA LA NAVEGACIÓN (PATRÓN MVI)
@Composable
fun SettingsScreenRoot(
    viewModel: SettingsViewModel,
    onBackClick: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SettingsScreen(
        state = state,
        onAction = { action ->
            when (action) {
                SettingsAction.OnBackClick -> onBackClick()
                else -> viewModel.onAction(action)
            }
        },
    )
}

// PANTALLA DE PERFIL Y AJUSTES: EDICIÓN DE NOMBRE, NOTIFICACIONES, RESET DE CATÁLOGO Y CIERRE DE SESIÓN
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current
    val fieldColors = noleTextFieldColors()
    val statusBanner = state.statusMessage

    // MUESTRA UN AVISO VISUAL Y HÁPTICO CUANDO EL VIEWMODEL NOTIFICA UN CAMBIO O ERROR
    LaunchedEffect(state.statusMessage) {
        val message = state.statusMessage ?: return@LaunchedEffect
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        snackbarHostState.showSnackbar(message)
        onAction(SettingsAction.StatusMessageHandled)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .safeContentPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // CABECERA CON EL BOTÓN DE VOLVER Y TÍTULO DE LA SECCIÓN
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onAction(SettingsAction.OnBackClick) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = colors.onBackground,
                    )
                }
                Text(
                    text = "Ajustes y perfil",
                    color = colors.onBackground,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {

                // SECCIÓN DE PERFIL: PERMITE EDITAR EL NOMBRE VISIBLE Y MUESTRA EL CORREO DE LA CUENTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_person),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.size(10.dp))
                        Text(
                            text = "Perfil",
                            color = colors.onBackground,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedTextField(
                        value = state.displayName,
                        onValueChange = { onAction(SettingsAction.DisplayNameChanged(it)) },
                        label = { Text("Nombre") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    ProfileRow(label = "Correo", value = state.email.ifBlank { "—" })
                }

                HorizontalDivider(color = colors.outlineVariant)

                // SECCIÓN DE PREFERENCIAS: INTERRUPTOR DE NOTIFICACIONES Y BOTÓN PARA GUARDAR CAMBIOS
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Preferencias",
                        color = colors.onBackground,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    PreferenceSwitchRow(
                        title = "Notificaciones",
                        subtitle = "Avisos de chats y actividad del marketplace",
                        checked = state.notificationsEnabled,
                        onCheckedChange = { onAction(SettingsAction.NotificationsToggled(it)) },
                    )
                    Button(
                        onClick = { onAction(SettingsAction.SaveChanges) },
                        enabled = state.hasUnsavedChanges,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .height(48.dp),
                    ) {
                        Text(
                            text = "Guardar cambios",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                HorizontalDivider(color = colors.outlineVariant)

                // SECCIÓN DE CATÁLOGO: PERMITE REINICIAR LOS DATOS INICIALES EN EL MODO DEMO
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Catálogo",
                        color = colors.onBackground,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Restaura el catálogo inicial en memoria sin cerrar la sesión.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.RequestResetCatalog) },
                        enabled = !state.isResetting,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (state.isResetting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.size(10.dp))
                        }
                        Text(
                            text = if (state.isResetting) {
                                "Restaurando…"
                            } else {
                                "Restaurar catálogo inicial"
                            },
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // BOTÓN DE CIERRE DE SESIÓN
                Button(
                    onClick = { onAction(SettingsAction.Logout) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .height(50.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Cerrar sesión",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // BANNER FLOTANTE CON ANIMACIÓN PARA CONFIRMAR CAMBIOS GUARDADOS
        AnimatedVisibility(
            visible = statusBanner != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 72.dp),
        ) {
            Text(
                text = statusBanner.orEmpty(),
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

    // DIÁLOGO DE CONFIRMACIÓN ANTES DE RESTAURAR EL CATÁLOGO INICIAL
    if (state.showResetConfirm) {
        AlertDialog(
            onDismissRequest = { onAction(SettingsAction.DismissResetCatalog) },
            confirmButton = {
                TextButton(onClick = { onAction(SettingsAction.ConfirmResetCatalog) }) {
                    Text(
                        text = "Restaurar",
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(SettingsAction.DismissResetCatalog) }) {
                    Text(text = "Cancelar", color = colors.onSurface)
                }
            },
            title = {
                Text(text = "Restaurar catálogo", color = colors.onSurface)
            },
            text = {
                Text(
                    text = "Se restaurará el catálogo inicial y se borrarán los chats demo. La sesión no se cierra.",
                    color = colors.onSurfaceVariant,
                )
            },
            containerColor = colors.surface,
        )
    }
}

// FILA DE SOLO LECTURA PARA MOSTRAR UN DATO DEL PERFIL (ETIQUETA Y VALOR)
@Composable
private fun ProfileRow(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium,
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
        )
    }
}

// FILA CON INTERRUPTOR (SWITCH) PARA ACTIVAR O DESACTIVAR UNA PREFERENCIA
@Composable
private fun PreferenceSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}