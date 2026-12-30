import 'package:flutter/material.dart';

import '../models/calculation.dart';
import '../state/calculator_store.dart';
import '../widgets/app_header.dart';
import '../widgets/calculation_tile.dart';
import '../widgets/confirm_dialog.dart';
import 'detail_screen.dart';

enum SortOrder {
  newest('Mới nhất'),
  oldest('Cũ nhất'),
  resultHigh('Kết quả ↓'),
  resultLow('Kết quả ↑');

  const SortOrder(this.label);
  final String label;
}

class HistoryScreen extends StatefulWidget {
  const HistoryScreen({super.key, required this.store});
  final CalculatorStore store;

  @override
  State<HistoryScreen> createState() => _HistoryScreenState();
}

class _HistoryScreenState extends State<HistoryScreen> {
  String _query = '';
  SortOrder _sort = SortOrder.newest;

  List<Calculation> _shown(List<Calculation> items) {
    final q = _query.trim().toLowerCase();
    final list = q.isEmpty
        ? [...items]
        : items
              .where(
                (c) =>
                    c.expression.toLowerCase().contains(q) ||
                    formatNumber(c.result).contains(q),
              )
              .toList();
    switch (_sort) {
      case SortOrder.newest:
        list.sort((a, b) => b.id.compareTo(a.id));
      case SortOrder.oldest:
        list.sort((a, b) => a.id.compareTo(b.id));
      case SortOrder.resultHigh:
        list.sort((a, b) => b.result.compareTo(a.result));
      case SortOrder.resultLow:
        list.sort((a, b) => a.result.compareTo(b.result));
    }
    return list;
  }

  Future<void> _openDetail(Calculation item) async {
    final result = await Navigator.push<DetailResult>(
      context,
      MaterialPageRoute(
        builder: (_) => DetailScreen(store: widget.store, id: item.id),
      ),
    );
    if (result == null || !mounted) return;
    if (result.action == DetailAction.delete) {
      widget.store.delete(result.item.id);
    } else {
      Navigator.pop(context, result);
    }
  }

  Future<void> _confirmDelete(Calculation item) async {
    final ok = await showConfirmDialog(
      context,
      title: 'Xóa phép tính?',
      message: '${item.expression} = ${formatNumber(item.result)}',
    );
    if (ok) widget.store.delete(item.id);
  }

  Future<void> _confirmClear() async {
    final ok = await showConfirmDialog(
      context,
      title: 'Xóa toàn bộ lịch sử?',
      message: 'Tất cả ${widget.store.history.length} phép tính sẽ bị xóa.',
    );
    if (ok) widget.store.clearAll();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: const AppHeader(subtitle: 'HistoryActivity'),
      body: ListenableBuilder(
        listenable: widget.store,
        builder: (context, _) {
          final items = widget.store.history;
          final shown = _shown(items);
          return SafeArea(
            top: false,
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      const Expanded(
                        child: Text(
                          'Custom Listview',
                          overflow: TextOverflow.ellipsis,
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                      ),
                      Text(
                        '${shown.length} records',
                        style: const TextStyle(fontSize: 14),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),

                  Row(
                    children: [
                      Expanded(
                        child: TextField(
                          decoration: const InputDecoration(
                            labelText: 'Search',
                            border: OutlineInputBorder(),
                          ),
                          onChanged: (v) => setState(() => _query = v),
                        ),
                      ),
                      const SizedBox(width: 8),
                      OutlinedButton(
                        onPressed: () => setState(
                          () => _sort =
                              SortOrder.values[(_sort.index + 1) %
                                  SortOrder.values.length],
                        ),
                        child: Text(_sort.label),
                      ),
                    ],
                  ),
                  const SizedBox(height: 12),

                  Expanded(
                    child: items.isEmpty
                        ? const Center(child: Text('Chưa có phép tính nào'))
                        : shown.isEmpty
                        ? const Center(child: Text('Không tìm thấy kết quả'))
                        : ListView.builder(
                            itemCount: shown.length,
                            itemBuilder: (context, i) => Padding(
                              key: ValueKey(shown[i].id),
                              padding: const EdgeInsets.only(bottom: 8),
                              child: CalculationTile(
                                item: shown[i],
                                onTap: () => _openDetail(shown[i]),
                                onLongPress: () => _confirmDelete(shown[i]),
                              ),
                            ),
                          ),
                  ),
                  const SizedBox(height: 12),

                  ElevatedButton(
                    onPressed: items.isEmpty ? null : _confirmClear,
                    style: ElevatedButton.styleFrom(
                      backgroundColor: appBlueDark,
                      foregroundColor: Colors.white,
                      minimumSize: const Size.fromHeight(52),
                    ),
                    child: const Text(
                      'Clear History',
                      style: TextStyle(fontSize: 16),
                    ),
                  ),
                ],
              ),
            ),
          );
        },
      ),
    );
  }
}
