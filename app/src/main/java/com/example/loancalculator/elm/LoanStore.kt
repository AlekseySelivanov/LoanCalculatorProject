package com.example.loancalculator.elm

import android.content.Context
import com.example.loancalculator.data.LoanRepository
import com.example.loancalculator.domain.LoanCalculator

internal class LoanStore(context: Context) {
    private val reducer = LoanReducer()
    private val actor = LoanActor(LoanRepository(context))
    private val store = ElmStore(
        initialState = reducer.initialState(
            amount = LoanCalculator.amountMin,
            period = LoanCalculator.periodMin
        ),
        reducer = reducer,
        actor = actor,
        startEvent = LoanEvent.Ui.Init
    )

    val state = store.state
    val effects = store.effects

    fun accept(event: LoanEvent) {
        store.accept(event)
    }

    fun close() {
        store.close()
    }
}
