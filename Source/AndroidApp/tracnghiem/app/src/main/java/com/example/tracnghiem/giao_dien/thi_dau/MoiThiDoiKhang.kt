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
fun ManHinhMoiThiDoiKhang(navController: NavHostController) {
    val vm = LocalThiDau.current;
    val quan = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { quan.taiBoDe() }
    var de by remember { mutableIntStateOf(0) }
    var user by remember { mutableStateOf("") }
    var tb by remember { mutableStateOf("") }
    KhungManHinh("Mời thi đối kháng", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Chọn bộ đề (cả hai làm cùng đề)")
            DuLieuMau.boDe.forEach { b ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = de == b.ma,
                        onClick = { de = b.ma }); Text(b.ten)
                }
            }
            OutlinedTextField(
                user,
                { user = it },
                label = { Text("Email / tên đăng nhập người được mời") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    scope.launch {
                        if (vm.tao(de, 2)) {
                            tb =
                                if (vm.moi(user)) "Đã gửi lời mời. Chờ người nhận đồng ý." else vm.loi
                        } else tb = vm.loi
                    }
                },
                enabled = de > 0 && user.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tạo trận và gửi lời mời") }
            if (vm.maPhong > 0L) OutlinedButton(
                onClick = { navController.navigate(DuongDan.PHONG_CHO) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Vào phòng chờ: ${vm.maPhongChu}") }
            Text(tb)
        }
    }
}
