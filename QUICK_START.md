# 🔧 Quick Fix Guide - Những thay đổi cần làm

## ⚡ TÓM TẮT NHANH

**Bài tập này yêu cầu BẮT BUỘC thay đổi 1 thứ:**
- Tên Sinh viên + Mã SV trong AppBar

---

## 🔴 BƯỚC 1: THAY ĐỔI STUDENT INFO (BẮTBUỘC!)

### File: `MainActivity.kt`
**Đường dẫn:** `app/src/main/java/com/example/foodmenu/MainActivity.kt`

**Tìm dòng ~42:**
```kotlin
text = "TH3 - Nguyễn Văn A - 20210123",
```

**Thay bằng (ví dụ):**
```kotlin
text = "TH3 - Trần Văn B - 20210456",
```

**Chi tiết:**
- `Trần Văn B` = Tên sinh viên (THAY ĐỔI)
- `20210456` = Mã sinh viên (THAY ĐỔI)

**Nếu không thay đổi:** ❌ Sẽ bị chấm -5 điểm (có thể)

---

## ✅ BƯỚC 2: BUILD & TEST

### Build project:
```bash
cd c:\Users\Admin\AndroidStudioProjects\FoodMenu
.\gradlew clean build -x test
```

**Kỳ vọng:**
```
BUILD SUCCESSFUL in 59s
```

❌ Nếu build fail:
- Check import statements
- Check AndroidManifest.xml có `<uses-permission android:name="android.permission.INTERNET" />`

### Run app:
- Click **Run** button trong Android Studio hoặc
- Chạy: `.\gradlew installDebug`

---

## 🎮 BƯỚC 3: TEST 3 STATES

### Loading State (Tự động):
- Ứng dụng sẽ thấy spinner + "Đang tải dữ liệu..."

### Success State (Tự động):
- Sau vài giây → GridView xuất hiện
- 2 cột các món ăn với hình ảnh

### Error State (Thủ công):
1. Tắt WiFi/Mobile data
2. Click nút "Thử lại" (một lần hoặc nhiều lần)
3. Sẽ thấy:
   ```
   ⚠️ Có lỗi xảy ra
   Lỗi: Unable to resolve host...
   [Thử lại]
   ```
4. Bật lại internet
5. Click "Thử lại" → thấy data load lại

✅ Nếu tất cả 3 states hoạt động → hoàn thành!

---

## 📝 BƯỚC 4: DOCUMENTATION (OPTIONAL)

Ứng dụng đã có 4 tài liệu sẵn:

1. **README.md** - Hướng dẫn tổng quát
2. **TESTING_AND_CUSTOMIZATION.md** - Cách test & tùy chỉnh
3. **TECHNICAL_DOCUMENTATION.md** - Chi tiết kỹ thuật
4. **FINAL_CHECKLIST.md** - Checklist kiểm tra

**Bạn nên read:**
- README.md (để hiểu project)
- FINAL_CHECKLIST.md (để verify tất cả yêu cầu)

---

## 🎯 OPTIONAL: CUSTOMIZATIONS (Không bắt buộc)

Nếu bạn muốn tùy chỉnh thêm:

### A. Thay đổi loại món ăn
**File:** `FoodViewModel.kt` dòng 22

Từ: `fetchFoods()` → Thành: `fetchFoods("Dessert")`

Các option:
- `Dessert` (tráng miệng)
- `Breakfast` (bữa sáng)
- `Pasta` (mì)
- `Seafood` (hải sản - default)

### B. Thay đổi số cột Grid
**File:** `FoodMenuScreen.kt` dòng 77

Từ: `GridCells.Fixed(2)` → Thành: `GridCells.Fixed(3)`

Result: 3 cột thay vì 2 cột

### C. Thể test Error state dễ hơn
**File:** `RetrofitClient.kt` dòng 8

Tạm thời thay:
```kotlin
private const val BASE_URL = "https://www.themealdb.com/api/json/v1/1/"
```

Thành:
```kotlin
private const val BASE_URL = "https://invalid.url.com/api/"
```

Lúc này app sẽ lỗi → click Retry để test

**Nhớ thay lại khi xong test!**

---

## 🐛 TROUBLESHOOTING

| Problem | Solution |
|---------|----------|
| Build fails | Chạy `./gradlew clean build` |
| Hình không load | Check internet, wait longer |
| App crash | Check Logcat for error |
| Error state không có Retry button | Check FoodMenuScreen.kt ErrorScreen() function |
| AppBar shows old name | Clean build + reinstall |

---

## ✨ PROJECT STRUCTURE

```
app/src/main/
├── java/com/example/foodmenu/
│   ├── MainActivity.kt                    ← THAY ĐỔI STUDENT INFO HERE
│   ├── api/
│   │   ├── MealApiService.kt
│   │   └── RetrofitClient.kt
│   ├── model/
│   │   └── Food.kt
│   ├── ui/
│   │   ├── screen/
│   │   │   └── FoodMenuScreen.kt
│   │   ├── state/
│   │   │   └── FoodUiState.kt
│   │   ├── viewmodel/
│   │   │   └── FoodViewModel.kt          ← CHANGE CATEGORY HERE
│   │   └── theme/
│   └── AndroidManifest.xml
├── res/
└── README.md, TESTING_AND_CUSTOMIZATION.md, etc.
```

---

## 🚀 NEXT STEPS

### Nộp bài:
1. ✅ Thay đổi Student Info → MainActivity.kt
2. ✅ Build project → `./gradlew clean build -x test`
3. ✅ Test 3 states (Loading, Success, Error)
4. ✅ Archive project → `FoodMenu_YourName_ID.zip`
5. ✅ Nộp file

### Bonus:
- Đọc FINAL_CHECKLIST.md để chắc không quên gì
- Đọc TECHNICAL_DOCUMENTATION.md để hiểu code sâu hơn

---

## 📞 QUICK REFERENCE

| Mục đích | File | Dòng |
|----------|------|------|
| **Thay Student Name** | MainActivity.kt | ~42 |
| **Thay Category** | FoodViewModel.kt | ~22 |
| **Thay Grid Columns** | FoodMenuScreen.kt | ~77 |
| **Kiểm tra Build** | Terminal | `./gradlew build` |
| **Xem API Logs** | Logcat | Filter: OkHttp |

---

## ✅ FINAL CHECKLIST (1 MINUTE)

- [ ] Thay tên Student + Mã SV trong MainActivity.kt
- [ ] Build: `./gradlew clean build -x test` → SUCCESS
- [ ] Run app → thấy Loading
- [ ] Chờ → thấy Success (GridView)
- [ ] Tắt internet → click Retry → thấy Error
- [ ] Bật internet → click Retry → Success

✅ **Bài tập hoàn thành!**

---

**Bắt đầu nào! 🎉**

Chỉ cần thay đổi **1 thứ**: Student Info trong MainActivity.kt

Sau đó build & test là xong! 🚀
