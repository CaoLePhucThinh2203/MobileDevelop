import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../models/calculation.dart';
import '../state/calculator_store.dart';
import '../widgets/app_header.dart';
import '../widgets/calculation_tile.dart';
import 'detail_screen.dart';
import 'history_screen.dart';

class CalculatorScreen extends StatefulWidget {
  const CalculatorScreen({super.key, required this.store});
  final CalculatorStore store;

  @override
  State<CalculatorScreen> createState() => _CalculatorScreenState();
}

class _CalculatorScreenState extends State<CalculatorScreen> {
  final _inputA = TextEditingController();
  final _inputB = TextEditingController();
  Operation _operation = Operation.add;
  String _resultText = '';
  bool _isError = false;

  @override
  void dispose() {
    _inputA.dispose();
    _inputB.dispose();
    super.dispose();
  }

  /// Ẩn bàn phím (bỏ con trỏ khỏi ô nhập).
  void _hideKeyboard() => FocusManager.instance.primaryFocus?.unfocus();

  void _calculate() {
    _hideKeyboard();
    final outcome = widget.store.calculate(
      _inputA.text,
      _inputB.text,
      _operation,
    );
    setState(() {
      switch (outcome) {
        case CalcSuccess(:final calculation):
          _resultText = formatNumber(calculation.result);
          _isError = false;
        case CalcError(:final message):
          _resultText = message;
          _isError = true;
      }
    });
  }

  /// Reset chỉ xóa ô nhập và kết quả, KHÔNG xóa lịch sử.
  void _resetInputs() {
    setState(() {
      _inputA.clear();
      _inputB.clear();
      _resultText = '';
      _isError = false;
    });
  }

  // ----- Điều hướng: await Navigator.push để nhận kết quả trả về -----
  Future<void> _openHistory() async {
    _hideKeyboard();
    final result = await Navigator.push<DetailResult>(
      context,
      MaterialPageRoute(builder: (_) => HistoryScreen(store: widget.store)),
    );
    _handleDetailResult(result);
  }

  Future<void> _openDetail(Calculation item) async {
    _hideKeyboard();
    final result = await Navigator.push<DetailResult>(
      context,
      MaterialPageRoute(
        builder: (_) => DetailScreen(store: widget.store, id: item.id),
      ),
    );
    _handleDetailResult(result);
  }

  void _handleDetailResult(DetailResult? result) {
    _hideKeyboard();
    if (result == null || !mounted) return;
    final item = result.item;
    switch (result.action) {
      case DetailAction.delete:
        widget.store.delete(item.id);
      case DetailAction.reuse:
        // Reuse: điền lại ô nhập và phép toán, KHÔNG thêm bản ghi mới
        setState(() {
          _inputA.text = formatNumber(item.numberA);
          _inputB.text = formatNumber(item.numberB);
          _operation = item.operation;
          _resultText = '';
          _isError = false;
        });
    }
  }

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;

