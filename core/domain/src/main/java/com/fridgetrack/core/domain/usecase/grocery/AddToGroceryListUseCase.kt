package com.fridgetrack.core.domain.usecase.grocery

import com.fridgetrack.core.domain.model.GroceryItem
import com.fridgetrack.core.domain.repository.GroceryRepository
import javax.inject.Inject

class AddToGroceryListUseCase @Inject constructor(private val repository: GroceryRepository) {
    suspend operator fun invoke(item: GroceryItem): Long = repository.addGroceryItem(item)
}

