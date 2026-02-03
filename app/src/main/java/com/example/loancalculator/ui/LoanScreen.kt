package com.example.loancalculator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loancalculator.R
import com.example.loancalculator.domain.LoanCalculator
import com.example.loancalculator.elm.LoanEffect
import com.example.loancalculator.elm.LoanEvent
import com.example.loancalculator.elm.LoanState
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow

@Composable
internal fun LoanScreen(
    state: LoanState,
    effects: Flow<LoanEffect>,
    onEvent: (LoanEvent) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    MessageEffect(snackbarHostState, effects)
    var detailsExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(10.dp, RoundedCornerShape(36.dp)),
                shape = RoundedCornerShape(36.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    AmountSection(state, onEvent)
                    PeriodSection(state, onEvent)

                    ActionSection(
                        state = state,
                        expanded = detailsExpanded,
                        onToggleExpand = { detailsExpanded = !detailsExpanded },
                        onEvent = onEvent
                    )

                    AnimatedVisibility(visible = detailsExpanded) {
                        SummarySection(state)
                    }

                    PromoCodeSection()

                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun AmountSection(
    state: LoanState,
    onEvent: (LoanEvent) -> Unit
) {
    val numberFormat = remember { NumberFormat.getNumberInstance(Locale.US) }
    val animatedAmount by animateIntAsState(state.amount, label = "amount")
    val amountText = stringResource(
        R.string.loan_amount_currency_format,
        numberFormat.format(animatedAmount)
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            label = stringResource(R.string.loan_amount_label),
            value = amountText
        )
    LoanSlider(
        value = state.amount.toFloat(),
        valueRange = LoanCalculator.amountMin.toFloat()..LoanCalculator.amountMax.toFloat(),
        steps = 0,
        activeBrush = Brush.horizontalGradient(
            listOf(Color(0xFF7CB342), Color(0xFFC9E55B))
        ),
        thumbStart = Color(0xFFB7E048),
        thumbEnd = Color(0xFF9BC83A),
        onValueChange = { raw ->
            onEvent(
                LoanEvent.Ui.AmountChanged(
                    raw.roundToInt().coerceIn(LoanCalculator.amountMin, LoanCalculator.amountMax)
                )
            )
        }
    )
        RangeLabels(
            start = numberFormat.format(LoanCalculator.amountMin),
            end = numberFormat.format(LoanCalculator.amountMax)
        )
    }
}

@Composable
private fun PeriodSection(
    state: LoanState,
    onEvent: (LoanEvent) -> Unit
) {
    val label = stringResource(R.string.loan_days_format, state.period)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            label = stringResource(R.string.loan_period_label),
            value = label
        )
    LoanSlider(
        value = state.period.toFloat(),
        valueRange = LoanCalculator.periodMin.toFloat()..LoanCalculator.periodMax.toFloat(),
        steps = 0,
        activeBrush = Brush.horizontalGradient(
            listOf(Color(0xFFD59A3D), Color(0xFFF3D86A))
        ),
        thumbStart = Color(0xFFF1C865),
        thumbEnd = Color(0xFFD39A3E),
        onValueChange = { raw ->
            onEvent(
                LoanEvent.Ui.PeriodChanged(
                    raw.roundToInt().coerceIn(LoanCalculator.periodMin, LoanCalculator.periodMax)
                )
            )
        }
    )
    RangeLabels(
        start = LoanCalculator.periodMin.toString(),
        end = LoanCalculator.periodMax.toString()
    )
    }
}

@Composable
private fun SectionHeader(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 18.sp
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LoanSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    activeBrush: Brush,
    thumbStart: Color,
    thumbEnd: Color,
    onValueChange: (Float) -> Unit
) {
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val fraction = run {
        val range = valueRange.endInclusive - valueRange.start
        if (range == 0f) 0f else ((value - valueRange.start) / range).coerceIn(0f, 1f)
    }

    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        interactionSource = interactionSource,
        colors = SliderDefaults.colors(
            activeTrackColor = Color.Transparent,
            inactiveTrackColor = Color.Transparent,
            activeTickColor = Color.Transparent,
            inactiveTickColor = Color.Transparent,
            thumbColor = Color.Transparent
        ),
        thumb = {
            GradientThumb(
                start = thumbStart,
                end = thumbEnd
            )
        },
        track = {
            StripedTrack(
                valueFraction = fraction,
                activeBrush = activeBrush,
                inactiveBase = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                inactiveStripe = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                trackHeight = 10.dp
            )
        }
    )
}

