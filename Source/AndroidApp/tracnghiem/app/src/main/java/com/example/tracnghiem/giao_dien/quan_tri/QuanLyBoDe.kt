package vn.nhom.tracnghiem.giao_dien.quan_tri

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
fun ManHinhQuanLyBoDe(navController: NavHostController) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.taiChuDe(true); vm.taiBoDe(true) }
    KhungManHinh("Quản lý bộ đề", navController, hienThanhDuoi = true, laQuanTri = true) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { navController.navigate(DuongDan.suaBoDe(0)) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Thêm bộ đề") }
            DuLieuMau.boDe.forEach { b ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(b.ten, style = MaterialTheme.typography.titleMedium)
                        Text("${b.thoiGianPhut} phút – ${if (b.congBo) "Đã công bố" else "Chưa công bố"}")
                        TextButton(onClick = { navController.navigate(DuongDan.suaBoDe(b.ma)) }) {
                            Text(
                                "Xem / sửa"
                            )
                        }
                        OutlinedButton(onClick = { scope.launch { vm.anBoDe(b.ma) } }) { Text("Ẩn / Xóa khỏi danh mục") }
                    }
                }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
