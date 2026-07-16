package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiService
import com.example.data.model.Account
import com.example.data.model.Transaction
import com.example.data.model.User
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    // --- USER SESSION STATE ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    // --- SYNC / INTERACTION STATE ---
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _syncSuccess = MutableStateFlow<String?>(null)
    val syncSuccess: StateFlow<String?> = _syncSuccess.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- FINANCIAL ANALYTICS ---
    val accounts: StateFlow<List<Account>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getAccountsFlow(user.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<Transaction>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getAllTransactionsFlow(user.id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- SAVINGS TARGET STATE ---
    private val _savingsTarget = MutableStateFlow(2000000.0) // Default: 2 million IDR
    val savingsTarget: StateFlow<Double> = _savingsTarget.asStateFlow()

    // --- GEMINI AI STATE ---
    private val _geminiAdvice = MutableStateFlow<String>("Hubungkan rekening bank atau e-wallet Anda terlebih dahulu, lalu ketuk tombol 'Minta Saran AI' di bawah untuk mendapatkan rekomendasi finansial cerdas.")
    val geminiAdvice: StateFlow<String> = _geminiAdvice.asStateFlow()

    private val _isLoadingAdvice = MutableStateFlow(false)
    val isLoadingAdvice: StateFlow<Boolean> = _isLoadingAdvice.asStateFlow()

    // --- USER ACTIONS ---
    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val user = repository.loginUser(email, password)
            if (user != null) {
                _currentUser.value = user
                onSuccess()
            } else {
                _authError.value = "Email atau Password salah!"
            }
        }
    }

    fun register(nama: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _authError.value = "Email sudah terdaftar!"
                return@launch
            }
            val newUser = User(nama = nama, email = email, password = password)
            repository.registerUser(newUser)
            // Log user in automatically
            val loggedInUser = repository.loginUser(email, password)
            if (loggedInUser != null) {
                _currentUser.value = loggedInUser
                onSuccess()
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        _currentUser.value = null
        _geminiAdvice.value = "Hubungkan rekening bank atau e-wallet Anda terlebih dahulu, lalu ketuk tombol 'Minta Saran AI' di bawah untuk mendapatkan rekomendasi finansial cerdas."
        onSuccess()
    }

    fun clearErrors() {
        _authError.value = null
        _syncSuccess.value = null
    }

    // --- CONNECT ACCOUNT (Langkah 3 & 4) ---
    fun connectAccount(bankName: String, accountNumber: String, onComplete: () -> Unit) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            _isSyncing.value = true
            _syncSuccess.value = null
            try {
                val success = repository.connectAndSyncMockAccount(user.id, bankName, accountNumber)
                if (success) {
                    _syncSuccess.value = "✓ Rekening $bankName ($accountNumber) berhasil terhubung!"
                    onComplete()
                }
            } catch (e: Exception) {
                _syncSuccess.value = "Gagal menghubungkan rekening: ${e.localizedMessage}"
            } finally {
                _isSyncing.value = false
            }
        }
    }

    // --- DISCONNECT ACCOUNT ---
    fun disconnectAccount(accountId: Int) {
        viewModelScope.launch {
            repository.deleteAccount(accountId)
        }
    }

    // --- ADD MANUAL TRANSACTION (Langkah 9 - User custom changes) ---
    fun addManualTransaction(
        accountId: Int,
        description: String,
        amount: Double,
        isIncome: Boolean,
        categoryOverride: String? = null
    ) {
        viewModelScope.launch {
            val finalCategory = categoryOverride ?: repository.autoCategorize(description)
            val transaction = Transaction(
                accountId = accountId,
                tanggal = System.currentTimeMillis(),
                jenis = if (isIncome) "INCOME" else "EXPENSE",
                kategori = finalCategory,
                nominal = amount,
                deskripsi = description,
                saldo = 0.0 // will be calculated in repository
            )
            repository.addManualTransaction(transaction)
        }
    }

    fun updateTransactionCategory(transaction: Transaction, newCategory: String) {
        viewModelScope.launch {
            repository.updateTransactionCategory(transaction.copy(kategori = newCategory))
        }
    }

    // --- UPDATE SAVINGS TARGET ---
    fun updateSavingsTarget(target: Double) {
        _savingsTarget.value = target
    }

    // --- GEMINI INTELLIGENT ANALYSIS ---
    fun fetchGeminiFinancialAdvice() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            _isLoadingAdvice.value = true
            try {
                val currentTransactions = transactions.value
                val totalIncome = currentTransactions.filter { it.jenis == "INCOME" }.sumOf { it.nominal }
                val totalExpense = currentTransactions.filter { it.jenis == "EXPENSE" }.sumOf { it.nominal }
                val remaining = totalIncome - totalExpense

                val spendingByCategory = currentTransactions
                    .filter { it.jenis == "EXPENSE" }
                    .groupBy { it.kategori }
                    .mapValues { entry -> entry.value.sumOf { it.nominal } }

                val advice = GeminiService.getFinancialAdvice(
                    totalIncome = totalIncome,
                    totalExpense = totalExpense,
                    remaining = remaining,
                    spendingByCategory = spendingByCategory,
                    savingsTarget = _savingsTarget.value
                )
                _geminiAdvice.value = advice
            } catch (e: Exception) {
                _geminiAdvice.value = "Gagal memproses saran keuangan: ${e.localizedMessage}"
            } finally {
                _isLoadingAdvice.value = false
            }
        }
    }
}

class FinanceViewModelFactory(private val repository: FinanceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
