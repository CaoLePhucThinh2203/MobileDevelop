/// Các phép toán được hỗ trợ (dữ liệu tĩnh của app).
enum Operation {
  add('+', 'Addition'),
  subtract('−', 'Subtraction'),
  multiply('×', 'Multiplication'),
  divide('÷', 'Division');

  const Operation(this.symbol, this.label);

  final String symbol;
  final String label;
}

/// Một bản ghi phép tính. Số lưu dạng double, chỉ định dạng khi hiển thị.
class Calculation {
  const Calculation({
    required this.id,
    required this.numberA,
    required this.numberB,
    required this.operation,
    required this.result,
    required this.timestamp,
  });

  final int id;
  final double numberA;
  final double numberB;
  final Operation operation;
  final double result;
  final DateTime timestamp;

  String get expression =>
      '${formatNumber(numberA)} ${operation.symbol} ${formatNumber(numberB)}';
}

/// 15.0 -> "15", 2.5 -> "2.5", 0.1 + 0.2 -> "0.3"
String formatNumber(double d) {
  if (d == d.roundToDouble() && d.abs() < 1e15) return d.toStringAsFixed(0);
  return d
      .toStringAsFixed(10)
      .replaceFirst(RegExp(r'0+$'), '')
      .replaceFirst(RegExp(r'\.$'), '');
}

/// DateTime -> "09:30 28/12/2026"
String formatTime(DateTime t) {
  String two(int n) => n.toString().padLeft(2, '0');
  return '${two(t.hour)}:${two(t.minute)} ${two(t.day)}/${two(t.month)}/${t.year}';
}
