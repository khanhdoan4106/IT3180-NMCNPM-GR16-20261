# UAT – BlueMoon trước khi phát hành v1.0.0

Tên tệp giữ từ kế hoạch ban đầu có hai lần UAT; nhóm bỏ lần 1 ở
[họp 13/12/2026](../meeting-notes/2026-12-13-sprint-review-4.md), nên dự án chỉ
có một lần UAT, ngày 15/12/2026.

Kiểm chấp nhận theo vai người dùng, mỗi kịch bản là một luồng nghiệp vụ trọn
vẹn, phủ AC-001 đến AC-100 (34 story của v1.0). Biên bản ở cuối tài liệu.

## Cách chạy

- Mã nguồn: `main` tại `00223dc` (đã gồm `df856ed` và #180).
- CSDL: `bluemoon_uat` trên MySQL 8.0 tạm ở cổng 3399; tài khoản ứng dụng chỉ
  có `SELECT, INSERT, UPDATE` như [setup.md mục 3](../setup.md).
- Kịch bản do **một chương trình điều khiển giao diện JavaFX thật** thực hiện
  (đăng nhập, bấm menu, điền ô, bấm nút, đọc bảng và thông báo), đối chiếu thêm
  với CSDL. Đây không phải người bấm chuột: cảm nhận khi dùng, máy in, hộp
  thoại lưu tệp của Windows và máy thật nằm ở mục "Bước Khánh chạy tay".
- Ảnh chụp 1366×768 trong `anh/uat-lan-2/`, chụp từ nội dung cửa sổ ứng dụng.
- Bước K1–K8 chạy ngày 15/12/2026 trên `main` `af7438a` (đã gồm #185–#188), do
  Khanh Doan bấm trên giao diện thật qua điều khiển máy, in ra Microsoft Print
  to PDF, lưu Excel qua hộp thoại thật. Ảnh K1–K8 chụp cửa sổ ứng dụng
  (cao khoảng 1220 px khi phóng to, không đúng 768 px vì ứng dụng tự đặt chiều
  cao). Mẫu PDF, Excel giữ ở `mau-uat-lan-2/`.

## Chuẩn bị (để chạy lại)

Dựng một CSDL riêng rồi nạp lần lượt ba tệp. Chạy trong `mysql` bằng tài khoản
quản trị MySQL, **không** nạp vào CSDL đang dùng:

```sql
CREATE DATABASE bluemoon_uat CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE bluemoon_uat;
SOURCE database/schema.sql;
SOURCE database/seed.sql;
SOURCE database/uat-du-lieu.sql;
```

Sau đó trỏ `config/db.properties` vào `bluemoon_uat`. Chạy xong đổi lại.

| Tài khoản | Mật khẩu (chỉ cho CSDL thử) | Vai trò |
|---|---|---|
| `admin` | `Admin@123` | Quản trị viên |
| `thuquy1` | `Thuquy@123` | Thủ quỹ |
| `thuquy2` | `Thuquy@123` | Thủ quỹ |

Hệ thống có hai vai trò (`docs/design/phan-quyen.md`). Việc của tổ trưởng,
kế toán do Quản trị viên và Thủ quỹ làm.

Dữ liệu sau khi nạp: 15 hộ ở các tòa A, B, C, kiot, penthouse (14 đang ở);
nhân khẩu có chủ hộ, tạm trú, tạm vắng, người đã chuyển đi; hai phí bắt buộc,
ba quỹ tự nguyện (một quỹ đã đóng); ba tháng trước đã chốt công nợ, tháng này
chưa; `A1205`, `B0201`, `C0901` (đã chuyển đi) nợ ba tháng, `B0202` nợ hai,
`A0101`, `A0601` nợ một.

## A. Hộ mới chuyển đến

Vai: Quản trị viên.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| A01 | Mở ứng dụng, chưa đăng nhập | Chỉ có màn đăng nhập, không vào được chức năng nào | AC-059, AC-070 | Đạt. Kết nối được CSDL, không có menu [ảnh](anh/uat-lan-2/A01-dang-nhap.png) |
| A02 | Đăng nhập `admin` | Vào Trang chính | AC-057 | Đạt |
| A03 | Hộ gia đình: để trống, bấm Lưu hộ gia đình | Báo các ô còn thiếu, không lưu | AC-003 | Đạt [ảnh](anh/uat-lan-2/A03-thieu-truong.png) |
| A04 | Thêm hộ với mã `A0101` đã có | Báo mã căn hộ đã tồn tại, không lưu | AC-004 | Đạt |
| A05 | Thêm hộ `B0804`, tầng 8, 72,50 m², chủ hộ Phan Văn Đức | Hộ hiện trong danh sách, đúng diện tích | AC-001, AC-002 | Đạt [ảnh](anh/uat-lan-2/A05-them-ho.png) |
| A06 | Nhân khẩu: thêm Lê Thị Hạnh, quan hệ Vợ/Chồng | Lưu vào hộ, hộ có 2 người, đúng quan hệ | AC-005, AC-006 | Đạt [ảnh](anh/uat-lan-2/A06-nhan-khau.png) |
| A07 | Mở ô Quan hệ khi thêm người vào hộ đã có chủ hộ | Không thêm được chủ hộ thứ hai | AC-007 | Đạt. Ô chỉ có Vợ/Chồng, Con, Bố/Mẹ, Khác |
| A08 | Thêm người trùng số CCCD | Cảnh báo trùng CCCD, không lưu | AC-008 | Đạt [ảnh](anh/uat-lan-2/A08-trung-cccd.png) |
| A09 | Thêm Trần Văn Lâm, loại cư trú Tạm trú, từ hôm nay đến 6 tháng sau | Lưu được, hiện loại Tạm trú | AC-005, AC-009 | Đạt |
| A10 | Tạm trú, tạm vắng: tạm vắng cho chủ hộ, để trống ngày | Báo lỗi, không lưu | AC-010 | Đạt |
| A11 | Nhập đến ngày trước từ ngày | Từ chối | AC-011 | Đạt [ảnh](anh/uat-lan-2/A11-ngay-sai.png) |
| A12 | Sửa lại ngày, ghi nơi đến và lý do, lưu | Đợt tạm vắng được lưu, trạng thái cư trú cập nhật | AC-009 | Đạt [ảnh](anh/uat-lan-2/A12-tam-vang.png) |
| A13 | Nhân khẩu: mở Lịch sử biến động hộ `B0804` | Có đủ dòng chuyển đến, tạm trú, tạm vắng; thao tác bị từ chối không ghi dòng nào | AC-076, AC-077, AC-078 | Đạt. 5 dòng: 3 chuyển đến, 1 tạm trú, 1 tạm vắng [ảnh](anh/uat-lan-2/A13-lich-su.png) |

## B. Đổi chủ hộ, chuyển đi, lịch sử biến động

Vai: Quản trị viên.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| B01 | Hộ `A0101`: Đổi chủ hộ sang Bùi Thị Ngọc | Ngọc thành chủ hộ, chủ hộ cũ đổi quan hệ; hộ có đúng một chủ hộ | AC-073 | Đạt [ảnh](anh/uat-lan-2/B01-doi-chu-ho.png) [ảnh](anh/uat-lan-2/B01-sau-doi.png) |
| B02 | Hộ `A0102` chỉ có một người: bấm Đổi chủ hộ | Từ chối, hướng dẫn đánh dấu cả hộ chuyển đi | AC-074 | Đạt |
| B03 | Hộ `A0203` có người đã chuyển đi: mở danh sách chọn chủ hộ mới | Không chọn được người đã chuyển đi | AC-075 | Đạt |
| B04 | Đánh dấu Đặng Gia Huy chuyển đi, xác nhận | Người chuyển sang Đã chuyển đi, có dòng lịch sử | AC-076 | Đạt |
| B05 | Đánh dấu cả hộ `A0304` chuyển đi | Hộ và thành viên chuyển đi, mỗi người một dòng lịch sử | AC-076 | Đạt [ảnh](anh/uat-lan-2/B05-ho-chuyen-di.png) |
| B06 | Mở Lịch sử biến động hộ `A0101` | Mới nhất ở trên, không sửa, không xóa được | AC-076, AC-079 | Đạt [ảnh](anh/uat-lan-2/B06-lich-su.png) |

## C. Đầu tháng: khoản thu, đơn giá, chốt công nợ, thông báo phí

Vai: Quản trị viên.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| C01 | Xem Trang chính khi tháng này chưa thu | Đã thu tháng này bằng 0 đ, nhắc chốt công nợ | AC-047 | Đạt [ảnh](anh/uat-lan-2/C01-trang-chinh-dau-thang.png) |
| C02 | Danh mục khoản thu: đặt phí dịch vụ 20.000 đ/m² | Cảnh báo ngoài khoảng 2.500–16.500, không lưu | AC-017 | Đạt [ảnh](anh/uat-lan-2/C02-don-gia-ngoai-khoang.png) |
| C03 | Đặt phí quản lý 6.000 đ/m² | Đơn giá mặc định 7.000, thấp hơn bị chặn | AC-016 | Đạt |
| C04 | Đổi phí dịch vụ thành 5.500 đ/m² | Lưu được; tháng đã chốt giữ 5.000 | AC-016, AC-017 | Đạt |
| C05 | Tạo quỹ tự nguyện "Quỹ Trung thu", không nhập số tiền | Quỹ hiện trong danh mục | AC-019, AC-021 | Đạt [ảnh](anh/uat-lan-2/C05-tao-quy.png) |
| C06 | Tạo trùng tên quỹ trong cùng đợt | Báo trùng, không lưu | AC-020 | Đạt |
| C07 | Chốt công nợ tháng này | Tạo khoản phải nộp cho mọi hộ đang ở, bằng diện tích × đơn giá | AC-027, AC-015, AC-018 | Đạt. 28 khoản cho 14 hộ, tổng 14.912.500 đ [ảnh](anh/uat-lan-2/C07-truoc-chot.png) [ảnh](anh/uat-lan-2/C07-chot-cong-no.png) |
| C08 | Chốt lại cùng tháng | Không tạo trùng | AC-028 | Đạt |
| C09 | Tìm `A0601` trong bảng khoản phải nộp | 75,5 m²: dịch vụ 415.250 đ, quản lý 528.500 đ | AC-015, AC-018 | Đạt [ảnh](anh/uat-lan-2/C09-khoan-phai-nop.png) |
| C10 | Thông báo phí: xem trước thông báo hộ `B0201` | Liệt kê khoản tháng này và nợ tháng trước, có số tiền | AC-044 | Đạt [ảnh](anh/uat-lan-2/C10-thong-bao-phi.png) |

## D. Thu tiền: nhiều khoản, quỹ tự nguyện, hình thức, biên lai

Vai: Thủ quỹ (`thuquy1`).

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| D01 | Đăng nhập Thủ quỹ, xem menu | Chỉ có chức năng thu phí, tra cứu và tài khoản của mình | AC-060 | Đạt. Trang chính, Chốt công nợ, Thu phí, Phiếu thu, Báo cáo thu, Tài khoản [ảnh](anh/uat-lan-2/D01-menu-thu-quy.png) |
| D02 | Tra cứu phí căn `B0202` | Hiện hộ và các khoản chưa đóng trong dưới 3 giây | AC-030, AC-032 | Đạt. Dưới 1 giây, 6 khoản chưa đóng [ảnh](anh/uat-lan-2/D02-tra-cuu.png) |
| D03 | Tra cứu mã `Z9999` | Báo "Không tìm thấy phòng" | AC-031 | Đạt |
| D04 | Thu khoản bắt buộc hộ `B0202`: chọn 2 khoản, chưa chọn hình thức, bấm Xác nhận thu | Báo chưa chọn hình thức, không lập phiếu | AC-038 | Đạt [ảnh](anh/uat-lan-2/D04-thieu-hinh-thuc.png) |
| D05 | Chọn Chuyển khoản, xác nhận thu | Chỉ thu 2 khoản đã chọn; lưu hình thức, người thu, thời điểm | AC-034, AC-036, AC-037 | Đạt. `PT-2026-00033`, còn 4 khoản [ảnh](anh/uat-lan-2/D05-thu-mot-phan.png) |
| D06 | Hộ `B0201`: Thu tất cả, thêm 70.000 đ quỹ, Tiền mặt | Thu toàn bộ, công nợ về 0, tổng cộng đúng, có ngày thu | AC-033, AC-035, AC-036 | Đạt. 3.222.500 đ [ảnh](anh/uat-lan-2/D06-thu-tat-ca-va-quy.png) |
| D07 | Đóng góp tự nguyện hộ `A0102`: gõ 50.000, 0, 123.000 cho ba quỹ | Lưu riêng từng quỹ, đúng số; 0 đ hiện "Không đóng", khác "Chưa thu" | AC-022, AC-023, AC-024 | Đạt [ảnh](anh/uat-lan-2/D07-dong-gop.png) |
| D08 | Phiếu thu: xem trước biên lai của `B0201` | Có số biên lai, hộ, khoản, số tiền, ngày thu, người thu | AC-039 | Đạt [ảnh](anh/uat-lan-2/D08-bien-lai.png) |
| D09 | Đóng góp hộ `A0203`: **dán** 80000 vào ô số tiền (chuột phải, Dán) | "Tổng lần này" cập nhật 80.000 đ | AC-024 | **Không đạt** ([#183](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/183)). Tổng vẫn là 0 đ [ảnh](anh/uat-lan-2/D09-dan-so-tien.png) |

## E. Thu nhầm: hủy phiếu trong ngày

Vai: Thủ quỹ, rồi Quản trị viên.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| E01 | `thuquy1` thu nhầm 1 khoản của hộ `B0202` | Lập phiếu, công nợ giảm | AC-034 | Đạt |
| E02 | Phiếu thu: chọn phiếu vừa lập, Hủy phiếu, để trống lý do | Yêu cầu nhập lý do, không hủy | AC-041 | Đạt [ảnh](anh/uat-lan-2/E02-thieu-ly-do.png) |
| E03 | Nhập lý do, xác nhận hủy | Phiếu chuyển Đã hủy, công nợ trở lại, ghi người hủy | AC-041, AC-043 | Đạt. Nợ về đúng 2.205.000 đ [ảnh](anh/uat-lan-2/E03-xac-nhan-huy.png) [ảnh](anh/uat-lan-2/E03-da-huy.png) |
| E04 | Chọn phiếu lập tháng trước | Không hủy được, ghi lý do dưới bảng | AC-042 | Đạt [ảnh](anh/uat-lan-2/E04-phieu-ngay-truoc.png) |
| E05 | `thuquy2` chọn phiếu của `thuquy1` | Không hủy được (phiếu người khác) | AC-041, AC-060 | Đạt [ảnh](anh/uat-lan-2/E05-thu-quy-khac.png) |
| E06 | `admin` xem phiếu đã hủy và Nhật ký | Phiếu vẫn còn, có người hủy, lý do; nhật ký có dòng Hủy phiếu thu | AC-043, AC-068 | Đạt [ảnh](anh/uat-lan-2/E06-nhat-ky-huy.png) |
| E07 | Xem trước biên lai của phiếu đã in một lần | Ghi "BẢN IN LẠI" | AC-040 | Đạt. Số lần in được đặt bằng SQL; in thật xem K1 [ảnh](anh/uat-lan-2/E07-ban-in-lai.png) |

## F. Sửa sai dữ liệu (US-028 đến US-032, US-008)

Vai: Quản trị viên, Thủ quỹ.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| F01 | Sửa hộ `A0102`: tầng, số điện thoại | Cập nhật hộ | AC-080 | Đạt [ảnh](anh/uat-lan-2/F01-sua-ho.png) |
| F02 | Nhập tầng 31, rồi diện tích 0 | Báo đúng ô sai, không lưu | AC-081 | Đạt |
| F02b | Sửa hộ `A0203` không có số điện thoại | Lưu được | AC-080 | Đạt |
| F03 | Đổi diện tích `A0102` 54 → 56 m² | Nhắc tháng đã chốt giữ nguyên số tiền, rồi lưu | AC-082 | Đạt [ảnh](anh/uat-lan-2/F03-nhac-doi-dien-tich.png) |
| F04 | Xem Nhật ký | Có dòng Sửa hộ, giá trị cũ → mới | AC-083, AC-068 | Đạt [ảnh](anh/uat-lan-2/F04-nhat-ky-sua-ho.png) |
| F05 | Sửa họ tên, nghề nghiệp, dân tộc một nhân khẩu | Cập nhật, không thêm dòng lịch sử biến động | AC-084, AC-088 | Đạt |
| F06 | Sửa với CCCD 5 chữ số, CCCD trùng, bỏ trống họ tên | Báo lỗi, không lưu | AC-085 | Đạt [ảnh](anh/uat-lan-2/F06-sua-nhan-khau-loi.png) |
| F07 | Sửa quan hệ của người thường, rồi của chủ hộ | Không đổi thành Chủ hộ được; quan hệ chủ hộ bị khóa | AC-086 | Đạt |
| F08 | Xem Nhật ký sau khi sửa nhân khẩu | Có dòng Sửa nhân khẩu, giá trị cũ → mới | AC-088 | Đạt |
| F09 | Sửa đợt tạm vắng của Hoàng Văn Nam (đợt chưa có số giấy, nơi đến): đổi Đến ngày, bấm Lưu thay đổi | Cập nhật đợt; không đổi được người của đợt | AC-094, AC-096 | **Không đạt** ([#182](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/182)). Người bị khóa (đúng), nhưng bấm Lưu không có gì xảy ra [ảnh](anh/uat-lan-2/F09-sua-dot.png) [ảnh](anh/uat-lan-2/F09-bam-luu-khong-phan-ung.png) |
| F09b | Điền thêm Số giấy, Nơi đến, Lý do rồi lưu (đường vòng) | Cập nhật đợt, báo cáo đổi theo | AC-094 | Đạt |
| F10 | Sửa đợt: đến ngày trước từ ngày; bỏ trống ngày; đổi sang Tạm trú | Báo lỗi, không lưu; đợt tạm trú không ghi được nơi đến | AC-095 | Đạt. Ô Nơi đến bị khóa khi chọn Tạm trú |
| F10b | Sửa đợt khác, nhập số giấy đã dùng | Báo số giấy trùng | AC-095 | Đạt |
| F11 | Xem Nhật ký và Lịch sử biến động | Có dòng Sửa tạm trú, tạm vắng; lịch sử hiện ngày mới | AC-097 | Đạt |
| F12 | Sửa tên, ghi chú "Quỹ Trung thu" | Danh mục và màn Đóng góp theo tên mới | AC-089 | Đạt |
| F13 | Sửa quỹ: đến ngày trước từ ngày; đặt tên trùng | Báo đúng lỗi, không lưu | AC-090 | Đạt |
| F14 | Quỹ đã có đóng góp: rút đến ngày về trước phiếu gần nhất, đổi từ ngày | Không cho, phiếu đã lập giữ nguyên | AC-091 | Đạt [ảnh](anh/uat-lan-2/F14-quy-da-co-dong-gop.png) |
| F15 | Đóng khoản quỹ, xác nhận | Không còn ở màn Đóng góp, vẫn có trong Thống kê | AC-092 | Đạt [ảnh](anh/uat-lan-2/F15-dong-khoan.png) |
| F16 | Mở lại khoản | Quỹ đang thu trở lại | AC-092 | Đạt |
| F17 | Xem Nhật ký; chọn khoản Phí dịch vụ | Có dòng sửa, đóng, mở lại; khoản bắt buộc không sửa, đóng được | AC-093 | Đạt [ảnh](anh/uat-lan-2/F17-khoan-bat-buoc.png) |
| F18 | Thủ quỹ: Chốt công nợ, sửa số tiền khoản chưa thu của `A1205` | Lưu số mới kèm ghi chú | AC-025 | Đạt [ảnh](anh/uat-lan-2/F18-sua-so-tien.png) |
| F19 | Sửa số tiền khoản đã thu của `B0201` | Từ chối, yêu cầu hủy phiếu thu trước | AC-026 | Đạt [ảnh](anh/uat-lan-2/F19-khoan-da-thu.png) |

## G. Báo cáo: tổng thu, nợ đọng, theo khoản, Excel, nhân khẩu

Vai: Quản trị viên.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| G01 | Trang chính sau khi đã thu | Tổng đã thu trong tháng bằng tổng phiếu chưa hủy | AC-046 | Đạt. 4.475.500 đ [ảnh](anh/uat-lan-2/G01-trang-chinh.png) |
| G02 | Hộ nợ đọng | Chỉ hộ nợ từ 3 tháng; có mã, chủ hộ, số tháng, tổng nợ | AC-048, AC-049 | Đạt. `A1205` 4 tháng, `C0901` 3 tháng [ảnh](anh/uat-lan-2/G02-no-dong.png) |
| G03 | Báo cáo thu tháng này, Xuất Excel | Bảng đủ phiếu; tệp có cột theo từng khoản, tổng cộng | AC-050 | Đạt. 3 phiếu; hộp thoại lưu đóng bằng Hủy, tệp kiểm qua cùng hàm ghi Excel [ảnh](anh/uat-lan-2/G03-bao-cao-thu.png) |
| G04 | Xem ô tháng của Báo cáo thu | Ngày tháng theo dạng Việt Nam như mọi màn khác | AC-050 | **Không đạt** ([#184](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/184)). Hiện `12/1/2026` (tháng/ngày/năm) [ảnh](anh/uat-lan-2/G03-bao-cao-thu.png) |
| G05 | Chọn tháng không có phiếu, Xuất Excel | Báo không có dữ liệu | AC-051 | Đạt [ảnh](anh/uat-lan-2/G04-thang-trong.png) |
| G06 | Thống kê Phí dịch vụ tháng này | Tổng đã thu của khoản đó | AC-052 | Đạt. 357.500 đ [ảnh](anh/uat-lan-2/G05-thong-ke-phi.png) |
| G07 | Thống kê quỹ chưa có giao dịch | Tổng bằng 0 | AC-053 | Đạt [ảnh](anh/uat-lan-2/G06-thong-ke-bang-0.png) |
| G08 | Báo cáo nhân khẩu: Tạm vắng hôm nay | Họ tên, căn hộ, thời gian tạm vắng | AC-012 | Đạt [ảnh](anh/uat-lan-2/G07-tam-vang.png) |
| G09 | Xuất Excel, xem trước bản in tạm vắng | Tệp và bản in đủ cột | AC-014 | Đạt. Có hộp xem trước; in thật xem K4 [ảnh](anh/uat-lan-2/G08-xem-truoc-in.png) |
| G10 | Lập báo cáo tạm vắng cho ngày không có ai | Báo không có dữ liệu, không xuất được | AC-013 | Đạt [ảnh](anh/uat-lan-2/G09-khong-du-lieu.png) |
| G11 | Tạm trú hôm nay, xuất Excel | Họ tên, ngày sinh, CCCD, căn hộ, nơi thường trú, từ, đến, lý do, số giấy | AC-098, AC-100 | Đạt [ảnh](anh/uat-lan-2/G10-tam-tru.png) |
| G12 | Tạm trú cho ngày không có ai | Báo không có dữ liệu, không tạo tệp | AC-099 | Đạt |
| G13 | Thông báo phí hộ đã đóng đủ (`B0201`) | Báo không có khoản cần đóng | AC-045 | Đạt [ảnh](anh/uat-lan-2/G12-khong-co-khoan.png) |
| G14 | Danh mục khoản thu: tính phí cho 75,5 m² | Phí từng loại và tổng đúng | AC-015, AC-016, AC-018 | Đạt. 415.250 + 528.500 = 943.750 đ [ảnh](anh/uat-lan-2/G13-tinh-phi.png) |

## H. Hệ thống: tài khoản, phân quyền, nhật ký, sao lưu – khôi phục

Vai: Quản trị viên, Thủ quỹ.

| Bước | Thao tác | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|
| H01 | Đăng nhập sai mật khẩu, tên không tồn tại | Từ chối, không vào được | AC-058 | Đạt [ảnh](anh/uat-lan-2/H01-sai-mat-khau.png) |
| H02 | Đăng nhập `admin`, xem menu | Đủ 15 mục, có Tài khoản và Nhật ký | AC-061 | Đạt |
| H03 | Tạo tài khoản mật khẩu 3 ký tự | Báo mật khẩu quá ngắn | AC-056 | Đạt [ảnh](anh/uat-lan-2/H03-mat-khau-ngan.png) |
| H04 | Tạo `thuquy3`, vai trò Thủ quỹ | Tạo được, mật khẩu lưu dạng băm | AC-054 | Đạt [ảnh](anh/uat-lan-2/H04-tao-tai-khoan.png) |
| H05 | Tạo lại tên `thuquy3` | Báo tên đã có người dùng | AC-055 | Đạt |
| H06 | Đăng nhập `thuquy3`, xem Trang chính | Chỉ chức năng của Thủ quỹ, không có lối tắt quản lý cư dân | AC-060, AC-062, AC-087 | Đạt [ảnh](anh/uat-lan-2/H06-trang-chinh-thu-quy.png) |
| H07 | Mở Tài khoản bằng Thủ quỹ | Chỉ có tab tài khoản của mình | AC-060, AC-062 | Đạt [ảnh](anh/uat-lan-2/H07-tai-khoan-thu-quy.png) |
| H08 | Đổi mật khẩu với mật khẩu cũ sai | Từ chối | AC-064 | Đạt |
| H09 | Đổi mật khẩu đúng, đăng nhập lại | Đổi được, vào bằng mật khẩu mới | AC-063, AC-057 | Đạt |
| H10 | Sửa họ tên, số điện thoại | Cập nhật thông tin | AC-065 | Đạt [ảnh](anh/uat-lan-2/H10-sua-thong-tin.png) |
| H11 | `admin` khóa `thuquy3`, thử đăng nhập | Tài khoản khóa không vào được | AC-058, AC-061 | Đạt [ảnh](anh/uat-lan-2/H11-khoa-tai-khoan.png) |
| H12 | Mở khóa, đặt lại mật khẩu, đăng nhập bằng mật khẩu tạm | Vào được | AC-061 | Đạt |
| H13 | Đổi vai trò `thuquy3`; chọn tài khoản của chính mình | Đổi được; không tự đổi vai trò, tự khóa | AC-061 | Đạt [ảnh](anh/uat-lan-2/H13-khong-tu-khoa.png) |
| H14 | Nhật ký thao tác | Theo thời gian, đủ người, nội dung, thời điểm; không sửa, xóa được | AC-068, AC-069 | Đạt. Đủ loại thao tác của các kịch bản trên [ảnh](anh/uat-lan-2/H14-nhat-ky.png) |
| H15 | Thủ quỹ thu một hộ, đếm bước từ màn Thu phí | Tối đa 5 bước | AC-072 | Đạt. 5 bước: chuyển tab, chọn hộ, Thu tất cả, hình thức, Xác nhận [ảnh](anh/uat-lan-2/H15-thu-phi-mac-dinh.png) |
| H16 | Sao lưu `bluemoon_uat` bằng `mysqldump` cùng tham số với `scripts/backup-mysql.ps1` | Tạo được tệp sao lưu | AC-066 | Đạt. Chạy tay lệnh dump; lịch tự động xem K5 |
| H17 | Khôi phục vào CSDL riêng, so sánh | Dữ liệu cư dân và thu phí đủ | AC-067 | Đạt. `CHECKSUM TABLE` 12 bảng khớp, đủ 2 trigger |

## Bước Khánh chạy tay

| Mã | Việc | AC | Cách làm | Kết quả |
|---|---|---|---|---|
| K1 | In biên lai thật, rồi in lại | AC-039, AC-040 | Phiếu thu → chọn phiếu → Xem trước / In biên lai → Chọn máy in và in (có thể chọn Microsoft Print to PDF). In lần hai phải có chữ BẢN IN LẠI. | **Đạt.** Phiếu PT-2026-00033 (8 dòng, 3.392.000 đ) in ra 2 trang A5, "Trang 1/2", "Trang 2/2", tổng tiền chỉ ở trang 2. Lần in 1 không có chữ BẢN IN LẠI; lần in 2 có "BẢN IN LẠI" ở cả hai trang, "Số lần in" đổi 1 thành 2. Phiếu ngắn PT-2026-00032 (2 dòng) 1 trang. Phiếu đã hủy PT-2026-00034 có chữ "ĐÃ HỦY" ở xem trước và PDF. In ra Microsoft Print to PDF, chưa thử máy in giấy. [lần 1](mau-uat-lan-2/K1-bien-lai-lan-1.pdf), [lần 2](mau-uat-lan-2/K1-bien-lai-lan-2-ban-in-lai.pdf), [đã hủy](mau-uat-lan-2/K1-bien-lai-da-huy.pdf), [ảnh](anh/uat-lan-2/K1-xem-truoc-ban-in-lai.png). Ghi nhận: cột Tổng tiền của bảng Phiếu thu bị cắt "1.200.00…" ([#191](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/191), sửa ở [#193](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/193)) |
| K2 | In thông báo phí thật, một hộ và tất cả | AC-044 | Thông báo phí → chọn tháng → Xem trước → In; sau đó In cho tất cả. Đếm số trang bằng số hộ còn khoản cần đóng. | **Đạt.** Tháng 11/2026 còn 4 hộ nợ: một hộ (B0201) ra 1 trang A4, 2.340.000 đ; "In cho tất cả" ra 4 trang, mỗi hộ "Trang 1/1". Hộ B0202 cho thêm 24 tháng nợ cũ (dữ liệu thử) ra 3 trang "Trang 1/3" đến "3/3", dòng tiêu đề bảng lặp lại, tổng 28.080.000 đ chỉ ở trang cuối. PDF thông báo phí là ảnh (không chọn được chữ), biên lai A5 thì là chữ. [PDF một hộ](mau-uat-lan-2/K2-thong-bao-phi-mot-ho.pdf), [ảnh](anh/uat-lan-2/K2-xem-truoc-mot-ho.png) |
| K3 | Lưu Excel qua hộp thoại và mở bằng Excel | AC-014, AC-050, AC-100 | Báo cáo thu và Báo cáo nhân khẩu (tạm vắng, tạm trú) → Xuất Excel → lưu ra Desktop → mở, kiểm chữ tiếng Việt và cột. | **Đạt** (đọc lại bằng Apache POI, chưa mở bằng Excel). Cả 4 tệp lưu qua hộp thoại lưu thật của Windows. Báo cáo thu 12/2026: 10 cột (STT, Mã căn hộ, Chủ hộ, Phí dịch vụ, Phí quản lý, Quỹ biển đảo, Quỹ vì người nghèo 2026, Tổng, Ngày thu, Số biên lai), 1 dòng và dòng Tổng cộng; 11/2026: 9 phiếu, 9.618.000 đ. Tạm vắng 9 cột, tạm trú 10 cột. Chữ tiếng Việt đúng. Mọi ô ghi dạng chữ, kể cả tiền (đã ghi ở mục Ghi nhận khác). [báo cáo thu](mau-uat-lan-2/K3-bao-cao-thu-2026-12.xlsx), [tạm vắng](mau-uat-lan-2/K3-tam-vang.xlsx), [tạm trú](mau-uat-lan-2/K3-tam-tru.xlsx) |
| K4 | In báo cáo nhân khẩu nhiều trang | AC-100 | Báo cáo nhân khẩu → Lập báo cáo → In báo cáo → lật trang trong hộp xem trước → In. | **Không đạt trên bản `af7438a`; đã sửa ở [#192](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/192). Chạy lại trên `main` `bc9c2dc` (15/12/2026): xem trước 9 trang đúng, in ra Microsoft Print to PDF được → Đạt.** Xem trước 7 trang, "Trang trước", "Trang sau" chạy đúng. Bản in ra PDF thì tiêu đề, dòng "Ngày báo cáo" và "Trang i/7" thành "...", cột Lý do bị cắt ([#190](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/190)). Bản sửa in lại 7 trang: đủ tiêu đề, ngày, "Trang 1/7" đến "7/7", Lý do xuống dòng đủ. Còn lại: PDF là A4 dọc nhưng nội dung xoay 90° (trang in đặt khổ ngang), chưa rõ do trình điều khiển PDF hay do mã; cần thử máy in giấy. [trước sửa](mau-uat-lan-2/K4-bao-cao-tam-vang-truoc-sua.pdf), [sau sửa](mau-uat-lan-2/K4-bao-cao-tam-vang-sau-sua.pdf), [ảnh](anh/uat-lan-2/K4-in-pdf-sau-sua-trang-1.png) |
| K5 | Sao lưu định kỳ trên máy thật | AC-066 | Theo `docs/backup-restore.md`: chạy `scripts/backup-mysql.ps1`, đăng nhập lại Windows, kiểm tệp trong `C:\BlueMoonBackups` và dòng THANH CONG trong `backup.log`. | **Đạt một phần.** Chạy `scripts/backup-mysql.ps1 -Database bluemoon_uat` thật, thoát mã 0, tạo `bluemoon_uat-20261215-154319.sql` (55.575 B, UTF-8, có chữ tiếng Việt, 12 bảng, 2 trigger). `backup.log` có "BAT DAU" và "THANH CONG"; chạy lần hai trong ngày ghi "BO QUA". Chạy thêm qua `wscript` theo mẫu `start-backup.vbs.example` cũng ra "BO QUA". **Chưa chạy thật:** đăng nhập lại Windows (máy này chưa có lối tắt Startup hay Task Scheduler của BlueMoon) và giữ 7 bản. Dùng tài khoản thử `bluemoon_backup_uat` thay `bluemoon_backup`. Tệp mẫu `.vbs` ghi cứng đường dẫn `C:\Users\Thinkpad\...`, phải sửa theo máy (tài liệu đã nhắc) |
| K6 | Khôi phục bản sao lưu trên máy thật | AC-067 | Theo `docs/backup-restore.md` mục 5: nạp tệp vào CSDL **riêng**, so số hộ, nhân khẩu, phiếu thu. | **Đạt.** Nạp tệp sao lưu vào CSDL riêng `bluemoon_uat_restore`. Số dòng 12 bảng khớp nguồn (tài khoản 3, hộ 15, nhân khẩu 25, tạm trú tạm vắng 78, biến động 28, khoản phí 5, đợt thu 27, phải nộp 138, phiếu thu 34, chi tiết phiếu 74, nhật ký 3...), `CHECKSUM TABLE` khớp cả 12 bảng, đủ 2 trigger. Nạp phải dùng `root`: tài khoản ứng dụng báo lỗi 1419 (cần SUPER khi bật binlog) lúc tạo trigger, đúng như mục 5 của `docs/backup-restore.md` |
| K7 | Hai máy dùng chung CSDL | AC-071 | Máy 1 thêm một hộ; máy 2 bấm Tải lại, phải thấy hộ đó. | **Đạt (mô phỏng trên một máy).** Hai tiến trình ứng dụng cùng đăng nhập quản trị, dùng chung `bluemoon_uat`. Tiến trình 1 thêm hộ B0901; tiến trình 2 bấm "Tải lại" rồi tìm B0901 thì thấy hộ (tầng 9, 68,50 m², Dang Minh Khoi, 1 thành viên, Đang ở). Chưa thử hai máy qua mạng. [tiến trình 1](anh/uat-lan-2/K7-tien-trinh-1-them-ho.png), [tiến trình 2](anh/uat-lan-2/K7-tien-trinh-2-tai-lai.png) |
| K8 | Người lớn tuổi thử thu một hộ | AC-072 | Đưa màn Thu phí, không hướng dẫn thêm; đếm bước và hỏi chữ có đọc rõ không. | **Chờ người dùng thật.** Chưa có người lớn tuổi thử nên không ghi Đạt. Chỉ đo được: thu một hộ từ màn Thu phí tốn 7 cú bấm khi tôi làm (tab Thu khoản bắt buộc, mở ô hộ, chọn hộ, Thu tất cả, mở Hình thức, chọn Tiền mặt, Xác nhận thu) và một lần cuộn, nhiều hơn 5 bước của AC-072/H15, vì H15 gộp mở ô và chọn. Cỡ chữ theo `giao-dien.css`: không có cỡ nào dưới 14 px, chữ nội dung và nút 16 px, nhãn cột 15 px, đúng ui.md. Cần người thật đọc màn Thu phí và nói có đọc rõ không |

## Truy vết AC → bước UAT

| AC | Bước | AC | Bước |
|---|---|---|---|
| AC-001 | A05 | AC-051 | G05 |
| AC-002 | A05 | AC-052 | G06 |
| AC-003 | A03 | AC-053 | G07 |
| AC-004 | A04 | AC-054 | H04 |
| AC-005 | A06, A09 | AC-055 | H05 |
| AC-006 | A06 | AC-056 | H03 |
| AC-007 | A07 | AC-057 | A02, H09 |
| AC-008 | A08 | AC-058 | H01, H11 |
| AC-009 | A09, A12 | AC-059 | A01 |
| AC-010 | A10 | AC-060 | D01, E05, H06, H07 |
| AC-011 | A11 | AC-061 | H02, H11, H12, H13 |
| AC-012 | G08 | AC-062 | H06, H07 |
| AC-013 | G10 | AC-063 | H09 |
| AC-014 | G09, K3 | AC-064 | H08 |
| AC-015 | C07, C09, G14 | AC-065 | H10 |
| AC-016 | C03, C04, G14 | AC-066 | H16, K5 |
| AC-017 | C02, C04 | AC-067 | H17, K6 |
| AC-018 | C07, C09, G14 | AC-068 | E06, F04, H14 |
| AC-019 | C05 | AC-069 | H14 |
| AC-020 | C06 | AC-070 | A01 |
| AC-021 | C05 | AC-071 | K7 |
| AC-022 | D07 | AC-072 | H15, K8 |
| AC-023 | D07 | AC-073 | B01 |
| AC-024 | D07, D09 | AC-074 | B02 |
| AC-025 | F18 | AC-075 | B03 |
| AC-026 | F19 | AC-076 | A13, B04, B05, B06 |
| AC-027 | C07 | AC-077 | A13 |
| AC-028 | C08 | AC-078 | A13 |
| AC-029 | Test tự động ¹ | AC-079 | B06 |
| AC-030 | D02 | AC-080 | F01, F02b |
| AC-031 | D03 | AC-081 | F02 |
| AC-032 | D02 | AC-082 | F03 |
| AC-033 | D06 | AC-083 | F04 |
| AC-034 | D05, E01 | AC-084 | F05 |
| AC-035 | D06 | AC-085 | F06 |
| AC-036 | D05, D06 | AC-086 | F07 |
| AC-037 | D05 | AC-087 | H06 |
| AC-038 | D04 | AC-088 | F05, F08 |
| AC-039 | D08, K1 | AC-089 | F12 |
| AC-040 | E07, K1 | AC-090 | F13 |
| AC-041 | E02, E03, E05 | AC-091 | F14 |
| AC-042 | E04 | AC-092 | F15, F16 |
| AC-043 | E03, E06 | AC-093 | F17 |
| AC-044 | C10, K2 | AC-094 | F09, F09b |
| AC-045 | G13 | AC-095 | F10, F10b |
| AC-046 | G01 | AC-096 | F09 |
| AC-047 | C01 | AC-097 | F11 |
| AC-048 | G02 | AC-098 | G11 |
| AC-049 | G02 | AC-099 | G12 |
| AC-050 | G03, G04, K3 | AC-100 | G11, K3, K4 |

¹ AC-029: Diện tích là ô bắt buộc > 0 nên không tạo được hộ thiếu diện tích qua giao diện; kiểm bằng `ChotCongNoServiceTest.ac029_hoChuaCoDienTichBiBoQuaVaCanhBao`.

## Biên bản UAT

| Mục | Nội dung |
|---|---|
| Ngày | 15/12/2026 |
| Người chạy | Khanh Doan (TV1) |
| Phiên bản | `main` `00223dc` |
| Người chạy tay K1–K8 | Khanh Doan, 15/12/2026, trên `main` `af7438a`, giao diện thật, CSDL `bluemoon_uat` (xem kết quả ở bảng K1–K8) |

| Kịch bản | Số bước | Đạt | Không đạt |
|---|---|---|---|
| A. Hộ mới chuyển đến | 13 | 13 | 0 |
| B. Đổi chủ hộ, chuyển đi, lịch sử biến động | 6 | 6 | 0 |
| C. Đầu tháng: khoản thu, đơn giá, chốt công nợ, thông báo phí | 10 | 10 | 0 |
| D. Thu tiền: nhiều khoản, quỹ tự nguyện, hình thức, biên lai | 9 | 8 | 1 |
| E. Thu nhầm: hủy phiếu trong ngày | 7 | 7 | 0 |
| F. Sửa sai dữ liệu (US-028 đến US-032, US-008) | 22 | 21 | 1 |
| G. Báo cáo: tổng thu, nợ đọng, theo khoản, Excel, nhân khẩu | 14 | 13 | 1 |
| H. Hệ thống: tài khoản, phân quyền, nhật ký, sao lưu – khôi phục | 17 | 17 | 0 |
| **Cộng** | **98** | **95** | **3** |

### Lỗi và PR sửa

| Bước | Lỗi | Mức | AC | Issue | PR sửa |
|---|---|---|---|---|---|
| F09 | Sửa đợt tạm trú, tạm vắng: bấm Lưu thay đổi không có gì xảy ra khi đợt thiếu số giấy, lý do hoặc nơi đến | Chặn | AC-094 | [#182](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/182) | [#185](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/185) |
| D09 | Dán số tiền bằng chuột thì "Tổng lần này" không đổi | Nên sửa | AC-024 | [#183](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/183) | [#186](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/186) |
| G04 | Ô tháng của Báo cáo thu hiện kiểu tháng/ngày/năm | Nên sửa | AC-050 | [#184](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/184) | [#187](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/187) |
| K4 | In báo cáo nhân khẩu ra PDF: tiêu đề, ngày, "Trang i/n" thành "..." | Nên sửa | AC-100 | [#190](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/190) | [#192](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/192) |
| K1 | Bảng Phiếu thu cắt số tiền từ 1.000.000 đ ("1.200.00…") | Nên sửa | AC-034, ui.md | [#191](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/issues/191) | [#193](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/193) |

### Chạy lại trên bản có sửa

Gộp thử ba nhánh sửa ở máy (chưa vào `main`) rồi chạy lại trên CSDL dựng mới:
96 bước do chương trình điều khiển (A–H) đều đạt, gồm F09, D09 và G04. H16, H17
không chạy lại vì ba sửa không đụng CSDL.

### Ghi nhận khác (không tính là lỗi mới)

- Tệp Excel báo cáo thu ghi số tiền dạng chữ (`1.080.000 đ`), không cộng được
  trong Excel. Việc này đã giao TV5 và TV3, không sửa trong lượt này.
- Thủ quỹ mở Thu phí thì đứng ở tab Tra cứu phí; thu một hộ vẫn trong 5 bước
  của AC-072. Có thể cân nhắc sau v1.0.0.
- K4: ngoài lỗi chữ "...", PDF của Microsoft Print to PDF là A4 dọc nhưng nội
  dung xoay 90° do trang in đặt khổ ngang. Chưa tách được do trình điều khiển
  hay do mã; cần thử máy in giấy trước khi phát hành.
- K5: chưa chạy thật việc "đăng nhập lại Windows" và giữ 7 bản sao lưu.
- K7 chạy bằng hai tiến trình trên cùng một máy, không phải hai máy qua mạng.
- K8 chờ người dùng thật. Thu một hộ cần 7 cú bấm khi đếm từng cú, H15 ghi 5 bước.
- Mẫu thông báo phí in ra là ảnh trong PDF (không chọn được chữ); biên lai thì là chữ.
- Hộp lịch của ô tháng ở Báo cáo thu vẫn chữ tiếng Anh ("December", Sun Mon); Báo cáo thu chỉ nạp bảng khi bấm Xuất Excel.
- AC-050 nêu "cột giống mẫu thủ công cũ": nhóm không có mẫu cũ để đối chiếu,
  mới kiểm theo cột ứng dụng đang xuất.

### Kết luận

**Chưa phát hành v1.0.0 từ `af7438a`.** Ba lỗi của lượt chạy trước (#185, #186,
#187) đã vào `main`. Phát hành được sau khi:

1. Đã xong: [#192](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/192), [#193](https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/pull/193) đã vào `main`, K4 chạy lại đạt.
2. Người dùng thật chạy K8 (người lớn tuổi thu một hộ).
3. Chạy K5 phần đăng nhập lại Windows trên máy thật và in thử K4 ra máy in giấy.
