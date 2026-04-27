package com.fridgetrack.core.domain.usecase.product

import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductByIdUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(id: Long): Product? =
        repository.getProductById(id)
}