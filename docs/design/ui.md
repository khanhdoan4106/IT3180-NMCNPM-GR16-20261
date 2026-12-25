# Quy tắc giao diện chung

Quy tắc áp dụng cho mọi màn hình của BlueMoon. Mục tiêu chính là NFR-008:
người lớn tuổi đọc rõ và thao tác được (TS-004). Thiết kế từng màn hình do
nhóm vẽ trên Figma và lưu ở [docs/design](.).

## Bố cục

- Toàn ứng dụng dùng bố cục **trái – đầu – thân** theo thiết kế Figma
  (#70). Menu trái nền màu menu: trên cùng là logo trăng lưỡi liềm,
  "BlueMoon", "Quản lý chung cư"; ở giữa là các mục chia nhóm theo mảng
  (Hộ gia đình, Khoản thu, Thu phí, Thống kê, Hệ thống), cuộn được khi
  không đủ chỗ; dưới cùng là thẻ người đăng nhập và nút Đăng xuất. Danh
  sách mục theo `ManHinh` và phân quyền, không theo menu minh họa trong
  Figma.
- Mỗi mục menu có biểu tượng 20 px (`BieuTuong`, vẽ bằng `SVGPath`, bộ
  Material Design Icons, giấy phép Apache 2.0). Mọi màn đều có biểu tượng
  riêng (`BieuTuongTest`); thêm màn mới thì thêm biểu tượng, ô viết tắt hai
  chữ (`VietTat`) chỉ là dự phòng. Biểu tượng nằm trong ô bo góc, mỗi nhóm
  một màu (`NhomMenu.getLopKieu`); tên nhóm viết như câu. Mục đang mở nền màu
  chính, chữ đậm và tự cuộn vào vùng nhìn thấy, kể cả khi mở từ Tác
  vụ nhanh. Trong FXML dùng
  `<HinhBieuTuong ten="…"/>` với tên hằng trong `BieuTuong`.
- Thanh đầu nền trắng, viền dưới mờ: bên trái là đường dẫn "BlueMoon /
  Nhóm / Màn hình" (bỏ nhóm khi trùng tên màn), bên phải là ngày hôm nay
  (vd "Thứ Sáu, 11/12/2026"). Người đăng nhập chỉ hiện một lần, ở thẻ cuối
  menu cạnh nút Đăng xuất, không lặp lại trên thanh đầu. Không có ô tìm
  nhanh và chuông thông báo vì không có trong yêu cầu.
- Mỗi màn: hàng tiêu đề (`dau-trang`) gồm biểu tượng của màn (tự chèn, cùng
  hình với menu), tiêu đề, nút (?) nếu có quy tắc cần giải thích, "Tải lại" ở
  góc phải. Không có dòng phụ nhắc lại tên màn. Phần dưới là **khung liền**,
  xem [Khung liền](#khung-liền).
- Lưới form ba cột (`luoi-form` có ba `ColumnConstraints`) tự xếp lại hai
  cột khi lưới hẹp hơn 900 px (`LuoiForm`), giữ thứ tự đọc; không cần gọi
  riêng ở controller vì `DieuHuong` áp cho mọi màn vừa nạp
  (`GiaoDienChung`).
- Trang chính: bốn thẻ số liệu, khung "Tác vụ nhanh" (nút phụ có biểu tượng,
  mỗi vai trò một danh sách) và biểu đồ giãn hết phần còn lại. Phần dành cho
  thẻ hẹp hơn 1160 px thì thẻ xếp hai hàng (`.luoi-the.gon`). Thẻ mở được màn
  khác có lớp `.bam-duoc`: con trỏ tay, viền màu chính khi rê chuột và khi
  Tab tới, nhận Enter và phím cách; thẻ chỉ để đọc thì không có gì khác lạ.
  Có tháng chưa chốt thì có băng nhắc ở trên cùng: nền cảnh báo nhạt, vạch
  cảnh báo 5 px bên trái, biểu tượng, tiêu đề, một dòng giải thích và nút
  chính "Mở chốt tháng …" bên phải. Phần dưới hàng tiêu đề
  cuộn được như các màn khác.
- **Mỗi màn tối đa một nút chính**, đứng ngoài cùng bên phải của thanh kết;
  các nút khác là nút phụ. Màn có tab tính theo từng tab. Riêng Chốt công nợ:
  nút "Chốt công nợ" đứng ở đầu khung, cạnh tháng và trạng thái nó tác động.
- Thứ tự nút phụ: nút thường trước, nút nguy hiểm liền trước nút chính. Tên
  nút là động từ kèm đối tượng ("Lưu phương tiện", "Hủy phiếu"); cùng một việc
  thì cùng một tên ở mọi màn.
- Nút phụ thuộc dòng đang chọn thì tắt khi chưa chọn, và có câu gợi ý
  (`chu-goi-y`) ở bên trái thanh kết nói cần chọn gì hoặc vì sao không bấm
  được. Không dùng tooltip cho việc này vì JavaFX không hiện tooltip trên nút
  tắt.
- Việc không hoàn tác được (chuyển đi, ngừng gửi, hủy phiếu, khóa tài khoản):
  hộp hỏi nêu đối tượng, số tiền nếu có, hậu quả; nút an toàn được chọn sẵn
  (`HopThoai.chonSanNutAnToan`), nên nhấn Enter là không làm gì.
- Bấm một nút hai lần liên tiếp trong 400 ms chỉ tính một lần
  (`GiaoDienChung.chongLapLai`).
- Màn đăng nhập chia đôi: trái nền màu menu có logo và câu giới thiệu, phải
  là form.
- Kích thước theo Bộ bài tập: màn hình chính 1440×1024; đăng nhập và các
  màn hình chức năng 1120×645. Mọi màn phải dùng được ở 1120×645, không mất
  nút hay bị cắt chữ.
- Menu chỉ hiện mục mà vai trò được dùng (US-022).
- Bấm logo để về Trang chính.
- Chọn hộ: nhãn "Hộ gia đình *", gợi ý "Gõ mã căn hộ hoặc tên chủ hộ...",
  ô hẹp ở Thu khoản bắt buộc ghi "Mã căn hộ, chủ hộ",
  mỗi mục ghi "A0601 – Nguyễn Thị Lan". Cột mã căn hộ luôn có tiêu đề "Mã căn
  hộ". Mọi ô chọn hộ gắn `OChonHo`: gõ là lọc, không phân biệt hoa thường và
  dấu (giả định 40); mũi tên lên xuống, Enter chọn, Esc đóng. Chữ trong ô
  không đúng hẳn một hộ thì ô chưa có giá trị, không giữ hộ cũ; rời ô thì chữ
  thừa bị xóa, trừ khi là đúng một mã căn hộ.
- Rời màn hình, đăng xuất hoặc đóng cửa sổ khi form có dữ liệu chưa lưu thì hỏi
  "Bỏ thay đổi?", chọn sẵn "Ở lại" (`FormNhapDo`). Màn có form gọi `theoDoi`
  ở cuối `initialize`, gọi `datMoc` sau khi điền sẵn để sửa và sau khi xóa
  form. Không theo dõi ô tìm, ô chọn hộ chỉ để xem, dòng đang chọn. Tài khoản
  vừa bị khóa hoặc đổi vai trò thì không hỏi.
- Xuất tệp xong dùng `HopThoai.baoDaLuuTep`: đường dẫn, nút "Mở tệp", "Mở thư
  mục". Không mở được thì báo ngay trong hộp.
- Cửa sổ, thanh tác vụ và `BlueMoon.exe` dùng biểu tượng trăng của
  `logo.fxml` trên nền màu menu (`icon/`, `scripts/bluemoon.ico`). Số phiên
  bản ở đáy màn đăng nhập lấy từ `pom.xml` lúc đóng gói (`NhanDien`).
- Chọn tháng (Chốt công nợ, Thông báo phí, Báo cáo thu) dùng danh sách "Tháng
  MM/yyyy", không dùng ô ngày.
- Ô tìm lọc ngay khi gõ, gợi ý bắt đầu bằng "Tìm theo"; không có nút "Tìm"
  hay "Tra cứu", Enter vẫn chạy. Lưu xong mà dòng vừa lưu không khớp từ khóa thì xóa từ khóa để vẫn
  thấy dòng đó.
- Hộp thoại mở đè lên màn hình hiện tại, nền phía sau tối nhẹ (màu chữ 28%,
  `HopThoai.MAU_TOI`), cùng kiểu với màn hình. Hộp đóng bằng cách nào thì lớp
  tối cũng mất. Mọi hộp thoại đi qua `HopThoai`: hộp báo, hỏi có biểu tượng
  phẳng trong ô màu (thành công, cảnh báo, lỗi) và tiêu đề 18 đậm; hộp có
  form gọi `HopThoai.ganKieu`, mở đầu bằng `HopThoai.phanDau` (tiêu đề cùng
  kiểu, viết như câu, và một dòng phụ), đệm 24, nhãn `nhan-truong`, lỗi hiện
  dưới ô.
  Không dùng `Alert` trực tiếp vì sẽ hiện biểu tượng và nền mặc định của
  JavaFX.
- Phím Enter trong ô chữ chỉ chạy nút của phần chứa ô đó (nút lưu ở thanh kết
  nếu là form chính, nút riêng nếu là `khoi-viec`), không chạy nút của phần
  khác trên cùng màn. Ô ngày và danh sách chọn dùng Enter để nhận giá trị.
- Nút lưu của form ở thanh kết ghi "Lưu …" (vd "Lưu hộ gia đình").
- Màn có form (Hộ gia đình, Nhân khẩu, Tạm trú tạm vắng, Phương tiện, Danh mục
  khoản thu): mở màn thì form thu gọn, thấy danh sách ngay. Nút chính là "Thêm
  hộ gia đình", "Đăng ký phương tiện"…; bấm nút đó hoặc bấm Sửa thì form mở
  (`phan-form`) phía trên danh sách, trong cùng khung. Hai thanh kết thay nhau:
  `ketDanhSach` (nút của dòng đang chọn, nút mở form) và `ketForm` (nút hủy,
  nút "Lưu …"). Form dài chia nhóm ô (`nhom-o`) có tiêu đề nhỏ: Thông tin
  chính, Giấy tờ, Cư trú, Khác. Lưu lỗi thì form vẫn mở; lưu xong hoặc bấm "Hủy"
  thì thu lại. Dùng `FormThuGon`.
- Bảng: ô không có giá trị hiện "–" (`CotBang.O_TRONG`), ô trống luôn xếp ở
  cuối. Cột đang xếp chừa thêm chỗ cho mũi tên, thôi xếp thì về bề rộng cũ.
  Bề rộng cột chung xem bảng ở mục [Nút và ô nhập](#nút-và-ô-nhập).
- Nhãn thông báo chỉ chiếm chỗ khi có chữ. Nhãn xuống dòng luôn có
  `minHeight="-Infinity"` (mã: `USE_PREF_SIZE`) để không bị ép còn một dòng.
- Màn cuộn cả trang: hiện câu báo thì cuộn về đầu (`GiaoDienChung.cuonToiDau`),
  ô sai thì cuộn tới ô đó (`GiaoDienChung.cuonToi`).
- Việc không hoàn tác được (chốt công nợ, hủy phiếu, ghi nhận chuyển đi) hỏi
  lại bằng `HopThoai.xacNhan`, nút mặc định là Hủy.
- Chưa in được thì gọi `InAn.baoChuaIn`: máy in ra tệp (PDF, XPS) chỉ dừng khi
  người dùng hủy ở hộp lưu nên không báo gì; máy in khác hiện `CHUA_IN_DUOC`.
- Biểu đồ đường: nhãn số đặt ở chỗ đường không chạy qua (trên, dưới hoặc lệch
  bên); hết chỗ thì nhãn có nền trắng.
- Lỗi nhập liệu hiện ngay dưới ô sai, không dồn vào hộp cảnh báo chung;
  dùng `LoiDuoiO`: viền đỏ quanh ô, tự mất khi sửa ô. Nhiều ô sai thì báo hết
  một lượt (`LoiDuoiO.hienCacO`), con trỏ và vùng cuộn về ô sai đầu tiên.
- Ô bắt buộc có dấu * màu lỗi ở nhãn, chữ của nhãn giữ màu cũ; ô chỉ bắt buộc
  trong một trường hợp thì ghi rõ, ví dụ "Số CCCD (từ 14 tuổi *)". `DauBatBuoc`
  tự tô lúc nạp màn hình và hộp thoại, chỉ cần viết " *" ở cuối nhãn. Không
  ghi câu giải thích dấu * trên màn; quy ước ghi một lần trong hướng dẫn sử dụng.
- Ngày không có thật (30/02/1985): giữ chữ đã gõ, báo dưới ô, không lưu.
  Trước khi lưu, Controller gọi `Ngay.hopLe(...)` với mọi ô ngày của form;
  đặt ngày từ mã thì dùng `Ngay.dat(...)`.
- Form dài: phần ô nhập cuộn được, thông báo và hàng nút luôn nhìn thấy ở
  thanh kết.

## Mở màn là có số liệu

- Mở màn là thấy tổng quan; ô tìm, ô chọn hộ chỉ để thu hẹp, không phải bước
  bắt buộc. Bộ lọc hộ có mục đầu "Mọi hộ" (`OChonHo.ganBoLoc`), không có dấu *.
- Dải số bấm được (`DaiSoLoc`): mỗi ô là một bộ lọc, luôn có đúng một ô đang
  chọn; số trong ô không đổi theo ô tìm.
- Màn tính theo tháng mà tháng này trống thì mở tháng gần nhất có dữ liệu và ghi
  một câu; người dùng tự chọn tháng trống thì giữ đúng tháng đó.
- Chưa chọn dòng nào thì phần chi tiết hiện tổng của cả tòa nhà, không hiện
  "Chưa chọn, 0 đ". Việc ghi tiền thì không tự chọn hộ, tránh thu nhầm.
- Thật sự không có dữ liệu thì câu trong bảng nói vì sao và làm gì tiếp; bảng phụ
  không có dòng nào thì ẩn hẳn.

| Màn | Mở ra thấy |
|---|---|
| Trang chính, Quản trị viên | Số hộ, số người (đang tạm vắng, tạm trú bấm được), đã thu, còn nợ, biểu đồ |
| Trang chính, Thủ quỹ | Tôi đã thu hôm nay, đã thu, còn nợ, hộ chưa nộp đủ; bảng Hộ cần thu, Phiếu tôi lập gần đây; 1366×768 thấy đủ không cuộn, biểu đồ nằm dưới |
| Nhân khẩu | Mọi người đang ở, theo căn hộ, chủ hộ đứng trước; số người loại Tạm trú chưa có đợt còn hạn, bấm để lọc |
| Tạm trú, tạm vắng | Các đợt của cả tòa nhà, sắp hết hạn lên đầu |
| Danh mục khoản thu | Khoản đang thu trước khoản đã ngừng thu, khoản có đơn giá đứng đầu; chọn sẵn dòng đầu |
| Tra cứu phí | Hộ còn nợ trước, công nợ cả tòa nhà ở bên phải |
| Thu khoản bắt buộc | Hộ còn nợ, nợ nhiều tháng trước; bấm để chọn hộ |
| Phiếu thu, Báo cáo thu | Tháng này, hoặc tháng gần nhất có phiếu |
| Chốt công nợ | Tháng chưa chốt thì hiện các tháng đã chốt gần đây |
| Nhập tiền điện, nước, internet | Các tháng đã nhập ở dưới khung chọn tệp |
| Hộ nợ đọng | Mức 3 tháng, chọn sẵn dòng đầu; hai số Nợ từ 3 tháng, Nợ 1–2 tháng bấm để lọc; trống thì có nút xem mức 1 tháng |

## Khung liền

Một việc nằm trong **một** khung (`khung-lien`), không tách thành nhiều khung
nổi, không có khung trong khung. Các phần (`phan`) ngăn nhau bằng đường kẻ
mảnh và nền nhạt. Từ trên xuống:

| Phần | Lớp hoặc thành phần | Nội dung |
|---|---|---|
| Đầu khung | `phan, dau, nhat` | Việc phải chọn trước: tháng, hộ, bộ lọc. Hàng tìm thêm `thap, ngang` |
| Dải số | `dai-so`, `muc-so` | Bốn số tổng, ngăn nhau bằng đường kẻ, không phải thẻ nổi |
| Thân | `TableView` hoặc `ChiaDoi` | Bảng sát mép khung (`CotBang` bỏ viền, chừa lề 14 ở cột đầu, cột cuối). `ChiaDoi`: danh sách cạnh chi tiết khi rộng từ 960, hẹp hơn thì chi tiết xuống dưới, vẫn cùng khung. Màn danh sách và chi tiết đặt `nguong="740"` để cửa sổ 1120×645 vẫn hai cột; `tyLeHep` là tỷ lệ chia riêng khi hẹp hơn 960 |
| Đầu chi tiết | `dau-chi-tiet` | Nền xanh nhạt, tên hộ hoặc số phiếu, con số lớn bên phải |
| Thanh kết | `thanh-ket` | Trái: tổng tiền hoặc tình trạng; phải: nút chính. Nằm ngoài vùng cuộn nên luôn thấy |

- Danh sách cạnh chi tiết thì bớt cột đã có ở chi tiết, không cuộn ngang.
  Cột trạng thái bị ẩn thì dòng cần chú ý ("Đã hủy", "Đã khóa", "Chưa nộp")
  có nhãn nhỏ dưới chữ (`CotBang.hienDuNoiDung`). Tiền và số biên lai luôn một
  dòng, cột tiền từ 142.
- Mỗi phần chỉ một thanh cuộn: hoặc bảng cuộn, hoặc cả phần chi tiết cuộn.
  Dòng tổng cộng (`dong-tong`) đứng yên dưới bảng, không cuộn theo các dòng.
  Bảng hẹp thì bớt cột theo `widthProperty` của bảng; bản in, tệp Excel vẫn đủ
  cột.
- Dải số bốn ô tiền ở chỗ hẹp dùng chữ số 20 (`GiaoDienChung.gonKhiHep`).
  Danh sách tự chọn dòng đầu (`CotBang.chonDongDau`), trừ Tra cứu phí:
  chưa chọn hộ thì bên phải là công nợ cả tòa nhà.
- **Nút (?)** (`NutGiaiThich`): quy tắc nghiệp vụ, định dạng, cách tính; đứng
  ngay cạnh thứ nó giải thích. Bấm, Enter hoặc phím cách để mở; Esc hoặc bấm ra
  ngoài để đóng; hộp không tràn khỏi cửa sổ. Tiêu đề ngắn, tối đa bốn ý
  (`ThanhPhanKhungTest`).
- **Dấu (!)** (`NutGiaiThich` có `luuY="true"`): viên tròn nhỏ nền cảnh báo, kèm
  số đếm nếu có, đứng ngay cạnh nút hoặc con số liên quan. Rê chuột, đi phím tới
  hoặc bấm đều đọc được; có chữ cho trình đọc màn hình. Dấu (!) nào bấm để lọc
  thì câu mời bấm là dòng riêng, chữ phụ, không có chấm đầu dòng.
- **Nút đang tắt** (`KhungNut`): rê chuột vào nút thì thấy vì sao tắt và cần làm
  gì. Chân khung không ghi "Đang chọn …" hay "Chọn một … để …". Riêng Thu phí
  giữ câu nhắc việc cần làm (`viec-can-lam`).
- **Luôn hiện sẵn, không giấu vào (?) hay (!)**: câu lỗi, kết quả vừa lưu, băng
  nhắc chưa chốt, câu khi bảng trống. Hộp hỏi trước khi chốt, hủy, đóng vẫn ghi
  đủ hậu quả.
- Mỗi màn tối đa **một** dòng chú thích hiện sẵn.
- **Bước 1–2–3** (`ThanhBuoc`, `MotBuoc`): xong, đang làm, chưa tới. Bước tính
  từ dữ liệu đang có trên màn, không chuyển tay.
- **Nhãn lọc** (`NhanLoc`): "Tất cả 5", "Hợp lệ 3", "Có lỗi 2"; bấm để lọc,
  luôn có đúng một nhãn được chọn.

## Bảng màu

Bảng màu chốt theo Figma (phương án A – Blue Moon, #70). Màu khai báo thành
biến ở `.root` trong CSS; không viết thẳng mã màu vào từng màn.

| Biến | Màu | Dùng cho |
|---|---|---|
| màu chính | `#315CEB` | Nút chính, mục menu đang mở, tiêu điểm, logo |
| màu chính đậm | `#2448C5` | Rê chuột nút chính, tab đang chọn |
| màu menu | `#0F1B37` | Menu trái, nửa trái màn đăng nhập |
| màu menu rê / chọn / thẻ | `#1B2A52` / `#26396B` / `#1D2B4F` | Mục rê chuột, mục có tiêu điểm hoặc đang nhấn, ô viết tắt |
| biểu tượng menu | `#A9C1FF`/`#26396B`, `#FFC98A`/`#4A3521`, `#8FE3B5`/`#1C4539`, `#CDB9FF`/`#3A2F66`, `#D5DDEE`/`#26396B` | Nét / nền ô của nhóm Hộ gia đình, Khoản thu, Thu phí, Thống kê, còn lại |
| chữ menu | `#B8C3D9` | Nhãn nhóm, chữ phụ trên nền màu menu |
| nền | `#F5F7FB` | Nền trang, hàng tiêu đề bảng |
| bề mặt | `#FFFFFF` | Khung, thanh đầu, ô nhập |
| chữ / chữ phụ | `#0F172A` / `#526077` | |
| viền / viền mờ | `#CBD5E1` / `#E3E8F0` | Ô nhập, nút phụ, bảng / khung, thanh đầu |
| lỗi | `#B91C1C` trên `#FDECEC` | Thông báo lỗi, nợ từ 3 tháng |
| thành công | `#166534` trên `#E6F4EC` | Thông báo; chấm của trạng thái bình thường (chữ phụ, không nền) |
| cảnh báo | `#8A4B08` trên `#FFF3DC` | Thông báo, nhãn trễ hạn, sắp hết hạn, chưa đủ |
| trung tính | `#526077` trên `#EEF1F6` | Nhãn Đã ngừng thu, Đã khóa, Đã hủy, Đã ngừng, Đã chuyển đi |
| thanh cuộn | `#71809B` | Tay kéo của thanh cuộn trang, bảng (menu dùng màu chữ menu) |
| cam dịu | `#C97A2B` | Phần còn nợ của biểu đồ; chữ cam dùng màu cảnh báo |
| màu chính nhạt | `#B4C6FA` | Phần phải thu ở thanh ngang, nằm dưới phần đã thu; hình lớn khi bảng trống |
| xanh ngọc / đậm | `#0E9384` / `#0B6B60` trên `#E3F5F2` | Chuyển khoản: cột, chú giải, thanh tỷ trọng / biểu tượng trên nền ô |
| nền ô biểu tượng | `#EAF0FF`, chữ `#1B3798` | Ô biểu tượng của số tổng, thẻ mã căn hộ |
| dòng rê chuột | `#EEF3FF` | Dòng bảng khi rê chuột, dòng có tiêu điểm |
| nền cảnh báo | `#FFF3DC` | Nền nhãn cảnh báo, băng nhắc chốt công nợ |
| bóng khung | `rgba(15, 23, 42, 0.07)` | Bóng đổ của khung, thẻ số liệu |
| bóng nổi | `rgba(15, 23, 42, 0.12)` | Bóng của danh sách xổ, danh sách hộ, lịch |
| bóng nút | `rgba(49, 92, 235, 0.18)` | Bóng của nút chính khi rê chuột |
| dòng chọn | `#DBE5FF` | Dòng chọn trong bảng, mục chọn trong danh sách xổ, ngày chọn trong lịch, nền chữ bôi đen; chữ luôn là màu chữ |
| màu chính nhấn | `#1B3798` | Nút chính khi nhấn |
| nền lỗi nhấn | `#F8D2D2` | Nút nguy hiểm khi nhấn |
| trang trí | trắng 5% / màu chính 35% | Vòng tròn mờ trên nửa trái màn đăng nhập (không có chữ đè lên) |

**Vì sao không dùng màu trạng thái trong Figma:** `#C64651`, `#16865B`,
`#B97813`, `#697586` chỉ đạt 4,45, 4,26, 3,40, 4,36:1 trên nền `#F5F7FB` và
thấp hơn nữa trên nền nhãn, chưa đủ 4,5:1 (NFR-008). Vì vậy giữ màu lỗi,
thành công, chữ phụ đang dùng và chọn màu cảnh báo nâu cam đậm hơn.

### Bóng

Chỉ có ba mức, khai báo thành biến ở `.root`; thứ khác không có bóng.

| Nơi dùng | Biến | Bán kính, lệch xuống |
|---|---|---|
| Khung, thẻ số liệu | `-mau-bong` (7%) | 14, 2 |
| Danh sách xổ, danh sách hộ, lịch | `-mau-bong-noi` (12%) | 18, 4 |
| Nút chính khi rê chuột | `-mau-bong-nut` (18%, tông màu chính) | 8, 2; mất khi nhấn hoặc có tiêu điểm |

## Ý nghĩa của màu

Một ý nghĩa một màu ở mọi màn. Phân vân giữa thêm và bớt màu thì bớt. Ngưỡng đổi
màu nằm một chỗ ở `util/MucDo`, màn hình không tự so số.

| Màu | Dùng cho |
|---|---|
| Đỏ | Nợ từ 3 tháng, còn nợ của tháng đã quá hạn, dòng có lỗi |
| Cam | Nợ 1–2 tháng, sắp hết hạn, trễ hạn, chưa chốt; phần còn nợ của biểu đồ |
| Xanh dương | Biểu tượng của thẻ, mục đang chọn, đang tạm trú, đang tạm vắng; phần đã thu của biểu đồ, thanh tỷ lệ |
| Xanh ngọc | Chỉ cho chuyển khoản |
| Chữ phụ, chấm xanh lá | Trạng thái bình thường: đang ở, còn hiệu lực, đã nộp tiền |
| Xám | Đã ngừng thu, đã khóa, đã hủy, đã ngừng, đã chuyển đi |

- Màu không đứng một mình: luôn có chữ hoặc số bên cạnh.
- **Đỏ mỗi màn chỉ ở một chỗ.** Trang chính: dòng số hộ nợ từ 3 tháng ở thẻ Còn
  nợ. Hộ nợ đọng: nhãn số tháng nợ. Thống kê theo khoản thu: số Còn nợ ở dải
  số. Số tiền dùng màu chữ thường, đậm. Dấu `*`, câu lỗi dưới ô nhập và nút nguy
  hiểm không tính vào quy tắc này.
- "Quá hạn" ở phần chi tiết là chữ phụ. Riêng thông báo phí giữ mẫu in.
- Trạng thái bình thường không có nền, chữ phụ; chỉ trạng thái cần chú ý mới có
  nền màu.
- Thẻ và ô của dải số không có vạch màu. Ô biểu tượng 36×36 bo 11 nền xanh nhạt;
  ô quan trọng nhất của màn nền màu chính, biểu tượng trắng, mỗi màn chỉ một ô;
  ô Chuyển khoản nền xanh ngọc nhạt (`OSo`, `DaiSoLoc`). Không so với tháng trước
  khi không có số thật.
- Tỷ lệ phần trăm: chữ và thanh (`ThanhTyLe`) cùng một hàng, thanh luôn xanh
  dương.
- Cột tiền: số lớn hơn 0 đậm, "0 đ" nhạt để mắt đi thẳng tới dòng còn nợ. Không
  tô nền cả dòng.
- Bản in, biên lai, tệp Excel không tô màu.

Phần của biểu đồ, thanh ngang:

| Phần | Màu | Độ xám khi in đen trắng |
|---|---|---|
| Đã thu, tiền mặt | màu chính `#315CEB` | 95 |
| Chuyển khoản | xanh ngọc `#0E9384` | 106 |
| Còn nợ | cam dịu `#C97A2B` | 137 |
| Phải thu (thanh ngang) | màu chính nhạt `#B4C6FA` | 199 |

Tiền mặt và chuyển khoản gần nhau khi in đen trắng nên hai cột luôn đứng cạnh
nhau theo một thứ tự, có số trên đầu. Ô chú giải cùng màu với phần nó chỉ.

| Phần / nền (cần ≥ 3) | Tỷ lệ |
|---|---|
| Màu chính / bề mặt; dòng rê chuột; nền thanh tỷ lệ | 5,44; 4,89; 4,80 |
| Xanh ngọc / bề mặt; dòng rê chuột | 3,80; 3,42 |
| Cam dịu / bề mặt; dòng rê chuột | 3,33; 3,00 |
| Màu chính (đã thu) / màu chính nhạt (phải thu) | 3,21 |

Màu chính nhạt chỉ đạt 1,69 trên bề mặt nên không đứng một mình: số còn nợ ghi
bằng chữ ở cuối thanh.

| Chữ có nghĩa / nền (cần ≥ 4,5) | Tỷ lệ |
|---|---|
| Chữ đỏ / bề mặt; dòng chọn | 6,47; 5,13 |
| Chữ cảnh báo / bề mặt; dòng chọn | 6,79; 5,39 |
| Chữ phụ ("0 đ") / bề mặt; dòng chọn | 6,37; 5,05 |
| Màu chính đậm (nhãn thông tin) / nền thông tin | 6,55 |

### Nhìn vào đâu trước

| Màn, hộp thoại | Điểm nhấn duy nhất |
|---|---|
| Trang chính, hai vai trò | Dòng đỏ số hộ nợ từ 3 tháng ở thẻ Còn nợ |
| Hộ nợ đọng | Nhãn số tháng nợ |
| Thống kê theo khoản thu | Số Còn nợ ở dải số |
| Báo cáo thu | Tổng đã nhận ở dải số |
| Chốt công nợ | Nhãn Chưa chốt |
| Tra cứu phí | Số hộ nợ từ 3 tháng ở phần công nợ cả tòa nhà |
| Thu khoản bắt buộc | Chưa chọn hộ: nhãn số tháng nợ; đã chọn: Tổng phiếu |
| Đóng góp tự nguyện | Tổng lần này ở thanh kết |
| Phiếu thu, xem trước biên lai | Tổng tiền của phiếu |
| Thông báo phí | Tổng phải nộp |
| Nhập tiền điện, nước, internet | Nhãn Lỗi của dòng sai |
| Tạm trú, tạm vắng | Nhãn Sắp hết hạn ở cột Trạng thái |
| Nhân khẩu, Báo cáo nhân khẩu | Số người ở dải số |
| Hộp hỏi | Câu hỏi ở tiêu đề, có số tiền hoặc tên đối tượng |

## Tương phản

- Mọi cặp chữ/nền đạt tối thiểu **4,5:1** (WCAG AA): chữ chính, chữ phụ,
  chữ trắng trên nút chính và thanh menu, chữ lỗi, chữ thành công, chữ trên
  dòng chọn và dòng xen kẽ.
- Số đo các cặp đang dùng:

| Chữ / nền | Tỷ lệ |
|---|---|
| Chữ trắng / màu chính; màu chính đậm; màu chính nhấn | 5,44; 7,48; 10,26 |
| Chữ trắng / màu menu; menu rê; menu chọn | 17,04; 14,00; 11,17 |
| Chữ menu / màu menu; menu thẻ | 9,61; 7,84 |
| Biểu tượng menu / nền ô, theo thứ tự ở bảng màu (cần ≥ 3) | 6,25; 7,67; 7,05; 6,74; 8,20 |
| Chữ / nền; dòng xen kẽ; dòng chọn; dòng rê chuột | 16,65; 17,06; 14,17; 16,07 |
| Chữ menu / menu chọn (cuối dải màu màn đăng nhập) | 6,30 |
| Màu chính đậm (biểu tượng) / nền thông tin | 6,55 |
| Chữ / viền mờ (nút phụ khi nhấn) | 14,51 |
| Chữ phụ / bề mặt; nền; nền trung tính | 6,37; 5,94; 5,62 |
| Màu chính đậm / nền; nền thông tin | 6,97; 6,55 |
| Lỗi / bề mặt; nền; nền lỗi; nền lỗi nhấn | 6,47; 6,03; 5,66; 4,66 |
| Thành công / bề mặt; nền; nền thành công | 7,13; 6,65; 6,29 |
| Mã căn hộ / nền thẻ mã | 8,99 |
| Biểu tượng chuyển khoản / nền ô (cần ≥ 3) | 5,66 |
| Cảnh báo / bề mặt; nền; nền cảnh báo | 6,79; 6,34; 6,18 |
| Chữ / nền cảnh báo (băng nhắc) | 16,24 |
| Chữ phụ / dòng rê chuột | 5,73 |
| Tay kéo thanh cuộn / bề mặt; nền (cần ≥ 3) | 3,99; 3,72 |
| Tay kéo thanh cuộn của menu / màu menu (cần ≥ 3) | 9,61 |
| Biểu tượng hộp thoại: thành công; cảnh báo; lỗi trên nền cùng loại (cần ≥ 3) | 6,29; 6,18; 5,66 |

- Trạng thái cần chú ý trong bảng là nhãn dạng viên thuốc (`NhanTrangThai`, bo
  tròn hẳn, đệm 4 10 4 9, chữ đậm 14) có chấm tròn cùng màu chữ đứng trước;
  trạng thái bình thường chỉ có chấm và chữ phụ, không nền. Luôn ghi đủ chữ.
- Thêm màu mới thì đo tương phản trước khi dùng.

## Chữ

Phông **Be Vietnam Pro** (thiết kế cho tiếng Việt, dấu rõ ở cỡ nhỏ), nhúng
từ `src/main/resources/com/bluemoon/fonts/` (giấy phép OFL đi kèm). Chữ gốc
16 px; **không chữ nào trên màn hình dưới 14 px**, kể cả tiêu đề cột bảng,
nhãn trục biểu đồ, dòng phụ, thông báo lỗi. Trang in giữ chữ 14 px;
riêng bảng của báo cáo nhân khẩu (chín cột) giảm tới 12 px khi giấy A4 ngang
không đủ rộng.

| Kiểu | Cỡ / độ đậm | Dùng cho |
|---|---|---|
| Tên ứng dụng | 32 / Bold | "BlueMoon" ở màn đăng nhập |
| Tiêu đề trang | 26 / Bold | Tiêu đề màn hình, kèm biểu tượng màn |
| Tiêu đề khung | 18 / SemiBold, viết hoa chữ đầu | Tiêu đề khung, form, tên ở đầu chi tiết |
| Số quan trọng | 24 / Bold | Tổng ở thanh kết, đầu chi tiết, dải số (`so-quan-trong`) |
| Số lớn | 34 / Bold | Thẻ số liệu ở Trang chính |
| Nội dung | 16 / Regular | Dữ liệu trong bảng, ô nhập |
| Mã căn hộ, số tiền trong bảng | 16 / SemiBold | Cột `cot-ma`, `cot-tien` |
| Nhãn ô nhập, tên cột | 14 / Medium, chữ phụ | `nhan-truong`, tiêu đề cột |
| Tiêu đề băng nhắc | 17 / Bold | Câu nhắc chốt công nợ ở Trang chính |
| Chú thích | 14 / Regular, chữ phụ | Ghi chú, gợi ý dưới ô, trục biểu đồ |
| Nút | 16 / Bold | Chữ trên nút |

JavaFX coi Medium và SemiBold là họ phông riêng, nên CSS ghi "Be Vietnam Pro
Medium", "Be Vietnam Pro SemiBold" chứ không đặt độ đậm.

## Nút và ô nhập

| Thành phần | Quy tắc |
|---|---|
| Nút chính | Biểu tượng đứng trước chữ, theo chữ của nút (`GiaoDienChung`); nút phụ không có. Nền màu chính, chữ trắng đậm, bo 8, cao ≥ 44; rê chuột nền màu chính đậm và có bóng, nhấn thì đậm thêm một bậc. Nút mặc định của hộp thoại cùng kiểu |
| Nút phụ | Nền trắng, viền màu viền, chữ màu chữ đậm, bo 8, cao ≥ 44; nút không có kiểu riêng là nút phụ. Nhấn thì nền viền mờ |
| Nút nguy hiểm | Nền trắng, viền và chữ màu lỗi, rê chuột nền lỗi, nhấn nền lỗi nhấn (vd "Hủy phiếu", "Ghi nhận chuyển đi") |
| Nút tắt | Rê chuột vào nút thì thấy vì sao tắt (`KhungNut`); ở Thu phí chân khung có thêm một câu ngắn (`viec-can-lam`), không báo đỏ. Nền trung tính, không viền, chữ phụ, không làm mờ: vẫn đọc được chữ (5,62:1) và khác hẳn nút bật. Ô nhập tắt cùng nền, giữ viền mờ |
| Khoảng cách | Hai nút cạnh nhau cách ≥ 8 px |
| Ô nhập, danh sách chọn, ô ngày | Nền trắng, viền 1 px, bo 8, cao ≥ 40, chữ 16; chữ gợi ý màu chữ phụ, giá trị đã chọn màu chữ; rê chuột viền màu chữ phụ |
| Ô tiền | Tự thêm dấu chấm hàng nghìn khi gõ, con trỏ không nhảy (`DinhDangTien`). Dán "500 000", "500.000 đ" thì nhận; "500k", số âm, số lẻ giữ nguyên chữ để báo lỗi, không đoán. Ô trong FXML đặt lớp `o-tien`. Không dùng cho diện tích, số điện thoại, CCCD |
| Ô mật khẩu | Có nút con mắt để xem (`XemMatKhau`, tự gắn), mặc định ẩn; đổi tab hoặc xóa trống ô thì ẩn lại. Tab không dừng ở nút |
| Ô nhiều dòng | Cùng viền, chữ, tiêu điểm với ô nhập (`.text-area`) |
| Thanh cuộn | Phẳng, rộng 14 px (menu 12 px), tay kéo bo tròn, không có nút mũi tên; danh sách dài thì tay kéo vẫn đủ dài để bấm giữ |
| Tiêu điểm | Nút, ô đánh dấu, thẻ, mục menu chỉ vẽ viền khi đi bằng phím (`:focus-visible`), bấm chuột thì không; ô nhập, ô chọn, bảng vẽ cả hai cách (`:focused`). Mở màn từ thẻ, tác vụ nhanh, phím tắt thì tiêu điểm sang mục menu của màn mới. Đi bằng phím luôn nhìn thấy: viền 2 px màu chính (ô nhập, bảng, nút phụ, ô đánh dấu), vòng ngoài cách 2 px (nút chính, nút nguy hiểm), viền trong 2 px (dòng bảng, mục menu), khung quanh tab đang chọn khi thanh tab có tiêu điểm. Không phần tử nào đổi kích thước khi có tiêu điểm |
| Bảng | Viền mờ bo 8; hàng tiêu đề nền màu nền, chữ phụ 14 Medium, căn trái như ô; đệm ngang ô và tiêu đề 6; dòng cao 40, xen kẽ trắng / xám nhạt, rê chuột nền xanh nhạt; dòng chọn có vạch màu chính bên trái; dòng trống phía dưới nền trơn; trạng thái là nhãn viên thuốc; bảng trống có hình lớn nhạt và câu báo cụ thể. Mã căn hộ là thẻ nhỏ nền xanh nhạt. Hình thức, loại xe, loại cư trú, loại khoản có biểu tượng nhỏ trước chữ (`NhanHinh`) |
| Cột bảng | Tiêu đề cột không bao giờ bị rút gọn: `CotBang.chuanHoa` nâng `minWidth` cho đủ chữ tiêu đề. Cột nội dung cố định (mã, số biên lai, ngày giờ, số tiền, số điện thoại, trạng thái) có bề rộng = chữ dài nhất của cột (kể cả tiêu đề) + 18 px, đo bằng phông Be Vietnam Pro. Cột nhận diện (mã căn hộ, họ tên, chủ hộ, tên khoản thu hoặc quỹ, số CCCD, ngày sinh, quan hệ, cột số) luôn đủ chữ, không bao giờ rút gọn "…"; tiêu đề dài xuống hai dòng. Cột nhận diện chữ dài (họ tên, chủ hộ, tên khoản thu) có lớp `cot-nhan-dien`: giãn theo bảng, hẹp hơn chữ thì xuống dòng trong ô. Cột chữ tự do (nơi thường trú, nơi đến, lý do, ghi chú) có lớp `cot-gian`: chia nhau phần rộng còn lại, hẹp thì xuống dòng, quá năm dòng mới rút gọn "…"; rê chuột vào ô có chú thích đủ chữ. Thiếu chỗ thì cột chữ tự do co trước tới `minWidth`, cột nhận diện giữ `prefWidth` (`CotBang.chiaCot`); riêng Nhật ký cho chữ xuống dòng, căn giữa dọc như ô một dòng. Ở 1366×768 bảng không cuộn ngang; ở 1120×645 bảng nhiều cột được cuộn ngang. Cột số và tiền căn phải bằng lớp `cot-so` trên `TableColumn` (căn cả tiêu đề), không viết `style` trong FXML |
| Xếp theo cột | Bấm tiêu đề thì xếp theo giá trị: số (tiền, đơn giá, diện tích, số xe, số tháng) và ngày, không theo chữ; ô trống hoặc "–" luôn ở cuối (`SoSanhO`, gắn trong `CotBang.chuanHoa`). Bảng dựng bằng mã gọi `CotBang.xepTheoGiaTri` |
| Thứ tự cột | Mã căn hộ, chủ hộ, thông tin chính, số tiền, ngày, trạng thái. Ngoại lệ: Phiếu thu bắt đầu bằng số biên lai |
| Bề rộng cột chung | Mã căn hộ 84, tiêu đề ghi "Căn hộ", số CCCD 140, từ ngày, đến ngày 122, ngày giờ thu 173, số biên lai 158, tiền 142 (đủ cho 999.999.999 đ), trạng thái 144. Ô trống ghi "–". Báo cáo thu: bảng hẹp hơn 800 thì cột Ngày thu, Hình thức xếp hai dòng, bỏ cột STT, nhường chỗ cho tên chủ hộ. Phiếu thu: bảng hẹp hơn 1000 thì bỏ cột Người thu, Số lần in, hẹp hơn 700 thì bỏ thêm Hình thức, Ngày thu (đã có ở phần chi tiết). Hộ nợ đọng: bảng hẹp hơn 900 thì bỏ cột Trong đó thu hộ, Trạng thái; tiền thu hộ ghi dưới tổng nợ, "Đã chuyển đi" ghi dưới tên chủ hộ |
| Dòng chọn | Rê chuột lên dòng đang chọn thì giữ nền dòng chọn (14,17:1), không đổi sang màu rê chuột |
| Bảng trong trang cuộn | Bảng không cao hơn vùng nhìn thấy, tiêu đề cột luôn hiện. Lăn chuột: trang cuộn trước cho tới khi thấy hết bảng, rồi bảng mới cuộn (`CotBang`) |
| Sửa, tải lại | Nhấp đúp hoặc Enter để sửa ở mọi bảng sửa được. Sau khi lưu hoặc tải lại vẫn giữ dòng đang chọn và chỗ đang cuộn (`CotBang.napGiuCho`) |
| Chiều cao bảng | Bảng hiện hết dòng mà còn thừa chỗ thì thấp lại vừa các dòng, khung chứa bảng không giãn thêm; bảng nhiều dòng giãn theo khung và cuộn dọc. Bảng trống giữ chỗ bằng 3 dòng cho câu báo. Nhân khẩu dùng lề dọc thấp để ở 1366×768 thấy 6 người |
| Danh sách dài | Nhật ký, Phiếu thu lọc trong CSDL, mỗi lần tải 200 dòng, có nút "Xem thêm"; ghi "200 trong 1.350 dòng", hết thì ghi "1.350 dòng" (`TrangDuLieu`). Ô tìm chờ ngừng gõ 300 ms rồi mới tìm |
| Dòng cộng | Chữ đậm, luôn ở cuối bảng dù xếp theo cột nào |
| Tab | Tab đang chọn chữ màu chính đậm, gạch dưới 3 px nằm trên đường xám của hàng tab; tab thường chữ phụ; nội dung cách đường xám 16 |

## Quy tắc biểu đồ

Ba biểu đồ vẽ chung một nền (`util/BieuDoTruc`): cột cạnh nhau (`BieuDoCotNhom`),
đường (`BieuDoDuong`), thanh ngang (`BieuDoThanhNgang`).

| Màn | Bên trái | Bên phải |
|---|---|---|
| Trang chính | Đã thu và còn nợ của 6 tháng | Tỷ lệ thu (%) của 6 tháng |
| Báo cáo thu | Thu theo tuần, tiền mặt và chuyển khoản | Cộng dồn trong tháng |
| Thống kê theo khoản thu | Mỗi khoản một thanh: nền phải thu, trên là đã thu | – |

- **Đủ hai trục:** tên trục, đơn vị và nhãn ở từng mốc. Tên trục Y nằm ngang ở
  đầu trục, không xoay chữ (JavaFX vẽ sai dấu tiếng Việt khi xoay). Thang chia
  đều, bắt đầu từ 0. Lưới ngang nét đứt rất nhạt, không lưới dọc, không vạch chia
  nhỏ trên trục; riêng thanh ngang thì lưới theo trục số.
- **Cột** rộng 20, bo góc trên 7, không viền, không chồng, đúng tỷ lệ với thang.
  Hai loại thì hai cột cạnh nhau. Số trên cột theo triệu đồng, luôn một chữ số
  lẻ: "1,0".
- **Đường** mượt, dày 2,5, nền dưới đường xanh nhạt; giữa hai điểm không vượt giá
  trị của hai điểm đó. Điểm cuối to và có số đậm.
- **Cộng dồn trong tháng:** chỉ có chấm ở ngày có phiếu; hôm nay chưa có phiếu thì
  đường kéo ngang tới hôm nay. Không vẽ ngày chưa tới.
- **Tỷ lệ thu:** ghi % ở mọi điểm (tối đa sáu). Tháng chưa chốt không có điểm.
- **Thu theo tuần:** ngày 1–7, 8–14, 15–21, 22–28 và phần còn lại của tháng; tháng
  28 ngày có bốn khoảng.
- **Khớp số:** tổng các cột = điểm cuối của đường = tổng của bảng = ô số tổng. Hai
  tỷ lệ tiền mặt, chuyển khoản luôn cộng đủ 100%.
- **Màu** theo mục "Ý nghĩa của màu". Chú giải khi có từ hai loại, cùng hàng với
  tên biểu đồ (`KhungBieuDo.taoChuGiai`).
- **Rê chuột** thì cả nhóm sáng nền `#EEF3FF` và hiện đủ số tiền tới đồng.
- **Đi cùng bảng** (`KhungBieuDo`): lọc bảng thì biểu đồ đổi theo. Bấm một tháng,
  một thanh (hoặc Tab rồi Enter) để mở hay chọn dòng tương ứng.
- **Không đẩy bảng ra khỏi màn:** ở 1366×768 còn thấy ít nhất 5 dòng bảng; cửa sổ
  thấp hơn 700 thì biểu đồ tự thu lại, còn nút "Hiện biểu đồ".
- **Không có số liệu** thì ẩn biểu đồ, hiện một câu ngắn, không vẽ trục trống.
- **Tháng chưa chốt** ghi "Chưa chốt", **tuần chưa tới** ghi "Chưa tới", không vẽ
  cột 0.
- **Không dùng** hai trục Y, biểu đồ tròn, 3D, đồng hồ kim. Các màn khác không
  thêm biểu đồ, chỉ có dải số.
- **Chỉ vẽ dữ liệu thật:** không thêm chuỗi ứng dụng không lưu, không dùng số
  liệu mẫu.
- **Chữ** Be Vietnam Pro 14 px, màu chữ phụ; số không đè lên cột, lên đường.

## Cách viết chữ hiển thị

- Mọi chữ người dùng thấy (nhãn, nút, thông báo, tiêu đề cột) bằng **tiếng
  Việt có dấu**; dùng đúng tên trong [thuật ngữ](../thuat-ngu.md) (vd "Thủ
  quỹ", không viết "Nhân viên thu phí").
- Một nghĩa một cách gọi (`CauChuTest` kiểm từ mã nguồn):
  - Tiền thì "nộp", "chưa nộp", "còn nợ", "phải nộp"; "đóng" chỉ dùng cho đóng
    khoản thu, đóng hộp thoại. Quỹ tự nguyện thì "đóng góp".
  - Kỳ thu gọi là "tháng". Tiêu đề cột ghi "Căn hộ" ở cả màn hình và Excel, ô
    nhập ghi "Mã căn hộ".
  - "Hệ thống", không ghi "phần mềm". "Vui lòng" dùng cho lỗi và yêu cầu, một
    lần trong một thông báo; không dùng "Hãy", "Đừng".
  - "Không thể" khi hệ thống không cho làm; "chưa" khi sẽ làm được sau.
  - Nút đang tắt: "Chọn một … trong bảng để tiếp tục."
  - Tên nút, tab, màn hình được nhắc trong câu đặt trong “ ” và khớp từng chữ với
    tên thật. Khoảng số dùng "–".
- Nút hộp thoại: "Đồng ý", "Hủy", "Đóng"; nút làm việc nguy hiểm ghi rõ
  việc đó ("Hủy phiếu", không chỉ "Đồng ý"). Việc khó hoặc không hoàn tác được
  hỏi bằng `HopThoai.xacNhan` (nút nguy hiểm); thu tiền, lưu thay đổi hỏi bằng
  `HopThoai.hoiLai` (nút chính). Cả hai chọn sẵn nút an toàn.
- Bỏ trống ô bắt buộc: "Vui lòng nhập …" với ô gõ chữ, "Vui lòng chọn …" với
  danh sách, ngày. Câu lỗi nằm ngay dưới ô, ô viền đỏ, con trỏ về ô sai đầu
  tiên (`LoiDuoiO`).
- Lỗi máy chủ dữ liệu: câu chính chỉ nói chuyện gì xảy ra và việc cần làm. Tên
  tệp, câu lệnh, mã lỗi nằm trong mục "Chi tiết kỹ thuật" thu gọn ngay dưới câu
  (`ChiTietKyThuat`, tự gắn cho mọi nhãn). Lỗi cấu hình không khuyên thử lại.
  Không đưa mật khẩu, chuỗi kết nối vào chi tiết (`LoaiLoiCsdl`, `LoiCsdl`).
- Thông báo lỗi nói rõ sai ở đâu và cách sửa, không hiện mã lỗi hay chữ
  tiếng Anh của hệ thống (vd "Ngày kết thúc không được trước ngày bắt
  đầu").
- Số tiền có dấu chấm ngăn cách hàng nghìn và đơn vị: "1.250.000 đ".
- Diện tích luôn hai chữ số lẻ, dấu phẩy thập phân, kèm đơn vị: "75,50 m²";
  ô nhập nhận cả dấu phẩy lẫn dấu chấm.
- Hạn nộp viết "chậm nhất ngày dd/MM/yyyy"; đã qua hạn thì thêm dòng "Quá hạn"
  (`Ngay.hanNop`), cả trên màn và giấy in.
- Phần mềm luôn chạy bằng tiếng Việt, không theo ngôn ngữ Windows
  (`Launcher.datNgonNgu`): lịch ghi "Tháng 12", tuần bắt đầu từ Thứ Hai.
- Ngày dạng `dd/MM/yyyy`; ô ngày trống có gợi ý "ngày/tháng/năm".
- Bảng trống nói vì sao trống và làm gì tiếp: chưa có dữ liệu ("Chưa có hộ
  nào đang ở. Nhập thông tin ở trên rồi bấm “Lưu hộ gia đình”.") khác với
  không tìm thấy ("Không tìm thấy hộ phù hợp với “zzz”. Xóa chữ trong ô tìm
  kiếm để xem lại tất cả."). Dùng `GiaoDienChung.cauBangTrong`.
- Không đọc được dữ liệu thì bảng ghi "Chưa tải được dữ liệu. Bấm “Tải lại” để
  thử lại." (`CotBang.chuaTaiDuoc`), không ghi "Chưa có…"; tải lại được thì mất.
- Rê chuột vào nút "Tải lại" thấy "Cập nhật lúc HH:mm:ss", giờ của lần đọc
  thành công gần nhất (`CapNhatLuc`, gắn chung ở `GiaoDienChung.apDung`). Đọc
  lỗi thì giữ giờ cũ và hiện câu lỗi.
- Trên màn chỉ có tiêu đề, số liệu, ô nhập, nút và điều cần xử lý. Lời giải
  thích nằm trong nút (?) (`NutGiaiThich`), lưu ý trước khi làm nằm trong (!)
  cạnh nút, thông tin phụ là gợi ý khi rê chuột.
- Báo làm xong việc bằng thẻ nổi ở thanh đầu (`ThanhCongNoi`): không đẩy bố cục,
  tự ẩn sau 5 giây, rê chuột vào thì chưa ẩn. Câu có số biên lai ở lại tới thao
  tác kế tiếp. Câu báo lỗi nằm trên màn, không tự ẩn.
- Giao diện, bản in, Excel không dùng từ "thu hộ", "thành viên", "tiền gốc",
  "đánh dấu chuyển đi", "tùy tâm" (xem [thuật ngữ](../thuat-ngu.md)); có test chặn.
- Khoản đã sửa tiền có nhãn "Đã sửa" dưới tên khoản, thấy được ở 1120×645 không
  cần cuộn ngang; lý do ở cột Ghi chú. Chọn dòng thì câu ở thanh kết nói ai sửa, lúc nào, từ bao nhiêu thành bao nhiêu.
- Nạp lại mục của ô lọc bằng `GiaoDienChung.napMuc`, không đặt riêng giá trị: ô
  quên vị trí đang chọn thì lần sau bấm mục đầu không đổi gì.
- Danh sách ghi số dòng ngay sau ô tìm: "14 hộ", đang lọc thì "3 trong 14 hộ"
  (`GiaoDienChung.soDong`). Bảng không có ô tìm thì ghi ở đầu dòng mô tả: "3
  người. Theo hộ đang chọn ở trên." (`GiaoDienChung.ganSoDong`).
- Báo thành công nói đã làm gì, cho ai, bao nhiêu tiền: "Đã hủy phiếu
  PT-2026-00033 của hộ A0601, số tiền 3.942.000 đ."
- Gợi ý trong ô là ví dụ thật ("VD: 29B1-123.45", mã căn hộ "A0601") hoặc
  "Tùy chọn", không thay cho nhãn. Trong câu thì viết "ví dụ", không viết
  "vd".
- Ô bắt buộc có dấu "*" ở cuối nhãn.
- Tên nút nhắc trong câu đặt trong ngoặc “…”.
