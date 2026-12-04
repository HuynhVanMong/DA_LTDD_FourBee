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
fun ManHinhXepHangPhong(navController: NavHostController) {
    val vm = LocalThiDau.current
    LaunchedEffect(vm.maPhong) {
        while (true) {
            vm.taiXepHangPhong(); if (vm.xepHangPhong.isNotEmpty()) break; delay(2500)
        }
    }
    KhungManHinh("Kết quả xếp hạng phòng", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Xếp hạng theo số câu đúng, rồi thời gian nhanh hơn")
            vm.xepHangPhong.forEach { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "Hạng ${r.so("hang_thi")}: ${r.xau("ho_ten")}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("${r.so("so_cau_dung")} câu đúng • ${r.soLon("thoi_gian_hoan_thanh_ms") / 1000} giây")
                        Text("Điểm tích lũy: ${r.so("bien_dong_thuc_te")} (số dư: ${r.so("so_du_sau")})")
                    }
                }
            }
            if (vm.xepHangPhong.isEmpty()) Text("Đang chờ mọi người hoàn tất hoặc hết thời gian...")
            Button(
                onClick = { navController.navigate(DuongDan.XEP_HANG_THANG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Bảng xếp hạng tháng") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.TRANG_CHU) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Về trang chủ") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
