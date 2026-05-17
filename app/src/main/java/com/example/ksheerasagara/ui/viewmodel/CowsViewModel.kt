package com.example.ksheerasagara.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ksheerasagara.data.entity.Cow
import com.example.ksheerasagara.data.repository.DairyRepository
import com.example.ksheerasagara.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CowStat(
    val cow: Cow,
    val totalLiters: Double,
    val totalIncome: Double
)

data class CowsUiState(
    val cows: List<Cow>          = emptyList(),
    val cowStats: List<CowStat>  = emptyList(),
    val isLoading: Boolean       = true,
    val successMessage: String?  = null
)

class CowsViewModel(private val repo: DairyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CowsUiState())
    val uiState: StateFlow<CowsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAllCows().collect { cows ->
                val start = DateUtils.monthStart(DateUtils.currentYear(), DateUtils.currentMonth())
                val end   = DateUtils.monthEnd(DateUtils.currentYear(), DateUtils.currentMonth())
                val stats = cows.map { cow ->
                    val liters = repo.getTotalLitersForCow(cow.id, start, end)
                    val income = repo.getTotalIncomeForCow(cow.id, start, end)
                    CowStat(cow, liters, income)
                }.sortedByDescending { it.totalIncome }
                _uiState.update { it.copy(cows = cows, cowStats = stats, isLoading = false) }
            }
        }
    }

    fun addCow(cow: Cow) {
        viewModelScope.launch {
            repo.insertCow(cow)
            _uiState.update { it.copy(successMessage = "Cow added!") }
        }
    }

    fun deactivateCow(id: Long) {
        viewModelScope.launch { repo.deactivateCow(id) }
    }

    fun deleteCow(cow: Cow) {
        viewModelScope.launch { repo.deleteCow(cow) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null) }
    }

    class Factory(private val repo: DairyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CowsViewModel(repo) as T
    }
}
