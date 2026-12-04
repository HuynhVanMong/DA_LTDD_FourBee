package vn.nhom

import io.ktor.server.routing.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.http.*
import kotlinx.serialization.json.*
import java.sql.Connection

fun Route.apiNoiDung() {
    get("/chu-de") {
        call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn->cn.ds("SELECT ma_chu_de,ten_chu_de,cap_hoc,coalesce(mo_ta,'') mo_ta FROM chu_de WHERE NOT da_an ORDER BY ma_chu_de") }))
    }
    route("/quan-tri/chu-de") {
        get {call.admin();call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn->cn.ds("SELECT * FROM chu_de ORDER BY ma_chu_de DESC")}))}
        post {
            call.admin();val b=call.receive<JsonObject>()
            yeuCau(b.text("ten_chu_de").trim().isNotEmpty() && b.text("cap_hoc") in listOf("CAP_1","CAP_2","CAP_3"),"Chu de khong hop le")
            val ma=CoSoDuLieu.ghi {cn->cn.them("INSERT INTO chu_de(ten_chu_de,cap_hoc,mo_ta) VALUES (?,?,?)",b.text("ten_chu_de"),b.text("cap_hoc"),b.text("mo_ta"))}
            call.respond(HttpStatusCode.Created,phanHoi("ma_chu_de" to ma))
        }
        put("/{ma}") {
            call.admin();val ma=call.parameters["ma"]!!.toLongOrNull() ?: throw LoiNghiepVu("Ma khong hop le")
            val b=call.receive<JsonObject>()
            yeuCau(b.text("ten_chu_de").isNotBlank() && b.text("cap_hoc") in listOf("CAP_1","CAP_2","CAP_3"),"Du lieu khong hop le")
            val n=CoSoDuLieu.ghi {cn->cn.chay("UPDATE chu_de SET ten_chu_de=?,cap_hoc=?,mo_ta=?,da_an=? WHERE ma_chu_de=?",b.text("ten_chu_de"),b.text("cap_hoc"),b.text("mo_ta"),b.bool("da_an"),ma)}
            yeuCau(n>0,"Khong tim thay chu de")
            call.respond(phanHoi("thanh_cong" to true))
        }
        delete("/{ma}") {
            call.admin();val ma=call.parameters["ma"]!!.toLong()
            CoSoDuLieu.ghi {it.chay("UPDATE chu_de SET da_an=true WHERE ma_chu_de=?",ma)}
            call.respond(phanHoi("thanh_cong" to true))
        }
    }
    route("/quan-tri/cau-hoi") {
        get {
            call.admin()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn->
                cn.ds("SELECT ma_cau_hoi,ma_chu_de,noi_dung,do_kho,diem_so,da_an FROM cau_hoi ORDER BY ma_cau_hoi DESC LIMIT 1000").map {c ->
                    c+mapOf("phuong_an" to cn.ds("SELECT ma_phuong_an,nhan,noi_dung,la_dap_an_dung FROM phuong_an WHERE ma_cau_hoi=? ORDER BY nhan",c.so("ma_cau_hoi")))
                }
            }))
        }
        post {
            call.admin();val b=call.receive<JsonObject>()
            val id=CoSoDuLieu.ghi {cn->taoHoacSuaCauHoi(cn,0,b)}
            call.respond(HttpStatusCode.Created,phanHoi("ma_cau_hoi" to id))
        }
        put("/{ma}") {
            call.admin();val b=call.receive<JsonObject>();val ma=call.parameters["ma"]!!.toLong()
            CoSoDuLieu.ghi {cn->taoHoacSuaCauHoi(cn,ma,b)}
            call.respond(phanHoi("thanh_cong" to true))
        }
        delete("/{ma}") {
            call.admin();val ma=call.parameters["ma"]!!.toLong()
            CoSoDuLieu.ghi {it.chay("UPDATE cau_hoi SET da_an=true WHERE ma_cau_hoi=?",ma)}
            call.respond(phanHoi("thanh_cong" to true))
        }
    }
    route("/quan-tri/bo-de") {
        get("/{ma}") {
            call.admin()
            val ma=call.parameters["ma"]?.toLongOrNull() ?: throw LoiNghiepVu("Ma bo de sai")
            val d=CoSoDuLieu.doc { cn ->
                val b=cn.mot("SELECT * FROM bo_de WHERE ma_bo_de=?",ma) ?: throw LoiNghiepVu(404,"Khong tim thay bo de")
                b+mapOf("danh_sach_ma_cau_hoi" to cn.ds("SELECT ma_cau_hoi FROM bo_de_cau_hoi WHERE ma_bo_de=? ORDER BY thu_tu",ma).map {it.so("ma_cau_hoi")})
            }
            call.respond(phanHoi("du_lieu" to d))
        }
        get {
            call.admin()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn->
                cn.ds("SELECT b.*,count(bc.ma_cau_hoi) so_cau FROM bo_de b LEFT JOIN bo_de_cau_hoi bc ON bc.ma_bo_de=b.ma_bo_de GROUP BY b.ma_bo_de ORDER BY b.ma_bo_de DESC")
            }))
        }
        post {
            call.admin();val b=call.receive<JsonObject>()
            val id=CoSoDuLieu.ghi {cn->taoHoacSuaBoDe(cn,0,b)}
            call.respond(HttpStatusCode.Created,phanHoi("ma_bo_de" to id))
        }
        put("/{ma}") {
            call.admin();val b=call.receive<JsonObject>();val ma=call.parameters["ma"]!!.toLong()
            CoSoDuLieu.ghi {cn->taoHoacSuaBoDe(cn,ma,b)}
            call.respond(phanHoi("thanh_cong" to true))
        }
        delete("/{ma}") {
            call.admin();CoSoDuLieu.ghi {it.chay("UPDATE bo_de SET da_cong_bo=false WHERE ma_bo_de=?",call.parameters["ma"]!!.toLong())}
            call.respond(phanHoi("thanh_cong" to true))
        }
    }
    get("/bo-de") {
        val q=call.request.queryParameters
        val tim=q["tim"]?.trim().orEmpty()
        val cap=q["cap_hoc"]?.trim().orEmpty()
        val kho=q["do_kho"]?.trim().orEmpty()
        val chuDe=q["ma_chu_de"]?.toLongOrNull() ?: 0L
        call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn -> cn.ds("""
            SELECT b.ma_bo_de,b.ma_chu_de,b.ten_bo_de,b.mo_ta,b.do_kho,b.thoi_gian_giay,c.cap_hoc,c.ten_chu_de,
            count(DISTINCT bc.ma_cau_hoi) so_cau,
            count(DISTINCT l.ma_bai_lam) luot_lam,
            coalesce(round(avg(l.diem_bai),2),0) diem_trung_binh
            FROM bo_de b JOIN chu_de c ON c.ma_chu_de=b.ma_chu_de
            LEFT JOIN bo_de_cau_hoi bc ON bc.ma_bo_de=b.ma_bo_de
            LEFT JOIN bai_lam l ON l.ma_bo_de=b.ma_bo_de AND l.trang_thai='DA_NOP'
            WHERE b.da_cong_bo=true AND c.da_an=false AND b.ten_bo_de ILIKE ?
             AND (?='' OR c.cap_hoc=?) AND (?='' OR b.do_kho=?)
             AND (?=0 OR b.ma_chu_de=?)
            GROUP BY b.ma_bo_de,c.ma_chu_de ORDER BY b.tao_luc DESC LIMIT 200
        """.trimIndent(),"%$tim%",cap,cap,kho,kho,chuDe,chuDe) }))
    }
    get("/bo-de/{ma}") {
        val id=call.parameters["ma"]!!.toLong()
        val data=CoSoDuLieu.doc {cn ->
            val b=cn.mot("""
               SELECT b.*,c.ten_chu_de,c.cap_hoc,count(DISTINCT bc.ma_cau_hoi) so_cau,
               count(DISTINCT l.ma_bai_lam) luot_lam,coalesce(round(avg(l.diem_bai),2),0) diem_trung_binh,
               coalesce(max(l.diem_bai),0) diem_cao_nhat,coalesce(min(l.diem_bai),0) diem_thap_nhat
               FROM bo_de b JOIN chu_de c ON c.ma_chu_de=b.ma_chu_de
               LEFT JOIN bo_de_cau_hoi bc ON bc.ma_bo_de=b.ma_bo_de
               LEFT JOIN bai_lam l ON l.ma_bo_de=b.ma_bo_de AND l.trang_thai='DA_NOP'
               WHERE b.ma_bo_de=? AND b.da_cong_bo GROUP BY b.ma_bo_de,c.ma_chu_de
            """.trimIndent(),id) ?: throw LoiNghiepVu(404,"Bo de khong ton tai")
            b+mapOf("danh_sach_ma_cau_hoi" to cn.ds("SELECT ma_cau_hoi FROM bo_de_cau_hoi WHERE ma_bo_de=? ORDER BY thu_tu",id).map {it.so("ma_cau_hoi")})
        }
        call.respond(phanHoi("du_lieu" to data))
    }
    get("/bo-de/{ma}/danh-gia") {
        val id=call.parameters["ma"]!!.toLong()
        call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn->
            cn.ds("SELECT d.ma_danh_gia,d.ma_tai_khoan,t.ho_ten,d.so_sao,d.binh_luan,d.tao_luc FROM danh_gia d JOIN tai_khoan t ON t.ma_tai_khoan=d.ma_tai_khoan WHERE d.ma_bo_de=? ORDER BY d.tao_luc DESC",id)
        }))
    }
    put("/bo-de/{ma}/danh-gia") {
        val tk=call.taiKhoan();val id=call.parameters["ma"]!!.toLong();val b=call.receive<JsonObject>()
        yeuCau(b.num("so_sao") in 1..5 && b.text("binh_luan").length <=2000,"Danh gia khong hop le")
        CoSoDuLieu.ghi {cn ->
            yeuCau(cn.mot("SELECT 1 FROM bai_lam WHERE ma_tai_khoan=? AND ma_bo_de=? AND trang_thai='DA_NOP'",tk.so("ma_tai_khoan"),id)!=null,"Can hoan thanh bo de truoc khi danh gia")
            cn.chay("""INSERT INTO danh_gia(ma_tai_khoan,ma_bo_de,so_sao,binh_luan) VALUES (?,?,?,?)
              ON CONFLICT(ma_tai_khoan,ma_bo_de) DO UPDATE SET so_sao=excluded.so_sao,binh_luan=excluded.binh_luan,tao_luc=now()""".trimIndent(),tk.so("ma_tai_khoan"),id,b.num("so_sao"),b.text("binh_luan"))
        }
        call.respond(phanHoi("thanh_cong" to true))
    }
}

