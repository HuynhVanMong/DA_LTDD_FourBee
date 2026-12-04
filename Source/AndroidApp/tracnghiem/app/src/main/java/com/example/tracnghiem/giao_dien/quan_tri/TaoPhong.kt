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
fun ManHinhTaoPhong(navController: NavHostController) {
    val vm = LocalThiDau.current;
    val quan = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { quan.taiBoDe() }
    var de by remember { mutableIntStateOf(0) }
    var soNguoi by remember { mutableStateOf("4") }
    KhungManHinh("Tạo phòng thi đấu", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Chọn bộ đề", style = MaterialTheme.typography.titleMedium)
            DuLieuMau.boDe.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = de == b.ma,
                        onClick = { de = b.ma }); Text(b.ten)
                }
            }
            OutlinedTextField(
                soNguoi,
                { soNguoi = it },
                label = { Text("Số người tối đa (2–50)") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Phòng có 2 người tự chuyển đối kháng; 3 người có mức điểm riêng.")
            Button(
                onClick = {
                    scope.launch {
                        val n = soNguoi.toIntOrNull() ?: 0; if (vm.tao(
                            de,
                            n
                        )
                    ) navController.navigate(DuongDan.PHONG_CHO)
                    }
                },
                enabled = de > 0 && (soNguoi.toIntOrNull() ?: 0) in 2..50,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tạo phòng") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
