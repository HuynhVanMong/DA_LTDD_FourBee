-- 05_TaoAdmin.sql
-- Tao tai khoan quan tri cho backend Ktor MayChu (BaoMat.kt).
-- Mat khau luu theo PBKDF2-HMAC-SHA256 / 210000 vong / salt 16 byte / khoa 32 byte.
-- Mat khau dang nhap ban dau xem trong HUONG_DAN_ADMIN.txt di kem.
-- CHI CHAY TRONG DATABASE BAN MUON KTOR SU DUNG.
-- Script khong xoa, khong sua tai khoan cu va khong tao trung ADMIN.

BEGIN;

DO $tao_admin$
BEGIN
    IF EXISTS (SELECT 1 FROM public.tai_khoan WHERE vai_tro = 'ADMIN') THEN
        RAISE NOTICE 'Da ton tai tai khoan ADMIN. Script KHONG ghi de mat khau/quyen.';
    ELSIF EXISTS (
        SELECT 1 FROM public.tai_khoan
        WHERE ten_dang_nhap = 'admin' OR email = 'admin@local.test'
    ) THEN
        RAISE EXCEPTION 'Ten dang nhap admin hoac email admin@local.test da duoc su dung. Khong thay doi tai khoan cu.';
    ELSE
        INSERT INTO public.tai_khoan
            (ten_dang_nhap, email, mat_khau_bam, ho_ten, vai_tro, trang_thai)
        VALUES
            ('admin', 'admin@local.test', 'pbkdf2:210000:em+GIT7XLvXj8KL7DdoyUw==:EDL8D2dFst52ZKSXCg36VuiP9d0GOmNGbLzsISeSGk8=', 'Quan tri vien', 'ADMIN', 'HOAT_DONG');
        RAISE NOTICE 'Da tao tai khoan admin co quyen ADMIN.';
    END IF;
END;
$tao_admin$;

COMMIT;

-- Xem thong tin tai khoan (khong truy xuat hash mat khau).
SELECT ma_tai_khoan, ten_dang_nhap, email, ho_ten, vai_tro, trang_thai
FROM public.tai_khoan
WHERE vai_tro = 'ADMIN'
ORDER BY ma_tai_khoan;
