-- Dọn dữ liệu thử trước UAT: phiếu thu thử in nhiều trang của #149
-- (ghi_chu = 'TEST-IN-NHIEU-TRANG') và hai tài khoản thử kt_thuquy, kt_bikhoa
-- (id 7, 8). KHÔNG nạp vào CSDL bluemoon_uat đang dựng bằng uat-du-lieu.sql:
-- tệp này chỉ dành cho CSDL đã từng chạy thử #149 và tạo hai tài khoản trên.
--
-- Cách chạy (bằng root, đúng một lần, CSDL đã chọn sẵn hoặc thêm tên CSDL):
--   mysql -u root -p --default-character-set=utf8mb4 <tên CSDL> < database\don-du-lieu-truoc-uat.sql
-- Sao lưu trước (docs/backup-restore.md). Đọc phần 1 trước; phần 2 xóa thật.
--
-- Phần 2 chạy trong một giao dịch. Thứ tự xóa theo khóa ngoại:
-- phieu_thu_chi_tiet -> phieu_thu -> tai_khoan.
-- Không đụng tới:
--   * nhat_ky: hai trigger trg_nky_chan_sua, trg_nky_chan_xoa chặn UPDATE và
--     DELETE, nên dòng nhật ký của phiếu thử và hai tài khoản được giữ.
--   * phai_nop: khoản phải nộp của phiếu thử là khoản thật, xóa phiếu thì
--     khoản trở lại chưa đóng.
--   * bo_dem_bien_lai: số biên lai đã cấp không lùi lại; số của phiếu thử
--     thành số bị bỏ trống.
-- Tài khoản còn được tham chiếu (nhat_ky, phieu_thu, dot_thu, phai_nop,
-- bien_dong_nhan_khau) thì không xóa được vì khóa ngoại; script khóa tài
-- khoản đó (hoat_dong = FALSE) thay vì xóa, rồi báo ở kết quả cuối.
SET NAMES utf8mb4;

-- ============ PHẦN 1: KIỂM TRA (chỉ đọc) ============

-- 1a. Phiếu thử sẽ xóa.
SELECT id, nam, so, ho_id, tong_tien, da_huy, thoi_diem, ghi_chu
FROM phieu_thu
WHERE ghi_chu = 'TEST-IN-NHIEU-TRANG';

-- 1b. Dòng chi tiết của các phiếu đó.
SELECT COUNT(*) AS so_dong_chi_tiet_se_xoa
FROM phieu_thu_chi_tiet
WHERE phieu_thu_id IN (SELECT id FROM phieu_thu
                       WHERE ghi_chu = 'TEST-IN-NHIEU-TRANG');

-- 1c. Hai tài khoản thử: đúng id và tên đăng nhập mới xóa.
SELECT id, ten_dang_nhap, vai_tro, hoat_dong
FROM tai_khoan
WHERE id IN (7, 8) AND ten_dang_nhap IN ('kt_thuquy', 'kt_bikhoa');

-- 1d. Số nơi còn tham chiếu mỗi tài khoản (khác 0 thì không xóa được).
SELECT t.id, t.ten_dang_nhap,
       (SELECT COUNT(*) FROM nhat_ky WHERE tai_khoan_id = t.id) AS nhat_ky,
       (SELECT COUNT(*) FROM phieu_thu
         WHERE (nguoi_thu = t.id OR nguoi_huy = t.id)
           AND COALESCE(ghi_chu, '') <> 'TEST-IN-NHIEU-TRANG') AS phieu_thu,
       (SELECT COUNT(*) FROM dot_thu WHERE nguoi_chot = t.id) AS dot_thu,
       (SELECT COUNT(*) FROM phai_nop WHERE nguoi_sua = t.id) AS phai_nop,
       (SELECT COUNT(*) FROM bien_dong_nhan_khau
         WHERE nguoi_ghi = t.id) AS bien_dong
FROM tai_khoan t
WHERE t.id IN (7, 8) AND t.ten_dang_nhap IN ('kt_thuquy', 'kt_bikhoa');

-- 1e. Khoản phải nộp bị phiếu thử đang giữ (sẽ trở lại chưa đóng).
SELECT p.id, p.ho_id, p.dot_thu_id, p.khoan_phi_id, p.so_tien
FROM phai_nop p
JOIN phieu_thu_chi_tiet c ON c.phai_nop_id = p.id
JOIN phieu_thu t ON t.id = c.phieu_thu_id
WHERE t.ghi_chu = 'TEST-IN-NHIEU-TRANG' AND c.con_hieu_luc = TRUE;

-- ============ PHẦN 2: XÓA (một giao dịch) ============

START TRANSACTION;

DELETE FROM phieu_thu_chi_tiet
WHERE phieu_thu_id IN (SELECT id FROM phieu_thu
                       WHERE ghi_chu = 'TEST-IN-NHIEU-TRANG');

DELETE FROM phieu_thu
WHERE ghi_chu = 'TEST-IN-NHIEU-TRANG';

-- Xóa tài khoản thử chỉ khi không còn nơi nào tham chiếu.
DELETE FROM tai_khoan
WHERE id IN (7, 8) AND ten_dang_nhap IN ('kt_thuquy', 'kt_bikhoa')
  AND NOT EXISTS (SELECT 1 FROM nhat_ky WHERE tai_khoan_id = tai_khoan.id)
  AND NOT EXISTS (SELECT 1 FROM phieu_thu
                   WHERE nguoi_thu = tai_khoan.id
                      OR nguoi_huy = tai_khoan.id)
  AND NOT EXISTS (SELECT 1 FROM dot_thu WHERE nguoi_chot = tai_khoan.id)
  AND NOT EXISTS (SELECT 1 FROM phai_nop WHERE nguoi_sua = tai_khoan.id)
  AND NOT EXISTS (SELECT 1 FROM bien_dong_nhan_khau
                   WHERE nguoi_ghi = tai_khoan.id);

-- Tài khoản thử còn lại (bị tham chiếu): khóa, không cho đăng nhập.
UPDATE tai_khoan SET hoat_dong = FALSE
WHERE id IN (7, 8) AND ten_dang_nhap IN ('kt_thuquy', 'kt_bikhoa');

-- Kết quả: phiếu thử còn 0; tài khoản thử hoặc không còn dòng nào (đã xóa),
-- hoặc còn với hoat_dong = 0 (đã khóa vì còn nhật ký).
SELECT COUNT(*) AS phieu_thu_thu_con_lai
FROM phieu_thu WHERE ghi_chu = 'TEST-IN-NHIEU-TRANG';
SELECT id, ten_dang_nhap, hoat_dong
FROM tai_khoan
WHERE id IN (7, 8) AND ten_dang_nhap IN ('kt_thuquy', 'kt_bikhoa');

COMMIT;
