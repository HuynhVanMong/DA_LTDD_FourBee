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
fun ManHinhThiDau(navController: NavHostController) {
    val vm = LocalBaiLam.current;
    val scope = rememberCoroutineScope()
    var giayCon by remember(vm.hetHan) { mutableLongStateOf(vm.soGiayCon()) }
    LaunchedEffect(vm.hetHan) {
        while (true) {
            giayCon = vm.soGiayCon(); if (giayCon <= 0) {
                vm.taiKetQua(); break
            }; delay(1000)
        }
    }
    val ds = vm.danhSachCauHoi;
    val stt = vm.viTri.coerceIn(0, (ds.size - 1).coerceAtLeast(0));
    val c = ds.getOrNull(stt)
    KhungManHinh("Thi đấu trắc nghiệm", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Còn ${giayCon / 60}:${
                    (giayCon % 60).toString().padStart(2, '0')
                } – Đã làm ${vm.luaChon.size}/${ds.size}"
            )
            if (c != null) {
                Text(
                    "Câu ${stt + 1}: ${c.xau("noi_dung")}",
                    style = MaterialTheme.typography.titleLarge
                )
                c.mang("phuong_an").forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = vm.luaChon[c.soLon("ma_cau_hoi")] == p.soLon("ma_phuong_an"),
                            onClick = {
                                scope.launch {
                                    vm.chon(
                                        c.soLon("ma_cau_hoi"),
                                        p.soLon("ma_phuong_an")
                                    )
                                }
                            }, enabled = giayCon > 0L
                        )
                        Text("${p.xau("nhan")}. ${p.xau("noi_dung")}")
                    }
                }
                Row {
                    OutlinedButton(
                        onClick = { vm.viTri-- },
                        enabled = stt > 0
                    ) { Text("Trước") }; Spacer(Modifier.width(8.dp)); Button(
                    onClick = { vm.viTri++ },
                    enabled = stt < ds.lastIndex
                ) { Text("Sau") }
                }
                Button(
                    onClick = { navController.navigate(DuongDan.XAC_NHAN_NOP) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Nộp bài thi đấu") }
            } else Text("Chưa vào trận")
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
