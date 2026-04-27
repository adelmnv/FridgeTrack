package com.fridgetrack.feature.notifications.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fridgetrack.core.domain.model.ExpiryStatus
import com.fridgetrack.core.domain.usecase.product.GetAllProductsUseCase
import com.fridgetrack.feature.notifications.service.NotificationService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class ExpiryCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val getAllProducts: GetAllProductsUseCase,
    private val notificationService: NotificationService
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val products = getAllProducts().first()

            val expiringSoon = products.filter {
                ExpiryStatus.from(it.expiryDate) == ExpiryStatus.EXPIRING_SOON
            }

            val expired = products.filter {
                ExpiryStatus.from(it.expiryDate) == ExpiryStatus.EXPIRED
            }

            if (expiringSoon.isNotEmpty()) {
                notificationService.showExpiringSoonNotification(
                    expiringSoon.map { it.name }
                )
            }

            if (expired.isNotEmpty()) {
                notificationService.showExpiredNotification(
                    expired.map { it.name }
                )
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}