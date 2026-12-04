package vn.nhom

import io.ktor.server.routing.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.http.*
import kotlinx.serialization.json.*
import java.sql.Connection
import java.time.LocalDate
import java.time.ZoneId
import java.time.Instant
import kotlin.random.Random

private fun Connection.giaNhapPhong(ma:Long,nguoi:Long) {
    val p=mot("SELECT * FROM phong_thi WHERE ma_phong=? FOR UPDATE",ma) ?: throw LoiNghiepVu(404,"Khong tim thay phong")
    yeuCau(p.chuoi("trang_thai")=="CHO","Phong da bat dau hoac huy")
    if(mot("SELECT 1 FROM thanh_vien_phong WHERE ma_phong=? AND ma_tai_khoan=?",ma,nguoi)!=null) return
    val dem=mot("SELECT count(*) tong FROM thanh_vien_phong WHERE ma_phong=?",ma)!!.so("tong")
    yeuCau(dem<p.so("so_nguoi_toi_da"),"Phong da du so luong toi da")
    chay("INSERT INTO thanh_vien_phong(ma_phong,ma_tai_khoan) VALUES (?,?)",ma,nguoi)
}

fun Connection.thuQuyetToan(maPhong:Long) {
    val p=mot("SELECT * FROM phong_thi WHERE ma_phong=? FOR UPDATE",maPhong) ?: return
    if(p.chuoi("trang_thai")!="DANG_THI" || p["da_quyet_toan"]==true) return
    val ds=ds("SELECT ma_bai_lam,ma_tai_khoan,trang_thai FROM bai_lam WHERE ma_phong=? ORDER BY ma_bai_lam",maPhong)
    if(ds.size<2) return
    val het=mot("SELECT het_han_luc<=now() het FROM phong_thi WHERE ma_phong=?",maPhong)?.get("het")==true
    if(!het && ds.any {it.chuoi("trang_thai")!="DA_NOP"}) return
    ds.filter {it.chuoi("trang_thai")!="DA_NOP"}.forEach {chamBai(it.so("ma_bai_lam"))}
    val ketQua=ds("""SELECT l.ma_tai_khoan,t.ho_ten,l.so_cau_dung,l.thoi_gian_hoan_thanh_ms,l.thu_tu_nop,l.ma_bai_lam
        FROM bai_lam l JOIN tai_khoan t ON t.ma_tai_khoan=l.ma_tai_khoan WHERE l.ma_phong=?
        ORDER BY l.so_cau_dung DESC,l.thoi_gian_hoan_thanh_ms ASC,l.thu_tu_nop ASC""".trimIndent(),maPhong)
    yeuCau(ketQua.size in 2..50,"Phong phai co 2 den 50 nguoi")
    val n=ketQua.size
    val hoaDoiKhang=n==2 && ketQua[0].so("so_cau_dung")==ketQua[1].so("so_cau_dung") && ketQua[0].so("thoi_gian_hoan_thanh_ms")==ketQua[1].so("thoi_gian_hoan_thanh_ms")
    val now=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))
    for((i,r) in ketQua.withIndex()) {
        val hang=i+1
        val bienDong=tinhBienDongDiem(n,hang,hoaDoiKhang)
        val nguoi=r.so("ma_tai_khoan")
        chay("INSERT INTO so_du_thang(ma_tai_khoan,nam,thang) VALUES (?,?,?) ON CONFLICT DO NOTHING",nguoi,now.year,now.monthValue)
        val cu=mot("SELECT diem_tich_luy FROM so_du_thang WHERE ma_tai_khoan=? AND nam=? AND thang=? FOR UPDATE",nguoi,now.year,now.monthValue)!!.so("diem_tich_luy").toInt()
        val sau=(cu+bienDong).coerceAtLeast(0)
        val thuc=sau-cu
        chay("UPDATE so_du_thang SET diem_tich_luy=?,so_tran_thang=so_tran_thang+?,cap_nhat_luc=now() WHERE ma_tai_khoan=? AND nam=? AND thang=?",sau,if(hang==1&&!hoaDoiKhang)1 else 0,nguoi,now.year,now.monthValue)
        chay("""INSERT INTO bien_dong_diem(ma_phong,ma_tai_khoan,nam,thang,hang_thi,so_cau_dung,thoi_gian_hoan_thanh_ms,bien_dong_du_kien,bien_dong_thuc_te,so_du_sau)
        VALUES (?,?,?,?,?,?,?,?,?,?)""".trimIndent(),maPhong,nguoi,now.year,now.monthValue,hang,r.so("so_cau_dung"),r.so("thoi_gian_hoan_thanh_ms"),bienDong,thuc,sau)
    }
    chay("UPDATE phong_thi SET trang_thai='KET_THUC',ket_thuc_luc=now(),da_quyet_toan=true WHERE ma_phong=?",maPhong)
}

