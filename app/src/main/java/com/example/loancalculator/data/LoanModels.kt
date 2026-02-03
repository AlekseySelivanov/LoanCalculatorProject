package com.example.loancalculator.data

internal data class LoanRequest(
    val amount: Int,
    val period: Int,
    val totalRepayment: Int
)

internal data class LoanResponse(
    val id: Int? = null
)
