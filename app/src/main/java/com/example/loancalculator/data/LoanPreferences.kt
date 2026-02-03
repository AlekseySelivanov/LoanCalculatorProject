package com.example.loancalculator.data

import android.content.Context

internal class LoanPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAmount(defaultValue: Int): Int = prefs.getInt(KEY_AMOUNT, defaultValue)

    fun loadPeriod(defaultValue: Int): Int = prefs.getInt(KEY_PERIOD, defaultValue)

    fun saveSelection(amount: Int, period: Int) {
        prefs.edit()
            .putInt(KEY_AMOUNT, amount)
            .putInt(KEY_PERIOD, period)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "loan_prefs"
        const val KEY_AMOUNT = "amount"
        const val KEY_PERIOD = "period"
    }
}
