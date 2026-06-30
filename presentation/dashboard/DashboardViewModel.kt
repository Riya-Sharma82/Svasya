package com.svasya.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.svasya.domain.model.AiInsight
import com.svasya.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getDashboard: GetDashboardDataUseCase,
    private val saveMood: SaveMoodUseCase,
    private val getAiInsight: GetAiInsightUseCase,
) : ViewModel() {

    // ── UI state ──────────────────────────────────────────────────────────
    private val _uiState = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _aiInsight = MutableStateFlow<AiInsight?>(null)
    val aiInsight: StateFlow<AiInsight?> = _aiInsight.asStateFlow()

    // ── Init ──────────────────────────────────────────────────────────────
    init {
        loadDashboard()
        loadAiInsight()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            getDashboard()
                .catch { e -> _uiState.value = DashboardUiState.Error(e.message ?: "Unknown error") }
                .collect { state ->
                    _uiState.value = DashboardUiState.Success(state)
                }
        }
    }

    private fun loadAiInsight() {
        viewModelScope.launch {
            runCatching {
                // TODO: replace with real userId from Clerk/Supabase session
                getAiInsight("demo_user")
            }.onSuccess { insight ->
                _aiInsight.value = insight
            }
        }
    }

    // ── Events ────────────────────────────────────────────────────────────
    fun onMoodSelected(level: Int) {
        viewModelScope.launch { saveMood(level) }
    }
}

// ── Sealed UI state ───────────────────────────────────────────────────────
sealed class DashboardUiState {
    object Loading : DashboardUiState()
    data class Success(val data: DashboardState) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}
