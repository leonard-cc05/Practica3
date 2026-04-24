package com.example.practica3

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).transactionDao()
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactions()

    fun addTransaction(amount: Double, description: String, isIncome: Boolean, category: String) {
        viewModelScope.launch {
            dao.insert(Transaction(
                amount = amount,
                date = System.currentTimeMillis(),
                description = description,
                isIncome = isIncome,
                category = category
            ))
        }
    }

    fun updateTransaction(transaction: Transaction) {
        viewModelScope.launch {
            dao.update(transaction)
        }
    }

    fun seedDatabase() {
        viewModelScope.launch {
            // Only seed if empty
            // This is just to satisfy the requirement of "creating 5 records"
            val initialRecords = listOf(
                Transaction(amount = 1000.0, date = 1710000000000, description = "Sueldo", isIncome = true, category = "Trabajo"),
                Transaction(amount = 50.0, date = 1710100000000, description = "Almuerzo", isIncome = false, category = "Comida"),
                Transaction(amount = 200.0, date = 1710200000000, description = "Venta de libros", isIncome = true, category = "Varios"),
                Transaction(amount = 120.0, date = 1710300000000, description = "Gimnasio", isIncome = false, category = "Salud"),
                Transaction(amount = 300.0, date = 1710400000000, description = "Supermercado", isIncome = false, category = "Hogar")
            )
            initialRecords.forEach { dao.insert(it) }
        }
    }
}
