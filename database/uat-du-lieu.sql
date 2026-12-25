-- Dữ liệu UAT lần 2. Chỉ nạp vào CSDL thử (vd bluemoon_uat), SAU schema.sql
-- và seed.sql, đúng một lần trên CSDL vừa dựng. Không nạp vào CSDL đang dùng.
-- Ngày tính theo ngày nạp: ba tháng trước đã chốt công nợ, tháng này chưa.
-- Tài khoản (mật khẩu chỉ dùng cho CSDL thử):
--   admin   / Admin@123   Quản trị viên (từ seed.sql)
--   thuquy1 / Thuquy@123  Thủ quỹ
--   thuquy2 / Thuquy@123  Thủ quỹ
SET NAMES utf8mb4;

SET @m1 = DATE_FORMAT(CURDATE() - INTERVAL 1 MONTH, '%Y-%m-01');
SET @m2 = DATE_FORMAT(CURDATE() - INTERVAL 2 MONTH, '%Y-%m-01');
SET @m3 = DATE_FORMAT(CURDATE() - INTERVAL 3 MONTH, '%Y-%m-01');

INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_bam, ho_ten, vai_tro) VALUES
    ('thuquy1', '$2a$12$Oc5aV5epsj9GieHNozt0SeoiNFnE5I47rmalV79zrnvJsDfzw2GaO', 'Trần Thị Mai', 'THU_QUY'),
    ('thuquy2', '$2a$12$Oc5aV5epsj9GieHNozt0SeoiNFnE5I47rmalV79zrnvJsDfzw2GaO', 'Lê Văn Bình', 'THU_QUY');
SET @admin = (SELECT id FROM tai_khoan WHERE ten_dang_nhap = 'admin');
SET @tq1 = (SELECT id FROM tai_khoan WHERE ten_dang_nhap = 'thuquy1');

-- Chín hộ thêm vào sáu hộ của seed.sql; C0901 đã chuyển đi.
INSERT INTO ho_gia_dinh (ma_can_ho, loai_can_ho, tang, dien_tich,
        so_dien_thoai, ngay_chuyen_den, trang_thai) VALUES
    ('A0101', 'CAN_HO', 1, 68.50, '0911000101', '2024-03-01', 'DANG_O'),
    ('A0102', 'CAN_HO', 1, 54.00, '0911000102', '2024-05-12', 'DANG_O'),
    ('A0203', 'CAN_HO', 2, 80.00, NULL, '2024-02-20', 'DANG_O'),
    ('A0304', 'CAN_HO', 3, 72.00, '0911000304', '2025-01-05', 'DANG_O'),
    ('B0201', 'CAN_HO', 2, 65.00, '0922000201', '2024-06-01', 'DANG_O'),
    ('B0202', 'CAN_HO', 2, 90.00, '0922000202', '2024-07-15', 'DANG_O'),
    ('B0503', 'CAN_HO', 5, 75.00, NULL, '2025-03-10', 'DANG_O'),
    ('B0701', 'CAN_HO', 7, 100.00, '0922000701', '2024-09-01', 'DANG_O'),
    ('C0901', 'CAN_HO', 9, 60.00, '0933000901', '2024-04-01',
        'DA_CHUYEN_DI');

INSERT INTO nhan_khau (ho_id, ho_ten, ngay_sinh, gioi_tinh, so_cccd,
        quan_he, trang_thai)
