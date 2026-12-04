package vn.nhom.tracnghiem.giao_dien.bai_lam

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
fun ManHinhKetQua(navController: NavHostController) {
    val vm = LocalBaiLam.current
    LaunchedEffect(vm.maBaiLam) { if (vm.maBaiLam > 0L) vm.taiKetQua() }
    val r = vm.ketQua
    KhungManHinh("Kết quả làm bài", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(r.xau("ten_bo_de"), style = MaterialTheme.typography.titleLarge)
            Text(
                "Số câu đúng: ${r.so("so_cau_dung")}/${r.so("tong_so_cau")}",
                style = MaterialTheme.typography.headlineMedium
            )
            Text("Số câu sai: ${r.so("so_cau_sai")}")
            Text("Số câu chưa làm: ${r.so("so_cau_chua_lam")}")
            Text("Điểm đạt: ${r.so("diem_bai")}")
            Text("Thời gian hoàn thành: ${r.soLon("thoi_gian_hoan_thanh_ms") / 1000} giây")
            Button(
                onClick = { navController.navigate(DuongDan.CHI_TIET_KET_QUA) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Xem chi tiết từng câu") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.danhGia(r.so("ma_bo_de"))) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Đánh giá bộ đề") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.LICH_SU_LAM_BAI) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lịch sử làm bài") }
            TextButton(onClick = { navController.navigate(DuongDan.TRANG_CHU) }) { Text("Về trang chủ") }
        }
    }
}
