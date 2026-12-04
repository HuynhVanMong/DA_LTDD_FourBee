package vn.nhom

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import java.sql.Connection
import java.sql.DriverManager
import java.sql.Statement
import java.time.Instant
import java.time.OffsetDateTime
import java.time.LocalDateTime

object CoSoDuLieu {
    private val url get() = System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5432/trac_nghiem_giao_duc"
    private val nguoiDung get() = System.getenv("DB_USER") ?: "postgres"
    private val matKhau get() = System.getenv("DB_PASSWORD") ?: throw IllegalStateException("Can cai DB_PASSWORD")
    fun mo(): Connection = DriverManager.getConnection(url,nguoiDung,matKhau)
    suspend fun <T> doc(block: (Connection)->T): T = withContext(Dispatchers.IO) { mo().use(block) }
    suspend fun <T> ghi(block: (Connection)->T): T = withContext(Dispatchers.IO) {
        mo().use { cn ->
            cn.autoCommit = false
            try { val v = block(cn); cn.commit(); v }
            catch (e: Exception) { cn.rollback(); throw e }
        }
    }
}

private fun javaToValue(v: Any?): Any? = when(v) {
    is java.sql.Timestamp -> v.toInstant().toString()
    is OffsetDateTime -> v.toInstant().toString()
    is LocalDateTime -> v.toString()
    is java.sql.Date -> v.toString()
    else -> v
}
fun Connection.ds(sql: String, vararg thamSo: Any?): List<Map<String,Any?>> {
    prepareStatement(sql).use { ps ->
        thamSo.forEachIndexed { i, value -> ps.setObject(i+1,value) }
        ps.executeQuery().use { rs ->
            val ketQua=mutableListOf<Map<String,Any?>>()
            val md=rs.metaData
            while(rs.next()) {
                val banGhi=linkedMapOf<String,Any?>()
                for(i in 1..md.columnCount) banGhi[md.getColumnLabel(i)]=javaToValue(rs.getObject(i))
                ketQua+=banGhi
            }
            return ketQua
        }
    }
}
fun Connection.mot(sql:String,vararg thamSo:Any?): Map<String,Any?>? = ds(sql,*thamSo).firstOrNull()
fun Connection.chay(sql:String,vararg thamSo:Any?):Int = prepareStatement(sql).use { ps ->
    thamSo.forEachIndexed { i,v -> ps.setObject(i+1,v) }
    ps.executeUpdate()
}
fun Connection.them(sql:String,vararg thamSo:Any?):Long = prepareStatement(sql,Statement.RETURN_GENERATED_KEYS).use { ps ->
    thamSo.forEachIndexed { i,v -> ps.setObject(i+1,v) }
    ps.executeUpdate()
    ps.generatedKeys.use { rs -> if(!rs.next()) throw LoiNghiepVu("Khong tao duoc ban ghi"); rs.getLong(1) }
}
fun Map<String,Any?>.so(ten:String):Long = (this[ten] as? Number)?.toLong() ?: 0L
fun Map<String,Any?>.chuoi(ten:String):String = this[ten]?.toString() ?: ""

fun json(value:Any?):JsonElement = when(value) {
    null -> JsonNull
    is JsonElement -> value
    is String -> JsonPrimitive(value)
    is Number -> JsonPrimitive(value)
    is Boolean -> JsonPrimitive(value)
    is Map<*,*> -> JsonObject(value.entries.associate { it.key.toString() to json(it.value) })
    is Iterable<*> -> JsonArray(value.map { json(it) })
    is Array<*> -> JsonArray(value.map { json(it) })
    else -> JsonPrimitive(value.toString())
}
fun phanHoi(vararg truong:Pair<String,Any?>):JsonObject= JsonObject(truong.associate { it.first to json(it.second) })
fun JsonObject.text(k:String) = this[k]?.jsonPrimitive?.contentOrNull ?: ""
fun JsonObject.long(k:String) = this[k]?.jsonPrimitive?.longOrNull ?: 0L
fun JsonObject.num(k:String) = this[k]?.jsonPrimitive?.intOrNull ?: 0
fun JsonObject.bool(k:String) = this[k]?.jsonPrimitive?.booleanOrNull ?: false
fun JsonObject.soDanhSach(k:String):List<Long> = (this[k] as? JsonArray)?.mapNotNull { it.jsonPrimitive.longOrNull } ?: emptyList()
class LoiNghiepVu(val maHttp:Int = 400, override val message:String):RuntimeException(message) {
    constructor(message:String):this(400,message)
}
fun yeuCau(dung:Boolean,thongBao:String) { if(!dung) throw LoiNghiepVu(thongBao) }
