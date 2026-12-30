package com.example.lab32_calculator_jetpackcompose.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Operation(val symbol: String, val label: String) {
    ADD("+", "Addition"),
    SUBTRACT("−", "Subtraction"),
    MULTIPLY("×", "Multiplication"),
    DIVIDE("÷", "Division")
}

data class Calculation(
    val id: Long,
    val numberA: Double,
    val numberB: Double,
    val operation: Operation,
    val result: Double,
    val timestamp: Long
)

fun formatNumber(d: Double): String =
    if (d == Math.rint(d) && Math.abs(d) < 1e15) d.toLong().toString()
    else String.format(Locale.US, "%.10f", d).trimEnd('0').trimEnd('.')

fun formatTime(timestamp: Long): String =
    SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))

val Calculation.expression: String
    get() = "${formatNumber(numberA)} ${operation.symbol} ${formatNumber(numberB)}"