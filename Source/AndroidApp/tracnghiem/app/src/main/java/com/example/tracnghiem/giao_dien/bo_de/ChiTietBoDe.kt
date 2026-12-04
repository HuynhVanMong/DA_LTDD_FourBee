package vn.nhom.tracnghiem.giao_dien.bo_de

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
fun ManHinhChiTietBoDe(navController: NavHostController, ma: Int) {
    val vm = LocalQuanTri.current;
    val bai = LocalBaiLam.current;
    val scope = rememberCoroutineScope()
    var de by remember(ma) { mutableStateOf(com.google.gson.JsonObject()) }
    LaunchedEffect(ma) { de = vm.taiChiTietBoDe(ma) ?: com.google.gson.JsonObject() }
    KhungManHinh("Chi tiết bộ đề", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(de.xau("ten_bo_de"), style = MaterialTheme.typography.headlineSmall)
            Text("${de.xau("ten_chu_de")} • Cấp học ${de.xau("cap_hoc")}")
            Text("Độ khó: ${de.xau("do_kho")}")
            Text("Số câu: ${de.so("so_cau")}")
            Text("Thời gian: ${de.so("thoi_gian_giay")} giây")
            Text("Đã làm: ${de.so("luot_lam")} lượt")
            Text("Điểm trung bình: ${de.xau("diem_trung_binh")}")
            Text("Điểm cao nhất/thấp nhất: ${de.xau("diem_cao_nhat")}/${de.xau("diem_thap_nhat")}")
            Button(
                onClick = { scope.launch { if (bai.batDau(ma)) navController.navigate(DuongDan.LAM_BAI) } },
                enabled = !bai.dangGui,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Bắt đầu luyện tập") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.danhGia(ma)) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Đánh giá và bình luận") }
            if (bai.loi.isNotBlank()) Text(bai.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
