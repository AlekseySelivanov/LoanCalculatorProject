package com.example.loancalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.example.loancalculator.domain.LoanCalculator
import com.example.loancalculator.elm.LoanReducer
import com.example.loancalculator.elm.LoanStore
import com.example.loancalculator.ui.LoanScreen
import com.example.loancalculator.ui.theme.LoanCalculatorTheme
import kotlinx.coroutines.flow.emptyFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoanCalculatorTheme {
                LoanApp()
            }
        }
    }
}

@Composable
internal fun LoanApp() {
    val context = LocalContext.current.applicationContext
    val store = remember { LoanStore(context) }
    val state by store.state.collectAsState()

    DisposableEffect(Unit) {
        onDispose { store.close() }
    }

    LoanScreen(
        state = state,
        effects = store.effects,
        onEvent = store::accept
    )
}

@Preview(showBackground = true)
@Composable
internal fun LoanPreview() {
    LoanCalculatorTheme {
        val reducer = LoanReducer()
        val sampleState = reducer.initialState(
            amount = LoanCalculator.amountMin,
            period = LoanCalculator.periodMin
        )
        LoanScreen(state = sampleState, effects = emptyFlow(), onEvent = {})
    }
}
