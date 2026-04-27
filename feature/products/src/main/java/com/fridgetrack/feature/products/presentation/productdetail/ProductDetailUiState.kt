package com.fridgetrack.feature.products.presentation.productdetail

import com.fridgetrack.core.domain.model.Product

data class ProductDetailUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
    val isDeleted: Boolean = false,
    val error: String? = null
)