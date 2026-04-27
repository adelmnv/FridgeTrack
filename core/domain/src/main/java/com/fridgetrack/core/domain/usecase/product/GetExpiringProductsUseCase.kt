package com.fridgetrack.core.domain.usecase.product

import com.fridgetrack.core.domain.model.Product
import com.fridgetrack.core.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExpiringProductsUseCase @Inject constructor(private val repository: ProductRepository) {
    operator fun invoke(withinDays: Int = 3): Flow<List<Product>> = repository.getExpiringProducts(withinDays)
}