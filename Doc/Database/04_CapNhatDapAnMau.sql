-- Tùy chọn: biến bộ dữ liệu UI thử thành bộ câu hỏi toán đúng nghĩa.
-- Chạy sau 02_DuLieuMau.sql. Có thể chạy lại (UPDATE không tạo trùng).
WITH dap_an(cau_hoi,nhan,noi_dung,la_dung) AS (VALUES
 ('2 + 3 = ?','A','5',true),('2 + 3 = ?','B','4',false),('2 + 3 = ?','C','6',false),('2 + 3 = ?','D','7',false),
 ('5 x 4 = ?','A','20',true),('5 x 4 = ?','B','25',false),('5 x 4 = ?','C','16',false),('5 x 4 = ?','D','10',false),
 ('12 - 7 = ?','A','5',true),('12 - 7 = ?','B','6',false),('12 - 7 = ?','C','4',false),('12 - 7 = ?','D','7',false),
 ('9 : 3 = ?','A','3',true),('9 : 3 = ?','B','6',false),('9 : 3 = ?','C','2',false),('9 : 3 = ?','D','4',false),
 ('7 + 6 = ?','A','13',true),('7 + 6 = ?','B','14',false),('7 + 6 = ?','C','12',false),('7 + 6 = ?','D','15',false),
 ('11 - 4 = ?','A','7',true),('11 - 4 = ?','B','5',false),('11 - 4 = ?','C','8',false),('11 - 4 = ?','D','6',false),
 ('6 x 3 = ?','A','18',true),('6 x 3 = ?','B','12',false),('6 x 3 = ?','C','9',false),('6 x 3 = ?','D','15',false),
 ('16 : 4 = ?','A','4',true),('16 : 4 = ?','B','2',false),('16 : 4 = ?','C','3',false),('16 : 4 = ?','D','8',false),
 ('9 + 8 = ?','A','17',true),('9 + 8 = ?','B','16',false),('9 + 8 = ?','C','18',false),('9 + 8 = ?','D','19',false),
 ('7 x 2 = ?','A','14',true),('7 x 2 = ?','B','12',false),('7 x 2 = ?','C','16',false),('7 x 2 = ?','D','9',false),
 ('5 + 9 = ?','A','14',true),('5 + 9 = ?','B','15',false),('5 + 9 = ?','C','13',false),('5 + 9 = ?','D','12',false)
)
UPDATE phuong_an p SET noi_dung=d.noi_dung,la_dap_an_dung=d.la_dung
FROM cau_hoi c,dap_an d WHERE p.ma_cau_hoi=c.ma_cau_hoi AND c.noi_dung=d.cau_hoi AND p.nhan=d.nhan;
