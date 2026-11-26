# Consistent Hashing Visualizer

Ứng dụng Android mô phỏng và trực quan hóa hai thuật toán **Traditional Hashing** và **Consistent Hashing**, giúp người dùng hiểu cách phân phối dữ liệu trên các máy chủ và sự thay đổi dữ liệu khi hệ thống thêm hoặc xóa Server.

## Công nghệ sử dụng

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Design:** Material Design 3
- **Architecture:** MVVM + Repository Pattern
- **State Management:** StateFlow
- **Build System:** Gradle

## Chức năng chính

Ứng dụng cung cấp 8 màn hình chức năng:

1. **Home:** Giới thiệu và tổng quan hệ thống.
2. **Traditional Hashing:** Mô phỏng phân phối Key bằng phương pháp Modulo Hashing.
3. **Consistent Hashing:** Trực quan hóa Hash Ring và quá trình phân phối Key.
4. **Virtual Nodes:** Cấu hình và quan sát các nút ảo trên Hash Ring.
5. **Rehashing:** Theo dõi sự thay đổi và phân phối lại dữ liệu khi cấu hình Server thay đổi.
6. **Comparison:** So sánh Traditional Hashing và Consistent Hashing trên cùng tập dữ liệu.
7. **Key Lookup:** Tra cứu Server lưu trữ một Key và quan sát quá trình tìm kiếm.
8. **Server Lookup:** Tra cứu danh sách Key được phân phối đến từng Server.

## Kiến trúc dự án

Dự án sử dụng mô hình MVVM kết hợp Repository Pattern, phân chia thành các thành phần chính:

```text
com.example.consistenthashing/
├── algorithm/       # Các thuật toán hashing
├── data/            # Quản lý dữ liệu và Repository
├── ui/
│   ├── components/  # Các thành phần giao diện tái sử dụng
│   ├── model/       # Các mô hình dữ liệu
│   ├── navigation/  # Điều hướng ứng dụng
│   ├── screen/      # Các màn hình chức năng
│   └── theme/       # Giao diện và chủ đề
├── viewmodel/       # Quản lý trạng thái và xử lý sự kiện
└── MainActivity.kt  # Activity chính
```

## Hai thuật toán được mô phỏng

- **Traditional Hashing:** Sử dụng hàm băm kết hợp phép chia lấy dư (Modulo) để xác định Server lưu trữ Key.
- **Consistent Hashing:** Sử dụng Hash Ring để phân phối Key theo chiều kim đồng hồ, hỗ trợ Virtual Nodes nhằm cải thiện khả năng cân bằng tải.

## Cài đặt và chạy dự án

1. Clone repository:

   ```bash
   git clone https://github.com/tructt2719-tech/Consistent-Hashing.git
   ```

2. Mở dự án bằng Android Studio.
3. Chờ Gradle Sync hoàn tất.
4. Chọn Emulator hoặc thiết bị Android.
5. Nhấn **Run** để chạy ứng dụng.
