package vn.nhom.tracnghiem.giao_dien.quan_tri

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
fun ManHinhSuaChuDe(navController: NavHostController, ma: Int) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    val cu = DuLieuMau.layChuDe(ma)
    var ten by remember(ma) { mutableStateOf(cu?.ten ?: "") }
    var cap by remember(ma) { mutableStateOf(cu?.capHoc ?: "Tiểu học") }
    var moTa by remember(ma) { mutableStateOf("") }
    var tb by remember { mutableStateOf("") }
    LaunchedEffect(ma) {
        if (ma > 0) try {
            val chu = KetNoiApi.dichVu.chuDeAdmin().mang("du_lieu")
                .firstOrNull { it.so("ma_chu_de") == ma }
            if (chu != null) moTa = chu.xau("mo_ta")
        } catch (e: Exception) {
            tb = loiApi(e)
        }
    }
    KhungManHinh(if (ma > 0) "Sửa chủ đề" else "Thêm chủ đề", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                ten,
                { ten = it },
                label = { Text("Tên môn/chủ đề") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                moTa,
                { moTa = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Cấp học:")
            listOf(
                "Tiểu học",
                "THCS",
                "THPT"
            ).forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = cap == c,
                        onClick = { cap = c }); Text(c)
                }
            }
            Button(onClick = {
                scope.launch {
                    if (vm.luuChuDe(
                            ma,
                            ten,
                            cap,
                            moTa
                        )
                    ) navController.popBackStack() else tb = vm.loi
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Lưu chủ đề") }
            Text(tb)
        }
    }
}
