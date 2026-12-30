# Lab 4.1 – Flutter Smart Calculator

- **Họ tên:** Cao Le Phuc Thinh
- **MSSV:** 24090024

Ứng dụng **Smart Calculator** viết bằng **Dart + Flutter**. Đây là bản dựa trên của Lab 3.2 (Jetpack Compose), giữ nguyên giao diện và chức năng nhưng dùng framework đa nền tảng. Người dùng nhập hai số, chọn phép toán (+, −, ×, ÷) và bấm **Calculate**. Mỗi phép tính hợp lệ được lưu vào lịch sử. Từ lịch sử có thể xem chi tiết, dùng lại (Reuse), xóa, chia sẻ, tìm kiếm và sắp xếp. App có 3 màn hình **Calculator**, **History** và **Detail**, chuyển qua lại bằng `Navigator`.

| Yêu cầu của đề | Có trong ứng dụng | Mục |
|---|---|---|
| 1. Giao diện | `Scaffold`, `Column`, `Row`, `Expanded`, `TextField`, `ElevatedButton` | [3.1](#31-giao-diện-và-các-phép-toán) |
| 2. Tính toán và kiểm tra dữ liệu | `StatefulWidget`, `TextEditingController`, `setState`, `double.tryParse` | [3.2](#32-kiểm-tra-dữ-liệu-validation) |
| 3. Danh sách tĩnh và động | `ListView(children:)` và `ListView.builder` | [3.3](#33-danh-sách-tĩnh-động-và-tùy-chỉnh) |
| 4. Danh sách tùy chỉnh | Widget `CalculationTile` có `onTap` / `onLongPress` | [3.3](#33-danh-sách-tĩnh-động-và-tùy-chỉnh) |
| 5. Điều hướng | `Navigator.push`, `MaterialPageRoute`, `Navigator.pop` | [3.4](#34-điều-hướng-navigation) |
| 6. State dùng chung, chia sẻ, mở trình duyệt | `CalculatorStore` (`ChangeNotifier`), `share_plus`, `url_launcher` | [3.5](#35-xóa-delete-và-dùng-lại-reuse), [3.6](#36-chia-sẻ-và-mở-trình-duyệt) |
| 7. Hai chức năng mở rộng | Tìm kiếm/lọc và sắp xếp | [3.7](#37-hai-chức-năng-mở-rộng) |

---

## 1. Hướng dẫn chạy

### 1.1 Yêu cầu

| Thành phần | Ghi chú |
|---|---|
| Flutter SDK | Bản stable (đã dùng **Flutter 3.50.2**, Dart 3.14) |
| Android Studio | Để có Android SDK, máy ảo và JDK đi kèm |
| Thiết bị chạy | Máy ảo **Medium Phone API 37.0** (bản đã dùng để chạy thử) hoặc điện thoại Android bật USB debugging |
| Mạng | Cần ở lần đầu để tải package và thư viện Gradle |
| Trình duyệt trên máy ảo | Cần để thử chức năng mở trang tài liệu |

Kiểm tra môi trường bằng:

```bash
flutter doctor
```

### 1.2 Chạy bằng dòng lệnh

```bash
git clone https://github.com/CaoLePhucThinh2203/Lab4.1_Flutter.git
cd <thư mục repo>
flutter pub get
flutter devices                 # xem id thiết bị, ví dụ emulator-5554
flutter run -d emulator-5554
```

Muốn tạo file APK:

```bash
flutter build apk --debug
# file: build/app/outputs/flutter-apk/app-debug.apk
```

Chạy kiểm tra:

```bash
flutter analyze
flutter test
```

### 1.3 Chạy bằng Android Studio / VS Code

1. Cài plugin **Flutter** (kèm Dart).
2. Mở thư mục project (thư mục chứa `pubspec.yaml`), chờ `pub get` chạy xong.
3. Chọn thiết bị ở thanh công cụ rồi bấm **Run ▶**. App mở ở màn **Calculator** (dòng phụ của header là `MainActivity`).

### 1.4 Ghi chú cấu hình Android

| File | Thay đổi | Lý do |
|---|---|---|
| `android/app/build.gradle.kts` | `ndkVersion = "30.0.16248370"` | Dùng NDK có sẵn trên máy thay cho bản 28.2 mà Flutter mặc định yêu cầu |
| `android/gradle.properties` | `kotlin.incremental=false` | Tránh lỗi *Could not close incremental caches* khi project và pub cache nằm ở hai ổ đĩa khác nhau |
| `android/app/src/main/AndroidManifest.xml` | Thêm `<queries>` cho intent `VIEW` + `https` | Android 11+ yêu cầu khai báo để `url_launcher` tìm được trình duyệt |

Nếu máy bạn có sẵn NDK khác, sửa hoặc xóa dòng `ndkVersion` cho phù hợp.

### 1.5 Cách dùng nhanh

1. Nhập **First number** và **Second number**, chọn một trong 4 ô phép toán, bấm **Calculate**.
2. Kết quả hiện ở ô **RESULT**, phép tính mới xuất hiện trong khối **History**.
3. Chạm một dòng lịch sử để xem chi tiết. Bấm **View History** để xem toàn bộ danh sách.
4. Ở màn Detail có **Reuse calculation**, **Share result**, **Delete calculation**. Chạm dòng **Operation** để mở trang tài liệu.

---

## 2. Cấu trúc project

```
lib/
├── main.dart                     MaterialApp, theme, tạo CalculatorStore dùng chung
├── models/
│   └── calculation.dart          Calculation, enum Operation, formatNumber, formatTime
├── state/
│   └── calculator_store.dart     Tính toán, kiểm tra lỗi, lịch sử chung (single source of truth)
├── screens/
│   ├── calculator_screen.dart    Màn hình tính toán
│   ├── history_screen.dart       Màn hình lịch sử (tìm kiếm, sắp xếp, xóa)
│   └── detail_screen.dart        Màn hình chi tiết (Reuse, Share, Delete, mở tài liệu)
└── widgets/
    ├── app_header.dart           Thanh tiêu đề xanh dùng chung (đổi dòng phụ theo màn hình)
    ├── calculation_tile.dart     Một dòng lịch sử tùy chỉnh
    └── confirm_dialog.dart       Hộp thoại xác nhận xóa
test/
└── widget_test.dart              Kiểm thử tính toán, lỗi, xóa, Reuse
```

### Mô hình dữ liệu

`Calculation` gồm `id` (duy nhất, tăng dần), `numberA`, `numberB`, `operation`, `result` và `timestamp`. Các số được lưu dạng `double` và chỉ định dạng thành chữ khi hiển thị, bằng `formatNumber` và `formatTime`.

### Thư viện sử dụng

| Package | Dùng cho |
|---|---|
| Flutter SDK (Material 3) | Giao diện, `Navigator`, `ChangeNotifier` |
| [`share_plus`](https://pub.dev/packages/share_plus) `^13.3.1` | Mở bảng chia sẻ của hệ điều hành |
| [`url_launcher`](https://pub.dev/packages/url_launcher) `^6.3.3` | Mở trang tài liệu trên trình duyệt |

---

## 3. Minh họa các yêu cầu

### 3.1 Giao diện và các phép toán

Màn Calculator dựng bằng `Scaffold` (header + body + hàng nút dưới cùng), dùng `Column`, `Row` và `Expanded`. Hai ô nhập là `TextField`, các nút là `ElevatedButton` / `OutlinedButton`. Phép toán được chọn bằng 4 ô xanh, ô đang chọn có màu đậm hơn.

| Phép toán | Ví dụ | Kết quả |
|---|---|---|
| Cộng (+) | 25 + 15 | 40 |
| Trừ (−) | 100 − 20 | 80 |
| Nhân (×) | 12 × 5 | 60 |
| Chia (÷) | 10 ÷ 4 | 2.5 |

| Calculator (10 ÷ 4 = 2.5) | Cuộn xuống (12 × 5 = 60) |
|---|---|
| ![Calculator](screenshots/calculator.png) | ![Danh sách tĩnh](screenshots/list-static.png) |

### 3.2 Kiểm tra dữ liệu (validation)

`CalculatorScreen` là một `StatefulWidget`. Hai ô nhập dùng `TextEditingController`. Khi bấm **Calculate**, chữ trong ô được đưa cho `CalculatorStore.calculate()`. Hàm này đổi dấu `,` thành `.` rồi dùng `double.tryParse` và `isFinite` để kiểm tra. Kết quả hoặc lỗi được hiển thị qua `setState`.

Ô nhập chỉ cho gõ chữ số, `-`, `.` và `,` (`FilteringTextInputFormatter`). Khi có lỗi, ô **RESULT** hiện thông báo màu đỏ và **không** thêm bản ghi vào lịch sử.

| Trường hợp | Thông báo |
|---|---|
| Một hoặc cả hai ô để trống | `Vui lòng nhập đủ cả hai số` |
| Nhập sai định dạng (ví dụ `-`, `5-3`, `1.2.3`) | `Số không hợp lệ` |
| Chia cho 0 | `Không thể chia cho 0` |
| Kết quả vô hạn hoặc NaN (ví dụ nhân hai số quá lớn) | `Kết quả quá lớn hoặc không hợp lệ` |

Hỗ trợ **số âm** (`-3 + 1.5 = -1.5`) và **số thập phân** (`10 ÷ 4 = 2.5`). Nút **Reset** chỉ xóa ô nhập và kết quả, không đụng đến lịch sử.

![Chia cho 0](screenshots/validation-div-zero.png)

### 3.3 Danh sách tĩnh, động và tùy chỉnh

| Loại | Vị trí | Widget |
|---|---|---|
| **Tĩnh** | Màn Calculator, khối **Supported operations** | `ListView(children: ...)` với 4 dòng cố định lấy từ `Operation.values` |
| **Động** | Màn Calculator, khối **History** | `ListView.builder` đọc từ `store.history` (10 phép tính mới nhất). Tự vẽ lại khi store gọi `notifyListeners()` |
| **Tùy chỉnh** | Màn History | `ListView.builder` dựng từng dòng bằng `CalculationTile`, mỗi dòng có `ValueKey(item.id)` |

`CalculationTile` gồm ô **ký hiệu phép toán** bên trái, **phép tính và thời gian** ở giữa, **kết quả** bên phải. Widget nhận hai callback: `onTap` (mở Detail) và `onLongPress` (xóa, có hỏi xác nhận).

| Danh sách tĩnh + động (Calculator) | Danh sách tùy chỉnh (History) |
|---|---|
| ![Danh sách tĩnh](screenshots/list-static.png) | ![History](screenshots/history.png) |

### 3.4 Điều hướng (Navigation)

Dùng `Navigator.push` với `MaterialPageRoute` để mở màn mới, và `Navigator.pop` để quay lại (có thể kèm dữ liệu trả về).

| Màn hình | Widget | Dòng phụ của header |
|---|---|---|
| Calculator | `CalculatorScreen` | `MainActivity` |
| History | `HistoryScreen` | `HistoryActivity` |
| Detail | `DetailScreen(id: ...)` | `DetailActivity` |

Các đường đi:

- **Calculator → History:** nút **View History**.
- **History → Detail:** chạm một dòng lịch sử.
- **Calculator → Detail (trực tiếp):** chạm một dòng trong khối **History** ngay trên màn Calculator.

Màn Detail nhận **`id` thật** của phép tính được chọn rồi tự tìm bản ghi bằng `store.find(id)`, không có dữ liệu gõ cứng. Nếu bản ghi đã bị xóa, màn hình báo "Phép tính này không còn tồn tại".

| Calculator | History | Detail |
|---|---|---|
| ![Calculator](screenshots/calculator.png) | ![History](screenshots/history.png) | ![Detail](screenshots/detail.png) |

### 3.5 Xóa (Delete) và dùng lại (Reuse)

Toàn bộ lịch sử nằm trong **một nguồn duy nhất** là `CalculatorStore`. `main.dart` tạo một store rồi truyền xuống cả 3 màn hình. Các danh sách bọc trong `ListenableBuilder`, nên xóa ở bất kỳ đâu thì Calculator và History đều cập nhật cùng lúc.

| Thao tác | Cách làm | Kết quả |
|---|---|---|
| Xóa một dòng | Nhấn giữ một dòng ở History | Hộp thoại xác nhận, đồng ý thì xóa |
| Xóa tất cả | Nút **Clear History** | Hộp thoại xác nhận, đồng ý thì xóa toàn bộ |
| Xóa ở Detail | Nút **Delete calculation** | Hộp thoại xác nhận, rồi `Navigator.pop(context, DetailResult(delete))` về màn trước, màn trước gọi `store.delete(id)` |
| Reset | Nút **Reset** ở Calculator | Chỉ xóa ô nhập và kết quả, **không** đụng đến lịch sử |
| Reuse | Nút **Reuse calculation** ở Detail | Quay về Calculator, tự điền hai số và phép toán. **Không** thêm bản ghi mới cho đến khi bấm **Calculate** |

Khi mở Detail từ History, kết quả Reuse được History chuyển tiếp lên Calculator bằng thêm một lần `Navigator.pop`.

| Nhấn giữ để xóa | Xác nhận Clear History | Xóa ở Detail |
|---|---|---|
| ![Xóa một dòng](screenshots/delete-row-confirm.png) | ![Clear History](screenshots/delete-clear-confirm.png) | ![Xóa ở Detail](screenshots/delete-detail-confirm.png) |

| Reuse: trước (Detail) | Reuse: sau (Calculator) |
|---|---|
| ![Reuse trước](screenshots/detail.png) | ![Reuse sau](screenshots/reuse-after.png) |

### 3.6 Chia sẻ và mở trình duyệt

Cả hai chức năng nằm ở màn Detail và dùng dữ liệu thật của phép tính đang xem:

- **Share result:** `SharePlus.instance.share(ShareParams(text: '25 + 15 = 40', ...))` mở bảng chia sẻ của Android.
- **Mở tài liệu:** chạm dòng **Operation** (chữ xanh kèm icon `open_in_new`). App gọi `launchUrl(..., mode: LaunchMode.externalApplication)` để mở trang Wikipedia của phép toán đó.

Cả hai đều bọc trong `try/catch`. Khi không có ứng dụng phù hợp (`ShareResultStatus.unavailable`, `launchUrl` trả về `false`) hoặc có lỗi, app báo bằng `SnackBar` và không bị crash.

| Chọn ứng dụng chia sẻ | Mở tài liệu trên trình duyệt |
|---|---|
| ![Share](screenshots/share-chooser.png) | ![Mở trình duyệt](screenshots/open-browser.png) |

### 3.7 Hai chức năng mở rộng

Cả hai nằm ở màn **History**:

1. **Tìm kiếm / lọc:** ô **Search** lọc theo phép tính hoặc kết quả. Số `N records` cập nhật theo kết quả lọc.
2. **Sắp xếp:** nút bên cạnh ô tìm kiếm chuyển vòng qua 4 kiểu **Mới nhất**, **Cũ nhất**, **Kết quả ↓**, **Kết quả ↑**.

| Tìm kiếm "100" | Sắp xếp theo kết quả giảm dần |
|---|---|
| ![Tìm kiếm](screenshots/ext-search.png) | ![Sắp xếp](screenshots/ext-sort.png) |

---

## 4. Cơ chế state và danh sách

- **State cục bộ** (chữ trong ô nhập, phép toán đang chọn, dòng kết quả/lỗi) nằm trong `State` của `CalculatorScreen` và được đổi bằng `setState`.
- **State dùng chung** (lịch sử) nằm trong `CalculatorStore extends ChangeNotifier`. Mọi thay đổi (`calculate`, `delete`, `clearAll`) đều gọi `notifyListeners()`.
- Các danh sách bọc trong `ListenableBuilder(listenable: store, ...)`, nên khi store báo thay đổi thì chỉ phần danh sách được dựng lại.
- `ListView.builder` chỉ dựng những dòng đang hiện trên màn hình, giống `LazyColumn` của Compose.
- Màn Detail không tự sửa lịch sử khi Reuse. Nó trả về `DetailResult` qua `Navigator.pop`, màn gọi nhận bằng `await Navigator.push(...)` rồi mới xử lý. Nhờ vậy luồng dữ liệu đi một chiều.

## 5. So sánh với Lab 3 (Jetpack Compose)

| Khía cạnh | Lab 3 – Jetpack Compose | Lab 4.1 – Flutter |
|---|---|---|
| Ngôn ngữ | Kotlin | Dart |
| Nền tảng | Chỉ Android | Android, iOS, Web, Desktop từ một mã nguồn |
| Dựng giao diện | Hàm `@Composable` | Cây `Widget` (`StatelessWidget` / `StatefulWidget`) |
| State cục bộ | `remember` / `rememberSaveable` + `mutableStateOf` | `State` + `setState` |
| State dùng chung | `ViewModel` + `StateFlow` / `mutableStateListOf` | `ChangeNotifier` + `ListenableBuilder` |
| Danh sách | `LazyColumn` + `items(key = ...)` | `ListView(children:)` / `ListView.builder` + `ValueKey` |
| Điều hướng | Navigation Compose (`NavHost`, route `detail/{id}`) | `Navigator.push` / `pop` + `MaterialPageRoute` |
| Trả dữ liệu về màn trước | Gọi hàm của ViewModel rồi `popBackStack()` | `Navigator.pop(context, result)` |
| Chia sẻ | `Intent.ACTION_SEND` + chooser | Package `share_plus` |
| Mở trình duyệt | `Intent.ACTION_VIEW` | Package `url_launcher` |
| Báo lỗi | `Toast` | `SnackBar` |
| Hot reload | Live Edit / Preview | Hot reload (`r` trong `flutter run`) |

## 6. Hạn chế

- Lịch sử chỉ lưu trong bộ nhớ, nên mất khi tắt hẳn ứng dụng. Đề không yêu cầu lưu bền.
- Reuse điền số bằng `formatNumber`, nên số có hơn 10 chữ số thập phân sẽ bị làm tròn khi điền lại.
- Mới kiểm tra trên Android (máy ảo API 37). Chưa chạy thử trên iOS.

---
