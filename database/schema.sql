-- BlueMoon - lược đồ MySQL 8. Chạy bằng root; chạy lại được nhiều lần.
-- Tệp không tự chọn CSDL: tạo CSDL rồi chọn nó trước khi chạy
-- (docs/setup.md, mục 3).

-- US-020, US-021, US-023: đăng ký, đăng nhập, đổi mật khẩu
CREATE TABLE IF NOT EXISTS tai_khoan (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    ten_dang_nhap VARCHAR(50)  NOT NULL UNIQUE,
    mat_khau_bam  VARCHAR(100) NOT NULL,
    ho_ten        VARCHAR(100) NOT NULL,
    vai_tro       ENUM('QUAN_TRI', 'THU_QUY') NOT NULL,
    hoat_dong     BOOLEAN      NOT NULL DEFAULT TRUE,
    -- US-023: so dien thoai lien he, khong bat buoc
    so_dien_thoai VARCHAR(15)  NULL,
    email         VARCHAR(100) NULL,
    ngay_tao      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- US-001: quan ly ho gia dinh (RAW-001).
-- Ho chuyen di chi doi trang_thai, khong xoa. Ma can ho chi duy nhat trong
-- cac ho DANG_O (cot sinh ma_dang_o), nen can ho cu nhan duoc ho moi.
CREATE TABLE IF NOT EXISTS ho_gia_dinh (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    ma_can_ho       VARCHAR(20)   NOT NULL,
    loai_can_ho     ENUM('CAN_HO', 'KIOT', 'PENTHOUSE') NOT NULL,
    tang            TINYINT       NOT NULL,
    dien_tich       DECIMAL(6, 2) NOT NULL,
    so_dien_thoai   VARCHAR(15)   NULL,
    ngay_chuyen_den DATE          NOT NULL,
    trang_thai      ENUM('DANG_O', 'DA_CHUYEN_DI') NOT NULL DEFAULT 'DANG_O',
    ngay_tao        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ma_dang_o       VARCHAR(20) AS
        (IF(trang_thai = 'DANG_O', ma_can_ho, NULL)) STORED,
    CONSTRAINT uq_ho_ma_dang_o UNIQUE (ma_dang_o),
    CONSTRAINT chk_ho_dien_tich CHECK (dien_tich > 0),
    CONSTRAINT chk_ho_tang CHECK (tang BETWEEN 1 AND 30),
    INDEX idx_ho_ma_can_ho (ma_can_ho)
);

-- US-002: nhan khau (RAW-002, RAW-003). Chu ho la nhan khau co quan_he
-- CHU_HO; cot sinh chu_ho_cua chi co gia tri o dong chu ho nen UNIQUE dam
-- bao moi ho toi da mot chu ho, ung dung them ho cung chu ho trong mot giao
-- dich nen moi ho co dung mot chu ho.
-- so_cccd NULL chi khi duoi 14 tuoi (ung dung kiem tra). Nguoi roi ho chi
-- doi trang_thai, khong xoa; CCCD chi duy nhat trong cac nhan khau DANG_O
-- (cot sinh cccd_dang_o), nen nguoi chuyen can/tach ho khai bao lai duoc.
-- Trang thai nam ngay trong nhan_khau vi cot sinh khong doc duoc bang ho.
CREATE TABLE IF NOT EXISTS nhan_khau (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    ho_id       INT          NOT NULL,
    ho_ten      VARCHAR(100) NOT NULL,
    ngay_sinh   DATE         NOT NULL,
    gioi_tinh   ENUM('NAM', 'NU') NOT NULL,
    -- Ly lich bo sung, tuy chon (bao cao nhan khau, AC-014)
    bi_danh      VARCHAR(100) NULL,
    noi_sinh     VARCHAR(150) NULL,
    que_quan     VARCHAR(150) NULL,
    dan_toc      VARCHAR(50)  NULL,
    ton_giao     VARCHAR(50)  NULL,
    nghe_nghiep  VARCHAR(100) NULL,
    noi_lam_viec VARCHAR(150) NULL,
    so_cccd     CHAR(12)     NULL,
    ngay_cap_cccd DATE         NULL,
    noi_cap_cccd  VARCHAR(150) NULL,
    quan_he     ENUM('CHU_HO', 'VO_CHONG', 'CON', 'BO_ME', 'KHAC') NOT NULL,
    trang_thai  ENUM('DANG_O', 'DA_CHUYEN_DI') NOT NULL DEFAULT 'DANG_O',
    -- US-003: loai dang ky cu tru, khong doi theo ngay. noi_thuong_tru bat
    -- buoc voi nguoi TAM_TRU (ung dung kiem tra).
    loai_cu_tru ENUM('THUONG_TRU', 'TAM_TRU') NOT NULL DEFAULT 'THUONG_TRU',
    noi_thuong_tru VARCHAR(200) NULL,
    ghi_chu     VARCHAR(500) NULL,
    ngay_tao    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    chu_ho_cua  INT AS (IF(quan_he = 'CHU_HO', ho_id, NULL)) STORED,
    cccd_dang_o CHAR(12) AS
        (IF(trang_thai = 'DANG_O', so_cccd, NULL)) STORED,
    CONSTRAINT fk_nk_ho FOREIGN KEY (ho_id) REFERENCES ho_gia_dinh (id),
    CONSTRAINT uq_nk_cccd_dang_o UNIQUE (cccd_dang_o),
    CONSTRAINT uq_nk_chu_ho UNIQUE (chu_ho_cua),
    -- Chua co so CCCD thi khong co ngay cap, noi cap
    CONSTRAINT chk_nk_cap_cccd CHECK (
        so_cccd IS NOT NULL
        OR (ngay_cap_cccd IS NULL AND noi_cap_cccd IS NULL)),
    INDEX idx_nk_so_cccd (so_cccd),
    INDEX idx_nk_ho_ten (ho_ten)
);

-- US-003: cac dot tam tru, tam vang (RAW-004, RAW-005). Moi dot co ngay bat
-- dau va ket thuc (AC-010, AC-011). "Dang tam tru/tam vang" tinh theo ngay
-- hom nay, khong luu thanh cot. Ung dung chan cac dot cua cung mot nguoi
-- chong ngay nhau (kiem tra trong giao dich co khoa dong nhan_khau).
CREATE TABLE IF NOT EXISTS tam_tru_tam_vang (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nhan_khau_id INT          NOT NULL,
    loai         ENUM('TAM_TRU', 'TAM_VANG') NOT NULL,
    so_giay      VARCHAR(30)  NULL UNIQUE,
    tu_ngay      DATE         NOT NULL,
    den_ngay     DATE         NOT NULL,
    ly_do        VARCHAR(200) NULL,
    -- Noi den khi tam vang; de trong voi dot tam tru
    dia_chi_tam_vang VARCHAR(200) NULL,
    ngay_tao     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ttv_nhan_khau FOREIGN KEY (nhan_khau_id)
        REFERENCES nhan_khau (id),
    CONSTRAINT chk_ttv_ngay CHECK (den_ngay >= tu_ngay),
    CONSTRAINT chk_ttv_dia_chi CHECK (
        loai = 'TAM_VANG' OR dia_chi_tam_vang IS NULL),
    INDEX idx_ttv_nhan_khau (nhan_khau_id, tu_ngay)
);

-- US-027: lich su bien dong nhan khau trong ho (Bo bai tap ch.7: them/xoa,
-- thoi gian). Ghi trong cung giao dich voi thao tac tren ho, nhan khau, dot
-- tam tru/tam vang; khong sua, khong xoa.
CREATE TABLE IF NOT EXISTS bien_dong_nhan_khau (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    ho_id        INT          NOT NULL,
    nhan_khau_id INT          NOT NULL,
    loai         ENUM('CHUYEN_DEN', 'CHUYEN_DI', 'TAM_TRU', 'TAM_VANG',
                      'DOI_CHU_HO') NOT NULL,
    ngay         DATE         NOT NULL,
    ghi_chu      VARCHAR(200) NULL,
    nguoi_ghi    INT          NOT NULL,
    thoi_diem    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bd_ho FOREIGN KEY (ho_id) REFERENCES ho_gia_dinh (id),
    CONSTRAINT fk_bd_nhan_khau FOREIGN KEY (nhan_khau_id)
        REFERENCES nhan_khau (id),
    CONSTRAINT fk_bd_nguoi_ghi FOREIGN KEY (nguoi_ghi)
        REFERENCES tai_khoan (id),
    INDEX idx_bd_ho (ho_id, ngay),
    INDEX idx_bd_ngay (ngay)
);

-- US-005, US-006: danh mục khoản thu. Khoản bắt buộc (phí dịch vụ, phí
-- quản lý) tính theo diện tích × đơn giá (đ/m²). Khoản tự nguyện có thời
-- gian thu riêng (bắt buộc có ngày kết thúc); số tiền mỗi hộ có thể cố
-- định hoặc để trống (AC-021).
-- Một tên chỉ dùng một lần trong cùng đợt, tức cùng ngày bắt đầu (AC-020).
-- Đổi đơn giá chỉ ảnh hưởng các tháng chốt sau; tháng đã chốt giữ số cũ
-- trong phai_nop. Khoản ngừng thu chỉ đổi trạng thái, không xóa.
CREATE TABLE IF NOT EXISTS khoan_phi (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    ten        VARCHAR(100)  NOT NULL,
    loai       ENUM('BAT_BUOC', 'TU_NGUYEN') NOT NULL,
    -- US-024, US-025 (v2.0): THEO_XE_MAY, THEO_O_TO là phí gửi xe (đ/xe);
    -- THU_HO là tiền điện, nước, internet thu hộ, không có đơn giá.
    cach_tinh  ENUM('THEO_DIEN_TICH', 'CO_DINH_THEO_HO', 'KHONG_CO_DINH',
                    'THEO_XE_MAY', 'THEO_O_TO', 'THU_HO') NOT NULL,
    don_gia    DECIMAL(12, 2) NULL,
    tu_ngay    DATE          NOT NULL,
    den_ngay   DATE          NULL,
    trang_thai ENUM('DANG_THU', 'DA_DONG') NOT NULL DEFAULT 'DANG_THU',
    ghi_chu    VARCHAR(255)  NULL,
    ngay_tao   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_kp_ten_dot UNIQUE (ten, tu_ngay),
    CONSTRAINT chk_kp_don_gia CHECK (
        (cach_tinh IN ('KHONG_CO_DINH', 'THU_HO') AND don_gia IS NULL)
        OR (cach_tinh NOT IN ('KHONG_CO_DINH', 'THU_HO')
            AND don_gia IS NOT NULL AND don_gia > 0)),
    CONSTRAINT chk_kp_bat_buoc CHECK (
        loai = 'TU_NGUYEN' OR cach_tinh IN
            ('THEO_DIEN_TICH', 'THEO_XE_MAY', 'THEO_O_TO', 'THU_HO')),
    CONSTRAINT chk_kp_ngay CHECK (
        (loai = 'BAT_BUOC' OR den_ngay IS NOT NULL)
        AND (den_ngay IS NULL OR den_ngay >= tu_ngay))
);

-- US-009: mỗi tháng một đợt chốt công nợ (UNIQUE thang). Chốt lại cùng tháng
-- chỉ bổ sung hộ/khoản còn thiếu, không tạo trùng (AC-028).
CREATE TABLE IF NOT EXISTS dot_thu (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    thang       DATE     NOT NULL,
    nguoi_chot  INT      NOT NULL,
    ngay_chot   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dt_nguoi_chot FOREIGN KEY (nguoi_chot)
        REFERENCES tai_khoan (id),
    CONSTRAINT uq_dt_thang UNIQUE (thang),
    CONSTRAINT chk_dt_ngay_dau_thang CHECK (DAY(thang) = 1)
);

-- US-009, US-008: khoản phải nộp của từng hộ trong một tháng đã chốt (AC-027).
-- Lưu lại diện tích và đơn giá lúc chốt để đối chiếu (AC-018). Sửa giá trị
-- (US-008) đổi so_tien, giữ so_tien_goc và ghi người sửa, lý do. Khoản đã
-- có phiếu thu thì không sửa được (AC-026).
CREATE TABLE IF NOT EXISTS phai_nop (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    dot_thu_id   INT           NOT NULL,
    ho_id        INT           NOT NULL,
    khoan_phi_id INT           NOT NULL,
    -- US-024: số xe lúc chốt của khoản gửi xe; khoản khác luôn là 1
    so_luong     SMALLINT      NOT NULL DEFAULT 1,
    dien_tich    DECIMAL(6, 2)  NOT NULL,
    don_gia      DECIMAL(12, 2) NOT NULL,
    so_tien_goc  DECIMAL(14, 2) NOT NULL,
    so_tien      DECIMAL(14, 2) NOT NULL,
    nguoi_sua    INT           NULL,
    ngay_sua     DATETIME      NULL,
    ghi_chu      VARCHAR(200)  NULL,
    CONSTRAINT fk_pn_dot_thu FOREIGN KEY (dot_thu_id) REFERENCES dot_thu (id),
    CONSTRAINT fk_pn_ho FOREIGN KEY (ho_id) REFERENCES ho_gia_dinh (id),
    CONSTRAINT fk_pn_khoan_phi FOREIGN KEY (khoan_phi_id)
        REFERENCES khoan_phi (id),
    CONSTRAINT fk_pn_nguoi_sua FOREIGN KEY (nguoi_sua)
        REFERENCES tai_khoan (id),
    CONSTRAINT uq_pn_dot_ho_khoan UNIQUE (dot_thu_id, ho_id, khoan_phi_id),
    CONSTRAINT chk_pn_so_tien CHECK (so_tien >= 0 AND so_tien_goc >= 0),
    CONSTRAINT chk_pn_so_luong CHECK (so_luong >= 1),
    INDEX idx_pn_ho (ho_id, dot_thu_id)
);

-- US-024 (v2.0): phương tiện của hộ. Không xóa; ngừng gửi ghi ngay_ngung.
-- Biển số chỉ duy nhất trong các xe đang gửi (cột sinh bien_so_dang_gui).
CREATE TABLE IF NOT EXISTS phuong_tien (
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

-- AC-039: bộ đếm số biên lai theo năm. Khóa dòng của năm trong cùng
-- giao dịch lưu phiếu nên số liên tục, không nhảy khi giao dịch hoàn tác.
CREATE TABLE IF NOT EXISTS bo_dem_bien_lai (
    nam     SMALLINT NOT NULL PRIMARY KEY,
    so_cuoi INT      NOT NULL DEFAULT 0,
    CONSTRAINT chk_bdbl_so_cuoi CHECK (so_cuoi BETWEEN 0 AND 99999)
);

-- US-010 đến US-014, US-007: phiếu thu, số biên lai PT-<nam>-<so 5 chữ số>.
-- hinh_thuc để trống chỉ khi phiếu không thu tiền (phiếu chỉ gồm khoản 0 đ).
-- Hủy chỉ đổi trạng thái và ghi người hủy, lý do; phiếu giữ số (AC-043).
CREATE TABLE IF NOT EXISTS phieu_thu (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nam           SMALLINT       NOT NULL,
    so            INT            NOT NULL,
    ho_id         INT            NOT NULL,
    tong_tien     DECIMAL(14, 2) NOT NULL,
    hinh_thuc     ENUM('TIEN_MAT', 'CHUYEN_KHOAN') NULL,
    nguoi_thu     INT            NOT NULL,
    -- Ho ten nguoi nop tien, co the khac chu ho
    nguoi_nop     VARCHAR(100)   NULL,
    thoi_diem     DATETIME       NOT NULL,
    so_lan_in     INT            NOT NULL DEFAULT 0,
    da_huy        BOOLEAN        NOT NULL DEFAULT FALSE,
    nguoi_huy     INT            NULL,
    thoi_diem_huy DATETIME       NULL,
    ly_do_huy     VARCHAR(200)   NULL,
    ghi_chu       VARCHAR(255)   NULL,
    CONSTRAINT fk_pt_ho FOREIGN KEY (ho_id) REFERENCES ho_gia_dinh (id),
    CONSTRAINT fk_pt_nguoi_thu FOREIGN KEY (nguoi_thu)
        REFERENCES tai_khoan (id),
    CONSTRAINT fk_pt_nguoi_huy FOREIGN KEY (nguoi_huy)
        REFERENCES tai_khoan (id),
    CONSTRAINT uq_pt_so_bien_lai UNIQUE (nam, so),
    CONSTRAINT chk_pt_so CHECK (so BETWEEN 1 AND 99999),
    CONSTRAINT chk_pt_nam CHECK (nam = YEAR(thoi_diem)),
    CONSTRAINT chk_pt_tong_tien CHECK (tong_tien >= 0),
    CONSTRAINT chk_pt_hinh_thuc CHECK (tong_tien = 0 OR hinh_thuc IS NOT NULL),
    CONSTRAINT chk_pt_so_lan_in CHECK (so_lan_in >= 0),
    CONSTRAINT chk_pt_huy CHECK (
        (da_huy = FALSE AND nguoi_huy IS NULL AND thoi_diem_huy IS NULL
            AND ly_do_huy IS NULL)
        OR (da_huy = TRUE AND nguoi_huy IS NOT NULL
            AND thoi_diem_huy IS NOT NULL AND ly_do_huy IS NOT NULL
            AND ly_do_huy <> '')),
    INDEX idx_pt_ho (ho_id, thoi_diem),
    INDEX idx_pt_thoi_diem (thoi_diem)
);

-- Mỗi dòng là một khoản trong phiếu: một khoản phải nộp (phai_nop_id), hoặc
-- một lần đóng góp tự nguyện (phai_nop_id để trống, đóng được nhiều lần). con_hieu_luc chép ngược da_huy của phiếu, đổi trong cùng giao
-- dịch hủy, để cột sinh phai_nop_da_thu chặn thu trùng một khoản phải nộp
-- ngay ở CSDL (cùng cách cccd_dang_o chép trang_thai).
CREATE TABLE IF NOT EXISTS phieu_thu_chi_tiet (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    phieu_thu_id    INT            NOT NULL,
    khoan_phi_id    INT            NOT NULL,
    phai_nop_id     INT            NULL,
    so_tien         DECIMAL(14, 2) NOT NULL,
    con_hieu_luc    BOOLEAN        NOT NULL DEFAULT TRUE,
    phai_nop_da_thu INT AS (IF(con_hieu_luc, phai_nop_id, NULL)) STORED,
    CONSTRAINT fk_ptct_phieu FOREIGN KEY (phieu_thu_id)
        REFERENCES phieu_thu (id),
    CONSTRAINT fk_ptct_khoan FOREIGN KEY (khoan_phi_id)
        REFERENCES khoan_phi (id),
    CONSTRAINT fk_ptct_phai_nop FOREIGN KEY (phai_nop_id)
        REFERENCES phai_nop (id),
    CONSTRAINT uq_ptct_phai_nop_da_thu UNIQUE (phai_nop_da_thu),
    CONSTRAINT chk_ptct_so_tien CHECK (so_tien >= 0),
    INDEX idx_ptct_khoan (khoan_phi_id)
);

-- TS-002: nhật ký thao tác. Ghi trong cùng giao dịch với thao
-- tác, nên thao tác lỗi hoặc hoàn tác thì không còn dòng nào. thoi_diem là
-- giờ CSDL (mỗi phiên MySQL đặt +07:00). thao_tac là một trong các mã dưới.
-- Bảng chỉ thêm: hai trigger dưới đây chặn UPDATE và DELETE.
CREATE TABLE IF NOT EXISTS nhat_ky (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    thoi_diem    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tai_khoan_id INT           NOT NULL,
    thao_tac     VARCHAR(30)   NOT NULL,
    doi_tuong    VARCHAR(150)  NOT NULL,
    noi_dung     VARCHAR(1000) NULL,
    CONSTRAINT fk_nky_tai_khoan FOREIGN KEY (tai_khoan_id)
        REFERENCES tai_khoan (id),
    CONSTRAINT chk_nky_thao_tac CHECK (thao_tac IN (
        'LAP_PHIEU_THU', 'HUY_PHIEU_THU', 'SUA_SO_TIEN_PHAI_NOP',
        'TAO_KHOAN_TU_NGUYEN', 'SUA_DON_GIA', 'SUA_KHOAN_TU_NGUYEN',
        'CHOT_CONG_NO', 'THEM_HO', 'SUA_HO', 'HO_CHUYEN_DI',
        'THEM_NHAN_KHAU', 'SUA_NHAN_KHAU', 'NHAN_KHAU_CHUYEN_DI',
        'DOI_CHU_HO', 'GHI_TAM_TRU_TAM_VANG', 'SUA_TAM_TRU_TAM_VANG',
        'TAO_TAI_KHOAN', 'DOI_VAI_TRO', 'KHOA_TAI_KHOAN',
        'MO_KHOA_TAI_KHOAN', 'DAT_LAI_MAT_KHAU',
        'SUA_THONG_TIN_TAI_KHOAN', 'DOI_MAT_KHAU',
        'THEM_PHUONG_TIEN', 'SUA_PHUONG_TIEN', 'NGUNG_PHUONG_TIEN',
        'NHAP_THU_HO')),
    INDEX idx_nky_thoi_diem (thoi_diem)
);

-- Thân trigger chỉ một câu SIGNAL, không BEGIN...END, nên không cần
-- DELIMITER. DROP trước CREATE để chạy lại tệp này được.
DROP TRIGGER IF EXISTS trg_nky_chan_sua;
CREATE TRIGGER trg_nky_chan_sua BEFORE UPDATE ON nhat_ky FOR EACH ROW
    SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nhật ký không được sửa hoặc xóa';
DROP TRIGGER IF EXISTS trg_nky_chan_xoa;
CREATE TRIGGER trg_nky_chan_xoa BEFORE DELETE ON nhat_ky FOR EACH ROW
    SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Nhật ký không được sửa hoặc xóa';

-- Quy ước: không dùng ON DELETE CASCADE; hộ ngừng quản lý chỉ đổi trạng thái.
