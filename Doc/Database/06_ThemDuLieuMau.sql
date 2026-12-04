-- File 05 - DU LIEU TRAC NGHIEM THUC TE (UTF-8)
-- Phu hop DDL CSDL/01_TaoBang.sql va backend MayChu; PostgreSQL 14+.
-- CHAY SAU 01_TaoBang.sql va 02_DuLieuMau.sql (03/04 co the da chay).
-- Goi bo sung: 12 bo de x 10 cau = 120 cau moi, moi cau 4 phuong an, 1 dap an dung.
-- Ket hop 3 bo de Toan 5/10/11 cau cu -> toi thieu 5 danh muc va 15 bo de.
-- Khong xoa bang, khong xoa lich su, khong tao USER/ADMIN, co the chay lai.
-- Noi dung duoc bien soan cho do an; nen kiem tra lan cuoi theo hoc lieu mon hoc.
-- De tranh chen vao DB sai, chon dung DB truoc khi chay: SELECT current_database();
-- Tat ca cau lenh nam trong mot giao dich: neu loi se ROLLBACK toan bo.

BEGIN;

-- Bao ve: yeu cau du 3 bo de Toan mau ban dau.
DO $guard$
DECLARE math_id BIGINT;
BEGIN
  IF to_regclass('public.chu_de') IS NULL OR
     to_regclass('public.bo_de') IS NULL OR
     to_regclass('public.cau_hoi') IS NULL OR
     to_regclass('public.phuong_an') IS NULL OR
     to_regclass('public.bo_de_cau_hoi') IS NULL THEN
    RAISE EXCEPTION 'Chua co bang. Hay chay 01_TaoBang.sql truoc.';
  END IF;
  SELECT ma_chu_de INTO math_id FROM chu_de
    WHERE ten_chu_de='Toan co ban' AND cap_hoc='CAP_1';
  IF math_id IS NULL OR (
    SELECT count(*) FROM bo_de
    WHERE ma_chu_de=math_id AND ten_bo_de IN
      ('De mau 5 cau','De mau 10 cau','De mau 11 cau')
  ) < 3 THEN
    RAISE EXCEPTION 'Chua co du 3 bo de Toan mau. Hay chay 02_DuLieuMau.sql tren DB dung, roi chay lai 05.';
  END IF;
END $guard$;

-- Doi cac lua chon text DEMO cu thanh dap an co nghia. KHONG thay doi ID va co dung/sai cu:
-- 02_DuLieuMau.sql da gan A la dung, ban 04_CapNhatDapAnMau.sql cung su dung A.
-- Chi cap nhat phuong an co noi_dung gia lap; khong ghi de phuong an neu da sua thu cong.
WITH dap_an(noi_dung_cau,nhan,noi_dung_dung) AS (
  VALUES
        ('2 + 3 = ?', 'A', '5'),
        ('2 + 3 = ?', 'B', '4'),
        ('2 + 3 = ?', 'C', '6'),
        ('2 + 3 = ?', 'D', '7'),
        ('5 x 4 = ?', 'A', '20'),
        ('5 x 4 = ?', 'B', '25'),
        ('5 x 4 = ?', 'C', '16'),
        ('5 x 4 = ?', 'D', '10'),
        ('12 - 7 = ?', 'A', '5'),
        ('12 - 7 = ?', 'B', '6'),
        ('12 - 7 = ?', 'C', '4'),
        ('12 - 7 = ?', 'D', '7'),
        ('9 : 3 = ?', 'A', '3'),
        ('9 : 3 = ?', 'B', '6'),
        ('9 : 3 = ?', 'C', '2'),
        ('9 : 3 = ?', 'D', '4'),
        ('7 + 6 = ?', 'A', '13'),
        ('7 + 6 = ?', 'B', '14'),
        ('7 + 6 = ?', 'C', '12'),
        ('7 + 6 = ?', 'D', '15'),
        ('11 - 4 = ?', 'A', '7'),
        ('11 - 4 = ?', 'B', '5'),
        ('11 - 4 = ?', 'C', '8'),
        ('11 - 4 = ?', 'D', '6'),
        ('6 x 3 = ?', 'A', '18'),
        ('6 x 3 = ?', 'B', '12'),
        ('6 x 3 = ?', 'C', '9'),
        ('6 x 3 = ?', 'D', '15'),
        ('16 : 4 = ?', 'A', '4'),
        ('16 : 4 = ?', 'B', '2'),
        ('16 : 4 = ?', 'C', '3'),
        ('16 : 4 = ?', 'D', '8'),
        ('9 + 8 = ?', 'A', '17'),
        ('9 + 8 = ?', 'B', '16'),
        ('9 + 8 = ?', 'C', '18'),
        ('9 + 8 = ?', 'D', '19'),
        ('7 x 2 = ?', 'A', '14'),
        ('7 x 2 = ?', 'B', '12'),
        ('7 x 2 = ?', 'C', '16'),
        ('7 x 2 = ?', 'D', '9'),
        ('5 + 9 = ?', 'A', '14'),
        ('5 + 9 = ?', 'B', '15'),
        ('5 + 9 = ?', 'C', '13'),
        ('5 + 9 = ?', 'D', '12')
)
UPDATE phuong_an p
SET noi_dung = d.noi_dung_dung
FROM cau_hoi c
JOIN chu_de cd ON cd.ma_chu_de=c.ma_chu_de
JOIN dap_an d ON d.noi_dung_cau=c.noi_dung
WHERE p.ma_cau_hoi=c.ma_cau_hoi AND p.nhan=d.nhan
  AND cd.ten_chu_de='Toan co ban' AND cd.cap_hoc='CAP_1'
  AND p.noi_dung IN ('Phuong an dung', 'Phuong an sai 1', 'Phuong an sai 2', 'Phuong an sai 3');

