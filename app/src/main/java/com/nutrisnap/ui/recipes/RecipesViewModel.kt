package com.nutrisnap.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.RECIPE_PAGE_SIZE
import com.nutrisnap.domain.Recipe
import com.nutrisnap.domain.RecipeSuggester
import com.nutrisnap.ui.components.aiErrorRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val suggester: RecipeSuggester,
    private val repo: DiaryRepository,
) : ViewModel() {

    val ingredients = MutableStateFlow<List<String>>(emptyList())
    val suggestions = MutableStateFlow<List<Recipe>>(emptyList())
    val favorites = MutableStateFlow<List<Recipe>>(emptyList())
    val isLoading = MutableStateFlow(false)        // first page
    val isLoadingMore = MutableStateFlow(false)    // subsequent pages
    val canLoadMore = MutableStateFlow(false)
    val errorRes = MutableStateFlow<Int?>(null)

    private var offset = 0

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
            offset = 0
            suggestions.value = emptyList()
            canLoadMore.value = false
            try {
                val page = suggester.suggest(ingredients.value, offset = 0, limit = RECIPE_PAGE_SIZE)
                suggestions.value = page
                offset = page.size
                canLoadMore.value = page.size == RECIPE_PAGE_SIZE
            } catch (e: Throwable) {
                errorRes.value = aiErrorRes(e)
            } finally {
                isLoading.value = false
            }
        }
    }

    fun loadMore() {
        if (isLoadingMore.value || !canLoadMore.value) return
        viewModelScope.launch {
            isLoadingMore.value = true
            errorRes.value = null
            try {
                val page = suggester.suggest(ingredients.value, offset = offset, limit = RECIPE_PAGE_SIZE)
                suggestions.value = suggestions.value + page
                offset += page.size
                canLoadMore.value = page.size == RECIPE_PAGE_SIZE
            } catch (e: Throwable) {
                errorRes.value = aiErrorRes(e)
            } finally {
                isLoadingMore.value = false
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
