import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:lab41_calculator_flutter/main.dart';
import 'package:lab41_calculator_flutter/state/calculator_store.dart';

// Các ca kiểm thử trong mục 8 của đề
Future<void> calc(WidgetTester t, String a, String op, String b) async {
  await t.enterText(find.byType(TextField).at(0), a);
  await t.enterText(find.byType(TextField).at(1), b);
  await t.tap(find.text(op).first);
  await t.tap(find.text('Calculate'));
  await t.pump();
}

void main() {
  testWidgets('Tính toán, kiểm tra lỗi, lịch sử, Reuse, Delete', (t) async {
    await t.binding.setSurfaceSize(const Size(420, 1400));
    final store = CalculatorStore();
    await t.pumpWidget(SmartCalculatorApp(store: store));

    await calc(t, '10', '+', '5');
    expect(store.history.first.result, 15);
    await calc(t, '10', '−', '5');
    expect(store.history.first.result, 5);
    await calc(t, '10', '×', '5');
    expect(store.history.first.result, 50);
    await calc(t, '10', '÷', '4');
    expect(store.history.first.result, 2.5);
    await calc(t, '-3', '+', '1.5');
    expect(store.history.first.result, -1.5);
    expect(store.history.length, 5);

    await calc(t, '', '+', '5');
    expect(find.text('Vui lòng nhập đủ cả hai số'), findsOneWidget);
    await calc(t, '-', '+', '5');
    expect(find.text('Số không hợp lệ'), findsOneWidget);
    await calc(t, '10', '÷', '0');
    expect(find.text('Không thể chia cho 0'), findsOneWidget);
    expect(store.history.length, 5); // lỗi thì không thêm bản ghi

    // Reset giữ lịch sử
    await t.tap(find.text('Reset'));
    await t.pump();
    expect(store.history.length, 5);

    // Calculator → History: đủ 5 bản ghi
    await t.tap(find.text('View History'));
    await t.pumpAndSettle();
    expect(find.text('5 records'), findsOneWidget);

    // History → Detail → Delete (xác nhận) → quay lại History còn 4
    await t.tap(find.text('10 × 5'));
    await t.pumpAndSettle();
    expect(find.text('DetailActivity'), findsOneWidget);
    await t.tap(find.text('Delete calculation'));
    await t.pumpAndSettle();
    await t.tap(find.text('Xóa'));
    await t.pumpAndSettle();
    expect(find.text('HistoryActivity'), findsOneWidget);
    expect(find.text('4 records'), findsOneWidget);

    // History → Detail → Reuse → về Calculator, ô nhập được điền lại
    await t.tap(find.text('-3 + 1.5'));
    await t.pumpAndSettle();
    await t.tap(find.text('Reuse calculation'));
    await t.pumpAndSettle();
    expect(find.text('MainActivity'), findsOneWidget);
    final a = t.widget<TextField>(find.byType(TextField).at(0));
    expect(a.controller!.text, '-3');
    expect(store.history.length, 4); // Reuse không thêm bản ghi
  });
}