-- Doi voi 120 cau moi, mo ta tu JSON thanh cau hoi va lua chon trong 1 giao dich.
DO $data$
DECLARE
  du_lieu JSONB := $json$
[
  {
    "ten_chu_de": "Khoa hoc tu nhien",
    "cap_hoc": "CAP_2",
    "mo_ta": "Câu hỏi KHTN nền tảng lớp 6–9",
    "ten_bo_de": "KHTN 01 - Vat ly quanh ta",
    "do_kho": "DE",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Đơn vị đo lực trong hệ SI là gì?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Niutơn (N)",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Kilôgam (kg)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Mét (m)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Giây (s)",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Dụng cụ thường dùng để đo nhiệt độ là gì?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Lực kế",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nhiệt kế",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Thước dây",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Cân đồng hồ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trong môi trường trong suốt và đồng tính, ánh sáng truyền theo đường nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đường tròn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Đường gấp khúc bất kỳ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Đường thẳng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Đường xoắn ốc",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Âm thanh không thể truyền qua môi trường nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Không khí",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nước",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Chất rắn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Chân không",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Vật liệu nào sau đây dẫn điện tốt?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đồng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Cao su",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Nhựa khô",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Thủy tinh",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đơn vị của cường độ dòng điện là gì?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Vôn (V)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Ampe (A)",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Ôm (Ω)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Oát (W)",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đại lượng nào được tính bằng quãng đường chia cho thời gian?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Khối lượng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Lực",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Tốc độ",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Nhiệt độ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Gương phẳng tạo ra loại ảnh nào của vật thật?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Ảnh thật hứng được trên màn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Ảnh luôn lớn gấp đôi vật",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Ảnh luôn nhỏ hơn vật",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Ảnh ảo",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Lực ma sát trượt thường có chiều như thế nào so với chiều trượt tương đối?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Ngược chiều trượt tương đối",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Cùng chiều trượt tương đối",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Luôn hướng thẳng đứng lên",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Luôn hướng về tâm Trái Đất",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Năng lượng nào của một vật tăng khi tốc độ của vật tăng (khối lượng không đổi)?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Thế năng hấp dẫn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Động năng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Nhiệt lượng tỏa ra",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Điện năng tiêu thụ",
            "la_dap_an_dung": false
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Khoa hoc tu nhien",
    "cap_hoc": "CAP_2",
    "mo_ta": "Câu hỏi KHTN nền tảng lớp 6–9",
    "ten_bo_de": "KHTN 02 - Hoa hoc co ban",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Công thức hóa học của nước là gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "CO₂",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "O₂",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "H₂O",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "NaCl",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Khí nào cần thiết cho sự hô hấp tế bào ở phần lớn sinh vật?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Nitơ (N₂)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Cacbon đioxit (CO₂)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Hiđro (H₂)",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Oxi (O₂)",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Kí hiệu hóa học của nguyên tố sắt là gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Fe",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Cu",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Ag",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Au",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "NaCl là công thức hóa học của chất nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Natri hiđroxit",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Natri clorua (muối ăn)",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Axit clohiđric",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Canxi cacbonat",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trong điều kiện thông thường, dung dịch có pH nhỏ hơn 7 có tính gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Bazơ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Trung tính",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Axit",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Luôn không màu",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Quỳ tím chuyển sang màu gì khi nhúng vào dung dịch axit?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Xanh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Vàng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Đen",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Đỏ",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Quỳ tím chuyển sang màu gì khi nhúng vào dung dịch bazơ thông thường?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Xanh",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Đỏ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Tím nhạt do không đổi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Trắng",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Công thức hóa học của khí cacbon đioxit là gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "CO",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "CO₂",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "CaO",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "CH₄",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Định luật bảo toàn khối lượng phát biểu điều gì trong phản ứng hóa học kín?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Khối lượng sản phẩm luôn lớn hơn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Mỗi nguyên tố tăng gấp đôi khối lượng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Tổng khối lượng chất tham gia bằng tổng khối lượng sản phẩm",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Khối lượng chất tham gia bằng 0",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trong bảng tuần hoàn, nguyên tố nào có kí hiệu O?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Vàng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Osmium",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Thiếc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Oxi",
            "la_dap_an_dung": true
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Khoa hoc tu nhien",
    "cap_hoc": "CAP_2",
    "mo_ta": "Câu hỏi KHTN nền tảng lớp 6–9",
    "ten_bo_de": "KHTN 03 - Sinh hoc va moi truong",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Bộ phận nào của cây chủ yếu hấp thụ nước và muối khoáng từ đất?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Rễ",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Hoa",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Quả",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Hạt",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trong quang hợp, cây xanh sử dụng nguồn năng lượng nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Âm thanh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Ánh sáng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Nhiệt từ ma sát",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Điện từ ổ cắm",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Khí nào thường được giải phóng trong quá trình quang hợp của cây xanh?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Nitơ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Hiđro",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Oxi",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Metan",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Cơ quan nào bơm máu đi khắp cơ thể người?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Phổi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Dạ dày",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Gan",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Tim",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Ở người, cơ quan nào chủ yếu thực hiện trao đổi khí với môi trường?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Phổi",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Thận",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Ruột non",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Xương",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đơn vị cấu tạo cơ bản của phần lớn cơ thể sống là gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Mô",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Tế bào",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Cơ quan",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Hệ cơ quan",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chất nào mang phần lớn thông tin di truyền trong tế bào sinh vật?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Tinh bột",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nước",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "ADN (DNA)",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Chất béo",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trong chuỗi thức ăn, cây xanh thường đóng vai trò gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Sinh vật tiêu thụ bậc cao",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Sinh vật ăn thịt đầu bảng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Vật không sống",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Sinh vật sản xuất",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Nhóm sinh vật nào góp phần phân hủy xác sinh vật trong hệ sinh thái?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Vi khuẩn và nấm",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Chim ăn hạt",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Cá ăn cỏ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Động vật ăn thịt",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Sắc tố nào giúp lá cây hấp thụ ánh sáng phục vụ quang hợp?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Huyết sắc tố",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Diệp lục",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Melanin",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Keratin",
            "la_dap_an_dung": false
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Lich su Viet Nam",
    "cap_hoc": "CAP_3",
    "mo_ta": "Kiến thức lịch sử Việt Nam từ thời dựng nước đến hiện đại",
    "ten_bo_de": "LSVN 01 - Dung nuoc va Bac thuoc",
    "do_kho": "DE",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Theo truyền thuyết lịch sử, các vua Hùng gắn với nhà nước cổ nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đại Việt",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Đại Cồ Việt",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Văn Lang",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Đại Nam",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai là người đứng đầu nhà nước Âu Lạc theo sử sách?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Ngô Quyền",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Đinh Bộ Lĩnh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Lê Lợi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "An Dương Vương",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Thành Cổ Loa gắn liền với nhà nước cổ nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Âu Lạc",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Đại Cồ Việt",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Đại Nam",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Việt Nam Dân chủ Cộng hòa",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Cuộc khởi nghĩa Hai Bà Trưng bùng nổ vào năm nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Năm 248",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Năm 40",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Năm 542",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Năm 938",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Cuộc khởi nghĩa của Bà Triệu diễn ra vào năm nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Năm 40",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Năm 542",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Năm 248",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Năm 1010",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai lãnh đạo cuộc khởi nghĩa chống nhà Lương năm 542?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Trần Hưng Đạo",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nguyễn Trãi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Quang Trung",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Lý Bí",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Tên quốc hiệu do Lý Bí đặt khi lập nước năm 544 là gì?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Vạn Xuân",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Đại Việt",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Âu Lạc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Đại Nam",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai lãnh đạo chiến thắng Bạch Đằng năm 938?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Lê Lợi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Ngô Quyền",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Đinh Bộ Lĩnh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Lý Thường Kiệt",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chiến thắng năm 938 của Ngô Quyền diễn ra trên sông nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Hồng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Mã",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Bạch Đằng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Lam",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chiến thắng Bạch Đằng năm 938 có ý nghĩa nổi bật nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Khởi đầu cuộc kháng chiến chống Pháp",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Thành lập nhà Nguyễn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Mở đầu phong trào Đông Du",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Mở ra thời kỳ độc lập tự chủ lâu dài",
            "la_dap_an_dung": true
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Lich su Viet Nam",
    "cap_hoc": "CAP_3",
    "mo_ta": "Kiến thức lịch sử Việt Nam từ thời dựng nước đến hiện đại",
    "ten_bo_de": "LSVN 02 - Thoi ky phong kien",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Ai thống nhất đất nước, lập ra nhà Đinh năm 968?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đinh Bộ Lĩnh",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Lê Hoàn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Lý Công Uẩn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Trần Cảnh",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Quốc hiệu dưới thời nhà Đinh là gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Văn Lang",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Đại Cồ Việt",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Vạn Xuân",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Đại Nam",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai là vị vua đầu tiên của nhà Tiền Lê?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Lê Lợi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Lê Thánh Tông",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Lê Hoàn",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Lý Thái Tổ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Năm 1010, Lý Công Uẩn dời đô từ Hoa Lư đến đâu?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Phú Xuân",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Tây Đô",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Gia Định",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Thăng Long",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Ai là danh tướng nổi bật trong cuộc kháng chiến chống Tống thời Lý?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Lý Thường Kiệt",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Ngô Quyền",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Trần Quốc Toản",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Nguyễn Huệ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Tác phẩm \"Hịch tướng sĩ\" gắn với nhân vật lịch sử nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Nguyễn Trãi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Trần Quốc Tuấn",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Lý Công Uẩn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Phan Bội Châu",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Triều đại nào ba lần đánh bại các cuộc xâm lược Nguyên - Mông trong thế kỷ XIII?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Nhà Đinh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nhà Hồ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Nhà Trần",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Nhà Nguyễn",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai là người lãnh đạo cuộc khởi nghĩa Lam Sơn?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Trần Cảnh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Đinh Bộ Lĩnh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Lý Bí",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Lê Lợi",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Chiến thắng Ngọc Hồi - Đống Đa năm 1789 gắn với vị hoàng đế nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Quang Trung",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Gia Long",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Lê Thánh Tông",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Tự Đức",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai lên ngôi hoàng đế năm 1802, mở đầu triều Nguyễn?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Minh Mạng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Gia Long",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Thiệu Trị",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Tự Đức",
            "la_dap_an_dung": false
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Lich su Viet Nam",
    "cap_hoc": "CAP_3",
    "mo_ta": "Kiến thức lịch sử Việt Nam từ thời dựng nước đến hiện đại",
    "ten_bo_de": "LSVN 03 - Lich su hien dai",
    "do_kho": "KHO",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Liên quân Pháp - Tây Ban Nha tấn công Đà Nẵng, mở đầu cuộc xâm lược Việt Nam vào năm nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "1789",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "1885",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "1858",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "1911",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Phong trào Cần Vương bùng nổ vào năm nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "1858",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "1905",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "1930",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "1885",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Phong trào Đông Du đầu thế kỷ XX gắn với ai?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Phan Bội Châu",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Phan Châu Trinh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Nguyễn Trãi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Trần Quốc Tuấn",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Nguyễn Tất Thành ra đi tìm đường cứu nước vào năm nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "1905",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "1911",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "1925",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "1945",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đảng Cộng sản Việt Nam được thành lập vào năm nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "1920",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "1941",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "1930",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "1954",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Mặt trận Việt Minh được thành lập vào năm nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "1930",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "1945",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "1954",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "1941",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Tổng khởi nghĩa giành chính quyền trên cả nước diễn ra vào tháng nào năm 1945?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Tháng 8",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Tháng 1",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Tháng 5",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Tháng 12",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ai đọc Tuyên ngôn Độc lập tại Quảng trường Ba Đình ngày 2/9/1945?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Võ Nguyên Giáp",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Hồ Chí Minh",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Phạm Văn Đồng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Trường Chinh",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chiến thắng Điện Biên Phủ diễn ra vào năm nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "1945",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "1968",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "1954",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "1975",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ngày 30/4/1975 gắn với sự kiện nào?",
        "do_kho": "KHO",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Thành lập Mặt trận Việt Minh",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Chiến thắng Điện Biên Phủ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Ký Hiệp định Giơ-ne-vơ năm 1954",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Kết thúc Chiến dịch Hồ Chí Minh",
            "la_dap_an_dung": true
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Dia ly Viet Nam",
    "cap_hoc": "CAP_3",
    "mo_ta": "Kiến thức địa lý tự nhiên, dân cư và kinh tế Việt Nam",
    "ten_bo_de": "DLVN 01 - Vi tri va lanh tho",
    "do_kho": "DE",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Việt Nam nằm ở khu vực nào của châu Á?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đông Nam Á",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Tây Á",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Trung Á",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Bắc Á",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Thủ đô của Việt Nam là thành phố nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đà Nẵng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Hà Nội",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Huế",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Cần Thơ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Phía đông đất liền Việt Nam tiếp giáp vùng biển nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Biển Đen",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Biển Đỏ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Biển Đông",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Biển Caspi",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Quốc gia nào có đường biên giới trên đất liền với Việt Nam?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Thái Lan",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Malaysia",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Singapore",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Lào",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Việt Nam nằm hoàn toàn ở bán cầu nào theo vĩ độ?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Bắc bán cầu",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Nam bán cầu",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Cả hai bán cầu",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Không thuộc bán cầu nào",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Hướng kéo dài chủ yếu của lãnh thổ đất liền Việt Nam là gì?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đông - Tây",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Bắc - Nam",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Đông Bắc - Tây Nam",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Tây Bắc - Đông Nam theo mọi đoạn",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đảo Phú Quốc nằm trong vùng biển nào?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Vịnh Bắc Bộ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Biển Đỏ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Vịnh Thái Lan",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Biển Adriatic",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trong ba nước sau, quốc gia nào KHÔNG có biên giới đất liền với Việt Nam?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Lào",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Campuchia",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Trung Quốc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Thái Lan",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Việt Nam nằm về phía nào của đường Xích đạo?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Phía bắc",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Phía nam",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Nằm đúng trên đường Xích đạo",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Phía tây",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đặc điểm nào đúng về đường bờ biển Việt Nam?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Chỉ nằm ở miền núi phía bắc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Kéo dài dọc phần lớn phía đông lãnh thổ",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Không tiếp giáp Biển Đông",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Chỉ dài vài chục kilômét",
            "la_dap_an_dung": false
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Dia ly Viet Nam",
    "cap_hoc": "CAP_3",
    "mo_ta": "Kiến thức địa lý tự nhiên, dân cư và kinh tế Việt Nam",
    "ten_bo_de": "DLVN 02 - Dia hinh va khi hau",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Dạng địa hình nào chiếm phần lớn diện tích lãnh thổ đất liền Việt Nam?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đồng bằng thấp",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Sa mạc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Đồi núi",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Băng hà",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đồng bằng sông Hồng nằm chủ yếu ở khu vực nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Tây Nguyên",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nam Bộ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Duyên hải Nam Trung Bộ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Miền Bắc",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Đồng bằng sông Cửu Long nằm chủ yếu ở khu vực nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Nam Bộ",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Đông Bắc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Tây Bắc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Bắc Trung Bộ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Khí hậu Việt Nam nhìn chung mang tính chất gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Hàn đới khô",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Nhiệt đới ẩm gió mùa",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Ôn đới lục địa khô",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Hoang mạc quanh năm",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Vào mùa đông, gió mùa Đông Bắc ảnh hưởng rõ nhất đến miền nào của Việt Nam?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Tây Nam Bộ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Tây Nguyên phía nam",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Miền Bắc",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Vùng xích đạo",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Khi lên cao ở vùng núi, nhiệt độ không khí thường thay đổi như thế nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Tăng không giới hạn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Không thay đổi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Luôn đạt 40°C",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Giảm dần",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Loại đất nào phổ biến ở các đồng bằng châu thổ Việt Nam?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đất phù sa",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Đất băng vĩnh cửu",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Đất sa mạc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Đất núi lửa ở mọi nơi",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Địa hình karst thường hình thành chủ yếu trên loại đá nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đá granit nguyên khối",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Đá vôi",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Than đá",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Đá bazan mới phun trào",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Hiện tượng thời tiết nào thường gắn với các cơn bão nhiệt đới?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Tuyết rơi liên tục ở mọi nơi",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Không có mây",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Gió mạnh và mưa lớn",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Hạn hán ngay tại tâm bão",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Đặc trưng nào đúng về hệ thống sông ngòi Việt Nam?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Không có sông lớn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Chỉ có sông ngầm",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Tất cả sông đều chảy về phía bắc",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Có mạng lưới sông ngòi tương đối dày",
            "la_dap_an_dung": true
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Dia ly Viet Nam",
    "cap_hoc": "CAP_3",
    "mo_ta": "Kiến thức địa lý tự nhiên, dân cư và kinh tế Việt Nam",
    "ten_bo_de": "DLVN 03 - Kinh te va moi truong",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Cây lương thực chủ yếu được trồng trên các đồng bằng nước ta là gì?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Lúa nước",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Cây xương rồng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Cây ô liu",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Cây thông",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Vùng nào nổi bật với hoạt động trồng cà phê ở Việt Nam?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Đồng bằng sông Hồng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Tây Nguyên",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Đảo Cát Bà",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Vùng ven biển Bắc Bộ",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Loại cây công nghiệp nào thường gắn với vùng trung du và miền núi phía Bắc?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Cọ dầu vùng xích đạo",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Ca cao biển",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Chè",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Dừa nước",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Trồng và bảo vệ rừng đầu nguồn giúp hạn chế hiện tượng nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Nhật thực",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Thủy triều lên xuống",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Động đất do mảng kiến tạo",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Xói mòn đất",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Nguồn nào sau đây là năng lượng tái tạo?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Năng lượng gió",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Than đá",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Dầu mỏ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Khí tự nhiên",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Hoạt động nào giúp giảm rác thải nhựa khi du lịch?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Vứt chai nhựa xuống suối",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Dùng bình nước cá nhân có thể tái sử dụng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Đốt rác tại khu rừng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Dùng nhiều đồ nhựa một lần",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Ngành kinh tế nào trực tiếp khai thác hoặc nuôi trồng các loài cá, tôm?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Luyện kim",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Cơ khí chế tạo",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Thủy sản",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "Dệt may",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Hệ thống cảng biển có vai trò nổi bật nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Trồng cây lương thực",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Phát điện bằng thủy triều ở mọi cảng",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Thay thế hoàn toàn giao thông đường bộ",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Phục vụ vận tải hàng hóa bằng đường biển",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Xâm nhập mặn ở Đồng bằng sông Cửu Long thường nghiêm trọng hơn vào mùa nào?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Mùa khô",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "Mùa đông có tuyết",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "Mùa lá rụng ôn đới",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Mùa không có thủy triều",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Biện pháp nào góp phần sử dụng nước tiết kiệm trong sản xuất nông nghiệp?",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Xả nước liên tục bất kể thời tiết",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Tưới tiêu hợp lý theo nhu cầu cây trồng",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Bỏ mọi hệ thống kênh mương",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Không kiểm tra thất thoát nước",
            "la_dap_an_dung": false
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Tieng Anh co ban",
    "cap_hoc": "CAP_2",
    "mo_ta": "Từ vựng, ngữ pháp và giao tiếp tiếng Anh cơ bản",
    "ten_bo_de": "TA 01 - Tu vung thong dung",
    "do_kho": "DE",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"quyển sách\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "chair",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "window",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "book",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "river",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"thư viện\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "hospital",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "market",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "airport",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "library",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"bác sĩ\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "doctor",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "teacher",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "farmer",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "driver",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"thứ Hai\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Friday",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Monday",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Sunday",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "Tuesday",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"đói\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "thirsty",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "sleepy",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "hungry",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "happy",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"mùa đông\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "summer",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "spring",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "autumn",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "winter",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"bữa sáng\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "breakfast",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "lunch",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "dinner",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "snack",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"bảo tàng\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "stadium",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "museum",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "cinema",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "supermarket",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"hàng xóm\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "stranger",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "cousin",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "neighbor",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "customer",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Từ tiếng Anh nào có nghĩa là \"xe đạp\"?",
        "do_kho": "DE",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "airplane",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "train",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "ship",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "bicycle",
            "la_dap_an_dung": true
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Tieng Anh co ban",
    "cap_hoc": "CAP_2",
    "mo_ta": "Từ vựng, ngữ pháp và giao tiếp tiếng Anh cơ bản",
    "ten_bo_de": "TA 02 - Ngu phap co ban",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Chọn từ đúng: \"She ___ to school every day.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "goes",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "go",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "going",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "gone",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"They ___ playing football now.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "is",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "are",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "am",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "be",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"I ___ a student.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "are",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "is",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "am",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "be",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"There ___ two apples on the table.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "is",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "am",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "was",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "are",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"Yesterday, we ___ to the park.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "went",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "go",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "goes",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "going",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"My sister is ___ than me.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "tall",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "taller",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "tallest",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "more tall",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"I have lived here ___ 2020.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "for",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "during",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "since",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "from",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"He does not ___ coffee.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "likes",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "liked",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "liking",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "like",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"If it rains tomorrow, we ___ at home.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "will stay",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "stays",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "stayed",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "staying",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn từ đúng: \"This is ___ umbrella.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "a",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "an",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "many",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "some",
            "la_dap_an_dung": false
          }
        ]
      }
    ]
  },
  {
    "ten_chu_de": "Tieng Anh co ban",
    "cap_hoc": "CAP_2",
    "mo_ta": "Từ vựng, ngữ pháp và giao tiếp tiếng Anh cơ bản",
    "ten_bo_de": "TA 03 - Giao tiep hang ngay",
    "do_kho": "TRUNG_BINH",
    "thoi_gian_giay": 600,
    "cau_hoi": [
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"Thank you!\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "I am twelve.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "It is blue.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "You are welcome.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "See you yesterday.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"How are you?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "It is Monday.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "My pen is red.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "I live at noon.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "I am fine, thank you.",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"What is your name?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "My name is Lan.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "I am hungry.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "It is raining.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "I go by bus.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp khi ai đó nói \"I am sorry.\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "Good morning yesterday.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "That is okay.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "My name is two.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "It costs red.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"Where is the library?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "I am thirteen.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "I like apples.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "It is next to the school.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "It is five dollars.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"How much is this notebook?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "It is on the table.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "It is Monday.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "It is a teacher.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "It is three dollars.",
            "la_dap_an_dung": true
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"What time is it?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "It is seven o’clock.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "B",
            "noi_dung": "It is green.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "It is near the bank.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "It is sunny yesterday.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"Can I open the window?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "It is my bicycle.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "Yes, of course.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "C",
            "noi_dung": "Yesterday evening.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "I like the museum.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"What do you do in your free time?\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "I am fifteen years old.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "It is on the left.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "I read books.",
            "la_dap_an_dung": true
          },
          {
            "nhan": "D",
            "noi_dung": "It costs ten dollars.",
            "la_dap_an_dung": false
          }
        ]
      },
      {
        "noi_dung": "Chọn lời đáp phù hợp cho \"See you tomorrow!\"",
        "do_kho": "TRUNG_BINH",
        "diem_so": 10,
        "phuong_an": [
          {
            "nhan": "A",
            "noi_dung": "I am a book.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "B",
            "noi_dung": "He is a hospital.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "C",
            "noi_dung": "It is a blue pen.",
            "la_dap_an_dung": false
          },
          {
            "nhan": "D",
            "noi_dung": "See you!",
            "la_dap_an_dung": true
          }
        ]
      }
    ]
  }
]
$json$::jsonb;
  item JSONB;
  cau JSONB;
  pa JSONB;
  v_chu_de BIGINT;
  v_bo_de BIGINT;
  v_cau BIGINT;
  v_vitri INTEGER;
  v_so_cau INTEGER;
  v_so_loi INTEGER;
