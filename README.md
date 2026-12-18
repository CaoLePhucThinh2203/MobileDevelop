# Lab 3.2 – Jetpack Compose Calculator

- **Họ tên:** Cao Le Phuc Thinh
- **MSSV:** 24090024
- **Video demo:** <!-- TODO: dán link video -->

Ứng dụng **Smart Calculator** viết bằng **Kotlin + Jetpack Compose**. Người dùng nhập hai số, chọn phép toán (+, −, ×, ÷) và bấm **Calculate**. Mỗi phép tính hợp lệ được lưu vào lịch sử, có thể xem chi tiết, dùng lại (Reuse), xóa, chia sẻ, tìm kiếm và sắp xếp. App gồm 3 màn hình: **Calculator**, **History** và **Detail**, chuyển qua lại bằng Navigation Compose.

| Yêu cầu của đề | Có trong ứng dụng | Mục |
|---|---|---|
| Các phép toán số học | Cộng, trừ, nhân, chia | [3.1](#31-các-phép-toán-số-học) |
| Kiểm tra dữ liệu (validation) | Rỗng, không hợp lệ, vô hạn/NaN, chia cho 0, số âm, số thập phân | [3.2](#32-kiểm-tra-dữ-liệu-validation) |
| Danh sách tĩnh, động, tùy chỉnh | `LazyColumn` cố định, `LazyColumn` theo state, `CalculationRow` | [3.3](#33-danh-sách-tĩnh-động-và-tùy-chỉnh) |
| Điều hướng | Calculator → History → Detail và Calculator → Detail | [3.4](#34-điều-hướng-navigation) |
| Xóa / dùng lại | Delete (có xác nhận), Clear History, Reuse | [3.5](#35-xóa-delete-và-dùng-lại-reuse) |
| Chia sẻ | `ACTION_SEND` + chooser, `ACTION_VIEW` mở trình duyệt | [3.6](#36-chia-sẻ-sharing) |
| Hai chức năng mở rộng | Tìm kiếm/lọc và sắp xếp | [3.7](#37-hai-chức-năng-mở-rộng) |

---

## 1. Hướng dẫn chạy

### 1.1 Yêu cầu

| Thành phần | Ghi chú |
|---|---|
| Android Studio | Bản mới, có hỗ trợ Jetpack Compose |
| JDK | Dùng JDK đi kèm Android Studio |
| Android SDK | Cài qua SDK Manager của Android Studio |
| Thiết bị chạy | Máy ảo **Medium Phone API 37.0** (bản đã dùng để demo) hoặc điện thoại Android bật USB debugging |
| Mạng | Cần mạng ở lần đầu để Gradle tải thư viện |
| Trình duyệt trên máy ảo | Cần để thử nút mở tài liệu (`ACTION_VIEW`) |

### 1.2 Cách 1: Chạy bằng Android Studio

1. Tải code về:

   ```bash
   git clone https://github.com/CaoLePhucThinh2203/Lab3.2_Jetpack_Compose.git
   ```

2. Mở Android Studio → **File → Open** → chọn thư mục vừa tải về (thư mục chứa `settings.gradle.kts`).
3. Chờ **Gradle Sync** chạy xong. Nếu thanh trên cùng báo "Gradle files have changed", bấm **Sync Now**.
4. Chọn thiết bị ở thanh công cụ (ví dụ **Medium Phone API 37.0**). Nếu chưa có, tạo ở **Device Manager → Create Device**.
5. Bấm **Run ▶**. App hiện màn hình **Calculator** (dòng phụ của header là `MainActivity`).

### 1.3 Cách 2: Chạy bằng dòng lệnh

Bật máy ảo (hoặc cắm điện thoại), rồi chạy ở thư mục gốc project:

```bash
# Windows
.\gradlew.bat installDebug

# macOS / Linux
./gradlew installDebug
```

Sau khi cài xong, mở ứng dụng **Lab3.2-Calculator-JetpackCompose** trên thiết bị.

### 1.4 Cách dùng nhanh

1. Nhập **First number** và **Second number**, chọn một trong 4 ô phép toán, bấm **Calculate**.
2. Xem kết quả ở ô **RESULT**, phép tính mới xuất hiện trong ô **History**.
3. Chạm một dòng lịch sử để xem chi tiết. Bấm **View History** để xem toàn bộ danh sách.
4. Ở màn Detail: **Reuse calculation**, **Share result**, **Delete calculation**, hoặc chạm dòng **Operation** để mở trang tài liệu.

---

## 2. Cấu trúc project

```
app/src/main/java/com/example/lab32_calculator_jetpackcompose/
├── MainActivity.kt                 Scaffold, header, tạo ViewModel và NavController
├── model/
│   └── Calculation.kt              Calculation, Operation, hàm định dạng hiển thị
└── ui/
    ├── AppHeader.kt                Thanh tiêu đề xanh dùng chung (đổi dòng phụ theo màn hình)
    ├── AppNavigation.kt            NavHost, route, Intent chia sẻ và mở trình duyệt
    ├── CalculatorViewModel.kt      Tính toán, kiểm tra lỗi, lịch sử chung (single source of truth)
    ├── CalculatorScreen.kt         Màn hình tính toán
    ├── HistoryScreen.kt            Màn hình lịch sử (tìm kiếm, sắp xếp, xóa)
    ├── DetailScreen.kt             Màn hình chi tiết (Reuse, Share, Delete)
    ├── CalculationRow.kt           Một dòng lịch sử tùy chỉnh
    ├── ConfirmDialog.kt            Hộp thoại xác nhận xóa
    └── theme/                      Theme của Compose
```

### Mô hình dữ liệu

`Calculation`: `id` (duy nhất), `numberA`, `numberB`, `operation`, `result`, `timestamp`. Các số lưu dạng `Double`, chỉ định dạng thành chữ khi hiển thị (`formatNumber`, `formatTime`).

### Thư viện sử dụng

| Thư viện | Dùng cho |
|---|---|
| Jetpack Compose + Material 3 | Giao diện |
| `androidx.navigation:navigation-compose:2.8.4` | Điều hướng giữa 3 màn hình |
| `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7` | `ViewModel` dùng chung |

---

## 3. Minh họa các yêu cầu

### 3.1 Các phép toán số học

Chọn phép toán bằng 4 ô xanh (+, −, ×, ÷). Ô đang chọn có màu đậm hơn. Logic tính nằm ở hàm `calculate()` trong `CalculatorViewModel`.

| Phép toán | Ví dụ | Kết quả |
|---|---|---|
| Cộng (+) | 25 + 15 | 40 |
| Trừ (−) | 5 − 8 | −3 |
| Nhân (×) | 2,5 × 4 | 10 |
| Chia (÷) | 9 ÷ 2 | 4,5 |

| Cộng | Trừ |
|---|---|
| ![Cộng](screenshots/calc-add.png) | ![Trừ](screenshots/calc-subtract.png) |

| Nhân | Chia |
|---|---|
| ![Nhân](screenshots/calc-multiply.png) | ![Chia](screenshots/calc-divide.png) |

### 3.2 Kiểm tra dữ liệu (validation)

Ô nhập chỉ cho gõ chữ số, dấu `-`, dấu `.` và dấu `,` (dấu `,` được đổi thành `.`). Việc kiểm tra thật sự do `toDoubleOrNull` và `isFinite()` trong ViewModel đảm nhiệm. Khi có lỗi, ô **RESULT** hiện thông báo màu đỏ và **không** thêm bản ghi vào lịch sử.

| Trường hợp | Thông báo |
|---|---|
| Một hoặc cả hai ô để trống | `Vui lòng nhập đủ cả hai số` |
| Nhập sai định dạng (ví dụ `-`, `5-3`, `1.2.3`) | `Số không hợp lệ` |
| Chia cho 0 | `Không thể chia cho 0` |
| Kết quả vô hạn hoặc NaN (ví dụ nhân hai số quá lớn) | `Kết quả quá lớn hoặc không hợp lệ` |

Hỗ trợ **số âm** (`-4`) và **số thập phân** (`2.5` hoặc `2,5`). Nút **Reset** chỉ xóa ô nhập và kết quả, không đụng đến lịch sử. Ô nhập dùng `rememberSaveable` nên không mất khi xoay màn hình.

| Để trống | Không hợp lệ |
|---|---|
| ![Ô trống](screenshots/validation-empty.png) | ![Không hợp lệ](screenshots/validation-invalid.png) |

| Chia cho 0 | Số âm và thập phân |
|---|---|
| ![Chia cho 0](screenshots/validation-div-zero.png) | ![Thập phân](screenshots/calc-multiply.png) ![Số âm](screenshots/calc-subtract.png) |

### 3.3 Danh sách tĩnh, động và tùy chỉnh

| Loại | Vị trí | Mô tả |
|---|---|---|
| **Tĩnh** | Màn Calculator, khối **Supported operations** | `LazyColumn` hiển thị danh sách cố định `Operation.entries` (Addition, Subtraction, Multiplication, Division) |
| **Động** | Màn Calculator, khối **History** | `LazyColumn` theo state `history` của ViewModel. Mỗi phép tính hợp lệ được thêm vào đầu danh sách (hiển thị 10 dòng mới nhất) |
| **Tùy chỉnh** | Màn History | `LazyColumn` dùng composable `CalculationRow`, mỗi dòng có `key = { it.id }` |

`CalculationRow` gồm: ô **dấu phép toán** (icon) bên trái, **phép tính và thời gian** ở giữa, **kết quả** bên phải. Dùng `combinedClickable`: chạm để xem chi tiết, nhấn giữ để xóa (có xác nhận).

| Danh sách tĩnh | Danh sách động |
|---|---|
| ![Danh sách tĩnh](screenshots/list-static.png) | ![Danh sách động](screenshots/calc-multiply.png) |

![Danh sách tùy chỉnh (History)](screenshots/nav-history.png)

### 3.4 Điều hướng (Navigation)

Dùng Navigation Compose với `NavHost`, `NavController` và 3 route:

| Route | Màn hình | Dòng phụ của header |
|---|---|---|
| `calculator` | Calculator | `MainActivity` |
| `history` | History | `HistoryActivity` |
| `detail/{id}` | Detail | `DetailActivity` |

Các đường đi:

- **Calculator → History:** nút **View History**.
- **History → Detail:** chạm một dòng lịch sử.
- **Calculator → Detail (trực tiếp):** chạm một dòng trong ô **History** ngay trên màn Calculator.

Màn Detail nhận `id` của phép tính thật được chọn qua `navController.navigate("detail/${item.id}")`, rồi tìm bản ghi trong ViewModel. Không có dữ liệu nào được gõ cứng.

| Calculator | History | Detail |
|---|---|---|
| ![Calculator](screenshots/calc-add.png) | ![History](screenshots/nav-history.png) | ![Detail](screenshots/nav-detail.png) |

### 3.5 Xóa (Delete) và dùng lại (Reuse)

Lịch sử nằm trong **một nguồn duy nhất** là `CalculatorViewModel` (Shared ViewModel gắn với Activity). Vì vậy xóa ở đâu thì Calculator và History cùng cập nhật.

| Thao tác | Cách làm | Kết quả |
|---|---|---|
| Xóa một dòng | Nhấn giữ một dòng ở History | Hiện hộp thoại xác nhận, đồng ý thì xóa |
| Xóa tất cả | Nút **Clear History** | Hiện hộp thoại xác nhận, đồng ý thì xóa toàn bộ |
| Xóa ở Detail | Nút **Delete calculation** | Hiện hộp thoại xác nhận, xóa rồi `popBackStack()` về màn trước |
| Reset | Nút **Reset** ở Calculator | Chỉ xóa ô nhập và kết quả, **không** đụng đến lịch sử |
| Reuse | Nút **Reuse calculation** ở Detail | Quay về Calculator, tự điền hai số và phép toán đã chọn. **Không** thêm bản ghi mới cho đến khi bấm **Calculate** |

| Nhấn giữ để xóa | Xác nhận Clear History |
|---|---|
| ![Xóa một dòng](screenshots/delete-row-confirm.png) | ![Clear History](screenshots/delete-clear-confirm.png) |

| Xóa ở Detail | Reuse: trước (Detail) | Reuse: sau (Calculator) |
|---|---|---|
| ![Xóa ở Detail](screenshots/delete-detail-confirm.png) | ![Reuse trước](screenshots/nav-detail.png) | ![Reuse sau](screenshots/reuse-after.png) |

### 3.6 Chia sẻ (Sharing)

Cả hai chức năng nằm ở màn Detail, dùng dữ liệu thật của phép tính đang xem:

- **Share result:** `Intent.ACTION_SEND` (`text/plain`) kèm `Intent.createChooser`, nội dung dạng `25 + 15 = 40`.
- **Mở tài liệu:** chạm dòng **Operation** (chữ xanh kèm `↗`), dùng `Intent.ACTION_VIEW` mở trang Wikipedia của phép toán tương ứng trên trình duyệt.

Trường hợp không có ứng dụng phù hợp hoặc thao tác lỗi được bắt bằng `try/catch` (`ActivityNotFoundException` và `Exception`) và báo bằng `Toast`, app không bị crash.

| Chọn ứng dụng chia sẻ | Mở tài liệu trên trình duyệt |
|---|---|
| ![Share chooser](screenshots/share-chooser.png) | ![Mở trình duyệt](screenshots/open-browser.png) |

### 3.7 Hai chức năng mở rộng

Cả hai nằm ở màn **History**:

1. **Tìm kiếm / lọc:** ô **Search** lọc theo phép tính hoặc kết quả (không phân biệt hoa thường). Số lượng `N records` cập nhật theo kết quả lọc.
2. **Sắp xếp:** nút bên cạnh ô tìm kiếm đổi vòng tròn giữa 4 kiểu: **Mới nhất**, **Cũ nhất**, **Kết quả ↓**, **Kết quả ↑**.

| Tìm kiếm | Sắp xếp |
|---|---|
| ![Tìm kiếm](screenshots/ext-search.png) | ![Sắp xếp](screenshots/ext-sort.png) |

---

## 4. Hạn chế

- Lịch sử lưu trong bộ nhớ (`ViewModel`): vẫn còn khi xoay màn hình, nhưng mất khi tắt hẳn ứng dụng. Đề không yêu cầu lưu bền.
- Hàm Reuse điền số bằng `formatNumber`, nên số có hơn 10 chữ số thập phân sẽ bị làm tròn khi điền lại.
