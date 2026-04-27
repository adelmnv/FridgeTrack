package com.fridgetrack.feature.grocery.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.model.ProductCategory
import com.fridgetrack.core.domain.usecase.grocery.AddToGroceryListUseCase
import com.fridgetrack.core.domain.usecase.grocery.DeleteGroceryItemUseCase
import com.fridgetrack.core.domain.usecase.grocery.GetGroceryListUseCase
import com.fridgetrack.core.domain.usecase.grocery.ToggleGroceryItemUseCase
import com.fridgetrack.core.domain.usecase.grocery.ClearCheckedItemsUseCase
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
class GroceryViewModel @Inject constructor(
    private val getGroceryList: GetGroceryListUseCase,
    private val addToGroceryList: AddToGroceryListUseCase,
    private val toggleGroceryItem: ToggleGroceryItemUseCase,
    private val deleteGroceryItem: DeleteGroceryItemUseCase,
    private val clearCheckedItems: ClearCheckedItemsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroceryUiState())
    val uiState: StateFlow<GroceryUiState> = _uiState.asStateFlow()

    init {
        loadItems()
    }

    private fun loadItems() {
        getGroceryList()
            .onEach { items ->
                _uiState.update {
                    it.copy(isLoading = false, items = items)
                }
            }
            .catch { e ->
                _uiState.update {
                    it.copy(isLoading = false, error = e.message)
                }
            }
            .launchIn(viewModelScope)
    }

    fun onShowAddDialog() =
        _uiState.update { it.copy(showAddDialog = true) }

    fun onDismissAddDialog() =
        _uiState.update {
            it.copy(
                showAddDialog = false,
                newItemName = "",
                newItemQuantity = "1",
                newItemUnit = "pcs",
                newItemCategory = ProductCategory.OTHER
            )
        }

    fun onNewItemNameChange(value: String) =
        _uiState.update { it.copy(newItemName = value) }

    fun onNewItemQuantityChange(value: String) =
        _uiState.update { it.copy(newItemQuantity = value) }

    fun onNewItemUnitChange(value: String) =
        _uiState.update { it.copy(newItemUnit = value) }

    fun onNewItemCategoryChange(value: ProductCategory) =
        _uiState.update { it.copy(newItemCategory = value) }

    fun onAddItem() {
        val state = _uiState.value
        if (state.newItemName.isBlank()) {
            _uiState.update { it.copy(error = "Item name is required") }
            return
        }
        val quantity = state.newItemQuantity.toIntOrNull() ?: 1
        viewModelScope.launch {
            addToGroceryList(
                GroceryItem(
                    name = state.newItemName.trim(),
                    quantity = quantity,
                    unit = state.newItemUnit,
                    category = state.newItemCategory
                )
            )
            onDismissAddDialog()
        }
    }

    fun onToggleItem(itemId: Long) {
        viewModelScope.launch {
            toggleGroceryItem(itemId)
        }
    }

    fun onDeleteItem(itemId: Long) {
        viewModelScope.launch {
            deleteGroceryItem(itemId)
        }
    }

    fun onClearCheckedItems() {
        viewModelScope.launch {
            clearCheckedItems()
        }
    }

    fun onErrorDismissed() =
        _uiState.update { it.copy(error = null) }
}