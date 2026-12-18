package com.example.lab32_calculator_jetpackcompose.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.lab32_calculator_jetpackcompose.model.Calculation
import com.example.lab32_calculator_jetpackcompose.model.Operation

sealed interface CalcOutcome {
    data class Success(val calculation: Calculation) : CalcOutcome
    data class Error(val message: String) : CalcOutcome
}

class CalculatorViewModel : ViewModel() {

    // Nguồn dữ liệu DUY NHẤT của lịch sử (mới nhất đứng đầu)
    var history by mutableStateOf<List<Calculation>>(emptyList())
        private set

    // Yêu cầu "Reuse" từ màn Detail, màn Calculator sẽ đọc và xóa đi
    var reuseRequest by mutableStateOf<Calculation?>(null)
        private set

    private var nextId = 1L

    fun calculate(aText: String, bText: String, op: Operation): CalcOutcome {
        if (aText.isBlank() || bText.isBlank()) {
            return CalcOutcome.Error("Vui lòng nhập đủ cả hai số")
        }
        val a = aText.trim().replace(',', '.').toDoubleOrNull()
        val b = bText.trim().replace(',', '.').toDoubleOrNull()
        if (a == null || b == null || !a.isFinite() || !b.isFinite()) {
            return CalcOutcome.Error("Số không hợp lệ")
        }
        if (op == Operation.DIVIDE && b == 0.0) {
            return CalcOutcome.Error("Không thể chia cho 0")
        }

        val result = when (op) {
            Operation.ADD -> a + b
            Operation.SUBTRACT -> a - b
            Operation.MULTIPLY -> a * b
            Operation.DIVIDE -> a / b
        }
        if (!result.isFinite()) {
            return CalcOutcome.Error("Kết quả quá lớn hoặc không hợp lệ")
        }

        val calc = Calculation(
            id = nextId++,
            numberA = a,
            numberB = b,
            operation = op,
            result = result,
            timestamp = System.currentTimeMillis()
        )
        history = listOf(calc) + history
        return CalcOutcome.Success(calc)
    }

    fun find(id: Long): Calculation? = history.find { it.id == id }

    fun delete(id: Long) {
        history = history.filterNot { it.id == id }
    }

    fun clearAll() {
        history = emptyList()
    }

    fun requestReuse(item: Calculation) {
        reuseRequest = item
    }

    fun consumeReuse() {
        reuseRequest = null
    }
}