package vn.nhom.tracnghiem.giao_dien.tai_khoan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import vn.nhom.tracnghiem.api.*
import vn.nhom.tracnghiem.mo_hinh_man_hinh.*
import vn.nhom.tracnghiem.du_lieu_mau.*
import vn.nhom.tracnghiem.dieu_huong.DuongDan
import vn.nhom.tracnghiem.thanh_phan.KhungManHinh


@Composable
fun ManHinhThongTinCaNhan(navController: NavHostController) {
    val vm = LocalTaiKhoan.current;
    val scope = rememberCoroutineScope()
    val quanTri = LocalQuanTri.current;
    val baiLam = LocalBaiLam.current
    val lichSu = LocalLichSu.current;
    val thiDau = LocalThiDau.current
    var hoTen by remember { mutableStateOf(DuLieuMau.tenDangNhap) }
    var email by remember { mutableStateOf(DuLieuMau.emailDangNhap) }
    var tb by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        try {
            val t = KetNoiApi.dichVu.thongTin().con("tai_khoan")
            hoTen = t.xau("ho_ten"); email = t.xau("email")
        } catch (e: Exception) {
            tb = loiApi(e)
        }
    }
    KhungManHinh(
        "Thông tin cá nhân",
        navController,
        hienThanhDuoi = true,
        laQuanTri = PhienDangNhap.vaiTro == "ADMIN"
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Tài khoản: ${PhienDangNhap.vaiTro}")
            OutlinedTextField(
                hoTen,
                { hoTen = it },
                label = { Text("Họ và tên") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                email,
                { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                scope.launch {
                    tb = if (vm.capNhat(hoTen, email)) "Đã cập nhật" else vm.loi
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Lưu thay đổi") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.DOI_MAT_KHAU) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Đổi mật khẩu") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.XEP_HANG_THANG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Xếp hạng tháng") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.DANH_SACH_LOI_MOI) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lời mời thi") }
            Button(onClick = {
                quanTri.xoaPhien(); baiLam.xoaPhien(); lichSu.xoaPhien(); thiDau.xoaPhien(); vm.dangXuat(); navController.navigate(
                DuongDan.DANG_NHAP
            ) { popUpTo(0) { inclusive = true } }
            }, modifier = Modifier.fillMaxWidth()) { Text("Đăng xuất") }
            if (tb.isNotBlank()) Text(tb)
        }
    }
}
