# Tóm tắt Triển khai - Bài tập TH3

## 📱 Ứng dụng Food Menu - Hoàn thành

**Sinh viên cần sửa:** Thay đổi tên và mã sinh viên trong `MainActivity.kt` dòng ~42

---

## ✅ Yêu cầu đã hoàn thành

### 1️⃣ **Yêu cầu chung**
- ✅ Ứng dụng lấy dữ liệu thực tế qua API công khai (TheMealDB)
- ✅ Xử lý luồng bất đồng bộ (async/await với coroutines)
- ✅ AppBar hiển thị: **TH3 - [Họ tên] - [Mã SV]** *(cần sửa tên/mã)*

### 2️⃣ **Yêu cầu giao diện - 3 Trạng thái**

#### **Trạng thái 1: Loading (Đang tải)**
```
✅ CircularProgressIndicator được hiển thị
✅ Thông báo "Đang tải dữ liệu..."
✅ Không để màn hình trắng (blank screen)
✅ Tự động xuất hiện khi app khởi động
```
**Nơi code:** `ui/screen/FoodMenuScreen.kt` - hàm `LoadingScreen()`

#### **Trạng thái 2: Success (Thành công)**
```
✅ GridView hiển thị với 2 cột
✅ Card item chứa:
   - Hình ảnh (AsyncImage từ Coil)
   - Tên món ăn
   - Loại/Danh mục
   - Khu vực nấu ăn
✅ Text dài được cắt gọn (ellipsis)
✅ Layout gọn gàng, khoảng cách hợp lý
```
**Nơi code:** `ui/screen/FoodMenuScreen.kt` - hàm `SuccessScreen()` + `FoodCard()`

#### **Trạng thái 3: Error (Lỗi + Retry)**
```
✅ Thông báo lỗi rõ ràng
✅ Nút "Thử lại" (Retry button)
✅ Click nút sẽ gọi lại API
✅ Xử lý lỗi mạng (network error, timeout, etc.)
```
**Nơi code:** `ui/screen/FoodMenuScreen.kt` - hàm `ErrorScreen()`

### 3️⃣ **Yêu cầu tổ chức code**

```
✅ Code KHÔNG viết trong 1 file duy nhất
✅ Tách thành các folder riêng:
   ├── api/              (MealApiService, RetrofitClient)
   ├── model/            (Food data class)
   ├── ui/
   │   ├── screen/       (UI components - Loading/Success/Error)
   │   ├── state/        (FoodUiState sealed class)
   │   ├── viewmodel/    (FoodViewModel)
   │   └── theme/        (Color, Theme, Type)
   └── MainActivity.kt

✅ Try-catch xử lý lỗi API
```
**Nơi code:** `ui/viewmodel/FoodViewModel.kt` dòng 26-37

---

## 📋 File cần sửa

### 🔴 **QUAN TRỌNG: Thay đổi Sinh viên Info**

