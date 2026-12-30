package com.example.lab32_calculator_jetpackcompose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab32_calculator_jetpackcompose.model.Calculation
import com.example.lab32_calculator_jetpackcompose.model.Operation
import com.example.lab32_calculator_jetpackcompose.model.formatNumber

// Chỉ cho gõ chữ số, dấu trừ, dấu chấm, dấu phẩy
private fun isNumberText(s: String) =
    s.all { it.isDigit() || it == '-' || it == '.' || it == ',' }

@Composable
fun CalculatorScreen(
    modifier: Modifier = Modifier,
    history: List<Calculation> = emptyList(),
    reuseRequest: Calculation? = null,
    onCalculate: (String, String, Operation) -> CalcOutcome = { _, _, _ -> CalcOutcome.Error("") },
    onReuseConsumed: () -> Unit = {},
    onItemClick: (Calculation) -> Unit = {},
    onOpenHistory: () -> Unit = {}
) {
    // rememberSaveable: giữ dữ liệu khi xoay màn hình và khi chuyển sang màn khác rồi quay lại
    var inputA by rememberSaveable { mutableStateOf("") }
    var inputB by rememberSaveable { mutableStateOf("") }
    var operation by rememberSaveable { mutableStateOf(Operation.ADD) }
    var resultText by rememberSaveable { mutableStateOf("") }
    var isError by rememberSaveable { mutableStateOf(false) }

    // Reuse: điền lại ô nhập và phép toán, KHÔNG thêm bản ghi mới
    LaunchedEffect(reuseRequest) {
        if (reuseRequest != null) {
            inputA = formatNumber(reuseRequest.numberA)
            inputB = formatNumber(reuseRequest.numberB)
            operation = reuseRequest.operation
            resultText = ""
            isError = false
            onReuseConsumed()
        }
    }

    fun resetInputs() {
        inputA = ""
        inputB = ""
        resultText = ""
        isError = false
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. First number
            Text("First number", fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = inputA,
                onValueChange = { if (isNumberText(it)) inputA = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Second number
            Spacer(Modifier.height(4.dp))
            Text("Second number", fontWeight = FontWeight.Medium)
            OutlinedTextField(
                value = inputB,
                onValueChange = { if (isNumberText(it)) inputB = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // 3. Bốn ô phép toán
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Operation.entries.forEach { op ->
                    val selected = op == operation
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) AppBlueDark else AppBlue)
                            .clickable { operation = op },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = op.symbol,
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4. Calculate
            Button(
                onClick = {
                    when (val outcome = onCalculate(inputA, inputB, operation)) {
                        is CalcOutcome.Success -> {
                            resultText = formatNumber(outcome.calculation.result)
                            isError = false
                        }
                        is CalcOutcome.Error -> {
                            resultText = outcome.message
                            isError = true
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AppBlueDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Calculate", fontSize = 18.sp) }

            // 5. Ô kết quả: 2 dòng
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(16.dp)
            ) {
                Text("RESULT", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (resultText.isEmpty()) "0" else resultText,
                    fontSize = if (isError) 18.sp else 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isError) MaterialTheme.colorScheme.error else Color.Unspecified
                )
            }

            // 6. Lịch sử gần đây: LazyColumn theo dữ liệu động (Task 3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text("History", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (history.isEmpty()) {
                        Text("Chưa có phép tính nào")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(history.take(10), key = { it.id }) { item ->
                                CalculationRow(
                                    item = item,
                                    onClick = { onItemClick(item) }
                                )
                            }
                        }
                    }
                }
            }

            // 7. Danh sách phép toán được hỗ trợ: LazyColumn theo danh sách cố định (Task 3)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text("Supported operations", fontWeight = FontWeight.Bold)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) {
                    items(Operation.entries, key = { it.name }) { op ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = op.symbol,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(op.label)
                        }
                    }
                }
            }
        }

        // Footer: Reset và View History
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { resetInputs() },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) { Text("Reset") }

            Button(
                onClick = onOpenHistory,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) { Text("View History") }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorPreview() {
    MaterialTheme { CalculatorScreen() }
}