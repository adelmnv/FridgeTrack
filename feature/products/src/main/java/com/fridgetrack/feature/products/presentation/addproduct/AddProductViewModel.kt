package com.fridgetrack.feature.products.presentation.addproduct

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.model.ProductCategory
import com.fridgetrack.core.domain.usecase.product.AddProductUseCase
import com.fridgetrack.core.domain.usecase.product.ScanBarcodeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject

@HiltViewModel
class AddProductViewModel @Inject constructor(
    private val addProduct: AddProductUseCase,
    private val scanBarcode: ScanBarcodeUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddProductUiState())
    val uiState: StateFlow<AddProductUiState> = _uiState.asStateFlow()

    // Called when scanner passes a barcode to this screen
    fun onBarcodeScanned(barcode: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, barcode = barcode) }
            val product = scanBarcode(barcode)
            if (product != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        name = product.name,
                        imageUrl = product.imageUrl,
                        category = product.category,
                        isPrefilledFromBarcode = true
                    )
                }
            } else {
                // Barcode not found — user fills manually, we keep the barcode stored
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isPrefilledFromBarcode = false
                    )
                }
            }
        }
    }

    fun onNameChange(value: String) =
        _uiState.update { it.copy(name = value) }

    fun onQuantityChange(value: String) =
        _uiState.update { it.copy(quantity = value) }

    fun onUnitChange(value: String) =
        _uiState.update { it.copy(unit = value) }

    fun onExpiryDateChange(value: String) =
        _uiState.update { it.copy(expiryDate = value) }

    fun onCategoryChange(value: ProductCategory) =
        _uiState.update { it.copy(category = value) }

    fun onNotesChange(value: String) =
        _uiState.update { it.copy(notes = value) }

    fun onSave() {
        val state = _uiState.value

        // Validate
        if (state.name.isBlank()) {
            _uiState.update { it.copy(error = "Product name is required") }
            return
        }

        val expiryDate = parseDate(state.expiryDate)
        if (expiryDate == null) {
            _uiState.update { it.copy(error = "Enter expiry date as DD/MM/YYYY") }
            return
        }

        val quantity = state.quantity.toIntOrNull()
        if (quantity == null || quantity <= 0) {
            _uiState.update { it.copy(error = "Enter a valid quantity") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            addProduct(
                Product(
                    name = state.name.trim(),
                    barcode = state.barcode,
                    imageUrl = state.imageUrl,
                    quantity = quantity,
                    unit = state.unit,
                    expiryDate = expiryDate,
                    category = state.category,
                    notes = state.notes.trim().ifBlank { null }
                )
            )
            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun onErrorDismissed() =
        _uiState.update { it.copy(error = null) }

    private fun parseDate(input: String): LocalDate? {
        return try {
            LocalDate.parse(input.trim(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: DateTimeParseException) {
            null
        }
    }
}