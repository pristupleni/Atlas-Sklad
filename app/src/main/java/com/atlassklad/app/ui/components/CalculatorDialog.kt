package com.atlassklad.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.atlassklad.app.util.CurrencyUtil

@Composable
fun CalculatorDialog(
    onDismiss: () -> Unit
) {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Калькулятор, 1 = Конвертер валют

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.weight(1f)
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                        Text("Калькулятор", modifier = Modifier.padding(vertical = 8.dp), fontSize = 13.sp)
                    }
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                        Text("Конвертер", modifier = Modifier.padding(vertical = 8.dp), fontSize = 13.sp)
                    }
                }
            }
        },
        text = {
            if (selectedTab == 0) {
                Column {
                    // Calculator Display Screen
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = expression,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                maxLines = 1
                            )
                            Text(
                                text = display,
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }

                    // Keypad
                    val buttons = listOf(
                        "C", "(", ")", "/",
                        "7", "8", "9", "*",
                        "4", "5", "6", "-",
                        "1", "2", "3", "+",
                        "0", ".", "⌫", "="
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .height(260.dp)
                            .padding(top = 4.dp)
                    ) {
                        items(buttons) { btn ->
                            CalcButton(btn) {
                                when (btn) {
                                    "C" -> {
                                        display = "0"
                                        expression = ""
                                    }
                                    "⌫" -> {
                                        if (display.length > 1) display = display.dropLast(1) else display = "0"
                                    }
                                    "=" -> {
                                        try {
                                            val result = evalMath(expression + display)
                                            expression = "$expression$display ="
                                            display = if (result % 1.0 == 0.0) result.toLong().toString() else "%.2f".format(result)
                                        } catch (e: Exception) {
                                            display = "Ошибка"
                                        }
                                    }
                                    "+", "-", "*", "/" -> {
                                        expression = "$display $btn "
                                        display = "0"
                                    }
                                    else -> {
                                        if (display == "0" || display == "Ошибка") display = btn else display += btn
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Currency Converter Tab
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    val amountKgs = display.toDoubleOrNull() ?: 1000.0
                    Text(
                        text = "Сумма для конвертации: ${CurrencyUtil.format(amountKgs, "KGS")}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    CurrencyUtil.currencies.forEach { cur ->
                        val converted = CurrencyUtil.convertFromKgs(amountKgs, cur)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cur, fontWeight = FontWeight.Bold)
                                Text(CurrencyUtil.format(amountKgs, cur), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}

@Composable
private fun CalcButton(text: String, onClick: () -> Unit) {
    val isOp = text in listOf("+", "-", "*", "/", "=")
    val isClear = text in listOf("C", "⌫")

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = when {
            isOp -> MaterialTheme.colorScheme.primary
            isClear -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier
            .aspectRatio(1.2f)
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isOp -> MaterialTheme.colorScheme.onPrimary
                        isClear -> MaterialTheme.colorScheme.onErrorContainer
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            )
        }
    }
}

// Simple math evaluator helper
private fun evalMath(expr: String): Double {
    val clean = expr.replace("=", "").trim()
    val parts = clean.split(" ")
    if (parts.size >= 3) {
        val op1 = parts[0].toDoubleOrNull() ?: 0.0
        val op = parts[1]
        val op2 = parts[2].toDoubleOrNull() ?: 0.0
        return when (op) {
            "+" -> op1 + op2
            "-" -> op1 - op2
            "*" -> op1 * op2
            "/" -> if (op2 != 0.0) op1 / op2 else 0.0
            else -> op1
        }
    }
    return clean.toDoubleOrNull() ?: 0.0
}
