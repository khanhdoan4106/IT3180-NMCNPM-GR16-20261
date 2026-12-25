# Giao diện hoàn thiện: phương án 1 và điểm hay từ phương án 2–4

Bản giao diện chốt, dựng từ [phương án 1](phuong-an-giao-dien-1.md) (nhánh
`feature/giao-dien-phuong-an-1`), đã gộp `main` mới nhất. Quy tắc chung
cập nhật ở [ui.md](ui.md). Ảnh trước (`main`) và sau (nhánh này) ở
[anh/hoan-thien](anh/hoan-thien). Nghiệp vụ, DAO và model không đổi.

## Vì sao chọn phương án 1

So sánh bốn phương án trên 16 màn ở 1440×1024 và 1120×645 (đo tự động cỡ
chữ, tương phản, số nút chính, chữ bị cắt). Phương án 1 được điểm cao nhất
(3,60/5) vì:

- Là mã JavaFX chạy được trên dữ liệu thật, đã qua `mvn verify`. Phương án
  3 (Stitch) và 4 (Gemini) chỉ là HTML tĩnh với số liệu mẫu.
- Giữ đúng bảng màu, cỡ chữ ≥ 14 px, tương phản ≥ 4,5:1 và mỗi màn một nút
  chính như `main`.
- Phương án 2 làm chữ menu bị cắt ("Thống kê theo kho…") trên mọi màn.

Lỗi của phương án 1 lúc so sánh: tiêu đề cột bị cắt, Chốt công nợ cuộn
ngang, Trang chính trống nửa dưới ở 1440×1024. Các lỗi này đã sửa ở dưới.

## Điểm gộp từ các phương án khác

| Điểm | Lấy từ | Làm thế nào trong JavaFX |
|---|---|---|
| Băng nhắc chốt công nợ: biểu tượng, tiêu đề, một dòng giải thích, nút "Mở Chốt công nợ" bên phải | PA4 Gemini (`.alert-banner`) | `hangNhacChot` (lớp `the-nhac`): nền cảnh báo nhạt, vạch cảnh báo 5 px bên trái, biểu tượng `CANH_BAO` (mdiAlertOutline) trong ô trắng. Vẫn là nút chính duy nhất của màn |
| Biểu đồ cột chồng ba màu | PA4 Gemini | Giữ ba chuỗi đã có dữ liệu: Thu đúng hạn, Thu trễ hạn, Còn nợ (giả định 46). **Không có chuỗi "Miễn giảm"** vì ứng dụng không lưu miễn giảm. Biểu đồ giãn hết phần còn lại của trang. Giữ quy tắc biểu đồ: chú giải, tên trục, đơn vị "Triệu đồng" |
| Nhãn trạng thái dạng viên thuốc: bo tròn hẳn, chấm màu, chữ đậm | PA3 Stitch | `.nhan-trang-thai` bo 999, đệm 4 12 4 10, chữ đậm 14, chấm 8 px (`NhanTrangThai`). Tương phản đo lại ở dưới |
| Nhãn ô nhập in đậm | PA2 Midnight Civic | Lớp `nhan-truong` trên mọi nhãn ô nhập (55 nhãn trong `o-form` và các nhãn rời ở Chốt công nợ, Thông báo phí, Thu phí, Báo cáo nhân khẩu, Thống kê theo khoản thu, Nhân khẩu, Tạm trú tạm vắng) |

**Không lấy** những gì ứng dụng không có: trạng thái "Quá hạn", vai trò "Kế
toán trưởng", "định mức tháng", chuỗi "Miễn giảm" và mọi số liệu mẫu trong
các tệp HTML.

Tương phản đo lại (WCAG, tự tính):

| Chữ / nền | Tỷ lệ |
|---|---|
| Nhãn `tot`: `#166534` / `#E6F4EC` | 6,29 |
| Nhãn `canh-bao`: `#8A4B08` / `#FFF3DC` | 6,18 |
| Nhãn `xau`: `#B91C1C` / `#FDECEC` | 5,66 |
| Nhãn `trung-tinh`: `#526077` / `#EEF1F6` | 5,62 |
| Chữ băng nhắc: `#0F172A` / `#FFF3DC` | 16,24 |
| Biểu tượng băng nhắc: `#8A4B08` / trắng | 6,79 |
| Chữ phụ trên dòng rê chuột: `#526077` / `#EEF3FF` | 5,73 |

