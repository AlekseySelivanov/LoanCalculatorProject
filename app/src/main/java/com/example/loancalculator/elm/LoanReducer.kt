package com.example.loancalculator.elm

import com.example.loancalculator.R
import com.example.loancalculator.domain.LoanCalculator
import java.time.LocalDate

internal class LoanReducer(
    private val nowProvider: () -> LocalDate = { LocalDate.now() }
) : Reducer<LoanEvent, LoanState, LoanEffect, LoanCommand> {
    override fun reduce(
        state: LoanState,
        event: LoanEvent
    ): Next<LoanState, LoanEffect, LoanCommand> {
        return when (event) {
            is LoanEvent.Ui.Init -> Next(
                state = state,
                commands = listOf(LoanCommand.LoadSelection)
            )

            is LoanEvent.Ui.AmountChanged -> {
                val normalized = normalizeAmount(event.amount)
                val nextState = recalc(state.copy(amount = normalized))
                Next(
                    state = nextState,
                    commands = listOf(LoanCommand.SaveSelection(nextState.amount, nextState.period))
                )
            }

            is LoanEvent.Ui.PeriodChanged -> {
                val normalized = normalizePeriod(event.period)
                val nextState = recalc(state.copy(period = normalized))
                Next(
                    state = nextState,
                    commands = listOf(LoanCommand.SaveSelection(nextState.amount, nextState.period))
                )
            }

            is LoanEvent.Ui.SubmitClicked -> {
                if (!isValid(state)) {
                    Next(
                        state = state,
                        effects = listOf(LoanEffect.ShowMessage(R.string.loan_invalid_params, MessageKind.Error))
                    )
                } else if (state.isSubmitting) {
                    Next(state = state)
                } else {
                    Next(
                        state = state.copy(isSubmitting = true),
                        commands = listOf(
                            LoanCommand.SubmitLoan(
                                amount = state.amount,
                                period = state.period,
                                totalRepayment = state.totalRepayment
                            )
                        )
                    )
                }
            }

            is LoanEvent.Internal.SelectionLoaded -> {
                val normalizedAmount = normalizeAmount(event.amount)
                val normalizedPeriod = normalizePeriod(event.period)
                val nextState = recalc(
                    state.copy(
                        amount = normalizedAmount,
                        period = normalizedPeriod
                    )
                )
                Next(state = nextState)
            }

            LoanEvent.Internal.SubmitSuccess -> Next(
                state = state.copy(isSubmitting = false),
                effects = listOf(LoanEffect.ShowMessage(R.string.loan_submit_success, MessageKind.Success))
            )

            LoanEvent.Internal.SubmitFailure -> Next(
                state = state.copy(isSubmitting = false),
                effects = listOf(LoanEffect.ShowMessage(R.string.loan_submit_error, MessageKind.Error))
            )
        }
    }

    fun initialState(
        amount: Int,
        period: Int
    ): LoanState {
        val initial = LoanState(
            amount = normalizeAmount(amount),
            period = normalizePeriod(period),
            interestRate = 0.0,
            totalRepayment = 0,
            dueDate = nowProvider(),
            isSubmitting = false
        )
        return recalc(initial)
    }

    private fun recalc(state: LoanState): LoanState {
        val interestRate = LoanCalculator.interestRate(state.period)
        val total = LoanCalculator.totalRepayment(state.amount, state.period)
        val dueDate = LoanCalculator.dueDate(nowProvider(), state.period)
        return state.copy(
            interestRate = interestRate,
            totalRepayment = total,
            dueDate = dueDate
        )
    }

    private fun normalizeAmount(value: Int): Int {
        return value.coerceIn(LoanCalculator.amountMin, LoanCalculator.amountMax)
    }

    private fun normalizePeriod(value: Int): Int {
        return value.coerceIn(LoanCalculator.periodMin, LoanCalculator.periodMax)
    }

    private fun isValid(state: LoanState): Boolean {
        val amountValid = state.amount in LoanCalculator.amountMin..LoanCalculator.amountMax
        val periodValid = state.period in LoanCalculator.periodMin..LoanCalculator.periodMax
        return amountValid && periodValid
    }
}
