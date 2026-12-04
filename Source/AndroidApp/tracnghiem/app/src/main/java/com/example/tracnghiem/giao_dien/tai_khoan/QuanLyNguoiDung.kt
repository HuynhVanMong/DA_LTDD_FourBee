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
fun ManHinhQuanLyNguoiDung(navController: NavHostController) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    var tim by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.taiNguoiDung() }
    KhungManHinh(
        "Quản lý người dùng",
        navController,
        hienThanhDuoi = true,
        laQuanTri = true
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                tim,
                { tim = it },
                label = { Text("Tìm tên/email") },
                modifier = Modifier.fillMaxWidth()
            )
            vm.danhSachTaiKhoan.filter {
                it.xau("ho_ten").contains(tim, true) || it.xau("email").contains(tim, true)
            }.forEach { tk ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(tk.xau("ho_ten"), style = MaterialTheme.typography.titleMedium)
                        Text(tk.xau("email") + " • " + tk.xau("vai_tro") + " • " + tk.xau("trang_thai"))
                        if (tk.xau("vai_tro") == "USER") TextButton(onClick = {
                            scope.launch {
                                vm.khoaNguoiDung(
                                    tk.soLon("ma_tai_khoan"),
                                    tk.xau("trang_thai") == "HOAT_DONG"
                                )
                            }
                        }) { Text(if (tk.xau("trang_thai") == "HOAT_DONG") "Khóa" else "Mở khóa") }
                    }
                }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
