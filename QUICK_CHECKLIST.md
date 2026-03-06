# ⚡ QUICK CHECKLIST - Làm Ngay

## 🔴 BƯỚC 1: Firebase Setup (10 phút)
- [ ] Vào https://console.firebase.google.com
- [ ] Create project: `FoodMenu`
- [ ] Create Realtime Database (asia-southeast1)
- [ ] Download `google-services.json`

## 🟠 BƯỚC 2: Replace File (1 phút)
**Vị trí:** `app/google-services.json`
- [ ] Copy file vừa download vào thư mục `app/` của project
- [ ] Overwrite file cũ

## 🟡 BƯỚC 3: Build (5 phút)
```powershell
cd c:\Users\Admin\AndroidStudioProjects\FoodMenu
.\gradlew clean build -x test
```
- [ ] Build SUCCESS ✅

## 🟢 BƯỚC 4: Run (5 phút)
1. Mở Android Studio
2. Click **Run** button (Shift+F10)
3. Chọn emulator hoặc device
4. Chờ app cài đặt (1-2 phút)
- [ ] App khởi động ✅

## 🔵 BƯỚC 5: Test (10 phút)
- [ ] **Loading**: Thấy spinner khi khởi động
- [ ] **Success**: 5 foods hiển thị sau 3 giây
- [ ] **Click Food**: Mở detail screen
- [ ] **Edit**: Thay đổi thông tin → Save → Check list update
- [ ] **Delete**: Xóa 1 food → Check list update
- [ ] **Error**: Tắt internet → Click Retry (test error state)
- [ ] **AppBar**: Hiển thị "TH3 - Vũ Anh Đức - 2351060432"

---

## 📋 Verify All Features

| Feature | Test | ✅/❌ |
|---------|------|-------|
| Loading State | Thấy spinner | ☐ |
| Success State | Thấy 5 foods | ☐ |
| Error State | Tắt WiFi, thấy error | ☐ |
| Retry Button | Click Retry khi error | ☐ |
| Click Food → Detail | Mở chi tiết | ☐ |
| Edit Form | Thay đổi fields | ☐ |
| Update Data | Save → back → check update | ☐ |
| Delete Food | Xóa → check list | ☐ |
| Navigation | Back button to list | ☐ |
| Student Info | AppBar hiển thị đúng | ☐ |

---

## ⏱️ Estimated Time
- **Firebase Setup:** 10 min
- **Replace google-services.json:** 1 min
- **Build:** 5 min
- **Run:** 5 min
- **Test:** 10 min
- **Total:** ~30 minutes

---

## 🎯 Final Submission
```
Zip file: FoodMenu_VuAnhDuc_2351060432.zip
Include: Entire project folder
```

---

Good luck! 🚀
