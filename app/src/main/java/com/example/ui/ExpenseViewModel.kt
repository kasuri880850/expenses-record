package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BudgetConfig
import com.example.data.ExpenseRepository
import com.example.data.Transaction
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository

    // Search and filter states
    val searchTitle = MutableStateFlow("")
    val filterCategory = MutableStateFlow("All")
    val filterTimePeriod = MutableStateFlow("All") // "All", "Today", "This Week", "This Month"
    val filterMinAmount = MutableStateFlow<String>("")
    val filterMaxAmount = MutableStateFlow<String>("")

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ExpenseRepository(database.transactionDao, database.budgetDao)
        
        // Seed starting data if empty
        viewModelScope.launch {
            repository.allTransactions.first().let { list ->
                if (list.isEmpty()) {
                    seedSampleTransactions()
                }
            }
            
            repository.budgetConfig.first().let { config ->
                if (config == null) {
                    repository.insertOrUpdateBudgetConfig(BudgetConfig())
                }
            }
        }
    }

    // Expose flows safely as Hot StateFlows
    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val budgetConfig: StateFlow<BudgetConfig> = repository.budgetConfig
        .map { it ?: BudgetConfig() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BudgetConfig()
        )

    // Combined filtered list reactive in CPU memory
    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        repository.allTransactions,
        searchTitle,
        filterCategory,
        filterTimePeriod,
        filterMinAmount,
        filterMaxAmount
    ) { flows ->
        @Suppress("UNCHECKED_CAST")
        val txList = flows[0] as List<Transaction>
        val search = flows[1] as String
        val cat = flows[2] as String
        val period = flows[3] as String
        val minStr = flows[4] as String
        val maxStr = flows[5] as String

        txList.filter { tx ->
            val matchesSearch = search.isBlank() || tx.title.contains(search, ignoreCase = true)
            
            val matchesCategory = cat == "All" || tx.category == cat
            
            val minAmt = minStr.toDoubleOrNull()
            val maxAmt = maxStr.toDoubleOrNull()
            val matchesMin = minAmt == null || tx.amount >= minAmt
            val matchesMax = maxAmt == null || tx.amount <= maxAmt
            
            val matchesTime = when (period) {
                "Today" -> isToday(tx.timestamp)
                "This Week" -> isThisWeek(tx.timestamp)
                "This Month" -> isThisMonth(tx.timestamp)
                else -> true
            }
            
            matchesSearch && matchesCategory && matchesMin && matchesMax && matchesTime
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // DB Mutator Actions
    fun insertTransaction(
        title: String,
        amount: Double,
        category: String,
        timestamp: Long,
        notes: String,
        isIncome: Boolean
    ) {
        viewModelScope.launch {
            val tx = Transaction(
                title = title,
                amount = amount,
                category = category,
                timestamp = timestamp,
                notes = notes,
                isIncome = isIncome
            )
            repository.insertTransaction(tx)
        }
    }

    fun updateTransaction(
        id: Int,
        title: String,
        amount: Double,
        category: String,
        timestamp: Long,
        notes: String,
        isIncome: Boolean
    ) {
        viewModelScope.launch {
            val tx = Transaction(
                id = id,
                title = title,
                amount = amount,
                category = category,
                timestamp = timestamp,
                notes = notes,
                isIncome = isIncome
            )
            repository.updateTransaction(tx)
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    fun updateBudgetConfig(limit: Double, email: String, currencySymbol: String) {
        viewModelScope.launch {
            val config = BudgetConfig(
                monthlyLimit = limit,
                emailRecipient = email,
                currency = currencySymbol
            )
            repository.insertOrUpdateBudgetConfig(config)
        }
    }

    fun resetFilters() {
        searchTitle.value = ""
        filterCategory.value = "All"
        filterTimePeriod.value = "All"
        filterMinAmount.value = ""
        filterMaxAmount.value = ""
    }

    // Helper functions for Date Filtering
    private fun isToday(timestamp: Long): Boolean {
        val cal = Calendar.getInstance()
        val d1 = cal.get(Calendar.DAY_OF_YEAR)
        val y1 = cal.get(Calendar.YEAR)
        cal.timeInMillis = timestamp
        val d2 = cal.get(Calendar.DAY_OF_YEAR)
        val y2 = cal.get(Calendar.YEAR)
        return d1 == d2 && y1 == y2
    }

    private fun isThisWeek(timestamp: Long): Boolean {
        val cal = Calendar.getInstance()
        val w1 = cal.get(Calendar.WEEK_OF_YEAR)
        val y1 = cal.get(Calendar.YEAR)
        cal.timeInMillis = timestamp
        val w2 = cal.get(Calendar.WEEK_OF_YEAR)
        val y2 = cal.get(Calendar.YEAR)
        return w1 == w2 && y1 == y2
    }

    private fun isThisMonth(timestamp: Long): Boolean {
        val cal = Calendar.getInstance()
        val m1 = cal.get(Calendar.MONTH)
        val y1 = cal.get(Calendar.YEAR)
        cal.timeInMillis = timestamp
        val m2 = cal.get(Calendar.MONTH)
        val y2 = cal.get(Calendar.YEAR)
        return m1 == m2 && y1 == y2
    }

    // Seeding default values for flawless UI demonstration on run
    private suspend fun seedSampleTransactions() {
        val now = System.currentTimeMillis()
        val calendar = Calendar.getInstance()
        
        // Let's create diverse entries within this month
        calendar.timeInMillis = now

        // Income
        repository.insertTransaction(
            Transaction(
                title = "Monthly Software Contract",
                amount = 4500.0,
                category = "Salary",
                timestamp = calendar.timeInMillis - (12 * 3600 * 1000), // Half a day ago
                isIncome = true,
                notes = "Primary billing statement payment"
            )
        )
        repository.insertTransaction(
            Transaction(
                title = "SaaS Product Licensing",
                amount = 480.0,
                category = "Freelance / Business",
                timestamp = calendar.timeInMillis - (3 * 24 * 3600 * 1000), // 3 days ago
                isIncome = true,
                notes = "License renewals for dev team"
            )
        )

        // Expenses
        repository.insertTransaction(
            Transaction(
                title = "Organics Groceries",
                amount = 142.50,
                category = "Food & Dining",
                timestamp = calendar.timeInMillis - (1 * 3600 * 1000), // 1 hour ago
                isIncome = false,
                notes = "Whole Foods list"
            )
        )
        repository.insertTransaction(
            Transaction(
                title = "Shell Petroleum Fuel",
                amount = 55.00,
                category = "Transportation",
                timestamp = calendar.timeInMillis - (3 * 3600 * 1000), // 3 hours ago
                isIncome = false,
                notes = "Vehicle refuel card"
            )
        )
        repository.insertTransaction(
            Transaction(
                title = "Gas & Electricity",
                amount = 115.30,
                category = "Utilities & Bills",
                timestamp = calendar.timeInMillis - (2 * 24 * 3600 * 1000), // 2 days ago
                isIncome = false,
                notes = "Billing cycle autopay"
            )
        )
        repository.insertTransaction(
            Transaction(
                title = "IMAX Tickets & IMAX Snacks",
                amount = 48.00,
                category = "Entertainment",
                timestamp = calendar.timeInMillis - (5 * 24 * 3600 * 1000), // 5 days ago
                isIncome = false,
                notes = "Night out with family"
            )
        )
        repository.insertTransaction(
            Transaction(
                title = "Dental Cleaning",
                amount = 90.00,
                category = "Health & Medical",
                timestamp = calendar.timeInMillis - (8 * 24 * 3600 * 1000), // 8 days ago
                isIncome = false,
                notes = "Regular teeth checkup"
            )
        )
    }
}
