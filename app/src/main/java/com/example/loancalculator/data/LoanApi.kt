package com.example.loancalculator.data

import retrofit2.http.Body
import retrofit2.http.POST

internal interface LoanApi {
    @POST("posts")
    suspend fun submitLoan(@Body request: LoanRequest): LoanResponse
}