SELECT h.id, d.ten, d.sinh, d.gt, d.cccd, d.qh, d.tt
FROM (
    SELECT 'A0101' AS ma, 'Đặng Văn Khoa' AS ten, '1979-02-10' AS sinh,
        'NAM' AS gt, '001079000101' AS cccd, 'CHU_HO' AS qh, 'DANG_O' AS tt
    UNION ALL SELECT 'A0101', 'Bùi Thị Ngọc', '1981-09-03', 'NU',
        '001181000102', 'VO_CHONG', 'DANG_O'
    UNION ALL SELECT 'A0101', 'Đặng Gia Huy', '2015-01-22', 'NAM',
        NULL, 'CON', 'DANG_O'
    UNION ALL SELECT 'A0102', 'Ngô Thị Thanh', '1992-06-18', 'NU',
        '001192000201', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'A0203', 'Vương Đức Long', '1965-12-01', 'NAM',
        '001065000301', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'A0203', 'Vương Thu Trang', '1998-03-27', 'NU',
        '001198000302', 'CON', 'DANG_O'
    UNION ALL SELECT 'A0203', 'Vương Đức Minh', '1994-07-09', 'NAM',
        '001094000303', 'CON', 'DA_CHUYEN_DI'
    UNION ALL SELECT 'A0304', 'Hồ Văn Phúc', '1987-04-15', 'NAM',
        '001087000401', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'B0201', 'Đinh Thị Hằng', '1975-11-30', 'NU',
        '001175000501', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'B0202', 'Trịnh Quốc Tuấn', '1983-08-08', 'NAM',
        '001083000601', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'B0202', 'Lý Thị Kim', '1985-10-19', 'NU',
        '001185000602', 'VO_CHONG', 'DANG_O'
    UNION ALL SELECT 'B0503', 'Cao Xuân Bách', '1996-05-05', 'NAM',
        '001096000701', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'B0701', 'Tạ Thị Yến', '1970-01-25', 'NU',
        '001170000801', 'CHU_HO', 'DANG_O'
    UNION ALL SELECT 'C0901', 'Lâm Văn Sơn', '1978-03-03', 'NAM',
        '001078000901', 'CHU_HO', 'DA_CHUYEN_DI'
) AS d
JOIN ho_gia_dinh h ON h.ma_can_ho = d.ma;

INSERT INTO bien_dong_nhan_khau (ho_id, nhan_khau_id, loai, ngay, ghi_chu,
        nguoi_ghi)
SELECT n.ho_id, n.id, 'CHUYEN_DEN', h.ngay_chuyen_den, 'Dữ liệu UAT', @admin
FROM nhan_khau n JOIN ho_gia_dinh h ON h.id = n.ho_id
WHERE NOT EXISTS (SELECT 1 FROM bien_dong_nhan_khau b
    WHERE b.nhan_khau_id = n.id AND b.loai = 'CHUYEN_DEN');

-- Một quỹ đã đóng để xem thống kê, báo cáo của đợt cũ.
INSERT INTO khoan_phi (ten, loai, cach_tinh, don_gia, tu_ngay, den_ngay,
        trang_thai)
VALUES ('Quỹ khuyến học', 'TU_NGUYEN', 'KHONG_CO_DINH', NULL, @m3,
        LAST_DAY(@m2), 'DA_DONG');

-- Ba tháng đã chốt.
INSERT INTO dot_thu (thang, nguoi_chot, ngay_chot) VALUES
    (@m3, @admin, @m3 + INTERVAL 8 HOUR),
    (@m2, @admin, @m2 + INTERVAL 8 HOUR),
    (@m1, @admin, @m1 + INTERVAL 8 HOUR);

-- Khoản phải nộp: hộ đang ở, cộng C0901 (chuyển đi còn nợ).
INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, dien_tich, don_gia,
        so_tien_goc, so_tien)
SELECT d.id, h.id, k.id, h.dien_tich, k.don_gia,
    h.dien_tich * k.don_gia, h.dien_tich * k.don_gia
FROM dot_thu d CROSS JOIN ho_gia_dinh h CROSS JOIN khoan_phi k
WHERE k.cach_tinh = 'THEO_DIEN_TICH';

-- Hộ chưa đóng: B0201, A1205, C0901 cả ba tháng (nợ đọng); B0202 hai tháng
-- gần nhất; A0601, A0101, A0102, A0203, B0503 tháng gần nhất (phần lớn trả
-- trong tháng này, xem cuối tệp). Các hộ khác đã đóng đủ, lập phiếu
-- ngày 5 của tháng; riêng B0701 đóng tháng đầu vào ngày 5 tháng sau (trễ).
CREATE TEMPORARY TABLE tam_thu AS
SELECT pn.ho_id, d.thang,
    IF(h.ma_can_ho = 'B0701' AND d.thang = @m3,
        d.thang + INTERVAL 1 MONTH + INTERVAL 4 DAY + INTERVAL 1 HOUR,
        d.thang + INTERVAL 4 DAY) + INTERVAL 9 HOUR AS thoi_diem,
    SUM(pn.so_tien) AS tong
FROM phai_nop pn
JOIN dot_thu d ON d.id = pn.dot_thu_id
JOIN ho_gia_dinh h ON h.id = pn.ho_id
WHERE NOT (h.ma_can_ho IN ('B0201', 'A1205', 'C0901')
    OR (h.ma_can_ho = 'B0202' AND d.thang IN (@m2, @m1))
    OR (h.ma_can_ho IN ('A0601', 'A0101', 'A0102', 'A0203', 'B0503')
        AND d.thang = @m1))