private fun taoHoacSuaCauHoi(cn:Connection,ma:Long,b:JsonObject):Long {
    val chuDe=b.long("ma_chu_de")
    yeuCau(b.text("noi_dung").isNotBlank() && b.text("do_kho") in listOf("DE","TRUNG_BINH","KHO") && b.num("diem_so")>0,"Cau hoi khong hop le")
    yeuCau(cn.mot("SELECT 1 FROM chu_de WHERE ma_chu_de=? AND NOT da_an",chuDe)!=null,"Chu de khong ton tai")
    val ds=(b["phuong_an"] as? JsonArray)?.map {it.jsonObject} ?: emptyList()
    yeuCau(ds.size==4 && ds.map {it.text("nhan")}.toSet()==setOf("A","B","C","D") && ds.count {it.bool("la_dap_an_dung")}==1 && ds.all {it.text("noi_dung").isNotBlank()},"Can dung 4 phuong an A/B/C/D va 1 dap an dung")
    if(ma>0) {
        yeuCau(cn.mot("SELECT 1 FROM chi_tiet_bai_lam WHERE ma_cau_hoi=? LIMIT 1",ma)==null,"Cau hoi da duoc lam, khong the sua noi dung; hay tao cau moi")
        yeuCau(cn.mot("SELECT 1 FROM bo_de_cau_hoi WHERE ma_cau_hoi=? AND ma_bo_de IN (SELECT ma_bo_de FROM bo_de WHERE da_cong_bo) LIMIT 1",ma)==null,"Cau hoi da duoc cong bo, hay tao cau hoi moi")
        yeuCau(cn.chay("UPDATE cau_hoi SET ma_chu_de=?,noi_dung=?,do_kho=?,diem_so=?,da_an=? WHERE ma_cau_hoi=?",chuDe,b.text("noi_dung"),b.text("do_kho"),b.num("diem_so"),b.bool("da_an"),ma)==1,"Khong tim thay cau hoi")
        cn.chay("DELETE FROM phuong_an WHERE ma_cau_hoi=?",ma)
    }
    val id=if(ma>0) ma else cn.them("INSERT INTO cau_hoi(ma_chu_de,noi_dung,do_kho,diem_so) VALUES (?,?,?,?)",chuDe,b.text("noi_dung"),b.text("do_kho"),b.num("diem_so"))
    for(p in ds) cn.chay("INSERT INTO phuong_an(ma_cau_hoi,nhan,noi_dung,la_dap_an_dung) VALUES (?,?,?,?)",id,p.text("nhan"),p.text("noi_dung"),p.bool("la_dap_an_dung"))
    return id
}
private fun taoHoacSuaBoDe(cn:Connection,ma:Long,b:JsonObject):Long {
    val chu=b.long("ma_chu_de");val cau=b.soDanhSach("danh_sach_ma_cau_hoi").distinct()
    yeuCau(b.text("ten_bo_de").isNotBlank() && b.text("do_kho") in listOf("DE","TRUNG_BINH","KHO") && b.num("thoi_gian_giay") in 30..14400,"Bo de khong hop le")
    yeuCau(cau.isNotEmpty() && cau.size==b.soDanhSach("danh_sach_ma_cau_hoi").size,"Bo de phai co cau hoi khong trung")
    val hopLe=cn.ds("SELECT ma_cau_hoi FROM cau_hoi WHERE ma_chu_de=? AND NOT da_an AND ma_cau_hoi IN (${cau.joinToString(",") { "?" }})",chu,*cau.toTypedArray()).size
    yeuCau(hopLe==cau.size,"Cau hoi khong cung chu de hoac da an")
    for(id in cau) {
        val dung=cn.mot("SELECT count(*) so_luong,sum(CASE WHEN la_dap_an_dung THEN 1 ELSE 0 END) so_dung FROM phuong_an WHERE ma_cau_hoi=?",id)!!
        yeuCau(dung.so("so_luong")==4L && dung.so("so_dung")==1L,"Cau hoi $id phai co 4 phuong an va 1 dung")
    }
    if(ma>0) {
        yeuCau(cn.mot("SELECT 1 FROM bai_lam WHERE ma_bo_de=? LIMIT 1",ma)==null,"Bo de da co bai lam, khong the sua cau hoi")
        yeuCau(cn.mot("SELECT 1 FROM phong_thi WHERE ma_bo_de=? LIMIT 1",ma)==null,"Bo de da co phong thi, khong the sua")
        yeuCau(cn.chay("UPDATE bo_de SET ma_chu_de=?,ten_bo_de=?,mo_ta=?,do_kho=?,thoi_gian_giay=?,da_cong_bo=? WHERE ma_bo_de=?",chu,b.text("ten_bo_de"),b.text("mo_ta"),b.text("do_kho"),b.num("thoi_gian_giay"),b.bool("da_cong_bo"),ma)==1,"Khong tim thay bo de")
        cn.chay("DELETE FROM bo_de_cau_hoi WHERE ma_bo_de=?",ma)
    }
    val id=if(ma>0) ma else cn.them("INSERT INTO bo_de(ma_chu_de,ten_bo_de,mo_ta,do_kho,thoi_gian_giay,da_cong_bo) VALUES (?,?,?,?,?,?)",chu,b.text("ten_bo_de"),b.text("mo_ta"),b.text("do_kho"),b.num("thoi_gian_giay"),b.bool("da_cong_bo"))
    cau.forEachIndexed { index,maCau ->cn.chay("INSERT INTO bo_de_cau_hoi(ma_bo_de,ma_cau_hoi,thu_tu) VALUES (?,?,?)",id,maCau,index+1) }
    return id
}
