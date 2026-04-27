package com.fridgetrack.core.domain.usecase.grocery

import com.fridgetrack.core.domain.repository.GroceryRepository
import javax.inject.Inject

class ToggleGroceryItemUseCase @Inject constructor(
    private val repository: GroceryRepository
) {
    suspend operator fun invoke(itemId: Long) =
        repository.toggleItemChecked(itemId)
}