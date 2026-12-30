# Lab 5.2 – Contact App V2 (Room + MVVM + Camera)

- **Họ tên:** Cao Le Phuc Thinh
- **MSSV:** 24090024

Ứng dụng **Contact App V2** viết bằng **Kotlin + Jetpack Compose**. Danh bạ được lưu bền trong **Room Database** (bảng `contacts`, database `contact_database`) và được quản lý theo kiến trúc **MVVM**: View → ViewModel → Repository → DAO → Room. Giao diện **quan sát LiveData** nên tự cập nhật mỗi khi dữ liệu trong database thay đổi. Mỗi liên hệ có thể có **ảnh đại diện chụp bằng camera**, lưu trong bộ nhớ riêng của app và chia sẻ cho app camera qua **FileProvider**.

App gồm 4 màn hình **Main**, **Details**, **Add** và **Edit**, chuyển qua lại bằng Navigation Compose.

| Yêu cầu của đề | Có trong ứng dụng | Mục |
|---|---|---|
| Room Entity, DAO, Database | `Contact`, `ContactDao`, `ContactDatabase` (singleton) | [3.1](#31-room-database) |
| Repository + LiveData + ViewModel | `ContactRepository`, `ContactViewModel` + `Factory` | [3.2](#32-repository-livedata-và-viewmodel) |
| Điều hướng 4 màn hình, chỉ truyền ID | `main`, `detail/{id}`, `add`, `edit/{id}` | [3.3](#33-điều-hướng-navigation) |
| CRUD: thêm, xem, sửa, xóa | Add, Details, Edit, Delete (có xác nhận) | [3.4](#34-crud-thêm-xem-sửa-xóa) |
| Camera + FileProvider | `TakePicture`, `filesDir/avatars`, dọn file tạm | [3.5](#35-ảnh-đại-diện-bằng-camera) |
| Tìm kiếm, validation | Tìm theo tên/số điện thoại, kiểm tra tên, số, email | [3.6](#36-tìm-kiếm-và-kiểm-tra-dữ-liệu) |
| Gọi, SMS, email bằng app ngoài | `ACTION_DIAL`, `ACTION_SENDTO` (`smsto:`, `mailto:`) | [3.7](#37-mở-ứng-dụng-ngoài) |
| Hai chức năng mở rộng | **Yêu thích (Favorites)** và **Sắp xếp (Sorting)** | [3.8](#38-hai-chức-năng-mở-rộng) |
| Test case TC01–TC15 | Bảng kết quả kiểm thử | [4](#4-kết-quả-kiểm-thử-tc01tc15) |
| Database Inspector | Ảnh trước/sau khi CRUD | [5](#5-bằng-chứng-database-inspector) |

---

## 1. Hướng dẫn chạy

### 1.1 Yêu cầu

| Thành phần | Ghi chú |
|---|---|
| Android Studio | Bản mới, có hỗ trợ AGP 9 và Jetpack Compose |
| JDK | Dùng JDK đi kèm Android Studio (JBR 21) |
| Android SDK | compileSdk / targetSdk **37**, minSdk **24** |
| Thiết bị chạy | Máy ảo **Medium Phone API 37.0** (bản đã dùng để chạy thử) hoặc điện thoại Android bật USB debugging |
| Camera | Máy ảo dùng camera giả lập (Virtual scene) là đủ. Thiết bị không có camera vẫn chạy được, app sẽ báo lỗi bằng Toast |
| Mạng | Cần mạng ở lần đầu để Gradle tải thư viện |

### 1.2 Cách 1: Chạy bằng Android Studio

1. Tải code về:

   ```bash
   git clone https://github.com/CaoLePhucThinh2203/Lab5.2_Jetpack_Compose.git
   ```

2. Mở Android Studio → **File → Open** → chọn thư mục vừa tải về (thư mục chứa `settings.gradle.kts`).
3. Chờ **Gradle Sync** chạy xong. Nếu thanh trên cùng báo "Gradle files have changed", bấm **Sync Now**.
4. Chọn thiết bị ở thanh công cụ (ví dụ **Medium Phone API 37.0**).
5. Bấm **Run ▶**. App mở màn hình **Contacts** (dòng phụ của header là `MainScreen`) với 5 liên hệ mẫu.

### 1.3 Cách 2: Chạy bằng dòng lệnh

Bật máy ảo (hoặc cắm điện thoại), rồi chạy ở thư mục gốc project:

```bash
# Windows
.\gradlew.bat installDebug

# macOS / Linux
./gradlew installDebug
```

Chạy test:

```bash
.\gradlew.bat testDebugUnitTest          # 8 unit test (validation, sắp xếp, chữ viết tắt)
.\gradlew.bat connectedDebugAndroidTest  # 5 test DAO trên máy ảo (Room in-memory)
```

> **Lưu ý khi chạy unit test trên Windows:** nếu báo lỗi `Could not find or load main class Files`, nguyên nhân là biến môi trường `PATH` có một dấu `"` thừa (ví dụ `D:\ANTLR\antlr-4.13.2-complete.jar";`). Xóa dấu `"` đó trong **System Properties → Environment Variables → Path**, mở lại terminal rồi chạy lại.

### 1.4 Dữ liệu mẫu

Lần đầu tạo database, `RoomDatabase.Callback.onCreate` chèn sẵn **5 liên hệ giả lập** (Alex Nguyen, Anna Tran, David Le, Linh Pham, Minh Hoang, số dạng `0901 000 1xx`, email `@example.com`). Không dùng thông tin của người thật.

---

## 2. Kiến trúc và cấu trúc project

### 2.1 Sơ đồ kiến trúc

```mermaid
flowchart TD
    subgraph View["View (Jetpack Compose)"]
        M[MainScreen] --- D[DetailScreen]
        A[AddContactScreen] --- E[EditContactScreen]
    end
    VM["ContactViewModel<br/>(shared, scope = nav graph)<br/>LiveData + OperationState"]
    R["ContactRepository<br/>(suspend + Dispatchers.IO, quản lý file ảnh)"]
    DAO["ContactDao<br/>(@Insert / @Update / @Delete / @Query)"]
    DB[("Room: contact_database<br/>bảng contacts")]
    FS[["filesDir/avatars/*.jpg<br/>(FileProvider)"]]

    View -- "observeAsState()" --> VM
    View -- "addContact / updateContact / deleteContact" --> VM
    VM -- "viewModelScope.launch" --> R
    R --> DAO --> DB
    R --> FS
    DB -. "LiveData tự phát lại khi bảng đổi" .-> DAO -.-> R -.-> VM -.-> View
```

- **UI không bao giờ gọi DAO trực tiếp.** Màn hình chỉ biết ViewModel.
- Mọi thao tác ghi (`insert`, `update`, `delete`) là hàm `suspend` chạy trong `viewModelScope`, Room tự đưa xuống luồng nền. **Không dùng `allowMainThreadQueries()`.**
- Các truy vấn đọc trả về `LiveData`. Room tự phát giá trị mới mỗi khi bảng `contacts` thay đổi, nên danh sách và màn chi tiết cập nhật mà không cần gọi tải lại.

### 2.2 Cấu trúc thư mục

```
app/src/main/java/com/example/lab52_contactapp/
├── ContactApplication.kt            Tạo database + repository một lần (lazy)
├── MainActivity.kt                  enableEdgeToEdge, theme, ContactNavHost
├── data/
│   ├── entity/Contact.kt            @Entity bảng contacts
│   ├── dao/ContactDao.kt            insert, update, delete, getAllContacts, getById, search...
│   ├── database/ContactDatabase.kt  Singleton Room (applicationContext), dữ liệu mẫu
│   └── repository/ContactRepository.kt  Lớp trung gian DAO ↔ ViewModel, xóa/dọn file ảnh
├── viewmodel/
│   └── ContactViewModel.kt          LiveData, tìm kiếm, sắp xếp, yêu thích, OperationState, Factory
├── utils/
│   ├── CameraHelper.kt              Tạo file ảnh, FileProvider URI, TakePicture launcher
│   ├── ImageLoader.kt               Đọc ảnh thu nhỏ + xoay theo EXIF (luồng IO)
│   ├── ContactValidator.kt          Kiểm tra tên, số điện thoại, email
│   └── ExternalApps.kt              Intent gọi điện, SMS, email
└── ui/
    ├── AppNavigation.kt             NavHost, nested graph, route, shared ViewModel
    ├── MainScreen.kt                Danh sách, tìm kiếm, sắp xếp, lọc yêu thích, FAB
    ├── DetailScreen.kt              Chi tiết, Call/SMS/Email, Edit, Delete
    ├── AddContactScreen.kt          Thêm liên hệ
    ├── EditContactScreen.kt         Sửa liên hệ
    ├── ContactForm.kt               Form dùng chung cho Add/Edit
    ├── ContactItem.kt               Một dòng danh bạ tùy chỉnh
    ├── ContactAvatar.kt             Ảnh tròn hoặc chữ viết tắt (AN, BT...)
    ├── AppHeader.kt                 Thanh tiêu đề xanh dùng chung
    ├── ConfirmDialog.kt             Hộp thoại xác nhận xóa
    └── theme/                       Màu, font, theme
app/src/main/res/xml/file_paths.xml  <files-path name="avatars" path="avatars/"/>
app/schemas/                         Schema Room được export (exportSchema = true)
```

### 2.3 Mô hình dữ liệu

```kotlin
@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val phoneNumber: String,      // String để giữ số 0 đầu và dấu cách, dấu +
    val email: String = "",
    val address: String = "",
    val notes: String = "",
    val avatarPath: String? = null, // đường dẫn tuyệt đối trong filesDir/avatars, null = chưa có ảnh
    val isFavorite: Boolean = false // phục vụ chức năng mở rộng Favorites
)
```

### 2.4 Thư viện sử dụng

| Thư viện | Dùng cho |
|---|---|
| Jetpack Compose (BOM 2026.02.01) + Material 3 | Giao diện |
| `androidx.room:room-runtime / room-ktx 2.8.5` + `room-compiler` (KSP) | Database |
| `androidx.lifecycle:lifecycle-livedata-ktx / viewmodel-ktx / viewmodel-compose 2.11.1` | LiveData, ViewModel |
| `androidx.compose.runtime:runtime-livedata` | `observeAsState()` |
| `androidx.navigation:navigation-compose 2.10.2` | Điều hướng 4 màn hình |
| `androidx.exifinterface 1.4.1` | Xoay ảnh đúng chiều |
| `androidx.arch.core:core-testing 2.2.0` | `InstantTaskExecutorRule` cho test DAO |

---

## 3. Minh họa các yêu cầu

### 3.1 Room Database

| Thành phần | Chi tiết |
|---|---|
| **Entity** | `Contact`, bảng `contacts`, `id` tự tăng |
| **DAO** | `insert` (trả về id mới), `update`, `delete`, `getAllContacts()` (`LiveData<List<Contact>>`, `ORDER BY fullName COLLATE NOCASE`), `getById(id)` (`LiveData<Contact?>`), `search(query)`, `setFavorite(id, value)` |
| **Database** | `ContactDatabase`, tên `contact_database`, `@Volatile INSTANCE` + `synchronized`, tạo bằng `context.applicationContext` |
| **Luồng** | Ghi bằng `suspend fun`. Đọc trả `LiveData`. Không có `allowMainThreadQueries()` |

Truy vấn tìm kiếm dùng **tham số bind** (`:query`) nên chuỗi nhập vào không thể chèn SQL. Test DAO có một ca thử với chuỗi `' OR 1=1 --`.

```kotlin
@Query("""
    SELECT * FROM contacts
    WHERE fullName LIKE '%' || :query || '%'
       OR phoneNumber LIKE '%' || :query || '%'
       OR REPLACE(phoneNumber, ' ', '') LIKE '%' || :compactQuery || '%'
    ORDER BY fullName COLLATE NOCASE
""")
fun search(query: String, compactQuery: String): LiveData<List<Contact>>
```

### 3.2 Repository, LiveData và ViewModel

- `ContactRepository` là lớp duy nhất gọi `ContactDao`. Nó cũng lo xóa file ảnh cũ và dọn ảnh tạm không còn dùng.
- `ContactViewModel` được tạo qua **`ContactViewModel.Factory`** (ViewModelProvider.Factory) vì cần truyền repository vào constructor.
- ViewModel được gắn với **nested nav graph `contacts_graph`**, nên 4 màn hình dùng chung một instance (**shared ViewModel**). Thoát graph thì ViewModel mới bị hủy.
- Danh sách trên màn Main là một `MediatorLiveData` kết hợp: ô tìm kiếm (`switchMap` sang `search` hoặc `getAllContacts`), kiểu sắp xếp và bộ lọc yêu thích.
- Kết quả lưu/xóa được báo qua `LiveData<OperationState>`: `Idle`, `Running`, `Success(kind, id)` và `Error(message)`. Màn Add/Edit **chỉ quay về khi nhận `Success`**. Gặp `Error` thì hiện Toast và giữ nguyên form.
- Khi đang `Running`, ViewModel bỏ qua các lần bấm lưu tiếp theo, nên **không bị ghi trùng** khi bấm liên tục hoặc khi xoay màn hình.

### 3.3 Điều hướng (Navigation)

| Route | Màn hình | Dòng phụ của header |
|---|---|---|
| `main` | Main (danh sách) | `MainScreen · N liên hệ` |
| `detail/{id}` | Details | `DetailScreen · ID x` |
| `add` | Add | `AddContactScreen` |
| `edit/{id}` | Edit | `EditContactScreen · ID x` |

Các đường đi: **Main → Details → Edit → Details** và **Main → Add → Main**. Giữa các màn hình **chỉ truyền `id` (Int)**, màn đích tự đọc liên hệ từ Room qua `viewModel.contact(id)`. Xóa ở Details thì `popBackStack("main")` để về thẳng danh sách.

| Main | Details | Add | Edit |
|---|---|---|---|
| ![Main](screenshots/main.png) | ![Details](screenshots/detail.png) | ![Add](screenshots/add.png) | ![Edit](screenshots/edit.png) |

### 3.4 CRUD: thêm, xem, sửa, xóa

| Thao tác | Cách làm | Kết quả |
|---|---|---|
| **Thêm** | Nút **+** → nhập form → **Add contact** | `insert`, quay về Main, danh sách tự có dòng mới (6 liên hệ) |
| **Xem** | Chạm một dòng | Mở Details theo ID, hiển thị đủ các trường |
| **Sửa** | **Edit contact** → sửa → **Save changes** | `update` giữ nguyên ID (vẫn là `ID 6`), quay về Details đã cập nhật |
| **Xóa** | **Delete contact** → hộp thoại **"Xóa liên hệ?"** | **Hủy** thì giữ nguyên. **Xóa** thì `delete` cả bản ghi lẫn file ảnh, về Main |

| Sau khi thêm (LiveData tự cập nhật) | Sau khi sửa (giữ nguyên ID) | Xác nhận xóa |
|---|---|---|
| ![Sau khi thêm](screenshots/main-after-add.png) | ![Sau khi sửa](screenshots/detail-after-edit.png) | ![Xác nhận xóa](screenshots/delete-confirm.png) |

### 3.5 Ảnh đại diện bằng camera

| Yêu cầu | Cách làm |
|---|---|
| Nơi lưu ảnh | `filesDir/avatars/avatar_yyyyMMdd_HHmmss_xxxxxxxx.jpg` (bộ nhớ riêng của app, không cần quyền bộ nhớ) |
| FileProvider | Authority `${applicationId}.fileprovider`, `exported="false"`, `grantUriPermissions="true"`, `<files-path name="avatars" path="avatars/"/>` |
| Gọi camera | `ActivityResultContracts.TakePicture()` với URI của FileProvider |
| Giữ trạng thái khi Activity bị tạo lại | Đường dẫn ảnh đang chụp và ảnh chờ lưu đều nằm trong `rememberSaveable` |
| Chỉ lưu đường dẫn khi lưu thành công | Ảnh mới chỉ là "ảnh chờ". `avatarPath` chỉ được ghi vào Room khi `insert`/`update` thành công |
| Dọn file thừa | Hủy chụp, chụp lại, bấm Back thoát form thì file tạm bị xóa. Sửa thành công thì ảnh cũ bị xóa. Khi mở app, `cleanUpUnusedAvatars()` xóa file không còn liên hệ nào dùng (cũ hơn 1 giờ) |
| Hủy camera | Giữ nguyên ảnh cũ, hiện Toast **"Đã hủy chụp ảnh, giữ nguyên ảnh cũ"** |
| Lỗi | Không có camera, không tìm thấy app camera, không tạo được file, lỗi FileProvider đều báo bằng Toast, app không crash |
| Hiển thị | Đọc ảnh thu nhỏ (`inSampleSize`) và xoay theo EXIF trên `Dispatchers.IO`, không làm giật giao diện |

Đã kiểm tra trên máy ảo bằng `adb shell run-as ... ls files/avatars`: sau khi đổi ảnh và lưu, thư mục chỉ còn **đúng 1 file** (ảnh cũ và ảnh tạm của lần hủy đều đã bị xóa).

| Chụp ảnh khi thêm | Hủy camera (giữ ảnh cũ) | Ảnh hiển thị ở danh sách |
|---|---|---|
| ![Chụp ảnh](screenshots/add-photo.png) | ![Hủy camera](screenshots/camera-cancel.png) | ![Danh sách có ảnh](screenshots/main-after-add.png) |

### 3.6 Tìm kiếm và kiểm tra dữ liệu

**Tìm kiếm:** ô **Search contacts...** tìm theo **tên** hoặc **số điện thoại** (không phân biệt hoa thường, gõ số có hoặc không có dấu cách đều được). Dòng `N kết quả` cập nhật theo kết quả lọc.

**Kiểm tra dữ liệu** (`ContactValidator`, áp dụng sau khi `trim()`):

| Trường hợp | Thông báo |
|---|---|
| Họ tên để trống (hoặc chỉ có dấu cách) | `Vui lòng nhập họ tên` |
| Số điện thoại để trống | `Vui lòng nhập số điện thoại` |
| Số điện thoại có ký tự lạ hoặc không đủ 8–15 chữ số | `Số điện thoại không hợp lệ (8–15 chữ số)` |
| Email có nhập nhưng sai định dạng (email không bắt buộc) | `Email không hợp lệ` |

Lỗi hiện ngay dưới ô nhập (viền đỏ). Sửa ô nào thì lỗi của ô đó tự ẩn. Không có bản ghi nào được thêm khi form còn lỗi.

| Tìm theo tên ("tran") | Tìm theo số ("0901000104") |
|---|---|
| ![Tìm theo tên](screenshots/search-name.png) | ![Tìm theo số](screenshots/search-phone.png) |

| Để trống họ tên và số | Email sai định dạng |
|---|---|
| ![Để trống](screenshots/validation-empty.png) | ![Email sai](screenshots/validation-email.png) |

### 3.7 Mở ứng dụng ngoài

| Nút ở Details | Intent | Ghi chú |
|---|---|---|
| **Call** | `Intent.ACTION_DIAL` + `tel:` | Chỉ mở trình quay số với số đã điền sẵn, **không gọi ngay**, không cần quyền `CALL_PHONE` |
| **SMS** | `Intent.ACTION_SENDTO` + `smsto:` | Mở app tin nhắn |
| **Email** | `Intent.ACTION_SENDTO` + `mailto:` | Mở app email. Nút bị mờ khi liên hệ không có email |

`AndroidManifest.xml` khai báo `<queries>` cho các Intent này (Android 11+). Không có app phù hợp (`ActivityNotFoundException`) thì app hiện Toast thay vì crash.

| Call → Trình quay số | SMS → Tin nhắn |
|---|---|
| ![Dialer](screenshots/dialer.png) | ![SMS](screenshots/sms.png) |

### 3.8 Hai chức năng mở rộng

1. **Yêu thích (Favorites):** nút ⭐ trên mỗi dòng và trên header màn Details. Trạng thái lưu trong cột `isFavorite` của Room. Chip **Yêu thích** ở màn Main lọc chỉ hiện liên hệ yêu thích.
2. **Sắp xếp (Sorting):** nút sắp xếp đổi vòng tròn giữa **Tên A → Z**, **Tên Z → A** và **Yêu thích trước**. Có thể kết hợp với tìm kiếm và bộ lọc.

| Sắp xếp "Yêu thích trước" | Lọc chỉ liên hệ yêu thích |
|---|---|
| ![Sắp xếp](screenshots/sort-favorites.png) | ![Lọc yêu thích](screenshots/filter-favorites.png) |

---

## 4. Kết quả kiểm thử (TC01–TC15)

Kiểm thử thủ công trên máy ảo **Medium Phone API 37.0**, kèm unit test và instrumented test.

| TC | Nội dung | Kết quả mong đợi | Kết quả |
|---|---|---|---|
| TC01 | Thêm liên hệ hợp lệ | Lưu vào Room, về Main, danh sách có dòng mới | ✅ Đạt |
| TC02 | Thêm khi để trống họ tên | Báo `Vui lòng nhập họ tên`, không lưu | ✅ Đạt |
| TC03 | Mở Details | Hiển thị đúng liên hệ theo ID được truyền | ✅ Đạt |
| TC04 | Sửa liên hệ | Dữ liệu cập nhật, **ID giữ nguyên** | ✅ Đạt (ID 6 → ID 6) |
| TC05 | Xóa liên hệ | Hỏi xác nhận, xóa khỏi Room, về Main | ✅ Đạt |
| TC06 | Hủy xóa | Bấm **Hủy** thì liên hệ vẫn còn | ✅ Đạt |
| TC07 | Tìm theo tên | "tran" ra Anna Tran, Bao Tran | ✅ Đạt |
| TC08 | Tìm theo số điện thoại | "0901000104" ra Linh Pham (bỏ qua dấu cách) | ✅ Đạt |
| TC09 | Chụp ảnh đại diện | Ảnh lưu trong `filesDir/avatars`, hiện ở form, danh sách, Details | ✅ Đạt |
| TC10 | Đổi ảnh đại diện | Ảnh mới hiển thị, file ảnh cũ bị xóa | ✅ Đạt |
| TC11 | Hủy camera | Giữ nguyên ảnh cũ, file tạm bị xóa | ✅ Đạt |
| TC12 | Tắt hẳn app rồi mở lại | Dữ liệu vẫn còn (Room lưu bền) | ✅ Đạt |
| TC13 | Xoay màn hình khi đang nhập / bấm lưu liên tục | Không mất dữ liệu form, **không ghi trùng** | ✅ Đạt (bấm 2 lần, chỉ thêm 1 bản ghi) |
| TC14 | Bấm Call | Mở trình quay số với số đã điền, không gọi ngay | ✅ Đạt |
| TC15 | LiveData tự làm mới | Thêm/sửa/xóa/yêu thích thì Main và Details tự cập nhật | ✅ Đạt |

| Xoay ngang khi đang nhập (TC13) | Mở lại app sau khi tắt hẳn (TC12) |
|---|---|
| ![Xoay màn hình](screenshots/rotate-add.png) | ![Sau khi mở lại](screenshots/after-restart.png) |

**Test tự động:**

| Bộ test | Nội dung | Kết quả |
|---|---|---|
| `ContactValidatorTest` (JVM) | Validation, trim, chữ viết tắt, sắp xếp | 8/8 đạt |
| `ContactDaoTest` (máy ảo, Room in-memory) | Giữ số 0 đầu, update giữ ID, delete, search (kể cả chuỗi SQL injection), favorite | 5/5 đạt |

---

## 5. Bằng chứng Database Inspector

Chụp trong Android Studio (**App Inspection → Database Inspector**), tiến trình `com.example.lab52_contactapp`, bảng `contacts` của `contact_database`, bật **Live updates**. Bảng tự đổi ngay khi thao tác trong app, chứng tỏ dữ liệu được ghi thật vào Room.

| Bước | Thao tác trong app | Thay đổi trong bảng `contacts` |
|---|---|---|
| Trước | Mở app | 5 dòng dữ liệu mẫu (id 1–5) |
| Thêm | **+** → nhập `Phuc Thinh`, `0912 345 678` → **Add contact** | Thêm dòng **id 6** |
| Sửa | Details → **Edit contact** → Notes = `Toi` → **Save changes** | Dòng id 6 đổi cột `notes`, **id vẫn là 6** |
| Xóa | Details → **Delete contact** → **Xóa** | Dòng id 6 biến mất, còn 5 dòng |

| Trước khi CRUD | Sau khi thêm (INSERT) |
|---|---|
| ![Trước](screenshots/db-before.png) | ![Sau khi thêm](screenshots/db-after-insert.png) |

| Sau khi sửa (UPDATE) | Sau khi xóa (DELETE) |
|---|---|
| ![Sau khi sửa](screenshots/db-after-update.png) | ![Sau khi xóa](screenshots/db-after-delete.png) |

---

## 6. Cách Room + LiveData cập nhật giao diện

1. Màn hình gọi `viewModel.contacts.observeAsState()`. Đây là `LiveData` mà Room tạo ra từ `@Query`.
2. Người dùng bấm lưu → ViewModel chạy `repository.insert(...)` trong `viewModelScope` (luồng nền).
3. Room ghi vào bảng `contacts` và đánh dấu bảng đã thay đổi (`InvalidationTracker`).
4. Mọi `LiveData` đang đọc bảng `contacts` tự chạy lại truy vấn và phát danh sách mới.
5. Compose nhận giá trị mới và vẽ lại `LazyColumn` (`items(key = { it.id })`). Không cần gọi "tải lại" thủ công.

---

## 7. Hạn chế

- Ảnh đại diện lưu trong bộ nhớ riêng của app nên sẽ mất khi gỡ app. Đây là cách đề yêu cầu (không ghi ra bộ nhớ chung).
- Database đang ở `version = 1`. Nếu đổi cấu trúc bảng sau này cần viết `Migration`.
