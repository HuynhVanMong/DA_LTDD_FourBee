-- Chay SAU 01_TaoBang.sql, ca tren database dang su dung
CREATE TABLE IF NOT EXISTS tro_giup_5050 (
 ma_bai_lam BIGINT NOT NULL REFERENCES bai_lam(ma_bai_lam),
 ma_cau_hoi BIGINT NOT NULL REFERENCES cau_hoi(ma_cau_hoi),
 ma_phuong_an_an_1 BIGINT NOT NULL REFERENCES phuong_an(ma_phuong_an),
 ma_phuong_an_an_2 BIGINT NOT NULL REFERENCES phuong_an(ma_phuong_an),
 PRIMARY KEY(ma_bai_lam,ma_cau_hoi)
);
