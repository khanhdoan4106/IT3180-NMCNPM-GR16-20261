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
-- gần nhất; A0601 và A0101 tháng gần nhất. Các hộ khác đã đóng đủ, lập phiếu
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
    OR (h.ma_can_ho IN ('A0601', 'A0101') AND d.thang = @m1))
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

INSERT INTO bo_dem_bien_lai (nam, so_cuoi)
SELECT nam, MAX(so) FROM phieu_thu GROUP BY nam;
