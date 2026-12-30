import 'package:flutter/foundation.dart';

import '../models/calculation.dart';

sealed class CalcOutcome {
  const CalcOutcome();
}

class CalcSuccess extends CalcOutcome {
  const CalcSuccess(this.calculation);
  final Calculation calculation;
}

class CalcError extends CalcOutcome {
  const CalcError(this.message);
  final String message;
}

class CalculatorStore extends ChangeNotifier {
  List<Calculation> _history = const [];
  int _nextId = 1;

  List<Calculation> get history => _history;

  CalcOutcome calculate(String aText, String bText, Operation op) {
    if (aText.trim().isEmpty || bText.trim().isEmpty) {
      return const CalcError('Vui lòng nhập đủ cả hai số');
    }
    final a = double.tryParse(aText.trim().replaceAll(',', '.'));
    final b = double.tryParse(bText.trim().replaceAll(',', '.'));
    if (a == null || b == null || !a.isFinite || !b.isFinite) {
      return const CalcError('Số không hợp lệ');
    }
    if (op == Operation.divide && b == 0) {
      return const CalcError('Không thể chia cho 0');
    }

    final result = switch (op) {
      Operation.add => a + b,
      Operation.subtract => a - b,
      Operation.multiply => a * b,
      Operation.divide => a / b,
    };
    if (!result.isFinite) {
      return const CalcError('Kết quả quá lớn hoặc không hợp lệ');
    }

    final calc = Calculation(
      id: _nextId++,
      numberA: a,
      numberB: b,
      operation: op,
      result: result,
      timestamp: DateTime.now(),
    );
    _history = [calc, ..._history];
    notifyListeners();
    return CalcSuccess(calc);
  }

  Calculation? find(int id) {
    for (final c in _history) {
      if (c.id == id) return c;
    }
    return null;
  }

  void delete(int id) {
    _history = _history.where((c) => c.id != id).toList();
    notifyListeners();
  }

  void clearAll() {
    _history = const [];
    notifyListeners();
  }
}
