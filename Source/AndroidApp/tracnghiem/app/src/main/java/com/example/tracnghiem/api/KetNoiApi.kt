package vn.nhom.tracnghiem.api

import android.util.Log
import com.google.gson.JsonParseException
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException
import java.io.IOException
import java.util.concurrent.TimeUnit
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

// Khi chay Emulator: 10.0.2.2. Dien thoai that: doi thanh IP cua may chu.
object CauHinhApi {
    const val DIA_CHI_MAY_CHU = "http://192.168.0.0:8080/"
}

object PhienDangNhap {
    var token: String = ""
    var vaiTro: String = ""
    var maTaiKhoan: Long = 0L
    var hoTen: String = ""
    var email: String = ""
    fun dangXuat() {
        token = ""; vaiTro = ""; maTaiKhoan = 0; hoTen = ""; email = ""
    }
}

fun JsonObject.xau(key: String): String = get(key)?.takeIf { !it.isJsonNull }?.asString ?: ""
fun JsonObject.so(key: String): Int = get(key)?.takeIf { !it.isJsonNull }?.asInt ?: 0
fun JsonObject.soLon(key: String): Long = get(key)?.takeIf { !it.isJsonNull }?.asLong ?: 0
fun JsonObject.dung(key: String): Boolean = get(key)?.takeIf { !it.isJsonNull }?.asBoolean ?: false
fun JsonObject.con(key: String): JsonObject =
    get(key)?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()

fun JsonObject.mang(key: String): List<JsonObject> =
    get(key)?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { if (it.isJsonObject) it.asJsonObject else null }
        ?: emptyList()

fun JsonObject.mangSo(key: String): List<Int> =
    get(key)?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull {
        try {
            it.asInt
        } catch (_: Exception) {
            null
        }
    } ?: emptyList()

// Phan loai loi dung nghia, tranh nham loi JSON thanh loi mang.
fun loiApi(e: Throwable): String {
    // KHONG log mat khau, request body hoac JWT.
    Log.e("TRAC_NGHIEM_API", "Loi ${e.javaClass.simpleName}: ${e.message}", e)

    if (e is HttpException) {
        val status = e.code()
        val thongBao = try {
            val noiDung = e.response()?.errorBody()?.string().orEmpty()
            val json = com.google.gson.JsonParser.parseString(noiDung)
            if (json.isJsonObject) json.asJsonObject.get("loi")?.asString else null
        } catch (_: Exception) {
            null
        }
        if (!thongBao.isNullOrBlank()) return thongBao
        return when (status) {
            400 -> "Du lieu gui len khong hop le (400)"
            401 -> "Email hoặc mật khẩu sai, hoac phien dang nhap da het han (401)"
            403 -> "Ban khong co quyen truy cap (403)"
            404 -> "Khong tim thay API (404)"
            409 -> "Du lieu da ton tai (409)"
            else -> "May chu tra loi HTTP $status"
        }
    }

    return when (e) {
        is ConnectException -> "Khong the ket noi Ktor: ${e.message}"
        is SocketTimeoutException -> "Ket noi Ktor qua thoi gian: ${e.message}"
        is UnknownHostException -> "Khong tim thay dia chi may chu: ${e.message}"
        is UnknownServiceException -> "HTTP co the bi chan: ${e.message}"
        is JsonParseException -> "Loi phan tich JSON: ${e.message}"
        is IllegalStateException -> "Loi doc du lieu API: ${e.message}"
        is IOException -> "Loi duong truyen: ${e.message}"
        else -> "Loi ${e.javaClass.simpleName}: ${e.message ?: "Khong ro nguyen nhan"}"
    }
}

@JvmSuppressWildcards
interface DichVuApi {
    @GET("kiem-tra")
    suspend fun kiemTraMayChu(): JsonObject
    @POST("tai-khoan/dang-nhap")
    suspend fun dangNhap(@Body body: Map<String, String>): JsonObject
    @POST("tai-khoan/dang-ky")
    suspend fun dangKy(@Body body: Map<String, String>): JsonObject
    @GET("tai-khoan/toi")
    suspend fun thongTin(): JsonObject
    @PUT("tai-khoan/toi")
    suspend fun suaThongTin(@Body body: Map<String, String>): JsonObject
    @PUT("tai-khoan/doi-mat-khau")
    suspend fun doiMatKhau(@Body body: Map<String, String>): JsonObject
    @GET("tai-khoan/tim-kiem")
    suspend fun timTaiKhoan(@Query("q") q: String): JsonObject
    @GET("quan-tri/tai-khoan")
    suspend fun danhSachNguoiDung(): JsonObject
    @PUT("quan-tri/tai-khoan/{ma}/trang-thai")
    suspend fun khoaTaiKhoan(@Path("ma") ma: Long, @Body body: Map<String, String>): JsonObject
    @GET("quan-tri/thong-ke")
    suspend fun thongKe(): JsonObject

    @GET("chu-de")
    suspend fun chuDe(): JsonObject
    @GET("quan-tri/chu-de")
    suspend fun chuDeAdmin(): JsonObject
    @POST("quan-tri/chu-de")
    suspend fun themChuDe(@Body b: Map<String, Any?>): JsonObject
    @PUT("quan-tri/chu-de/{ma}")
    suspend fun suaChuDe(@Path("ma") ma: Int, @Body b: Map<String, Any?>): JsonObject
    @DELETE("quan-tri/chu-de/{ma}")
    suspend fun anChuDe(@Path("ma") ma: Int): JsonObject

