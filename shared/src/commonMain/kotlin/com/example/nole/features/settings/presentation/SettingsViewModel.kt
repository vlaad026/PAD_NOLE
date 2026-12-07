package com.example.nole.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import com.example.nole.features.settings.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: MarketplaceRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private data class DraftPrefs(
        val notificationsEnabled: Boolean,
        val demoModeEnabled: Boolean,
        val isResetting: Boolean = false,
        val statusMessage: String? = null,
    )

    private val draft = MutableStateFlow(
        DraftPrefs(
            notificationsEnabled = settingsRepository.preferences.value.notificationsEnabled,
            demoModeEnabled = settingsRepository.preferences.value.demoModeEnabled,
        ),
    )

    val state: StateFlow<SettingsUiState> = combine(
        draft,
        settingsRepository.preferences,
        repository.currentUser,
    ) { prefs, saved, user ->
        SettingsUiState(
            userId = user?.id.orEmpty(),
            username = user?.username.orEmpty(),
            email = user?.email.orEmpty(),
            notificationsEnabled = prefs.notificationsEnabled,
            demoModeEnabled = prefs.demoModeEnabled,
            hasUnsavedChanges = prefs.notificationsEnabled != saved.notificationsEnabled ||
                prefs.demoModeEnabled != saved.demoModeEnabled,
            isResetting = prefs.isResetting,
            statusMessage = prefs.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SettingsUiState(
            notificationsEnabled = settingsRepository.preferences.value.notificationsEnabled,
            demoModeEnabled = settingsRepository.preferences.value.demoModeEnabled,
        ),
    )

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.OnBackClick -> Unit
            is SettingsAction.NotificationsToggled -> {
                draft.update { it.copy(notificationsEnabled = action.enabled) }
            }
            is SettingsAction.DemoModeToggled -> {
                draft.update { it.copy(demoModeEnabled = action.enabled) }
            }
            SettingsAction.SaveChanges -> saveChanges()
            SettingsAction.ResetDemoData -> resetDemoData()
            SettingsAction.Logout -> repository.logout()
            SettingsAction.StatusMessageHandled -> {
                draft.update { it.copy(statusMessage = null) }
            }
        }
    }

    private fun saveChanges() {
        val current = draft.value
        val saved = settingsRepository.preferences.value
        if (
            current.notificationsEnabled == saved.notificationsEnabled &&
            current.demoModeEnabled == saved.demoModeEnabled
        ) {
            return
        }
        settingsRepository.savePreferences(
            notificationsEnabled = current.notificationsEnabled,
            demoModeEnabled = current.demoModeEnabled,
        )
        draft.update { it.copy(statusMessage = "Preferencias guardadas") }
    }

    private fun resetDemoData() {
        if (draft.value.isResetting) return
        draft.update { it.copy(isResetting = true, statusMessage = null) }
        viewModelScope.launch {
            val ok = repository.resetDemoData()
            draft.update {
                it.copy(
                    isResetting = false,
                    statusMessage = if (ok) {
                        "Datos de prueba reiniciados"
                    } else {
                        "No se pudieron reiniciar los datos de prueba"
                    },
                )
            }
        }
    }
}
