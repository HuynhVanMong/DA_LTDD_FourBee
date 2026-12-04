-- Chạy SAU 01_TaoBang.sql trên database thử nghiệm sạch. Không lưu mật khẩu thật dưới dạng văn bản.
BEGIN;
INSERT INTO chu_de(ten_chu_de,cap_hoc,mo_ta) VALUES
 ('Toan co ban','CAP_1','Cau hoi toan lop 4-5'),
 ('Khoa hoc tu nhien','CAP_2','Kien thuc lop 6-9'),
 ('Lich su Viet Nam','CAP_3','Cau hoi THPT');
INSERT INTO cau_hoi(ma_chu_de,noi_dung,do_kho,diem_so) VALUES
 (1,'2 + 3 = ?', 'DE',10),
 (1,'5 x 4 = ?', 'DE',10),
 (1,'12 - 7 = ?', 'DE',10),
 (1,'9 : 3 = ?', 'DE',10),
 (1,'7 + 6 = ?', 'DE',10),
 (1,'11 - 4 = ?', 'DE',10),
 (1,'6 x 3 = ?', 'DE',10),
 (1,'16 : 4 = ?', 'DE',10),
 (1,'9 + 8 = ?', 'DE',10),
 (1,'7 x 2 = ?', 'DE',10),
 (1,'5 + 9 = ?', 'DE',10);
-- Tạo đủ 4 phương án A/B/C/D và 1 đáp án đúng (mẫu cho mục đích UI, không phải câu hỏi chấm chuẩn).
INSERT INTO phuong_an(ma_cau_hoi,nhan,noi_dung,la_dap_an_dung)
SELECT c.ma_cau_hoi, pa.nhan, pa.noi_dung, pa.nhan='A'
FROM cau_hoi c CROSS JOIN (VALUES ('A','Phuong an dung'),('B','Phuong an sai 1'),('C','Phuong an sai 2'),('D','Phuong an sai 3')) pa(nhan,noi_dung);
INSERT INTO bo_de(ma_chu_de,ten_bo_de,mo_ta,do_kho,thoi_gian_giay,da_cong_bo) VALUES
 (1,'De mau 5 cau','Test moc 50/50', 'DE',300,TRUE),
 (1,'De mau 10 cau','Test dung 10 cau', 'DE',600,TRUE),
 (1,'De mau 11 cau','Test qua 10 cau', 'DE',660,TRUE);
INSERT INTO bo_de_cau_hoi(ma_bo_de,ma_cau_hoi,thu_tu)
SELECT b.ma_bo_de, c.ma_cau_hoi, c.ma_cau_hoi::int
FROM bo_de b JOIN cau_hoi c ON c.ma_chu_de=b.ma_chu_de
WHERE (b.ma_bo_de=1 AND c.ma_cau_hoi<=5) OR (b.ma_bo_de=2 AND c.ma_cau_hoi<=10) OR (b.ma_bo_de=3 AND c.ma_cau_hoi<=11);
COMMIT;
-- Demo UI: thay các văn bản phuong_an mẫu bằng nội dung chính xác trước khi trình GV.
