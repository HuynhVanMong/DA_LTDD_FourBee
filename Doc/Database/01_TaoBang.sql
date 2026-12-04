-- PostgreSQL 14+; database & columns in Vietnamese without diacritics
-- DDL mẫu để nhóm khởi tạo và điều chỉnh, chưa thay thế migration production.
BEGIN;
CREATE TABLE tai_khoan (
 ma_tai_khoan BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ten_dang_nhap VARCHAR(50) NOT NULL UNIQUE,
 email VARCHAR(200) NOT NULL UNIQUE,
 mat_khau_bam VARCHAR(255) NOT NULL,
 ho_ten VARCHAR(120) NOT NULL,
 vai_tro VARCHAR(10) NOT NULL DEFAULT 'USER' CHECK (vai_tro IN ('ADMIN','USER')),
 trang_thai VARCHAR(15) NOT NULL DEFAULT 'HOAT_DONG' CHECK (trang_thai IN ('HOAT_DONG','KHOA')),
 tao_luc TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE chu_de (
 ma_chu_de BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ten_chu_de VARCHAR(120) NOT NULL,
 cap_hoc VARCHAR(10) NOT NULL CHECK (cap_hoc IN ('CAP_1','CAP_2','CAP_3')),
 mo_ta TEXT,
 da_an BOOLEAN NOT NULL DEFAULT FALSE,
 UNIQUE(ten_chu_de,cap_hoc)
);
CREATE TABLE cau_hoi (
 ma_cau_hoi BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_chu_de BIGINT NOT NULL REFERENCES chu_de(ma_chu_de),
 noi_dung TEXT NOT NULL,
 do_kho VARCHAR(12) NOT NULL CHECK (do_kho IN ('DE','TRUNG_BINH','KHO')),
 diem_so INTEGER NOT NULL DEFAULT 10 CHECK (diem_so > 0),
 da_an BOOLEAN NOT NULL DEFAULT FALSE,
 tao_luc TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE phuong_an (
 ma_phuong_an BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_cau_hoi BIGINT NOT NULL REFERENCES cau_hoi(ma_cau_hoi),
 nhan CHAR(1) NOT NULL CHECK (nhan IN ('A','B','C','D')),
 noi_dung TEXT NOT NULL,
 la_dap_an_dung BOOLEAN NOT NULL DEFAULT FALSE,
 UNIQUE(ma_cau_hoi,nhan)
);
-- Khi công bố câu hỏi, server PHẢI kiểm tra chính xác 4 phương án và một đúng.
CREATE UNIQUE INDEX mot_dap_an_dung_moi_cau ON phuong_an(ma_cau_hoi) WHERE la_dap_an_dung;
CREATE TABLE bo_de (
 ma_bo_de BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_chu_de BIGINT NOT NULL REFERENCES chu_de(ma_chu_de),
 ten_bo_de VARCHAR(200) NOT NULL,
 mo_ta TEXT,
 do_kho VARCHAR(12) NOT NULL CHECK (do_kho IN ('DE','TRUNG_BINH','KHO')),
 thoi_gian_giay INTEGER NOT NULL CHECK (thoi_gian_giay BETWEEN 30 AND 14400),
 da_cong_bo BOOLEAN NOT NULL DEFAULT FALSE,
 tao_luc TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE bo_de_cau_hoi (
 ma_bo_de BIGINT NOT NULL REFERENCES bo_de(ma_bo_de),
 ma_cau_hoi BIGINT NOT NULL REFERENCES cau_hoi(ma_cau_hoi),
 thu_tu INTEGER NOT NULL CHECK (thu_tu > 0),
 PRIMARY KEY (ma_bo_de,ma_cau_hoi),
 UNIQUE(ma_bo_de,thu_tu)
);
CREATE TABLE phong_thi (
 ma_phong BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_phong_chu VARCHAR(8) NOT NULL UNIQUE,
 ma_chu_phong BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 ma_bo_de BIGINT NOT NULL REFERENCES bo_de(ma_bo_de),
 loai_thi VARCHAR(12) NOT NULL CHECK (loai_thi IN ('DOI_KHANG','THI_NHOM')),
 so_nguoi_toi_da INTEGER NOT NULL CHECK (so_nguoi_toi_da BETWEEN 2 AND 50),
 trang_thai VARCHAR(12) NOT NULL DEFAULT 'CHO' CHECK (trang_thai IN ('CHO','DANG_THI','KET_THUC','HUY')),
 tao_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 bat_dau_luc TIMESTAMPTZ,
 het_han_luc TIMESTAMPTZ,
 ket_thuc_luc TIMESTAMPTZ,
 da_quyet_toan BOOLEAN NOT NULL DEFAULT FALSE,
 CHECK ((loai_thi <> 'DOI_KHANG') OR so_nguoi_toi_da >= 2)
);
CREATE TABLE thanh_vien_phong (
 ma_phong BIGINT NOT NULL REFERENCES phong_thi(ma_phong),
 ma_tai_khoan BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 san_sang BOOLEAN NOT NULL DEFAULT FALSE,
 tham_gia_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 PRIMARY KEY(ma_phong,ma_tai_khoan)
);
CREATE TABLE loi_moi_thi (
 ma_loi_moi BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_phong BIGINT NOT NULL REFERENCES phong_thi(ma_phong),
 nguoi_moi BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 nguoi_nhan BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 trang_thai VARCHAR(12) NOT NULL DEFAULT 'CHO' CHECK (trang_thai IN ('CHO','DONG_Y','TU_CHOI','HET_HAN')),
 tao_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 het_han_luc TIMESTAMPTZ NOT NULL,
 CHECK(nguoi_moi <> nguoi_nhan),
 UNIQUE(ma_phong,nguoi_nhan)
);
CREATE TABLE bai_lam (
 ma_bai_lam BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_tai_khoan BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 ma_bo_de BIGINT NOT NULL REFERENCES bo_de(ma_bo_de),
 ma_phong BIGINT REFERENCES phong_thi(ma_phong),
 bat_dau_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 het_han_luc TIMESTAMPTZ NOT NULL,
 nop_luc TIMESTAMPTZ,
 thoi_gian_hoan_thanh_ms BIGINT,
 thu_tu_nop BIGINT,
 trang_thai VARCHAR(12) NOT NULL DEFAULT 'DANG_LAM' CHECK (trang_thai IN ('DANG_LAM','DA_NOP')),
 so_cau_dung INTEGER NOT NULL DEFAULT 0 CHECK (so_cau_dung >= 0),
 diem_bai INTEGER NOT NULL DEFAULT 0 CHECK (diem_bai >= 0),
 so_quyen_5050_da_dung INTEGER NOT NULL DEFAULT 0 CHECK (so_quyen_5050_da_dung BETWEEN 0 AND 2),
 UNIQUE(ma_phong,ma_tai_khoan),
 UNIQUE(ma_phong,thu_tu_nop)
);
CREATE TABLE chi_tiet_bai_lam (
 ma_bai_lam BIGINT NOT NULL REFERENCES bai_lam(ma_bai_lam),
 ma_cau_hoi BIGINT NOT NULL REFERENCES cau_hoi(ma_cau_hoi),
 ma_phuong_an BIGINT REFERENCES phuong_an(ma_phuong_an),
 tra_loi_luc TIMESTAMPTZ,
 la_dung BOOLEAN,
 PRIMARY KEY(ma_bai_lam,ma_cau_hoi)
);
CREATE TABLE danh_gia (
 ma_danh_gia BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_tai_khoan BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 ma_bo_de BIGINT NOT NULL REFERENCES bo_de(ma_bo_de),
 so_sao INTEGER NOT NULL CHECK(so_sao BETWEEN 1 AND 5),
 binh_luan TEXT,
 tao_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 UNIQUE(ma_tai_khoan,ma_bo_de)
);
-- diem_tich_luy >=0, một ví riêng cho mỗi tháng (không chuyển sang tháng sau).
CREATE TABLE so_du_thang (
 ma_tai_khoan BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 nam INTEGER NOT NULL CHECK (nam BETWEEN 2020 AND 2200),
 thang INTEGER NOT NULL CHECK(thang BETWEEN 1 AND 12),
 diem_tich_luy INTEGER NOT NULL DEFAULT 0 CHECK(diem_tich_luy >= 0),
 so_tran_thang INTEGER NOT NULL DEFAULT 0 CHECK(so_tran_thang >=0),
 cap_nhat_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 PRIMARY KEY(ma_tai_khoan,nam,thang)
);
CREATE TABLE bien_dong_diem (
 ma_bien_dong BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 ma_phong BIGINT NOT NULL REFERENCES phong_thi(ma_phong),
 ma_tai_khoan BIGINT NOT NULL REFERENCES tai_khoan(ma_tai_khoan),
 nam INTEGER NOT NULL,
 thang INTEGER NOT NULL,
 hang_thi INTEGER NOT NULL CHECK (hang_thi >=1),
 so_cau_dung INTEGER NOT NULL,
 thoi_gian_hoan_thanh_ms BIGINT NOT NULL,
 bien_dong_du_kien INTEGER NOT NULL,
 bien_dong_thuc_te INTEGER NOT NULL,
 so_du_sau INTEGER NOT NULL CHECK(so_du_sau>=0),
 ghi_luc TIMESTAMPTZ NOT NULL DEFAULT now(),
 UNIQUE(ma_phong,ma_tai_khoan)
);
CREATE INDEX idx_bo_de_chu_de ON bo_de(ma_chu_de);
CREATE INDEX idx_bai_lam_nguoi ON bai_lam(ma_tai_khoan,nop_luc DESC);
CREATE INDEX idx_phong_trang_thai ON phong_thi(trang_thai);
CREATE INDEX idx_loi_moi_nguoi_nhan ON loi_moi_thi(nguoi_nhan,trang_thai);
CREATE INDEX idx_bien_dong_thang ON bien_dong_diem(nam,thang);
COMMIT;

-- ĐỒNG THỜI: bắt đầu phòng, gia nhập và quyết toán điểm phải dùng giao dịch
-- SELECT ... FOR UPDATE trên `phong_thi`/`so_du_thang`, không SELECT rồi cập nhật rời.
-- Không có bảng ban_be, khong co bang nhat_ky_upload hay giao dien nhat ky Admin.
