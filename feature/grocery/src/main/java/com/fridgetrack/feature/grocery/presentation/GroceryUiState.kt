package com.fridgetrack.feature.grocery.presentation

import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.model.ProductCategory

data class GroceryUiState(
    val items: List<GroceryItem> = emptyList(),
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false,
    val newItemName: String = "",
    val newItemQuantity: String = "1",
    val newItemUnit: String = "pcs",
    val newItemCategory: ProductCategory = ProductCategory.OTHER,
    val error: String? = null
) {
    // Convenience splits for UI
    val uncheckedItems get() = items.filter { !it.isChecked }
    val checkedItems get() = items.filter { it.isChecked }
}