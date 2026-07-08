package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// --- Calendar & Tasks Entities ---

@Entity(tableName = "calendar_events")
data class CalendarEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val dateMillis: Long, // Start date of the event (midnight UTC/local)
    val timeString: String, // e.g. "10:30 AM"
    val isCompleted: Boolean = false,
    val isTask: Boolean = false // If true, behaves as a reminder with checkbox
)

// --- Finance Entities ---

@Entity(tableName = "budget_transactions")
data class BudgetTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String, // Presets selected or custom
    val amount: Double,
    val isIncome: Boolean, // True = Income, False = Expense
    val category: String, // Preset categories (e.g. Food, Transport, Utilities)
    val dateMillis: Long, // Transaction timestamp
    val notes: String = ""
)

@Entity(tableName = "budget_limits")
data class BudgetLimit(
    @PrimaryKey val category: String,
    val limitAmount: Double
)

// --- DAOs ---

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events ORDER BY dateMillis ASC, timeString ASC")
    fun getAllEventsFlow(): Flow<List<CalendarEvent>>

    @Query("SELECT * FROM calendar_events WHERE dateMillis = :dateMillis ORDER BY timeString ASC")
    fun getEventsForDateFlow(dateMillis: Long): Flow<List<CalendarEvent>>

    @Query("SELECT * FROM calendar_events WHERE dateMillis = :dateMillis ORDER BY timeString ASC")
    suspend fun getEventsForDate(dateMillis: Long): List<CalendarEvent>

    @Query("SELECT * FROM calendar_events WHERE isCompleted = 0 AND isTask = 1 ORDER BY dateMillis ASC")
    fun getPendingRemindersFlow(): Flow<List<CalendarEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CalendarEvent): Long

    @Update
    suspend fun updateEvent(event: CalendarEvent)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEventById(id: Long)
}

@Dao
interface FinanceDao {
    @Query("SELECT * FROM budget_transactions ORDER BY dateMillis DESC")
    fun getAllTransactionsFlow(): Flow<List<BudgetTransaction>>

    @Query("SELECT * FROM budget_transactions WHERE dateMillis >= :startMillis AND dateMillis <= :endMillis ORDER BY dateMillis DESC")
    fun getTransactionsInRangeFlow(startMillis: Long, endMillis: Long): Flow<List<BudgetTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: BudgetTransaction): Long

    @Query("DELETE FROM budget_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    // Budget Limits
    @Query("SELECT * FROM budget_limits")
    fun getAllBudgetLimitsFlow(): Flow<List<BudgetLimit>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateBudgetLimit(budgetLimit: BudgetLimit)

    @Query("DELETE FROM budget_limits WHERE category = :category")
    suspend fun deleteBudgetLimit(category: String)
}

// --- AppDatabase ---

@Database(
    entities = [CalendarEvent::class, BudgetTransaction::class, BudgetLimit::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun calendarDao(): CalendarDao
    abstract fun financeDao(): FinanceDao
}