GROUP BY pn.ho_id, d.thang, thoi_diem;

INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, hinh_thuc, nguoi_thu,
        thoi_diem)
SELECT YEAR(thoi_diem),
    ROW_NUMBER() OVER (PARTITION BY YEAR(thoi_diem)
        ORDER BY thoi_diem, ho_id),
    ho_id, tong, IF(ho_id % 2 = 0, 'TIEN_MAT', 'CHUYEN_KHOAN'), @tq1,
    thoi_diem
FROM tam_thu;

INSERT INTO phieu_thu_chi_tiet (phieu_thu_id, khoan_phi_id, phai_nop_id,
        so_tien)
SELECT p.id, pn.khoan_phi_id, pn.id, pn.so_tien
FROM tam_thu t
JOIN phieu_thu p ON p.ho_id = t.ho_id AND p.thoi_diem = t.thoi_diem
JOIN dot_thu d ON d.thang = t.thang
JOIN phai_nop pn ON pn.dot_thu_id = d.id AND pn.ho_id = t.ho_id;
DROP TEMPORARY TABLE tam_thu;

-- Thêm chín đợt tạm trú, tạm vắng, tính theo ngày nạp, để màn Tạm trú, tạm
-- vắng và Báo cáo nhân khẩu có đủ tình trạng: đang hiệu lực, sắp hết hạn,
-- sắp tới, đã hết hạn, người đã chuyển đi. Ba người mới đều là tạm trú.
INSERT INTO nhan_khau (ho_id, ho_ten, ngay_sinh, gioi_tinh, so_cccd, quan_he,
        loai_cu_tru, noi_thuong_tru)
SELECT h.id, d.ten, d.sinh, d.gt, d.cccd, 'KHAC', 'TAM_TRU', d.noi
FROM (
    SELECT 'A0304' AS ma, 'Phan Thị Thu Hà' AS ten, '2001-05-20' AS sinh,
        'NU' AS gt, '040301000402' AS cccd,
        'Phường Hưng Dũng, TP Vinh, Nghệ An' AS noi
    UNION ALL SELECT 'B0503', 'Nguyễn Hoàng Long', '1997-08-14', 'NAM',
        '038097000702', 'Phường Đông Thọ, TP Thanh Hóa, Thanh Hóa'
    UNION ALL SELECT 'B0701', 'Trần Khánh Linh', '2003-12-02', 'NU',
        '037303000802', 'Xã Ninh Phong, TP Ninh Bình, Ninh Bình'
) AS d
JOIN ho_gia_dinh h ON h.ma_can_ho = d.ma;

CREATE TEMPORARY TABLE tam_dot AS
SELECT n.id AS nhan_khau_id, n.ho_id, d.loai, d.so_giay,
    CURDATE() + INTERVAL d.tu DAY AS tu_ngay,
    CURDATE() + INTERVAL d.den DAY AS den_ngay, d.ly_do, d.noi_den
FROM (
    SELECT '040301000402' AS cccd, 'TAM_TRU' AS loai, 'TT-0118' AS so_giay,
        -84 AS tu, 6 AS den, 'Ở cùng để đi học' AS ly_do, NULL AS noi_den
    UNION ALL SELECT '038097000702', 'TAM_TRU', 'TT-0125', -15, 165,
        'Thuê phòng để đi làm', NULL
    UNION ALL SELECT '037303000802', 'TAM_TRU', 'TT-0097', -185, -5,
        'Ở nhờ nhà người thân', NULL
    UNION ALL SELECT '001181000102', 'TAM_VANG', NULL, -10, 3,
        'Về quê chăm mẹ ốm', 'Xã Yên Trị, huyện Ý Yên, Nam Định'
    UNION ALL SELECT '001198000302', 'TAM_VANG', 'TV-0042', -20, 70,
        'Thực tập', 'Quận Hải Châu, Đà Nẵng'
    UNION ALL SELECT '001083000601', 'TAM_VANG', NULL, -4, 9,
        'Đi công tác', 'Quận 7, TP Hồ Chí Minh'
    UNION ALL SELECT '001090005678', 'TAM_VANG', NULL, 6, 20,
        'Đi du lịch cùng gia đình', 'Đà Lạt, Lâm Đồng'
    UNION ALL SELECT '001185000602', 'TAM_VANG', 'TV-0031', -45, -12,
        'Chăm con mới sinh', 'Quận Lê Chân, Hải Phòng'
    UNION ALL SELECT '001094000303', 'TAM_VANG', NULL, -120, -60,
        'Đi làm xa', 'Khu công nghiệp VSIP, Bình Dương'
) AS d
JOIN nhan_khau n ON n.so_cccd = d.cccd;

