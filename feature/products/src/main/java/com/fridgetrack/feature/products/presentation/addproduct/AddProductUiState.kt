package com.fridgetrack.feature.products.presentation.addproduct

import com.fridgetrack.core.domain.model.ProductCategory

data class AddProductUiState(
    val name: String = "",
    val quantity: String = "1",
    val unit: String = "pcs",
    val expiryDate: String = "",
    val category: ProductCategory = ProductCategory.OTHER,
    val imageUrl: String? = null,
    val barcode: String? = null,
    val notes: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    // When true, fields are pre-filled from barcode — user just confirms
    val isPrefilledFromBarcode: Boolean = false
)