## Lỗi đã sửa

| Lỗi | Sửa |
|---|---|
| Tiêu đề cột bị cắt ("Ngày chuyển …", "Thành v…" ở Hộ gia đình) | Đệm ngang tiêu đề và ô giảm từ 10 xuống 6 (vẫn thẳng hàng). `CotBang.chuanHoa` đo nhãn tiêu đề sau khi có CSS và nâng `minWidth` của cột cho đủ chữ, áp cho mọi bảng |
| Chốt công nợ cuộn ngang ở 1440×1024 | Cột Chủ hộ, Khoản thu, Ghi chú giãn theo bảng; bề rộng cột cố định giữ như #154. Ở 1440×1024 không còn cuộn ngang |
| Hộ gia đình, Danh mục khoản thu cuộn ngang ở 1440×1024 (cột Trạng thái lọt ra ngoài; `main` cũng bị) | Chỉnh lại bề rộng cột; cột chữ dài có lớp `cot-gian` |
| Chữ trong ô bị cắt "…" (Nhật ký, Báo cáo nhân khẩu, Chốt công nợ) | Cột chữ dài xuống dòng trong ô thay vì rút gọn; vẫn có chú thích khi rê chuột |
| Trang chính trống nửa dưới ở 1440×1024 | Thêm khung "Tác vụ nhanh" (nút mở màn có sẵn, lọc theo vai trò như menu) và cho biểu đồ giãn hết phần còn lại |
| Trang chính bị cắt ở 1120×645 (không cuộn được) | Phần dưới hàng tiêu đề nằm trong khung cuộn như các màn khác |
| Báo cáo nhân khẩu có hai nút chính | "Xuất Excel" thành nút phụ; "Lập báo cáo" là nút chính |
| Tiêu đề trang "Báo cáo nhân khẩu tạm vắng" khác tên menu và đường dẫn | Đổi thành "Báo cáo nhân khẩu"; dòng mô tả vẫn nói rõ tạm vắng |
| Cột biểu đồ Thu phí rộng khoảng 127 px ở 1440 (`categoryGap` cố định 32), vượt 72 px của ui.md | `util/BeRongCot`: cột = min(45% khoảng mốc, 72 px), tính lại khi trục X đổi cỡ; có kiểm thử. Đo được 70,3 px ở 1440, 65,0 px ở 1366 (44% khoảng mốc), 46,6 px ở 1120 (44%) |
| Hộ gia đình, Nhân khẩu, Báo cáo nhân khẩu, Tạm trú, Danh mục khoản thu cuộn ngang ở 1366×768 | Gộp cách tính bề rộng cột của #153 (chữ dài nhất + 18 px, lề ô 6 px). Cột nhận diện đủ chữ, cột chữ tự do rút gọn kèm chú thích, tiêu đề dài xuống hai dòng, lề thân trang 24 px. Báo cáo nhân khẩu giữ đủ cột; in và Excel không đổi. Giữ cách của #156 cho cột chữ tự do (giãn theo bảng, `cot-gian`) thay vì bề rộng cố định của #153, vì bề rộng cố định cộng lại vượt bảng ở 1366 và gây cuộn ngang |
| Ô tìm Hộ gia đình bị nút ép mất gợi ý ở 1120 | Gợi ý "Tìm mã căn hộ, chủ hộ", ô rộng tối thiểu 204 px, hàng nút xuống dòng khi hẹp |
| Ô chữ xuống dòng lệch lên 3 px so với ô một dòng bên cạnh | Lề trên dưới 6 px của ô làm lệch: bỏ lề dọc trong CSS, dùng nhãn của chính ô (`wrapText`), chiều cao đo theo bề rộng cột cộng 2 × 6 px. Đo lại: lệch 0 px. Dòng tối thiểu vẫn 40 px |
| Tên khoản thu bị rút gọn ở Danh mục khoản thu 1366 ("Quỹ vì người n…") | Tên khoản thu, khoản phí, chủ hộ, họ tên là cột nhận diện (`cot-nhan-dien`): không rút gọn, hẹp thì xuống dòng. Thiếu chỗ thì cột chữ tự do (ghi chú, lý do, nơi đến…) co trước (`CotBang.chiaCot`, có kiểm thử). Ở Danh mục 1366 bảng chỉ còn 157 px cho tên khoản khi Ghi chú đã ở mức tối thiểu (bằng tiêu đề), nên "Quỹ vì người nghèo 2026" xuống hai dòng, đủ chữ; ở 1440 một dòng. Rà Thu phí (Tra cứu phí, Đóng góp), Thống kê theo khoản thu, Chốt công nợ: tên khoản, quỹ đủ chữ ở 1366. Báo cáo thu không có cột tên khoản |
| Đóng góp tự nguyện ở 1120×645: lưới quỹ rộng hơn khung, ô "Số tiền lần này" bị che 87 px bên phải | Khung quỹ hẹp hơn 900 px thì ô số tiền xuống hàng riêng dưới mỗi quỹ, có nhãn "Số tiền lần này (đ)"; ô giữ bề rộng, chữ không thu nhỏ. Rộng hơn vẫn một hàng. Kiểm tra tự động trên 16 màn × 3 cỡ (kể cả Thu phí, Chốt công nợ, Danh mục khoản thu, Tài khoản): không ô nhập, nút, ô chọn nào vượt mép khung hoặc vùng cuộn |
| Màu cột "Thu trễ hạn", "Còn nợ" viết cứng trong CSS | Đưa vào biến `.root` `-mau-thu-tre-han`, `-mau-con-no`; chú giải theo cùng biến, màu không đổi |

