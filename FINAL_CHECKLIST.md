# ✅ Checklist Kiểm tra - Bài tập TH3

## 📋 Trước khi nộp bài

Hãy kiểm tra các mục dưới đây để chắc chắn rằng ứng dụng đáp ứng tất cả yêu cầu.

---

## 🎯 Yêu cầu chung

- [ ] **AppBar hiển thị đúng format**
  - Format: `TH3 - [Tên Sinh viên] - [Mã SV]`
  - File: `MainActivity.kt` dòng ~42
  - Ví dụ: `TH3 - Trần Văn A - 20210123`
  - **❗ BẮTBUỘC:** Thay đổi tên và mã SV của bạn!

- [ ] **Dữ liệu từ API công khai**
  - Source: TheMealDB (https://www.themealdb.com)
  - API endpoint: `/filter.php?c=Seafood`
  - Dữ liệu thực tế, lấy từ mạng

- [ ] **Xử lý bất đồng bộ chính xác**
  - Dùng: `viewModelScope.launch` (coroutines)
  - Không block UI
  - Tự động cleanup khi ViewModel destroyed

---

## 🎨 Yêu cầu giao diện - 3 States

### ✔️ State 1: LOADING
Khi app khởi động hoặc bấm Retry:

- [ ] **Hiển thị CircularProgressIndicator**
  - Nằm giữa màn hình
  - Có hiệu ứng xoay
  - Màu primary theme

- [ ] **Hiển thị thông báo "Đang tải dữ liệu..."**
  - Có text `Đang tải dữ liệu...`
  - Hoặc tương tự

- [ ] **Không để màn hình trắng**
  - Luôn có nội dung
  - UX tốt

**Test:** Mở app → sẽ thấy Loading

### ✔️ State 2: SUCCESS
Khi dữ liệu tải thành công:

- [ ] **GridView với 2 cột**
  - Hiển thị danh sách các món ăn
  - Layout: 2 columns, fixed
  - Code: `GridCells.Fixed(2)`

- [ ] **Mỗi item là một Card**
  - Có border/shadow
  - Rounded corners
  - Padding hợp lý

- [ ] **Card chứa đầy đủ thông tin:**
  - [ ] Hình ảnh (AsyncImage)
  - [ ] Tên món ăn (strMeal)
  - [ ] Loại/Danh mục (strCategory)
  - [ ] Khu vực nấu ăn (strArea)

- [ ] **Text quá dài được cắt gọn**
  - Dùng: `maxLines = 1` + `overflow = TextOverflow.Ellipsis`
  - Không bị cắt ngiêng hay overlapping

- [ ] **Khoảng cách gọn gàng**
  - Padding: 8dp
  - Spacing: 8dp
  - Không quá rối

**Test:** Mở app → chờ tải → thấy GridView

### ✔️ State 3: ERROR
Khi có lỗi kết nối:

- [ ] **Thông báo lỗi rõ ràng**
  - Có icon ⚠️ hoặc title "Có lỗi xảy ra"
  - Hiển thị chi tiết lỗi
  - Ví dụ: "Lỗi: Unable to resolve host"

- [ ] **Nút "Thử lại" (Retry button)**
  - [ ] Button có label "Thử lại"
  - [ ] Button responsive (clickable)
  - [ ] Nằm dưới error message
  - [ ] Có đủ padding/margin

- [ ] **Click Retry sẽ gọi lại API**
  - [ ] Loading state xuất hiện lại
  - [ ] Nếu còn lỗi → hiển thị error message mới
  - [ ] Nếu thành công → hiển thị data

**Test:**
  1. Tắt WiFi/Mobile data
  2. Click "Thử lại"
  3. Sẽ thấy error message + button Retry
  4. Bật lại WiFi/Mobile
  5. Click Retry
  6. Data sẽ load thành công

---

## 💾 Yêu cầu Tổ chức Code

- [ ] **Code KHÔNG viết trong 1 file duy nhất**
  - ✅ Tách thành multiple files
  - ✅ Có folder `api/`, `model/`, `ui/`, etc.

- [ ] **Có Model class cho Food**
  - File: `model/Food.kt`
  - [ ] Có `@SerializedName` mapping từ JSON
  - [ ] Có properties: id, name, category, area, image, etc.

- [ ] **Có API Service (Retrofit)**
  - File: `api/MealApiService.kt`
  - [ ] Interface định nghĩa API endpoint
  - [ ] Dùng `@GET`, `@Query` annotations

- [ ] **Có RetrofitClient configuration**
  - File: `api/RetrofitClient.kt`
  - [ ] Setup Retrofit + OkHttp
  - [ ] Setup Gson converter
  - [ ] Logging interceptor (optional)

- [ ] **Có ViewModel quản lý state**
  - File: `ui/viewmodel/FoodViewModel.kt`
  - [ ] Dùng `viewModelScope` cho coroutines
  - [ ] Update UI state khi data thay đổi

- [ ] **Có UI State (Sealed Class)**
  - File: `ui/state/FoodUiState.kt`
  - [ ] 3 states: Loading, Success(foods), Error(message)
  - [ ] Type-safe

- [ ] **Có UI Components (Composables)**
  - File: `ui/screen/FoodMenuScreen.kt`
  - [ ] `FoodMenuScreen()` - main screen
  - [ ] `LoadingScreen()` - loading state
  - [ ] `SuccessScreen()` - success state
  - [ ] `ErrorScreen()` - error state
  - [ ] `FoodCard()` - item card

---

## 🛡️ Error Handling

- [ ] **API call bao quanh bởi try-catch**
  - File: `ui/viewmodel/FoodViewModel.kt`
  - Code example:
    ```kotlin
    try {
        val response = apiService.getMealsByCategory(category)
        _foodUiState.value = FoodUiState.Success(response.meals)
    } catch (e: Exception) {
        _foodUiState.value = FoodUiState.Error(e.message)
    }
    ```

- [ ] **Exception types được xử lý:**
  - [ ] Network errors (không internet)
  - [ ] Timeout errors
  - [ ] JSON parse errors
  - [ ] Other runtime exceptions

- [ ] **Error message hiển thị cho user**
  - Không để blank
  - Có thông tin hữu ích
  - Có nút Retry

---

## 🏗️ Dependencies & Configuration

- [ ] **Thêm dependencies trong build.gradle.kts**
  - [ ] Retrofit + Gson converter
  - [ ] OkHttp + Logging Interceptor
  - [ ] Coil (image loading)
  - [ ] Lifecycle ViewModel for Compose

- [ ] **Thêm Internet permission**
  - File: `AndroidManifest.xml`
  - Code: `<uses-permission android:name="android.permission.INTERNET" />`

- [ ] **Build successful**
  - Chạy: `./gradlew clean build -x test`
  - Result: BUILD SUCCESSFUL (không có lỗi)

---

## 📱 Build & Run

- [ ] **Project builds successfully**
  ```bash
  ./gradlew clean build -x test
  # Result: BUILD SUCCESSFUL
  ```

- [ ] **App runs trên emulator/device**
  - Click Run hoặc `./gradlew installDebug`
  - Không crash

- [ ] **App không crash khi:**
  - [ ] Khởi động
  - [ ] Đang loading
  - [ ] Load thành công
  - [ ] Click Retry khi lỗi
  - [ ] Quay lại từ landscape → portrait
  - [ ] Tắt/Bật internet

---

## 🎯 Testing (Optional)

- [ ] **Test Loading State**
  - App khởi động → thấy loading spinner
  - Có text "Đang tải dữ liệu..."

- [ ] **Test Success State**
  - App tải xong → thấy GridView
  - 2 cột, có hình ảnh, tên, loại, khu vực

- [ ] **Test Error State**
  - Tắt internet → click Retry
  - Thấy error message + button
  - Bật internet → click Retry lại → success

- [ ] **Test Text Truncation**
  - Tên dài bị cắt: "Abcdefghijklmnopqrst..." (không overflow)
  - Text không lồng lên nhau

- [ ] **Test Scrolling**
  - Kéo lên/xuống → load ảnh
  - Không lag
  - Performance tốt

---

## 📄 Documentation

- [ ] **Có README.md**
  - Hướng dẫn project
  - Cấu trúc thư mục
  - Cách thay đổi student info

- [ ] **Có TESTING_AND_CUSTOMIZATION.md**
  - Cách test 3 states
  - Cách customize settings

- [ ] **Có code comments**
  - Key sections có comment
  - Dễ hiểu

---

## 🚨 Final Checklist

**Trước nộp bài:**

1. [ ] **Thay đổi tên Sinh viên + Mã SV trong MainActivity.kt**
   - Đây là bước QUAN TRỌNG!
   - Format: `TH3 - [Tên của bạn] - [Mã SV]`

2. [ ] **Chạy build cuối cùng**
   ```bash
   ./gradlew clean build -x test
   ```

3. [ ] **Test tất cả 3 states:**
   - [ ] Loading state
   - [ ] Success state
   - [ ] Error state (tắt internet + click Retry)

4. [ ] **Kiểm tra không có errors/warnings**
   - [ ] Build successful
   - [ ] No runtime exceptions
   - [ ] Logcat sạch sẽ

5. [ ] **Documentation đầy đủ**
   - [ ] README.md
   - [ ] TESTING_AND_CUSTOMIZATION.md
   - [ ] Code có comments

6. [ ] **Prepare nộp bài**
   - [ ] Zip entire project folder
   - [ ] Include: `app/src/` + `build.gradle.kts` + `README.md`
   - [ ] File naming: `FoodMenu_[YourName]_[StudentID].zip`

---

## 🎉 Hoàn thành!

Nếu tất cả items đều ✅, bài tập của bạn đáp ứng đầy đủ yêu cầu!

**Chúc bạn nộp bài thành công!** 🚀

---

**Last Updated:** 6/3/2026
