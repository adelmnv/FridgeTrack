package com.fridgetrack.feature.notifications.worker

import com.fridgetrack.core.domain.usecase.notification.ExpiryCheckTrigger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpiryCheckTriggerImpl @Inject constructor(
    private val scheduler: WorkManagerScheduler
) : ExpiryCheckTrigger {
    override fun trigger() = scheduler.runExpiryCheckNow()
}