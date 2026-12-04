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
fun ManHinhVaoPhong(navController: NavHostController) {
    val vm = LocalThiDau.current;
    val scope = rememberCoroutineScope();
    var ma by remember { mutableStateOf("") }
    KhungManHinh("Vào phòng", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                ma,
                { ma = it.uppercase() },
                label = { Text("Mã phòng 8 ký tự") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { scope.launch { if (vm.vao(ma)) navController.navigate(DuongDan.PHONG_CHO) } },
                enabled = ma.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tham gia phòng") }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
