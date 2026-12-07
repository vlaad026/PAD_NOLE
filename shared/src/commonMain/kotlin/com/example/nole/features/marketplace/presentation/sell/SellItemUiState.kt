package com.example.nole.features.marketplace.presentation.sell

import com.example.nole.features.marketplace.domain.model.MarketplaceSection
import com.example.nole.features.marketplace.presentation.dashboard.ProductConditions

val SellFootballImages = listOf(
    "f_1", "f_2", "f_3", "f_4", "f_5", "f_6", "f_7", "f_8", "f_9", "f_10",
    "f_11", "f_12", "f_13", "f_14",
)

val SellCarsImages = listOf(
    "c_1", "c_2", "c_3", "c_4", "c_5", "c_6", "c_7", "c_8", "c_9",
)

data class SellItemUiState(
    val title: String = "",
    val description: String = "",
    val section: MarketplaceSection = MarketplaceSection.FUTBOL,
    val subCategory: String = MarketplaceSection.FUTBOL.categories.first(),
    val priceInput: String = "",
    val condition: String = ProductConditions.first(),
    val imageName: String = SellFootballImages.first(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false,
) {
    val availableSubCategories: List<String>
        get() = section.categories

    val availableImages: List<String>
        get() = when (section) {
            MarketplaceSection.FUTBOL -> SellFootballImages
            MarketplaceSection.COCHES -> SellCarsImages
        }

    val availableConditions: List<String>
        get() = ProductConditions
}
