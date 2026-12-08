package com.example.nole.features.marketplace.presentation.sell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nole.core.media.isImageUri
import com.example.nole.features.marketplace.domain.model.CatalogItem
import com.example.nole.features.marketplace.domain.model.MarketplaceSection
import com.example.nole.features.marketplace.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SellItemViewModel(
    private val repository: MarketplaceRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SellItemUiState())
    val state: StateFlow<SellItemUiState> = _uiState.asStateFlow()

    fun onAction(action: SellItemAction) {
        when (action) {
            SellItemAction.OnBackClick -> Unit
            is SellItemAction.TitleChanged -> {
                _uiState.update { it.copy(title = action.title, errorMessage = null) }
            }
            is SellItemAction.DescriptionChanged -> {
                _uiState.update { it.copy(description = action.description, errorMessage = null) }
            }
            is SellItemAction.SectionSelected -> selectSection(action.section)
            is SellItemAction.SubCategorySelected -> {
                _uiState.update { it.copy(subCategory = action.subCategory, errorMessage = null) }
            }
            is SellItemAction.PriceChanged -> {
                _uiState.update { it.copy(priceInput = action.price, errorMessage = null) }
            }
            is SellItemAction.ConditionSelected -> {
                _uiState.update { it.copy(condition = action.condition, errorMessage = null) }
            }
            is SellItemAction.ImageSelected -> {
                // Gallery URIs (file:// / content://) become the active image and stay
                // selected until the user picks another image or a preset.
                _uiState.update { it.copy(imageName = action.imageName, errorMessage = null) }
            }
            SellItemAction.Submit -> submit()
            SellItemAction.SuccessHandled -> {
                _uiState.update { it.copy(isSuccess = false) }
            }
        }
    }

    private fun selectSection(section: MarketplaceSection) {
        _uiState.update { current ->
            val subCategory = section.categories.firstOrNull {
                it == current.subCategory
            } ?: section.categories.first()
            val images = when (section) {
                MarketplaceSection.FUTBOL -> SellFootballImages
                MarketplaceSection.COCHES -> SellCarsImages
            }
            val imageName = when {
                current.imageName.isImageUri() -> current.imageName
                current.imageName in images -> current.imageName
                else -> images.first()
            }
            current.copy(
                section = section,
                subCategory = subCategory,
                imageName = imageName,
                errorMessage = null,
            )
        }
    }

    private fun submit() {
        val current = _uiState.value
        if (current.isSubmitting) return

        val title = current.title.trim()
        if (title.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "El título es obligatorio") }
            return
        }

        val price = current.priceInput.trim().replace(',', '.').toDoubleOrNull()
        if (price == null || price <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Introduce un precio válido") }
            return
        }

        if (current.subCategory.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Selecciona una categoría") }
            return
        }

        if (current.condition.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Selecciona un estado") }
            return
        }

        if (current.imageName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Selecciona una imagen") }
            return
        }

        if (repository.currentUser.value == null) {
            _uiState.update { it.copy(errorMessage = "Inicia sesión para publicar un artículo") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val published = repository.publish(
                CatalogItem(
                    id = "",
                    sellerId = "",
                    sellerName = "",
                    title = title,
                    description = current.description.trim(),
                    price = price,
                    category = current.section.title,
                    subCategory = current.subCategory,
                    condition = current.condition,
                    imageName = current.imageName,
                    images = listOf(current.imageName),
                ),
            )
            _uiState.update {
                if (published) {
                    SellItemUiState(isSuccess = true)
                } else {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = "No se ha podido publicar el artículo",
                    )
                }
            }
        }
    }
}
