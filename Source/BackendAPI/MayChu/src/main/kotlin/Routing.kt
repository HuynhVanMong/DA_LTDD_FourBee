package vn.nhom

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.http.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.*
import io.ktor.server.request.*

fun Application.configureRouting() {
    val logMayChu = environment.log
    install(StatusPages) {
        exception<java.sql.SQLException> { call, e ->
            val status=when(e.sqlState) {"23505" -> 409; "23503","23514","23502" -> 400;else -> 500}
            logMayChu.warn("Loi CSDL: ${e.sqlState}")
            call.respond(HttpStatusCode.fromValue(status),phanHoi("loi" to when(status) {
                409 -> "Du lieu da ton tai"
                400 -> "Du lieu vi pham rang buoc CSDL"
                else -> "Loi CSDL"
            }))
        }
        exception<LoiNghiepVu> { call, e ->
            call.respond(HttpStatusCode.fromValue(e.maHttp),phanHoi("loi" to e.message))
        }
        exception<Throwable> { call, e ->
            logMayChu.error("Loi may chu",e)
            call.respond(HttpStatusCode.InternalServerError,phanHoi("loi" to "Loi may chu"))
        }
    }
    // Tu dong chot cac bai da het gio, ngay ca khi app da dong
    val congViec=CoroutineScope(SupervisorJob()+Dispatchers.IO).launch {
        while(isActive) {
            try { CoSoDuLieu.ghi {cn ->
                val quaHan=cn.ds("SELECT ma_bai_lam FROM bai_lam WHERE trang_thai='DANG_LAM' AND het_han_luc<=now() LIMIT 300")
                for(r in quaHan) cn.chamBai(r.so("ma_bai_lam"))
                val phong=cn.ds("SELECT ma_phong FROM phong_thi WHERE trang_thai='DANG_THI' LIMIT 200")
                for(r in phong) cn.thuQuyetToan(r.so("ma_phong"))
            } }catch(e:Exception) {environment.log.warn("Khong quet duoc bai het gio",e)}
            delay(5000)
        }
    }
    monitor.subscribe(ApplicationStopped) { congViec.cancel() }
    routing {
        get("/") {call.respond(phanHoi("thong_bao" to "May chu trac nghiem da san sang"))}
        get("/kiem-tra") {call.respond(phanHoi("thanh_cong" to true))}
        apiTaiKhoan()
        apiNoiDung()
        apiBaiLam()
        apiPhongThi()
    }
}
