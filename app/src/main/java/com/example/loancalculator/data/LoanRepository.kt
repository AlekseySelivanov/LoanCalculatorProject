package com.example.loancalculator.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

internal class LoanRepository(context: Context) {
    private val preferences = LoanPreferences(context)
    private val api: LoanApi = Retrofit.Builder()
        .baseUrl("https://jsonplaceholder.typicode.com/")
        .client(
            OkHttpClient.Builder()
                .callTimeout(12, TimeUnit.SECONDS)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .build()
        )
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(LoanApi::class.java)

    fun loadAmount(defaultValue: Int): Int = preferences.loadAmount(defaultValue)

    fun loadPeriod(defaultValue: Int): Int = preferences.loadPeriod(defaultValue)

    fun saveSelection(amount: Int, period: Int) {
        preferences.saveSelection(amount, period)
    }

    suspend fun submitLoan(request: LoanRequest): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            api.submitLoan(request)
            Unit
        }
    }
}