INSERT INTO tam_tru_tam_vang (nhan_khau_id, loai, so_giay, tu_ngay,
        den_ngay, ly_do, dia_chi_tam_vang)
SELECT nhan_khau_id, loai, so_giay, tu_ngay, den_ngay, ly_do, noi_den
FROM tam_dot;

INSERT INTO bien_dong_nhan_khau (ho_id, nhan_khau_id, loai, ngay, ghi_chu,
        nguoi_ghi)
SELECT t.ho_id, t.nhan_khau_id, 'CHUYEN_DEN', t.tu_ngay, 'Dữ liệu mẫu',
    @admin
FROM tam_dot t WHERE t.loai = 'TAM_TRU';
INSERT INTO bien_dong_nhan_khau (ho_id, nhan_khau_id, loai, ngay, ghi_chu,
        nguoi_ghi)
SELECT t.ho_id, t.nhan_khau_id, t.loai, t.tu_ngay,
    CONCAT('Đến ', DATE_FORMAT(t.den_ngay, '%d/%m/%Y')), @admin
FROM tam_dot t;
DROP TEMPORARY TABLE tam_dot;

-- Một kỳ thu hộ tiền điện của tháng trước, đã nhập cho sáu hộ.
INSERT INTO phai_nop (dot_thu_id, ho_id, khoan_phi_id, dien_tich, don_gia,
        so_tien_goc, so_tien)
SELECT dt.id, h.id, k.id, h.dien_tich, d.tien, d.tien, d.tien
FROM (
    SELECT 'A0102' AS ma, 412000 AS tien
    UNION ALL SELECT 'A0203', 685000
    UNION ALL SELECT 'A0304', 538000
    UNION ALL SELECT 'A0601', 724000
    UNION ALL SELECT 'B0503', 467000
    UNION ALL SELECT 'P1001', 593000
) AS d
JOIN ho_gia_dinh h ON h.ma_can_ho = d.ma
JOIN dot_thu dt ON dt.thang = @m1
JOIN khoan_phi k ON k.ten = 'Thu hộ tiền điện';

-- Mười bốn phiếu của tháng này do thuquy1 lập. Mười phiếu đầu rải từ ngày 1
-- tới trước hôm nay theo cột phan (0 là ngày 1, 1 là hôm nay): trả nợ tháng
-- cũ (cột thang) hoặc đóng góp quỹ. Bốn phiếu cuối lập hôm nay. Nạp vào ngày
-- 1 thì cả mười bốn phiếu là của hôm nay; không phiếu nào ở tương lai. Ba hộ
-- B0201, A1205, C0901 vẫn nợ ba tháng.
SET @m0 = DATE_FORMAT(CURDATE(), '%Y-%m-01');
SET @luc = NOW();
SET @so = (SELECT COALESCE(MAX(so), 0) FROM phieu_thu
    WHERE nam = YEAR(CURDATE()));
