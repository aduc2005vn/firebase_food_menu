# Ứng dụng Food Menu - Hướng dẫn và Tài liệu

## Tổng quan

Ứng dụng **Food Menu** là một Android app được xây dựng bằng **Kotlin** và **Jetpack Compose**, cho phép người dùng xem danh sách các món ăn từ một API công khai. Ứng dụng xử lý đầy đủ 3 trạng thái: **Đang tải (Loading)**, **Thành công (Success)**, và **Lỗi (Error)** với nút Retry.

## Cấu trúc dự án

```
app/src/main/
├── java/com/example/foodmenu/
│   ├── MainActivity.kt                    # Activity chính
│   ├── api/
│   │   ├── MealApiService.kt             # Retrofit service interface
│   │   └── RetrofitClient.kt             # Cấu hình Retrofit client
│   ├── model/
│   │   └── Food.kt                       # Data class cho Food và MealResponse
│   ├── ui/
│   │   ├── screen/
│   │   │   └── FoodMenuScreen.kt         # UI components (Loading, Success, Error)
│   │   ├── state/
│   │   │   └── FoodUiState.kt            # Sealed class cho UI states
│   │   ├── theme/
│   │   │   ├── Color.kt
│   │   │   ├── Theme.kt
│   │   │   └── Type.kt
│   │   └── viewmodel/
│   │       └── FoodViewModel.kt          # ViewModel quản lý trạng thái
│   └── (resources)
└── (build files)
```

## Tính năng chính

### 1. **Loading State** (Trạng thái Đang tải)
- Hiển thị `CircularProgressIndicator` khi lần đầu tải dữ liệu
- Hiển thị thông báo "Đang tải dữ liệu..."
- Không để màn hình trắng tinh

### 2. **Success State** (Trạng thái Thành công)
- Hiển thị danh sách món ăn trong một **GridView** (2 cột)
- Mỗi item là một **Card** chứa:
  - Hình ảnh món ăn (với border radius)
  - Tên món ăn
  - Loại/Danh mục
  - Khu vực nấu ăn
  - Text được cắt gọn khi quá dài (ellipsis)

### 3. **Error State** (Trạng thái Lỗi)
- Hiển thị thông báo lỗi rõ ràng
- Cung cấp nút **"Thử lại"** để người dùng gọi lại API
- Xử lý các lỗi mạng (connection error, timeout, etc.)

## Thay đổi thông tin Sinh viên (Tên & Mã SV)

Để thay đổi tên và mã sinh viên trong AppBar, mở file **MainActivity.kt** và tìm dòng:

```kotlin
Text(
    text = "TH3 - Nguyễn Văn A - 20210123",
    ...
)
```

Thay thế **"Nguyễn Văn A"** bằng tên của bạn và **"20210123"** bằng mã sinh viên của bạn.

**Ví dụ:**
```kotlin
Text(
    text = "TH3 - Trần Thị B - 20210456",
    ...
)
```

## Nguồn dữ liệu

Ứng dụng sử dụng **TheMealDB API** - một public API miễn phí cung cấp dữ liệu về các món ăn từ khắp nơi trên thế giới.

- **Base URL:** `https://www.themealdb.com/api/json/v1/1/`
- **Endpoint hiện tại:** `filter.php?c=Seafood` (lọc các món ăn hải sản)

Bạn có thể thay đổi category bằng cách sửa tham số `category` trong `FoodViewModel.kt`:

```kotlin
fun fetchFoods(category: String = "Seafood") {  // Thay "Seafood" bằng category khác
    ...
}
```

**Các category phổ biến:**
- Seafood (Hải sản)
- Breakfast (Bữa sáng)
- Dessert (Tráng miệng)
- Pasta (Mì)
- Etc.

## Xử lý lỗi mạng (Try-Catch)

Tất cả các hàm gọi API đều được bao bọc bởi **try-catch** để xử lý các exception:

```kotlin
// Trong FoodViewModel.kt
try {
    val response = apiService.getMealsByCategory(category)
    // ... xử lý response
} catch (e: Exception) {
    _foodUiState.value = FoodUiState.Error(
        "Lỗi: ${e.message ?: "Không thể kết nối đến máy chủ"}"
    )
}
```

## Các thư viện sử dụng

1. **Retrofit 2.9.0** - HTTP client cho gọi API
2. **OkHttp 4.11.0** - Networking library
3. **Gson** - JSON serialization/deserialization
4. **Coil 2.5.0** - Image loading library
5. **Jetpack Compose** - UI framework
6. **Lifecycle ViewModel** - State management

## Chạy ứng dụng

1. Mở project trong Android Studio
2. Kết nối thiết bị Android hoặc khởi động emulator
3. Run `MainActivity` (Shift + F10 hoặc Click "Run" button)
4. Ứng dụng sẽ hiển thị danh sách các món ăn

## Kiểm tra 3 trạng thái

### **1. Testing Loading State**
- Ứng dụng tự động hiển thị Loading state khi khởi động

### **2. Testing Success State**
- Khi dữ liệu tải thành công, bạn sẽ thấy GridView với danh sách các món ăn

### **3. Testing Error State**
```kotlin
// Để test lỗi, có thể tạm thời sửa API endpoint thành sai:
// Trong RetrofitClient.kt, thay đổi BASE_URL:
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/INVALID/"
```

Sau khi làm vậy:
- Ứng dụng sẽ hiển thị lỗi
- Click nút "Thử lại" sẽ thử gọi lại API

## Notes

- Ứng dụng cần **Internet permission** (đã thêm trong AndroidManifest.xml)
- Tất cả UI khác Compose state management đều được xử lý đúng cách
- Code được tổ chức rõ ràng trong các folder riêng biệt
- Không có code viết trong một file duy nhất

---

**Hoàn thành bài tập TH3 - Gọi dữ liệu từ mạng (API public) - Loading & Error UI**