**File:** [app/src/main/java/com/example/foodmenu/MainActivity.kt](app/src/main/java/com/example/foodmenu/MainActivity.kt#L42)

**Dòng ~42:**
```kotlin
// TRƯỚC:
text = "TH3 - Nguyễn Văn A - 20210123",

// SAU (ví dụ):
text = "TH3 - Trần Văn B - 20210456",
```

---

## 🗂️ File được tạo

| File | Mục đích |
|------|---------|
| [MainActivity.kt](app/src/main/java/com/example/foodmenu/MainActivity.kt) | Activity chính, AppBar, UI integration |
| [FoodViewModel.kt](app/src/main/java/com/example/foodmenu/ui/viewmodel/FoodViewModel.kt) | Quản lý state, fetch data |
| [FoodUiState.kt](app/src/main/java/com/example/foodmenu/ui/state/FoodUiState.kt) | Sealed class: Loading\|Success\|Error |
| [FoodMenuScreen.kt](app/src/main/java/com/example/foodmenu/ui/screen/FoodMenuScreen.kt) | UI components (3 states) |
| [Food.kt](app/src/main/java/com/example/foodmenu/model/Food.kt) | Data model |
| [MealApiService.kt](app/src/main/java/com/example/foodmenu/api/MealApiService.kt) | Retrofit interface |
| [RetrofitClient.kt](app/src/main/java/com/example/foodmenu/api/RetrofitClient.kt) | API client config |
| [build.gradle.kts](app/build.gradle.kts) | Dependencies (Retrofit, Coil, etc.) |
| [libs.versions.toml](gradle/libs.versions.toml) | Version catalog |
| [AndroidManifest.xml](app/src/main/AndroidManifest.xml) | Internet permission |
| [README.md](README.md) | Dokumentasi project |
| [TESTING_AND_CUSTOMIZATION.md](TESTING_AND_CUSTOMIZATION.md) | Hướng dẫn testing & tùy chỉnh |

---

## 🚀 Cách chạy ứng dụng

### **1. Sửa Student Info** *(BẮTBUỘC)*
Mở `MainActivity.kt` → sửa dòng ~42 → thêm tên và mã SV

### **2. Build & Run**
```bash
# Terminal trong Android Studio:
./gradlew build -x test

# Hoặc click Run button (Shift+F10)
```

### **3. Test 3 States**

**Loading State:**
- Tắt internet → click Retry
- Hoặc chọn Device Settings → Network Speed Throttling

**Success State:**
- App khởi động → sẽ thấy danh sách 2 cột

**Error State:**
- Tắt WiFi/Mobile → click Retry button
- Sẽ hiển thị error message + Retry button

---

## 🔧 Customization

### Thay đổi loại món ăn (Category)
**File:** `FoodViewModel.kt` dòng 22
```kotlin
fun fetchFoods(category: String = "Seafood")  // Thay "Seafood"
```

### Thay đổi số cột Grid
**File:** `FoodMenuScreen.kt` dòng 77
```kotlin
columns = GridCells.Fixed(2)  // Thay 2 -> 3 cho 3 cột
```

### Thay đổi API endpoint
**File:** `RetrofitClient.kt` dòng 8
```kotlin
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
```

---

## 📊 Kiến trúc dự án

```
┌─────────────────────────────────────┐
│        MainActivity (UI)             │
│   (AppBar + FoodMenuScreen)         │
└──────────────┬──────────────────────┘
               │
               ├─→ FoodViewModel (State Management)
               │      ├─→ FoodUiState (Sealed Class)
               │      │    ├─ Loading
               │      │    ├─ Success(foods)
               │      │    └─ Error(message)
               │      │
               │      └─→ API Service
               │           └─→ RetrofitClient
               │
               └─→ UI Screen Components
                    ├─ LoadingScreen()
                    ├─ SuccessScreen(foods) + FoodCard()
                    └─ ErrorScreen(message, onRetry)

┌─────────────────────────────────────┐
│    API: TheMealDB (Public Free)     │
│ https://www.themealdb.com/api/...   │
└─────────────────────────────────────┘
```

---

## ✨ Công nghệ sử dụng

| Công nghệ | Phiên bản | Mục đích |
|-----------|----------|---------|
| Kotlin | 2.0.21 | Ngôn ngữ |
| Jetpack Compose | 2024.09.00 | UI Framework |
| Retrofit | 2.9.0 | HTTP Client |
| OkHttp | 4.11.0 | Networking |
| Coil | 2.5.0 | Image Loading |
| Gson | 2.10.1 | JSON Parsing |
| Lifecycle ViewModel | 2.7.0 | State Management |

---

## 📝 Ghi chú

1. **Build Status:** ✅ BUILD SUCCESSFUL (59s, 90 tasks)
2. **Compilation Errors:** ❌ NONE
3. **Ready for Deployment:** ✅ YES
4. **Documentation:** ✅ README.md + TESTING_AND_CUSTOMIZATION.md

---

## 🆘 Troubleshooting

| Vấn đề | Giải pháp |
|--------|----------|
| Build lỗi về dependencies | Chạy `./gradlew clean build` |
| Hình ảnh không load | Kiểm tra internet connection |
| Error state bị stuck | Click Retry button hoặc bật lại internet |
| AppBar không hiển thị tên | Sửa MainActivity.kt dòng ~42 |

---

## 📞 Support

Tất cả code đều có comments rõ ràng. Xem thêm:
- `README.md` - Tổng quan project
- `TESTING_AND_CUSTOMIZATION.md` - Chi tiết về testing & tùy chỉnh

---

**✅ Bài tập TH3 hoàn thành!** 🎉

**Sinh viên:** _(thay đổi trong MainActivity.kt)_  
**Mã SV:** _(thay đổi trong MainActivity.kt)_  
**Ngày hoàn thành:** 6/3/2026