    @GET("quan-tri/cau-hoi")
    suspend fun cauHoiAdmin(): JsonObject
    @POST("quan-tri/cau-hoi")
    suspend fun themCauHoi(@Body b: Map<String, Any?>): JsonObject
    @PUT("quan-tri/cau-hoi/{ma}")
    suspend fun suaCauHoi(@Path("ma") ma: Int, @Body b: Map<String, Any?>): JsonObject
    @DELETE("quan-tri/cau-hoi/{ma}")
    suspend fun anCauHoi(@Path("ma") ma: Int): JsonObject

    @GET("bo-de")
    suspend fun boDe(
        @Query("tim") tim: String = "",
        @Query("cap_hoc") cap: String = "",
        @Query("do_kho") kho: String = "",
        @Query("ma_chu_de") chu: Long = 0
    ): JsonObject

    @GET("bo-de/{ma}")
    suspend fun chiTietBoDe(@Path("ma") ma: Int): JsonObject
    @GET("quan-tri/bo-de")
    suspend fun boDeAdmin(): JsonObject
    @GET("quan-tri/bo-de/{ma}")
    suspend fun chiTietBoDeAdmin(@Path("ma") ma: Int): JsonObject
    @POST("quan-tri/bo-de")
    suspend fun themBoDe(@Body b: Map<String, Any?>): JsonObject
    @PUT("quan-tri/bo-de/{ma}")
    suspend fun suaBoDe(@Path("ma") ma: Int, @Body b: Map<String, Any?>): JsonObject
    @DELETE("quan-tri/bo-de/{ma}")
    suspend fun anBoDe(@Path("ma") ma: Int): JsonObject
    @GET("bo-de/{ma}/danh-gia")
    suspend fun danhGia(@Path("ma") ma: Int): JsonObject
    @PUT("bo-de/{ma}/danh-gia")
    suspend fun guiDanhGia(@Path("ma") ma: Int, @Body b: Map<String, Any?>): JsonObject

    @POST("bai-lam/bat-dau")
    suspend fun batDauBai(@Body b: Map<String, Any?>): JsonObject
    @GET("bai-lam/{ma}/cau-hoi")
    suspend fun cauHoiBaiLam(@Path("ma") ma: Long): JsonObject
    @PUT("bai-lam/{ma}/cau-hoi/{cau}")
    suspend fun chonDapAn(
        @Path("ma") ma: Long,
        @Path("cau") cau: Long,
        @Body b: Map<String, Long>
    ): JsonObject

    @POST("bai-lam/{ma}/nop")
    suspend fun nopBai(@Path("ma") ma: Long): JsonObject
    @GET("bai-lam/{ma}/ket-qua")
    suspend fun ketQua(@Path("ma") ma: Long): JsonObject
    @GET("bai-lam/lich-su")
    suspend fun lichSu(@Query("ma_chu_de") chu: Long = 0): JsonObject
    @POST("bai-lam/{ma}/tro-giup-5050")
    suspend fun troGiup(@Path("ma") ma: Long, @Body b: Map<String, Long>): JsonObject

    @POST("phong-thi/tao")
    suspend fun taoPhong(@Body b: Map<String, Any?>): JsonObject
    @POST("phong-thi/vao")
    suspend fun vaoPhong(@Body b: Map<String, String>): JsonObject
    @GET("phong-thi/cua-toi")
    suspend fun phongCuaToi(): JsonObject
    @GET("phong-thi/{ma}")
    suspend fun phong(@Path("ma") ma: Long): JsonObject
    @POST("phong-thi/{ma}/san-sang")
    suspend fun sanSang(@Path("ma") ma: Long, @Body b: Map<String, Boolean>): JsonObject
    @POST("phong-thi/{ma}/bat-dau")
    suspend fun batDauPhong(@Path("ma") ma: Long): JsonObject
    @GET("phong-thi/{ma}/xep-hang")
    suspend fun xepHangPhong(@Path("ma") ma: Long): JsonObject
    @POST("loi-moi-thi")
    suspend fun moiThi(@Body b: Map<String, Any?>): JsonObject
    @GET("loi-moi-thi")
    suspend fun loiMoi(): JsonObject
    @POST("loi-moi-thi/{ma}/tra-loi")
    suspend fun traLoiLoiMoi(@Path("ma") ma: Long, @Body b: Map<String, Boolean>): JsonObject
    @GET("xep-hang/thang")
    suspend fun xepHangThang(@Query("nam") nam: Int, @Query("thang") thang: Int): JsonObject
}

object KetNoiApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(Interceptor { chain ->
            val requestGoc = chain.request()
            val builder = requestGoc.newBuilder()
            // Khong gui JWT den API cong khai.
            val duongDan = requestGoc.url.encodedPath
            if (PhienDangNhap.token.isNotBlank() &&
                duongDan != "/tai-khoan/dang-nhap" &&
                duongDan != "/tai-khoan/dang-ky" &&
                duongDan != "/kiem-tra"
            ) {
                builder.header("Authorization", "Bearer ${PhienDangNhap.token}")
            }
            // Chi ghi duong dan / ma HTTP, khong ghi body hoac token.
            Log.d("TRAC_NGHIEM_API", "Dang goi ${requestGoc.method} $duongDan")
            val response = chain.proceed(builder.build())
            Log.d("TRAC_NGHIEM_API", "Phan hoi $duongDan: HTTP ${response.code}")
            response
        })
        .build()
    val dichVu: DichVuApi = Retrofit.Builder()
        .baseUrl(CauHinhApi.DIA_CHI_MAY_CHU)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(DichVuApi::class.java)
}
