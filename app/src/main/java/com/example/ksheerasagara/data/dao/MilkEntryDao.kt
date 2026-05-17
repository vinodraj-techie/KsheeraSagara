package com.example.ksheerasagara.data.dao

import androidx.room.*
import com.example.ksheerasagara.data.entity.MilkEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface MilkEntryDao {
    @Query("SELECT * FROM milk_entries ORDER BY date DESC, session DESC")
    fun getAllEntries(): Flow<List<MilkEntry>>

    @Query("SELECT * FROM milk_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getEntriesByDateRange(startDate: Long, endDate: Long): Flow<List<MilkEntry>>

    @Query("SELECT * FROM milk_entries WHERE cowId = :cowId ORDER BY date DESC")
    fun getEntriesByCow(cowId: Long): Flow<List<MilkEntry>>

    @Query("SELECT COALESCE(SUM(totalIncome), 0.0) FROM milk_entries WHERE date BETWEEN :startDate AND :endDate")
    fun getTotalIncomeForPeriod(startDate: Long, endDate: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(liters), 0.0) FROM milk_entries WHERE date BETWEEN :startDate AND :endDate")
    fun getTotalLitersForPeriod(startDate: Long, endDate: Long): Flow<Double>

    @Query("SELECT COALESCE(SUM(totalIncome), 0.0) FROM milk_entries WHERE cowId = :cowId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalIncomeForCow(cowId: Long, startDate: Long, endDate: Long): Double

    @Query("SELECT COALESCE(SUM(liters), 0.0) FROM milk_entries WHERE cowId = :cowId AND date BETWEEN :startDate AND :endDate")
    suspend fun getTotalLitersForCow(cowId: Long, startDate: Long, endDate: Long): Double

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: MilkEntry): Long

    @Update
    suspend fun updateEntry(entry: MilkEntry)

    @Delete
    suspend fun deleteEntry(entry: MilkEntry)

    @Query("SELECT * FROM milk_entries ORDER BY date DESC LIMIT 1")
    suspend fun getLatestEntry(): MilkEntry?
}
