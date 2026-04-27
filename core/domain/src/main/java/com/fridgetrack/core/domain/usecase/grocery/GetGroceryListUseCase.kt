package com.fridgetrack.core.domain.usecase.grocery

import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.repository.GroceryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetGroceryListUseCase @Inject constructor(private val repository: GroceryRepository) {
    operator fun invoke(): Flow<List<GroceryItem>> = repository.getAllGroceryItems()
}