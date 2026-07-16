package com.example.data.repository

import com.example.data.dao.FinanceDao
import com.example.data.model.User
import com.example.data.model.Account
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.delay
import java.util.Calendar

class FinanceRepository(private val financeDao: FinanceDao) {

    // --- USER MANAGEMENT ---
    suspend fun getUserByEmail(email: String): User? {
        return financeDao.getUserByEmail(email)
    }

    suspend fun loginUser(email: String, password: String): User? {
        return financeDao.loginUser(email, password)
    }

    suspend fun registerUser(user: User): Long {
        return financeDao.registerUser(user)
    }

    // --- ACCOUNT MANAGEMENT ---
    fun getAccountsFlow(userId: Int): Flow<List<Account>> = financeDao.getAccountsFlow(userId)

    suspend fun getAccounts(userId: Int): List<Account> = financeDao.getAccounts(userId)

    suspend fun getAccountById(accountId: Int): Account? = financeDao.getAccountById(accountId)

    suspend fun deleteAccount(accountId: Int) {
        financeDao.deleteTransactionsByAccountId(accountId)
        financeDao.deleteAccountById(accountId)
    }

    // --- TRANSACTION MANAGEMENT ---
    fun getAllTransactionsFlow(userId: Int): Flow<List<Transaction>> = financeDao.getAllTransactionsFlow(userId)

    suspend fun getAllTransactions(userId: Int): List<Transaction> = financeDao.getAllTransactions(userId)

    fun getTransactionsByAccountFlow(accountId: Int): Flow<List<Transaction>> = financeDao.getTransactionsByAccountFlow(accountId)

    suspend fun addManualTransaction(transaction: Transaction) {
        val account = financeDao.getAccountById(transaction.accountId)
        if (account != null) {
            // Update balance based on transaction type
            val newBalance = if (transaction.jenis == "INCOME") {
                account.balance + transaction.nominal
            } else {
                account.balance - transaction.nominal
            }
            financeDao.updateAccount(account.copy(balance = newBalance))
            financeDao.insertTransaction(transaction.copy(saldo = newBalance))
        }
    }

    suspend fun updateTransactionCategory(transaction: Transaction) {
        financeDao.insertTransaction(transaction)
    }

    // --- AUTO CATEGORIZATION ENGINE (Langkah 9) ---
    fun autoCategorize(description: String): String {
        val desc = description.lowercase()
        return when {
            desc.contains("tokopedia") || desc.contains("shopee") || desc.contains("indomaret") || desc.contains("uniqlo") || desc.contains("belanja") -> "Belanja"
            desc.contains("grabfood") || desc.contains("gofood") || desc.contains("starbucks") || desc.contains("kfc") || desc.contains("warmindo") || desc.contains("makanan") || desc.contains("kopi") || desc.contains("restoran") -> "Makanan"
            desc.contains("pln") || desc.contains("pdam") || desc.contains("netflix") || desc.contains("spotify") || desc.contains("bpjs") || desc.contains("tagihan") || desc.contains("pulsa") || desc.contains("listrik") -> "Tagihan"
            desc.contains("transfer") || desc.contains("kirim") || desc.contains("gaji") || desc.contains("tarik tunai") || desc.contains("bca") || desc.contains("mandiri") || desc.contains("bri") -> "Transfer"
            else -> "Lainnya"
        }
    }

    // --- CONNECT BANK & E-WALLET SIMULATION (Langkah 3-6) ---
    suspend fun connectAndSyncMockAccount(
        userId: Int,
        bankName: String,
        accountNumber: String
    ): Boolean {
        // Simulate networking delay
        delay(1500)

        // Set realistic initial balances and transactions depending on the account selected
        val initialBalance: Double = when (bankName) {
            "BCA" -> 5200000.0
            "Mandiri" -> 3100000.0
            "BRI" -> 2500000.0
            "BNI" -> 1800000.0
            "CIMB" -> 4200000.0
            "GoPay" -> 500000.0
            "DANA" -> 900000.0
            "OVO" -> 350000.0
            "ShopeePay" -> 600000.0
            else -> 1000000.0
        }

        // Insert new connected account
        val account = Account(
            userId = userId,
            bank = bankName,
            accountNumber = accountNumber,
            balance = initialBalance,
            accessToken = "mock_access_token_${bankName.lowercase()}_$accountNumber",
            refreshToken = "mock_refresh_token_${bankName.lowercase()}_$accountNumber"
        )
        val accountId = financeDao.insertAccount(account).toInt()

        // Generate historic transactions for this bank account (e.g., last 5 days)
        val transactions = mutableListOf<Transaction>()
        val calendar = Calendar.getInstance()

        var runningBalance = initialBalance

        // We reverse-chronologically construct realistic transactions
        val mockTemplates = getMockTransactionTemplatesFor(bankName)
        for (i in mockTemplates.indices) {
            val template = mockTemplates[i]
            calendar.add(Calendar.HOUR_OF_DAY, -18) // stagger transactions into the past
            
            // Generate running balance logic correctly
            // To display chronological balance updates in history, let's reverse calculate the previous balances:
            val nominal = template.nominal
            val jenis = template.jenis
            
            val transBalance = runningBalance
            // Calculate previous balance for the next iteration
            runningBalance = if (jenis == "INCOME") {
                runningBalance - nominal
            } else {
                runningBalance + nominal
            }

            transactions.add(
                Transaction(
                    accountId = accountId,
                    tanggal = calendar.timeInMillis,
                    jenis = jenis,
                    kategori = autoCategorize(template.deskripsi),
                    nominal = nominal,
                    deskripsi = template.deskripsi,
                    saldo = transBalance
                )
            )
        }

        // Insert the generated transactions
        financeDao.insertTransactions(transactions)
        
        // Update account with final calculated current balance if needed (already set to initialBalance)
        return true
    }

