package com.nutrisnap.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.SettingsRepository
import com.nutrisnap.domain.totalMacros
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repo: DiaryRepository,
    settings: SettingsRepository,
) : ViewModel() {

    data class DayTotal(val date: Long, val calories: Int)

    private val _days = MutableStateFlow<List<DayTotal>>(emptyList())
    val days = _days.asStateFlow()

    val goal = settings.goals
        .map { it?.calories }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun load(daysBack: Int = 7) {
        viewModelScope.launch {
            val zone = ZoneId.systemDefault()
            val now = Instant.now().atZone(zone)
            val result = ((daysBack - 1) downTo 0).map { offset ->
                val date = now.minusDays(offset.toLong()).toInstant().toEpochMilli()
                DayTotal(date, repo.mealsOn(date).totalMacros().calories)
            }
            _days.value = result
        }
    }
}
