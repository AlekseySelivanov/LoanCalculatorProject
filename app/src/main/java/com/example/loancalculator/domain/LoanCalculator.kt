package com.example.loancalculator.domain

import java.time.LocalDate
import kotlin.math.roundToInt

internal object LoanCalculator {
    const val amountMin = 5_000
    const val amountMax = 50_000
    const val periodMin = 7
    const val periodMax = 28

    private const val dailyRate = 0.01

    fun interestRate(periodDays: Int): Double = dailyRate * periodDays

    fun totalRepayment(amount: Int, periodDays: Int): Int {
        val rate = interestRate(periodDays)
        return (amount * (1.0 + rate)).roundToInt()
    }

    fun dueDate(baseDate: LocalDate, periodDays: Int): LocalDate = baseDate.plusDays(periodDays.toLong())
}
