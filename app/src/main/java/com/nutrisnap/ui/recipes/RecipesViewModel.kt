package com.nutrisnap.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.Recipe
import com.nutrisnap.ui.components.aiErrorRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val ai: AIProvider,
    private val repo: DiaryRepository,
) : ViewModel() {

    val ingredients = MutableStateFlow<List<String>>(emptyList())
    val suggestions = MutableStateFlow<List<Recipe>>(emptyList())
    val favorites = MutableStateFlow<List<Recipe>>(emptyList())
    val isLoading = MutableStateFlow(false)
    val errorRes = MutableStateFlow<Int?>(null)

    fun addIngredient(value: String) {
        val trimmed = value.trim()
        if (trimmed.isNotEmpty()) ingredients.value = ingredients.value + trimmed
    }

    fun removeIngredient(index: Int) {
        ingredients.value = ingredients.value.toMutableList().also { it.removeAt(index) }
    }

    fun suggest() {
        if (ingredients.value.isEmpty()) return
        viewModelScope.launch {
            isLoading.value = true
            errorRes.value = null
            try {
                suggestions.value = ai.suggestRecipes(ingredients.value)
            } catch (e: Throwable) {
                errorRes.value = aiErrorRes(e)
            } finally {
                isLoading.value = false
            }
        }
    }

    fun loadFavorites() {
        viewModelScope.launch { favorites.value = repo.favorites() }
    }

    fun saveFavorite(recipe: Recipe) {
        viewModelScope.launch { repo.saveFavorite(recipe); favorites.value = repo.favorites() }
    }

    fun removeFavorite(recipe: Recipe) {
        viewModelScope.launch { repo.removeFavorite(recipe.id); favorites.value = repo.favorites() }
    }
}
