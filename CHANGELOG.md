# Nhật ký thay đổi

Mọi thay đổi đáng chú ý của dự án được ghi ở đây, theo
[Keep a Changelog](https://keepachangelog.com/vi/1.1.0/).

## [Chưa phát hành]

### Thêm

- Lời giải thích gom vào nút (?), báo xong việc bằng một thẻ nổi tự ẩn sau 5 giây
  (`ThanhCongNoi`). "Cập nhật lúc" nay là gợi ý khi rê chuột vào nút "Tải lại".
- Giao diện, bản in, Excel dùng tên dễ hiểu hơn: "tiền điện, nước, internet" thay
  "thu hộ", "số tiền ban đầu" thay "tiền gốc", "Ghi nhận chuyển đi" thay "Đánh dấu
  chuyển đi", "nhân khẩu" thay "thành viên". Tên lưu trong CSDL và tệp CSV giữ nguyên.
- Màu dịu và cùng một nghĩa ở mọi màn: đỏ chỉ cho việc gấp nhất của màn, cam cho
  phần còn nợ và việc sắp tới hạn, xanh dương cho phần đã thu; trạng thái bình
  thường là chữ thường. Cột tỷ lệ có thanh tiến độ, số tháng nợ là nhãn màu.
- Trang chính: biểu đồ Đã thu và còn nợ, biểu đồ Tỷ lệ thu của 6 tháng; tháng chưa
  chốt ghi rõ; rê chuột thấy đủ phải thu, đã thu, còn nợ; bấm một tháng để mở
  Thống kê theo khoản thu ở tháng đó.
- Thẻ Còn nợ ghi phần thu hộ nằm trong đó, vì biểu đồ không tính thu hộ.
- Biểu đồ vẽ lại một kiểu: cột mảnh cạnh nhau có số trên đầu, đường mượt không vượt
  số thật, đủ hai trục; chuyển khoản màu xanh ngọc (`BieuDoTruc`).
- Mã căn hộ là thẻ nhỏ; loại xe, loại cư trú, loại khoản, hình thức thanh toán có
  biểu tượng nhỏ; nút chính có biểu tượng; bảng trống có hình.
- Nút đang tắt: rê chuột vào để xem vì sao, thay cho dòng chữ ở chân khung
  (`KhungNut`). Lưu ý dài gom vào dấu (!) cạnh nút liên quan.
- Hộ nợ đọng: hai số Nợ từ 3 tháng, Nợ 1–2 tháng, bấm để lọc.
- Biểu đồ ở Thống kê theo khoản thu (đã thu và còn nợ từng khoản, bấm để chọn),
  Báo cáo thu (thu theo tuần, cộng dồn trong tháng). Cửa sổ nhỏ thì thu gọn, có nút "Hiện biểu đồ".
- Nhân khẩu: dấu (!) ở ô Tạm trú cho biết ai chưa có đợt còn hạn và vì sao, bấm để
  chỉ xem những người này.
- Thủ quỹ xem và xuất Excel được Hộ nợ đọng (không có số điện thoại của hộ) và
  Thống kê theo khoản thu (giả định 51, 83).
- Trang chính của Thủ quỹ: Tôi đã thu hôm nay, Hộ chưa nộp đủ, bảng Hộ cần thu và
  Phiếu tôi lập gần đây, bấm một dòng để mở đúng hộ, đúng phiếu (giả định 92, 93).
- Trang chính của Quản trị viên: số người đang tạm vắng, tạm trú, bấm để mở danh
  sách.
- Tạm trú, tạm vắng: mở màn là thấy các đợt của cả tòa nhà, đợt sắp hết hạn lên
  đầu, có cột Còn lại; dải số bấm được để lọc, chọn hộ không bắt buộc (giả định
  90).
- Nhân khẩu: mở màn là thấy mọi người đang ở; ô tìm lọc thẳng danh sách, dải số
  Đang ở, Thường trú, Tạm trú, Đang tạm vắng (giả định 81).
- Phiếu thu, Báo cáo thu: tháng này chưa có phiếu thì mở tháng gần nhất có phiếu
  và ghi rõ (giả định 91).
- Thu phí: tab Thu khoản bắt buộc có sẵn danh sách hộ còn nợ để bấm chọn; tab Tra
  cứu phí xếp hộ còn nợ trước, chưa chọn hộ thì hiện công nợ cả tòa nhà.
- Chốt công nợ: tháng chưa chốt thì hiện các tháng đã chốt gần đây, bấm để mở.
- Nhập thu hộ: hiện các tháng đã nhập (số hộ, tổng tiền, đã thu) ở bước chọn tệp.
- Hộ nợ đọng: không hộ nào nợ từ 3 tháng thì ghi số hộ nợ từ 1 tháng kèm nút
  xem.
- Thống kê theo khoản thu: mở màn là thấy mọi khoản bắt buộc của tháng (phải
  thu, đã thu, còn nợ, tỷ lệ); bấm một dòng để xem hộ nào đã nộp, chưa
  nộp. Khoản tự nguyện có số hộ đã đóng góp, trung bình mỗi hộ. Xuất được
  Excel (giả định 77).
- Hộ nợ đọng: chọn mức nợ từ 1, 2, 3 tháng, có số điện thoại, tháng nợ cũ nhất,
  số hộ và tổng nợ, từng khoản còn nợ của hộ đang chọn; xuất được Excel (giả
  định 78).
- Nhật ký thao tác: lọc theo khoảng ngày (mở màn là 30 ngày gần nhất), người
  thực hiện, loại thao tác; tìm trong đối tượng và nội dung không cần dấu; mỗi
  lần hiện 200 dòng, có "Xem thêm"; chọn một dòng để đọc đủ nội dung (giả định
  79).
- Trang chính: thẻ "Còn nợ" (mọi tháng đã chốt, gồm thu hộ), dòng thu hộ dưới
  số đã thu, dòng công nợ có tên tháng ở khung biểu đồ; bấm thẻ hoặc nhấn Enter
  để mở màn liên quan; tác vụ nhanh riêng cho từng vai trò; rê chuột vào cột
  thấy tháng và số tiền đủ (giả định 83, 86).
- Nhắc chốt cả các tháng bị bỏ quên trong 6 tháng gần nhất, nút mở đúng tháng
  (giả định 84).
- Tra cứu phí: nút "Thu tiền hộ này" mở tab thu tiền với hộ đã chọn sẵn.
- Ghi chú của phiếu thu xem lại được ở chi tiết phiếu và cột cuối tệp Excel Báo
  cáo thu (giả định 87).
- Nhân khẩu: nút "Xem chi tiết" cho xem đủ lý lịch, kể cả người đã chuyển đi (giả
  định 88).
- "Cập nhật lúc …" cạnh mọi nút "Tải lại" (giả định 89).
- Chốt công nợ: khoản đã sửa tiền có dấu "Đã sửa" dưới tên khoản, thấy được ở
  cửa sổ nhỏ nhất; chọn dòng thì thấy ai sửa, lúc nào, từ bao nhiêu thành bao
  nhiêu.
- Tạm trú, tạm vắng có cột Số giấy; Quản lý tài khoản có cột Số điện thoại.
- Phiếu thu: chọn tháng, lọc trạng thái và hình thức thanh toán, số biên lai tìm
  trong mọi tháng; có cột Hình thức và khung chi tiết phiếu. Bỏ mức chặn 500
  phiếu, danh sách tải từng phần (giả định 80).
- Báo cáo thu: cột và bộ lọc Hình thức trên màn; tệp Excel thêm cột Hình thức ở
  cuối (giả định 82).
- Báo cáo thu: dòng "Đối chiếu quỹ" của tháng đang chọn gồm Tiền mặt, Chuyển
  khoản, Tổng đã nhận và phần thu hộ trong đó; tệp Excel có mục cùng tên ở
  cuối. Tính từ phiếu chưa hủy, gồm cả thu hộ (`DoiChieuQuy`).
- Thu khoản bắt buộc, Đóng góp tự nguyện: lập phiếu xong có nút "In biên lai"
  cạnh câu báo, mở hộp xem trước như ở màn Phiếu thu (`InBienLai`). Phiếu 0 đ
  không có nút.
- Thông báo phí: in nơi nộp, số tài khoản, điện thoại liên hệ nếu có tệp
  `config/thong-tin-thu-phi.properties` (mẫu kèm theo, xem
  [setup.md](docs/setup.md)). Không có tệp thì không in.
- Dấu * của ô bắt buộc màu đỏ ở mọi màn và hộp thoại (`DauBatBuoc`). Thêm dấu
  * còn thiếu ở màn đăng nhập, Báo cáo nhân khẩu, số tiền cố định của khoản thu,
  CCCD từ 14 tuổi, quan hệ mới của chủ hộ cũ. Quy ước ghi một lần trong hướng
  dẫn sử dụng, không nhắc lại trên từng màn.
- Ô tiền tự thêm dấu chấm hàng nghìn khi gõ; dán "500 000", "500.000 đ" nhận
  đúng, "500k" vẫn báo lỗi (`DinhDangTien`).
- Gõ mã căn hộ hoặc tên chủ hộ ngay trong ô chọn hộ ở Thu khoản, Đóng góp, Nhân
  khẩu, Tạm trú tạm vắng, Phương tiện; chữ không khớp thì coi như chưa chọn hộ
  (`OChonHo`).
- Nút con mắt để xem mật khẩu ở mọi ô mật khẩu (`XemMatKhau`).
- Hỏi "Bỏ thay đổi?" khi chuyển màn, đăng xuất, đóng cửa sổ mà form đang nhập dở
  (`FormNhapDo`).
- Báo cáo thu, Báo cáo nhân khẩu: xuất tệp xong có nút "Mở tệp", "Mở thư mục".
- Biểu tượng BlueMoon cho cửa sổ, thanh tác vụ và `BlueMoon.exe`; số phiên bản ở
  màn đăng nhập.
- Số dòng của danh sách đứng cạnh ô tìm, đang lọc thì ghi "3 trong 14 hộ".
- Nền phía sau tối nhẹ khi mở hộp thoại; danh sách xổ, lịch, nút chính khi rê
  chuột có bóng rất nhẹ (`HopThoai`, `giao-dien.css`).

### Sửa lỗi

- `BlueMoon.exe` mở được khi đường dẫn có chữ tiếng Việt như `Đồ án`; trước đây nhấp
  đúp không thấy gì hiện ra. Cần Windows 10 bản 1903 trở lên (`dong-goi.ps1`).
- `backup-mysql.ps1` in kết quả ra màn hình, có `-Force` để sao lưu lại trong ngày;
  thất bại thì in lỗi và trả mã thoát 1, trước đây im lặng và trả 0.
- [Hướng dẫn sao lưu](docs/backup-restore.md) có mục khôi phục để dùng thật.
- Phí gửi xe: ngừng nhầm rồi đăng ký lại cùng biển số trong tháng không còn bị tính
  hai xe; xe đã hẹn ngày ngừng thì hộ khác chưa đăng ký được trước ngày đó (giả
  định 95, 96).
- Không thêm được nhân khẩu vào hộ vừa chuyển đi ở máy khác. Mất kết nối đúng lúc
  lưu nhân khẩu thì nhắc xem lại danh sách, tránh lưu trùng.
- Máy chủ không trả lời thì báo lỗi sau tối đa 30 giây, cửa sổ không đứng mãi (giả
  định 97).
- Luôn dùng giờ Việt Nam dù Windows đặt múi giờ khác (giả định 98).
- Hỏi lại khi số liệu lạ, chặn khi chắc chắn sai (giả định 94); thêm hộ báo mọi ô
  sai trong một lần.
- Tên gõ dạng Unicode tổ hợp được đổi về dạng dựng sẵn khi lưu, nên tìm thấy ở Nhật ký.
- Cập nhật đơn giá bằng đúng giá cũ thì báo không có thay đổi, không ghi nhật ký.
- Xếp cột chữ theo bảng chữ cái tiếng Việt. Excel ghi ngày là ngày, STT và tỷ lệ
  là số.
- Cửa sổ vừa màn hình nhỏ hơn 1120×645; bảng không còn cuộn ngang, cắt chữ ở bề
  rộng từ 1120 đến 1920.
- Danh mục khoản thu: khoản đang thu đứng trước khoản đã ngừng thu, mở màn chọn sẵn
  khoản đang thu đầu tiên.
- Báo cáo thu, Thông báo phí: không có gì để xuất hoặc in thì nút tắt.
- Nhân khẩu: số CCCD, ngày sinh luôn hiện đủ.
- Sửa hộ: đổi ngày chuyển đến thành ngày trước ngày sinh của chủ hộ thì bị chặn; hộ
  cũ có ngày sai sẵn vẫn sửa được trường khác (giả định 94).
- Nhật ký lập phiếu và sửa đơn giá ghi tên khoản như trên màn hình, ví dụ "Tiền điện".
- Biểu đồ Tỷ lệ thu: đường không chạy qua số phần trăm. Biểu đồ Thu theo tuần: tuần đã
  có tiền thì không ghi "Chưa tới".
- Bấm Hủy ở hộp lưu PDF thì không còn báo lỗi in.
- Nút "Bỏ chọn tất cả" ở Thu phí đang tắt thì nói vì sao. Xếp cột tên đăng nhập đúng
  thứ tự khi có tên kèm chữ số.
- Ô chọn tháng ở mọi màn hiện đủ chữ, ví dụ "Tháng 08/2026".
- Thu khoản bắt buộc, Thống kê theo khoản thu: gợi ý trong ô vừa ô ở cửa sổ nhỏ.
- Menu: viền tiêu điểm chỉ hiện khi đi bằng phím, không còn trông như chọn hai
  mục khi mở màn từ thẻ hoặc tác vụ nhanh.
- Thu phí: hộ không còn nợ thì không báo đỏ; "Thu tất cả", "Xác nhận thu", "Lưu
  đóng góp" chỉ sáng khi có gì để thu, nút tắt có câu nhắc cần làm gì.
- Cửa sổ nhỏ nhất: Phiếu thu, Danh mục khoản thu, Thống kê, Tra cứu phí, Hộ nợ
  đọng, Nhật ký, Quản lý tài khoản thấy danh sách cạnh chi tiết; dòng tổng của
  Thống kê không bị cắt.
- Trang chính ở 1366×768: bốn thẻ một hàng, thấy đủ biểu đồ mà không cuộn.
- Ô tìm ở Hộ gia đình, Phương tiện, Danh mục khoản thu và ô diện tích tính thử
  lọc, tính ngay cả khi dán bằng chuột.
- Nhập thu hộ: dòng lỗi vẫn hiện số tiền có dấu chấm khi đọc được.

- Chốt lại công nợ: câu báo ghi đúng số hộ có khoản mới, không ghi mọi hộ đang
  ở.
- "Thu tất cả" lần nào cũng hỏi trước khi lập phiếu. Trước đây sau một lần đứt
  mạng lúc lưu, các lần bấm sau lập phiếu ngay không hỏi, kể cả với hộ khác.
Các lỗi chọn từ lượt kiểm tra toàn ứng dụng sau v2.0.1; không đổi cấu trúc
CSDL.

- Nhật ký thao tác: chọn ngày trên lịch thì ô đổi ngày và danh sách lọc theo;
  trước đó ô giữ nguyên ngày cũ (`Ngay`).
- Phiếu thu, Nhật ký: bấm "Tải lại" rồi chọn "Tất cả các tháng" hoặc "Mọi người"
  thì danh sách đổi theo; trước đó không có gì xảy ra
  (`GiaoDienChung.napMuc`).
- Danh mục khoản thu: chọn khoản thu hộ thì chỉ đúng chỗ sửa là màn Nhập thu hộ.
- Bỏ trang "Chức năng này đang được xây dựng": mọi mục menu đều có màn thật.
- "Thu tất cả" lập phiếu thật: hỏi lại hộ, số khoản, tổng tiền, hình thức rồi
  lưu, công nợ về 0 (AC-033). Trước đây nút chỉ đánh dấu các khoản (giả định
  85).
- Ba tab Thu phí luôn cùng số liệu: lập phiếu ở tab này thì tab kia đúng ngay
  khi chuyển sang, dữ liệu đang nhập dở còn nguyên. "Tải lại" không còn xóa
  tiền quỹ và khoản đã đánh dấu.
- Tháng đã chốt mà không ai phải nộp ghi "Không có khoản phải nộp", không ghi
  0%.
- Ngày trên thanh đầu và "Ngày thu dự kiến" tự đổi khi sang ngày mới
  (`HomNay`).
- Nút "Bỏ chọn" mờ khi chưa chọn khoản nào; Chốt công nợ ghi cả người chốt; dán
  bằng chuột vào ô tìm ở Tra cứu phí cũng lọc.
- Bảng: bấm tiêu đề cột tiền, đơn giá, diện tích, số xe, số tháng, ngày thì
  xếp theo giá trị, không theo chữ; ô trống luôn ở cuối. Áp dụng cho mọi bảng
  (`CotBang`, `SoSanhO`).
- Trang chính: thẻ "Đã thu tháng này" luôn hiện đủ số tiền, hai thẻ đếm nhường
  chỗ.
- Mọi nhãn thông báo xuống dòng đủ chữ, không còn bị cắt "…" khi cửa sổ thấp.
- In biên lai, thông báo phí, báo cáo nhân khẩu: hủy ở hộp lưu PDF không còn bị
  báo là hỏng máy in và không tính là đã in (`InAn`).
- Chốt công nợ: hỏi lại trước khi chốt, ghi rõ tháng và việc không bỏ chốt
  được; nút mặc định là Hủy.
- Đóng góp tự nguyện: tự cuộn tới câu báo lỗi hoặc thành công.
- Quản lý tài khoản, Tạo tài khoản: ở cửa sổ nhỏ nhất thấy ngay câu kết quả và
  mọi nút; vùng nhập cao hơn, tự cuộn tới ô sai đầu tiên.
- Danh mục khoản thu: gợi ý đơn giá mới theo khoản đang chọn (m², xe máy, ô tô).
- Báo cáo thu: mốc đầu, cuối tháng không còn lệch khi máy đặt múi giờ khác Việt
  Nam.
- Mã căn hộ lưu chữ hoa; kiểm tra trùng không phân biệt chữ hoa, chữ thường.
- Nhật ký: dòng mới của phương tiện và khoản thu tự nguyện ghi mã căn hộ, tên
  hình thức, ngày dd/MM/yyyy, tiền có dấu chấm. Dòng cũ giữ nguyên.
- Ô ngày: ngày không có thật (30/02/1985) báo ngay dưới ô, giữ chữ đã gõ và
  không lưu; trước đây ô lặng lẽ trả về ngày cũ. Áp dụng cho mọi ô ngày
  (`Ngay`, `LoiDuoiO`).
- Hộ gia đình: ngày chuyển đến không được sau hôm nay. Phương tiện: ngày bắt
  đầu gửi sau hôm nay thì hỏi lại. Chốt công nợ: nêu số hộ và mã căn hộ bị bỏ
  qua vì chuyển đến sau tháng chốt.
- Sửa số tiền phải nộp, Phương tiện, Tài khoản của tôi: lưu mà không đổi gì
  thì không ghi CSDL và nhật ký; nhật ký chỉ ghi phần đã đổi.
- Thu khoản bắt buộc: đổi sang hộ khác thì ẩn câu báo và nút In biên lai của
  hộ trước; chọn khoản thì câu lỗi cũ tự mất; "Thu tất cả" cho biết số khoản,
  tổng tiền và bước tiếp theo; tiền quỹ sai thì nêu tên quỹ.
- Tra cứu phí: lọc ngay khi gõ, câu báo ghi "hộ" thay cho "phòng".
- Nhân khẩu: chủ hộ không chuyển đi một mình được thì báo ngay, không hỏi xác
  nhận trước.
- Tổng thu tháng ở Trang chính không còn lệch mốc tháng khi máy đặt múi giờ
  khác Việt Nam.
- Thông báo phí: khoản đã sửa tiền ghi "Đã điều chỉnh, số gốc …" ở cột Chi tiết
  tính; câu nhắc ghi "chậm nhất ngày …"; khoản quá hạn tính tới ngày in ghi
  "Quá hạn", cả ở Tra cứu phí.
- Biên lai A5: chỗ ký cao hơn 2 cm, nên 7 khoản vừa một trang; nhiều trang thì
  trang cuối luôn có ít nhất một khoản đi cùng tổng và chỗ ký (`ChiaTrang`).
- Thông báo phí: ghi "Tổng cần đóng" ngay đầu trang 1; lề và cột gọn lại nên hộ
  nợ ba tháng vẫn vừa một trang; khoản thu hộ ghi "Theo hóa đơn của nhà cung
  cấp".
- Phiếu thu để trống Người nộp thì lưu tên chủ hộ lúc thu (giả định 49). Phiếu
  cũ giữ nguyên.
- Thu khoản, Đóng góp: quên chọn hình thức thanh toán thì báo ngay dưới ô, viền
  đỏ, tự cuộn tới; cạnh tổng tiền có mã căn hộ và tên chủ hộ; ô quỹ báo lỗi
  không còn lệch cột.
- Đổi chủ hộ: không điền sẵn quan hệ mới của chủ hộ cũ; chủ hộ mới chưa đủ 18
  tuổi thì hỏi lại; đổi xong nhắc xem lại quan hệ của các thành viên khác.
- Chốt công nợ: tháng đã chốt thì hộp hỏi nói rõ chỉ thêm khoản còn thiếu; tháng
  cũ thì nói khoản mới tính theo đơn giá hiện nay.
- Phiếu thu, Báo cáo thu: cột Ngày thu hiện đủ giờ phút ở mọi cỡ cửa sổ.
- Báo cáo nhân khẩu in nền trắng; không có ai thì chữ trong bảng khớp câu báo.
- Ô chọn có chữ gợi ý hiện lại gợi ý sau khi lưu xong hoặc nhập lại.
- Hủy phiếu: hộp nhập lý do ghi rõ số phiếu, căn hộ, số tiền.
- Hộ gia đình, Nhân khẩu, Tạm trú tạm vắng, Phương tiện: báo cùng lúc mọi ô
  sai, viền đỏ và câu lỗi ngay dưới từng ô, tự cuộn và đặt con trỏ vào ô sai
  đầu tiên (`LoiDuoiO.hienCacO`). Nhãn CCCD ghi "bắt buộc từ 14 tuổi".
- Cửa sổ 1120×645: Nhật ký đọc đủ cột Nội dung thay đổi, Báo cáo thu đủ cả giờ
  thu, thẻ số liệu ở Trang chính vừa với số tiền dài, câu báo sai mật khẩu
  hiện tại không bị khuất.
- Tạo tài khoản: phóng to cửa sổ thì nút Tạo vẫn nằm ngay dưới form.
- Tra cứu phí: chọn hộ xong tự cuộn tới bảng công nợ; tìm ra hộ đã chuyển đi
  thì thấy ngay câu cảnh báo.
- Bảng: không còn cắt "Đã chuyển đi", "Penthouse", "1.200.000 đ/xe"; tiêu đề
  cột đang xếp chừa chỗ cho mũi tên; ô trống hiện "–" (`CotBang`).
- Mất kết nối MySQL: Báo cáo thu báo lỗi màu đỏ ngay trên màn; câu báo khuyên
  thử lại, chỉ bảo mở lại ứng dụng khi vừa sửa tệp cấu hình.
- Thu phí: mất mạng đúng lúc lưu thì bấm lưu lại không ghi trùng phiếu. Phần
  mềm mở kết nối mới để kiểm phiếu vừa gửi; chưa kiểm được thì báo chưa rõ kèm
  số biên lai và lần bấm sau phải kiểm xong mới lập phiếu mới (`PhieuChuaRo`,
  giả định 76). Đổi hộ hoặc rời màn lúc đó thì nhắc mở màn Phiếu thu để kiểm.
- Thu phí: câu báo khi lưu nói trước tiên phiếu đã lưu, chưa lưu hay chưa rõ,
  không còn nhắc MySQL và tệp cấu hình (`CauBaoThuPhi`).
- Lịch của ô ngày bằng tiếng Việt, tuần bắt đầu từ Thứ Hai, kể cả khi Windows
  đặt tiếng Anh (`Launcher.datNgonNgu`).
- Danh sách xổ, lịch, chữ bôi đen: chữ đậm trên nền xanh nhạt thay cho chữ trắng
  khó đọc; chữ gợi ý trong ô chọn khác hẳn giá trị đã chọn. Nút khi nhấn khác
  khi rê chuột.
- Bảng: cột Từ ngày, Đến ngày, Mã căn hộ, số tiền, số giấy đủ chữ ở mọi màn;
  Chi tiết lỗi khi nhập thu hộ xuống dòng, đọc đủ ở cửa sổ nhỏ.
- Trang chính: tỷ lệ thu không còn đè lên cột biểu đồ.
- Danh mục khoản thu, Thu khoản, Đóng góp, Thống kê, Báo cáo nhân khẩu: lỗi hiện
  ngay dưới ô, viền đỏ, con trỏ về ô sai đầu tiên. Câu báo bỏ trống dùng một
  kiểu "Vui lòng nhập …", "Vui lòng chọn …".
- Không đọc được dữ liệu thì bảng ghi "Chưa tải được dữ liệu…", không còn ghi
  "Chưa có…" (`CotBang.chuaTaiDuoc`).
- Thu phí: câu "Đừng thu tiền lần nữa" vẫn còn sau khi tải lại, tới khi kiểm xong
  phiếu chưa rõ.
- Báo cáo nhân khẩu: bản in chữ 14 px, tối thiểu 12 px, in đủ số giấy, ô trống
  ghi "–"; không có ai thì chỉ báo một lần.
- Hộp Lịch sử biến động vừa cửa sổ 1120×645; hộp Sửa số tiền ghi đủ tên chủ hộ
  dài.

### Thay đổi

- Khoản tự nguyện: "Ngừng thu", "Thu trở lại" thay cho "Đóng khoản", "Mở lại
  khoản"; trạng thái là "Đã ngừng thu".
- Lỗi máy chủ dữ liệu chỉ nói chuyện gì xảy ra và việc cần làm; tên tệp, câu lệnh,
  mã lỗi nằm trong mục "Chi tiết kỹ thuật" thu gọn (`ChiTietKyThuat`).
- Đánh dấu hộ chuyển đi: hộp xác nhận nhắc số xe đang gửi cũng sẽ ngừng gửi.
- Câu chữ toàn ứng dụng theo một quy ước: tiền thì "nộp", "còn nợ"; tên nút, tên màn
  trong “ ”; hộp hỏi, lỗi, bảng trống nói rõ hậu quả và việc cần làm (`CauChuTest`).
  Thông báo phí ghi "Tổng phải nộp".
- Bố cục khung liền ở mọi màn: mỗi việc một khung, danh sách cạnh chi tiết, nút chính và tổng tiền ở thanh
  kết luôn thấy khi cuộn. Quy tắc nghiệp vụ, cách tính gom vào nút (?), điều cần
  lưu ý ở nút (!); chữ có thứ bậc, bỏ tiêu đề viết HOA.
- Hộ gia đình, Nhân khẩu, Tạm trú tạm vắng, Phương tiện, Danh mục khoản thu:
  form mở ra trong cùng khung với danh sách, chia nhóm ô có tiêu đề nhỏ. Phương
  tiện, Tạm trú tạm vắng mở màn là thấy danh sách, form thu gọn sẵn.
- Danh mục khoản thu: đổi đơn giá, tính thử nằm ở phần chi tiết của khoản đang
  chọn, không phải chọn khoản lần nữa.
- Báo cáo thu, Báo cáo nhân khẩu: thanh chọn, dải số tổng, bảng và nút xuất nằm
  trong một khung; cửa sổ hẹp bớt cột trên màn, bản in và tệp Excel vẫn đủ cột.
- Nhập thu hộ: thanh bước, kéo thả tệp, lưu tệp mẫu, lọc dòng hợp lệ và dòng có
  lỗi.
- Thống kê theo khoản thu: bỏ nút "Xem thống kê", chọn khoản hoặc tháng là có
  số ngay.
- Dùng một tên "Khoản thu" ở mọi màn, giấy in và nhật ký mới; dòng nhật ký cũ
  giữ nguyên. Nút in trong ba hộp xem trước cùng tên "In".
- Menu trái: biểu tượng có màu theo nhóm, chữ đậm hơn một nấc, tên nhóm viết
  như câu, mục đang mở nền xanh.
- Báo cáo nhân khẩu: lập xong có dữ liệu thì "In báo cáo" là nút chính.
- Hộ nợ đọng: có cột Trạng thái thay cho chữ "(Đã chuyển đi)" sau tên chủ hộ.
- Biên lai: "BẢN IN LẠI" nằm cạnh tiêu đề nên bản in lại 7 khoản vẫn một trang;
  số tiền tổng cộng thẳng cột tiền.
- Tiêu đề mọi hộp thoại một kiểu (`HopThoai.phanDau`); nhãn "Đã chốt", "Chưa
  chốt" có chấm màu; gạch dưới tab nằm trên đường xám.
- Quản lý tài khoản: phóng to thì khung rộng tối đa 1080. Báo cáo thu ở cửa sổ nhỏ: cột Chủ hộ rộng hơn.
- Tra cứu phí: bỏ nút "Tra cứu" vì danh sách lọc ngay khi gõ; Enter vẫn chạy.
- Hộ gia đình, Nhân khẩu, Danh mục khoản thu: mở màn thấy ngay danh sách, form
  thêm thu gọn sau nút "Thêm hộ gia đình", "Thêm thành viên", "Tạo khoản thu".
  Bấm Sửa thì form tự mở; lưu xong hoặc hủy thì thu lại (`FormThuGon`).
- Sửa số tiền phải nộp: giảm tiền thì bắt buộc ghi lý do (giả định 74).
- Quỹ cố định theo hộ: nhập khác mức quy định thì có dòng nhắc "Mức đề nghị
  50.000 đ/hộ" dưới ô, vẫn lưu được (giả định 23).
- Đóng góp tự nguyện: hình thức thanh toán không đặt sẵn Tiền mặt, phải chọn
  như tab Thu khoản bắt buộc.
- Tài liệu hiện hành ghi thống nhất một lần UAT, ngày 15/12/2026. Biên bản họp
  và mục của các bản đã phát hành giữ nguyên.

## [v2.0.1] – 22/12/2026 – Sửa lỗi, đồng bộ giao diện

Bản vá của v2.0.0, gồm #211 – #217. Không đổi cấu trúc CSDL: từ v2.0.0 không
cần chạy SQL. Ghi chú phát hành: [v2.0.1.md](docs/releases/v2.0.1.md).

### Thêm

- [Hướng dẫn sử dụng](docs/huong-dan-su-dung.md) có ảnh từng màn; README,
  SRS viết lại theo v2.0.0 (#214). Bảng truy vết AC-026, AC-044 – AC-053;
  sơ đồ CSDL, ERD, lớp có Phương tiện; sơ đồ triển khai (#212).
- Trang chính: biểu đồ "Thu phí 6 tháng gần nhất" ghi tỷ lệ thu (%) trên đầu
  cột của mỗi tháng đã chốt, lấy đúng tỷ lệ đã tính (giả định 46); tháng
  chưa chốt không ghi. Trục Y chừa chỗ trên cột cao nhất để chữ không bị cắt
  (#211).
- `scripts/dong-goi.ps1`: đóng gói bản chạy Windows bằng jpackage, có
  `BlueMoon.exe` và Java đi kèm; chỉ kèm `db.properties.example`, không kèm
  tệp cấu hình thật ([setup.md mục 8](docs/setup.md#8-đóng-gói-bản-chạy-trên-windows))
  (#213).
- Kiểm thử: câu báo tháng không có dữ liệu thu và việc từ chối xuất báo cáo
  rỗng (AC-051); test tích hợp Báo cáo thu từ MySQL ra tệp Excel (US-018).
  Chạy nốt chín ca kiểm thử tay còn lại, ảnh ở `docs/testing/anh/bo-sung`
  (#213).

### Thay đổi

Giao diện đồng bộ giữa các màn (#215); bảng, nút bấm, chữ hiển thị (#216).

- Báo cáo thu: chọn tháng bằng danh sách "Tháng MM/yyyy" như màn Chốt công
  nợ, có tháng này và mọi tháng đã có phiếu thu; chọn xong danh sách phiếu
  hiện ngay. "Xuất Excel" lên hàng tiêu đề.
- Phương tiện: lọc ngay khi gõ, bỏ nút "Tìm"; xe vừa lưu luôn hiện trong
  danh sách; lỗi ngày ngừng hiện trong hộp thoại Ngừng gửi.
- Nhập thu hộ: mô tả tệp viết lại, có dòng ví dụ.
- Menu có biểu tượng riêng cho Phương tiện, Nhập thu hộ; mục đang mở tự cuộn
  vào vùng nhìn thấy.
- Hộp thoại, thanh cuộn, nút lịch, ô nhiều dòng dùng kiểu phẳng chung thay
  kiểu mặc định của JavaFX. Tiêu đề cột "Mã căn hộ", ô chọn hộ và chữ gợi ý
  thống nhất giữa các màn. Bản in và tệp Excel không đổi.
- Bảng: thứ tự và bề rộng cột thống nhất, họ tên và tên khoản thu hiện đủ;
  có số dòng, câu báo riêng khi chưa có dữ liệu và khi không tìm thấy; giữ
  dòng đang chọn sau khi lưu, tải lại; nhấp đúp hoặc Enter để sửa ở mọi bảng
  sửa được.
- Nút bấm: mỗi màn hoặc tab một nút chính, nút nguy hiểm tách xa; nút tắt
  đọc được chữ và có dòng gợi ý; hộp hỏi việc không hoàn tác chọn sẵn nút an
  toàn; bấm hai lần liên tiếp chỉ tính một lần.
- Chữ: câu báo nêu rõ việc, đối tượng, số tiền; lỗi nói cách sửa; bỏ viết
  tắt "vd" và từ kỹ thuật; ô bắt buộc đều có dấu "*".

### Sửa

Lỗi tìm thấy ở lần soát cuối (#217); Excel báo cáo thu (#211).

- Thống kê theo khoản thu: đổi tháng thì xóa số của tháng cũ, trước đây tổng
  của tháng cũ vẫn hiện cạnh tháng mới chọn.
- Thêm hộ: không nhận ngày sinh chủ hộ sau ngày hôm nay; mã căn hộ, tên chủ
  hộ, nơi thường trú quá dài thì báo đúng ô thay vì báo lỗi MySQL. Ghi chú
  khoản thu cũng vậy.
- Ô diện tích không nhận kiểu số mũ: "1e2" từng được lưu thành 100 m².
- Báo cáo thu: cột trên màn đổi tên từ "Tổng tiền" thành "Tiền chung cư" vì
  không gồm thu hộ, dòng mô tả chỉ chỗ xem tiền thu hộ. Tệp Excel không đổi.
- Thu khoản bắt buộc: chưa chọn hộ mà bấm "Thu tất cả" thì báo chọn hộ, không
  báo nhầm là hộ đã đóng hết.
- Số điện thoại của hộ kiểm như màn Tài khoản: 10 chữ số, bắt đầu bằng 0, để
  trống được. Chỉ kiểm khi thêm hoặc sửa hộ, dữ liệu cũ giữ nguyên.
- Phiếu thu, Danh mục khoản thu, Nhân khẩu không còn cuộn ngang ở 1366×768.
- Chốt công nợ: đơn giá gửi xe ghi "đ/xe" như đơn giá theo m².
- Excel báo cáo thu: STT, các cột tiền và dòng tổng, kể cả mục "Thu hộ",
  ghi ô kiểu số, hiển thị `#,##0 đ`, cộng và lọc được trong Excel. Mã căn
  hộ, số biên lai, ngày thu vẫn là chữ; bố cục, tiêu đề, thứ tự cột giữ
  nguyên.

## [v2.0.0] – 21/12/2026 – Phí gửi xe, thu hộ

Làm nốt hai story còn lại, US-024 và US-025 (16 SP), đủ 36 trong 36 story.
CSDL đang dùng từ v1.0.0 phải chạy `database/migration_v2.sql` một lần bằng
root ([setup.md mục 7](docs/setup.md#7-nâng-cấp-csdl)).

### Thêm

- US-024 (#205): màn Phương tiện để đăng ký, sửa, ngừng gửi xe máy, ô tô
  theo hộ. Biển số đang gửi không được trùng; xe ngừng gửi không bị xóa. Hộ
  chuyển đi thì xe của hộ tự ngừng.
- US-024 (#207): chốt công nợ tự tính phí gửi xe theo số xe trong tháng,
  mặc định 70.000 đ/xe máy và 1.200.000 đ/ô tô, đổi được đơn giá. Tra cứu,
  thu tiền, biên lai và thông báo phí ghi số xe; nhật ký ghi đăng ký, sửa,
  ngừng gửi.
- US-025 (#209): màn Nhập thu hộ, nhập tệp CSV tiền điện, nước, internet vào
  tháng đã chốt. Xem trước từng dòng; còn dòng sai hoặc trùng thì không nhập
  dòng nào và nêu đủ lý do; nhập trong một giao dịch, có nhật ký.
- US-025 (#206): tiền thu hộ tách khỏi tổng thu tháng, tỷ lệ thu, biểu đồ và
  thống kê theo khoản thu. Báo cáo thu có mục "Thu hộ" riêng; Hộ nợ đọng có
  cột "Trong đó thu hộ".

### Thay đổi

- Nâng phiên bản lên `2.0.0`.

### Sửa

- Thông báo phí in cho cư dân: tiền thu hộ không còn ghi "diện tích × số
  tiền", phí gửi xe không còn thừa chữ "đ".
- Chốt công nợ: khoản thu hộ không còn hiện đơn giá theo m²; đơn giá gửi ô
  tô không bị cắt "…".
- Danh mục khoản thu: đơn giá không còn ghi "đđ/m²", "đđ/xe/tháng".
- `database/uat-du-lieu.sql` nạp được trên CSDL v2.0.

## [v1.0.0] – 15/12/2026 – Tuần chốt

Bản cuối, bàn giao. Gồm 34 trong 36 story; US-024, US-025 để v2.0. UAT lần 2
trên 98 bước đạt 95, ba lỗi đã sửa và chạy lại đạt. CSDL dựng mới từ
`database/schema.sql` đã đủ; CSDL từ v0.4.0 không cần chạy gì thêm.

### Thêm

- US-011 (#172): thu tất cả các khoản bắt buộc còn nợ của hộ bằng một nút,
  hệ thống tự cộng tổng.
- US-012 (#173): chọn tiền mặt hoặc chuyển khoản; phiếu lưu hình thức, người
  thu, thời điểm.
- US-013 (#174): xem trước và in biên lai sau khi thu, in lại ghi "BẢN IN
  LẠI".
- US-014 (#178): hủy phiếu thu lập nhầm trong ngày ở màn Phiếu thu, bắt buộc
  lý do và hỏi xác nhận. Các khoản phải nộp trở lại chưa đóng, đóng góp trong
  phiếu không còn được tính. Quản trị viên hủy được mọi phiếu, Thủ quỹ chỉ
  hủy phiếu mình lập. Phiếu hủy được giữ lại kèm người hủy, thời điểm, lý
  do; biên lai của phiếu đó vẫn xem, in được và ghi "ĐÃ HỦY".
- Màn Phiếu thu: ô tìm theo số biên lai hoặc căn hộ, cột "Người thu"; phiếu
  không hủy được thì nút "Hủy phiếu" mờ và có dòng nói lý do.
- UAT lần 2 (#188): kịch bản 98 bước phủ AC-001 – AC-100, dữ liệu mẫu
  `database/uat-du-lieu.sql`, ảnh chụp và biên bản
  (`docs/testing/uat-lan-2.md`).

### Thay đổi

- Biên lai bỏ dòng "Độc lập - Tự do - Hạnh phúc".
- Nâng phiên bản lên `1.0.0`.

### Sửa

- Sửa đợt tạm trú, tạm vắng: bấm Lưu thay đổi không còn im lặng khi đợt thiếu
  số giấy, lý do hoặc nơi đến (#182, #185).
- Đóng góp tự nguyện: "Tổng lần này" tính lại khi dán số tiền bằng chuột
  (#183, #186).
- Báo cáo thu: ô tháng hiện dd/MM/yyyy (#184, #187).
- Trang chính: số trên trục Y của biểu đồ công nợ viết theo vi-VN (#181).
- Biên lai in nhiều trang: đo chiều cao sau khi áp cỡ chữ, dòng dài không
  còn bị cắt thành "...".
- Test tích hợp mở kết nối theo giờ +07:00 như ứng dụng (#180).

## [v0.4.0] – 14/12/2026 – Sprint 4

Kết thúc Sprint 4 (07/12 – 13/12/2026), phát hành trễ một ngày. Sprint 4 đạt
33/47 SP. US-011 – US-014 chưa có trên `main`, làm trong tuần chốt. CSDL từ
v0.3.0 cần chạy `database/migration_us030_us031_nhat_ky.sql` bằng root.

### Thêm

- US-029 (#160): sửa thông tin nhân khẩu đang ở bằng nút "Sửa" hoặc nhấp đúp
  ở màn Nhân khẩu, dùng chung form với thêm thành viên. Chủ hộ không đổi
  được quan hệ ở đây, người khác không chọn được "Chủ hộ". Nhật ký ghi giá
  trị cũ và mới của từng trường. Form thêm và sửa nhập được đủ bảy trường lý
  lịch (bí danh, nơi sinh, quê quán, nơi làm việc, ngày cấp và nơi cấp CCCD,
  ghi chú) và báo rõ khi một trường dài quá.
- US-031 (#162): sửa đợt tạm trú, tạm vắng của người đang ở bằng nút "Sửa"
  hoặc nhấp đúp ở màn Tạm trú, tạm vắng; người của đợt không đổi. Lịch sử
  biến động đổi theo đợt đã sửa, Nhật ký ghi giá trị cũ và mới. Trùng số
  giấy báo rõ số nào, ở cả thêm và sửa.

- US-030 (#161): sửa tên, thời gian, số tiền cố định, ghi chú của khoản tự
  nguyện đang thu; đóng khoản (có xác nhận) và mở lại ở Danh mục khoản thu.
  Thời gian thu mới phải gồm ngày của mọi phiếu chưa hủy, phiếu đã lập giữ
  nguyên số tiền. Nhật ký thêm hai mã `SUA_KHOAN_TU_NGUYEN` và
  `SUA_TAM_TRU_TAM_VANG`; CSDL dựng trước đó cần chạy
  `database/migration_us030_us031_nhat_ky.sql` (setup.md mục 7).

- US-028 (#159): sửa thông tin hộ đang ở (loại căn hộ, tầng, diện tích, số
  điện thoại, ngày chuyển đến) bằng nút "Sửa" hoặc nhấp đúp ở màn Hộ gia
  đình; mã căn hộ không sửa được. Đổi diện tích của hộ đã chốt công nợ thì
  hỏi lại trước khi lưu, số tiền các tháng đã chốt giữ nguyên. Đổi ngày
  chuyển đến thì dòng "chuyển đến" cùng hộ trong Lịch sử biến động đổi ngày
  theo, trong cùng giao dịch (giả định 60). Nhật ký ghi
  giá trị cũ và mới của từng trường. Thêm và sửa hộ báo rõ khi diện tích
  quá 9.999,99 m², quá hai chữ số lẻ hoặc số điện thoại quá 15 ký tự.
- US-032 (#163): Báo cáo nhân khẩu có thêm loại "Tạm trú" (mặc định vẫn là
  "Tạm vắng"): danh sách người đang tạm trú tại ngày chọn kèm nơi thường
  trú, số giấy; xuất Excel và in. In cả hai loại đều xem trước từng trang,
  chữ dài xuống dòng trong ô thay vì bị cắt.
- #167: kiểm thử đo thời gian Tra cứu phí, Hộ nợ đọng, Thống kê theo khoản
  thu, Báo cáo thu trên dữ liệu 500 hộ, 12 tháng; đều phải dưới 3 giây
  (NFR-005).

- US-019 (#148): màn Thống kê theo khoản thu cho Quản trị viên; chọn khoản thu,
  chọn tháng đã chốt với khoản bắt buộc hoặc xem theo khoảng thu của quỹ
  tự nguyện; hiển thị tổng tiền từ các phiếu chưa hủy, không có giao dịch
  thì tổng bằng 0 đ.

- US-018 (#147): màn Báo cáo thu cho Quản trị viên và Thủ quỹ; chọn tháng,
  xem trước danh sách phiếu chưa hủy và xuất sổ thu Excel gồm STT, mã căn hộ,
  chủ hộ, từng khoản/quỹ, tổng, ngày thu, số biên lai và dòng tổng cuối.
  Tháng không có giao dịch thì thông báo, không tạo tệp.

- US-017 (#146): màn Hộ nợ đọng liệt kê các hộ còn khoản bắt buộc chưa thu
  trong ít nhất ba tháng đã chốt; hiển thị mã căn hộ, chủ hộ, số tháng nợ
  và tổng tiền nợ. Bao gồm cả hộ đã chuyển đi, không tính khoản đã thu
  hoặc khoản đã điều chỉnh về 0 đ.
- US-016 (#142, TV5 Huy làm sớm phần Sprint 4): Trang chính có tỷ lệ thu
  công nợ của tháng hiện tại (giả định 24) và biểu đồ "Thu phí 6 tháng gần
  nhất" theo công nợ từng tháng đã chốt, chia Thu đúng hạn, Thu trễ hạn,
  Còn nợ (giả định 46); tháng chưa chốt ghi "Chưa chốt". Không cần nâng cấp
  CSDL.
- US-008 (AC-026, #140): từ chối sửa số tiền khoản phải nộp nếu khoản đã
  thuộc một phiếu thu còn hiệu lực (`phai_nop_da_thu`), báo rõ số biên lai
  và yêu cầu hủy phiếu thu trước; sau khi phiếu bị hủy mới sửa lại được.
- US-015 (#141): màn Thông báo phí (nhóm Khoản thu, chỉ Quản trị viên):
  chọn tháng đã chốt công nợ, tìm hộ theo mã căn hộ hoặc chủ hộ (có tùy
  chọn hiện hộ đã chuyển đi), xem trước và in thông báo từng trang theo hộ
  gồm các khoản của tháng, khoản các tháng trước chưa đóng và tổng cần
  đóng (giả định 27, 35; bỏ qua khoản đã thu hoặc 0 đ). Hộ không còn khoản
  cần đóng sẽ báo lỗi khi in (AC-045); "In cho tất cả" chỉ gồm hộ đang ở
  còn khoản cần đóng. Không cần nâng cấp CSDL.

### Thay đổi

- #170 (TV4 Đạt): thiết kế Figma Sprint 3–4, 8 màn 17–24 (thu tiền, biên lai,
  hủy phiếu, thông báo phí, tổng thu tháng, lọc nợ, thống kê khoản thu, xuất
  báo cáo), cập nhật `figma-link.md`.
- Tài liệu (#157): thêm US-028 – US-032 (sửa hộ, sửa nhân khẩu, sửa và đóng
  khoản thu tự nguyện, sửa đợt tạm trú/tạm vắng, danh sách tạm trú),
  AC-080 – AC-100, giả định 53 – 59 và test case; backlog thêm 12 SP cho
  tuần chốt.
- #168: `backup-restore.md` chuyển sang tiếng Việt; `figma-link.md` ghi giao
  diện ứng dụng là chuẩn (quyết định 02/12).
- Bắt đầu Sprint 4 (#144): nâng phiên bản lên `0.4.0-SNAPSHOT`; README ghi v0.3.0
  đã phát hành, Sprint 4 đang làm.
- Tài liệu (#155): Product Backlog và SRS khớp `main` sau Sprint 4
  (US-008 AC-026, US-015, US-016 – US-019 đã có); giả định 44, 47, 48,
  `nhat-ky-thao-tac.md` và mục 7 SRS ghi rõ v1.0 chưa có sửa hộ, sửa nhân
  khẩu và bảy trường nhân khẩu bổ sung chưa nhập trên giao diện (hạn chế,
  không đổi yêu cầu); lược đồ dbml thêm `SUA_THONG_TIN_TAI_KHOAN`,
  `DOI_MAT_KHAU` cho khớp `schema.sql`.
- Tài liệu (#151): giả định 35 ghi theo cách in nhiều trang của #149 (phần
  đầu lặp lại, "Trang i/n" theo hộ, tổng ở trang cuối); các dòng Sprint 4
  trong CHANGELOG đều có số PR.

### Sửa

- #165: đơn giá và số tiền cố định tối đa 100.000.000 đ, không quá 2 chữ số
  thập phân; quá mức thì báo dưới ô nhập. Dọn code: gộp hàm bỏ dấu, hàm
  định dạng tiền; bỏ hàm chỉ test gọi; sửa thụt lề.
- #166: giờ lập phiếu, nhật ký theo giờ Việt Nam dù máy chủ MySQL đặt múi
  giờ khác; hai máy cùng ghi 0 đ cho một hộ chỉ lưu được một; tổng phiếu quá
  lớn thì báo trước khi ghi; Hộ nợ đọng ghi "(Đã chuyển đi)"; xuất Excel
  không còn in cảnh báo Log4j.
- Giả định 17 (#158): tài khoản bị khóa hoặc bị đổi vai trò khi đang mở
  màn hình thì không ghi được gì nữa. Câu ghi nhật ký trong giao dịch kiểm
  tra tài khoản còn hoạt động và đúng vai trò; không đúng thì hoàn tác cả
  thao tác và về màn đăng nhập với câu "Tài khoản đã bị khóa hoặc đổi
  quyền, vui lòng đăng nhập lại.". Không cần nâng cấp CSDL.

- #164: `schema.sql`, `seed.sql` không còn tự chọn CSDL `bluemoon`; tạo và
  chọn CSDL trước khi nạp (`docs/setup.md`, mục 3). Script sao lưu nhận tên
  CSDL qua `-Database` (mặc định `bluemoon`).
- US-015 (#149, sửa phần in của #141): thông báo phí của một hộ in được nhiều
  trang, các dòng khoản phí chia theo chiều cao vùng in; mỗi trang lặp lại
  phần đầu (đơn vị, tiêu đề tháng, căn hộ, chủ hộ) và có "Trang i/n" của
  hộ; dòng "TỔNG CỘNG CẦN ĐÓNG" và lời nhắc chỉ ở trang cuối, không bị cắt
  (thiếu chỗ thì sang trang mới). "In cho tất cả" cho mỗi hộ bắt đầu ở
  trang mới, câu báo ghi đúng tổng số trang đã gửi. Sửa luôn lỗi chữ trên
  trang in co thành "..." do trang được dàn khi chưa đặt cỡ.

- US-016 (#145, #150): đơn vị trục số tiền của biểu đồ ở Trang chính ghi
  "Triệu đồng" nằm ngang ở đầu trục, không xoay chữ (ui.md, quy tắc biểu
  đồ), thang từ 0; tiêu đề khung theo giả định 46 "Thu phí 6 tháng gần
  nhất". Số hộ, số nhân khẩu và phần thống kê thu đọc riêng: phần thống kê
  lỗi thì số hộ, số nhân khẩu vẫn hiện.

- Lập phiếu thu (#152, phần dùng chung cho US-011): trong cùng giao dịch,
  khóa từng khoản phải nộp trên phiếu và từ chối cả phiếu nếu khoản không
  thuộc hộ đang thu, khác khoản thu, số tiền đã bị sửa ở máy khác hoặc đã
  nằm trong phiếu còn hiệu lực (giả định 23, 34); câu báo nêu tên khoản,
  tháng và nhắc tra cứu lại. Đóng góp tự nguyện (US-007) không đổi.

- Bảng không cắt cột (#154): Báo cáo nhân khẩu hiện đủ 12 số CCCD và đủ
  ngày; Nhật ký thao tác và Chốt công nợ không phải cuộn ngang ở cửa sổ
  1366 px. Cột cố định (ngày giờ, mã, CCCD, số tiền) giữ độ rộng; các cột
  chữ dài (họ tên, lý do, nơi đến, đối tượng, nội dung, chủ hộ, khoản thu,
  ghi chú) chia nhau phần còn lại; chữ bị rút gọn thì rê chuột để xem đủ.
  Cửa sổ hẹp hơn thì có thanh cuộn ngang, cột cố định không bị cắt.

## [v0.3.0] – 07/12/2026 – Sprint 3

Kết thúc Sprint 3 (30/11 – 06/12/2026), phát hành trễ một ngày. Sprint 3
đạt 27/35 SP. US-011, US-012 chưa có trên `main`, chuyển sang Sprint 4.
US-016 thuộc Sprint 4, làm sớm một phần trong Sprint 3. Không đổi cấu
trúc CSDL so với v0.2.0.

### Thêm

- US-016 (#136): Trang chính có thẻ "Đã thu tháng này" cạnh số hộ, số nhân
  khẩu: tổng tiền các phiếu thu chưa hủy lập trong tháng hiện tại, ghi
  "1.250.000 đ"; tháng chưa có phiếu thì hiện 0 đ (AC-046, AC-047). Quản
  trị viên và Thủ quỹ xem được (giả định 51), `ThongKeService` kiểm vai
  trò. Lỗi CSDL thì thẻ hiện "–" kèm thông báo. Một phần, Sprint 4 làm
  sớm: tỷ lệ thu tháng (giả định 24) và biểu đồ 6 tháng (giả định 46) làm
  tiếp ở Sprint 4.
- US-004 (#133): màn Báo cáo nhân khẩu (nhóm Hộ gia đình, chỉ Quản trị viên).
  Chọn ngày, hệ thống liệt kê nhân khẩu đang tạm vắng tại ngày đó: họ
  tên, ngày sinh, số CCCD, căn hộ, từ ngày, đến ngày, lý do, nơi đến
  (AC-012); không có ai thì báo "Không có dữ liệu nhân khẩu tạm vắng
  tại ngày …" và khóa nút "Xuất Excel", "In báo cáo" (AC-013). Xuất tệp
  `.xlsx` có dòng ngày báo cáo và cột STT, hoặc in qua máy in (chọn được
  máy in PDF) (AC-014). Thêm thư viện Apache POI; không cần nâng cấp CSDL.
- US-008 (#134): sửa số tiền khoản phải nộp của hộ trên màn Chốt công nợ (AC-025;
  Quản trị viên và Thủ quỹ, giả định 51). Cho phép điều chỉnh số tiền từ 0 đ
  trở lên (0 đ là miễn/không phải nợ, giả định 33), giữ nguyên `so_tien_goc`,
  lưu người sửa, thời điểm máy chủ và ghi chú; thêm ô tìm kiếm và cột Tiền
  gốc, Ghi chú trên bảng. Ghi nhật ký `SUA_SO_TIEN_PHAI_NOP` cùng giao dịch,
  lỗi thì hoàn tác toàn bộ. Không cần nâng cấp CSDL.
- US-010 (#135): màn hình Tra cứu công nợ phí (nhúng trong màn Thu phí) cho phép Quản
  trị viên và Thủ quỹ tìm kiếm hộ gia đình theo mã căn hộ hoặc tên chủ hộ,
  không phân biệt hoa thường và dấu tiếng Việt (giả định 40, NFR-005). Hiển thị
  chi tiết từng khoản bắt buộc chưa đóng (đợt thu, tên khoản phí, hạn nộp theo
  giả định 46, số tiền) và tổng công nợ hiện tại. Bao gồm cả hộ đã chuyển đi
  nhưng còn nợ kèm cảnh báo chỉ thu khoản nợ (giả định 21, 39); tự động bỏ qua
  các khoản đã đóng trên phiếu thu chưa hủy và các khoản đã điều chỉnh về 0 đ
  (giả định 33). Kiểm tra phân quyền lớp 2 ở `TraCuuPhiService` qua
  `PhanQuyen.yeuCau(ManHinh.THU_PHI)`.
- Bản thảo đặc tả yêu cầu phần mềm `docs/requirements/srs.md` (#131), theo
  IEEE 830 rút gọn: giới thiệu, tác nhân, sơ đồ use case tổng quan, luồng
  nghiệp vụ chính từ đăng nhập tới thống kê; yêu cầu chức năng theo năm
  nhóm, mỗi chức năng có US, UC, AC và trạng thái trên `main`; yêu cầu phi
  chức năng có số đo; yêu cầu dữ liệu, giao diện; phụ lục truy vết
  US – UC – AC. Tóm tắt và dẫn link tới các tệp 01–11, không đổi các tệp đó.
- Tài liệu kiểm thử `docs/testing/test-case.md` (#130, #137): kế hoạch kiểm thử;
  test case hộp đen (phân hoạch tương đương, giá trị biên) cho Đăng nhập,
  Tạo khoản thu và Nộp tiền; kiểm thử hộp trắng theo đường cơ bản cho hàm
  kiểm tra đăng nhập và hàm kiểm tra phiếu thu; bảng truy vết 58 AC của các
  story đã có trên `main`; kết quả chạy test. Thêm 30 test cho giá trị biên
  và các đường còn thiếu (`PhieuThuServiceTest`, `DongGopControllerTest`,
  AC-075 trong `NhanKhauDaoJdbcIT`), không đổi mã chức năng.
- Giao diện theo thiết kế Figma (#121, issue #70): bảng màu mới, menu trái nền đậm có
  logo, ô viết tắt và thẻ người đăng nhập; thanh đầu có đường dẫn; mỗi màn
  có tiêu đề, dòng mô tả, một nút chính ở góc phải và các khung bo 12;
  trạng thái tài khoản, khoản thu là nhãn bo tròn; màn đăng nhập và tab Tạo
  tài khoản chia đôi. Nút lưu ở hàng tiêu đề ghi "Lưu …"; Enter trong ô chữ
  chạy đúng nút của khung chứa ô đó.
- US-001, US-002 (#128): đánh dấu hộ và nhân khẩu chuyển đi (chỉ Quản trị viên),
  có hỏi xác nhận vì không hoàn tác được. Hộ chuyển đi kéo theo mọi nhân
  khẩu đang ở trong một giao dịch; còn nợ thì báo số nợ trước, khoản phải
  nộp giữ nguyên (giả định 21). Mỗi nhân khẩu một dòng lịch sử "Chuyển
  đi" (AC-076); nhật ký `HO_CHUYEN_DI`, `NHAN_KHAU_CHUYEN_DI` cùng giao
  dịch, lỗi thì không lưu gì. Chủ hộ không chuyển đi riêng được: còn
  thành viên khác thì đổi chủ hộ trước, là người cuối cùng thì chuyển đi
  cả hộ (AC-074). Đổi chủ hộ có chủ hộ cũ rời hộ dùng cùng phần chuyển
  đi (AC-073). Danh sách hộ, thành viên mặc định chỉ hiện người đang ở,
  có ô "Hiện cả … đã chuyển đi" và cột Trạng thái. Không cần nâng cấp
  CSDL.
- US-007 (#129): màn Thu phí, tab "Đóng góp tự nguyện" cho Quản trị viên và Thủ
  quỹ. Chọn hộ đang ở, nhập số tiền cho các quỹ đang mở trên cùng màn;
  mỗi quỹ một dòng của cùng một phiếu thu (AC-022, AC-024). Ghi 0 đ là
  "không đóng", khác "chưa thu", và chỉ ghi được khi hộ chưa có lần nào
  cho quỹ đó (AC-023, giả định 29). Phiếu có số biên lai
  `PT-<năm>-<5 chữ số>` liên tục theo năm (giả định 31), người thu là
  người đăng nhập, giờ lấy từ máy chủ dữ liệu; phiếu chỉ gồm 0 đ không
  thu tiền (giả định 30). Hộ đã chuyển đi không ghi đóng góp (giả định
  39). Nhật ký `LAP_PHIEU_THU` cùng giao dịch, lỗi thì không lưu gì. Phần
  lập phiếu (`PhieuThuService`, `PhieuThuDao`) dùng chung cho US-011.
  Dùng bảng `phieu_thu`, `phieu_thu_chi_tiet`, `bo_dem_bien_lai` đã có
  trong `database/schema.sql`, không cần nâng cấp CSDL.
- US-009 (#118): màn hình Chốt công nợ cho Quản trị viên và Thủ quỹ (giả định
  51). Chọn tháng (tháng hiện tại hoặc tháng đã qua, giả định 32), hệ
  thống tạo khoản phải nộp của mỗi khoản bắt buộc cho mọi hộ đang ở, số
  tiền = diện tích × đơn giá hiện hành, làm tròn đến đồng; lưu kèm diện
  tích và đơn giá lúc chốt (AC-027). Chốt lại cùng tháng chỉ thêm khoản
  còn thiếu, khoản đã có giữ nguyên (AC-028, giả định 15); CSDL chặn
  trùng bằng `uq_dt_thang`, `uq_pn_dot_ho_khoan`. Hộ chưa có diện tích
  được bỏ qua kèm cảnh báo (AC-029). Ghi nhật ký `CHOT_CONG_NO` cùng giao
  dịch, lỗi thì hủy cả lần chốt. Dùng bảng `dot_thu`, `phai_nop` đã có
  trong `database/schema.sql`, không cần nâng cấp CSDL.
- US-009 (#119): Trang chính nhắc "Công nợ tháng MM/yyyy chưa được chốt." kèm
  nút mở màn Chốt công nợ khi tháng hiện tại chưa chốt (giả định 15); chỉ
  Quản trị viên và Thủ quỹ thấy, lỗi CSDL khi kiểm tra thì ẩn dòng nhắc.
- US-027 (#122, #127): lịch sử biến động nhân khẩu theo hộ. Thêm hộ, thêm nhân khẩu,
  ghi tạm trú/tạm vắng và đổi chủ hộ tự ghi biến động (chuyển đến, tạm
  trú, tạm vắng, đổi chủ hộ, chuyển đi) trong cùng giao dịch, lỗi thì không
  lưu gì (AC-076 – AC-078; dòng "Chuyển đi" ghi cùng lúc đánh dấu hộ,
  nhân khẩu chuyển đi). Màn Nhân khẩu có nút "Lịch sử biến động" mở
  danh sách chỉ đọc của hộ đang chọn, mới nhất ở trên (AC-079). Dùng bảng
  `bien_dong_nhan_khau` đã có trong `database/schema.sql`.
- US-026 (#123): đổi chủ hộ trên màn Nhân khẩu (chỉ Quản trị viên). Chọn thành
  viên đang ở làm chủ hộ mới; chủ hộ cũ rời hộ hoặc ở lại với quan hệ mới
  (AC-073 – AC-075). Hộ không còn thành viên nào khác thì không đổi được.
  Đổi chủ hộ, lịch sử biến động và nhật ký `DOI_CHU_HO` lưu cùng giao
  dịch.
- TS-002 (#124): ghi nhật ký `TAO_KHOAN_TU_NGUYEN` khi tạo khoản thu tự nguyện,
  cùng giao dịch với khoản thu; lỗi ghi nhật ký thì khoản thu không được
  lưu. Đối tượng là tên khoản thu, nội dung gồm hình thức đóng góp, thời
  hạn, số tiền cố định và ghi chú nếu có.

### Sửa

- US-004 (#138): danh sách tạm vắng chỉ gồm người đang ở thuộc hộ đang ở (giả
  định 36); trước đây người hoặc hộ đã chuyển đi vẫn có trong danh sách và
  tệp Excel (AC-012). Xuất Excel và in dùng ngày của lần lập báo cáo gần
  nhất; đổi ô ngày mà chưa bấm "Lập báo cáo" thì khóa nút "Xuất Excel" và
  "In báo cáo". Lưu tệp lỗi thì báo "Không lưu được tệp Excel. Nếu tệp đang
  mở trong Excel, hãy đóng tệp rồi thử lại.", chi tiết ghi vào log. In đủ
  mọi trang trên khổ A4 ngang, mỗi trang có tiêu đề, ngày báo cáo và số
  trang (AC-014). Màn xem trước khi in (giả định 27) để Sprint 4.
- US-010 (#137): màn Thu phí chưa nạp phần tra cứu phí nên chưa dùng được. Nay
  là tab "Tra cứu phí" đầu tiên của màn Thu phí, cùng khung với tab Đóng
  góp tự nguyện. Không có hộ khớp thì báo "Không tìm thấy phòng …" dưới
  ô tìm (AC-031); chỉ một hộ khớp, hoặc có hộ đúng mã căn hộ đã gõ, thì tự
  chọn và hiện các khoản chưa đóng (AC-030).
- US-008 (#137): ô "Số tiền mới" của hộp thoại Sửa số tiền đọc như các ô tiền
  khác: "10.5" không còn thành 105 đ, số có khoảng trắng ở giữa hay quá
  12 chữ số bị từ chối với "Số tiền ghi theo đồng, vd 10.500 hoặc
  10500." dưới ô.
- US-007 (#132): ô số tiền ở tab Đóng góp tự nguyện, ô "Đơn giá mới" và ô "Số
  tiền cố định" của khoản thu chỉ nhận số nguyên đồng; dấu chấm ngăn cách
  phải đúng nhóm 3 chữ số (10.500, 1.250.000) hoặc viết liền (10500).
  Trước đây "10.5" bị đọc thành 105 đ. Nhập sai như "10.5", "1.25.000",
  "10,5" thì báo dưới ô "Số tiền ghi theo đồng, vd 10.500 hoặc 10500." và
  không lưu.
- Tài liệu (#139): `docs/requirements/srs.md` và `08-product-backlog.md` cập nhật
  trạng thái sau Sprint 3. US-004, US-007, US-009, US-010, US-026, US-027
  ghi hoàn thành kèm số PR; US-008 và US-016 ghi một phần (AC-026 làm cùng
  US-011; tỷ lệ thu tháng, biểu đồ 6 tháng ở Sprint 4); US-011, US-012,
  US-015 chuyển sang Sprint 4. SRS tính 58 trên 79 AC đã có trên `main`.
- Tài liệu: sửa CHANGELOG và ghi chú phát hành v0.2.0 (#125); bổ sung
  CHANGELOG các story Sprint 3 (#126).

### Hạn chế đã biết

- US-008: chưa chặn sửa khoản phải nộp đã có phiếu thu (AC-026); làm cùng
  US-011 ở Sprint 4.
- US-011, US-012 (thu khoản bắt buộc, hình thức thanh toán và người thu)
  chưa có trên `main`, chuyển sang Sprint 4, vẫn do TV4 Đạt làm.
- US-016: chưa có tỷ lệ thu tháng và biểu đồ 6 tháng ở Trang chính.
- US-004: in danh sách tạm vắng chưa có màn xem trước (giả định 27).
- UAT lần 1 chưa chạy, dời sang đầu Sprint 4, chạy trên v0.3.0 với các
  chức năng đã có trên `main`.
- TS-001: sao lưu chạy khi người dùng đăng nhập Windows, chưa chạy đúng
  giờ khi máy chưa có ai đăng nhập.

## [v0.2.0] – 30/11/2026 – Sprint 2

Kết thúc Sprint 2. US-022 và US-023 của Sprint 2 đã phát hành ở v0.1.0.
US-009, US-026, US-027 chuyển sang Sprint 3.

### Thêm

- US-005: tự động tính phí dịch vụ và phí quản lý theo diện tích × đơn giá,
  làm tròn đến đơn vị đồng (AC-015, AC-018). Cho phép Quản trị viên cập nhật
  đơn giá cho các khoản phí bắt buộc (AC-016), ghi nhật ký thao tác
  `ThaoTac.SUA_DON_GIA` trong cùng giao dịch CSDL (TS-002, giả định 51). Kiểm
  soát khung đơn giá: phí dịch vụ trong khoảng 2.500–16.500 đ/m² (AC-017),
  phí quản lý từ 7.000 đ/m² trở lên (giả định 14). Tích hợp công cụ tính thử
  phí theo diện tích trên màn hình Danh mục khoản thu.
- US-006: màn hình Danh mục khoản thu và chức năng tạo khoản thu tự nguyện
  theo từng đợt (chỉ Quản trị viên). Cho phép tạo quỹ với hình thức tùy tâm
  đóng góp (để trống số tiền, AC-021) hoặc mức đóng cố định theo từng hộ
  (AC-019). Chặn trùng tên khoản thu trong cùng đợt thu (cùng ngày bắt đầu,
  AC-020). Ngày kết thúc bắt buộc và không trước ngày bắt đầu. Bảng danh mục
  khoản thu hỗ trợ tìm kiếm không phân biệt hoa thường và dấu.
- US-002: form thêm nhân khẩu có loại cư trú. Người tạm trú bắt buộc
  nhập nơi thường trú và thời hạn; người và đợt tạm trú đầu tiên lưu
  trong một giao dịch (giả định 8, 9). Danh sách có cột Loại cư trú và
  Nơi thường trú; cột Quan hệ hiện chữ thay cho mã.
- US-002: lưu được quan hệ "Bố/Mẹ" (thêm `BO_ME` vào `nhan_khau.quan_he`).
  Cần nâng cấp CSDL, xem `docs/setup.md` mục 7.
- US-002: chặn ngày sinh ở tương lai.
- TS-002: nhật ký thao tác. Màn hình Nhật ký chỉ đọc cho Quản trị viên,
  mới nhất ở trên, cột Thao tác hiện nhãn tiếng Việt từ enum `ThaoTac`
  (khớp danh sách mã trong `database/schema.sql`). Ghi nhật ký cùng
  transaction với thao tác: lỗi ghi nhật ký thì thao tác rollback. Đã
  tích hợp thêm hộ, thêm nhân khẩu, ghi tạm trú/tạm vắng và các thay đổi
  tài khoản (tạo, sửa thông tin, đổi mật khẩu, đổi vai trò, khóa/mở khóa,
  đặt lại mật khẩu); nhật ký không lưu mật khẩu rõ hay chuỗi băm. Các
  nghiệp vụ còn lại chưa có API nên chưa tích hợp. Cần nâng cấp CSDL cũ
  bằng `database/migration_ts002_tai_khoan.sql` (thêm hai mã
  `SUA_THONG_TIN_TAI_KHOAN`, `DOI_MAT_KHAU`).

### Sửa

- US-005: ô chọn khoản phí bắt buộc và phần tính thử phí nạp riêng, không
  phụ thuộc ô tìm kiếm của bảng; bỏ đơn giá mặc định 7.000 đ/m² khi tính
  thử, khoản chưa có đơn giá hiện "-". Ô đơn giá mới và ô diện tích để
  trống hay nhập sai thì báo lỗi ngay dưới ô. Chữ hiển thị theo
  `docs/design/ui.md`: bỏ mã US/AC khỏi tiêu đề khung, gợi ý nhập "VD:
  8.000", "VD: 72,50", số tiền có dấu chấm ngăn cách hàng nghìn. Thêm test
  Thủ quỹ và phiên chưa đăng nhập bị từ chối ở cả hàm đọc lẫn hàm đổi đơn
  giá, và integration test ghi nhật ký lỗi thì đơn giá rollback.
- US-001: form thêm hộ có loại cư trú của chủ hộ. Chủ hộ tạm trú bắt
  buộc nhập nơi thường trú và thời hạn; hộ, chủ hộ và đợt tạm trú đầu
  tiên lưu trong một giao dịch (giả định 10).
- US-003: chặn các đợt tạm trú, tạm vắng của cùng một người chồng ngày
  nhau, kể cả khi hai máy cùng lưu một lúc (giao dịch khóa dòng nhân
  khẩu rồi kiểm tra lại). Tạm trú chỉ ghi cho người tạm trú, tạm vắng chỉ
  ghi cho người thường trú (giả định 11).
- US-002: thêm thành viên với quan hệ "Chủ hộ" báo "Mỗi hộ chỉ có một
  chủ hộ." thay cho câu báo lỗi CSDL chung (AC-007).
- US-001, US-002, US-003: chữ hiển thị theo `docs/design/ui.md`. Ô Loại
  khai báo hiện "Tạm trú", "Tạm vắng" thay cho mã; cột Diện tích hiện
  "72,50 m²" và ô nhập nhận dấu phẩy thập phân; ô ngày dạng dd/MM/yyyy
  kèm gợi ý "ngày/tháng/năm"; bảng trống có câu báo; thống nhất nhãn
  ("Tải lại", "Nơi đến", "Số điện thoại", "Số giấy tạm trú/tạm vắng").
- TS-002: màn Nhật ký thao tác mở được (sửa cách khai báo
  `columnResizePolicy` trong `nhat-ky.fxml`); bảng trống có câu báo.
- US-022: các hàm đọc của Hộ gia đình, Nhân khẩu, Tạm trú tạm vắng kiểm
  tra vai trò như hàm ghi (giả định 17). Các màn Hộ gia đình, Nhân khẩu,
  Tạm trú tạm vắng, Nhật ký, Trang chính, Tài khoản của tôi hiện câu báo
  khi không đủ quyền thay cho lỗi không bắt.
- TS-002: nội dung nhật ký dễ đọc. Đối tượng ghi tên thay cho "#id"
  (vd "Nhân khẩu Nguyễn Văn A (hộ A-101)", "Tài khoản thuquy01"); nội
  dung dùng nhãn tiếng Việt và ngày dd/MM/yyyy (vd "Tạm trú: Nguyễn Văn
  A, từ 01/11/2026 đến 30/04/2027", "Vai trò: Thủ quỹ → Quản trị viên").
  Dòng nhật ký đã ghi trước bản này giữ nguyên.

## [v0.1.0] – 23/11/2026 – Sprint 1

Kết thúc Sprint 1. Gồm cả US-022 và US-023 của Sprint 2 đã làm xong sớm.

### Thêm

- US-001: màn hình Hộ gia đình (nhóm menu Hộ gia đình): xem danh sách hộ
  đang ở, tìm theo mã căn hộ hoặc tên chủ hộ (không phân biệt hoa thường
  và dấu), thêm hộ mới kèm chủ hộ trong cùng một giao dịch.
- US-002: màn hình Nhân khẩu: thêm nhân khẩu vào hộ kèm quan hệ với chủ
  hộ; số CCCD 12 chữ số, không trùng với người đang ở, bắt buộc với người
  từ đủ 14 tuổi.
- US-003: ghi nhận tạm trú, tạm vắng của nhân khẩu kèm ngày bắt đầu, ngày
  kết thúc và lý do; có kiểm thử tích hợp trên MySQL.
- TS-001: script PowerShell sao lưu CSDL MySQL `bluemoon` bằng
  `mysqldump`, lưu file có dấu thời gian, log kết quả, khóa chống chạy
  đồng thời, bỏ qua lần chạy tiếp theo trong ngày sau khi đã sao lưu thành
  công và giữ tối đa 7 bản gần nhất. Thông tin đăng nhập lấy từ file
  `backup.cnf` bên ngoài repository; hướng dẫn cài đặt, chạy và khôi phục
  tại `docs/backup-restore.md`. Cơ chế Startup hiện kích hoạt khi đăng nhập
  Windows, chưa bảo đảm chạy đúng giờ khi người dùng chưa đăng nhập.
- US-022: phân quyền hai lớp. Menu chỉ hiện màn hình vai trò được dùng;
  mở màn không có quyền thì về Trang chính kèm câu báo. Mỗi Service kiểm
  lại vai trò qua `PhanQuyen` (bảng `docs/design/phan-quyen.md`). Trước
  mỗi lần mở màn hình, ứng dụng đọc lại tài khoản: vừa bị khóa thì đăng
  xuất kèm câu báo, vừa đổi vai trò thì menu và thanh đầu đổi theo.
  Thủ quỹ tạm không dùng các chức năng chờ chốt họp 22/11 (US-005,
  US-008, US-009, US-018, thẻ tổng thu tháng).
- US-022: tab "Quản lý tài khoản" (chỉ Quản trị viên): danh sách tài
  khoản, đổi vai trò, khóa/mở khóa, đặt lại mật khẩu tạm hiện một lần.
  Không tự khóa, không tự đổi vai trò của mình; luôn còn ít nhất một
  Quản trị viên đang hoạt động, kể cả khi hai máy thao tác cùng lúc.
- US-023: màn Tài khoản chia hai tab. Tab "Tài khoản của tôi" cho mọi
  người dùng xem tên đăng nhập, vai trò; sửa họ tên và số điện thoại
  (10 chữ số, bắt đầu bằng 0, để trống được); đổi mật khẩu khi nhập đúng
  mật khẩu hiện tại, mật khẩu mới ít nhất 8 ký tự, nhập lại khớp và khác
  mật khẩu cũ. Lỗi báo ngay dưới ô; đổi họ tên thì thanh đầu cửa sổ đổi
  theo. Tab "Tạo tài khoản" giữ chức năng của US-020 và chỉ Quản trị viên
  thấy; Service cũng từ chối tạo tài khoản khi người đăng nhập không phải
  Quản trị viên (giả định 2, AC-061).
- US-021: ứng dụng mở lên là màn đăng nhập; đăng nhập đúng thì vào cửa
  sổ chính, thanh đầu hiện họ tên, vai trò và nút Đăng xuất. Sai tên hay
  sai mật khẩu đều báo chung "Tên đăng nhập hoặc mật khẩu không đúng.";
  tài khoản bị khóa không đăng nhập được. Chưa đăng nhập thì không mở được
  màn hình chức năng nào (AC-059). Người đang đăng nhập giữ ở
  `PhienDangNhap` để US-022 phân quyền.
- US-020: màn hình Tài khoản (menu Hệ thống) để Quản trị viên tạo tài
  khoản, chọn vai trò Quản trị viên hoặc Thủ quỹ; báo trùng tên đăng nhập
  (không phân biệt chữ hoa, chữ thường) và mật khẩu dưới 8 ký tự ngay dưới
  ô sai. Mật khẩu băm BCrypt cost 12 (thư viện `at.favre.lib:bcrypt`),
  cùng chuẩn với tài khoản admin trong `seed.sql`.
- TS-003: lớp khởi động `Launcher` và `App`; khi mở, ứng dụng thử kết nối
  MySQL, lỗi thì báo nguyên nhân và cách sửa bằng tiếng Việt rồi thoát
  (AC-070). Lỗi CSDL dùng chung lớp `LoiCsdl`.
- TS-003: cửa sổ chính bố cục trái – đầu – thân, menu trái nhóm theo mảng;
  mục chưa có màn hình mở trang "Chức năng đang được xây dựng". Danh sách
  màn hình đăng ký một chỗ ở `ManHinh`; kiểu dùng chung `giao-dien.css`
  theo `docs/design/ui.md`.
- TS-003: trang chính hiện số hộ và số nhân khẩu đang ở, nút "Tải lại";
  là mẫu View → Controller → Service → DAO → MySQL cho cả nhóm. Kiểm thử
  tích hợp chứng minh dữ liệu một máy ghi thì máy khác thấy (AC-071).
  Tài liệu `docs/design/kien-truc.md`.

### Hạn chế đã biết

- US-002: chọn quan hệ "Bố/Mẹ" lưu bị lỗi, cột Quan hệ hiện mã thay vì
  chữ, chưa có loại cư trú và nơi thường trú (giả định 8), chưa chặn ngày
  sinh ở tương lai. Sửa trong Sprint 2.
- TS-001: sao lưu chạy khi người dùng đăng nhập Windows, chưa chạy đúng
  giờ khi máy chưa có ai đăng nhập.
- US-006 (tạo khoản thu tự nguyện) chưa vào bản này, chuyển sang Sprint 2.

[Chưa phát hành]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/compare/v2.0.0...main
[v2.0.0]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/compare/v1.0.0...v2.0.0
[v1.0.0]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/compare/v0.4.0...v1.0.0
[v0.4.0]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/compare/v0.3.0...v0.4.0
[v0.3.0]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/compare/v0.2.0...v0.3.0
[v0.2.0]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/compare/v0.1.0...v0.2.0
[v0.1.0]: https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261/releases/tag/v0.1.0
