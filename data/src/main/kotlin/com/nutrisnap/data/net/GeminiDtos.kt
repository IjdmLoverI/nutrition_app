package com.nutrisnap.data.net

import kotlinx.serialization.Serializable

/** Gemini generateContent response — the first candidate's text part holds the JSON. */
@Serializable
data class GeminiResponse(val candidates: List<Candidate> = emptyList()) {
    @Serializable data class Candidate(val content: Content? = null)
    @Serializable data class Content(val parts: List<Part> = emptyList())
    @Serializable data class Part(val text: String? = null)
}
