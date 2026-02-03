package com.example.loancalculator.elm

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class ElmStore<EVENT, STATE, EFFECT, COMMAND>(
    initialState: STATE,
    private val reducer: Reducer<EVENT, STATE, EFFECT, COMMAND>,
    private val actor: Actor<COMMAND, EVENT>,
    private val startEvent: EVENT? = null
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(initialState)
    private val mutableEffects = MutableSharedFlow<EFFECT>(extraBufferCapacity = 16)

    val state: StateFlow<STATE> = mutableState
    val effects: SharedFlow<EFFECT> = mutableEffects

    init {
        startEvent?.let { accept(it) }
    }

    fun accept(event: EVENT) {
        val next = reducer.reduce(mutableState.value, event)
        mutableState.value = next.state
        next.effects.forEach { mutableEffects.tryEmit(it) }
        next.commands.forEach { command ->
            scope.launch {
                actor.execute(command).collect { accept(it) }
            }
        }
    }

    fun close() {
        scope.cancel()
    }
}
