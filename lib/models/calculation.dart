enum Operation {
  add('+', 'Addition'),
  subtract('−', 'Subtraction'),
  multiply('×', 'Multiplication'),
  divide('÷', 'Division');

  const Operation(this.symbol, this.label);

  final String symbol;
  final String label;
}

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

String formatNumber(double d) {
  if (d == d.roundToDouble() && d.abs() < 1e15) return d.toStringAsFixed(0);
  return d
      .toStringAsFixed(10)
      .replaceFirst(RegExp(r'0+$'), '')
      .replaceFirst(RegExp(r'\.$'), '');
}

String formatTime(DateTime t) {
  String two(int n) => n.toString().padLeft(2, '0');
  return '${two(t.hour)}:${two(t.minute)} ${two(t.day)}/${two(t.month)}/${t.year}';
}