    private data class MockTemplate(val deskripsi: String, val nominal: Double, val jenis: String)

    private fun getMockTransactionTemplatesFor(bankName: String): List<MockTemplate> {
        return when (bankName) {
            "BCA" -> listOf(
                MockTemplate("PLN Postpaid Bill Payment", 300000.0, "EXPENSE"),
                MockTemplate("Shopee PayLater Payment", 120000.0, "EXPENSE"),
                MockTemplate("Transfer Masuk dari Budi", 500000.0, "INCOME"),
                MockTemplate("KFC Indonesia Diner", 85000.0, "EXPENSE"),
                MockTemplate("Transfer ke DANA Wallet", 150000.0, "EXPENSE")
            )
            "Mandiri" -> listOf(
                MockTemplate("Tokopedia Belanja Elektronik", 450000.0, "EXPENSE"),
                MockTemplate("GrabFood Dinner Order", 75000.0, "EXPENSE"),
                MockTemplate("Transfer Masuk Gaji Bulanan", 6000000.0, "INCOME"),
                MockTemplate("Spotify Premium Family", 55000.0, "EXPENSE")
            )
            "BRI" -> listOf(
                MockTemplate("Tarik Tunai ATM", 200000.0, "EXPENSE"),
                MockTemplate("Pembelian Pulsa Simpati", 100000.0, "EXPENSE"),
                MockTemplate("Bantuan Sosial Transfer", 300000.0, "INCOME"),
                MockTemplate("Warmindo Makan Malam", 25000.0, "EXPENSE")
            )
            "BNI" -> listOf(
                MockTemplate("Netflix Subscription", 186000.0, "EXPENSE"),
                MockTemplate("Indomaret Belanja Bulanan", 240000.0, "EXPENSE"),
                MockTemplate("Transfer Masuk Kas", 150000.0, "INCOME")
            )
            "CIMB" -> listOf(
                MockTemplate("Starbucks Coffee", 65000.0, "EXPENSE"),
                MockTemplate("Uniqlo Outlet Mall", 399000.0, "EXPENSE"),
                MockTemplate("Refund Tokopedia", 120000.0, "INCOME")
            )
            "GoPay" -> listOf(
                MockTemplate("GoFood Lunch - Bakso Pak De", 45000.0, "EXPENSE"),
                MockTemplate("GoRide Trip to Office", 15000.0, "EXPENSE"),
                MockTemplate("Top-up from BCA", 150000.0, "INCOME"),
                MockTemplate("GoFood Starbucks Kopi", 55000.0, "EXPENSE")
            )
            "DANA" -> listOf(
                MockTemplate("Pembayaran Listrik PLN", 220000.0, "EXPENSE"),
                MockTemplate("Top-up from BCA Mobile", 150000.0, "INCOME"),
                MockTemplate("Beli Pulsa XL Axiata", 50000.0, "EXPENSE")
            )
            "OVO" -> listOf(
                MockTemplate("GrabCar Trip", 42000.0, "EXPENSE"),
                MockTemplate("OVO GrabFood Kopi Kenangan", 32000.0, "EXPENSE"),
                MockTemplate("Transfer Masuk Cashback", 15000.0, "INCOME")
            )
            "ShopeePay" -> listOf(
                MockTemplate("Shopee Belanja Case HP", 45000.0, "EXPENSE"),
                MockTemplate("ShopeeFood Seblak Pedas", 28000.0, "EXPENSE"),
                MockTemplate("Top-up Alfamart", 100000.0, "INCOME")
            )
            else -> listOf(
                MockTemplate("Transaksi Lainnya", 50000.0, "EXPENSE")
            )
        }
    }
}
