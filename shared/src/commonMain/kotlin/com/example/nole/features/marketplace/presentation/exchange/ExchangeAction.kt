package com.example.nole.features.marketplace.presentation.exchange

sealed interface ExchangeAction {
    data object OnBackClick : ExchangeAction
    data object OnNavigateToChats : ExchangeAction
    data object OnNavigateToSettings : ExchangeAction
    data object OnOpenChat : ExchangeAction
    data object PreviousImage : ExchangeAction
    data object NextImage : ExchangeAction
    data class SelectImage(val index: Int) : ExchangeAction
    data object BuyClick : ExchangeAction
    data object DismissPurchase : ExchangeAction
    data object ConfirmPurchase : ExchangeAction
    data object PurchaseMessageConsumed : ExchangeAction
    data class DraftChanged(val message: String) : ExchangeAction
    data object SendMessage : ExchangeAction
}
