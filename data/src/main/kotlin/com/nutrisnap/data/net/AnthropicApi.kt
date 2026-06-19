package com.nutrisnap.data.net

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Headers (x-api-key, anthropic-version) are added by an OkHttp interceptor in
// the Hilt module, so the key lives in one place.
interface AnthropicApi {
    @POST("v1/messages")
    suspend fun messages(@Body body: JsonObject): Response<MessageEnvelope>
}
