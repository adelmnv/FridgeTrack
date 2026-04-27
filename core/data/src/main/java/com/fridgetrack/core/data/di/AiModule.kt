package com.fridgetrack.core.data.di

import com.fridgetrack.core.data.remote.ai.AiRecipeService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    @Named("groq_api_key")
    fun provideGroqApiKey(): String = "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"

    @Provides
    @Singleton
    fun provideAiRecipeService(
        okHttpClient: OkHttpClient,
        @Named("groq_api_key") apiKey: String
    ): AiRecipeService = AiRecipeService(okHttpClient, apiKey)
}

