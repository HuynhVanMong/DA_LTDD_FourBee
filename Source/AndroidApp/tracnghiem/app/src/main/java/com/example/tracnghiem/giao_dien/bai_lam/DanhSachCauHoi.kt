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
fun ManHinhDanhSachCauHoi(navController: NavHostController) {
    val vm = LocalBaiLam.current
    KhungManHinh("Danh sách câu hỏi", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Đã trả lời ${vm.luaChon.size}/${vm.danhSachCauHoi.size} câu")
            vm.danhSachCauHoi.forEachIndexed { i, c ->
                OutlinedButton(
                    onClick = { vm.viTri = i; navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Câu ${i + 1}: ${if (vm.luaChon.containsKey(c.soLon("ma_cau_hoi"))) "✓ Đã trả lời" else "Chưa trả lời"}")
                }
            }
        }
    }
}
