package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    suspend fun getFinancialAdvice(
        totalIncome: Double,
        totalExpense: Double,
        remaining: Double,
        spendingByCategory: Map<String, Double>,
        savingsTarget: Double
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not configured or using placeholder.")
            return@withContext "Hubungkan kunci API Gemini Anda di tab Secrets untuk menerima saran keuangan pintar yang disesuaikan secara dinamis."
        }

        val categorySummary = spendingByCategory.entries.joinToString(", ") { "${it.key}: Rp${String.format("%,.0f", it.value)}" }
        
        val prompt = """
            Kamu adalah perencana dan asisten keuangan pintar pribadi yang ramah, profesional, dan solutif.
            Berikan analisis singkat dan 2-3 butir rekomendasi keuangan praktis dalam Bahasa Indonesia yang baik dan santun.
            
            Berikut adalah ringkasan keuangan bulanan pengguna saat ini:
            - Pemasukan: Rp${String.format("%,.0f", totalIncome)}
            - Pengeluaran: Rp${String.format("%,.0f", totalExpense)}
            - Sisa Saldo: Rp${String.format("%,.0f", remaining)}
            - Target Menabung: Rp${String.format("%,.0f", savingsTarget)}
            - Rincian Pengeluaran per Kategori: $categorySummary
            
            Fokuskan saran Anda pada:
            1. Apakah pengeluaran terlalu besar dibandingkan pemasukan.
            2. Kategori pengeluaran mana yang paling menonjol (terutama Belanja, Makanan, Tagihan) dan cara menghematnya.
            3. Apakah target menabung sudah tercapai atau belum, serta tips mencapainya.
            
            Tulis dengan nada positif, memotivasi, dan gunakan bullet points (•) untuk rekomendasi agar mudah dibaca. Jangan terlalu panjang, maksimal 4-5 kalimat secara total.
        """.trimIndent()

        try {
            // Build the JSON request body
            val requestBodyJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
            }

            val requestBody = requestBodyJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: ""
                Log.e(TAG, "Gemini API error: ${response.code} - $errorBody")
                return@withContext "Gagal mendapatkan saran dari Gemini AI. Pastikan API key Anda valid. (Error: ${response.code})"
            }

            val responseBody = response.body?.string() ?: ""
            val jsonResponse = JSONObject(responseBody)
            val text = jsonResponse.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            return@withContext text.trim()
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching Gemini advice", e)
            return@withContext "Koneksi terganggu. Silakan periksa jaringan Anda atau coba lagi nanti."
        }
    }
}
