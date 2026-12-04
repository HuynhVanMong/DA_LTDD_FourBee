package vn.nhom.tracnghiem.giao_dien.bo_de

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


@Composable fun ManHinhDanhGiaBinhLuan(navController:NavHostController,ma:Int){
    val vm=LocalQuanTri.current;val scope=rememberCoroutineScope()
    var sao by remember{mutableIntStateOf(5)};var noiDung by remember{mutableStateOf("")};var tb by remember{mutableStateOf("")}
    LaunchedEffect(ma){vm.taiDanhGia(ma)}
    KhungManHinh("Đánh giá và bình luận",navController){pad->
        Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text("Đánh giá của học sinh",style=MaterialTheme.typography.titleLarge)
            vm.danhGia.forEach{d->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(12.dp)){
                Text("${d.xau("ho_ten")} – ${d.so("so_sao")} sao",style=MaterialTheme.typography.titleMedium)
                Text(d.xau("binh_luan"))
            }}}
            Text("Gửi đánh giá (chỉ sau khi đã làm bộ đề)")
            Row {for(i in 1..5){TextButton(onClick={sao=i}){Text(if(i==sao)"★$i" else "$i")}}}
            OutlinedTextField(noiDung,{noiDung=it},label={Text("Bình luận")},modifier=Modifier.fillMaxWidth())
            Button(onClick={scope.launch{tb=if(vm.guiDanhGia(ma,sao,noiDung))"Đã gửi đánh giá" else vm.loi}},modifier=Modifier.fillMaxWidth()){Text("Gửi / cập nhật đánh giá")}
            if(tb.isNotBlank())Text(tb)
        }
    }
}
