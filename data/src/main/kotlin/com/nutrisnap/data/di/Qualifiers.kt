package com.nutrisnap.data.di

import javax.inject.Qualifier

// The app module provides these from BuildConfig; the data module consumes them.
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class AnthropicApiKey
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class AnthropicBaseUrl
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class GeminiApiKey
