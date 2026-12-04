package vn.nhom.tracnghiem.mo_hinh_man_hinh

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import android.util.Log
import com.google.gson.JsonObject
import vn.nhom.tracnghiem.api.*
import vn.nhom.tracnghiem.du_lieu_mau.*
import java.time.Instant
import java.time.LocalDate

class TaiKhoanViewModel : ViewModel() {
    var loi by mutableStateOf("")
    var dangTai by mutableStateOf(false)
    var thongBaoMayChu by mutableStateOf("")

    // Dung nut nay de phan biet loi ket noi voi loi dang nhap.
    suspend fun kiemTraMayChu() {
        thongBaoMayChu = "Dang kiem tra may chu..."
        try {
            val ketQua = KetNoiApi.dichVu.kiemTraMayChu()
            thongBaoMayChu = if (ketQua.dung("thanh_cong")) {
                "Ket noi Ktor thanh cong"
            } else {
                "May chu phan hoi nhung chua dung du lieu: $ketQua"
            }
            Log.d("TRAC_NGHIEM_API", "Kiem tra ket noi: ${ketQua.dung("thanh_cong")}")
        } catch (e: Exception) {
            thongBaoMayChu = loiApi(e)
        }
    }

    suspend fun dangNhap(email: String, matKhau: String): Boolean {
        dangTai = true
        loi = ""
        return try {
            val ketQua = KetNoiApi.dichVu.dangNhap(
                mapOf("email" to email.trim(), "mat_khau" to matKhau)
            )
            // Server tra {"token": "...", "tai_khoan": {...}}
            val tokenNhan = ketQua.xau("token")
            val taiKhoan = ketQua.con("tai_khoan")
            val vaiTroNhan = taiKhoan.xau("vai_tro")

            if (tokenNhan.isBlank()) {
                throw IllegalStateException("API dang nhap khong tra token")
            }
            if (vaiTroNhan != "ADMIN" && vaiTroNhan != "USER") {
                throw IllegalStateException("API khong tra vai tro ADMIN/USER")
            }

            PhienDangNhap.token = tokenNhan
            PhienDangNhap.vaiTro = vaiTroNhan
            PhienDangNhap.maTaiKhoan = taiKhoan.soLon("ma_tai_khoan")
            PhienDangNhap.hoTen = taiKhoan.xau("ho_ten")
            PhienDangNhap.email = taiKhoan.xau("email")
            DuLieuMau.tenDangNhap = PhienDangNhap.hoTen
            DuLieuMau.emailDangNhap = PhienDangNhap.email
            DuLieuMau.chuDe.clear()
            DuLieuMau.boDe.clear()
            DuLieuMau.cauHoi.clear()
            DuLieuMau.lichSu.clear()
            Log.d("TRAC_NGHIEM_API", "Dang nhap thanh cong, vai tro: $vaiTroNhan")
            true
        } catch (e: Exception) {
            PhienDangNhap.dangXuat()
            loi = loiApi(e)
            false
        } finally {
            dangTai = false
        }
    }

    suspend fun dangKy(ten: String, ho: String, email: String, mk: String): Boolean {
        dangTai = true
        loi = ""
        return try {
            KetNoiApi.dichVu.dangKy(
                mapOf("ten_dang_nhap" to ten, "ho_ten" to ho, "email" to email, "mat_khau" to mk)
            )
            true
        } catch (e: Exception) {
            loi = loiApi(e)
            false
        } finally {
            dangTai = false
        }
    }

    suspend fun capNhat(ho: String, email: String): Boolean = try {
        KetNoiApi.dichVu.suaThongTin(mapOf("ho_ten" to ho, "email" to email))
        DuLieuMau.tenDangNhap = ho
        DuLieuMau.emailDangNhap = email
        true
    } catch (e: Exception) {
        loi = loiApi(e)
        false
    }

