# Chạy thử v2.0: phí gửi xe, thu hộ

Kiểm AC-101 – AC-119 trên giao diện trước khi phát hành v2.0.0, ngày
21/12/2026.

## Cách chạy

- Mã nguồn: nhánh `release/v2.0.0`, gồm `v2` (#198, #207, #209), `main`
  (#205, #206) và các chỗ sửa ở mục "Lỗi tìm thấy".
- CSDL riêng trên MySQL 8.0, nạp `schema.sql`, `seed.sql`,
  `uat-du-lieu.sql`; tài khoản ứng dụng chỉ có `SELECT, INSERT, UPDATE`.
- Một chương trình điều khiển giao diện JavaFX thật (đăng nhập, bấm menu,
  điền ô, bấm nút, đọc bảng và thông báo), đối chiếu với CSDL. Chạy trên
  Linux với JavaFX 11; hộp thoại chọn tệp của Windows và máy in chưa kiểm.
- Tệp CSV: `thu-ho-mau.csv`, `thu-ho-dong-sai.csv` trong
  `src/test/resources/thu-ho/`, và một tệp ba dòng đúng.

## Kết quả

23 bước, đều đạt sau khi sửa lỗi.

| AC | Kiểm gì | Kết quả |
|---|---|---|
| AC-101 | Đăng ký `29b1-123.45` cho B0202 | Đạt, lưu thành `29B112345` [ảnh](anh/uat-v2/phuong-tien.png) |
| AC-102 | Đăng ký lại biển đang gửi cho hộ khác | Đạt, báo biển đang được B0202 gửi |
| AC-103 | Bỏ trống biển số, nhập `ABC` | Đạt, báo lỗi và không lưu |
| AC-104 | Sửa biển số | Đạt |
| AC-105 | Ngừng gửi xe của PH01; đăng ký lại biển `29H155555` đã ngừng cho hộ khác | Đạt, xe còn trong danh sách với trạng thái Đã ngừng, biển đăng ký lại được |
| Giả định 67 | Hộ chuyển đi thì ngừng xe | Bằng test tự động (`PhuongTienDaoJdbcIT`) |
| AC-106 | Chốt 12/2026: A0601 hai xe máy, một ô tô; B0202 một xe máy; PH01 ngừng ngày 21/12; A1205 ngừng từ 15/11 | Đạt: 140.000 đ và 1.200.000 đ; 70.000 đ; 1.200.000 đ; không tính [ảnh](anh/uat-v2/chot-cong-no.png) |
| AC-107 | Đổi đơn giá xe máy thành 80.000 đ sau khi chốt | Đạt, tháng 12/2026 giữ 70.000 đ |
| AC-108 | Thông báo phí, thu tiền, biên lai, hủy phiếu | Đạt, ghi số xe [thông báo](anh/uat-v2/thong-bao-phi.png), [biên lai](anh/uat-v2/bien-lai.png) |
| AC-109 | Nhật ký đăng ký, sửa, ngừng; quyền | Đạt, mỗi thao tác một dòng; Thủ quỹ không thấy menu |
| AC-110, AC-111 | Xem trước tệp có bảy dòng sai | Đạt, nêu đủ dòng 3 – 9 kèm lý do, chưa ghi gì [ảnh](anh/uat-v2/nhap-thu-ho-tep-sai.png) |
| AC-111 | Tệp có kỳ chưa chốt | Đạt, không cho nhập |
| AC-112 | Kiểm tra lại tệp vừa nhập | Đạt, cả ba dòng báo đã nhập trước đó |
| AC-113 | Nhập tệp ba dòng, 830.000 đ | Đạt, ba khoản và một dòng nhật ký [ảnh](anh/uat-v2/nhap-thu-ho-da-nhap.png) |
| AC-114 | Thu tất cả, biên lai, hủy phiếu có khoản thu hộ | Đạt, hủy xong khoản trở lại chưa đóng |
| AC-115 | Sửa tiền điện 512.000 đ thành 333.000 đ | Đạt; khoản đã thu bị chặn bằng test tự động (`ThuHoDaoJdbcIT`) |
| AC-116 | Thủ quỹ | Đạt, thu được khoản thu hộ, không thấy Nhập thu hộ |
| AC-117 | Phiếu 3.583.000 đ có 431.000 đ thu hộ | Đạt, "Đã thu tháng này" là 3.152.000 đ [ảnh](anh/uat-v2/trang-chinh.png) |
| AC-118 | Báo cáo thu có mục "Thu hộ" | Màn mở được; nội dung tệp Excel kiểm bằng test tự động (`ThuHoThongKeVaBaoCaoTest`) |
| AC-119 | Hộ nợ đọng của B0201 | Đạt, 3.340.000 đ, trong đó thu hộ 220.000 đ [ảnh](anh/uat-v2/no-dong.png) |

## Lỗi tìm thấy, đã sửa trước khi phát hành

| Chỗ | Lỗi |
|---|---|
| Thông báo phí in cho cư dân | Tiền điện thu hộ ghi "75,50 m² × 512.000 đ"; phí gửi xe ghi "1.200.000 đ đ/xe/tháng" |
| Chốt công nợ | Khoản thu hộ hiện đơn giá "512.000 đ/m²"; đơn giá gửi ô tô bị cắt "…" |
| Danh mục khoản thu | Câu báo đổi đơn giá ghi "80.000 đđ/xe/tháng" |
| `database/uat-du-lieu.sql` | Không nạp được trên CSDL v2.0 |

## Nâng cấp CSDL

Dựng CSDL v1.0.0 (`schema.sql`, `seed.sql`, `uat-du-lieu.sql` của tag
`v1.0.0`) rồi chạy `migration_v2.sql`: 90 khoản phải nộp (45.090.000 đ) và
32 phiếu thu giữ nguyên; lược đồ khớp CSDL dựng mới từ `schema.sql` của
v2.0.
