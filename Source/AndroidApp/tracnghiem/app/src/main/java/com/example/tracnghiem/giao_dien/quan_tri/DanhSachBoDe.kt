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
fun ManHinhDanhSachBoDe(navController: NavHostController) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    var tim by remember { mutableStateOf("") }
    var cap by remember { mutableStateOf("") };
    var kho by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.taiChuDe(); vm.taiBoDe() }
    KhungManHinh("Danh sách bộ đề", navController, hienThanhDuoi = true) { pad ->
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
                label = { Text("Tìm tên bộ đề") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Lọc cấp học")
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("", "Tiểu học", "THCS", "THPT").forEach { c ->
                    TextButton(onClick = {
                        cap = c
                    }) { Text(if (c == cap) "✓${c.ifEmpty { "Tất cả" }}" else c.ifEmpty { "Tất cả" }) }
                }
            }
            Text("Lọc độ khó")
            Row {
                listOf("", "Dễ", "Vừa", "Khó").forEach { d ->
                    TextButton(onClick = {
                        kho = d
                    }) { Text(if (kho == d) "✓${d.ifEmpty { "Tất cả" }}" else d.ifEmpty { "Tất cả" }) }
                }
            }
            val ds = DuLieuMau.boDe.filter {
                it.ten.contains(
                    tim,
                    true
                ) && (cap.isEmpty() || DuLieuMau.layChuDe(it.maChuDe)?.capHoc == cap) && (kho.isEmpty() || it.doKho == kho)
            }
            ds.forEach { b ->
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(b.ten, style = MaterialTheme.typography.titleMedium)
                        Text("${b.maCauHoi.size} câu – ${b.thoiGianPhut} phút – ${b.luotLam} lượt – điểm TB ${b.diemTrungBinh}")
                        Button(onClick = { navController.navigate(DuongDan.chiTietBoDe(b.ma)) }) {
                            Text(
                                "Xem chi tiết / Làm ngay"
                            )
                        }
                    }
                }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
