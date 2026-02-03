package com.example.loancalculator.elm

import com.example.loancalculator.data.LoanRepository
import com.example.loancalculator.domain.LoanCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

internal class LoanActor(
    private val repository: LoanRepository
) : Actor<LoanCommand, LoanEvent> {
    override fun execute(command: LoanCommand): Flow<LoanEvent> = when (command) {
        LoanCommand.LoadSelection -> flow {
            val amount = repository.loadAmount(LoanCalculator.amountMin)
            val period = repository.loadPeriod(LoanCalculator.periodMin)
            emit(LoanEvent.Internal.SelectionLoaded(amount, period))
        }

        is LoanCommand.SaveSelection -> flow {
            repository.saveSelection(command.amount, command.period)
        }

        is LoanCommand.SubmitLoan -> flow {
            val result = repository.submitLoan(
                com.example.loancalculator.data.LoanRequest(
                    amount = command.amount,
                    period = command.period,
                    totalRepayment = command.totalRepayment
                )
            )
            emit(if (result.isSuccess) LoanEvent.Internal.SubmitSuccess else LoanEvent.Internal.SubmitFailure)
        }
    }

}