Menu trái giữ 296 px.

## Cải tiến thêm

- **Lưới form 3 cột → 2 cột:** lớp tiện ích `util/LuoiForm` (có
  `LuoiFormTest`). Lưới `luoi-form` ba cột hẹp hơn 900 px thì xếp lại hai
  cột, giữ thứ tự đọc. Ở 1120×645 các form Hộ gia đình, Nhân khẩu, Tạm
  trú tạm vắng là hai cột, ở 1440×1024 là ba cột.
- **Áp quy tắc chung ở một chỗ:** `util/GiaoDienChung` duyệt màn vừa nạp
  trong `DieuHuong` (kể cả nội dung khung cuộn và tab), gọi
  `CotBang.chuanHoa` cho mọi bảng và `LuoiForm` cho mọi lưới form ba cột.
- **Bảng ít dòng:** bảng hiện hết dòng mà còn thừa chỗ thì thấp lại vừa
  các dòng (ít nhất 3 dòng để đủ chỗ câu báo trống); khung chứa bảng không
  giãn thêm. Dòng trống phía dưới nền trơn, không kẻ sọc. Thêm câu báo
  trống cho bảng Danh mục khoản thu ("Chưa có khoản thu nào.").
- **Rê chuột và tiêu điểm bàn phím:** ô nhập đậm viền khi rê chuột; ô
  đánh dấu có viền tiêu điểm; tab đang chọn có khung tiêu điểm khi thanh tab
  có tiêu điểm; dòng bảng có tiêu điểm viền trong 2 px. Mọi tiêu điểm vẽ
  bằng lớp nền hoặc viền ngoài nên không đổi cỡ phần tử.
