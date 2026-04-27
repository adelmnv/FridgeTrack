package com.fridgetrack.feature.products.presentation.productlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.usecase.product.DeleteProductUseCase
import com.fridgetrack.core.domain.usecase.product.GetAllProductsUseCase
import com.fridgetrack.core.domain.usecase.product.GetExpiredProductsUseCase
import com.fridgetrack.core.domain.usecase.product.GetExpiringProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val getAllProducts: GetAllProductsUseCase,
    private val getExpiringProducts: GetExpiringProductsUseCase,
    private val getExpiredProducts: GetExpiredProductsUseCase,
    private val deleteProduct: DeleteProductUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    init {
        loadProducts()
    }

    fun onFilterSelected(filter: ProductFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        loadProducts()
    }

    fun onDeleteProduct(productId: Long) {
        viewModelScope.launch {
            deleteProduct(productId)
        }
    }

    private fun loadProducts() {
        val flow = when (_uiState.value.selectedFilter) {
            ProductFilter.ALL -> getAllProducts()
            ProductFilter.EXPIRING_SOON -> getExpiringProducts(withinDays = 3)
            ProductFilter.EXPIRED -> getExpiredProducts()
        }

        flow
            .onEach { products ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        products = products,
                        error = null
                    )
                }
            }
            .catch { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
            .launchIn(viewModelScope)
    }
}