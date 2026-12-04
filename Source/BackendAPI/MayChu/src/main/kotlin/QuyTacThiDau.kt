package vn.nhom

// Xep hang theo so cau dung giam dan, thoi gian hoan thanh tang dan.
// Neu doi khang hai nguoi bang ca hai chi so => hoa, ca hai 0 diem.
fun tinhBienDongDiem(soNguoi:Int,hang:Int,hoaDoiKhang:Boolean=false):Int {
    require(soNguoi in 2..50 && hang in 1..soNguoi)
    return when {
        soNguoi==2 && hoaDoiKhang -> 0
        soNguoi==2 -> if(hang==1) 10 else -5
        soNguoi==3 -> when(hang){1->15;3->-15;else->0}
        hang==1 -> 20
        hang==2 -> 10
        hang==3 -> 5
        hang==soNguoi -> -15
        else -> 0
    }
}
fun duocCapThem5050(tongSoCau:Int,soCauDaTraLoi:Int):Boolean {
    if(tongSoCau<=1 || tongSoCau==10 || soCauDaTraLoi>=tongSoCau) return false
    val moc=if(tongSoCau in 2..9) (tongSoCau+1)/2 else 10
    return soCauDaTraLoi>=moc
}
fun diemSauTran(diemCu:Int,bienDong:Int):Int = (diemCu+bienDong).coerceAtLeast(0)