- **Chữ hiển thị:** câu lỗi in ấn và chọn nhân khẩu nói rõ cách sửa (vd
  "Không tìm thấy máy in. Hãy bật máy in hoặc cài máy in PDF trong Windows
  rồi bấm in lại."). Tiền vẫn theo dạng "1.250.000 đ".

## Kiểm tra

Chụp 16 màn ở 1440×1024, 1366×768 và 1120×645 bằng lớp chụp tạm (không
commit), dùng CSDL có sẵn chỉ đọc. Băng "Chưa chốt" chụp bằng cách hiện băng
trong bộ nhớ, không ghi CSDL. Màn có bảng dưới form chụp thêm một ảnh cuộn
xuống bảng.

| Tiêu chí | `main` | Nhánh này |
|---|---|---|
| Chữ bị cắt "…" ở cột nhận diện | 3 lần chụp (Báo cáo nhân khẩu 1120, Nhật ký cả hai cỡ) | 0 (chỉ cột chữ tự do rút gọn, có chú thích) |
| Chữ dưới 14 px | 0 | 0 |
| Tương phản thấp nhất | 5,44:1 | 5,44:1 |
| Màn có hơn một nút chính | 2 lần chụp (Báo cáo nhân khẩu) | 0 |
| Cuộn ngang ở 1440×1024 | 2 màn (Hộ gia đình, Danh mục khoản thu) | 0 |
| Cuộn ngang ở 1366×768 | chưa đo | 0 |
| Cột biểu đồ rộng nhất | ~127 px (#156 trước khi sửa) | 70,3 px |
| Ô xuống dòng lệch dọc so với ô bên cạnh | 3 px (#156 trước khi sửa) | 0 px |
| Tên khoản thu, quỹ bị rút gọn ở 1366×768 | chưa đo | 0 |
| Ô nhập, nút bị che (vượt mép khung) | chưa đo | 0 trên 48 lần chụp ở 1366 và 1120 |
| `mvn -q verify` | qua | qua, 346 kiểm thử, 0 lỗi checkstyle |

## Ảnh trước / sau

| Màn | Trước (`main`) | Sau |
|---|---|---|
| Đăng nhập 1120×645 | ![](anh/hoan-thien/01-dang-nhap-1120x645-truoc.png) | ![](anh/hoan-thien/01-dang-nhap-1120x645-sau.png) |
| Trang chính 1440×1024 | ![](anh/hoan-thien/02-trang-chinh-1440x1024-truoc.png) | ![](anh/hoan-thien/02-trang-chinh-1440x1024-sau.png) |
| Trang chính, tháng chưa chốt | ![](anh/hoan-thien/03-trang-chinh-chua-chot-1440x1024-truoc.png) | ![](anh/hoan-thien/03-trang-chinh-chua-chot-1440x1024-sau.png) |
| Hộ gia đình 1440×1024 | ![](anh/hoan-thien/04-ho-gia-dinh-1440x1024-truoc.png) | ![](anh/hoan-thien/04-ho-gia-dinh-1440x1024-sau.png) |
| Nhân khẩu 1120×645 | ![](anh/hoan-thien/05-nhan-khau-1120x645-truoc.png) | ![](anh/hoan-thien/05-nhan-khau-1120x645-sau.png) |
| Thu phí 1120×645 | ![](anh/hoan-thien/06-thu-phi-1120x645-truoc.png) | ![](anh/hoan-thien/06-thu-phi-1120x645-sau.png) |
| Chốt công nợ 1120×645 | ![](anh/hoan-thien/07-chot-cong-no-1120x645-truoc.png) | ![](anh/hoan-thien/07-chot-cong-no-1120x645-sau.png) |
| Tài khoản 1120×645 | ![](anh/hoan-thien/08-tai-khoan-1120x645-truoc.png) | ![](anh/hoan-thien/08-tai-khoan-1120x645-sau.png) |

Ảnh 1366×768 (chỉ có bản sau):

| Màn | Ảnh |
|---|---|
| Trang chính, cuộn tới biểu đồ | ![](anh/hoan-thien/09-trang-chinh-1366x768-sau.png) |
| Hộ gia đình, cuộn tới bảng | ![](anh/hoan-thien/10-ho-gia-dinh-1366x768-sau.png) |
| Nhân khẩu, cuộn tới bảng | ![](anh/hoan-thien/11-nhan-khau-1366x768-sau.png) |
| Báo cáo nhân khẩu | ![](anh/hoan-thien/12-bao-cao-nhan-khau-1366x768-sau.png) |
| Nhật ký (ô xuống dòng căn giữa dọc) | ![](anh/hoan-thien/13-nhat-ky-1366x768-sau.png) |
| Danh mục khoản thu, tên khoản đủ chữ | ![](anh/hoan-thien/14-danh-muc-khoan-thu-1366x768-sau.png) |
| Đóng góp tự nguyện | ![](anh/hoan-thien/16-dong-gop-1366x768-sau.png) |
| Thống kê theo khoản thu, chọn quỹ tên dài nhất | ![](anh/hoan-thien/18-thong-ke-khoan-thu-1366x768-sau.png) |
| Tra cứu phí, bảng khoản phí | ![](anh/hoan-thien/19-tra-cuu-phi-1366x768-sau.png) |

Ảnh 1120×645 thêm: [Danh mục khoản thu](anh/hoan-thien/15-danh-muc-khoan-thu-1120x645-sau.png), [Đóng góp](anh/hoan-thien/17-dong-gop-1120x645-sau.png).

## Chưa làm

- Ở 1120×645 các bảng nhiều cột vẫn cuộn ngang (Hộ gia đình, Nhân khẩu,
  Tạm trú tạm vắng, Báo cáo nhân khẩu, Danh mục khoản thu, Chốt công nợ,
  Thông báo phí, Thu phí, Nhật ký): bảng chỉ rộng khoảng 700 px, nên giữ cột
  nhận diện đủ chữ và cho cuộn ngang thay vì cắt chữ.
- CSDL thử chỉ có 6 hộ, 11 nhân khẩu, nên chưa thử chữ dài (họ tên, địa
  chỉ dài hơn 166 px, ghi chú nhiều dòng).
- Khi chạy, JavaFX vẫn ghi một cảnh báo CSS có từ trước ("String cannot be
  cast to Paint" ở quy tắc `.table-row-cell`); `main` cũng có, màu hiển thị
  không bị ảnh hưởng.

## Đồng bộ màn v2 với v1

Hai màn Phương tiện, Nhập thu hộ (tên lúc đó) làm ở v2.0.0 được chỉnh cho cùng kiểu với
các màn v1, cùng lúc sửa vài chỗ còn mang kiểu mặc định của JavaFX. Bố cục,
màu, phông giữ nguyên. Chụp trên dữ liệu thử, ảnh ở
[anh/dong-bo-v2](anh/dong-bo-v2).

| Chỗ | Trước | Sau |
|---|---|---|
| Phương tiện 1366×768: menu có biểu tượng, lọc khi gõ, nhãn "Đang gửi" màu xanh | ![](anh/dong-bo-v2/01-phuong-tien-1366-truoc.png) | ![](anh/dong-bo-v2/01-phuong-tien-1366-sau.png) |
| Phương tiện 1120×645: bảng không còn cuộn ngang | ![](anh/dong-bo-v2/02-phuong-tien-danh-sach-1120-truoc.png) | ![](anh/dong-bo-v2/02-phuong-tien-danh-sach-1120-sau.png) |
| Hộp thoại Ngừng gửi | ![](anh/dong-bo-v2/03-hop-ngung-gui-1366-truoc.png) | ![](anh/dong-bo-v2/03-hop-ngung-gui-1366-sau.png) |
| Nhập thu hộ (tên lúc đó) 1120×645: mô tả tệp có ví dụ | ![](anh/dong-bo-v2/04-nhap-thu-ho-1120-truoc.png) | ![](anh/dong-bo-v2/04-nhap-thu-ho-1120-sau.png) |
| Phiếu thu 1366×768: hết cuộn ngang | ![](anh/dong-bo-v2/05-phieu-thu-1366-truoc.png) | ![](anh/dong-bo-v2/05-phieu-thu-1366-sau.png) |
| Báo cáo thu 1366×768: chọn tháng, "Xuất Excel" ở hàng tiêu đề | ![](anh/dong-bo-v2/06-bao-cao-thu-1366-truoc.png) | ![](anh/dong-bo-v2/06-bao-cao-thu-1366-sau.png) |
| Báo cáo thu 1120×645, Thủ quỹ | ![](anh/dong-bo-v2/07-bao-cao-thu-thu-quy-1120-truoc.png) | ![](anh/dong-bo-v2/07-bao-cao-thu-thu-quy-1120-sau.png) |
| Danh mục khoản thu 1366×768: hết cuộn ngang | ![](anh/dong-bo-v2/08-danh-muc-khoan-thu-1366-truoc.png) | ![](anh/dong-bo-v2/08-danh-muc-khoan-thu-1366-sau.png) |
| Nhân khẩu 1366×768: hết cuộn ngang | ![](anh/dong-bo-v2/09-nhan-khau-1366-truoc.png) | ![](anh/dong-bo-v2/09-nhan-khau-1366-sau.png) |
| Hộ nợ đọng: "Tải lại" là nút phụ | ![](anh/dong-bo-v2/10-no-dong-1366-truoc.png) | ![](anh/dong-bo-v2/10-no-dong-1366-sau.png) |
| Hộp hỏi xác nhận | ![](anh/dong-bo-v2/11-hop-xac-nhan-1366-truoc.png) | ![](anh/dong-bo-v2/11-hop-xac-nhan-1366-sau.png) |
| Xem trước biên lai (nội dung in không đổi) | ![](anh/dong-bo-v2/12-hop-bien-lai-1366-truoc.png) | ![](anh/dong-bo-v2/12-hop-bien-lai-1366-sau.png) |
| Sửa số tiền phải nộp | ![](anh/dong-bo-v2/13-hop-sua-so-tien-1366-truoc.png) | ![](anh/dong-bo-v2/13-hop-sua-so-tien-1366-sau.png) |

## Bảng, nút bấm, chữ hiển thị

Sửa ở CSS và tiện ích dùng chung (`CotBang`, `GiaoDienChung`, `HopThoai`) để
màn v1 và v2 đổi cùng lúc. Bố cục, màu, phông giữ nguyên. Quy tắc ghi ở
[ui.md](ui.md).

| Chỗ | Trước | Sau |
|---|---|---|
| Hộ gia đình: danh sách cao hơn, ngày không bị cắt, có số hộ và dòng gợi ý | ![](anh/dong-bo-v2/14-ho-gia-dinh-danh-sach-1366-truoc.png) | ![](anh/dong-bo-v2/14-ho-gia-dinh-danh-sach-1366-sau.png) |
| Phương tiện: nút Ngừng gửi tách xa, có dòng gợi ý | ![](anh/dong-bo-v2/15-phuong-tien-danh-sach-1366-truoc.png) | ![](anh/dong-bo-v2/15-phuong-tien-danh-sach-1366-sau.png) |
| Danh mục khoản thu: đơn giá căn phải, đủ chữ | ![](anh/dong-bo-v2/16-danh-muc-danh-sach-1366-truoc.png) | ![](anh/dong-bo-v2/16-danh-muc-danh-sach-1366-sau.png) |
| Chốt công nợ: mô tả ngắn, thứ tự nút | ![](anh/dong-bo-v2/17-chot-cong-no-1366-truoc.png) | ![](anh/dong-bo-v2/17-chot-cong-no-1366-sau.png) |
| Phiếu thu: nút tắt đọc được, trạng thái ở cột cuối | ![](anh/dong-bo-v2/18-phieu-thu-1366-truoc.png) | ![](anh/dong-bo-v2/18-phieu-thu-1366-sau.png) |
| Thu khoản bắt buộc: còn một nút chính | ![](anh/dong-bo-v2/19-thu-khoan-1366-truoc.png) | ![](anh/dong-bo-v2/19-thu-khoan-1366-sau.png) |
| Hộ nợ đọng: câu mô tả ngắn, cột vừa nội dung | ![](anh/dong-bo-v2/20-no-dong-1366-truoc.png) | ![](anh/dong-bo-v2/20-no-dong-1366-sau.png) |
| Thống kê: tên nút, dấu bắt buộc | ![](anh/dong-bo-v2/21-thong-ke-1366-truoc.png) | ![](anh/dong-bo-v2/21-thong-ke-1366-sau.png) |
| Trang chính 1120×645: thẻ không vỡ dòng | ![](anh/dong-bo-v2/22-trang-chinh-1120-truoc.png) | ![](anh/dong-bo-v2/22-trang-chinh-1120-sau.png) |
| Ngừng gửi: nút an toàn được chọn sẵn | ![](anh/dong-bo-v2/23-hop-ngung-gui-1366-truoc.png) | ![](anh/dong-bo-v2/23-hop-ngung-gui-1366-sau.png) |
| Tạo tài khoản: dấu bắt buộc | ![](anh/dong-bo-v2/24-tao-tai-khoan-1366-truoc.png) | ![](anh/dong-bo-v2/24-tao-tai-khoan-1366-sau.png) |

Màn Phiếu thu lúc viết tài liệu này còn là trang tạm, nay đã có (US-013, US-014):
xem, in biên lai, hủy phiếu, xem [ảnh](../anh/huong-dan-su-dung/phieu-thu.png).
