package com.fridgetrack.core.domain.usecase.product

import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.repository.ProductRepository
import javax.inject.Inject

class ScanBarcodeUseCase @Inject constructor(private val repository: ProductRepository) {
    // Returns null if barcode not found in Open Food Facts
    suspend operator fun invoke(barcode: String): Product? = repository.getProductByBarcode(barcode)
}