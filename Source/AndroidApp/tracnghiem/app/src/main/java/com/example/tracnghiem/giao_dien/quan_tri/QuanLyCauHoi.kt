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
fun ManHinhQuanLyCauHoi(navController: NavHostController) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope();
    var tim by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.taiChuDe(true); vm.taiCauHoi() }
    KhungManHinh("Quản lý câu hỏi", navController, hienThanhDuoi = true, laQuanTri = true) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { navController.navigate(DuongDan.suaCauHoi(0)) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("+ Thêm câu hỏi") }
            OutlinedTextField(
                tim,
                { tim = it },
                label = { Text("Tìm câu hỏi") },
                modifier = Modifier.fillMaxWidth()
            )
            DuLieuMau.cauHoi.filter { it.noiDung.contains(tim, true) }.forEach { c ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(c.noiDung, style = MaterialTheme.typography.titleMedium)
                        Text("${DuLieuMau.layChuDe(c.maChuDe)?.ten ?: "?"} – ${c.doKho}")
                        TextButton(onClick = { navController.navigate(DuongDan.suaCauHoi(c.ma)) }) {
                            Text(
                                "Xem / sửa"
                            )
                        }
                        OutlinedButton(onClick = { scope.launch { vm.anCauHoi(c.ma) } }) { Text("Ẩn / Xóa khỏi danh mục") }
                    }
                }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
