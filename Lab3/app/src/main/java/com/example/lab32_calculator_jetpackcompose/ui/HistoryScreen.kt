package com.example.lab32_calculator_jetpackcompose.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab32_calculator_jetpackcompose.model.Calculation
import com.example.lab32_calculator_jetpackcompose.model.Operation
import com.example.lab32_calculator_jetpackcompose.model.expression
import com.example.lab32_calculator_jetpackcompose.model.formatNumber

enum class SortOrder(val label: String) {
    NEWEST("Mới nhất"),
    OLDEST("Cũ nhất"),
    RESULT_HIGH("Kết quả ↓"),
    RESULT_LOW("Kết quả ↑")
}

@Composable
fun HistoryScreen(
    items: List<Calculation>,
    modifier: Modifier = Modifier,
    onItemClick: (Calculation) -> Unit = {},
    onDelete: (Calculation) -> Unit = {},
    onClearAll: () -> Unit = {}
) {
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(SortOrder.NEWEST) }
    var toDelete by remember { mutableStateOf<Calculation?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    // Lọc rồi sắp xếp (Task 7)
    val shown = remember(items, query, sort) {
        val q = query.trim()
        val filtered = if (q.isEmpty()) items else items.filter {
            it.expression.contains(q, ignoreCase = true) ||
                    formatNumber(it.result).contains(q, ignoreCase = true)
        }
        when (sort) {
            SortOrder.NEWEST -> filtered.sortedByDescending { it.id }
            SortOrder.OLDEST -> filtered.sortedBy { it.id }
            SortOrder.RESULT_HIGH -> filtered.sortedByDescending { it.result }
            SortOrder.RESULT_LOW -> filtered.sortedBy { it.result }
        }
    }

    // Hộp thoại xác nhận xóa một dòng (nhấn giữ)
    toDelete?.let { calc ->
        ConfirmDialog(
            title = "Xóa phép tính?",
            message = "${calc.expression} = ${formatNumber(calc.result)}",
            onConfirm = { onDelete(calc); toDelete = null },
            onDismiss = { toDelete = null }
        )
    }

    // Hộp thoại xác nhận xóa tất cả
    if (showClearDialog) {
        ConfirmDialog(
            title = "Xóa toàn bộ lịch sử?",
            message = "Tất cả ${items.size} phép tính sẽ bị xóa.",
            onConfirm = { onClearAll(); showClearDialog = false },
            onDismiss = { showClearDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Dòng tiêu đề
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Custom Listview", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${shown.size} records", fontSize = 14.sp)
        }

        // Tìm kiếm và sắp xếp
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = { sort = SortOrder.entries[(sort.ordinal + 1) % SortOrder.entries.size] }
            ) { Text(sort.label) }
        }

        // Danh sách
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            when {
                items.isEmpty() -> Text("Chưa có phép tính nào")
                shown.isEmpty() -> Text("Không tìm thấy kết quả")
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shown, key = { it.id }) { item ->
                        CalculationRow(
                            item = item,
                            onClick = { onItemClick(item) },
                            onLongClick = { toDelete = item }
                        )
                    }
                }
            }
        }

        // Clear History
        Button(
            onClick = { showClearDialog = true },
            enabled = items.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = AppBlueDark),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) { Text("Clear History", fontSize = 16.sp) }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryPreview() {
    // Dữ liệu mẫu CHỈ dùng cho Preview, không dùng trong app thật
    val sample = listOf(
        Calculation(1, 12.0, 3.0, Operation.MULTIPLY, 36.0, System.currentTimeMillis()),
        Calculation(2, 7.5, 2.0, Operation.DIVIDE, 3.75, System.currentTimeMillis()),
        Calculation(3, -4.0, 9.0, Operation.ADD, 5.0, System.currentTimeMillis()),
        Calculation(4, 100.0, 25.5, Operation.SUBTRACT, 74.5, System.currentTimeMillis())
    )
    MaterialTheme {
        Scaffold(topBar = { AppHeader(subtitle = "HistoryActivity") }) { innerPadding ->
            HistoryScreen(items = sample, modifier = Modifier.padding(innerPadding))
        }
    }
}