package com.fridgetrack.feature.notifications.di

import com.fridgetrack.feature.notifications.service.NotificationService
import com.fridgetrack.feature.notifications.worker.WorkManagerScheduler
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule
// NotificationService and WorkManagerScheduler are @Singleton with @Inject
// constructors so Hilt finds them automatically — no explicit provides needed