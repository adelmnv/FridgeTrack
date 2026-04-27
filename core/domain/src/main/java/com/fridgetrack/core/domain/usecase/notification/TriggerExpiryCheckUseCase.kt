package com.fridgetrack.core.domain.usecase.notification

import javax.inject.Inject

// We use a simple callback interface so domain doesn't depend on WorkManager
interface ExpiryCheckTrigger {
    fun trigger()
}

class TriggerExpiryCheckUseCase @Inject constructor(
    private val trigger: ExpiryCheckTrigger
) {
    operator fun invoke() = trigger.trigger()
}