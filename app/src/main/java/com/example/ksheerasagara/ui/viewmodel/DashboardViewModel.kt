package com.example.ksheerasagara.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ksheerasagara.data.entity.ExpenseCategory
import com.example.ksheerasagara.data.repository.DairyRepository
import com.example.ksheerasagara.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalIncome: Double        = 0.0,
    val totalExpenses: Double      = 0.0,
    val netProfit: Double          = 0.0,
    val totalLiters: Double        = 0.0,
    val profitPerLiter: Double     = 0.0,
    val fodderTotal: Double        = 0.0,
    val medicalTotal: Double       = 0.0,
    val laborTotal: Double         = 0.0,
    val electricityTotal: Double   = 0.0,
    val otherTotal: Double         = 0.0,
    val selectedYear: Int          = DateUtils.currentYear(),
    val selectedMonth: Int         = DateUtils.currentMonth(),
    val isLoading: Boolean         = true
)

class DashboardViewModel(private val repo: DairyRepository) : ViewModel() {

    private val _year  = MutableStateFlow(DateUtils.currentYear())
    private val _month = MutableStateFlow(DateUtils.currentMonth())

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init { loadData() }

    fun setMonth(year: Int, month: Int) {
        _year.value  = year
        _month.value = month
        loadData()
    }

    private fun loadData() {
        val year  = _year.value
        val month = _month.value
        val start = DateUtils.monthStart(year, month)
        val end   = DateUtils.monthEnd(year, month)

        viewModelScope.launch {
            combine(
                repo.getTotalIncomeForPeriod(start, end),
                repo.getTotalExpensesForPeriod(start, end),
                repo.getTotalLitersForPeriod(start, end)
            ) { income, expenses, liters ->
                val profit = income - expenses
                val ppl    = if (liters > 0) profit / liters else 0.0
                Triple(Pair(income, expenses), liters, Pair(profit, ppl))
            }.collect { (ie, liters, pp) ->
                val (income, expenses) = ie
                val (profit, ppl) = pp

                val fodder = repo.getTotalForCategory(ExpenseCategory.FODDER, start, end)
                val med    = repo.getTotalForCategory(ExpenseCategory.MEDICAL, start, end)
                val labor  = repo.getTotalForCategory(ExpenseCategory.LABOR, start, end)
                val elec   = repo.getTotalForCategory(ExpenseCategory.ELECTRICITY, start, end)
                val other  = repo.getTotalForCategory(ExpenseCategory.OTHER, start, end)

                _uiState.value = DashboardUiState(
                    totalIncome      = income,
                    totalExpenses    = expenses,
                    netProfit        = profit,
                    totalLiters      = liters,
                    profitPerLiter   = ppl,
                    fodderTotal      = fodder,
                    medicalTotal     = med,
                    laborTotal       = labor,
                    electricityTotal = elec,
                    otherTotal       = other,
                    selectedYear     = year,
                    selectedMonth    = month,
                    isLoading        = false
                )
            }
        }
    }

    class Factory(private val repo: DairyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(repo) as T
    }
}
