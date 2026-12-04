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
fun ManHinhDanhSachLoiMoi(navController: NavHostController) {
    val vm = LocalThiDau.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { vm.taiLoiMoi() }
    KhungManHinh("Lời mời thi đấu", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            vm.loiMoi.forEach { m ->
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "${m.xau("nguoi_moi")} mời bạn thi",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text("Bộ đề: ${m.xau("ten_bo_de")}")
                        Text("Trạng thái: ${m.xau("trang_thai")}")
                        if (m.xau("trang_thai") == "CHO") Row {
                            Button(onClick = {
                                scope.launch {
                                    if (vm.traLoi(
                                            m.soLon("ma_loi_moi"),
                                            true
                                        )
                                    ) navController.navigate(DuongDan.PHONG_CHO)
                                }
                            }) { Text("Đồng ý") }
                            Spacer(Modifier.width(8.dp))
                            OutlinedButton(onClick = {
                                scope.launch {
                                    vm.traLoi(
                                        m.soLon("ma_loi_moi"),
                                        false
                                    )
                                }
                            }) { Text("Từ chối") }
                        }
                    }
                }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
