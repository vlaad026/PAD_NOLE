package com.example.nole.features.marketplace.presentation.sell

import com.example.nole.features.marketplace.domain.model.MarketplaceSection

sealed interface SellItemAction {
    data object OnBackClick : SellItemAction
    data class TitleChanged(val title: String) : SellItemAction
    data class DescriptionChanged(val description: String) : SellItemAction
    data class SectionSelected(val section: MarketplaceSection) : SellItemAction
    data class SubCategorySelected(val subCategory: String) : SellItemAction
    data class PriceChanged(val price: String) : SellItemAction
    data class ConditionSelected(val condition: String) : SellItemAction
    data class ImageSelected(val imageName: String) : SellItemAction
    data object Submit : SellItemAction
    data object SuccessHandled : SellItemAction
}
