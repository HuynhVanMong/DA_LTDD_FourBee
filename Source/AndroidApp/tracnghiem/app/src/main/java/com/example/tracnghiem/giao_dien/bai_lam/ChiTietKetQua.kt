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
fun ManHinhChiTietKetQua(navController: NavHostController) {
    val vm = LocalBaiLam.current
    val r = vm.ketQua
    KhungManHinh("Chi tiết kết quả", navController) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            r.mang("chi_tiet").forEachIndexed { i, c ->
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Câu ${i + 1}: ${c.xau("noi_dung")}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        val daChon = c.soLon("ma_phuong_an");
                        val dung = c.soLon("ma_dap_an_dung")
                        Text(
                            when {
                                daChon == 0L -> "Chưa trả lời"; c.dung("la_dung") -> "Trả lời đúng"; else -> "Trả lời sai"
                            }
                        )
                        c.mang("phuong_an").forEach { p ->
                            Text(
                                "${p.xau("nhan")}. ${p.xau("noi_dung")}${
                                    if (p.soLon("ma_phuong_an") == dung) " ✓ Đúng" else ""
                                }${if (p.soLon("ma_phuong_an") == daChon) " – Bạn chọn" else ""}"
                            )
                        }
                    }
                }
            }
            if (r.mang("chi_tiet").isEmpty()) Text("Chưa có kết quả chi tiết")
        }
    }
}