    suspend fun doiMatKhau(cu: String, moi: String): Boolean = try {
        KetNoiApi.dichVu.doiMatKhau(mapOf("mat_khau_cu" to cu, "mat_khau_moi" to moi))
        true
    } catch (e: Exception) {
        loi = loiApi(e)
        false
    }

    fun dangXuat() {
        PhienDangNhap.dangXuat()
        DuLieuMau.chuDe.clear()
        DuLieuMau.boDe.clear()
        DuLieuMau.cauHoi.clear()
        DuLieuMau.lichSu.clear()
        loi = ""
        thongBaoMayChu = ""
    }
}

class QuanTriViewModel : ViewModel() {
    fun xoaPhien() {
        thongKe = JsonObject(); danhSachTaiKhoan = emptyList(); danhSachCauHoi =
            emptyList(); danhSachBoDe = emptyList(); chiTietDe = JsonObject(); danhGia =
            emptyList(); loi = ""
    }

    var loi by mutableStateOf("")
    var thongKe by mutableStateOf(JsonObject())
    var danhSachTaiKhoan by mutableStateOf<List<JsonObject>>(emptyList())
    var danhSachCauHoi by mutableStateOf<List<JsonObject>>(emptyList())
    var danhSachBoDe by mutableStateOf<List<JsonObject>>(emptyList())
    var chiTietDe by mutableStateOf(JsonObject())
    var danhGia by mutableStateOf<List<JsonObject>>(emptyList())
    private val api get() = KetNoiApi.dichVu
    suspend fun taiChuDe(admin: Boolean = false) {
        try {
            val response = if (admin) api.chuDeAdmin() else api.chuDe()
            DuLieuMau.chuDe.clear()
            DuLieuMau.chuDe.addAll(response.mang("du_lieu").filter { !it.dung("da_an") }.map {
                ChuDe(
                    it.so("ma_chu_de"), it.xau("ten_chu_de"), when (it.xau("cap_hoc")) {
                        "CAP_1" -> "Tiểu học"; "CAP_2" -> "THCS"; else -> "THPT"
                    }
                )
            })
            loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun luuChuDe(ma: Int, ten: String, cap: String, moTa: String = ""): Boolean = try {
        val capApi = when (cap) {
            "Tiểu học" -> "CAP_1"; "THCS" -> "CAP_2"; else -> "CAP_3"
        }
        val body = mapOf<String, Any?>(
            "ten_chu_de" to ten,
            "cap_hoc" to capApi,
            "mo_ta" to moTa,
            "da_an" to false
        )
        if (ma > 0) api.suaChuDe(ma, body) else api.themChuDe(body)
        taiChuDe(true); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun anChuDe(ma: Int): Boolean = try {
        api.anChuDe(ma); taiChuDe(true); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun anCauHoi(ma: Int): Boolean = try {
        api.anCauHoi(ma); taiCauHoi(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun anBoDe(ma: Int): Boolean = try {
        api.anBoDe(ma); taiBoDe(true); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiCauHoi() {
        try {
            danhSachCauHoi = api.cauHoiAdmin().mang("du_lieu")
            DuLieuMau.cauHoi.clear()
            DuLieuMau.cauHoi.addAll(danhSachCauHoi.filter { !it.dung("da_an") }.map { j ->
                val pa = j.mang("phuong_an")
                CauHoi(
                    j.so("ma_cau_hoi"),
                    j.so("ma_chu_de"),
                    j.xau("noi_dung"),
                    pa.map { it.xau("noi_dung") },
                    pa.indexOfFirst { it.dung("la_dap_an_dung") },
                    when (j.xau("do_kho")) {
                        "DE" -> "Dễ"; "KHO" -> "Khó"; else -> "Vừa"
                    }
                )
            })
            loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun luuCauHoi(
        ma: Int,
        chuDe: Int,
        noiDung: String,
        doKho: String,
        diem: Int,
        pa: List<String>,
        dung: Int
    ): Boolean = try {
        val payload = mapOf<String, Any?>(
            "ma_chu_de" to chuDe, "noi_dung" to noiDung, "do_kho" to when (doKho) {
                "Dễ" -> "DE"; "Khó" -> "KHO"; else -> "TRUNG_BINH"
            }, "diem_so" to diem, "da_an" to false,
            "phuong_an" to pa.mapIndexed { i, txt ->
                mapOf(
                    "nhan" to "${'A' + i}",
                    "noi_dung" to txt,
                    "la_dap_an_dung" to (i == dung)
                )
            })
        if (ma > 0) api.suaCauHoi(ma, payload) else api.themCauHoi(payload)
        taiCauHoi(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiBoDe(admin: Boolean = false) {
        try {
            val response = if (admin) api.boDeAdmin() else api.boDe()
            danhSachBoDe = response.mang("du_lieu")
            DuLieuMau.boDe.clear()
            DuLieuMau.boDe.addAll(danhSachBoDe.map { j ->
                val maList =
                    j.mangSo("danh_sach_ma_cau_hoi").ifEmpty { (1..j.so("so_cau")).toList() }
                BoDe(
                    j.so("ma_bo_de"),
                    j.xau("ten_bo_de"),
                    j.so("ma_chu_de"),
                    when (j.xau("do_kho")) {
                        "DE" -> "Dễ"; "KHO" -> "Khó"; else -> "Vừa"
                    },
                    (j.so("thoi_gian_giay") + 59) / 60,
                    maList,
                    j.so("luot_lam"),
                    j.xau("diem_trung_binh").toFloatOrNull() ?: 0f,
                    if (admin) j.dung("da_cong_bo") else true
                )
            })
            loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun taiChiTietBoDe(ma: Int, quanTri: Boolean = false): JsonObject? = try {
        val d =
            (if (quanTri) api.chiTietBoDeAdmin(ma) else api.chiTietBoDe(ma)).con("du_lieu"); chiTietDe =
            d
        val idx = DuLieuMau.boDe.indexOfFirst { it.ma == ma }
        if (idx >= 0) DuLieuMau.boDe[idx] =
            DuLieuMau.boDe[idx].copy(maCauHoi = d.mangSo("danh_sach_ma_cau_hoi"))
        d
    } catch (e: Exception) {
        loi = loiApi(e); null
    }

    suspend fun luuBoDe(
        ma: Int,
        chu: Int,
        ten: String,
        moTa: String,
        doKho: String,
        giay: Int,
        ds: List<Int>,
        congBo: Boolean
    ): Boolean = try {
        val b = mapOf<String, Any?>(
            "ma_chu_de" to chu,
            "ten_bo_de" to ten,
            "mo_ta" to moTa,
            "do_kho" to when (doKho) {
                "Dễ" -> "DE"; "Khó" -> "KHO"; else -> "TRUNG_BINH"
            },
            "thoi_gian_giay" to giay,
            "danh_sach_ma_cau_hoi" to ds,
            "da_cong_bo" to congBo
        )
        if (ma > 0) api.suaBoDe(ma, b) else api.themBoDe(b)
        taiBoDe(true); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiNguoiDung() {
        try {
            danhSachTaiKhoan = api.danhSachNguoiDung().mang("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun khoaNguoiDung(ma: Long, khoa: Boolean): Boolean = try {
        api.khoaTaiKhoan(
            ma,
            mapOf("trang_thai" to if (khoa) "KHOA" else "HOAT_DONG")
        ); taiNguoiDung(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiThongKe() {
        try {
            thongKe = api.thongKe().con("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun taiDanhGia(ma: Int) {
        try {
            danhGia = api.danhGia(ma).mang("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun guiDanhGia(ma: Int, sao: Int, binhLuan: String): Boolean = try {
        api.guiDanhGia(ma, mapOf("so_sao" to sao, "binh_luan" to binhLuan)); taiDanhGia(ma); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }
}

class BaiLamViewModel : ViewModel() {
    fun xoaPhien() {
        maBaiLam = 0L; maBoDe = 0; maPhong = 0L; hetHan = ""; danhSachCauHoi =
            emptyList(); luaChon.clear(); phuongAnAn.clear(); soLanTroGiup = 0; ketQua =
            JsonObject(); loi = ""
    }

    var maBaiLam by mutableLongStateOf(0L)
    var maBoDe by mutableIntStateOf(0)
    var maPhong by mutableLongStateOf(0L)
    var hetHan by mutableStateOf("")
    private var mocHetHanOnDinh: Long = 0L
    private fun dongBoDongHo(serverNow: String) {
        try {
            val con = Instant.parse(hetHan).toEpochMilli() - Instant.parse(serverNow).toEpochMilli()
            mocHetHanOnDinh = android.os.SystemClock.elapsedRealtime() + con.coerceAtLeast(0L)
        } catch (_: Exception) {
            mocHetHanOnDinh = 0L
        }
    }

    var danhSachCauHoi by mutableStateOf<List<JsonObject>>(emptyList())
    val luaChon = mutableStateMapOf<Long, Long>()
    val phuongAnAn = mutableStateMapOf<Long, List<Long>>()
    var soLanTroGiup by mutableIntStateOf(0)
    fun soQuyenCon(): Int {
        val tong = danhSachCauHoi.size
        val da = luaChon.size
        val them =
            tong > 1 && tong != 10 && da < tong && da >= if (tong in 2..9) (tong + 1) / 2 else 10
        return (1 + (if (them) 1 else 0) - soLanTroGiup).coerceAtLeast(0)
    }

    var viTri by mutableIntStateOf(0)
    var ketQua by mutableStateOf(JsonObject())
    var loi by mutableStateOf("")
    var dangGui by mutableStateOf(false)
    private val api get() = KetNoiApi.dichVu
    suspend fun batDau(de: Int, phong: Long = 0L): Boolean {
        dangGui = true; loi = ""
        return try {
            val r = api.batDauBai(mapOf("ma_bo_de" to de, "ma_phong" to phong)).con("du_lieu")
            maBaiLam = r.soLon("ma_bai_lam"); maBoDe = de; maPhong = phong; hetHan =
                r.xau("het_han_luc")
            danhSachCauHoi = r.mang("cau_hoi"); dongBoDongHo(r.xau("thoi_gian_may_chu")); viTri =
                0; luaChon.clear(); phuongAnAn.clear(); soLanTroGiup = 0; ketQua = JsonObject()
            true
        } catch (e: Exception) {
            loi = loiApi(e); false
        }.also { dangGui = false }
    }

    suspend fun dongBo(): Boolean = try {
        val r = api.cauHoiBaiLam(maBaiLam).con("du_lieu")
        danhSachCauHoi = r.mang("cau_hoi"); hetHan =
            r.xau("het_han_luc"); dongBoDongHo(r.xau("thoi_gian_may_chu"))
        luaChon.clear(); r.mang("lua_chon")
            .forEach { luaChon[it.soLon("ma_cau_hoi")] = it.soLon("ma_phuong_an") }
        true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun chon(cau: Long, phuongAn: Long): Boolean = try {
        dangGui = true; api.chonDapAn(
            maBaiLam,
            cau,
            mapOf("ma_phuong_an" to phuongAn)
        ); luaChon[cau] = phuongAn; true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }.also { dangGui = false }

    suspend fun dungTroGiup(cau: Long): Boolean = try {
        val b = api.troGiup(maBaiLam, mapOf("ma_cau_hoi" to cau)).con("du_lieu")
        phuongAnAn[cau] = b.mangSo("ma_phuong_an_an").map { it.toLong() }; soLanTroGiup++; true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun nop(): Boolean = try {
        dangGui = true; api.nopBai(maBaiLam); taiKetQua(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }.also { dangGui = false }

    suspend fun taiKetQua(ma: Long = maBaiLam): Boolean = try {
        ketQua = api.ketQua(ma).con("du_lieu"); maBaiLam = ma; true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    fun soGiayCon(): Long = try {
        val con =
            if (mocHetHanOnDinh > 0L) mocHetHanOnDinh - android.os.SystemClock.elapsedRealtime()
            else Instant.parse(hetHan).toEpochMilli() - System.currentTimeMillis()
        ((con + 999) / 1000).coerceAtLeast(0)
    } catch (_: Exception) {
        0
    }
}

class LichSuViewModel : ViewModel() {
    fun xoaPhien() {
        lichSu = emptyList(); chiTiet = JsonObject(); loi = ""
    }

    var lichSu by mutableStateOf<List<JsonObject>>(emptyList())
    var chiTiet by mutableStateOf(JsonObject())
    var loi by mutableStateOf("")
    suspend fun taiLichSu(chu: Long = 0) {
        try {
            lichSu = KetNoiApi.dichVu.lichSu(chu).mang("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun taiChiTiet(ma: Long) {
        try {
            chiTiet = KetNoiApi.dichVu.ketQua(ma).con("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }
}

class ThiDauViewModel : ViewModel() {
    fun xoaPhien() {
        maPhong = 0L; maPhongChu = ""; thongTinPhong = JsonObject(); loiMoi =
            emptyList(); xepHangPhong = emptyList(); xepHangThang = emptyList(); loi = ""
    }

    var maPhong by mutableLongStateOf(0L)
    var maPhongChu by mutableStateOf("")
    var thongTinPhong by mutableStateOf(JsonObject())
    var loiMoi by mutableStateOf<List<JsonObject>>(emptyList())
    var xepHangPhong by mutableStateOf<List<JsonObject>>(emptyList())
    var xepHangThang by mutableStateOf<List<JsonObject>>(emptyList())
    var loi by mutableStateOf("")
    private val api get() = KetNoiApi.dichVu
    suspend fun tao(de: Int, max: Int): Boolean = try {
        val p = api.taoPhong(mapOf("ma_bo_de" to de, "so_nguoi_toi_da" to max)).con("du_lieu")
        maPhong = p.soLon("ma_phong"); maPhongChu = p.xau("ma_phong_chu"); xepHangPhong =
            emptyList(); taiPhong(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun vao(code: String): Boolean = try {
        val p = api.vaoPhong(mapOf("ma_phong_chu" to code)).con("du_lieu")
        maPhong = p.soLon("ma_phong"); maPhongChu = p.xau("ma_phong_chu"); xepHangPhong =
            emptyList(); taiPhong(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiPhong() {
        if (maPhong == 0L) return; try {
            thongTinPhong = api.phong(maPhong).con("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun sanSang(san: Boolean): Boolean = try {
        api.sanSang(maPhong, mapOf("san_sang" to san)); taiPhong(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun batDau(): Boolean = try {
        api.batDauPhong(maPhong); taiPhong(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun moi(nguoi: String): Boolean = try {
        api.moiThi(mapOf("ma_phong" to maPhong, "nguoi_nhan" to nguoi)); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiLoiMoi() {
        try {
            loiMoi = api.loiMoi().mang("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun traLoi(ma: Long, dongY: Boolean): Boolean = try {
        val r = api.traLoiLoiMoi(ma, mapOf("dong_y" to dongY)); if (dongY) {
            maPhong = r.soLon("ma_phong"); taiPhong()
        }; taiLoiMoi(); true
    } catch (e: Exception) {
        loi = loiApi(e); false
    }

    suspend fun taiXepHangPhong() {
        try {
            xepHangPhong = api.xepHangPhong(maPhong).mang("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }

    suspend fun taiXepHangThang() {
        try {
            val d = LocalDate.now(); xepHangThang =
                api.xepHangThang(d.year, d.monthValue).mang("du_lieu"); loi = ""
        } catch (e: Exception) {
            loi = loiApi(e)
        }
    }
}
