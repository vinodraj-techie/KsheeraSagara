package com.example.ksheerasagara.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ksheerasagara.data.dao.CowDao
import com.example.ksheerasagara.data.dao.ExpenseDao
import com.example.ksheerasagara.data.dao.MilkEntryDao
import com.example.ksheerasagara.data.entity.Cow
import com.example.ksheerasagara.data.entity.Expense
import com.example.ksheerasagara.data.entity.MilkEntry

@Database(
    entities = [Cow::class, MilkEntry::class, Expense::class],
    version  = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cowDao(): CowDao
    abstract fun milkEntryDao(): MilkEntryDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ksheera_sagara.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                .also { INSTANCE = it }
            }
        }
    }
}
