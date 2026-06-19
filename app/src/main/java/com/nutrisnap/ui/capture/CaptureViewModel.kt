package com.nutrisnap.ui.capture

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisnap.domain.AIProvider
import com.nutrisnap.domain.DiaryRepository
import com.nutrisnap.domain.HealthStore
import com.nutrisnap.domain.Macros
import com.nutrisnap.domain.Meal
import com.nutrisnap.domain.MealSource
import com.nutrisnap.ui.components.aiErrorRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface CapturePhase {
    data object Idle : CapturePhase
    data object Recognizing : CapturePhase
    data class Editing(val name: String, val macros: Macros) : CapturePhase
    data class Failed(val messageRes: Int) : CapturePhase
}

@HiltViewModel
class CaptureViewModel @Inject constructor(
    private val ai: AIProvider,
    private val repo: DiaryRepository,
    private val health: HealthStore,
) : ViewModel() {

    private val _phase = MutableStateFlow<CapturePhase>(CapturePhase.Idle)
    val phase = _phase.asStateFlow()

    fun recognize(imageBytes: ByteArray) {
        if (imageBytes.isEmpty()) {
            _phase.value = CapturePhase.Failed(com.nutrisnap.R.string.error_bad_response)
            return
        }
        viewModelScope.launch {
            _phase.value = CapturePhase.Recognizing
            _phase.value = try {
                val r = ai.recognizeFood(imageBytes)
                CapturePhase.Editing(r.name, r.macros)
            } catch (e: Throwable) {
                CapturePhase.Failed(aiErrorRes(e))
            }
        }
    }

    fun save(name: String, macros: Macros) {
        viewModelScope.launch {
            val meal = Meal(name = name, macros = macros, source = MealSource.PHOTO)
            repo.add(meal)
            runCatching { health.save(meal) }   // best-effort; diary is local source of truth
            _phase.value = CapturePhase.Idle
        }
    }

    fun reset() { _phase.value = CapturePhase.Idle }
}
