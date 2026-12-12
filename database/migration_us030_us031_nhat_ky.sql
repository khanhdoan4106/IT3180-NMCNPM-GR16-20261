-- Chạy đúng một lần bằng root trên CSDL dựng trước US-030: thêm hai mã nhật
-- ký SUA_KHOAN_TU_NGUYEN (US-030) và SUA_TAM_TRU_TAM_VANG (US-031). Dữ liệu
-- nhật ký đang có được giữ nguyên. CSDL mới dựng từ schema.sql không cần chạy.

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
        'SUA_THONG_TIN_TAI_KHOAN', 'DOI_MAT_KHAU'
    ));
