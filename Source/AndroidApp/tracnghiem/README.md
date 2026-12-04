# Ứng dụng Trắc nghiệm V2 – Android Jetpack Compose + Retrofit

Phát triển trên đúng project `tracnghiem.rar` đã gửi. Giữ 32 màn hình và `BoDieuHuong.kt`, thêm:

- `api/KetNoiApi.kt`: Retrofit dùng JWT, HTTP/JSON.
- `mo_hinh_man_hinh/ViewModels.kt`: ViewModel tài khoản, quản trị, bài làm, lịch sử, phòng thi.
- `mo_hinh_man_hinh/TruyCapViewModel.kt`: chia sẻ ViewModel qua Navigation.
- `giao_dien/tai_khoan/DangNhap.kt`: **chỉ một nút Đăng nhập**, tự phân quyền Admin/User bằng server.

**BẮT BUỘC** chạy server Ktor và SQL trước khi mở app; xem `../HUONG_DAN_CHAY_VA_KIEM_THU.md`.

Trên Android Emulator, BASE_URL mặc định `http://10.0.2.2:8080/`; khi thử điện thoại thật sửa file `api/KetNoiApi.kt`. HTTP không mã hóa chỉ bật ở bản debug, release cần HTTPS.

Không dùng `DuLieuMau.nopBaiMau()` cho chức năng thật. Điểm được chấm ở Ktor.
