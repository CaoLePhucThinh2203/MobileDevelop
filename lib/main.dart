import 'package:flutter/material.dart';

import 'screens/calculator_screen.dart';
import 'state/calculator_store.dart';
import 'widgets/app_header.dart';

void main() {
  // Tạo DUY NHẤT một store ở gốc app, dùng chung cho cả 3 màn hình
  runApp(SmartCalculatorApp(store: CalculatorStore()));
}

class SmartCalculatorApp extends StatelessWidget {
  const SmartCalculatorApp({super.key, required this.store});
  final CalculatorStore store;

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Smart Calculator',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(colorScheme: ColorScheme.fromSeed(seedColor: appBlue)),
      home: CalculatorScreen(store: store),
    );
  }
}
