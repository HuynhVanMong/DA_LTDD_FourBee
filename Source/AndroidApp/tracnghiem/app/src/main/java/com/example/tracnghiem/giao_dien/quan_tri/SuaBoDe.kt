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
fun ManHinhSuaBoDe(navController: NavHostController, ma: Int) {
    val vm = LocalQuanTri.current;
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        vm.taiChuDe(true); vm.taiCauHoi(); if (ma > 0) vm.taiChiTietBoDe(
        ma,
        true
    )
    }
    val cu = DuLieuMau.layBoDe(ma)
    var ten by remember(ma) { mutableStateOf(cu?.ten ?: "") }
    var chu by remember(ma) { mutableIntStateOf(cu?.maChuDe ?: 1) }
    var moTa by remember(ma) { mutableStateOf("") }
    var doKho by remember(ma) { mutableStateOf(cu?.doKho ?: "Dễ") }
    var phut by remember(ma) { mutableStateOf("${cu?.thoiGianPhut ?: 5}") }
    var congBo by remember(ma) { mutableStateOf(cu?.congBo ?: false) }
    val chon = remember(ma) { mutableStateListOf<Int>() }
    LaunchedEffect(vm.chiTietDe) {
        if (ma > 0 && vm.chiTietDe.so("ma_bo_de") == ma) {
            chon.clear(); chon.addAll(vm.chiTietDe.mangSo("danh_sach_ma_cau_hoi"))
            moTa = vm.chiTietDe.xau("mo_ta")
            phut = "${(vm.chiTietDe.so("thoi_gian_giay") + 59) / 60}"
            congBo = vm.chiTietDe.dung("da_cong_bo")
        }
    }
    var tb by remember { mutableStateOf("") }
    KhungManHinh(if (ma > 0) "Sửa bộ đề" else "Thêm bộ đề", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                ten,
                { ten = it },
                label = { Text("Tên bộ đề") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                moTa,
                { moTa = it },
                label = { Text("Mô tả") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Chọn chủ đề")
            DuLieuMau.chuDe.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = chu == c.ma,
                        onClick = { chu = c.ma; chon.clear() }); Text(c.ten)
                }
            }
            Text("Độ khó")
            Row {
                listOf("Dễ", "Vừa", "Khó").forEach { d ->
                    TextButton(onClick = {
                        doKho = d
                    }) { Text(if (doKho == d) "✓$d" else d) }
                }
            }
            OutlinedTextField(
                phut,
                { phut = it },
                label = { Text("Thời gian phút") },
                modifier = Modifier.fillMaxWidth()
            )
            Text("Chọn câu hỏi (${chon.size} câu)")
            DuLieuMau.cauHoi.filter { it.maChuDe == chu }.forEach { c ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = chon.contains(c.ma),
                        onCheckedChange = { if (it) chon.add(c.ma) else chon.remove(c.ma) })
                    Text(c.noiDung, modifier = Modifier.weight(1f))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = congBo,
                    onCheckedChange = { congBo = it }); Text("Công bố bộ đề")
            }
            Button(onClick = {
                scope.launch {
                    if (vm.luuBoDe(
                            ma,
                            chu,
                            ten,
                            moTa,
                            doKho,
                            (phut.toIntOrNull() ?: 5) * 60,
                            chon.toList(),
                            congBo
                        )
                    ) navController.popBackStack() else tb = vm.loi
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Lưu bộ đề") }
            Text(tb)
        }
    }
}
