package com.example.ksheerasagara.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ksheerasagara.data.entity.Expense
import com.example.ksheerasagara.data.repository.DairyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ExpenseUiState(
    val expenses: List<Expense>  = emptyList(),
    val isLoading: Boolean       = true,
    val successMessage: String?  = null,
    val errorMessage: String?    = null
)

class ExpenseViewModel(private val repo: DairyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getAllExpenses().collect { expenses ->
                _uiState.update { it.copy(expenses = expenses, isLoading = false) }
            }
        }
    }

    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            try {
                repo.insertExpense(expense)
                _uiState.update { it.copy(successMessage = "Expense recorded!") }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Failed: ${e.message}") }
            }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { repo.deleteExpense(expense) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    class Factory(private val repo: DairyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ExpenseViewModel(repo) as T
    }
}
