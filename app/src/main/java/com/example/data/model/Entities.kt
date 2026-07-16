package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val email: String,
    val password: String
)

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val bank: String, // e.g., "BCA", "Mandiri", "BRI", "BNI", "GoPay", "DANA", "OVO", "ShopeePay"
    val accountNumber: String,
    val balance: Double,
    val accessToken: String?,
    val refreshToken: String?
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val accountId: Int,
    val tanggal: Long, // timestamp in ms
    val jenis: String, // "INCOME" or "EXPENSE"
    val kategori: String, // "Belanja", "Makanan", "Tagihan", "Transfer", "Lainnya"
    val nominal: Double,
    val deskripsi: String,
    val saldo: Double // Running balance after transaction
)
