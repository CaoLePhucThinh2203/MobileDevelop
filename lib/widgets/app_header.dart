import 'package:flutter/material.dart';

// Hai màu xanh nước biển dùng chung cho cả app (giống Lab 3)
const appBlue = Color(0xFF1E88E5);
const appBlueDark = Color(0xFF0D47A1);

/// Thanh tiêu đề xanh dùng chung, dòng phụ đổi theo màn hình.
class AppHeader extends StatelessWidget implements PreferredSizeWidget {
  const AppHeader({super.key, required this.subtitle});

  final String subtitle;

  @override
  Size get preferredSize => const Size.fromHeight(84);

  @override
  Widget build(BuildContext context) {
    return AppBar(
      toolbarHeight: 84,
      backgroundColor: appBlue,
      foregroundColor: Colors.white,
      titleSpacing: 16,
      title: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text(
            'Smart Calculator',
            style: TextStyle(
              color: Colors.white,
              fontSize: 26,
              fontWeight: FontWeight.bold,
            ),
          ),
          Text(
            subtitle,
            style: TextStyle(
              color: Colors.white.withValues(alpha: 0.85),
              fontSize: 14,
            ),
          ),
        ],
      ),
    );
  }
}
