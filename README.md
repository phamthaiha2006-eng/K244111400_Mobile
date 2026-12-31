# K244111400 Mobile

Các bài tập Android dùng chung module `app` và cấu hình Gradle. Mỗi bài có Activity và layout riêng.

## Bài tập

| Bài tập | Java | Layout |
| --- | --- | --- |
| Máy tính | [CalculatorActivity](app/src/main/java/com/phamthaiha/talent_k24411/CalculatorActivity.java) | [activity_calculator.xml](app/src/main/res/layout/activity_calculator.xml) |
| Thuế thu nhập | [AmountTaxActivity](app/src/main/java/com/phamthaiha/talent_k24411/AmountTaxActivity.java) | [activity_amount_tax.xml](app/src/main/res/layout/activity_amount_tax.xml) |

## Chạy dự án

Mở thư mục gốc của repository trong Android Studio, cài Android SDK 37 và đồng bộ Gradle. Chọn **Run** trên thiết bị Android 9 trở lên. Sau khi cài đặt, mở **Calculator** hoặc **Income tax** (Thuế thu nhập) từ danh sách ứng dụng trên thiết bị.

Trên macOS hoặc Linux, chạy `./gradlew :app:assembleDebug` để build APK debug.

## Thêm bài tập

1. Tạo Activity trong [package Java](app/src/main/java/com/phamthaiha/talent_k24411/) và giao diện XML trong [res/layout](app/src/main/res/layout/).
2. Khai báo Activity trong [AndroidManifest.xml](app/src/main/AndroidManifest.xml) và thêm cách mở màn hình mới từ ứng dụng.
3. Dùng tên tài nguyên riêng cho từng bài để tránh trùng lặp. Cập nhật bảng bài tập ở trên.
