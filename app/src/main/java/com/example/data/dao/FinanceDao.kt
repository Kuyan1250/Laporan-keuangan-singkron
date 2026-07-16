package com.example.data.dao

import androidx.room.*
import com.example.data.model.User
import com.example.data.model.Account
import com.example.data.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // --- USER QUERIES ---
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun loginUser(email: String, password: String): User?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: User): Long

    // --- ACCOUNT QUERIES ---
    @Query("SELECT * FROM accounts WHERE userId = :userId")
    fun getAccountsFlow(userId: Int): Flow<List<Account>>

    @Query("SELECT * FROM accounts WHERE userId = :userId")
    suspend fun getAccounts(userId: Int): List<Account>

    @Query("SELECT * FROM accounts WHERE id = :accountId LIMIT 1")
    suspend fun getAccountById(accountId: Int): Account?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account): Long

    @Update
    suspend fun updateAccount(account: Account)

    @Query("DELETE FROM accounts WHERE id = :accountId")
    suspend fun deleteAccountById(accountId: Int)

    // --- TRANSACTION QUERIES ---
    @Query("SELECT * FROM transactions WHERE accountId = :accountId ORDER BY tanggal DESC")
    fun getTransactionsByAccountFlow(accountId: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE accountId IN (SELECT id FROM accounts WHERE userId = :userId) ORDER BY tanggal DESC")
    fun getAllTransactionsFlow(userId: Int): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE accountId IN (SELECT id FROM accounts WHERE userId = :userId) ORDER BY tanggal DESC")
    suspend fun getAllTransactions(userId: Int): List<Transaction>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<Transaction>)

    @Query("DELETE FROM transactions WHERE accountId = :accountId")
    suspend fun deleteTransactionsByAccountId(accountId: Int)
}
