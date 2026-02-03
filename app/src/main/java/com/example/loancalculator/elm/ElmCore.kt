package com.example.loancalculator.elm

import kotlinx.coroutines.flow.Flow

internal interface Reducer<EVENT, STATE, EFFECT, COMMAND> {
    fun reduce(state: STATE, event: EVENT): Next<STATE, EFFECT, COMMAND>
}

internal interface Actor<COMMAND, EVENT> {
    fun execute(command: COMMAND): Flow<EVENT>
}

internal data class Next<STATE, EFFECT, COMMAND>(
    val state: STATE,
    val effects: List<EFFECT> = emptyList(),
    val commands: List<COMMAND> = emptyList()
)
