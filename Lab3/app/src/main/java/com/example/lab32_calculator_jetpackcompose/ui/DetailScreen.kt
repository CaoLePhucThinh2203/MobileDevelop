package com.example.lab32_calculator_jetpackcompose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.lab32_calculator_jetpackcompose.model.Calculation
import com.example.lab32_calculator_jetpackcompose.model.Operation
import com.example.lab32_calculator_jetpackcompose.model.expression
import com.example.lab32_calculator_jetpackcompose.model.formatNumber
import com.example.lab32_calculator_jetpackcompose.model.formatTime

@Composable
fun DetailScreen(
    item: Calculation,
    modifier: Modifier = Modifier,
    onReuse: () -> Unit = {},
    onShare: () -> Unit = {},
    onDelete: () -> Unit = {},
    onOpenReference: () -> Unit = {}
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Xóa phép tính?",
            message = "${item.expression} = ${formatNumber(item.result)}",
            onConfirm = { showDeleteDialog = false; onDelete() },
            onDismiss = { showDeleteDialog = false }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {

        // Vùng nội dung: cuộn được, chiếm hết phần còn lại
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Khối lớn: phép tính + kết quả
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppBlue)
                    .padding(horizontal = 16.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.expression,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 22.sp
                )
                Text(
                    text = formatNumber(item.result),
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Các dòng thông tin
            InfoRow("First number", formatNumber(item.numberA))
            InfoRow("Second number", formatNumber(item.numberB))
            InfoRow("Operation", item.operation.label, onClick = onOpenReference)
            InfoRow("Time", formatTime(item.timestamp), showDivider = false)
        }

        // Footer: 3 nút kéo dài ngang
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onReuse,
                colors = ButtonDefaults.buttonColors(containerColor = AppBlueDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Reuse calculation", fontSize = 16.sp) }

            Button(
                onClick = onShare,
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Share result", fontSize = 16.sp) }

            Button(
                onClick = { showDeleteDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) { Text("Delete calculation", fontSize = 16.sp) }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    showDivider: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 16.sp)
            Text(
                text = if (onClick != null) "$value ↗" else value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (onClick != null) AppBlue else Color.Unspecified
            )
        }
        if (showDivider) {
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailPreview() {
    // Dữ liệu mẫu CHỈ dùng cho Preview, không dùng trong app thật
    val sample = Calculation(1, 25.0, 15.0, Operation.ADD, 40.0, System.currentTimeMillis())
    MaterialTheme {
        Scaffold(topBar = { AppHeader(subtitle = "DetailActivity") }) { innerPadding ->
            DetailScreen(item = sample, modifier = Modifier.padding(innerPadding))
        }
    }
}