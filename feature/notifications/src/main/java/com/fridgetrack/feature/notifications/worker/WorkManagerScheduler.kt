package com.fridgetrack.feature.notifications.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkManagerScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val EXPIRY_CHECK_WORK = "expiry_check_work"
        const val EXPIRY_CHECK_WORK_IMMEDIATE = "expiry_check_work_immediate"
    }

    fun scheduleExpiryCheck() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
            repeatInterval = 24,
            repeatIntervalTimeUnit = TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            EXPIRY_CHECK_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )

        // Run once immediately so user gets alerts without waiting for the first periodic window.
        val immediateWorkRequest = OneTimeWorkRequestBuilder<ExpiryCheckWorker>()
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            EXPIRY_CHECK_WORK_IMMEDIATE,
            ExistingWorkPolicy.REPLACE,
            immediateWorkRequest
        )
    }

    fun runExpiryCheckNow() {
        val workRequest = OneTimeWorkRequestBuilder<ExpiryCheckWorker>()
            .build()
        WorkManager.getInstance(context).enqueue(workRequest)
    }

    fun cancelExpiryCheck() {
        WorkManager.getInstance(context).cancelUniqueWork(EXPIRY_CHECK_WORK)
    }
}