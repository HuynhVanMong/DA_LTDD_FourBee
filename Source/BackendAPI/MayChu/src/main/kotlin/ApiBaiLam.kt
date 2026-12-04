package vn.nhom

import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import kotlinx.serialization.json.*
import java.sql.Connection
import java.time.Instant
import kotlin.random.Random
fun Connection.chamBai(ma:Long) {
    // Thu tu khoa co dinh: phong_thi -> bai_lam, tranh deadlock khi nhieu nguoi cung nop.
    val ph=mot("SELECT ma_phong FROM bai_lam WHERE ma_bai_lam=?",ma) ?: throw LoiNghiepVu(404,"Khong tim thay bai lam")
    if(ph["ma_phong"]!=null)
        mot("SELECT ma_phong FROM phong_thi WHERE ma_phong=? FOR UPDATE",ph.so("ma_phong"))
    val b=mot("SELECT * FROM bai_lam WHERE ma_bai_lam=? FOR UPDATE",ma) ?: throw LoiNghiepVu(404,"Khong tim thay bai lam")
    if(b.chuoi("trang_thai")=="DA_NOP") return
    chay("""UPDATE chi_tiet_bai_lam ct SET la_dung=(pa.la_dap_an_dung)
        FROM phuong_an pa WHERE ct.ma_bai_lam=? AND ct.ma_phuong_an=pa.ma_phuong_an""".trimIndent(),ma)
    val k=mot("""SELECT coalesce(sum(CASE WHEN ct.la_dung THEN 1 ELSE 0 END),0) so_dung,
       coalesce(sum(CASE WHEN ct.la_dung THEN ch.diem_so ELSE 0 END),0) diem
       FROM chi_tiet_bai_lam ct JOIN cau_hoi ch ON ch.ma_cau_hoi=ct.ma_cau_hoi WHERE ct.ma_bai_lam=?""".trimIndent(),ma)!!
    val order=if(b["ma_phong"]!=null) {
        val p=mot("SELECT ma_phong FROM phong_thi WHERE ma_phong=? FOR UPDATE",b.so("ma_phong"))
        yeuCau(p!=null,"Khong tim thay phong")
        mot("SELECT coalesce(max(thu_tu_nop),0)+1 stt FROM bai_lam WHERE ma_phong=?",b.so("ma_phong"))!!.so("stt")
    } else null
    chay("""UPDATE bai_lam SET trang_thai='DA_NOP',nop_luc=LEAST(now(),het_han_luc),
      thoi_gian_hoan_thanh_ms=(extract(epoch from (LEAST(now(),het_han_luc)-bat_dau_luc))*1000)::bigint,
      so_cau_dung=?,diem_bai=?,thu_tu_nop=? WHERE ma_bai_lam=?""".trimIndent(),k.so("so_dung"),k.so("diem"),order,ma)
}

fun Connection.kiemTraHetHan(ma:Long) {
    val b=mot("SELECT trang_thai,het_han_luc<=now() AS het FROM bai_lam WHERE ma_bai_lam=?",ma) ?: return
    if(b.chuoi("trang_thai")=="DANG_LAM" && b["het"]==true) chamBai(ma)
}

fun Connection.cauHoiBaiLam(ma:Long):List<Map<String,Any?>> =
    ds("""SELECT c.ma_cau_hoi,c.noi_dung,c.do_kho,c.diem_so,bc.thu_tu FROM bai_lam l
        JOIN bo_de_cau_hoi bc ON bc.ma_bo_de=l.ma_bo_de JOIN cau_hoi c ON c.ma_cau_hoi=bc.ma_cau_hoi
        WHERE l.ma_bai_lam=? ORDER BY bc.thu_tu""".trimIndent(),ma).map { c ->
        c+mapOf("phuong_an" to ds("SELECT ma_phuong_an,nhan,noi_dung FROM phuong_an WHERE ma_cau_hoi=? ORDER BY nhan",c.so("ma_cau_hoi")))
    }


