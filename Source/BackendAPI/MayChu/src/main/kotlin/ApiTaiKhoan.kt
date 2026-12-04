package vn.nhom

import io.ktor.server.routing.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.http.*
import kotlinx.serialization.json.*

fun Route.apiTaiKhoan() {
    route("/tai-khoan") {
        post("/dang-ky") {
            val b=call.receive<JsonObject>()
            val ten=b.text("ten_dang_nhap").trim();val email=b.text("email").trim().lowercase()
            val hoten=b.text("ho_ten").trim();val pass=b.text("mat_khau")
            yeuCau(ten.length in 3..50 && email.contains('@') && hoten.isNotBlank() && pass.length>=8,"Du lieu dang ky khong hop le")
            val id=CoSoDuLieu.ghi { cn ->
                yeuCau(cn.mot("SELECT 1 FROM tai_khoan WHERE ten_dang_nhap=? OR email=?",ten,email)==null,"Email/ten dang nhap da duoc su dung")
                cn.them("INSERT INTO tai_khoan(ten_dang_nhap,email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,?,?,'USER')",ten,email,BaoMat.bamMatKhau(pass),hoten)
            }
            call.respond(HttpStatusCode.Created,phanHoi("ma_tai_khoan" to id,"thong_bao" to "Dang ky thanh cong"))
        }
        post("/dang-nhap") {
            val b=call.receive<JsonObject>()
            val ten=b.text("email").trim().lowercase();val mk=b.text("mat_khau")
            val tk=CoSoDuLieu.doc { cn ->cn.mot("SELECT * FROM tai_khoan WHERE lower(email)=? OR lower(ten_dang_nhap)=?",ten,ten) }
            if(tk==null || !BaoMat.kiemTra(mk,tk.chuoi("mat_khau_bam"))) throw LoiNghiepVu(401,"Email hoac mat khau sai")
            if(tk.chuoi("trang_thai")!="HOAT_DONG") throw LoiNghiepVu(403,"Tai khoan bi khoa")
            call.respond(phanHoi("token" to BaoMat.taoToken(tk.so("ma_tai_khoan")),"tai_khoan" to tk.filterKeys { it!="mat_khau_bam" }))
        }
        get("/toi") {call.respond(phanHoi("tai_khoan" to call.taiKhoan()))}
        put("/toi") {
            val tk=call.taiKhoan();val b=call.receive<JsonObject>()
            val ho=b.text("ho_ten").trim()
            yeuCau(ho.length in 2..120,"Ho ten khong hop le")
            val email=b.text("email").trim().lowercase()
            yeuCau(email.contains('@'),"Email khong hop le")
            CoSoDuLieu.ghi {cn->cn.chay("UPDATE tai_khoan SET ho_ten=?,email=? WHERE ma_tai_khoan=?",ho,email,tk.so("ma_tai_khoan"))}
            call.respond(phanHoi("thanh_cong" to true))
        }
        put("/doi-mat-khau") {
            val tk=call.taiKhoan();val b=call.receive<JsonObject>()
            val cu=b.text("mat_khau_cu");val moi=b.text("mat_khau_moi")
            yeuCau(moi.length>=8,"Mat khau moi qua ngan")
            CoSoDuLieu.ghi {cn ->
                val r=cn.mot("SELECT mat_khau_bam FROM tai_khoan WHERE ma_tai_khoan=? FOR UPDATE",tk.so("ma_tai_khoan"))!!
                yeuCau(BaoMat.kiemTra(cu,r.chuoi("mat_khau_bam")),"Mat khau cu khong dung")
                cn.chay("UPDATE tai_khoan SET mat_khau_bam=? WHERE ma_tai_khoan=?",BaoMat.bamMatKhau(moi),tk.so("ma_tai_khoan"))
            }
            call.respond(phanHoi("thanh_cong" to true))
        }
        get("/tim-kiem") {
            call.taiKhoan()
            val q=call.request.queryParameters["q"]?.trim().orEmpty()
            yeuCau(q.length>=2,"Can nhap it nhat 2 ky tu")
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->
                cn.ds("SELECT ma_tai_khoan,ten_dang_nhap,ho_ten FROM tai_khoan WHERE trang_thai='HOAT_DONG' AND (ten_dang_nhap ILIKE ? OR ho_ten ILIKE ?) LIMIT 20", "%$q%","%$q%")
            }))
        }
    }
    route("/quan-tri") {
        get("/tai-khoan") {
            call.admin()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->cn.ds("SELECT ma_tai_khoan,ten_dang_nhap,email,ho_ten,vai_tro,trang_thai,tao_luc FROM tai_khoan ORDER BY ma_tai_khoan DESC LIMIT 500")}))
        }
        put("/tai-khoan/{ma}/trang-thai") {
            val actor=call.admin();val id=call.parameters["ma"]?.toLongOrNull() ?: throw LoiNghiepVu("Ma tai khoan khong hop le")
            val status=call.receive<JsonObject>().text("trang_thai")
            yeuCau(status in listOf("KHOA","HOAT_DONG"),"Trang thai khong hop le")
            yeuCau(actor.so("ma_tai_khoan")!=id,"Khong duoc khoa chinh minh")
            val k=CoSoDuLieu.ghi { cn ->cn.chay("UPDATE tai_khoan SET trang_thai=? WHERE ma_tai_khoan=? AND vai_tro='USER'",status,id)}
            yeuCau(k==1,"Khong tim thay USER")
            call.respond(phanHoi("thanh_cong" to true))
        }
        get("/thong-ke") {
            call.admin()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->
                val tong=cn.mot("SELECT (SELECT count(*) FROM tai_khoan) so_tai_khoan,(SELECT count(*) FROM chu_de WHERE NOT da_an) so_chu_de,(SELECT count(*) FROM cau_hoi WHERE NOT da_an) so_cau_hoi,(SELECT count(*) FROM bo_de WHERE da_cong_bo) so_bo_de,(SELECT count(*) FROM bai_lam WHERE trang_thai='DA_NOP') so_luot_lam")
                val theoDe=cn.ds("SELECT b.ma_bo_de,b.ten_bo_de,count(l.ma_bai_lam) luot_lam,coalesce(round(avg(l.diem_bai),2),0) diem_trung_binh FROM bo_de b LEFT JOIN bai_lam l ON b.ma_bo_de=l.ma_bo_de AND l.trang_thai='DA_NOP' GROUP BY b.ma_bo_de ORDER BY luot_lam DESC LIMIT 30")
                val theoChuDe=cn.ds("SELECT c.ten_chu_de,count(l.ma_bai_lam) luot_lam,coalesce(round(avg(l.diem_bai),2),0) diem_trung_binh FROM chu_de c LEFT JOIN bo_de b ON c.ma_chu_de=b.ma_chu_de LEFT JOIN bai_lam l ON l.ma_bo_de=b.ma_bo_de AND l.trang_thai='DA_NOP' GROUP BY c.ma_chu_de ORDER BY luot_lam DESC")
                mapOf("tong" to tong,"theo_bo_de" to theoDe,"theo_chu_de" to theoChuDe)
            }))
        }
    }
}

fun khoiTaoAdminTuBienMoiTruong() {
    if(System.getenv("KHOI_TAO_ADMIN")!="true") return
    val email=System.getenv("ADMIN_EMAIL") ?: throw IllegalStateException("Thieu ADMIN_EMAIL")
    val mk=System.getenv("ADMIN_PASSWORD") ?: throw IllegalStateException("Thieu ADMIN_PASSWORD")
    yeuCau(mk.length>=12,"Mat khau Admin phai tu 12 ky tu")
    CoSoDuLieu.mo().use { cn ->
        if(cn.mot("SELECT 1 FROM tai_khoan WHERE vai_tro='ADMIN'")==null)
            cn.them("INSERT INTO tai_khoan(ten_dang_nhap,email,mat_khau_bam,ho_ten,vai_tro) VALUES (?,?,?,?,'ADMIN')", "admin",email,BaoMat.bamMatKhau(mk),"Quan tri vien")
    }
}
