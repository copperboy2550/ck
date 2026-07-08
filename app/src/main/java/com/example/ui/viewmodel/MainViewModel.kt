package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.BudgetLimit
import com.example.data.BudgetTransaction
import com.example.data.CalendarEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository.getInstance(application)

    private val prefs = application.getSharedPreferences("applet_prefs", android.content.Context.MODE_PRIVATE)

    // --- Language States (TH / EN) ---
    private val _selectedLanguage = MutableStateFlow(prefs.getString("selected_language", "TH") ?: "TH")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    fun toggleLanguage() {
        val nextLang = if (_selectedLanguage.value == "TH") "EN" else "TH"
        _selectedLanguage.value = nextLang
        prefs.edit().putString("selected_language", nextLang).apply()
    }

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
        prefs.edit().putString("selected_language", lang).apply()
    }

    // --- Theme Settings (Dark / Light) ---
    private val _isDarkTheme = MutableStateFlow(prefs.getBoolean("is_dark_theme", false))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        val nextTheme = !_isDarkTheme.value
        _isDarkTheme.value = nextTheme
        prefs.edit().putBoolean("is_dark_theme", nextTheme).apply()
    }

    // --- Calendar States ---
    private val _selectedDateMillis = MutableStateFlow<Long>(getTodayStartMillis())
    val selectedDateMillis: StateFlow<Long> = _selectedDateMillis.asStateFlow()

    // Dynamically query events for the selected date
    val selectedDateEvents: StateFlow<List<CalendarEvent>> = _selectedDateMillis
        .flatMapLatest { dateMillis ->
            repository.getEventsForDateFlow(dateMillis)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val pendingReminders: StateFlow<List<CalendarEvent>> = repository.getPendingRemindersFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allEvents: StateFlow<List<CalendarEvent>> = repository.allEventsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Finance States ---
    val allTransactions: StateFlow<List<BudgetTransaction>> = repository.allTransactionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val budgetLimits: StateFlow<List<BudgetLimit>> = repository.allBudgetLimitsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Preset categories & details for expenses and income
    val expensePresets = mapOf(
        "Food & Dining" to listOf("Groceries", "Restaurant Dinner", "Lunch Box", "Coffee & Tea", "Snacks & Dessert", "Fast Food"),
        "Transport" to listOf("Gasoline / Fuel", "Train / Bus Fare", "Taxi & Ride Share", "Car Maintenance", "Parking Fees", "Toll Road"),
        "Bills & Utilities" to listOf("Electricity Bill", "Water Supply", "Internet Broadband", "Mobile Cellular Plans", "Streaming Subscriptions", "Home Insurance Policy"),
        "Mortgage & Loans" to listOf("Monthly House Mortgage", "Car Loan Installment", "Student Loan Repayment", "Credit Card Debt Payoff"),
        "Investing" to listOf("Index Fund Purchase", "Crypto Buy-in", "Stock Market Investment", "Gold Asset Purchase", "Retirement Fund (401k)"),
        "Savings & Goals" to listOf("Emergency Fund Contribution", "Vacation Goal Savings", "New Car Fund", "House Downpayment Goal", "General Piggy Bank Transfer"),
        "Shopping" to listOf("Clothing & Shoes", "Electronics & Gadgets", "Home Furniture", "Gifts & Souvenirs", "Books & Stationery", "Cosmetics"),
        "Entertainment" to listOf("Movie Tickets", "Video Gaming", "Concerts / Sports", "Outdoor Recreation", "Board Games", "Hobbies"),
        "Health & Fitness" to listOf("Gym / Yoga Pass", "Doctor Appointment", "Medicine & Pharmacy", "Health Supplements", "Dental Checkup"),
        "Education" to listOf("School / Tuition Fees", "Online Courses", "Textbooks", "Exam Registration", "Educational Seminars"),
        "Other Expense" to listOf("General Cash Out", "Emergency Expenditures", "Charity / Donations", "Bank Service Charges", "Tax Payments")
    )

    val incomePresets = mapOf(
        "Salary" to listOf("Monthly Base Salary", "Bi-weekly Payroll", "Hourly Wages", "Overtime Work pay"),
        "Freelance & Gigs" to listOf("Client Project Deliverable", "Consulting Fee", "Graphic Design Gig", "Copywriting Freelance", "Software Coding Contract"),
        "Investments" to listOf("Stock Dividends", "Bond Interest Payment", "Cryptocurrency Trades", "Real Estate Rental Income"),
        "Savings Withdrawal" to listOf("Emergency Fund Drawdown", "Goal Achievement Payout"),
        "Other Income" to listOf("Gifts & Birthday Cash", "Selling Used Items", "Cashback Rewards", "Tax Refund Scheme")
    )

    fun selectDate(dateMillis: Long) {
        _selectedDateMillis.value = dateMillis
    }

    // --- Calendar & Event Actions ---
    fun addEvent(title: String, description: String, dateMillis: Long, timeString: String, isTask: Boolean) {
        viewModelScope.launch {
            repository.insertEvent(
                CalendarEvent(
                    title = title,
                    description = description,
                    dateMillis = dateMillis,
                    timeString = timeString,
                    isCompleted = false,
                    isTask = isTask
                )
            )
            com.example.ui.widget.AppWidget.triggerRefresh(getApplication())
        }
    }

    fun toggleEventCompleted(event: CalendarEvent) {
        viewModelScope.launch {
            repository.updateEvent(event.copy(isCompleted = !event.isCompleted))
            com.example.ui.widget.AppWidget.triggerRefresh(getApplication())
        }
    }

    fun deleteEvent(eventId: Long) {
        viewModelScope.launch {
            repository.deleteEventById(eventId)
            com.example.ui.widget.AppWidget.triggerRefresh(getApplication())
        }
    }

    // --- Finance & Transaction Actions ---
    fun addTransaction(title: String, amount: Double, isIncome: Boolean, category: String, notes: String, dateMillis: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            repository.insertTransaction(
                BudgetTransaction(
                    title = title,
                    amount = amount,
                    isIncome = isIncome,
                    category = category,
                    notes = notes,
                    dateMillis = dateMillis
                )
            )
            com.example.ui.widget.AppWidget.triggerRefresh(getApplication())
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            repository.deleteTransactionById(transactionId)
            com.example.ui.widget.AppWidget.triggerRefresh(getApplication())
        }
    }

    // --- Budget Limits Actions ---
    fun setBudgetLimit(category: String, limitAmount: Double) {
        viewModelScope.launch {
            repository.insertOrUpdateBudgetLimit(BudgetLimit(category, limitAmount))
        }
    }

    fun deleteBudgetLimit(category: String) {
        viewModelScope.launch {
            repository.deleteBudgetLimit(category)
        }
    }

    // --- Helper Utilities ---
    companion object {
        fun getTodayStartMillis(): Long {
            val cal = Calendar.getInstance()
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
    }
}
