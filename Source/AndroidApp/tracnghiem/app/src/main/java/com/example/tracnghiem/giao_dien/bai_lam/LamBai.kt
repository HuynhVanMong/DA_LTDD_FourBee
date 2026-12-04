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
fun ManHinhLamBai(navController: NavHostController) {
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
    val ds = vm.danhSachCauHoi
    val viTri = vm.viTri.coerceIn(0, (ds.size - 1).coerceAtLeast(0))
    val cau = ds.getOrNull(viTri)
    KhungManHinh("Làm bài trắc nghiệm", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Còn lại: ${giayCon / 60} phút ${giayCon % 60} giây",
                style = MaterialTheme.typography.titleMedium
            )
            Text("Đã trả lời ${vm.luaChon.size}/${ds.size} câu")
            if (cau == null) {
                Text("Chưa tải câu hỏi")
            } else {
                LinearProgressIndicator(
                    progress = { (viTri + 1).toFloat() / ds.size },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Câu ${viTri + 1}/${ds.size}: ${cau.xau("noi_dung")}",
                    style = MaterialTheme.typography.titleLarge
                )
                cau.mang("phuong_an").forEach { p ->
                    val ma = p.soLon("ma_phuong_an")
                    if (!(vm.phuongAnAn[cau.soLon("ma_cau_hoi")]?.contains(ma) ?: false)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(
                                selected = vm.luaChon[cau.soLon("ma_cau_hoi")] == ma,
                                onClick = { scope.launch { vm.chon(cau.soLon("ma_cau_hoi"), ma) } },
                                enabled = giayCon > 0 && !vm.dangGui
                            )
                            Text("${p.xau("nhan")}. ${p.xau("noi_dung")}")
                        }
                    }
                }
                OutlinedButton(
                    onClick = { scope.launch { vm.dungTroGiup(cau.soLon("ma_cau_hoi")) } },
                    enabled = giayCon > 0 && vm.maPhong == 0L && vm.soQuyenCon() > 0 && !vm.phuongAnAn.containsKey(
                        cau.soLon("ma_cau_hoi")
                    )
                ) { Text("50/50 (còn ${vm.soQuyenCon()} quyền)") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { vm.viTri-- },
                        enabled = viTri > 0,
                        modifier = Modifier.weight(1f)
                    ) { Text("Câu trước") }
                    Button(
                        onClick = { vm.viTri++ },
                        enabled = viTri < ds.lastIndex,
                        modifier = Modifier.weight(1f)
                    ) { Text("Câu tiếp") }
                }
                OutlinedButton(
                    onClick = { navController.navigate(DuongDan.DANH_SACH_CAU_HOI) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Danh sách câu hỏi") }
                Button(
                    onClick = { navController.navigate(DuongDan.XAC_NHAN_NOP) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Nộp bài") }
            }
            if (vm.loi.isNotBlank()) Text(vm.loi, color = MaterialTheme.colorScheme.error)
        }
    }
}
