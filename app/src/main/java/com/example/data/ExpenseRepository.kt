package com.example.data

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val transactionDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    val budgetConfig: Flow<BudgetConfig?> = budgetDao.getBudgetConfig()

    fun getTransactionsInRange(start: Long, end: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsInDateRange(start, end)
    }

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Int) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun insertOrUpdateBudgetConfig(config: BudgetConfig) {
        budgetDao.insertOrUpdateBudgetConfig(config)
    }
}
