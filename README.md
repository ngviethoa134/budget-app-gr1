# 📱 Smart Budget Tracker
**Ứng dụng quản lý tài chính cá nhân thông minh với khả năng tự động hóa và báo cáo chuyên sâu.**

Budget Tracker là giải pháp toàn diện giúp bạn theo dõi chi tiêu, lập kế hoạch ngân sách và phân tích thói quen tài chính một cách tự động và bảo mật.

## ✨ Tính năng nổi bật

### 1. 🤖 Tự động theo dõi giao dịch (SMS Tracking)
*   Tự động nhận diện tin nhắn biến động số dư từ các ngân hàng (Vietcombank, Techcombank, Momo...).
*   Bóc tách số tiền, loại giao dịch (Thu/Chi) và lưu vào lịch sử ngay lập tức.
*   Hỗ trợ đa định dạng tiền tệ (VND, $, d).

### 2. 📊 Báo cáo & Phân tích chuyên sâu
*   **Spending Overview**: Theo dõi tổng quan ngân sách với thanh tiến độ đổi màu thông minh (Xanh/Cam/Đỏ).
*   **Monthly Summary**: Bảng tổng kết hàng tháng chi tiết với các chỉ số: Tổng thu, Tổng chi, Tiền tiết kiệm thuần.
*   **Spending Advice**: Đưa ra lời khuyên tài chính dựa trên dữ liệu thực tế của bạn.

### 3. 🔍 Lịch sử giao dịch thông minh
*   Tìm kiếm nhanh theo tên cửa hàng hoặc nội dung.
*   Bộ lọc đa năng: Theo khoảng ngày (Date Range), Theo danh mục (Category).
*   Sắp xếp linh hoạt: Theo ngày mới nhất hoặc giá trị giao dịch cao nhất.

### 4. ⚙️ Cá nhân hóa & Bảo mật
*   **Supabase Auth**: Đăng ký và đăng nhập bảo mật bằng Email.
*   **Session Persistence**: Ghi nhớ đăng nhập để trải nghiệm không bị gián đoạn.
*   **Đa tiền tệ**: Hỗ trợ chuyển đổi hiển thị giữa **VND (₫)** và **USD ($)** trên toàn ứng dụng.
*   **Quản lý ngân sách**: Thiết lập hạn mức chi tiêu riêng cho từng hạng mục (Ăn uống, Đi lại, Mua sắm...).

---

## 🛠 Tech Stack
*   **Language**: Kotlin
*   **UI Framework**: Jetpack Compose (Material 3)
*   **Architecture**: MVVM (Model-View-ViewModel)
*   **Local Database**: Room Persistence Library
*   **Local Storage**: Jetpack DataStore (Preferences)
*   **Backend/Auth**: Supabase SDK
*   **Network**: Ktor Client

---

## 🚀 Hướng dẫn cài đặt (Install Guide)

### 1. Yêu cầu hệ thống
*   Android Studio Ladybug (hoặc mới hơn).
*   JDK 11 hoặc 17.
*   Điện thoại Android (Android 7.0 / API 24 trở lên).

### 2. Cấu hình Backend (Supabase)
Ứng dụng sử dụng Supabase để quản lý tài khoản. Bạn cần điền API Key cá nhân:
1.  Truy cập [Supabase Dashboard](https://supabase.com/).
2.  Tạo project mới và lấy **Project URL** và **Anon Key**.
3.  Mở file `app/src/main/java/com/example/myapplication/SupabaseClient.kt`.
4.  Thay thế thông tin vào các biến tương ứng:
    ```kotlin
    supabaseUrl = "YOUR_PROJECT_URL"
    supabaseKey = "YOUR_ANON_KEY"
    ```

### 3. Xây dựng và Chạy App
1.  Mở project bằng Android Studio.
2.  Đợi ứng dụng thực hiện **Gradle Sync**.
3.  Kết nối điện thoại Android hoặc mở Emulator.
4.  Nhấn nút **Run (Tam giác xanh)** ở thanh công cụ phía trên.

### 4. Cấp quyền quan trọng
Để tính năng tự động ghi chép giao dịch hoạt động, sau khi mở app lần đầu, bạn cần:
*   Nhấn **"Cho phép" (Allow)** khi app yêu cầu quyền **SMS**.
*   (Đối với một số dòng máy Xiaomi/Oppo): Vào cài đặt ứng dụng, bật quyền **Tự khởi chạy (Auto-start)** để app nhận được tin nhắn khi đang đóng.

---

## 📝 Lưu ý dành cho lập trình viên
*   **Database Migration**: Ứng dụng hiện đang ở Database Version 3. Nếu bạn gặp lỗi khi khởi động, hãy gỡ cài đặt app cũ và cài lại để cấu trúc bảng mới (`Budget`) được khởi tạo sạch.
*   **SMS Testing**: Bạn có thể thử nghiệm tính năng SMS bằng cách lấy máy khác nhắn vào máy đang cài app với nội dung: `TK 123: -50.000VND`.

---
*Chúc bạn quản lý tài chính hiệu quả cùng Smart Budget Tracker!*
