package vn.nhom.tracnghiem.mo_hinh_man_hinh

import androidx.compose.runtime.staticCompositionLocalOf

// Chia se ViewModel giua cac man hinh de giu trang thai khi chuyen Navigation.
val LocalTaiKhoan =
    staticCompositionLocalOf<TaiKhoanViewModel> { error("Chua khoi tao TaiKhoanViewModel") }
val LocalQuanTri =
    staticCompositionLocalOf<QuanTriViewModel> { error("Chua khoi tao QuanTriViewModel") }
val LocalBaiLam =
    staticCompositionLocalOf<BaiLamViewModel> { error("Chua khoi tao BaiLamViewModel") }
val LocalLichSu =
    staticCompositionLocalOf<LichSuViewModel> { error("Chua khoi tao LichSuViewModel") }
val LocalThiDau =
    staticCompositionLocalOf<ThiDauViewModel> { error("Chua khoi tao ThiDauViewModel") }
