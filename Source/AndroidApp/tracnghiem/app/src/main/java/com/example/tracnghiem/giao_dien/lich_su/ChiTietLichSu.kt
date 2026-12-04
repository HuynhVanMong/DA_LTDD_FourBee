package vn.nhom.tracnghiem.giao_dien.lich_su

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
fun ManHinhChiTietLichSu(navController: NavHostController, ma: Int) {
    val vm = LocalLichSu.current;
    val bai = LocalBaiLam.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(ma) { vm.taiChiTiet(ma.toLong()) }
    val r = vm.chiTiet
    KhungManHinh("Chi tiết lịch sử", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(r.xau("ten_bo_de"), style = MaterialTheme.typography.titleLarge)
            Text("Đúng: ${r.so("so_cau_dung")}/${r.so("tong_so_cau")}, điểm: ${r.so("diem_bai")}")
            Text("Thời gian: ${r.soLon("thoi_gian_hoan_thanh_ms") / 1000} giây")
            Button(onClick = {
                scope.launch {
                    if (bai.taiKetQua(ma.toLong())) navController.navigate(
                        DuongDan.CHI_TIET_KET_QUA
                    )
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Xem đáp án đúng/sai") }
            OutlinedButton(onClick = {
                scope.launch {
                    if (bai.batDau(r.so("ma_bo_de"))) navController.navigate(
                        DuongDan.LAM_BAI
                    )
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Làm lại bộ đề") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