@Composable
private fun GradientThumb(start: Color, end: Color) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .shadow(10.dp, CircleShape, clip = false)
            .background(Color.White.copy(alpha = 0.25f), CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(start, end),
                    center = Offset.Unspecified
                ),
                shape = CircleShape
            )
            .border(2.5.dp, Color.White.copy(alpha = 0.75f), CircleShape)
    )
}

@Composable
private fun StripedTrack(
    valueFraction: Float,
    activeBrush: Brush,
    inactiveBase: Color,
    inactiveStripe: Color,
    trackHeight: Dp
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val trackHeightPx = trackHeight.toPx()
        val centerY = size.height / 2f
        val top = centerY - trackHeightPx / 2f
        val corner = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
        val activeWidth = size.width * valueFraction

        drawRoundRect(
            color = inactiveBase,
            topLeft = Offset(0f, top),
            size = Size(size.width, trackHeightPx),
            cornerRadius = corner
        )
        val stripeLength = trackHeightPx * 1.1f
        val stripeGap = trackHeightPx * 0.6f
        var x = 0f
        while (x < size.width + stripeLength) {
            drawLine(
                color = inactiveStripe,
                start = Offset(x, centerY - trackHeightPx / 2f),
                end = Offset(x + stripeLength, centerY + trackHeightPx / 2f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            x += stripeGap + stripeLength
        }

        drawRoundRect(
            brush = activeBrush,
            topLeft = Offset(0f, top),
            size = Size(activeWidth, trackHeightPx),
            cornerRadius = corner
        )
        drawCircle(
            brush = activeBrush,
            radius = trackHeightPx * 1.2f,
            center = Offset(activeWidth, centerY)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.2f),
            radius = trackHeightPx * 1.4f,
            center = Offset(activeWidth, centerY),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun RangeLabels(start: String, end: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = start,
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        )
        Text(
            text = end,
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        )
    }
}

@Composable
private fun ActionSection(
    state: LoanState,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEvent: (LoanEvent) -> Unit
) {
    val cardBrush = Brush.verticalGradient(
        listOf(Color(0xFF202019), Color(0xFF161611))
    )
    val buttonColor = MaterialTheme.colorScheme.primary
    var checked by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(cardBrush)
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { onEvent(LoanEvent.Ui.SubmitClicked) },
                enabled = !state.isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Crossfade(targetState = state.isSubmitting, label = "submit") { loading ->
                        if (loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.loan_submit),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { checked = !checked },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .background(
                            if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else Color.Transparent
                        )
                )
                Text(
                    text = stringResource(R.string.loan_agreement),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.55f)
                    )
                )
            }

            ChevronButton(expanded = expanded, onToggleExpand = onToggleExpand)
        }
    }
}