    return Scaffold(
      appBar: const AppHeader(subtitle: 'MainActivity'),
      body: Column(
        children: [
          Expanded(
            child: ListView(
              padding: const EdgeInsets.all(16),
              children: [
                // 1. First number
                const _Label('First number'),
                _NumberField(controller: _inputA),

                // 2. Second number
                const SizedBox(height: 12),
                const _Label('Second number'),
                _NumberField(controller: _inputB),

                // 3. Bốn ô phép toán
                const SizedBox(height: 12),
                Row(
                  children: [
                    for (final op in Operation.values) ...[
                      if (op != Operation.add) const SizedBox(width: 8),
                      Expanded(
                        child: _OperationBox(
                          op: op,
                          selected: op == _operation,
                          onTap: () => setState(() => _operation = op),
                        ),
                      ),
                    ],
                  ],
                ),

                // 4. Calculate
                const SizedBox(height: 8),
                ElevatedButton(
                  onPressed: _calculate,
                  style: ElevatedButton.styleFrom(
                    backgroundColor: appBlueDark,
                    foregroundColor: Colors.white,
                    minimumSize: const Size.fromHeight(52),
                  ),
                  child: const Text(
                    'Calculate',
                    style: TextStyle(fontSize: 18),
                  ),
                ),

                // 5. Ô kết quả: 2 dòng
                const SizedBox(height: 8),
                Container(
                  padding: const EdgeInsets.all(16),
                  decoration: BoxDecoration(
                    color: scheme.surfaceContainerHighest,
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const Text(
                        'RESULT',
                        style: TextStyle(
                          fontSize: 12,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      Text(
                        _resultText.isEmpty ? '0' : _resultText,
                        style: TextStyle(
                          fontSize: _isError ? 18 : 32,
                          fontWeight: FontWeight.bold,
                          color: _isError ? scheme.error : null,
                        ),
                      ),
                    ],
                  ),
                ),

                // 6. Lịch sử gần đây: ListView.builder theo dữ liệu động (Task 3)
                const SizedBox(height: 8),
                _Section(
                  title: 'History',
                  height: 280,
                  child: ListenableBuilder(
                    listenable: widget.store,
                    builder: (context, _) {
                      final recent = widget.store.history.take(10).toList();
                      if (recent.isEmpty) {
                        return const Center(
                          child: Text('Chưa có phép tính nào'),
                        );
                      }
                      return ListView.builder(
                        itemCount: recent.length,
                        itemBuilder: (context, i) => Padding(
                          key: ValueKey(recent[i].id),
                          padding: const EdgeInsets.only(bottom: 8),
                          child: CalculationTile(
                            item: recent[i],
                            onTap: () =>
                                _openDetail(recent[i]), // Calculator → Detail
                          ),
                        ),
                      );
                    },
                  ),
                ),

                // 7. Phép toán được hỗ trợ: ListView(children:) cố định (Task 3)
                const SizedBox(height: 8),
                _Section(
                  title: 'Supported operations',
                  height: 200,
                  child: ListView(
                    children: [
                      for (final op in Operation.values)
                        Padding(
                          padding: const EdgeInsets.symmetric(vertical: 6),
                          child: Row(
                            children: [
                              SizedBox(
                                width: 24,
                                child: Text(
                                  op.symbol,
                                  style: const TextStyle(
                                    fontSize: 18,
                                    fontWeight: FontWeight.bold,
                                  ),
                                ),
                              ),
                              const SizedBox(width: 12),
                              Text(op.label),
                            ],
                          ),
                        ),
                    ],
                  ),
                ),
              ],
            ),
          ),

          // Footer: Reset và View History
          SafeArea(
            top: false,
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
              child: Row(
                children: [
                  Expanded(
                    child: OutlinedButton(
                      onPressed: _resetInputs,
                      style: OutlinedButton.styleFrom(
                        minimumSize: const Size.fromHeight(52),
                      ),
                      child: const Text('Reset'),
                    ),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: ElevatedButton(
                      onPressed: _openHistory,
                      style: ElevatedButton.styleFrom(
                        minimumSize: const Size.fromHeight(52),
                      ),
                      child: const Text('View History'),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _Label extends StatelessWidget {
  const _Label(this.text);
  final String text;

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.only(bottom: 8),
    child: Text(text, style: const TextStyle(fontWeight: FontWeight.w500)),
  );
}

class _NumberField extends StatelessWidget {
  const _NumberField({required this.controller});
  final TextEditingController controller;

  @override
  Widget build(BuildContext context) {
    return TextField(
      controller: controller,
      keyboardType: const TextInputType.numberWithOptions(
        signed: true,
        decimal: true,
      ),
      // Chỉ cho gõ chữ số, dấu trừ, dấu chấm, dấu phẩy
      inputFormatters: [
        FilteringTextInputFormatter.allow(RegExp(r'[0-9.,\-]')),
      ],
      decoration: const InputDecoration(border: OutlineInputBorder()),
    );
  }
}

class _OperationBox extends StatelessWidget {
  const _OperationBox({
    required this.op,
    required this.selected,
    required this.onTap,
  });

  final Operation op;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: selected ? appBlueDark : appBlue,
      borderRadius: BorderRadius.circular(8),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: SizedBox(
          height: 56,
          child: Center(
            child: Text(
              op.symbol,
              style: const TextStyle(
                color: Colors.white,
                fontSize: 24,
                fontWeight: FontWeight.bold,
              ),
            ),
          ),
        ),
      ),
    );
  }
}

/// Khung viền bo góc có tiêu đề, chiều cao cố định, danh sách bên trong tự cuộn.
class _Section extends StatelessWidget {
  const _Section({
    required this.title,
    required this.height,
    required this.child,
  });

  final String title;
  final double height;
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Container(
      height: height,
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        border: Border.all(color: Theme.of(context).colorScheme.outline),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(title, style: const TextStyle(fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Expanded(child: child),
        ],
      ),
    );
  }
}
