package com.example.ksheerasagara.data.dao

import androidx.room.*
import com.example.ksheerasagara.data.entity.Cow
import kotlinx.coroutines.flow.Flow

@Dao
interface CowDao {
    @Query("SELECT * FROM cows WHERE isActive = 1 ORDER BY name ASC")
    fun getAllActiveCows(): Flow<List<Cow>>

    @Query("SELECT * FROM cows ORDER BY name ASC")
    fun getAllCows(): Flow<List<Cow>>

    @Query("SELECT * FROM cows WHERE id = :id")
    suspend fun getCowById(id: Long): Cow?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCow(cow: Cow): Long

    @Update
    suspend fun updateCow(cow: Cow)

    @Delete
    suspend fun deleteCow(cow: Cow)

    @Query("UPDATE cows SET isActive = 0 WHERE id = :id")
    suspend fun deactivateCow(id: Long)
}
