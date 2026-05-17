package com.example.ksheerasagara.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ksheerasagara.data.entity.Cow
import com.example.ksheerasagara.data.entity.MilkEntry
import com.example.ksheerasagara.data.repository.DairyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class IncomeUiState(
    val entries: List<MilkEntry>  = emptyList(),
    val cows: List<Cow>           = emptyList(),
    val isLoading: Boolean        = true,
    val successMessage: String?   = null,
    val errorMessage: String?     = null
)

class IncomeViewModel(private val repo: DairyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(IncomeUiState())
    val uiState: StateFlow<IncomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repo.getAllMilkEntries(),
                repo.getAllActiveCows()
            ) { entries, cows -> Pair(entries, cows) }
            .collect { (entries, cows) ->
                _uiState.update { it.copy(entries = entries, cows = cows, isLoading = false) }
            }
        }
    }

    fun addMilkEntry(entry: MilkEntry) {
        viewModelScope.launch {
            try {
                repo.insertMilkEntry(entry)
                _uiState.update { it.copy(successMessage = "Milk entry saved!") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Failed to save entry: ${e.message}") }
            }
        }
    }

    fun deleteMilkEntry(entry: MilkEntry) {
        viewModelScope.launch { repo.deleteMilkEntry(entry) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    class Factory(private val repo: DairyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            IncomeViewModel(repo) as T
    }
}