BEGIN
  FOR item IN SELECT value FROM jsonb_array_elements(du_lieu) LOOP
    -- Tham chieu theo ten chu de + cap hoc, KHONG gia dinh ID tu dong la 1,2,3...
    SELECT ma_chu_de INTO v_chu_de FROM chu_de
    WHERE ten_chu_de=item->>'ten_chu_de' AND cap_hoc=item->>'cap_hoc';
    IF v_chu_de IS NULL THEN
      INSERT INTO chu_de(ten_chu_de,cap_hoc,mo_ta)
      VALUES (item->>'ten_chu_de',item->>'cap_hoc',item->>'mo_ta')
      RETURNING ma_chu_de INTO v_chu_de;
    END IF;

    SELECT ma_bo_de INTO v_bo_de FROM bo_de
    WHERE ma_chu_de=v_chu_de AND ten_bo_de=item->>'ten_bo_de'
    ORDER BY ma_bo_de LIMIT 1;
    IF v_bo_de IS NULL THEN
      INSERT INTO bo_de(ma_chu_de,ten_bo_de,mo_ta,do_kho,thoi_gian_giay,da_cong_bo)
      VALUES(v_chu_de,item->>'ten_bo_de','10 cau trac nghiem co 4 phuong an',
             item->>'do_kho',(item->>'thoi_gian_giay')::integer,false)
      RETURNING ma_bo_de INTO v_bo_de;
    END IF;

    v_vitri := 0;
    FOR cau IN SELECT value FROM jsonb_array_elements(item->'cau_hoi') LOOP
      v_vitri := v_vitri + 1;
      SELECT ma_cau_hoi INTO v_cau FROM cau_hoi
      WHERE ma_chu_de=v_chu_de AND noi_dung=cau->>'noi_dung'
      ORDER BY ma_cau_hoi LIMIT 1;
      IF v_cau IS NULL THEN
        INSERT INTO cau_hoi(ma_chu_de,noi_dung,do_kho,diem_so)
        VALUES(v_chu_de,cau->>'noi_dung',cau->>'do_kho',
               (cau->>'diem_so')::integer)
        RETURNING ma_cau_hoi INTO v_cau;
      END IF;

      FOR pa IN SELECT value FROM jsonb_array_elements(cau->'phuong_an') LOOP
        INSERT INTO phuong_an(ma_cau_hoi,nhan,noi_dung,la_dap_an_dung)
        VALUES(v_cau,pa->>'nhan',pa->>'noi_dung',
               (pa->>'la_dap_an_dung')::boolean)
        ON CONFLICT(ma_cau_hoi,nhan) DO NOTHING;
      END LOOP;

      INSERT INTO bo_de_cau_hoi(ma_bo_de,ma_cau_hoi,thu_tu)
      VALUES(v_bo_de,v_cau,v_vitri)
      ON CONFLICT(ma_bo_de,ma_cau_hoi) DO NOTHING;
    END LOOP;

    -- Kiem tra so cau va moi cau phai co dung 4 lua chon, 1 dap an dung.
    SELECT count(*) INTO v_so_cau FROM bo_de_cau_hoi WHERE ma_bo_de=v_bo_de;
    SELECT count(*) INTO v_so_loi
    FROM (
      SELECT bc.ma_cau_hoi, count(p.ma_phuong_an) AS so_pa,
             count(*) FILTER (WHERE p.la_dap_an_dung) AS so_dung
      FROM bo_de_cau_hoi bc
      LEFT JOIN phuong_an p ON p.ma_cau_hoi=bc.ma_cau_hoi
      WHERE bc.ma_bo_de=v_bo_de
      GROUP BY bc.ma_cau_hoi
      HAVING count(p.ma_phuong_an)<>4 OR
             count(*) FILTER (WHERE p.la_dap_an_dung)<>1
    ) loi;
    IF v_so_cau<>10 OR v_so_loi<>0 THEN
      RAISE EXCEPTION 'Bo de % sai: so cau=%, so cau co loi=%', item->>'ten_bo_de',v_so_cau,v_so_loi;
    END IF;
    -- Chi cong bo sau khi da kiem tra du cau va dap an.
    UPDATE bo_de SET da_cong_bo=true WHERE ma_bo_de=v_bo_de;
    RAISE NOTICE 'OK: % (10 cau)', item->>'ten_bo_de';
  END LOOP;
END $data$;

COMMIT;


SELECT cd.ten_chu_de, cd.cap_hoc,
       count(DISTINCT b.ma_bo_de) FILTER(WHERE b.da_cong_bo) AS so_bo_de_da_cong_bo,
       count(DISTINCT q.ma_cau_hoi) FILTER(WHERE b.da_cong_bo) AS so_cau_hoi_trong_cac_de
FROM chu_de cd
LEFT JOIN bo_de b ON b.ma_chu_de=cd.ma_chu_de
LEFT JOIN bo_de_cau_hoi bc ON bc.ma_bo_de=b.ma_bo_de
LEFT JOIN cau_hoi q ON q.ma_cau_hoi=bc.ma_cau_hoi
WHERE NOT cd.da_an
GROUP BY cd.ma_chu_de,cd.ten_chu_de,cd.cap_hoc
ORDER BY cd.ma_chu_de;
