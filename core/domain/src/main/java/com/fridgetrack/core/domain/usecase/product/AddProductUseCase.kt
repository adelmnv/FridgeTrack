package com.fridgetrack.core.domain.usecase.product

import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.repository.ProductRepository
import javax.inject.Inject

class AddProductUseCase @Inject constructor(private val repository: ProductRepository) {
    suspend operator fun invoke(product: Product): Long = repository.addProduct(product)
}