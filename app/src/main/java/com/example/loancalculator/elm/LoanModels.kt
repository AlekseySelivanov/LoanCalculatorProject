package com.example.loancalculator.elm

import androidx.annotation.StringRes
import java.time.LocalDate

internal data class LoanState(
    val amount: Int,
    val period: Int,
    val interestRate: Double,
    val totalRepayment: Int,
    val dueDate: LocalDate,
    val isSubmitting: Boolean
)

internal sealed interface LoanEvent {
    sealed interface Ui : LoanEvent {
        data object Init : Ui
        data class AmountChanged(val amount: Int) : Ui
        data class PeriodChanged(val period: Int) : Ui
        data object SubmitClicked : Ui
    }

    sealed interface Internal : LoanEvent {
        data class SelectionLoaded(val amount: Int, val period: Int) : Internal
        data object SubmitSuccess : Internal
        data object SubmitFailure : Internal
    }
}

internal sealed interface LoanCommand {
    data object LoadSelection : LoanCommand
    data class SaveSelection(val amount: Int, val period: Int) : LoanCommand
    data class SubmitLoan(val amount: Int, val period: Int, val totalRepayment: Int) : LoanCommand
}

internal sealed interface LoanEffect {
    data class ShowMessage(@StringRes val resId: Int, val kind: MessageKind) : LoanEffect
}

internal enum class MessageKind {
    Success,
    Error
}
