package com.nutrisnap.data.net

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface GeminiApi {
    // e.g. v1beta/models/gemini-2.5-flash:generateContent?key=...
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generate(
        @Path("model") model: String,
        @Query("key") key: String,
        @Body body: JsonObject,
    ): Response<GeminiResponse>
}
