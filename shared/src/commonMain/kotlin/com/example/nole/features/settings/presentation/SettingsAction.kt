package com.example.nole.features.settings.presentation

sealed interface SettingsAction {
    data object OnBackClick : SettingsAction
    data class NotificationsToggled(val enabled: Boolean) : SettingsAction
    data class DemoModeToggled(val enabled: Boolean) : SettingsAction
    data object SaveChanges : SettingsAction
    data object ResetDemoData : SettingsAction
    data object Logout : SettingsAction
    data object StatusMessageHandled : SettingsAction
}
