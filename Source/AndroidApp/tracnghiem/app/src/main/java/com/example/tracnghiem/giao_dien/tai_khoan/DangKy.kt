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
import vn.nhom.tracnghiem.mo_hinh_man_hinh.LocalTaiKhoan
import vn.nhom.tracnghiem.thanh_phan.KhungManHinh

@Composable
fun ManHinhDangKy(navController: NavHostController) {
    val vm = LocalTaiKhoan.current;
    val scope = rememberCoroutineScope()
    var ten by remember { mutableStateOf("") };
    var ho by remember { mutableStateOf("") };
    var email by remember { mutableStateOf("") }
    var mk by remember { mutableStateOf("") };
    var lap by remember { mutableStateOf("") };
    var thongBao by remember { mutableStateOf("") }
    KhungManHinh("Đăng ký tài khoản", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                ten,
                { ten = it },
                label = { Text("Tên đăng nhập") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                ho,
                { ho = it },
                label = { Text("Họ và tên") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                email,
                { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                mk,
                { mk = it },
                label = { Text("Mật khẩu tối thiểu 8 ký tự") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                lap,
                { lap = it },
                label = { Text("Nhập lại mật khẩu") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                if (mk != lap) thongBao = "Mật khẩu nhập lại không khớp"
                else scope.launch {
                    thongBao = if (vm.dangKy(
                            ten,
                            ho,
                            email,
                            mk
                        )
                    ) "Đăng ký thành công, quay lại để đăng nhập" else vm.loi
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !vm.dangTai) { Text("Đăng ký") }
            Text(thongBao)
            TextButton(onClick = { navController.popBackStack() }) { Text("Về đăng nhập") }
        }
    }
}
