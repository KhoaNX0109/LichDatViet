# Lịch Đất Việt

Ứng dụng Android ngoại tuyến, Java 17, giao diện XML và các điều khiển Android gốc. Hỗ trợ Android 7.0 trở lên (minSdk 24, targetSdk 34, compileSdk 35). Ứng dụng không yêu cầu quyền Internet hoặc ghi âm.

## Xem thử ngay

Mở LichDatViet.html bằng Edge hoặc Chrome hiện đại. Bản xem thử dùng dữ liệu tháng âm từ cùng mã Java, chạy không cần mạng. Chức năng nhắc lịch chỉ có trong mã Android.

## Tạo bản cài thử APK

Mở thư mục chứa settings.gradle trong Android Studio, chọn JDK 17, cài SDK Platform 35 và Build Tools 35.0.0. Lần đầu cần mạng để tải Gradle và Android Gradle Plugin. Chọn thiết bị và nhấn Run hoặc chạy trong PowerShell tại thư mục dự án.

```powershell
.\gradlew.bat assembleDebug
```

Bản cài thử nằm ở `app/build/outputs/apk/debug/app-debug.apk`. Nếu công cụ Android báo lỗi đường dẫn Unicode, giải nén dự án vào thư mục ngắn như E:\Git\LichDatViet.

Nếu đưa mã nguồn lên GitHub, chọn Actions → Build Android APK → Run workflow. Khi hoàn tất, tải LichDatViet-debug ở mục Artifacts. Workflow chỉ chạy khi được kích hoạt thủ công.

## Sử dụng

- Chọn Ngày, Tháng hoặc Năm ở đầu màn hình. Trong lịch năm, chọn năm rồi chạm vào tháng để mở lịch tháng. Chạm một ô để xem thông tin dưới lưới mà vẫn ở tháng đang xem. Chạm vào phần thông tin để mở lịch ngày. Số lớn là ngày của lịch đang xem, số nhỏ là ngày đối chiếu.
- Nút đổi âm và dương giữ nguyên ngày đã chọn. Tháng nhuận có ô riêng. Khi chuyển tháng, nếu tháng đích ngắn hơn thì ứng dụng chọn ngày cuối tháng.
- Ở lịch tháng, ô nền đậm là hôm nay, viền đậm là ngày khác đang chọn. Chạm dòng Hôm nay để về ngày hiện tại. Lịch tháng luôn có bảy cột. Các nút điều hướng và ô ngày điều chỉnh chữ theo chiều rộng thực tế. Phần thông tin ngày dưới lưới vẫn dùng cỡ chữ đã chọn.
- Cài đặt nằm cuối cả ba chế độ xem.

- Chọn Đổi sang lịch âm trước khi mở Chọn ngày để nhập âm lịch. Chạm vào số để nhập, vuốt dọc hoặc dùng nút tăng giảm. Tháng nhuận chỉ xuất hiện khi có tháng tương ứng.
- Giới hạn kết quả trong ngày dương 01/01/1900 đến 31/12/2100. Khoảng đầu năm 1900 có thể hiển thị năm âm 1899.
- Danh sách ngày lễ tính từ hôm nay. Nhãn nghỉ đánh dấu ngày chính, không tính lịch nghỉ bù, hoán đổi hoặc toàn bộ kỳ nghỉ nhiều ngày. Ngày 27/7 có nhãn nghỉ từ 2027 và 24/11 từ 2026.
- Vào Cài đặt để đổi chữ, màu và giờ nhắc. Thông báo mặc định tắt. Khi bật, cấp quyền thông báo trên Android 13 trở lên. Lịch nhắc theo UTC+7, mặc định 07 giờ. AlarmManager có thể bị hệ thống trì hoãn. Sau khi cài cần mở app ít nhất một lần.

## Đọc lịch

