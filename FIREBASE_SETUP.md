# 🔥 Firebase Setup - Chi tiết từng bước

## ⚡ Điều cần làm NGAY (Bắt buộc!)

### Bước 1: Tạo Firebase Project

1. Vào https://console.firebase.google.com
2. Click **"Create Project"**
3. Nhập tên: `FoodMenu`
4. Accept terms → Continue
5. **Bỏ chọn** "Enable Google Analytics" (không cần)
6. Click **"Create project"**
7. Chờ 2-3 phút cho project tạo xong

---

## Bước 2: Tạo Realtime Database

1. Sau khi project tạo xong, click **"Realtime Database"** (sidebar trái)
2. Click **"Create Database"**
3. **Region**: Chọn gần nhất (VD: `asia-southeast1` cho Việt Nam)
4. **Security Rules**: **Start in test mode** (tạm thời, sau là production)
5. Click **"Enable"**
6. Chờ database initialize

---

## Bước 3: Download google-services.json

1. Vào **Project Settings** (⚙️ icon góc phải thanh bar)
2. Tab **"General"**
3. Scroll down → tìm "Your apps"
4. Nếu chưa có app Android:
   - Click **"Add app"** → chọn **Android**
   - Package name: `com.example.foodmenu`
   - App nickname: `FoodMenu`
   - Click **"Register app"**

5. Click **"Download google-services.json"**
6. **Lưu file vào**: `app/google-services.json` (thay thế file hiện tại)

---

## Bước 4: Build & Run

```bash
cd c:\Users\Admin\AndroidStudioProjects\FoodMenu

# Build
.\gradlew clean build -x test

# Run (Click Run button hoặc):
.\gradlew installDebug
```

---

## Bước 5: Test trên Emulator

1. Mở Android Studio
2. **Tools** → **Device Manager** → **Create Device** (nếu chưa có)
3. Launch emulator
4. Click **Run** (Shift+F10) hoặc chạy `./gradlew installDebug`
5. Chờ app cài đặt (~1-2 phút)

---

## 🎯 Test Features

### ✅ Loading State
- App khởi động → thấy Loading spinner

### ✅ Success State
- Chờ ~3 giây → thấy GridView 2 cột
- 5 sample foods từ Firebase

### ✅ Click Food → Detail Screen
1. Click une công food → mở detail
2. Thấy:
   - Hình ảnh lớn
   - Tên, loại, khu vực
   - Hướng dẫn nấu ăn
   - Buttons: Edit, Delete, Back

### ✅ Edit Food
1. Click **Edit** button
2. Form xuất hiện với các trường:
   - Tên
   - Loại
   - Khu vực
   - URL hình ảnh
   - Tags
   - Hướng dẫn
3. Thay đổi tên (VD: "Cơm Tấm" → "Cơm Tấm Ngon")
4. Click **Lưu**
5. Quay lại list → thấy tên đã thay đổi

### ✅ Delete Food
1. Trong detail screen, click **Delete**
2. Quay lại list
3. Food không còn trong danh sách

### ✅ Error State
1. Tắt internet (WiFi/Mobile)
2. Click **Retry** button
3. Thấy error message
4. Bật internet lại
5. Click **Retry** → data load thành công

---

## 🆘 Troubleshooting

| Vấn đề | Giải pháp |
|--------|----------|
| **Build fail với "Missing project_info"** | Đảm bảo `app/google-services.json` có thẳng cấu trúc JSON đúng |
| **Firebase connection fails** | Kiểm tra internet, Firebase project đã tạo Realtime Database chưa |
| **Data không load** | Kiểm tra Firebase Rules (phải ở test mode hoặc allow read/write) |
| **App crash khi click food** | Kiểm tra Logcat có lỗi gì |
| **Edit không update** | Kiểm tra Firebase database → `/foods` folder có data chưa |

### Firebase Rules - Nếu data không update:
```json
{
  "rules": {
    ".read": true,
    ".write": true
  }
}
```
1. Vào Firebase Console → Realtime Database
2. Tab **"Rules"**
3. Paste code trên
4. Click **"Publish"**

---

## 📱 App Info

**AppBar:** `TH3 - Vũ Anh Đức - 2351060432`

**Screens:**
- List Screen: GridView 2 cột
- Detail Screen: Chi tiết + Edit
- Navigation: Click food → detail, Back button → list

**Features:**
- ✅ Loading/Success/Error states
- ✅ Firebase CRUD (Create, Read, Update, Delete)
- ✅ Edit form
- ✅ Delete with confirmation
- ✅ Real-time sync

---

## 🎓 Yêu cầu Bài Tập - ĐÃ HOÀN THÀNH

✅ **Gọi dữ liệu từ Firebase** - Dùng Firebase Realtime DB
✅ **Loading UI** - CircularProgressIndicator
✅ **Success UI** - GridView 2 cột
✅ **Error UI + Retry** - Error screen + Retry button
✅ **Try-catch** - Tất cả Firebase calls
✅ **Tổ chức code** - Tách files/folders
✅ **Edit functionality** - Detail screen + Edit form
✅ **Delete functionality** - Delete button

---

## 📝 Next Steps

1. ✅ Download `google-services.json` từ Firebase
2. ✅ Thay file `app/google-services.json`
3. ✅ Build & Run
4. ✅ Test tất cả features
5. ✅ Nộp bài

---

**Chúc bạn thành công! 🚀**

Có gì thắc mắc hay cần help thêm không?
