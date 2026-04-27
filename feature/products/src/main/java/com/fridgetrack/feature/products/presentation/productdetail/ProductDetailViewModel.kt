package com.fridgetrack.feature.products.presentation.productdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.usecase.grocery.AddToGroceryListUseCase
import com.fridgetrack.core.domain.usecase.product.DeleteProductUseCase
import com.fridgetrack.core.domain.usecase.product.GetProductByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val getProductById: GetProductByIdUseCase,
    private val deleteProduct: DeleteProductUseCase,
    private val addToGroceryList: AddToGroceryListUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: Long = checkNotNull(savedStateHandle["productId"])

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        loadProduct()
    }

    private fun loadProduct() {
        viewModelScope.launch {
            val product = getProductById(productId)
            _uiState.update {
                it.copy(product = product, isLoading = false)
            }
        }
    }

    fun onDelete() {
        viewModelScope.launch {
            deleteProduct(productId)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun onDeleteAndAddToGrocery() {
        viewModelScope.launch {
            val product = _uiState.value.product ?: return@launch
            addToGroceryList(
                GroceryItem(
                    name = product.name,
                    quantity = product.quantity,
                    unit = product.unit,
                    category = product.category
                )
            )
            deleteProduct(productId)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun onAddToGrocery() {
        viewModelScope.launch {
            val product = _uiState.value.product ?: return@launch
            addToGroceryList(
                GroceryItem(
                    name = product.name,
                    quantity = product.quantity,
                    unit = product.unit,
                    category = product.category
                )
            )
        }
    }
}