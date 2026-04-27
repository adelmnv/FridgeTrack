package com.fridgetrack.core.domain.usecase.product

import com.fridgetrack.core.domain.repository.ProductRepository
import javax.inject.Inject

class DeleteProductUseCase @Inject constructor(private val repository: ProductRepository) {
    suspend operator fun invoke(productId: Long) = repository.deleteProduct(productId)
}