fun Route.apiBaiLam() {
    route("/bai-lam") {
        post("/bat-dau") {
            val tk=call.taiKhoan();val b=call.receive<JsonObject>();val de=b.long("ma_bo_de");val phong=b.long("ma_phong")
            val id=CoSoDuLieu.ghi { cn ->
                val bd=cn.mot("SELECT ma_bo_de,thoi_gian_giay FROM bo_de WHERE ma_bo_de=? AND da_cong_bo",de)
                    ?: throw LoiNghiepVu(404,"Bo de khong ton tai hoac chua cong bo")
                yeuCau(cn.mot("SELECT 1 FROM bo_de_cau_hoi WHERE ma_bo_de=? LIMIT 1",de)!=null,"Bo de chua co cau hoi")
                if(phong>0) {
                    val p=cn.mot("SELECT * FROM phong_thi WHERE ma_phong=?",phong) ?: throw LoiNghiepVu("Khong tim thay phong")
                    yeuCau(p.chuoi("trang_thai")=="DANG_THI" && p.so("ma_bo_de")==de,"Phong chua bat dau")
                    yeuCau(cn.mot("SELECT 1 FROM thanh_vien_phong WHERE ma_phong=? AND ma_tai_khoan=?",phong,tk.so("ma_tai_khoan"))!=null,"Khong thuoc phong")
                    val r=cn.mot("SELECT ma_bai_lam FROM bai_lam WHERE ma_phong=? AND ma_tai_khoan=?",phong,tk.so("ma_tai_khoan"))
                    yeuCau(r!=null,"Server chua cap bai lam phong")
                    r!!.so("ma_bai_lam")
                } else {
                    cn.them("INSERT INTO bai_lam(ma_tai_khoan,ma_bo_de,het_han_luc) VALUES (?,?,now()+(? * interval '1 second'))",tk.so("ma_tai_khoan"),de,bd.so("thoi_gian_giay"))
                }
            }
            val payload=CoSoDuLieu.doc { cn ->
                val l=cn.mot("SELECT ma_bai_lam,ma_bo_de,ma_phong,bat_dau_luc,het_han_luc,trang_thai FROM bai_lam WHERE ma_bai_lam=?",id)!!
                l+mapOf("cau_hoi" to cn.cauHoiBaiLam(id),"thoi_gian_may_chu" to Instant.now().toString())
            }
            call.respond(phanHoi("du_lieu" to payload))
        }
        get("/dang-lam") {
            val tk=call.taiKhoan()
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn ->
                cn.ds("SELECT ma_bai_lam,ma_bo_de,ma_phong,bat_dau_luc,het_han_luc FROM bai_lam WHERE ma_tai_khoan=? AND trang_thai='DANG_LAM' AND het_han_luc>now() ORDER BY ma_bai_lam DESC",tk.so("ma_tai_khoan"))
            }))
        }
        get("/{ma}/cau-hoi") {
            val tk=call.taiKhoan();val id=call.parameters["ma"]!!.toLong()
            val payload=CoSoDuLieu.ghi {cn ->
                val l=layBaiDungChu(cn,id,tk.so("ma_tai_khoan"));cn.kiemTraHetHan(id)
                val lan=cn.mot("SELECT trang_thai FROM bai_lam WHERE ma_bai_lam=?",id)!!
                yeuCau(lan.chuoi("trang_thai")=="DANG_LAM","Bai da ket thuc")
                mapOf("cau_hoi" to cn.cauHoiBaiLam(id),"lua_chon" to cn.ds("SELECT ma_cau_hoi,ma_phuong_an FROM chi_tiet_bai_lam WHERE ma_bai_lam=?",id),"het_han_luc" to l.chuoi("het_han_luc"),"thoi_gian_may_chu" to Instant.now().toString())
            }
            call.respond(phanHoi("du_lieu" to payload))
        }
        put("/{ma}/cau-hoi/{maCauHoi}") {
            val tk=call.taiKhoan();val id=call.parameters["ma"]!!.toLong();val cau=call.parameters["maCauHoi"]!!.toLong()
            val phuongAn=call.receive<JsonObject>().long("ma_phuong_an")
            CoSoDuLieu.ghi {cn ->
                val l=layBaiDungChu(cn,id,tk.so("ma_tai_khoan"),true)
                yeuCau(l.chuoi("trang_thai")=="DANG_LAM" && cn.mot("SELECT het_han_luc>now() con FROM bai_lam WHERE ma_bai_lam=?",id)?.get("con")==true,"Bai da het han")
                yeuCau(cn.mot("SELECT 1 FROM bo_de_cau_hoi WHERE ma_bo_de=? AND ma_cau_hoi=?",l.so("ma_bo_de"),cau)!=null,"Cau hoi khong thuoc bo de")
                yeuCau(cn.mot("SELECT 1 FROM phuong_an WHERE ma_cau_hoi=? AND ma_phuong_an=?",cau,phuongAn)!=null,"Phuong an khong hop le")
                cn.chay("""INSERT INTO chi_tiet_bai_lam(ma_bai_lam,ma_cau_hoi,ma_phuong_an,tra_loi_luc)
                VALUES (?,?,?,now()) ON CONFLICT (ma_bai_lam,ma_cau_hoi)
                DO UPDATE SET ma_phuong_an=excluded.ma_phuong_an,tra_loi_luc=excluded.tra_loi_luc""".trimIndent(),id,cau,phuongAn)
            }
            call.respond(phanHoi("thanh_cong" to true))
        }
        post("/{ma}/nop") {
            val tk=call.taiKhoan();val id=call.parameters["ma"]!!.toLong()
            CoSoDuLieu.ghi {cn->
                val p=layBaiDungChu(cn,id,tk.so("ma_tai_khoan"))
                if(p.chuoi("trang_thai")=="DANG_LAM") cn.chamBai(id)
                if(p["ma_phong"]!=null) cn.thuQuyetToan(p.so("ma_phong"))
            }
            call.respond(phanHoi("thanh_cong" to true,"ma_bai_lam" to id))
        }
        get("/{ma}/ket-qua") {
            val tk=call.taiKhoan();val id=call.parameters["ma"]!!.toLong()
            val kq=CoSoDuLieu.ghi { cn ->
                layBaiDungChu(cn,id,tk.so("ma_tai_khoan"))
                cn.kiemTraHetHan(id)
                val b=cn.mot("""SELECT l.ma_bai_lam,l.ma_bo_de,l.ma_phong,l.trang_thai,l.so_cau_dung,l.diem_bai,
                  l.bat_dau_luc,l.nop_luc,l.thoi_gian_hoan_thanh_ms,b.ten_bo_de,
                  (SELECT count(*) FROM bo_de_cau_hoi WHERE ma_bo_de=l.ma_bo_de) tong_so_cau,
                  (SELECT count(*) FROM chi_tiet_bai_lam WHERE ma_bai_lam=l.ma_bai_lam) so_cau_da_tra_loi
                  FROM bai_lam l JOIN bo_de b ON b.ma_bo_de=l.ma_bo_de WHERE l.ma_bai_lam=?""".trimIndent(),id)!!
                val chiTiet=if(b.chuoi("trang_thai")=="DA_NOP") cn.ds("""SELECT c.ma_cau_hoi,c.noi_dung,ct.ma_phuong_an,ct.la_dung,
                   (SELECT pa.ma_phuong_an FROM phuong_an pa WHERE pa.ma_cau_hoi=c.ma_cau_hoi AND pa.la_dap_an_dung) ma_dap_an_dung
                   FROM bo_de_cau_hoi bc JOIN cau_hoi c ON c.ma_cau_hoi=bc.ma_cau_hoi
                   JOIN bai_lam l ON l.ma_bo_de=bc.ma_bo_de
                   LEFT JOIN chi_tiet_bai_lam ct ON ct.ma_bai_lam=l.ma_bai_lam AND ct.ma_cau_hoi=c.ma_cau_hoi
                   WHERE l.ma_bai_lam=? ORDER BY bc.thu_tu""".trimIndent(),id).map {row ->row+mapOf("phuong_an" to cn.ds("SELECT ma_phuong_an,nhan,noi_dung FROM phuong_an WHERE ma_cau_hoi=? ORDER BY nhan",row.so("ma_cau_hoi")))} else emptyList()
                b+mapOf("chi_tiet" to chiTiet,"so_cau_sai" to (b.so("so_cau_da_tra_loi")-b.so("so_cau_dung")),"so_cau_chua_lam" to (b.so("tong_so_cau")-b.so("so_cau_da_tra_loi")))
            }
            call.respond(phanHoi("du_lieu" to kq))
        }
        get("/lich-su") {
            val tk=call.taiKhoan();val chu=call.request.queryParameters["ma_chu_de"]?.toLongOrNull() ?: 0
            call.respond(phanHoi("du_lieu" to CoSoDuLieu.doc {cn->cn.ds("""SELECT l.ma_bai_lam,l.ma_bo_de,l.ma_phong,b.ten_bo_de,b.ma_chu_de,
            l.so_cau_dung,l.diem_bai,l.bat_dau_luc,l.nop_luc,l.thoi_gian_hoan_thanh_ms,
            (SELECT count(*) FROM bo_de_cau_hoi WHERE ma_bo_de=l.ma_bo_de) tong_so_cau
            FROM bai_lam l JOIN bo_de b ON b.ma_bo_de=l.ma_bo_de
            WHERE l.ma_tai_khoan=? AND l.trang_thai='DA_NOP' AND (?=0 OR b.ma_chu_de=?) ORDER BY l.nop_luc DESC LIMIT 300""".trimIndent(),tk.so("ma_tai_khoan"),chu,chu)}))
        }
        post("/{ma}/tro-giup-5050") {
            val tk=call.taiKhoan();val id=call.parameters["ma"]!!.toLong();val req=call.receive<JsonObject>();val cau=req.long("ma_cau_hoi")
            val response=CoSoDuLieu.ghi {cn ->
                val b=layBaiDungChu(cn,id,tk.so("ma_tai_khoan"),true)
                yeuCau(b["ma_phong"]==null,"50/50 chi dung khi luyen tap")
                yeuCau(b.chuoi("trang_thai")=="DANG_LAM" && cn.mot("SELECT het_han_luc>now() con FROM bai_lam WHERE ma_bai_lam=?",id)?.get("con")==true,"Da het gio")
                val old=cn.mot("SELECT * FROM tro_giup_5050 WHERE ma_bai_lam=? AND ma_cau_hoi=?",id,cau)
                if(old!=null) return@ghi mapOf("ma_phuong_an_an" to listOf(old.so("ma_phuong_an_an_1"),old.so("ma_phuong_an_an_2")),"so_quyen_con" to 0)
                val soCau=cn.mot("SELECT count(*) tong FROM bo_de_cau_hoi WHERE ma_bo_de=?",b.so("ma_bo_de"))!!.so("tong").toInt()
                val daLam=cn.mot("SELECT count(*) tong FROM chi_tiet_bai_lam WHERE ma_bai_lam=?",id)!!.so("tong").toInt()
                val them=duocCapThem5050(soCau,daLam)
                val toiDa=1+if(them) 1 else 0
                yeuCau(b.so("so_quyen_5050_da_dung")<toiDa,"Het quyen tro giup")
                yeuCau(cn.mot("SELECT 1 FROM bo_de_cau_hoi WHERE ma_bo_de=? AND ma_cau_hoi=?",b.so("ma_bo_de"),cau)!=null,"Cau hoi khong thuoc bo de")
                val sai=cn.ds("SELECT ma_phuong_an FROM phuong_an WHERE ma_cau_hoi=? AND NOT la_dap_an_dung ORDER BY ma_phuong_an LIMIT 2",cau)
                yeuCau(sai.size==2,"Khong du dap an sai")
                cn.chay("INSERT INTO tro_giup_5050(ma_bai_lam,ma_cau_hoi,ma_phuong_an_an_1,ma_phuong_an_an_2) VALUES (?,?,?,?)",id,cau,sai[0].so("ma_phuong_an"),sai[1].so("ma_phuong_an"))
                cn.chay("UPDATE bai_lam SET so_quyen_5050_da_dung=so_quyen_5050_da_dung+1 WHERE ma_bai_lam=?",id)
                mapOf("ma_phuong_an_an" to sai.map {it.so("ma_phuong_an")},"so_quyen_con" to (toiDa-b.so("so_quyen_5050_da_dung")-1))
            }
            call.respond(phanHoi("du_lieu" to response))
        }
    }
}

fun layBaiDungChu(cn:Connection,ma:Long,chu:Long,khoa:Boolean=false):Map<String,Any?> {
    val sql="SELECT * FROM bai_lam WHERE ma_bai_lam=? AND ma_tai_khoan=?"+if(khoa) " FOR UPDATE" else ""
    return cn.mot(sql,ma,chu) ?: throw LoiNghiepVu(404,"Khong tim thay bai lam cua ban")
}
