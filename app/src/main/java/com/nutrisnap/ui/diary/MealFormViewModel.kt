package com.nutrisnap.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.HealthStore
import com.nutrisnap.domain.Macros
import com.nutrisnap.domain.Meal
import com.nutrisnap.domain.MealItem
import com.nutrisnap.domain.MealSource
import com.nutrisnap.domain.mealItemsFrom
import com.nutrisnap.ui.components.aiErrorRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One editable form row: a product name and its weight in grams (as text). */
data class MealRowInput(val name: String = "", val grams: String = "")

sealed interface MealFormPhase {
    data object Editing : MealFormPhase
    data object Saving : MealFormPhase
    data class Error(val messageRes: Int) : MealFormPhase
}

@HiltViewModel
class MealFormViewModel @Inject constructor(
    private val ai: AIProvider,
    private val repo: DiaryRepository,
    private val health: HealthStore,
) : ViewModel() {

    private val _rows = MutableStateFlow(List(4) { MealRowInput() })  // 4 empty rows by default
    val rows = _rows.asStateFlow()

    private val _phase = MutableStateFlow<MealFormPhase>(MealFormPhase.Editing)
    val phase = _phase.asStateFlow()

    fun addRow() { _rows.value = _rows.value + MealRowInput() }

    fun removeRow(index: Int) {
        _rows.value = _rows.value.toMutableList().also { if (index in it.indices) it.removeAt(index) }
    }

    fun setName(index: Int, value: String) = update(index) { it.copy(name = value) }
    fun setGrams(index: Int, value: String) = update(index) { it.copy(grams = value.filter(Char::isDigit)) }

    private fun update(index: Int, transform: (MealRowInput) -> MealRowInput) {
        _rows.value = _rows.value.mapIndexed { i, row -> if (i == index) transform(row) else row }
    }

    /** Valid items (non-blank name + positive grams). Drives the Save button. */
    fun items(): List<MealItem> = mealItemsFrom(_rows.value.map { it.name to it.grams })

    /** Estimate macros via AI, then log one meal. On failure, surface a retryable error. */
    fun save(onDone: () -> Unit) {
        val items = items()
        if (items.isEmpty()) return
        viewModelScope.launch {
            _phase.value = MealFormPhase.Saving
            try {
                log(items, ai.estimateMacros(items))
                onDone()
            } catch (e: Throwable) {
                _phase.value = MealFormPhase.Error(aiErrorRes(e))
            }
        }
    }

    /** Escape hatch when AI is unavailable: log the meal with zero nutrition. */
    fun saveWithoutNutrition(onDone: () -> Unit) {
        val items = items()
        if (items.isEmpty()) return
        viewModelScope.launch { log(items, Macros.ZERO); onDone() }
    }

    fun dismissError() { _phase.value = MealFormPhase.Editing }

    private suspend fun log(items: List<MealItem>, macros: Macros) {
        val meal = Meal(
            name = items.joinToString(", ") { it.name },
            macros = macros,
            source = MealSource.MANUAL,
        )
        repo.add(meal)
        runCatching { health.save(meal) }   // best-effort; diary is local source of truth
    }
}
