# Máy chủ Trắc nghiệm V2 – Kotlin Ktor + PostgreSQL

Máy chủ xây tiếp từ `MayChu.rar` đã gửi. Các file `ApiTaiKhoan.kt`, `ApiNoiDung.kt`, `ApiBaiLam.kt`, `ApiPhongThi.kt` là xử lý API thật qua JDBC, JWT và SQL đã cung cấp.

**BẮT BUỘC** mở `../HUONG_DAN_CHAY_VA_KIEM_THU.md` để thiết lập biến môi trường, khởi tạo Admin, chạy SQL `CSDL/03_NangCap5050.sql` và kiểm thử. Chưa thay thế mã nguồn này bằng bản chạy production nếu chưa kiểm chứng bảo mật, tải và backup.

Chạy trên Windows: `gradlew.bat run`. Kiểm tra: `http://localhost:8080/kiem-tra`.

Các tệp có mật khẩu thật phải nằm ngoài GitHub. Không có tài khoản Admin mặc định.
