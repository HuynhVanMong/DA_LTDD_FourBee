package vn.nhom.tracnghiem.giao_dien.trang_chu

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
fun ManHinhTrangChu(navController: NavHostController) {
    val vm = LocalQuanTri.current
    LaunchedEffect(Unit) { vm.taiChuDe(); vm.taiBoDe() }
    KhungManHinh("Trang chủ", navController, hienThanhDuoi = true, hienQuayLai = false) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Xin chào ${DuLieuMau.tenDangNhap}!",
                style = MaterialTheme.typography.headlineSmall
            )
            Text("Ôn tập kiến thức Tiểu học – THCS – THPT")
            Button(
                onClick = { navController.navigate(DuongDan.DANH_SACH_BO_DE) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Xem tất cả bộ đề") }
            Text("Chủ đề học tập", style = MaterialTheme.typography.titleLarge)
            DuLieuMau.chuDe.forEach { c ->
                OutlinedButton(onClick = {
                    navController.navigate(
                        DuongDan.DANH_SACH_BO_DE
                    )
                }, modifier = Modifier.fillMaxWidth()) { Text("${c.ten} – ${c.capHoc}") }
            }
            Text("Bộ đề mới", style = MaterialTheme.typography.titleLarge)
            DuLieuMau.boDe.take(5).forEach { b ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(b.ten, style = MaterialTheme.typography.titleMedium)
                        Text("${b.maCauHoi.size} câu • ${b.thoiGianPhut} phút")
                        TextButton(onClick = { navController.navigate(DuongDan.chiTietBoDe(b.ma)) }) {
                            Text(
                                "Xem chi tiết"
                            )
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.CHON_CHE_DO) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Thi đấu") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.XEP_HANG_THANG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Xếp hạng tháng") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
