package vn.nhom

import io.ktor.server.application.*
import io.ktor.http.*
import kotlinx.serialization.json.*
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Instant
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object BaoMat {
    private val biMat:ByteArray by lazy {
        val v=System.getenv("JWT_SECRET") ?: throw IllegalStateException("Can JWT_SECRET")
        require(v.toByteArray().size>=32) { "JWT_SECRET phai co it nhat 32 bytes" }
        v.toByteArray(Charsets.UTF_8)
    }
    private val ngauNhien=SecureRandom()
    private fun bam(matKhau:String,muoi:ByteArray):ByteArray {
        val spec=PBEKeySpec(matKhau.toCharArray(),muoi,210000,256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
    fun bamMatKhau(matKhau:String):String {
        require(matKhau.length>=8) { "Mat khau can toi thieu 8 ky tu" }
        val salt=ByteArray(16);ngauNhien.nextBytes(salt)
        return "pbkdf2:210000:${Base64.getEncoder().encodeToString(salt)}:${Base64.getEncoder().encodeToString(bam(matKhau,salt))}"
    }
    fun kiemTra(matKhau:String,luu:String):Boolean {
        val p=luu.split(':')
        if(p.size!=4 || p[0]!="pbkdf2") return false
        return try {
            MessageDigest.isEqual(Base64.getDecoder().decode(p[3]),bam(matKhau,Base64.getDecoder().decode(p[2])))
        } catch (_: Exception) { false }
    }
    private fun maHoa(b:ByteArray)=Base64.getUrlEncoder().withoutPadding().encodeToString(b)
    private fun ky(input:String):String {
        val mac=Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(biMat,"HmacSHA256"))
        return maHoa(mac.doFinal(input.toByteArray(Charsets.UTF_8)))
    }
    fun taoToken(id:Long):String {
        val header=maHoa("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".toByteArray())
        val data=phanHoi("sub" to id.toString(),"exp" to (Instant.now().epochSecond+12*3600),"iat" to Instant.now().epochSecond)
        val payload=maHoa(data.toString().toByteArray())
        return "$header.$payload.${ky("$header.$payload")}" 
    }
    fun kiemTraToken(token:String):Long? {
        return try {
            val p=token.split('.')
            if(p.size!=3) return null
            val sig=ky(p[0]+"."+p[1])
            if(!MessageDigest.isEqual(sig.toByteArray(),p[2].toByteArray())) return null
            val data=Json.parseToJsonElement(String(Base64.getUrlDecoder().decode(p[1]))).jsonObject
            if(data.long("exp")<Instant.now().epochSecond) return null
            data.text("sub").toLongOrNull()
        }catch(_:Exception){null}
    }
}

suspend fun ApplicationCall.taiKhoan():Map<String,Any?> {
    val auth=request.headers[HttpHeaders.Authorization] ?: throw LoiNghiepVu(401,"Can dang nhap")
    val id=BaoMat.kiemTraToken(auth.removePrefix("Bearer ")) ?: throw LoiNghiepVu(401,"Phien dang nhap het han")
    val tk=CoSoDuLieu.doc { it.mot("SELECT ma_tai_khoan,ten_dang_nhap,email,ho_ten,vai_tro,trang_thai FROM tai_khoan WHERE ma_tai_khoan=?",id) }
        ?: throw LoiNghiepVu(401,"Tai khoan khong ton tai")
    if(tk.chuoi("trang_thai")!="HOAT_DONG") throw LoiNghiepVu(403,"Tai khoan bi khoa")
    return tk
}
suspend fun ApplicationCall.admin():Map<String,Any?> {
    val tk=taiKhoan()
    if(tk.chuoi("vai_tro")!="ADMIN") throw LoiNghiepVu(403,"Chi ADMIN duoc truy cap")
    return tk
}
