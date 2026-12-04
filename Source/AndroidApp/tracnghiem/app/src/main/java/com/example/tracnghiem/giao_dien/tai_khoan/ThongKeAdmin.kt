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
fun ManHinhThongKeAdmin(navController: NavHostController) {
    val vm = LocalQuanTri.current
    LaunchedEffect(Unit) { vm.taiThongKe() }
    val tong = vm.thongKe.con("tong")
    KhungManHinh(
        "Thống kê Admin",
        navController,
        hienThanhDuoi = true,
        laQuanTri = true,
        hienQuayLai = false
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                "Số tài khoản" to "so_tai_khoan",
                "Số chủ đề" to "so_chu_de",
                "Số câu hỏi" to "so_cau_hoi",
                "Số bộ đề" to "so_bo_de",
                "Số lượt làm" to "so_luot_lam"
            ).forEach { (nhan, k) ->
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        "$nhan: ${tong.so(k)}",
                        Modifier.padding(16.dp)
                    )
                }
            }
            Text("Theo bộ đề", style = MaterialTheme.typography.titleMedium)
            vm.thongKe.mang("theo_bo_de")
                .forEach { r -> Text("${r.xau("ten_bo_de")}: ${r.so("luot_lam")} lượt – TB ${r.xau("diem_trung_binh")}") }
            Text("Theo chủ đề", style = MaterialTheme.typography.titleMedium)
            vm.thongKe.mang("theo_chu_de")
                .forEach { r -> Text("${r.xau("ten_chu_de")}: ${r.so("luot_lam")} lượt") }
            Button(
                onClick = { navController.navigate(DuongDan.QUAN_LY_NGUOI_DUNG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Quản lý tài khoản") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.THONG_TIN_CA_NHAN) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tài khoản / Đăng xuất") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
