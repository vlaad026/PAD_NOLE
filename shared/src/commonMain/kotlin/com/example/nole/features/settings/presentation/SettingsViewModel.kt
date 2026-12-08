package com.example.nole.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.features.auth.data.InMemoryAuthRepository
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import com.example.nole.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// VIEWMODEL DE AJUSTES Y PERFIL: GESTIONA CAMBIOS DE NOMBRE, NOTIFICACIONES, RESET DE CATÁLOGO Y LOGOUT
class SettingsViewModel(
    private val marketplaceRepository: MarketplaceRepository,
    private val settingsRepository: SettingsRepository,
    private val authRepository: InMemoryAuthRepository,
) : ViewModel() {

    // ESTADO TEMPORAL DE EDICIÓN ANTES DE PULSAR GUARDAR CAMBIOS
    private data class DraftPrefs(
        val displayName: String,
        val notificationsEnabled: Boolean,
        val isResetting: Boolean = false,
        val showResetConfirm: Boolean = false,
        val statusMessage: String? = null,
    )

    private val draft = MutableStateFlow(
        DraftPrefs(
            displayName = authRepository.currentUser.value?.username.orEmpty(),
            notificationsEnabled = settingsRepository.preferences.value.notificationsEnabled,
        ),
    )

    // COMBINA EL BORRADOR LOCAL CON LOS DATOS GUARDADOS PARA DETECTAR SI HAY CAMBIOS SIN GUARDAR
    val state: StateFlow<SettingsUiState> = combine(
        draft,
        settingsRepository.preferences,
        authRepository.currentUser,
    ) { prefs, saved, user ->
        val savedName = user?.username.orEmpty()
        SettingsUiState(
            displayName = prefs.displayName,
            email = user?.email.orEmpty(),
            notificationsEnabled = prefs.notificationsEnabled,
            hasUnsavedChanges = prefs.displayName.trim() != savedName ||
                    prefs.notificationsEnabled != saved.notificationsEnabled,
            isResetting = prefs.isResetting,
            showResetConfirm = prefs.showResetConfirm,
            statusMessage = prefs.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsUiState(
            displayName = authRepository.currentUser.value?.username.orEmpty(),
            email = authRepository.currentUser.value?.email.orEmpty(),
            notificationsEnabled = settingsRepository.preferences.value.notificationsEnabled,
        ),
    )

    // GESTIONA LAS ACCIONES DE LA PANTALLA DE AJUSTES (PATRÓN MVI)
    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.OnBackClick -> Unit
            is SettingsAction.DisplayNameChanged -> {
                draft.update { it.copy(displayName = action.value) }
            }
            is SettingsAction.NotificationsToggled -> {
                draft.update { it.copy(notificationsEnabled = action.enabled) }
            }
            SettingsAction.SaveChanges -> saveChanges()
            SettingsAction.RequestResetCatalog -> {
                draft.update { it.copy(showResetConfirm = true) }
            }
            SettingsAction.DismissResetCatalog -> {
                draft.update { it.copy(showResetConfirm = false) }
            }
            SettingsAction.ConfirmResetCatalog -> {
                draft.update { it.copy(showResetConfirm = false) }
                resetCatalog()
            }
            SettingsAction.Logout -> authRepository.logout()
            SettingsAction.StatusMessageHandled -> {
                draft.update { it.copy(statusMessage = null) }
            }
        }
    }

    // VALIDA Y GUARDA EL NUEVO NOMBRE Y/O PREFERENCIAS DE NOTIFICACIONES SI HAN CAMBIADO
    private fun saveChanges() {
        val current = draft.value
        val savedPrefs = settingsRepository.preferences.value
        val savedName = authRepository.currentUser.value?.username.orEmpty()
        val nameChanged = current.displayName.trim() != savedName
        val notificationsChanged = current.notificationsEnabled != savedPrefs.notificationsEnabled
        if (!nameChanged && !notificationsChanged) return

        if (nameChanged) {
            val error = authRepository.updateDisplayName(current.displayName)
            if (error != null) {
                draft.update { it.copy(statusMessage = error) }
                return
            }
        }
        if (notificationsChanged) {
            settingsRepository.savePreferences(
                notificationsEnabled = current.notificationsEnabled,
            )
        }
        draft.update {
            it.copy(
                displayName = authRepository.currentUser.value?.username.orEmpty(),
                statusMessage = "Cambios guardados",
            )
        }
    }

    // RESTAURA LOS DATOS INICIALES DEL CATÁLOGO EN MODO DEMO Y NOTIFICA EL RESULTADO
    private fun resetCatalog() {
        if (draft.value.isResetting) return
        draft.update { it.copy(isResetting = true, statusMessage = null) }
        viewModelScope.launch {
            val ok = marketplaceRepository.resetDemoData()
            draft.update {
                it.copy(
                    isResetting = false,
                    statusMessage = if (ok) {
                        "Catálogo restaurado"
                    } else {
                        "No se pudo restaurar el catálogo"
                    },
                )
            }
        }
    }
}