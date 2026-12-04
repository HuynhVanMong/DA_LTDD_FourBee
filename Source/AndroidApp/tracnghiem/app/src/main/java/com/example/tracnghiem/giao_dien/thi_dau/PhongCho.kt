package vn.nhom.tracnghiem.giao_dien.thi_dau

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
fun ManHinhPhongCho(navController: NavHostController) {
    val vm = LocalThiDau.current;
    val bai = LocalBaiLam.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(vm.maPhong) {
        while (vm.maPhong > 0L) {
            vm.taiPhong(); delay(2500)
        }
    }
    val p = vm.thongTinPhong
    val thanhVien = p.mang("thanh_vien")
    var daSanSang by remember(vm.maPhong) { mutableStateOf(false) }
    KhungManHinh("Phòng chờ", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Mã phòng: ${p.xau("ma_phong_chu")}",
                style = MaterialTheme.typography.headlineSmall
            )
            Text("Trạng thái: ${p.xau("trang_thai")}")
            Text("Thành viên: ${p.so("so_nguoi_hien_tai")}/${p.so("so_nguoi_toi_da")}")
            Text("Bộ đề mã ${p.so("ma_bo_de")}")
            Text("Chế độ: ${if (p.so("so_nguoi_hien_tai") == 2) "Đối kháng" else "Nhóm"}")
            thanhVien.forEachIndexed { i, t ->
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        "${i + 1}. ${
                            t.xau(
                                "ho_ten"
                            )
                        } – ${if (t.dung("san_sang")) "Đã sẵn sàng" else "Chưa sẵn sàng"}",
                        Modifier.padding(12.dp)
                    )
                }
            }
            Button(
                onClick = {
                    scope.launch {
                        if (vm.sanSang(!daSanSang)) daSanSang = !daSanSang
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (daSanSang) "Bỏ sẵn sàng" else "Tôi đã sẵn sàng") }
            if (p.soLon("ma_chu_phong") == PhienDangNhap.maTaiKhoan && p.xau("trang_thai") == "CHO")
                OutlinedButton(
                    onClick = { scope.launch { vm.batDau() } },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Chủ phòng: Bắt đầu thi") }
            if (p.xau("trang_thai") == "DANG_THI") Button(onClick = {
                scope.launch {
                    if (bai.batDau(
                            p.so("ma_bo_de"),
                            vm.maPhong
                        )
                    ) navController.navigate(DuongDan.THI_DAU)
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Vào làm bài thi") }
            if (p.xau("trang_thai") == "KET_THUC") Button(onClick = {
                navController.navigate(
                    DuongDan.XEP_HANG_PHONG
                )
            }, modifier = Modifier.fillMaxWidth()) { Text("Xem kết quả trận") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