fun Route.apiPhongThi() {
    route("/phong-thi") {
        post("/tao") {
            val tk=call.taiKhoan();val b=call.receive<JsonObject>()
            val de=b.long("ma_bo_de");val max=b.num("so_nguoi_toi_da")
            yeuCau(max in 2..50,"So nguoi toi da 2..50")
            val id=CoSoDuLieu.ghi {cn->
                yeuCau(cn.mot("SELECT 1 FROM bo_de WHERE ma_bo_de=? AND da_cong_bo",de)!=null,"Bo de khong ton tai")
                var ma=""
                repeat(15) {
                    val ungVien=(1..8).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
                    if(cn.mot("SELECT 1 FROM phong_thi WHERE ma_phong_chu=?",ungVien)==null) { ma=ungVien;return@repeat }
                }
                yeuCau(ma.isNotBlank(),"Khong tao duoc ma phong")
                val idMoi=cn.them("INSERT INTO phong_thi(ma_phong_chu,ma_chu_phong,ma_bo_de,loai_thi,so_nguoi_toi_da) VALUES (?,?,?,?,?)",ma,tk.so("ma_tai_khoan"),de,if(max==2)"DOI_KHANG" else "THI_NHOM",max)
                cn.chay("INSERT INTO thanh_vien_phong(ma_phong,ma_tai_khoan) VALUES (?,?)",idMoi,tk.so("ma_tai_khoan"))
                idMoi
            }
            val p=CoSoDuLieu.doc {it.mot("SELECT ma_phong,ma_phong_chu,loai_thi,so_nguoi_toi_da FROM phong_thi WHERE ma_phong=?",id)}
            call.respond(HttpStatusCode.Created,phanHoi("du_lieu" to p))
        }
        post("/vao") {
            val tk=call.taiKhoan();val b=call.receive<JsonObject>()
            val code=b.text("ma_phong_chu").trim().uppercase()
            val p=CoSoDuLieu.ghi {cn ->
                val id=cn.mot("SELECT ma_phong FROM phong_thi WHERE ma_phong_chu=?",code)?.so("ma_phong") ?: throw LoiNghiepVu(404,"Ma phong khong ton tai")
                cn.giaNhapPhong(id,tk.so("ma_tai_khoan"));cn.mot("SELECT * FROM phong_thi WHERE ma_phong=?",id)
            }
            call.respond(phanHoi("du_lieu" to p))
        }
        get("/cua-toi") {
            val tk=call.taiKhoan()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->cn.ds("""SELECT p.ma_phong,p.ma_phong_chu,p.loai_thi,p.trang_thai,p.so_nguoi_toi_da,p.ma_bo_de
                FROM phong_thi p JOIN thanh_vien_phong tv ON p.ma_phong=tv.ma_phong WHERE tv.ma_tai_khoan=? ORDER BY p.ma_phong DESC LIMIT 50""".trimIndent(),tk.so("ma_tai_khoan"))}))
        }
        post("/{ma}/san-sang") {
            val tk=call.taiKhoan();val ma=call.parameters["ma"]!!.toLong();val b=call.receive<JsonObject>()
            CoSoDuLieu.ghi {cn ->
                yeuCau(cn.mot("SELECT 1 FROM phong_thi WHERE ma_phong=? AND trang_thai='CHO'",ma)!=null,"Phong khong con cho")
                yeuCau(cn.chay("UPDATE thanh_vien_phong SET san_sang=? WHERE ma_phong=? AND ma_tai_khoan=?",b.bool("san_sang"),ma,tk.so("ma_tai_khoan"))==1,"Khong thuoc phong")
            }
            call.respond(phanHoi("thanh_cong" to true))
        }
        post("/{ma}/bat-dau") {
            val tk=call.taiKhoan();val ma=call.parameters["ma"]!!.toLong()
            CoSoDuLieu.ghi {cn ->
                val p=cn.mot("SELECT * FROM phong_thi WHERE ma_phong=? FOR UPDATE",ma) ?:throw LoiNghiepVu(404,"Phong khong ton tai")
                yeuCau(p.chuoi("trang_thai")=="CHO" && p.so("ma_chu_phong")==tk.so("ma_tai_khoan"),"Chi chu phong duoc bat dau")
                val ds=cn.ds("SELECT ma_tai_khoan,san_sang FROM thanh_vien_phong WHERE ma_phong=?",ma)
                yeuCau(ds.size in 2..50 && ds.all {it["san_sang"]==true},"Can 2..50 nguoi va tat ca san sang")
                val de=cn.mot("SELECT thoi_gian_giay FROM bo_de WHERE ma_bo_de=?",p.so("ma_bo_de"))!!
                cn.chay("UPDATE phong_thi SET trang_thai='DANG_THI',loai_thi=?,bat_dau_luc=now(),het_han_luc=now()+(? * interval '1 second') WHERE ma_phong=?",if(ds.size==2)"DOI_KHANG" else "THI_NHOM",de.so("thoi_gian_giay"),ma)
                cn.chay("""INSERT INTO bai_lam(ma_tai_khoan,ma_bo_de,ma_phong,bat_dau_luc,het_han_luc)
                 SELECT tv.ma_tai_khoan,p.ma_bo_de,p.ma_phong,p.bat_dau_luc,p.het_han_luc
                 FROM thanh_vien_phong tv JOIN phong_thi p ON tv.ma_phong=p.ma_phong WHERE p.ma_phong=?""".trimIndent(),ma)
            }
            call.respond(phanHoi("thanh_cong" to true))
        }
        get("/{ma}") {
            val tk=call.taiKhoan();val ma=call.parameters["ma"]!!.toLong()
            val result=CoSoDuLieu.ghi {cn ->
                yeuCau(cn.mot("SELECT 1 FROM thanh_vien_phong WHERE ma_phong=? AND ma_tai_khoan=?",ma,tk.so("ma_tai_khoan"))!=null,"Khong thuoc phong")
                cn.thuQuyetToan(ma)
                val p=cn.mot("SELECT * FROM phong_thi WHERE ma_phong=?",ma)!!
                val ds=cn.ds("""SELECT tv.ma_tai_khoan,t.ho_ten,t.ten_dang_nhap,tv.san_sang,l.ma_bai_lam,l.trang_thai trang_thai_bai
                    FROM thanh_vien_phong tv JOIN tai_khoan t ON t.ma_tai_khoan=tv.ma_tai_khoan
                    LEFT JOIN bai_lam l ON l.ma_phong=tv.ma_phong AND l.ma_tai_khoan=tv.ma_tai_khoan WHERE tv.ma_phong=? ORDER BY tv.tham_gia_luc""".trimIndent(),ma)
                p+mapOf("thanh_vien" to ds,"so_nguoi_hien_tai" to ds.size)
            }
            call.respond(phanHoi("du_lieu" to result))
        }
        get("/{ma}/xep-hang") {
            val tk=call.taiKhoan();val ma=call.parameters["ma"]!!.toLong()
            val list=CoSoDuLieu.ghi {cn ->
                yeuCau(cn.mot("SELECT 1 FROM thanh_vien_phong WHERE ma_phong=? AND ma_tai_khoan=?",ma,tk.so("ma_tai_khoan"))!=null,"Khong thuoc phong")
                cn.thuQuyetToan(ma)
                val p=cn.mot("SELECT trang_thai FROM phong_thi WHERE ma_phong=?",ma)!!
                yeuCau(p.chuoi("trang_thai")=="KET_THUC","Tran chua ket thuc")
                cn.ds("""SELECT t.ho_ten,d.hang_thi,d.so_cau_dung,d.thoi_gian_hoan_thanh_ms,d.bien_dong_du_kien,d.bien_dong_thuc_te,d.so_du_sau
                  FROM bien_dong_diem d JOIN tai_khoan t ON t.ma_tai_khoan=d.ma_tai_khoan WHERE d.ma_phong=? ORDER BY d.hang_thi""".trimIndent(),ma)
            }
            call.respond(phanHoi("du_lieu" to list))
        }
    }
    route("/loi-moi-thi") {
        post {
            val tk=call.taiKhoan();val b=call.receive<JsonObject>();val phong=b.long("ma_phong");val user=b.text("nguoi_nhan").trim()
            yeuCau(user.isNotBlank(),"Can nhap email/ten dang nhap")
            val id=CoSoDuLieu.ghi {cn ->
                val p=cn.mot("SELECT * FROM phong_thi WHERE ma_phong=? FOR UPDATE",phong) ?:throw LoiNghiepVu(404,"Phong khong ton tai")
                yeuCau(p.so("ma_chu_phong")==tk.so("ma_tai_khoan") && p.chuoi("trang_thai")=="CHO","Chi chu phong duoc moi")
                val nhan=cn.mot("SELECT ma_tai_khoan FROM tai_khoan WHERE (lower(email)=lower(?) OR lower(ten_dang_nhap)=lower(?)) AND trang_thai='HOAT_DONG'",user,user)
                    ?: throw LoiNghiepVu(404,"Khong tim thay tai khoan")
                yeuCau(nhan.so("ma_tai_khoan")!=tk.so("ma_tai_khoan"),"Khong tu moi minh")
                cn.them("INSERT INTO loi_moi_thi(ma_phong,nguoi_moi,nguoi_nhan,het_han_luc) VALUES (?,?,?,now()+interval '1 day')",phong,tk.so("ma_tai_khoan"),nhan.so("ma_tai_khoan"))
            }
            call.respond(HttpStatusCode.Created,phanHoi("ma_loi_moi" to id))
        }
        get {
            val tk=call.taiKhoan()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->cn.ds("""SELECT m.ma_loi_moi,m.ma_phong,m.trang_thai,m.het_han_luc,p.ma_phong_chu,b.ten_bo_de,t.ho_ten nguoi_moi
              FROM loi_moi_thi m JOIN phong_thi p ON p.ma_phong=m.ma_phong JOIN bo_de b ON b.ma_bo_de=p.ma_bo_de JOIN tai_khoan t ON t.ma_tai_khoan=m.nguoi_moi
              WHERE m.nguoi_nhan=? ORDER BY m.ma_loi_moi DESC LIMIT 100""".trimIndent(),tk.so("ma_tai_khoan"))}))
        }
        post("/{ma}/tra-loi") {
            val tk=call.taiKhoan();val ma=call.parameters["ma"]!!.toLong();val chapNhan=call.receive<JsonObject>().bool("dong_y")
            val phong=CoSoDuLieu.ghi {cn ->
                val m=cn.mot("SELECT * FROM loi_moi_thi WHERE ma_loi_moi=? AND nguoi_nhan=? FOR UPDATE",ma,tk.so("ma_tai_khoan")) ?:throw LoiNghiepVu(404,"Khong tim thay loi moi")
                yeuCau(m.chuoi("trang_thai")=="CHO" && cn.mot("SELECT het_han_luc>now() con FROM loi_moi_thi WHERE ma_loi_moi=?",ma)?.get("con")==true,"Loi moi het han")
                if(chapNhan) cn.giaNhapPhong(m.so("ma_phong"),tk.so("ma_tai_khoan"))
                cn.chay("UPDATE loi_moi_thi SET trang_thai=? WHERE ma_loi_moi=?",if(chapNhan)"DONG_Y" else "TU_CHOI",ma)
                m.so("ma_phong")
            }
            call.respond(phanHoi("ma_phong" to phong,"dong_y" to chapNhan))
        }
    }
    get("/xep-hang/thang") {
        call.taiKhoan()
        val ngay=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"))
        val nam=call.request.queryParameters["nam"]?.toIntOrNull() ?: ngay.year
        val thang=call.request.queryParameters["thang"]?.toIntOrNull() ?: ngay.monthValue
        yeuCau(nam in 2020..2200 && thang in 1..12,"Thang/năm khong hop le")
        call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->cn.ds("""SELECT t.ma_tai_khoan,t.ho_ten,s.diem_tich_luy,s.so_tran_thang
         FROM so_du_thang s JOIN tai_khoan t ON t.ma_tai_khoan=s.ma_tai_khoan
         WHERE s.nam=? AND s.thang=? ORDER BY s.diem_tich_luy DESC,s.so_tran_thang DESC,t.ma_tai_khoan ASC LIMIT 100""".trimIndent(),nam,thang)}))
    }
}
