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
fun ManHinhChonCheDo(navController: NavHostController) {
    KhungManHinh("Chọn chế độ", navController, hienThanhDuoi = true) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Luyện tập hoặc thi đấu", style = MaterialTheme.typography.headlineSmall)
            Button(
                onClick = { navController.navigate(DuongDan.DANH_SACH_BO_DE) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Luyện tập cá nhân") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.MOI_THI_DOI_KHANG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Mời thi đối kháng") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.TAO_PHONG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Tạo phòng thi nhóm (3–50 người)") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.VAO_PHONG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Vào phòng bằng mã") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.DANH_SACH_LOI_MOI) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Lời mời đã nhận") }
            OutlinedButton(
                onClick = { navController.navigate(DuongDan.XEP_HANG_THANG) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Xếp hạng tháng") }
        }
    }
}
