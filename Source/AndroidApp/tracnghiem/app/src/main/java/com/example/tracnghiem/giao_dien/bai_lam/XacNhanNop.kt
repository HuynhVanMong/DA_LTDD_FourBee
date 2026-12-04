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
fun ManHinhXacNhanNop(navController: NavHostController) {
    val vm = LocalBaiLam.current;
    val scope = rememberCoroutineScope()
    KhungManHinh("Xác nhận nộp bài", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Xác nhận kết thúc bài làm?", style = MaterialTheme.typography.titleLarge)
            Text("Tổng số câu: ${vm.danhSachCauHoi.size}")
            Text("Đã trả lời: ${vm.luaChon.size}")
            Text("Chưa trả lời: ${vm.danhSachCauHoi.size - vm.luaChon.size}")
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tiếp tục làm") }
            Button(onClick = {
                scope.launch {
                    if (vm.nop()) navController.navigate(if (vm.maPhong > 0L) DuongDan.XEP_HANG_PHONG else DuongDan.KET_QUA) {
                        popUpTo(DuongDan.XAC_NHAN_NOP) { inclusive = true }
                    }
                }
            }, enabled = !vm.dangGui, modifier = Modifier.fillMaxWidth()) { Text("Xác nhận nộp") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