Nhấn Đọc lịch để nghe, nhấn lần nữa để dừng. Loa đổi màu khi đọc. Ứng dụng sử dụng bộ chuyển văn bản thành giọng nói mặc định của Android và chỉ chọn giọng tiếng Việt đã cài trên máy, có thể hoạt động ngoại tuyến. Chọn Chậm, Vừa hoặc Nhanh trong Cài đặt → Tốc độ đọc lịch.

Nếu máy chưa có giọng tiếng Việt, tìm “Chuyển văn bản thành giọng nói” trong cài đặt Android và tải dữ liệu giọng tiếng Việt một lần. Sau đó mở lại ứng dụng và thử Đọc lịch khi bật chế độ máy bay. Bản HTML chỉ đọc được khi trình duyệt cung cấp giọng tiếng Việt cục bộ.

## iPhone

Sau khi đưa LichDatViet.html lên máy chủ HTTPS, mở đường dẫn bằng Safari → Chia sẻ → Thêm vào Màn hình chính → Mở dưới dạng ứng dụng web. Bản web chưa có nhắc lịch chạy nền của Android.

## Kiểm tra bằng JDK 17

```powershell
$src = "app/src/main/java/vn/lichdatviet"
javac -encoding UTF-8 -d build/checks "$src/LunarConverter.java" "$src/HolidayRepository.java" "$src/CalendarQuestions.java" checks/CalendarCheck.java checks/PreviewData.java
java -cp build/checks CalendarCheck
java -cp build/checks PreviewData
node checks/PreviewCheck.cjs
```

PreviewData tạo lại bản HTML từ checks/preview.in. Bài kiểm tra xét tính nhất quán của 73.414 ngày dương, độ dài các tháng, kiểm tra 18 ngày Tết từ 2014 đến 2031 và hai tháng nhuận mẫu. Đây chưa phải đối chiếu từng ngày với lịch xuất bản. Phép tính dùng quy tắc thiên văn giản lược của [Hồ Ngọc Đức](https://www.xemamlich.uhm.vn/calrules.html) theo UTC+7 cố định, có thể khác lịch lịch sử.

## Đo hiệu năng chuyển tháng

Sau khi tạo và tải lên APK, quy trình GitHub Actions chạy giả lập Android 14, mở lịch tháng, tiến bốn tháng rồi lùi bốn tháng. Báo cáo Android-performance chứa thời gian mở ứng dụng, số khung hình, khung hình bị giật và bộ nhớ trên giả lập. Đây là số liệu của bản debug. Cần đối chiếu trên điện thoại thật trước khi kết luận về tốc độ.

Để đo cục bộ trên máy thử đã cài bản debug, kết nối một thiết bị có adb, chạy `python checks/android_perf.py`. Kết quả nằm trong build/performance theo thời điểm chạy. Kịch bản sẽ dừng và mở lại ứng dụng lịch.

## Cần thử trên Android

1. Trên màn hình 720 × 1600, đặt chữ hệ thống lớn nhất, chọn Rất lớn và Có chân trong ứng dụng. Kiểm tra ba nút Ngày, Tháng, Năm có cùng chiều cao, đủ bảy cột, ô ngày có hai dòng. Thử cả tháng nhuận, ba bảng màu, TalkBack và xoay máy. Quy trình CI có thêm kịch bản giả lập 320dp, font_scale 2.0 và lưu ảnh large-month.png.
2. Chọn tháng 6 nhuận năm 2025, ngày 1 phải ứng với 25/07/2025. Kiểm tra ngày 29 và chuyển tháng.
3. Trên máy thử đặt ngày 31/12, bật nhắc trước giờ đã chọn, khởi động lại, mở khóa và kiểm tra nhắc Tết Dương lịch. Kiểm tra tiếp ngày 01/01 và sau khi tắt thông báo.

4. Cuộn tới giữa lịch tháng, chọn ngày khác và đổi tháng, kiểm tra vị trí cuộn. Thử Đọc lịch, nhấn lại để dừng và xác minh không có ô nhập xuất hiện.
