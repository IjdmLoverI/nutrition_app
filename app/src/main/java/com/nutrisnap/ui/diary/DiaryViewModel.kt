package com.nutrisnap.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.Meal
import com.nutrisnap.domain.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class DiaryViewModel @Inject constructor(
    private val repo: DiaryRepository,
    settings: SettingsRepository,
) : ViewModel() {

    private val _day = MutableStateFlow(System.currentTimeMillis())
    val day = _day.asStateFlow()

    private val _meals = MutableStateFlow<List<Meal>>(emptyList())
    val meals = _meals.asStateFlow()

    val goals = settings.goals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun reload() {
        viewModelScope.launch { _meals.value = repo.mealsOn(_day.value) }
    }

    fun shiftDay(days: Int) {
        _day.value = Instant.ofEpochMilli(_day.value)
            .atZone(ZoneId.systemDefault())
            .plusDays(days.toLong())
            .toInstant().toEpochMilli()
        reload()
    }

    fun delete(meal: Meal) {
        viewModelScope.launch {
            repo.delete(meal.id)
            _meals.value = repo.mealsOn(_day.value)
        }
    }

    fun isToday(): Boolean {
        val zone = ZoneId.systemDefault()
        val day = Instant.ofEpochMilli(_day.value).atZone(zone).toLocalDate()
        return day == Instant.now().atZone(zone).toLocalDate()
    }
}
