package com.example.ksheerasagara.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "milk_entries",
    foreignKeys = [ForeignKey(
        entity = Cow::class,
        parentColumns = ["id"],
        childColumns  = ["cowId"],
        onDelete      = ForeignKey.SET_NULL
    )],
    indices = [Index("cowId")]
)
data class MilkEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val cowId: Long? = null,
    val date: Long,           // epoch millis (day boundary)
    val session: String = "Morning",   // Morning / Evening
    val liters: Double,
    val fatPercent: Double,
    val snfPercent: Double = 0.0,
    val ratePerLiter: Double,
    val totalIncome: Double = liters * ratePerLiter,
    val notes: String = ""
)
