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
fun ManHinhLichSuLamBai(navController: NavHostController) {
    val vm = LocalLichSu.current;
    val quan = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    var chu by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { quan.taiChuDe(); vm.taiLichSu() }
    KhungManHinh("Lịch sử làm bài", navController, hienThanhDuoi = true) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Lọc theo chủ đề", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = {
                chu = 0; scope.launch { vm.taiLichSu() }
            }) { Text(if (chu == 0L) "✓ Tất cả" else "Tất cả") }
            DuLieuMau.chuDe.forEach { c ->
                TextButton(onClick = {
                    chu = c.ma.toLong(); scope.launch { vm.taiLichSu(chu) }
                }) { Text(if (chu == c.ma.toLong()) "✓ ${c.ten}" else c.ten) }
            }
            vm.lichSu.forEach { r ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(r.xau("ten_bo_de"), style = MaterialTheme.typography.titleMedium)
                        Text("Đúng ${r.so("so_cau_dung")}/${r.so("tong_so_cau")} • Điểm ${r.so("diem_bai")}")
                        Text("Thời gian: ${r.soLon("thoi_gian_hoan_thanh_ms") / 1000}s – ${r.xau("nop_luc")}")
                        TextButton(onClick = { navController.navigate(DuongDan.chiTietLichSu(r.so("ma_bai_lam"))) }) {
                            Text(
                                "Chi tiết / Làm lại"
                            )
                        }
                    }
                }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
