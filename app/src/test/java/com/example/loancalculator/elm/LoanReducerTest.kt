package com.example.loancalculator.elm

import com.example.loancalculator.domain.LoanCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LoanReducerTest {
    @Test
    fun `initial state calculates totals`() {
        val now = LocalDate.of(2026, 2, 3)
        val reducer = LoanReducer { now }
        val state = reducer.initialState(
            amount = 10_000,
            period = 14
        )

        val expectedRate = LoanCalculator.interestRate(14)
        val expectedTotal = LoanCalculator.totalRepayment(10_000, 14)
        val expectedDate = LoanCalculator.dueDate(now, 14)

        assertEquals(expectedRate, state.interestRate, 0.0001)
        assertEquals(expectedTotal, state.totalRepayment)
        assertEquals(expectedDate, state.dueDate)
    }
}
