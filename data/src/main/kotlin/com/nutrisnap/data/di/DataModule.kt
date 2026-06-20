package com.nutrisnap.data.di

import android.content.Context
import androidx.room.Room
import com.nutrisnap.data.db.NutritionDao
import com.nutrisnap.data.db.NutritionDatabase
import com.nutrisnap.data.net.AnthropicApi
import com.nutrisnap.data.net.GeminiApi
import com.nutrisnap.data.net.TheMealDbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true }

    @Provides @Singleton
    fun okHttp(@AnthropicApiKey apiKey: String): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("x-api-key", apiKey)
                    .addHeader("anthropic-version", "2023-06-01")
                    .addHeader("content-type", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()

    @Provides @Singleton
    fun retrofit(
        @AnthropicBaseUrl baseUrl: String,
        client: OkHttpClient,
        json: Json,
    ): Retrofit {
        val base = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(base)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides @Singleton
    fun anthropicApi(retrofit: Retrofit): AnthropicApi = retrofit.create(AnthropicApi::class.java)

    @Provides @Singleton
    fun geminiApi(json: Json): GeminiApi {
        // Generous timeouts: Gemini "thinking" + the AV TLS proxy can exceed
        // OkHttp's 10s default, which surfaced as a SocketTimeoutException.
        val client = OkHttpClient.Builder()
            .connectTimeout(java.time.Duration.ofSeconds(30))
            .readTimeout(java.time.Duration.ofSeconds(90))
            .writeTimeout(java.time.Duration.ofSeconds(30))
            .callTimeout(java.time.Duration.ofSeconds(120))
            .build()
        return Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)                            // key goes in the query string
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(GeminiApi::class.java)
    }

    @Provides @Singleton
    fun theMealDbApi(json: Json): TheMealDbApi =
        Retrofit.Builder()
            .baseUrl("https://www.themealdb.com/api/json/v1/1/")
            .client(OkHttpClient.Builder().build())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(TheMealDbApi::class.java)

    @Provides @Singleton
    fun database(@ApplicationContext context: Context): NutritionDatabase =
        // ponytail: favorites are local + pre-release, so wipe on schema change
        // instead of writing a migration.
        Room.databaseBuilder(context, NutritionDatabase::class.java, "nutrisnap.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun dao(db: NutritionDatabase): NutritionDao = db.dao()
}
