package com.example.nole.features.settings.presentation

sealed interface SettingsAction {
    data object OnBackClick : SettingsAction
    data class DisplayNameChanged(val value: String) : SettingsAction
    data class NotificationsToggled(val enabled: Boolean) : SettingsAction
    data object SaveChanges : SettingsAction
    data object RequestResetCatalog : SettingsAction
    data object ConfirmResetCatalog : SettingsAction
    data object DismissResetCatalog : SettingsAction
    data object Logout : SettingsAction
    data object StatusMessageHandled : SettingsAction
}