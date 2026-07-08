package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow

class AppRepository private constructor(context: Context) {
    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "calendar_budget_database"
    )
    .fallbackToDestructiveMigration()
    .build()

    private val calendarDao = database.calendarDao()
    private val financeDao = database.financeDao()

    // --- Calendar & Tasks Operations ---
    val allEventsFlow: Flow<List<CalendarEvent>> = calendarDao.getAllEventsFlow()
    
    fun getEventsForDateFlow(dateMillis: Long): Flow<List<CalendarEvent>> = 
        calendarDao.getEventsForDateFlow(dateMillis)
        
    fun getPendingRemindersFlow(): Flow<List<CalendarEvent>> = 
        calendarDao.getPendingRemindersFlow()

    suspend fun getEventsForDate(dateMillis: Long): List<CalendarEvent> =
        calendarDao.getEventsForDate(dateMillis)

    suspend fun insertEvent(event: CalendarEvent): Long = 
        calendarDao.insertEvent(event)

    suspend fun updateEvent(event: CalendarEvent) = 
        calendarDao.updateEvent(event)

    suspend fun deleteEventById(id: Long) = 
        calendarDao.deleteEventById(id)

    // --- Finance Transactions Operations ---
    val allTransactionsFlow: Flow<List<BudgetTransaction>> = 
        financeDao.getAllTransactionsFlow()

    fun getTransactionsInRangeFlow(startMillis: Long, endMillis: Long): Flow<List<BudgetTransaction>> =
        financeDao.getTransactionsInRangeFlow(startMillis, endMillis)

    suspend fun insertTransaction(transaction: BudgetTransaction): Long =
        financeDao.insertTransaction(transaction)

    suspend fun deleteTransactionById(id: Long) =
        financeDao.deleteTransactionById(id)

    // --- Budget Limits Operations ---
    val allBudgetLimitsFlow: Flow<List<BudgetLimit>> = 
        financeDao.getAllBudgetLimitsFlow()

    suspend fun insertOrUpdateBudgetLimit(budgetLimit: BudgetLimit) =
        financeDao.insertOrUpdateBudgetLimit(budgetLimit)

    suspend fun deleteBudgetLimit(category: String) =
        financeDao.deleteBudgetLimit(category)

    companion object {
        @Volatile
        private var INSTANCE: AppRepository? = null

        fun getInstance(context: Context): AppRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = AppRepository(context)
                INSTANCE = instance
                instance
            }
        }
    }
}
