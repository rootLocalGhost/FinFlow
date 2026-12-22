package com.rootlocalghost.finflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rootlocalghost.finflow.domain.util.CalculatorEngine
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.theme.CornerExtraLargeIncreasedTopShape
import com.rootlocalghost.finflow.ui.theme.ExpressiveBadgeScallop
import com.rootlocalghost.finflow.ui.theme.FinFlowEmphasizedType
import com.rootlocalghost.finflow.ui.theme.FinFlowSpacing
import com.rootlocalghost.finflow.ui.theme.LocalNumericFontFamily
import kotlinx.coroutines.delay
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

private enum class CalcKeyRole {
    DIGIT,
    OPERATOR,
    CLEAR,
    EQUALS
}

private data class CalcKeySpec(
    val label: String,
    val role: CalcKeyRole = CalcKeyRole.DIGIT
)

private val CalcRows = listOf(
    listOf(
        CalcKeySpec("AC", CalcKeyRole.CLEAR),
        CalcKeySpec("±", CalcKeyRole.OPERATOR),
        CalcKeySpec("%", CalcKeyRole.OPERATOR),
        CalcKeySpec("÷", CalcKeyRole.OPERATOR)
    ),
    listOf(
        CalcKeySpec("7"),
        CalcKeySpec("8"),
        CalcKeySpec("9"),
        CalcKeySpec("×", CalcKeyRole.OPERATOR)
    ),
    listOf(
        CalcKeySpec("4"),
        CalcKeySpec("5"),
        CalcKeySpec("6"),
        CalcKeySpec("-", CalcKeyRole.OPERATOR)
    ),
    listOf(
        CalcKeySpec("1"),
        CalcKeySpec("2"),
        CalcKeySpec("3"),
        CalcKeySpec("+", CalcKeyRole.OPERATOR)
    )
)

/**
 * Standalone Material 3 Expressive Calculator ModalBottomSheet.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveCalculatorSheet(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onLogResultAsExpense: ((Double) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val numericFont = LocalNumericFontFamily.current
    val haptics = LocalHapticFeedback.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var expression by remember { mutableStateOf("0") }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    val evaluated = remember(expression) { CalculatorEngine.evaluate(expression) }
    val formattedResult = remember(evaluated) {
        when {
            evaluated == null -> "Error"
            else -> formatSignedCalcNumber(evaluated)
        }
    }

    fun applyKey(label: String) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        when (label) {
            "AC" -> expression = "0"
            "±" -> {
                expression = if (expression.startsWith("-")) {
                    expression.removePrefix("-").ifEmpty { "0" }
                } else if (expression == "0") {
                    "-"
                } else {
                    "-$expression"
                }
            }
            "%" -> {
                val cur = CalculatorEngine.evaluate(expression)
                if (cur != null) {
                    expression = formatSignedCalcNumber(cur / 100.0)
                }
            }
            "=" -> {
                val cur = CalculatorEngine.evaluate(expression)
                if (cur != null) {
                    expression = formatSignedCalcNumber(cur)
                }
            }
            "⌫" -> expression = CalculatorEngine.backspace(expression)
            "+", "-", "×", "÷" -> expression = CalculatorEngine.appendOperator(expression, label[0])
            else -> expression = CalculatorEngine.appendDigit(expression, label[0])
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = Dp.Unspecified,
        shape = CornerExtraLargeIncreasedTopShape,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 22.dp)
                .testTag("standalone_calculator_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(ExpressiveBadgeScallop)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Calculator",
                        style = FinFlowEmphasizedType.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                val copyBg by animateColorAsState(
                    targetValue = if (copied) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "calc_copy_bg"
                )
                Surface(
                    onClick = {
                        if (evaluated != null) {
                            clipboard.setText(AnnotatedString(formattedResult))
                            copied = true
                        }
                    },
                    shape = CircleShape,
                    color = copyBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (copied) "Copied" else "Copy",
                            style = FinFlowEmphasizedType.labelMedium
                        )
                    }
                }
            }

            // Tonal Display Card (expands to fill vertical space cleanly in full-screen sheet)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = expression,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = numericFont),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("standalone_calc_expression")
                    )
                    Text(
                        text = formattedResult,
                        style = FinFlowEmphasizedType.displayMedium.copy(
                            fontFamily = numericFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 40.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("standalone_calc_result")
                    )
                }
            }

            // Keypad Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CalcRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { spec ->
                            ExpressiveCalcKey(
                                label = spec.label,
                                role = spec.role,
                                onClick = { applyKey(spec.label) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Bottom row: 0, ., Backspace, =
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExpressiveCalcKey(
                        label = "0",
                        role = CalcKeyRole.DIGIT,
                        onClick = { applyKey("0") },
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveCalcKey(
                        label = ".",
                        role = CalcKeyRole.DIGIT,
                        onClick = { applyKey(".") },
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveCalcKey(
                        label = "⌫",
                        role = CalcKeyRole.OPERATOR,
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        onClick = { applyKey("⌫") },
                        modifier = Modifier.weight(1f)
                    )
                    ExpressiveCalcKey(
                        label = "=",
                        role = CalcKeyRole.EQUALS,
                        onClick = { applyKey("=") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (onLogResultAsExpense != null) {
                val canLog = evaluated != null && evaluated > 0.0
                ExpressiveTonalButton(
                    onClick = {
                        val amt = evaluated ?: 0.0
                        if (amt > 0.0) {
                            onDismiss()
                            onLogResultAsExpense(amt)
                        }
                    },
                    enabled = canLog,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = FinFlowSpacing.minTouchTarget)
                        .testTag("calc_log_expense_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (canLog) {
                            "Log ${Formatters.formatMoney(evaluated!!, currencySymbol)} Expense"
                        } else {
                            "Log Expense"
                        },
                        style = FinFlowEmphasizedType.labelLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveCalcKey(
    label: String,
    role: CalcKeyRole,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    val numericFont = LocalNumericFontFamily.current
    val motionScheme = MaterialTheme.motionScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val corner by animateDpAsState(
        targetValue = if (isPressed) 14.dp else 28.dp,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "calc_key_corner_$label"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = motionScheme.fastSpatialSpec(),
        label = "calc_key_scale_$label"
    )

    val (bg, fg) = when (role) {
        CalcKeyRole.DIGIT -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface
        CalcKeyRole.OPERATOR -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        CalcKeyRole.CLEAR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        CalcKeyRole.EQUALS -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        modifier = modifier
            .height(58.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Text(
                    text = label,
                    style = FinFlowEmphasizedType.titleLarge.copy(fontFamily = numericFont),
                    color = fg
                )
            }
        }
    }
}

private fun formatSignedCalcNumber(value: Double): String {
    val rounded = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
    return if (rounded.scale() <= 0) {
        rounded.toPlainString()
    } else {
        String.format(Locale.US, "%.2f", rounded.toDouble()).trimEnd('0').trimEnd('.')
    }
}
