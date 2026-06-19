package com.nutrisnap.di

import com.nutrisnap.BuildConfig
import com.nutrisnap.data.di.AnthropicApiKey
import com.nutrisnap.data.di.AnthropicBaseUrl
import com.nutrisnap.data.di.GeminiApiKey
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

// Feeds the API key/URL (from local.properties → BuildConfig) into the data layer.
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @AnthropicApiKey
    fun apiKey(): String = BuildConfig.ANTHROPIC_API_KEY

    @Provides @AnthropicBaseUrl
    fun baseUrl(): String = BuildConfig.ANTHROPIC_BASE_URL

    @Provides @GeminiApiKey
    fun geminiApiKey(): String = BuildConfig.GEMINI_API_KEY
}
