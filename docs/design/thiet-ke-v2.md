# Thiết kế v2.0: phí gửi xe, thu hộ điện nước internet

Bản thiết kế cho US-024 (AC-101 – AC-109) và US-025 (AC-110 – AC-116), dựa
trên giả định 62–72 trong
[11-chot-va-gia-dinh.md](../requirements/11-chot-va-gia-dinh.md). **Chưa có
mã nguồn; `schema.sql` chưa đổi.** Làm sau v1.0.0.

## 1. Ý chính

Cả hai loại phí đều sinh ra dòng `phai_nop` của một tháng đã chốt. Nhờ vậy
tra cứu phí, thu tiền, biên lai, hủy phiếu, thông báo phí, sửa khoản phải
nộp, nợ đọng, thống kê và báo cáo dùng lại đường đi hiện có; chỉ khác ở chỗ
**tạo** khoản phải nộp.

## 2. Thay đổi CSDL

Bản nháp: [migration_v2.sql](migration_v2.sql), chưa chạy.

| Bảng | Thay đổi | Lý do |
|---|---|---|
| `phuong_tien` (mới) | hộ, loại, biển số, ngày bắt đầu, ngày ngừng; cột sinh chặn trùng biển số đang gửi | AC-101 – AC-105 |
| `khoan_phi` | `cach_tinh` thêm `THEO_XE_MAY`, `THEO_O_TO`, `THU_HO`; nới hai CHECK; thêm 5 khoản | đơn giá gửi xe nằm ở danh mục; thu hộ không có đơn giá |
| `phai_nop` | thêm `so_luong` (mặc định 1) | số xe lúc chốt, in lên biên lai |
| `nhat_ky` | thêm 4 mã vào `chk_nky_thao_tac` | mục 3 |

Không cần bảng riêng cho khoản thu hộ. Với khoản thu hộ, `don_gia` bằng
`so_tien`; `dien_tich` vẫn chép diện tích hộ như khoản khác.

## 3. Mã nhật ký mới

| Mã | Sự kiện |
|---|---|
| `THEM_PHUONG_TIEN` | Đăng ký phương tiện |
| `SUA_PHUONG_TIEN` | Sửa phương tiện |
| `NGUNG_PHUONG_TIEN` | Ngừng gửi phương tiện |
| `NHAP_THU_HO` | Nhập một tệp thu hộ (số khoản, tổng tiền, tên tệp) |

Xe bị ngừng do hộ chuyển đi ghi chung trong nội dung `HO_CHUYEN_DI`. Enum
`ThaoTac` phải thêm đủ bốn hằng (`ThaoTacTest` đối chiếu).

## 4. Màn hình

| Màn hình (`ManHinh`) | Nhóm menu, vị trí | Quản trị viên | Thủ quỹ | Nội dung |
|---|---|---|---|---|
| Phương tiện (`PHUONG_TIEN`) | Hộ gia đình, sau "Tạm trú, tạm vắng" | Có | Không | Tìm theo biển số, căn hộ; thêm, sửa, ngừng; xe đã ngừng xem được |
| Nhập thu hộ (`NHAP_THU_HO`) | Khoản thu, sau "Chốt công nợ" | Có | Không | Chọn tệp CSV; bảng xem trước từng dòng và lỗi; nút "Nhập" chỉ bật khi không còn lỗi |

Màn hình đang có cần đổi:

| Màn hình, lớp | Thay đổi |
|---|---|
| Danh mục khoản thu | Hiện khoản gửi xe (sửa đơn giá, đơn vị đ/xe/tháng) và khoản thu hộ (không có đơn giá) |
| Chốt công nợ | Tính xe theo giả định 62, ghi `so_luong`; **không** tự tạo khoản `THU_HO` |
| Hộ gia đình (chuyển đi) | Ngừng xe của hộ trong cùng giao dịch |
| Biên lai, thông báo phí | Ghi số xe cạnh tên khoản khi là khoản gửi xe |
| Enum `CachTinh` | Thêm ba giá trị; chỗ nào coi khoản bắt buộc là "theo diện tích" phải rà lại |

Thu phí, Phiếu thu, Hộ nợ đọng, Thống kê, Báo cáo thu không đổi (giả định
72); Báo cáo thu tự thêm cột theo tên khoản.

## 5. Tệp CSV thu hộ

```csv
ma_can_ho,loai_dich_vu,ky,so_tien
A0601,DIEN,12/2027,452000
A0601,NUOC,12/2027,118000
A0602,INTERNET,12/2027,220000
```

Không kết nối hệ thống ngoài; tệp do Ban quản trị tự nhận từ nhà cung cấp.

## 6. Thứ tự làm đề xuất

1. Migration và enum, `schema.sql`, test trên CSDL tạm.
2. US-024: màn Phương tiện, rồi phần tính khi chốt công nợ.
3. US-025: đọc và kiểm tra tệp (test đơn vị), rồi ghi và màn hình.