CREATE TEMPORARY TABLE tam_phieu AS
SELECT x.*, ROW_NUMBER() OVER (ORDER BY luc, stt) AS thu_tu
FROM (
    SELECT h.id AS ho_id, d.stt, d.hinh_thuc, d.thang, d.ngheo, d.bien,
        IF(d.phan IS NULL,
            GREATEST(TIMESTAMP(CURDATE()),
                CAST(@luc AS DATETIME) - INTERVAL d.phut MINUTE),
            LEAST(CAST(@luc AS DATETIME), CAST(@m0 AS DATETIME)
                + INTERVAL FLOOR((DAY(CURDATE()) - 1) * d.phan) DAY
                + INTERVAL d.phut MINUTE)) AS luc
    FROM (
        SELECT 'A0101' AS ma, 1 AS stt, 'TIEN_MAT' AS hinh_thuc,
            @m1 AS thang, NULL AS ngheo, NULL AS bien,
            0.00 AS phan, 525 AS phut
        UNION ALL SELECT 'A0102', 2, 'CHUYEN_KHOAN', @m1, NULL, NULL,
            0.10, 850
        UNION ALL SELECT 'B0202', 3, 'CHUYEN_KHOAN', @m2, NULL, NULL,
            0.20, 610
        UNION ALL SELECT 'A0203', 4, 'TIEN_MAT', @m1, NULL, NULL,
            0.30, 975
        UNION ALL SELECT 'PH01', 5, 'CHUYEN_KHOAN', NULL, 500000, 50000,
            0.40, 560
        UNION ALL SELECT 'B0503', 6, 'CHUYEN_KHOAN', @m1, NULL, NULL,
            0.50, 910
        UNION ALL SELECT 'P1002', 7, 'TIEN_MAT', NULL, 100000, 50000,
            0.60, 1010
        UNION ALL SELECT 'A0304', 8, 'TIEN_MAT', @m1, NULL, NULL,
            0.70, 540
        UNION ALL SELECT 'K01', 9, 'TIEN_MAT', NULL, 300000, 50000,
            0.80, 640
        UNION ALL SELECT 'P1001', 10, 'CHUYEN_KHOAN', @m1, NULL, NULL,
            0.90, 890
        UNION ALL SELECT 'A0102', 11, 'TIEN_MAT', NULL, 100000, 50000,
            NULL, 95
        UNION ALL SELECT 'A0304', 12, 'CHUYEN_KHOAN', NULL, 200000, 50000,
            NULL, 60
        UNION ALL SELECT 'B0503', 13, 'TIEN_MAT', NULL, 50000, 50000,
            NULL, 35
        UNION ALL SELECT 'P1001', 14, 'TIEN_MAT', NULL, 200000, NULL,
            NULL, 12
    ) AS d
    JOIN ho_gia_dinh h ON h.ma_can_ho = d.ma
) AS x;

-- Các khoản cũ còn nợ mà mỗi phiếu trả; bảng tạm chỉ đọc được một lần trong
-- một câu lệnh nên tính sẵn ở đây.
CREATE TEMPORARY TABLE tam_no AS
SELECT t.thu_tu, pn.id AS phai_nop_id, pn.khoan_phi_id, pn.so_tien
FROM tam_phieu t
JOIN dot_thu d ON d.thang = t.thang
JOIN phai_nop pn ON pn.dot_thu_id = d.id AND pn.ho_id = t.ho_id
WHERE NOT EXISTS (SELECT 1 FROM phieu_thu_chi_tiet ct
    WHERE ct.phai_nop_id = pn.id);

INSERT INTO phieu_thu (nam, so, ho_id, tong_tien, hinh_thuc, nguoi_thu,
        thoi_diem)
SELECT YEAR(t.luc), @so + t.thu_tu, t.ho_id,
    COALESCE(t.ngheo, 0) + COALESCE(t.bien, 0) + COALESCE(n.tong, 0),
    t.hinh_thuc, @tq1, t.luc
FROM tam_phieu t
LEFT JOIN (SELECT thu_tu, SUM(so_tien) AS tong FROM tam_no
    GROUP BY thu_tu) n ON n.thu_tu = t.thu_tu;

INSERT INTO phieu_thu_chi_tiet (phieu_thu_id, khoan_phi_id, phai_nop_id,
        so_tien)
SELECT p.id, n.khoan_phi_id, n.phai_nop_id, n.so_tien
FROM tam_no n
JOIN phieu_thu p ON p.nam = YEAR(CURDATE()) AND p.so = @so + n.thu_tu;
INSERT INTO phieu_thu_chi_tiet (phieu_thu_id, khoan_phi_id, so_tien)
SELECT p.id, k.id, t.ngheo
FROM tam_phieu t
JOIN phieu_thu p ON p.nam = YEAR(t.luc) AND p.so = @so + t.thu_tu
JOIN khoan_phi k ON k.ten = CONCAT('Quỹ vì người nghèo ', YEAR(CURDATE()))
WHERE t.ngheo IS NOT NULL;
INSERT INTO phieu_thu_chi_tiet (phieu_thu_id, khoan_phi_id, so_tien)
SELECT p.id, k.id, t.bien
FROM tam_phieu t
JOIN phieu_thu p ON p.nam = YEAR(t.luc) AND p.so = @so + t.thu_tu
JOIN khoan_phi k ON k.ten = 'Quỹ biển đảo'
WHERE t.bien IS NOT NULL;
DROP TEMPORARY TABLE tam_phieu, tam_no;

INSERT INTO bo_dem_bien_lai (nam, so_cuoi)
SELECT nam, MAX(so) FROM phieu_thu GROUP BY nam;
