package com.vpforex.app.ui.calculator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vpforex.app.data.CalcHistoryItem
import com.vpforex.app.data.CalcHistoryStore
import com.vpforex.app.domain.ExpressionEvaluator

private enum class KeyStyle { NUMBER, SCIENTIFIC, OPERATOR, CLEAR, EQUAL }

private data class CalcKey(
    val label: String,
    val token: String = label,
    val style: KeyStyle = KeyStyle.NUMBER,
    val weight: Float = 1f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    historyStore: CalcHistoryStore,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var expression by remember { mutableStateOf("") }
    var lastEquation by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(historyStore.load()) }
    var showHistorySheet by remember { mutableStateOf(false) }

    val preview = remember(expression) {
        if (expression.isBlank()) ""
        else try {
            val v = ExpressionEvaluator.evaluate(expression)
            ExpressionEvaluator.formatResult(v)
        } catch (_: Exception) {
            ""
        }
    }

    fun onKeyPress(key: CalcKey) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (isError) {
            expression = ""
            isError = false
        }
        when (key.token) {
            "AC" -> {
                expression = ""
                lastEquation = ""
            }
            "DEL" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                }
            }
            "=" -> {
                if (expression.isBlank()) return
                try {
                    val value = ExpressionEvaluator.evaluate(expression)
                    val formatted = ExpressionEvaluator.formatResult(value)
                    val item = CalcHistoryItem(expression, formatted)
                    lastEquation = "$expression ="
                    expression = formatted
                    history = (listOf(item) + history).take(30)
                    historyStore.save(history)
                } catch (_: Exception) {
                    isError = true
                }
            }
            else -> {
                expression += key.token
            }
        }
    }

    val rows = remember {
        listOf(
            listOf(
                CalcKey("sin", "sin(", KeyStyle.SCIENTIFIC),
                CalcKey("cos", "cos(", KeyStyle.SCIENTIFIC),
                CalcKey("tan", "tan(", KeyStyle.SCIENTIFIC),
                CalcKey("π", "π", KeyStyle.SCIENTIFIC)
            ),
            listOf(
                CalcKey("√", "√(", KeyStyle.SCIENTIFIC),
                CalcKey("^", "^", KeyStyle.SCIENTIFIC),
                CalcKey("(", "(", KeyStyle.SCIENTIFIC),
                CalcKey(")", ")", KeyStyle.SCIENTIFIC)
            ),
            listOf(
                CalcKey("AC", "AC", KeyStyle.CLEAR),
                CalcKey("DEL", "DEL", KeyStyle.OPERATOR),
                CalcKey("%", "%", KeyStyle.OPERATOR),
                CalcKey("÷", "÷", KeyStyle.OPERATOR)
            ),
            listOf(
                CalcKey("7"), CalcKey("8"), CalcKey("9"),
                CalcKey("×", "×", KeyStyle.OPERATOR)
            ),
            listOf(
                CalcKey("4"), CalcKey("5"), CalcKey("6"),
                CalcKey("−", "-", KeyStyle.OPERATOR)
            ),
            listOf(
                CalcKey("1"), CalcKey("2"), CalcKey("3"),
                CalcKey("+", "+", KeyStyle.OPERATOR)
            ),
            listOf(
                CalcKey("0", "0", KeyStyle.NUMBER, weight = 1f),
                CalcKey(".", ".", KeyStyle.NUMBER, weight = 1f),
                CalcKey("=", "=", KeyStyle.EQUAL, weight = 2f)
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "科学计算器",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { showHistorySheet = true }) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "计算历史",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Display Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.28f),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                if (lastEquation.isNotEmpty()) {
                    Text(
                        text = lastEquation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = when {
                        isError -> "表达式错误"
                        expression.isEmpty() -> "0"
                        else -> expression
                    },
                    fontSize = if (expression.length > 14) 28.sp else 40.sp,
                    fontWeight = FontWeight.Light,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (!isError && preview.isNotEmpty() && preview != expression) "= $preview" else "",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Keypad
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.72f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val bgColor = when (key.style) {
                            KeyStyle.NUMBER -> MaterialTheme.colorScheme.surface
                            KeyStyle.SCIENTIFIC -> MaterialTheme.colorScheme.surfaceVariant
                            KeyStyle.OPERATOR -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            KeyStyle.CLEAR -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                            KeyStyle.EQUAL -> MaterialTheme.colorScheme.primary
                        }
                        val fgColor = when (key.style) {
                            KeyStyle.NUMBER -> MaterialTheme.colorScheme.onSurface
                            KeyStyle.SCIENTIFIC -> MaterialTheme.colorScheme.onSurfaceVariant
                            KeyStyle.OPERATOR -> MaterialTheme.colorScheme.primary
                            KeyStyle.CLEAR -> MaterialTheme.colorScheme.error
                            KeyStyle.EQUAL -> Color.White
                        }

                        Surface(
                            modifier = Modifier
                                .weight(key.weight)
                                .fillMaxSize(),
                            shape = RoundedCornerShape(16.dp),
                            color = bgColor,
                            onClick = { onKeyPress(key) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (key.token == "DEL") {
                                    Icon(
                                        imageVector = Icons.Rounded.Backspace,
                                        contentDescription = "删除",
                                        tint = fgColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = key.label,
                                        fontSize = if (key.style == KeyStyle.SCIENTIFIC) 16.sp else 22.sp,
                                        fontWeight = if (key.style == KeyStyle.NUMBER) FontWeight.Normal else FontWeight.SemiBold,
                                        color = fgColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "计算历史",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (history.isNotEmpty()) {
                        IconButton(onClick = {
                            history = emptyList()
                            historyStore.clear()
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "清空历史",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (history.isEmpty()) {
                    Text(
                        text = "暂无历史记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        expression += item.result
                                        showHistorySheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.expression,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "= ${item.result}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