@Composable
private fun ChevronButton(expanded: Boolean, onToggleExpand: () -> Unit) {
    Box(
        modifier = Modifier
            .width(52.dp)
            .height(22.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable { onToggleExpand() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f
            val direction = if (expanded) -1 else 1
            val offset = 4.dp.toPx()
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(centerX - offset, centerY - offset * direction),
                end = Offset(centerX, centerY + offset * direction),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = 0.7f),
                start = Offset(centerX, centerY + offset * direction),
                end = Offset(centerX + offset, centerY - offset * direction),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun SummarySection(state: LoanState) {
    val numberFormat = remember { NumberFormat.getNumberInstance(Locale.US) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MM.dd.yyyy", Locale.US) }
    val animatedTotal by animateIntAsState(state.totalRepayment, label = "total")
    val animatedRate by animateFloatAsState(state.interestRate.toFloat(), label = "rate")
    val totalText = stringResource(
        R.string.loan_amount_currency_format,
        numberFormat.format(animatedTotal)
    )
    val interestText = stringResource(
        R.string.loan_amount_currency_format,
        numberFormat.format((state.totalRepayment - state.amount).coerceAtLeast(0))
    )

    val containerColor = Color(0xFF294E4B)
    val cardColor = Color(0xFF305B57)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(containerColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(cardColor = cardColor) {
            SummaryIconCircle()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.loan_amount_to_return),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.75f))
                )
                Text(
                    text = totalText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }

        SummaryCard(cardColor = cardColor) {
            SummaryProgressRing()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.loan_term),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.75f))
                )
                Text(
                    text = stringResource(R.string.loan_term_for_days, state.period),
                    style = MaterialTheme.typography.titleMedium.copy(color = Color.White)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.loan_until_date),
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.7f))
                    )
                    Text(
                        text = " -> ${state.dueDate.format(dateFormatter)} ",
                        style = MaterialTheme.typography.labelMedium.copy(color = Color.White)
                    )
                    Text(
                        text = stringResource(R.string.loan_inclusive),
                        style = MaterialTheme.typography.labelMedium.copy(color = Color(0xFFE36C5A))
                    )
                }
            }
        }

        SummaryCard(cardColor = cardColor) {
            SummaryPlusIcon()
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.loan_includes),
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.75f))
                )
                Text(
                    text = stringResource(R.string.loan_interest) + " " +
                        stringResource(R.string.loan_amount_currency_format, numberFormat.format((state.totalRepayment - state.amount).coerceAtLeast(0))),
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                )
                Text(
                    text = stringResource(R.string.loan_including_vat),
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.6f))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.loan_commissions) + " " + interestText,
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                )
                Text(
                    text = stringResource(R.string.loan_excluding_vat),
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.6f))
                )
                Text(
                    text = "Rate: ${(animatedRate * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(color = Color.White.copy(alpha = 0.55f))
                )
            }
        }
    }
}

@Composable
private fun SummaryCard(cardColor: Color, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardColor)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun SummaryIconCircle() {
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFE27A), Color(0xFFF4B33A))
                ),
                shape = CircleShape
            )
            .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape)
    )
}

@Composable
private fun SummaryProgressRing() {
    Canvas(modifier = Modifier.size(44.dp)) {
        val stroke = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
        drawArc(
            color = Color(0xFF8BC8C4),
            startAngle = -90f,
            sweepAngle = 270f,
            useCenter = false,
            style = stroke
        )
        drawArc(
            color = Color.White,
            startAngle = 200f,
            sweepAngle = 40f,
            useCenter = false,
            style = stroke
        )
    }
}

@Composable
private fun SummaryPlusIcon() {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF3C45C))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val length = size.width * 0.5f
            drawLine(
                color = Color.White,
                start = Offset(center.x - length / 2f, center.y),
                end = Offset(center.x + length / 2f, center.y),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x, center.y - length / 2f),
                end = Offset(center.x, center.y + length / 2f),
                strokeWidth = 5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun PromoCodeSection() {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.3f
    val applyColor = if (isDark) MaterialTheme.colorScheme.primary else Color.White
    val applyText = if (isDark) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .drawBehind {
                val dashedStroke = Stroke(
                    width = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                drawRoundRect(
                    color = outlineColor,
                    style = dashedStroke,
                    cornerRadius = CornerRadius(20.dp.toPx())
                )
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.loan_promo_code) + "  ->",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
            )
            Button(
                onClick = {},
                modifier = Modifier
                    .height(40.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = applyColor)
            ) {
                Text(
                    text = stringResource(R.string.loan_apply),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = applyText
                    )
                )
            }
        }
    }
}

@Composable
private fun MessageEffect(
    snackbarHostState: SnackbarHostState,
    effects: Flow<LoanEffect>
) {
    val context = LocalContext.current
    LaunchedEffect(effects) {
        effects.collect { effect ->
            when (effect) {
                is LoanEffect.ShowMessage -> snackbarHostState.showSnackbar(
                    context.getString(effect.resId)
                )
            }
        }
    }
}
