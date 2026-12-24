package com.example.compoundgrowth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.max

private val Bg = Color(0xFF101522)
private val Card = Color(0xFF1A2233)
private val Accent = Color(0xFF6366F1)
private val Green = Color(0xFF22C55E)
private val MainText = Color(0xFFF1F5F9)
private val Muted = Color(0xFF94A3B8)
private val Grid = Color(0xFF475569)

data class StepResult(val step: Int, val start: Double, val profit: Double, val end: Double)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CalculatorScreen() }
    }
}

private fun money(v: Double): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    return DecimalFormat("#,##0.00", symbols).format(v)
}

@Composable
fun CalculatorScreen() {
    var initial by remember { mutableStateOf("5000") }
    var percent by remember { mutableStateOf("10") }
    var iterations by remember { mutableStateOf("20") }
    var rows by remember { mutableStateOf<List<StepResult>>(emptyList()) }
    var values by remember { mutableStateOf<List<Double>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Card, primary = Accent,
        onBackground = MainText, onSurface = MainText
    )) {
        Column(
            modifier = Modifier.fillMaxSize().background(Bg)
                .padding(horizontal = 16.dp)
                .padding(top = 22.dp, bottom = 12.dp)
        ) {
            Text("COMPOUND GROWTH", color = MainText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Advanced Compound Percentage Calculator", color = Muted, fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))

            Column(
                modifier = Modifier.fillMaxWidth().background(Card, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Text("CALCULATION SETTINGS", color = MainText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedInput("Initial Amount", initial, { initial = it }, KeyboardType.Decimal)
                Spacer(Modifier.height(10.dp))
                OutlinedInput("Percentage (%)", percent, { percent = it }, KeyboardType.Decimal)
                Spacer(Modifier.height(10.dp))
                OutlinedInput("Iterations", iterations, { iterations = it }, KeyboardType.Number)
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            error = null
                            val start = initial.toDoubleOrNull()
                            val rate = percent.toDoubleOrNull()
                            val count = iterations.toIntOrNull()
                            when {
                                start == null || rate == null || count == null ->
                                    error = "Please enter valid numbers."
                                start <= 0 -> error = "Initial amount must be positive."
                                rate <= -100 -> error = "Percentage must be greater than -100."
                                count !in 1..10000 -> error = "Iterations must be between 1 and 10000."
                                else -> {
                                    var amount = start
                                    val newRows = mutableListOf<StepResult>()
                                    val newValues = mutableListOf(start)
                                    for (i in 1..count) {
                                        val profit = amount * (rate / 100.0)
                                        val next = amount + profit
                                        newRows.add(StepResult(i, amount, profit, next))
                                        amount = next
                                        newValues.add(amount)
                                    }
                                    rows = newRows
                                    values = newValues
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                    ) { Text("CALCULATE", fontWeight = FontWeight.Bold) }
                    OutlinedButton(
                        onClick = {
                            initial = "5000"; percent = "10"; iterations = "20"
                            rows = emptyList(); values = emptyList(); error = null
                        },
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) { Text("RESET") }
                }
                if (error != null) {
                    Text(error!!, color = Color(0xFFF87171), fontSize = 12.sp,
                        modifier = Modifier.padding(top = 10.dp))
                }
            }

            if (rows.isNotEmpty()) {
                val last = values.last()
                val first = values.first()
                val profit = last - first
                val growth = profit / first * 100.0

                Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("FINAL AMOUNT", money(last), Modifier.weight(1f))
                    StatCard("TOTAL PROFIT", money(profit), Modifier.weight(1f))
                    StatCard("TOTAL GROWTH", "${money(growth)}%", Modifier.weight(1f))
                }

                Column(Modifier.fillMaxWidth().padding(top = 12.dp)
                    .background(Card, RoundedCornerShape(18.dp)).padding(14.dp)) {
                    Text("GROWTH CHART", color = MainText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    GrowthChart(values, Modifier.fillMaxWidth().height(170.dp))
                }

                Column(Modifier.fillMaxWidth().weight(1f).padding(top = 12.dp)
                    .background(Card, RoundedCornerShape(18.dp)).padding(14.dp)) {
                    Text("DETAILED RESULTS", color = MainText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                        Column {
                            Row(Modifier.background(Color(0xFF334155), RoundedCornerShape(6.dp)).padding(vertical = 10.dp)) {
                                TableCell("STEP", 60.dp, true)
                                TableCell("START AMOUNT", 125.dp, true)
                                TableCell("PROFIT", 115.dp, true)
                                TableCell("FINAL AMOUNT", 125.dp, true)
                            }
                            LazyColumn(Modifier.fillMaxWidth()) {
                                items(rows) { r ->
                                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                        TableCell(r.step.toString(), 60.dp)
                                        TableCell(money(r.start), 125.dp)
                                        TableCell(money(r.profit), 115.dp)
                                        TableCell(money(r.end), 125.dp)
                                    }
                                    HorizontalDivider(color = Grid.copy(alpha = 0.25f))
                                }
                            }
                        }
                    }
                }
            } else {
                Spacer(Modifier.height(14.dp))
                Text("Enter your values and tap CALCULATE to view the chart and detailed results.",
                    color = Muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun OutlinedInput(label: String, value: String, onValue: (String) -> Unit, type: KeyboardType) {
    Column {
        Text(label, color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(5.dp))
        OutlinedTextField(
            value = value, onValueChange = onValue,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = type),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MainText, unfocusedTextColor = MainText,
                focusedBorderColor = Accent, unfocusedBorderColor = Grid,
                cursorColor = Accent
            )
        )
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier) {
    Column(modifier.background(Card, RoundedCornerShape(14.dp)).padding(horizontal = 8.dp, vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text(value, color = Green, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 2)
    }
}

@Composable
private fun TableCell(text: String, width: androidx.compose.ui.unit.Dp, bold: Boolean = false) {
    Text(text, color = MainText, fontSize = 11.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier.width(width).padding(horizontal = 5.dp),
        maxLines = 1)
}

@Composable
private fun GrowthChart(data: List<Double>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (data.size < 2) return@Canvas
        val minValue = data.minOrNull() ?: 0.0
        val maxValue = data.maxOrNull() ?: 1.0
        val range = max(maxValue - minValue, 0.000001)
        val left = 8f
        val right = size.width - 8f
        val top = 8f
        val bottom = size.height - 18f
        for (i in 0..3) {
            val y = top + (bottom - top) * i / 3f
            drawLine(Grid.copy(alpha = 0.35f), Offset(left, y), Offset(right, y), 1f)
        }
        val points = data.mapIndexed { index, value ->
            val x = left + (right - left) * index / (data.size - 1).toFloat()
            val y = bottom - ((value - minValue) / range).toFloat() * (bottom - top)
            Offset(x, y)
        }
        val line = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val area = Path().apply {
            moveTo(points.first().x, bottom)
            points.forEach { lineTo(it.x, it.y) }
            lineTo(points.last().x, bottom)
            close()
            fillType = PathFillType.NonZero
        }
        drawPath(area, Green.copy(alpha = 0.12f))
        drawPath(line, Green, style = Stroke(width = 3f))
        points.forEach { drawCircle(Green, radius = 3.5f, center = it) }
    }
}
