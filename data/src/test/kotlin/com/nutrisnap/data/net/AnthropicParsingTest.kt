package com.nutrisnap.data.net

import com.nutrisnap.domain.AiError
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class AnthropicParsingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test fun parseRecognition() {
        val text = """{"name":"Grilled chicken salad","calories":420,"protein":38,"fat":22,"carbs":15,"fiber":5}"""
        val result = AnthropicProvider.parseRecognition(json, text)
        assertEquals("Grilled chicken salad", result.name)
        assertEquals(420, result.macros.calories)
        assertEquals(5.0, result.macros.fiber)
        assertNull(result.macros.sugar)
    }

    @Test fun emptyNameIsRecognitionFailed() {
        val text = """{"name":"","calories":0,"protein":0,"fat":0,"carbs":0}"""
        assertThrows(AiError.RecognitionFailed::class.java) {
            AnthropicProvider.parseRecognition(json, text)
        }
    }

    @Test fun garbageIsBadResponse() {
        assertThrows(AiError.BadResponse::class.java) {
            AnthropicProvider.parseRecognition(json, "not json")
        }
    }

    @Test fun parseRecipes() {
        val text = """{"recipes":[{"title":"Veggie omelette","ingredients":["eggs","spinach"],"steps":["Whisk","Cook"],"calories":300,"protein":20,"fat":18,"carbs":6}]}"""
        val result = AnthropicProvider.parseRecipes(json, text)
        assertEquals(1, result.size)
        assertEquals("Veggie omelette", result[0].title)
        assertEquals(listOf("eggs", "spinach"), result[0].ingredients)
        assertEquals(300, result[0].macros.calories)
    }
}
