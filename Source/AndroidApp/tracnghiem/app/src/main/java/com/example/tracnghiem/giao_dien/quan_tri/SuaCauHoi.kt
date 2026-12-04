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
fun ManHinhSuaCauHoi(navController: NavHostController, ma: Int) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.taiChuDe(true); vm.taiCauHoi() }
    val cu = DuLieuMau.cauHoi.firstOrNull { it.ma == ma }
    var chu by remember(ma) { mutableIntStateOf(cu?.maChuDe ?: 1) }
    var noiDung by remember(ma) { mutableStateOf(cu?.noiDung ?: "") }
    var kho by remember(ma) { mutableStateOf(cu?.doKho ?: "Dễ") }
    var diem by remember(ma) { mutableStateOf("10") }
    val phuongAn =
        remember(ma) { mutableStateListOf(*(Array(4) { i -> cu?.phuongAn?.getOrNull(i) ?: "" })) }
    var dung by remember(ma) { mutableIntStateOf((cu?.dapAnDung ?: 0).coerceIn(0, 3)) }
    var tb by remember { mutableStateOf("") }
    LaunchedEffect(vm.danhSachCauHoi) {
        if (ma > 0) {
            val g = vm.danhSachCauHoi.firstOrNull { it.so("ma_cau_hoi") == ma }
            if (g != null) diem = "${g.so("diem_so")}"
        }
    }
    KhungManHinh(if (ma > 0) "Sửa câu hỏi" else "Thêm câu hỏi", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Chủ đề", style = MaterialTheme.typography.titleMedium)
            DuLieuMau.chuDe.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = chu == c.ma,
                        onClick = { chu = c.ma }); Text(c.ten)
                }
            }
            OutlinedTextField(
                noiDung,
                { noiDung = it },
                label = { Text("Nội dung câu hỏi") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Đáp án đúng: chọn nút tròn")
            for (i in 0..3) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = dung == i, onClick = { dung = i })
                    OutlinedTextField(
                        phuongAn[i],
                        { phuongAn[i] = it },
                        label = { Text("${'A' + i}") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Row {
                listOf("Dễ", "Vừa", "Khó").forEach { m ->
                    TextButton(onClick = {
                        kho = m
                    }) { Text(if (kho == m) "✓$m" else m) }
                }
            }
            OutlinedTextField(
                diem,
                { diem = it },
                label = { Text("Điểm mỗi câu") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = {
                scope.launch {
                    if (vm.luuCauHoi(
                            ma,
                            chu,
                            noiDung,
                            kho,
                            diem.toIntOrNull() ?: 10,
                            phuongAn.toList(),
                            dung
                        )
                    ) navController.popBackStack() else tb = vm.loi
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Lưu câu hỏi") }
            Text(tb)
        }
    }
}
