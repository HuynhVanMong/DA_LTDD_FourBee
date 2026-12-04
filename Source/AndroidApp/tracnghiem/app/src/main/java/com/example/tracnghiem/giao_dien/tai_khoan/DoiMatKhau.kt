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
fun ManHinhDoiMatKhau(navController: NavHostController) {
    val vm = LocalTaiKhoan.current;
    val scope = rememberCoroutineScope()
    var cu by remember { mutableStateOf("") };
    var moi by remember { mutableStateOf("") };
    var lai by remember { mutableStateOf("") };
    var tb by remember { mutableStateOf("") }
    KhungManHinh("Đổi mật khẩu", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                cu,
                { cu = it },
                label = { Text("Mật khẩu hiện tại") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                moi,
                { moi = it },
                label = { Text("Mật khẩu mới") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                lai,
                { lai = it },
                label = { Text("Nhập lại") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                if (moi != lai) tb = "Mật khẩu nhập lại không đúng" else scope.launch {
                    tb = if (vm.doiMatKhau(cu, moi)) "Đổi mật khẩu thành công" else vm.loi
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Đổi mật khẩu") }
            Text(tb)
        }
    }
}
