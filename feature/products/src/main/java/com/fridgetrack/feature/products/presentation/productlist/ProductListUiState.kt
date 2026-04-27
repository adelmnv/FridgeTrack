package com.fridgetrack.feature.products.presentation.productlist

import com.fridgetrack.core.domain.model.Product

data class ProductListUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val selectedFilter: ProductFilter = ProductFilter.ALL,
    val error: String? = null
)

enum class ProductFilter(val displayName: String) {
    ALL("All"),
    EXPIRING_SOON("Expiring Soon"),
    EXPIRED("Expired")
}