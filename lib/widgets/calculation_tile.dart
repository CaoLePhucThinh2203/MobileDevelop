import 'package:flutter/material.dart';

import '../models/calculation.dart';
import 'app_header.dart';

/// Một dòng lịch sử tùy chỉnh (giống CalculationRow ở Lab 3):
/// trái là dấu phép toán, giữa là phép tính + thời gian, phải là kết quả.
class CalculationTile extends StatelessWidget {
  const CalculationTile({
    super.key,
    required this.item,
    this.onTap,
    this.onLongPress,
  });

  final Calculation item;
  final VoidCallback? onTap;
  final VoidCallback? onLongPress;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: Theme.of(context).colorScheme.surfaceContainerHighest,
      borderRadius: BorderRadius.circular(12),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        onLongPress: onLongPress,
        child: Padding(
          padding: const EdgeInsets.all(12),
          child: Row(
            children: [
              // Trái: dấu phép toán
              Container(
                width: 44,
                height: 44,
                alignment: Alignment.center,
                decoration: BoxDecoration(
                  color: appBlue,
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Text(
                  item.operation.symbol,
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 22,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
              const SizedBox(width: 12),
              // Giữa: 2 dòng (phép tính, thời gian)
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      item.expression,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(fontWeight: FontWeight.bold),
                    ),
                    Text(
                      formatTime(item.timestamp),
                      style: const TextStyle(fontSize: 12),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              // Phải: kết quả
              ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 120),
                child: Text(
                  '= ${formatNumber(item.result)}',
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
