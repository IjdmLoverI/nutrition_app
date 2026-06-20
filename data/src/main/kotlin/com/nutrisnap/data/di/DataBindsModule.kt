package com.nutrisnap.data.di

import com.nutrisnap.data.health.HealthConnectStore
import com.nutrisnap.data.net.GeminiProvider
import com.nutrisnap.data.net.MealDbRecipeSuggester
import com.nutrisnap.data.repo.RoomDiaryRepository
import com.nutrisnap.data.settings.DataStoreSettings
import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.HealthStore
import com.nutrisnap.domain.RecipeSuggester
import com.nutrisnap.domain.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindsModule {
    @Binds @Singleton abstract fun aiProvider(impl: GeminiProvider): AIProvider
    @Binds @Singleton abstract fun recipeSuggester(impl: MealDbRecipeSuggester): RecipeSuggester
    @Binds @Singleton abstract fun diaryRepository(impl: RoomDiaryRepository): DiaryRepository
    @Binds @Singleton abstract fun healthStore(impl: HealthConnectStore): HealthStore
    @Binds @Singleton abstract fun settingsRepository(impl: DataStoreSettings): SettingsRepository
}
