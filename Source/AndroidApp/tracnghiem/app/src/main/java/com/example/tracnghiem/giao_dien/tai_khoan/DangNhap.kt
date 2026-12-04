package vn.nhom.tracnghiem.giao_dien.tai_khoan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import vn.nhom.tracnghiem.api.PhienDangNhap
import vn.nhom.tracnghiem.dieu_huong.DuongDan
import vn.nhom.tracnghiem.mo_hinh_man_hinh.LocalTaiKhoan
import vn.nhom.tracnghiem.thanh_phan.KhungManHinh

@Composable
fun ManHinhDangNhap(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var matKhau by remember { mutableStateOf("") }
    val vm = LocalTaiKhoan.current
    val scope = rememberCoroutineScope()

    KhungManHinh("Đăng nhập", navController, hienQuayLai = false) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("ỨNG DỤNG TRẮC NGHIỆM GIÁO DỤC", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email hoặc tên đăng nhập") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = matKhau,
                onValueChange = { matKhau = it },
                label = { Text("Mật khẩu") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation()
            )

            Button(
                onClick = {
                    scope.launch {
                        if (vm.dangNhap(email.trim(), matKhau)) {
                            val dich = if (PhienDangNhap.vaiTro == "ADMIN") {
                                DuongDan.THONG_KE_ADMIN
                            } else {
                                DuongDan.TRANG_CHU
                            }
                            navController.navigate(dich) {
                                popUpTo(DuongDan.DANG_NHAP) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !vm.dangTai && email.isNotBlank() && matKhau.isNotBlank()
            ) {
                Text(if (vm.dangTai) "Đang đăng nhập..." else "Đăng nhập")
            }

            if (vm.loi.isNotBlank()) {
                Text(vm.loi, color = MaterialTheme.colorScheme.error)
            }

            // Nut kiem tra ket noi KHONG phai nut dang nhap thu hai.
            OutlinedButton(
                onClick = { scope.launch { vm.kiemTraMayChu() } },
                modifier = Modifier.fillMaxWidth(),
                enabled = !vm.dangTai
            ) {
                Text("Kiểm tra máy chủ Ktor")
            }
            if (vm.thongBaoMayChu.isNotBlank()) {
                Text(vm.thongBaoMayChu, color = MaterialTheme.colorScheme.primary)
            }

            TextButton(onClick = { navController.navigate(DuongDan.DANG_KY) }) {
                Text("Chưa có tài khoản? Đăng ký")
            }
        }
    }
}
