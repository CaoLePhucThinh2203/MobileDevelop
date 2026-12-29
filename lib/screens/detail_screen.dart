import 'package:flutter/material.dart';
import 'package:share_plus/share_plus.dart';
import 'package:url_launcher/url_launcher.dart';

import '../models/calculation.dart';
import '../state/calculator_store.dart';
import '../widgets/app_header.dart';
import '../widgets/confirm_dialog.dart';

/// Hành động màn Detail trả về cho màn đã mở nó (qua Navigator.pop).
enum DetailAction { reuse, delete }

class DetailResult {
  const DetailResult(this.action, this.item);
  final DetailAction action;
  final Calculation item;
}

/// Trang tài liệu của từng phép toán, mở bằng trình duyệt.
const referenceUrls = {
  Operation.add: 'https://en.wikipedia.org/wiki/Addition',
  Operation.subtract: 'https://en.wikipedia.org/wiki/Subtraction',
  Operation.multiply: 'https://en.wikipedia.org/wiki/Multiplication',
  Operation.divide: 'https://en.wikipedia.org/wiki/Division_(mathematics)',
};

class DetailScreen extends StatelessWidget {
  const DetailScreen({super.key, required this.store, required this.id});

  final CalculatorStore store;
  final int id; // chỉ nhận ID, rồi tra bản ghi thật trong store

  void _toast(BuildContext context, String text) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(content: Text(text)));
  }

  Future<void> _share(BuildContext context, Calculation item) async {
    try {
      final result = await SharePlus.instance.share(
        ShareParams(
          text: '${item.expression} = ${formatNumber(item.result)}',
          subject: 'Kết quả phép tính',
          title: 'Chia sẻ kết quả',
        ),
      );
      if (result.status == ShareResultStatus.unavailable && context.mounted) {
        _toast(context, 'Không có ứng dụng nào để chia sẻ');
      }
    } catch (_) {
      if (context.mounted) _toast(context, 'Chia sẻ thất bại');
    }
  }

  Future<void> _openReference(BuildContext context, Operation op) async {
    try {
      final ok = await launchUrl(
        Uri.parse(referenceUrls[op]!),
        mode: LaunchMode.externalApplication,
      );
      if (!ok && context.mounted) _toast(context, 'Không tìm thấy trình duyệt');
    } catch (_) {
      if (context.mounted) _toast(context, 'Không mở được trang tài liệu');
    }
  }

  Future<void> _delete(BuildContext context, Calculation item) async {
    final ok = await showConfirmDialog(
      context,
      title: 'Xóa phép tính?',
      message: '${item.expression} = ${formatNumber(item.result)}',
    );
    if (ok && context.mounted) {
      Navigator.pop(context, DetailResult(DetailAction.delete, item));
    }
  }

  @override
  Widget build(BuildContext context) {
    final item = store.find(id);

    return Scaffold(
      appBar: const AppHeader(subtitle: 'DetailActivity'),
      body: item == null
          ? const Center(child: Text('Phép tính này không còn tồn tại'))
          : Column(
              children: [
                // Vùng nội dung: cuộn được, chiếm hết phần còn lại
                Expanded(
                  child: ListView(
                    padding: const EdgeInsets.all(16),
                    children: [
                      // Khối lớn: phép tính + kết quả
                      Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 16,
                          vertical: 28,
                        ),
                        decoration: BoxDecoration(
                          color: appBlue,
                          borderRadius: BorderRadius.circular(12),
                        ),
                        child: Column(
                          children: [
                            Text(
                              item.expression,
                              textAlign: TextAlign.center,
                              style: TextStyle(
                                color: Colors.white.withValues(alpha: 0.9),
                                fontSize: 22,
                              ),
                            ),
                            const SizedBox(height: 4),
                            Text(
                              formatNumber(item.result),
                              textAlign: TextAlign.center,
                              style: const TextStyle(
                                color: Colors.white,
                                fontSize: 44,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(height: 12),
                      // Các dòng thông tin
                      _InfoRow('First number', formatNumber(item.numberA)),
                      _InfoRow('Second number', formatNumber(item.numberB)),
                      _InfoRow(
                        'Operation',
                        item.operation.label,
                        onTap: () => _openReference(context, item.operation),
                      ),
                      _InfoRow(
                        'Time',
                        formatTime(item.timestamp),
                        showDivider: false,
                      ),
                    ],
                  ),
                ),

                // Footer: 3 nút kéo dài ngang
                SafeArea(
                  top: false,
                  child: Padding(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 16,
                      vertical: 12,
                    ),
                    child: Column(
                      children: [
                        _FooterButton(
                          text: 'Reuse calculation',
                          color: appBlueDark,
                          onPressed: () => Navigator.pop(
                            context,
                            DetailResult(DetailAction.reuse, item),
                          ),
                        ),
                        const SizedBox(height: 8),
                        _FooterButton(
                          text: 'Share result',
                          color: appBlue,
                          onPressed: () => _share(context, item),
                        ),
                        const SizedBox(height: 8),
                        _FooterButton(
                          text: 'Delete calculation',
                          color: Theme.of(context).colorScheme.error,
                          onPressed: () => _delete(context, item),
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

class _FooterButton extends StatelessWidget {
  const _FooterButton({
    required this.text,
    required this.color,
    required this.onPressed,
  });

  final String text;
  final Color color;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return ElevatedButton(
      onPressed: onPressed,
      style: ElevatedButton.styleFrom(
        backgroundColor: color,
        foregroundColor: Colors.white,
        minimumSize: const Size.fromHeight(52),
      ),
      child: Text(text, style: const TextStyle(fontSize: 16)),
    );
  }
}

class _InfoRow extends StatelessWidget {
  const _InfoRow(this.label, this.value, {this.showDivider = true, this.onTap});

  final String label;
  final String value;
  final bool showDivider;
  final VoidCallback? onTap; // có onTap thì hiện icon mở link và tô xanh

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        InkWell(
          onTap: onTap,
          child: Padding(
            padding: const EdgeInsets.symmetric(vertical: 12),
            child: Row(
              children: [
                Text(label, style: const TextStyle(fontSize: 16)),
                const SizedBox(width: 12),
                // Giá trị nằm sát bên phải, dài quá thì tự xuống dòng
                Expanded(
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.end,
                    children: [
                      Flexible(
                        child: Text(
                          value,
                          textAlign: TextAlign.right,
                          style: TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.bold,
                            color: onTap != null ? appBlue : null,
                          ),
                        ),
                      ),
                      if (onTap != null) ...[
                        const SizedBox(width: 4),
                        const Icon(Icons.open_in_new, size: 18, color: appBlue),
                      ],
                    ],
                  ),
                ),
              ],
            ),
          ),
        ),
        if (showDivider) const Divider(height: 1),
      ],
    );
  }
}
