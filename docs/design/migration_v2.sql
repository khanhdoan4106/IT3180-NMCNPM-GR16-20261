-- BẢN NHÁP cho v2.0 (US-024, US-025). CHƯA CHẠY, CHƯA KIỂM.
-- Không chạy trước khi có mã nguồn v2.0: ứng dụng v1.0 không đọc được các
-- giá trị cach_tinh mới. Khi làm v2.0: chuyển sang database/, gộp vào
-- schema.sql, chạy thử trên CSDL tạm, sao lưu CSDL thật trước khi nâng cấp.
-- Chạy đúng một lần bằng root.

-- Khoản thu: thêm cách tính theo xe và thu hộ.
ALTER TABLE khoan_phi
    MODIFY cach_tinh ENUM('THEO_DIEN_TICH', 'CO_DINH_THEO_HO',
                          'KHONG_CO_DINH', 'THEO_XE_MAY', 'THEO_O_TO',
                          'THU_HO') NOT NULL;

ALTER TABLE khoan_phi
    DROP CHECK chk_kp_don_gia,
    DROP CHECK chk_kp_bat_buoc;

ALTER TABLE khoan_phi
    ADD CONSTRAINT chk_kp_don_gia CHECK (
        (cach_tinh IN ('KHONG_CO_DINH', 'THU_HO') AND don_gia IS NULL)
        OR (cach_tinh NOT IN ('KHONG_CO_DINH', 'THU_HO')
            AND don_gia IS NOT NULL AND don_gia > 0)),
    ADD CONSTRAINT chk_kp_bat_buoc CHECK (
        loai = 'TU_NGUYEN' OR cach_tinh IN
            ('THEO_DIEN_TICH', 'THEO_XE_MAY', 'THEO_O_TO', 'THU_HO'));

-- Khoản phải nộp: số xe; các khoản khác luôn là 1.
ALTER TABLE phai_nop
    ADD COLUMN so_luong SMALLINT NOT NULL DEFAULT 1 AFTER khoan_phi_id,
    ADD CONSTRAINT chk_pn_so_luong CHECK (so_luong >= 1);

-- US-024: phương tiện của hộ. Không xóa; ngừng gửi ghi ngay_ngung.
CREATE TABLE phuong_tien (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    ho_id        INT         NOT NULL,
    loai         ENUM('XE_MAY', 'O_TO') NOT NULL,
    bien_so      VARCHAR(15) NOT NULL,
    ngay_bat_dau DATE        NOT NULL,
    ngay_ngung   DATE        NULL,
    ngay_tao     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    bien_so_dang_gui VARCHAR(15) AS
        (IF(ngay_ngung IS NULL, bien_so, NULL)) STORED,
    CONSTRAINT fk_pt_xe_ho FOREIGN KEY (ho_id) REFERENCES ho_gia_dinh (id),
    CONSTRAINT uq_xe_bien_so_dang_gui UNIQUE (bien_so_dang_gui),
    CONSTRAINT chk_xe_ngay CHECK (
        ngay_ngung IS NULL OR ngay_ngung >= ngay_bat_dau),
    INDEX idx_xe_ho (ho_id)
);

-- Năm khoản thu dùng cho v2.0.
INSERT INTO khoan_phi (ten, loai, cach_tinh, don_gia, tu_ngay) VALUES
    ('Phí gửi xe máy', 'BAT_BUOC', 'THEO_XE_MAY', 70000,
        DATE_FORMAT(CURDATE(), '%Y-%m-01')),
    ('Phí gửi ô tô', 'BAT_BUOC', 'THEO_O_TO', 1200000,
        DATE_FORMAT(CURDATE(), '%Y-%m-01')),
    ('Thu hộ tiền điện', 'BAT_BUOC', 'THU_HO', NULL,
        DATE_FORMAT(CURDATE(), '%Y-%m-01')),
    ('Thu hộ tiền nước', 'BAT_BUOC', 'THU_HO', NULL,
        DATE_FORMAT(CURDATE(), '%Y-%m-01')),
    ('Thu hộ tiền internet', 'BAT_BUOC', 'THU_HO', NULL,
        DATE_FORMAT(CURDATE(), '%Y-%m-01'));

-- Nhật ký: bốn mã mới.
ALTER TABLE nhat_ky
    DROP CHECK chk_nky_thao_tac;

ALTER TABLE nhat_ky
    ADD CONSTRAINT chk_nky_thao_tac CHECK (thao_tac IN (
        'LAP_PHIEU_THU', 'HUY_PHIEU_THU', 'SUA_SO_TIEN_PHAI_NOP',
        'TAO_KHOAN_TU_NGUYEN', 'SUA_DON_GIA', 'SUA_KHOAN_TU_NGUYEN',
        'CHOT_CONG_NO', 'THEM_HO', 'SUA_HO', 'HO_CHUYEN_DI',
        'THEM_NHAN_KHAU', 'SUA_NHAN_KHAU', 'NHAN_KHAU_CHUYEN_DI',
        'DOI_CHU_HO', 'GHI_TAM_TRU_TAM_VANG', 'SUA_TAM_TRU_TAM_VANG',
        'TAO_TAI_KHOAN', 'DOI_VAI_TRO', 'KHOA_TAI_KHOAN',
        'MO_KHOA_TAI_KHOAN', 'DAT_LAI_MAT_KHAU',
        'SUA_THONG_TIN_TAI_KHOAN', 'DOI_MAT_KHAU',
        'THEM_PHUONG_TIEN', 'SUA_PHUONG_TIEN', 'NGUNG_PHUONG_TIEN',
        'NHAP_THU_HO'));
