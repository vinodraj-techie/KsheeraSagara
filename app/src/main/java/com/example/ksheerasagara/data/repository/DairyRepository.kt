package com.example.ksheerasagara.data.repository

import com.example.ksheerasagara.data.dao.CowDao
import com.example.ksheerasagara.data.dao.ExpenseDao
import com.example.ksheerasagara.data.dao.MilkEntryDao
import com.example.ksheerasagara.data.entity.Cow
import com.example.ksheerasagara.data.entity.Expense
import com.example.ksheerasagara.data.entity.ExpenseCategory
import com.example.ksheerasagara.data.entity.MilkEntry
import kotlinx.coroutines.flow.Flow

class DairyRepository(
    private val cowDao: CowDao,
    private val milkEntryDao: MilkEntryDao,
    private val expenseDao: ExpenseDao
) {
    // ── Cows ──────────────────────────────────────────────────────────────
    fun getAllActiveCows(): Flow<List<Cow>> = cowDao.getAllActiveCows()
    fun getAllCows(): Flow<List<Cow>> = cowDao.getAllCows()
    suspend fun getCowById(id: Long): Cow? = cowDao.getCowById(id)
    suspend fun insertCow(cow: Cow): Long = cowDao.insertCow(cow)
    suspend fun updateCow(cow: Cow) = cowDao.updateCow(cow)
    suspend fun deleteCow(cow: Cow) = cowDao.deleteCow(cow)
    suspend fun deactivateCow(id: Long) = cowDao.deactivateCow(id)

    // ── Milk Entries ──────────────────────────────────────────────────────
    fun getAllMilkEntries(): Flow<List<MilkEntry>> = milkEntryDao.getAllEntries()

    fun getMilkEntriesByDateRange(start: Long, end: Long): Flow<List<MilkEntry>> =
        milkEntryDao.getEntriesByDateRange(start, end)

    fun getMilkEntriesByCow(cowId: Long): Flow<List<MilkEntry>> =
        milkEntryDao.getEntriesByCow(cowId)

    fun getTotalIncomeForPeriod(start: Long, end: Long): Flow<Double> =
        milkEntryDao.getTotalIncomeForPeriod(start, end)

    fun getTotalLitersForPeriod(start: Long, end: Long): Flow<Double> =
        milkEntryDao.getTotalLitersForPeriod(start, end)

    suspend fun getTotalIncomeForCow(cowId: Long, start: Long, end: Long): Double =
        milkEntryDao.getTotalIncomeForCow(cowId, start, end)

    suspend fun getTotalLitersForCow(cowId: Long, start: Long, end: Long): Double =
        milkEntryDao.getTotalLitersForCow(cowId, start, end)

    suspend fun insertMilkEntry(entry: MilkEntry): Long = milkEntryDao.insertEntry(entry)
    suspend fun updateMilkEntry(entry: MilkEntry) = milkEntryDao.updateEntry(entry)
    suspend fun deleteMilkEntry(entry: MilkEntry) = milkEntryDao.deleteEntry(entry)

    // ── Expenses ──────────────────────────────────────────────────────────
    fun getAllExpenses(): Flow<List<Expense>> = expenseDao.getAllExpenses()

    fun getExpensesByDateRange(start: Long, end: Long): Flow<List<Expense>> =
        expenseDao.getExpensesByDateRange(start, end)

    fun getTotalExpensesForPeriod(start: Long, end: Long): Flow<Double> =
        expenseDao.getTotalExpensesForPeriod(start, end)

    suspend fun getTotalForCategory(cat: ExpenseCategory, start: Long, end: Long): Double =
        expenseDao.getTotalForCategory(cat, start, end)

    fun getTotalForCategoryFlow(cat: ExpenseCategory, start: Long, end: Long): Flow<Double> =
        expenseDao.getTotalForCategoryFlow(cat, start, end)

    suspend fun insertExpense(expense: Expense): Long = expenseDao.insertExpense(expense)
    suspend fun updateExpense(expense: Expense) = expenseDao.updateExpense(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.deleteExpense(expense)
}
