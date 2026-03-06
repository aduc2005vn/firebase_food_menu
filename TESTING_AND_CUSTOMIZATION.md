# Hướng dẫn Testing và Customization

## Cách test 3 trạng thái (Loading, Success, Error)

### 1. **Testing Loading State**
Trạng thái Loading sẽ hiển thị tự động khi:
- Ứng dụng khởi động lần đầu
- Người dùng click nút "Thử lại" và quá trình fetch đang diễn ra

**Cách nhìn thấy Loading lâu hơn:**
- Mở Device Settings → Developer Options → Network Speed Throttling → chọn tốc độ chậm (Slow)
- Hoặc mở Logcat và xem dòng loading đang chạy

### 2. **Testing Success State**
Khi data tải thành công, bạn sẽ thấy:
- GridView với 2 cột
- Hình ảnh các món ăn
- Tên, loại, khu vực nấu ăn
- Tất cả text được truncate với "..." nếu quá dài

**Dữ liệu thực tế đến từ TheMealDB API.**

### 3. **Testing Error State**
Có 2 cách để test lỗi:

#### **Cách 1: Tắt Internet (Easiest)**
1. Mở ứng dụng (sẽ load thành công)
2. Tắt WiFi/Mobile Data
3. Click nút "Thử lại"
4. Sẽ thấy Error screen

#### **Cách 2: Thay đổi API endpoint (Test Invalid URL)**
Sửa trong file `RetrofitClient.kt`:

```kotlin
// TRƯỚC:
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"

// SAU (invalid):
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/INVALID/"
```

Sau khi thay đổi, build lại:
- Ứng dụng sẽ lỗi ngay khi mở
- Click "Thử lại" để test retry logic

#### **Cách 3: Thay đổi category thành invalid**
Sửa trong file `FoodViewModel.kt`:

```kotlin
// Trong init block hoặc fetchFoods():
fun fetchFoods(category: String = "INVALID_CATEGORY") {
    ...
}
```

## Customization Guide

### **1. Thay đổi Sinh viên Info**
**File:** `MainActivity.kt` (dòng ~42)

```kotlin
CenterAlignedTopAppBar(
    title = {
        Text(
            text = "TH3 - [Tên của bạn] - [Mã SV]",  // <-- Thay đây
            ...
        )
    },
    ...
)
```

**Ví dụ:**
```kotlin
text = "TH3 - Phạm Minh Tuấn - 20211234"
```

### **2. Thay đổi Category món ăn**
**File:** `FoodViewModel.kt` (dòng ~22)

```kotlin
init {
    fetchFoods("Seafood")  // <-- Thay category này
}

fun fetchFoods(category: String = "Seafood") {  // <-- Cũng thay ở đây
    ...
}
```

**Các category có sẵn:**
- Seafood (Hải sản) - DEFAULT
- Breakfast (Bữa sáng)
- Dessert (Tráng miệng)
- Pasta (Mì)
- Vegetarian (Chay)
- Chicken (Gà)
- Beef (Thịt bò)
- Vegan (Vegan)

### **3. Thay đổi số cột Grid**
**File:** `FoodMenuScreen.kt` (dòng ~77)

```kotlin
LazyVerticalGrid(
    columns = GridCells.Fixed(2),  // <-- 2 = 2 cột, thay thành 3 cho 3 cột
    ...
)
```

### **4. Thay đổi Colors**
**File:** `ui/theme/Color.kt`

```kotlin
val primaryColor = Color(0xFF...)  // Thay RGB value
```

Sau đó import và dùng trong theme.

### **5. Timeout và các cấu hình Network**
**File:** `RetrofitClient.kt` (dòng ~12-14)

```kotlin
return OkHttpClient.Builder()
    .addInterceptor(loggingInterceptor)
    .connectTimeout(30, TimeUnit.SECONDS)  // <-- Thay 30 -> số giây khác
    .readTimeout(30, TimeUnit.SECONDS)     // <-- Thay 30 -> số giây khác
    .build()
```

## Debugging Tips

### **1. Xem API logs**
Tất cả API requests đều được log nhờ `HttpLoggingInterceptor`. Mở **Logcat** (Android Studio) -> Filter `MealApiService` hoặc `OkHttp`:

```
I/Retrofit: Making request to: https://www.themealdb.com/api/json/v1/1/filter.php?c=Seafood
...
I/okhttp: Response: 200 OK
```

### **2. Thêm Debug logs**
Sửa trong `FoodViewModel.kt`:

```kotlin
try {
    val response = apiService.getMealsByCategory(category)
    Log.d("FoodViewModel", "Fetched ${response.meals?.size} foods")
    ...
} catch (e: Exception) {
    Log.e("FoodViewModel", "Error: ${e.message}", e)  // <-- Log error
    ...
}
```

Nhớ import:
```kotlin
import android.util.Log
```

### **3. Test network mocking**
Để test mà không cần internet thực, có thể dùng MockWebServer từ OkHttp.

## Các thay đổi tối thường làm

| Task | File | Dòng |
|------|------|------|
| Thay tên SV | MainActivity.kt | ~42 |
| Thay category | FoodViewModel.kt | ~22 |
| Thay số cột | FoodMenuScreen.kt | ~77 |
| Thay timeout | RetrofitClient.kt | ~12-14 |
| Thay theme color | Color.kt | Various |

---

**Happy Coding! 🚀**
