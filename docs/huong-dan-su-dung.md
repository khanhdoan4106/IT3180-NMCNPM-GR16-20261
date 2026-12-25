# Hướng dẫn sử dụng BlueMoon

Dành cho Ban quản trị (tài khoản **Quản trị viên**) và **Thủ quỹ**. Cài đặt
phần mềm xem [setup.md](setup.md); phần này chỉ nói cách dùng.

Ảnh trong tài liệu chụp trên dữ liệu thử, tên người và số tiền không có thật.

**Mục lục**

1. [Đăng nhập và phân quyền](#1-đăng-nhập-và-phân-quyền)
2. [Việc cần làm mỗi tháng](#2-việc-cần-làm-mỗi-tháng)
3. [Hộ gia đình, nhân khẩu](#3-hộ-gia-đình-nhân-khẩu)
4. [Tạm trú, tạm vắng](#4-tạm-trú-tạm-vắng)
5. [Phương tiện](#5-phương-tiện)
6. [Khoản thu và đơn giá](#6-khoản-thu-và-đơn-giá)
7. [Chốt công nợ](#7-chốt-công-nợ)
8. [Nhập tiền điện, nước, internet](#8-nhập-tiền-điện-nước-internet)
9. [Thông báo phí](#9-thông-báo-phí)
10. [Thu tiền](#10-thu-tiền)
11. [Đóng góp tự nguyện](#11-đóng-góp-tự-nguyện)
12. [In biên lai, hủy phiếu](#12-in-biên-lai-hủy-phiếu)
13. [Nợ đọng, thống kê, báo cáo Excel](#13-nợ-đọng-thống-kê-báo-cáo-excel)
14. [Tài khoản và nhật ký](#14-tài-khoản-và-nhật-ký)
15. [Lỗi thường gặp](#15-lỗi-thường-gặp)

## 1. Đăng nhập và phân quyền

Nhập **Tên đăng nhập**, **Mật khẩu** rồi bấm **Đăng nhập**. Tài khoản do Quản
trị viên cấp. Bấm hình con mắt ở cuối ô mật khẩu để xem chữ vừa gõ, bấm lần nữa
để ẩn. Dùng xong thì bấm **Đăng xuất** ở góc dưới bên trái. Số phiên bản phần
mềm nằm ở cuối màn này.

![Màn đăng nhập](anh/huong-dan-su-dung/dang-nhap.png)

Sau khi đăng nhập, Trang chính hiện bốn thẻ:

- **Hộ đang ở**, **Nhân khẩu đang ở**.
- **Đã thu tháng này**: tiền thu trong tháng, tính theo ngày thu. Số này chưa
  gồm tiền điện, nước, internet; bấm **(?)** cạnh tên thẻ để xem phần đó. Cộng
  hai số lại bằng "Tổng đã nhận" ở Báo cáo thu.
- **Còn nợ**: tổng các khoản chưa nộp của mọi tháng đã chốt, gồm tiền điện,
  nước, internet và hộ đã chuyển đi; dòng dưới là số hộ nợ từ 3 tháng.

Bấm một thẻ (hoặc Tab tới thẻ rồi nhấn Enter) để mở màn liên quan, nếu bạn được
dùng màn đó.

Bên dưới là hai biểu đồ của 6 tháng gần nhất, tính theo tháng của khoản, không gồm
quỹ và tiền điện, nước, internet. Vì vậy tổng các cột còn nợ có thể nhỏ hơn thẻ **Còn nợ**.

- **Đã thu và còn nợ:** cột xanh là đã thu, cột cam là còn nợ, số trên đầu cột tính
  bằng triệu đồng. Rê chuột để thấy phải thu, đã thu, còn nợ; bấm một tháng để xem
  từng khoản của tháng đó.
- **Tỷ lệ thu:** phần trăm đã thu của từng tháng.

Tháng chưa chốt ghi "Chưa chốt", không có cột. Tháng nào quên chốt thì có dòng nhắc ở trên
cùng, bấm nút cạnh đó để mở đúng tháng.

![Trang chính của Quản trị viên](anh/huong-dan-su-dung/trang-chinh.png)

Menu bên trái chỉ hiện những việc bạn được làm:

| Việc | Quản trị viên | Thủ quỹ |
|---|---|---|
| Hộ gia đình, Nhân khẩu, Tạm trú tạm vắng, Phương tiện, Báo cáo nhân khẩu | Có | Không |
| Danh mục khoản thu, Nhập tiền điện, nước, internet, Thông báo phí | Có | Không |
| Chốt công nợ | Có | Có |
| Thu phí (tra cứu, thu tiền, đóng góp) | Có | Có |
| Phiếu thu: in biên lai | Có | Có |
| Phiếu thu: hủy phiếu lập trong ngày | Mọi phiếu | Chỉ phiếu do mình lập |
| Hộ nợ đọng, Thống kê theo khoản thu | Có | Có; Hộ nợ đọng không hiện số điện thoại |
| Báo cáo thu | Có | Có |
| Sửa thông tin và đổi mật khẩu của mình | Có | Có |
| Quản lý tài khoản người khác, Nhật ký thao tác | Có | Không |

![Trang chính và menu của Thủ quỹ](anh/huong-dan-su-dung/thu-quy.png)

Trang chính của Thủ quỹ là bảng công việc trong ngày:

- **Tôi đã thu hôm nay:** tiền trên các phiếu bạn lập hôm nay, trừ phiếu đã hủy,
  tách tiền mặt và chuyển khoản. Gồm cả quỹ tự nguyện và tiền điện,
  nước, internet, để đối chiếu với tiền bạn đang giữ.
- **Hộ chưa nộp đủ:** ở tháng đã chốt gần nhất, bao nhiêu hộ còn khoản chưa
  đóng. Bấm thẻ để xem theo từng khoản.
- **Hộ cần thu:** hộ nợ nhiều tháng đứng trước. Bấm một hộ để sang Thu phí với
  hộ đó.
- **Phiếu tôi lập gần đây:** 5 phiếu gần nhất. Bấm một phiếu để xem, in lại hoặc hủy.

Quản trị viên thấy số người đang tạm vắng, tạm trú ở thẻ Nhân khẩu; bấm vào số
để mở danh sách.

Cách dùng chung cho mọi màn:

- Ô có dấu `*` màu đỏ là bắt buộc, đúng với mọi màn và hộp thoại. Nhập sai thì
  phần mềm nêu lỗi dưới ô đó và không lưu.
- Nút **(?)** cạnh tiêu đề, cạnh một ô hoặc một con số: rê chuột vào hoặc bấm để
  đọc quy tắc, cách tính. Bấm lại, bấm ra ngoài hoặc nhấn Esc để đóng.
- Dấu **(!)** màu hổ phách: điều cần lưu ý. Rê chuột vào hoặc bấm để đọc. Số cạnh
  dấu là số người, số mục cần xem.
- Nút chính màu xanh luôn ở góc dưới bên phải khung, cuộn trang vẫn thấy. Bên
  trái nút là tổng tiền hoặc câu cho biết cần làm gì. Riêng **Chốt công nợ**
  nằm ở đầu khung, cạnh ô chọn tháng.
- Cửa sổ nhỏ thì bảng bớt vài cột cho khỏi cuộn ngang. Chọn dòng để xem đủ, hoặc
  phóng to cửa sổ. Bản in và tệp Excel luôn đủ cột.
- Làm xong một việc thì phần mềm báo bằng thẻ xanh ở thanh trên cùng, thẻ tự ẩn sau
  khoảng 5 giây. Câu có số biên lai ở lại tới thao tác kế tiếp. Câu báo lỗi nằm
  ngay trên màn và không tự ẩn.
- Số liệu lạ nhưng vẫn có thể đúng (chủ hộ chưa đủ 18 tuổi, người trên 120 tuổi,
  đợt tạm trú dài hơn 5 năm, xe gửi từ trước ngày hộ chuyển đến) thì phần mềm hỏi lại trước
  khi lưu. Xem lại, đúng thì đồng ý lưu.
- Bấm tiêu đề cột để xếp bảng theo cột đó, chữ xếp theo bảng chữ cái tiếng Việt.
- Muốn sửa một dòng trong bảng: nhấp đúp vào dòng đó, hoặc chọn dòng rồi
  nhấn Enter hay bấm nút sửa ở chân bảng. Sửa xong bấm **Lưu thay đổi**, không muốn sửa
  nữa thì bấm **Hủy**.
- Nút màu xám là chưa bấm được. Rê chuột vào nút để xem cần làm gì trước, ví dụ
  chọn một dòng trong bảng.
- Ô chọn hộ: gõ mã căn hộ hoặc tên chủ hộ (không cần dấu), danh sách lọc ngay.
  Dùng phím mũi tên và Enter, hoặc bấm chuột để chọn; Esc để đóng danh sách.
  Sửa chữ trong ô là bỏ hộ đang chọn, phải chọn lại.
- Ô tiền tự thêm dấu chấm: gõ `500000` hiện `500.000`. Không viết tắt `500k`.
- Rời màn hình, đăng xuất hay đóng cửa sổ khi đang nhập dở thì phần mềm hỏi
  "Bỏ thay đổi?". Bấm **Ở lại** để nhập tiếp, **Bỏ thay đổi** nếu không cần nữa.
- Chữ cạnh ô tìm cho biết danh sách có bao nhiêu dòng, ví dụ "14 hộ"; đang tìm
  thì ghi "3 trong 14 hộ".
- Danh sách trống vì từ khóa không khớp thì xóa chữ trong ô tìm kiếm để xem
  lại tất cả.
- Nhiều người cùng dùng: bấm **Tải lại** để thấy dữ liệu người khác vừa ghi.
  Rê chuột vào nút để xem giờ của lần tải gần nhất.
- Ngày ghi dạng `22/12/2026`.

## 2. Việc cần làm mỗi tháng

| Thứ tự | Việc | Ai làm | Xem mục |
|---|---|---|---|
| 1 | Cập nhật hộ mới chuyển đến, hộ chuyển đi, xe gửi | Quản trị viên | 3, 5 |
| 2 | Kiểm tra đơn giá | Quản trị viên | 6 |
| 3 | Chốt công nợ của tháng | Quản trị viên hoặc Thủ quỹ | 7 |
| 4 | Nhập tiền điện, nước, internet | Quản trị viên | 8 |
| 5 | In thông báo phí gửi các hộ | Quản trị viên | 9 |
| 6 | Thu tiền, in biên lai | Thủ quỹ | 10, 12 |
| 7 | Xem hộ nợ đọng, xuất báo cáo thu | Quản trị viên, Thủ quỹ | 13 |

Nên chốt công nợ ngay trong tháng. Hộ đã chuyển đi trước lúc chốt sẽ không
được tính phí tháng đó.

## 3. Hộ gia đình, nhân khẩu

### Thêm hộ mới

1. Mở **Hộ gia đình**, bấm **Thêm hộ gia đình** để mở phần nhập.
2. Điền thông tin căn hộ và chủ hộ. Chủ hộ là người tạm trú thì chọn **Loại
   cư trú chủ hộ** là Tạm trú, điền thêm nơi thường trú và thời hạn. Số điện
   thoại gồm 10 chữ số, bắt đầu bằng số 0; không có thì để trống.
3. Bấm **Lưu hộ gia đình**. Ô nào sai thì ô đó viền đỏ, câu báo nằm ngay dưới
   ô. Không thêm nữa thì bấm **Hủy**.

![Màn Hộ gia đình](anh/huong-dan-su-dung/ho-gia-dinh.png)

![Phần nhập hộ mới](anh/huong-dan-su-dung/ho-gia-dinh-them.png)

Mở màn là thấy danh sách hộ, tìm theo mã căn hộ hoặc tên chủ hộ. Mã căn hộ
gõ chữ thường hay chữ hoa đều được, phần mềm lưu chữ hoa. Mã căn hộ
không sửa được: nhập sai mã thì ghi nhận hộ đó chuyển đi rồi thêm lại. Đổi diện
tích thì các tháng đã chốt giữ nguyên số tiền, chỉ các lần chốt sau tính theo
diện tích mới.

### Thêm, sửa người trong hộ

Mở **Nhân khẩu** là thấy mọi người đang ở, xếp theo căn hộ, chủ hộ đứng đầu.
Bấm một ô ở dải số để chỉ xem người thường trú, tạm trú hoặc đang tạm vắng.

Ô **Tạm trú** đếm theo loại cư trú của người đó, còn Trang chính và màn Tạm trú,
tạm vắng đếm đợt đang còn hạn. Hai số khác nhau khi có người tạm trú mà đợt đã
hết hạn hoặc chưa khai báo; khi đó cạnh số có dấu **(!)** kèm số người, bấm vào
để xem đó là ai rồi khai báo lại cho họ.

1. Chọn hộ ở ô **Mọi hộ**, hoặc chọn một người trong hộ.
2. Bấm **Thêm nhân khẩu**, điền thông tin rồi bấm **Lưu nhân khẩu**. Người từ
   đủ 14 tuổi phải có số CCCD 12 chữ số.
3. Sửa: chọn người trong danh sách, bấm **Sửa thông tin**, đổi thông tin rồi bấm **Lưu
   thay đổi**. Không sửa nữa thì bấm **Hủy**.
4. Chỉ muốn xem lý lịch (nơi sinh, quê quán, nghề nghiệp, ngày cấp CCCD…): chọn
   người, bấm **Xem chi tiết**. Dùng được cả với người đã chuyển đi.

Không nhớ người đó ở căn nào thì gõ họ tên, số CCCD hoặc mã căn hộ (không cần
dấu) vào ô tìm, danh sách lọc ngay. Tìm người đã chuyển đi thì đánh dấu thêm
**Hiện cả người đã chuyển đi**.

![Màn Nhân khẩu](anh/huong-dan-su-dung/nhan-khau.png)

### Đổi chủ hộ

1. Ở màn Nhân khẩu, chọn hộ rồi bấm **Đổi chủ hộ**.
2. Chọn **Chủ hộ mới**.
3. Chọn quan hệ mới của chủ hộ cũ, hoặc đánh dấu **Chủ hộ cũ rời hộ (chuyển
   đi)**.
4. Bấm **Lưu chủ hộ mới**. Chủ hộ mới chưa đủ 18 tuổi thì phần mềm hỏi lại.
5. Xem lại quan hệ của những người khác trong hộ, vì vẫn đang ghi theo chủ hộ cũ.

### Chuyển đi

- Một người chuyển đi: màn Nhân khẩu, chọn người, bấm **Ghi nhận chuyển đi**.
- Cả hộ chuyển đi: màn Hộ gia đình, chọn hộ, bấm **Ghi nhận chuyển đi**. Mọi
  người trong hộ được ghi chuyển đi và xe của hộ tự ngừng gửi. Hộ còn nợ thì
  khoản nợ được giữ lại để thu tiếp.

Thao tác này **không hoàn tác được**. Người và hộ đã chuyển đi không bị xóa;
đánh dấu ô **Hiện cả hộ đã chuyển đi** hoặc **Hiện cả người đã chuyển đi** để
xem lại. Nút **Lịch sử biến động** ở màn Nhân khẩu cho biết ai đến, ai đi, đổi
chủ hộ khi nào.

## 4. Tạm trú, tạm vắng

Mở **Tạm trú, tạm vắng** là thấy các đợt của cả tòa nhà, đợt sắp hết hạn đứng
đầu. Bấm một ô ở dải số (Đang tạm vắng, Đang tạm trú, Sắp hết hạn, Đã hết hạn)
để lọc; "Sắp hết hạn" là còn từ 0 đến 7 ngày. Gõ mã căn hộ, tên hoặc số CCCD để
tìm, hoặc chọn một hộ ở ô **Mọi hộ**.

1. Bấm **Thêm khai báo**. Chưa lọc theo hộ thì chọn hộ ngay trong form.
2. Chọn người, chọn loại, nhập từ ngày, đến ngày, lý do. Nơi đến chỉ ghi khi tạm vắng.
3. Bấm **Lưu khai báo**. Không khai nữa thì bấm **Hủy**.

![Màn Tạm trú, tạm vắng](anh/huong-dan-su-dung/tam-tru.png)

Về sớm hoặc gia hạn thì chọn đợt trong danh sách, bấm
**Sửa khai báo** rồi đổi ngày. Khai nhầm người thì không đổi người được: sửa đến ngày
bằng từ ngày, ghi lý do "nhập nhầm", rồi khai đợt mới cho đúng người.

Lập danh sách gửi công an phường:

1. Mở **Báo cáo nhân khẩu**.
2. Chọn loại Tạm vắng hoặc Tạm trú, chọn ngày, bấm **Lập báo cáo**.
3. Bấm **Xuất Excel** hoặc **In báo cáo** (khổ A4 ngang). Xuất xong có nút **Mở
   tệp** và **Mở thư mục**.

## 5. Phương tiện

1. Mở **Phương tiện**, bấm **Đăng ký phương tiện**.
2. Chọn hộ, loại xe, nhập biển số và ngày bắt đầu gửi. Biển số viết có dấu
   chấm, dấu gạch hay không đều được.
3. Bấm **Lưu phương tiện**.

![Màn Phương tiện](anh/huong-dan-su-dung/phuong-tien.png)

- Hộ đổi sang xe khác cùng loại: chọn xe cũ, bấm **Sửa thông tin xe** và đổi biển số. Không
  ngừng xe cũ rồi đăng ký xe mới, vì tháng đó sẽ tính hai xe.
- Không gửi nữa: chọn xe, bấm **Ngừng gửi xe**, chọn ngày ngừng rồi bấm **Ngừng
  gửi xe** lần nữa.
- Bấm ngừng nhầm thì đăng ký lại đúng biển số đó cho cùng hộ; tháng đó vẫn chỉ
  tính một xe.
- Xe đã hẹn ngày ngừng thì vẫn đang gửi tới ngày đó; hộ khác chỉ đăng ký biển số
  ấy được từ ngày đó trở đi.
- Tìm xe: gõ mã căn hộ hoặc biển số vào ô tìm, danh sách lọc ngay khi gõ.
- Gửi hay ngừng giữa tháng đều tính phí cả tháng, không chia theo ngày.
- Tháng đã chốt và hộ đã có phí gửi xe thì đăng ký thêm xe không làm đổi số
  tiền tháng đó. Cần đổi thì sửa số tiền ở màn Chốt công nợ.

## 6. Khoản thu và đơn giá

Mở **Danh mục khoản thu**.

![Màn Danh mục khoản thu](anh/huong-dan-su-dung/danh-muc-khoan-thu.png)

**Đổi đơn giá khoản bắt buộc:** chọn khoản trong danh sách. Ở phần chi
tiết của khoản đó, nhập **Đơn giá mới**, bấm **Cập nhật đơn giá**.

| Khoản | Cách tính | Đơn giá |
|---|---|---|
| Phí dịch vụ | Theo diện tích | Từ 2.500 đến 16.500 đ/m² |
| Phí quản lý | Theo diện tích | Từ 7.000 đ/m² trở lên |
| Phí gửi xe máy | Theo số xe | 70.000 đ/xe, đổi được |
| Phí gửi ô tô | Theo số xe | 1.200.000 đ/xe, đổi được |
| Tiền điện, nước, internet | Theo tệp nhập hằng tháng | Không có đơn giá |

Đơn giá mới chỉ dùng cho các lần chốt sau, tháng đã chốt giữ nguyên. Muốn xem
trước phí của một căn hộ thì chọn Phí dịch vụ hoặc Phí quản lý, nhập diện tích
ở mục **Tính thử phí theo diện tích** rồi bấm **Tính phí**.

**Mở một quỹ tự nguyện:** bấm **Tạo khoản thu**, nhập tên, ngày bắt đầu, ngày kết thúc. **Hình thức
đóng góp** chọn "Hộ tự chọn mức đóng góp" hoặc "Mức đóng góp cố định cho mỗi hộ" (nhập thêm số tiền). Bấm **Lưu khoản
thu**.

**Ngừng thu sớm:** chọn quỹ trong danh sách, bấm **Ngừng thu**. Quỹ đã ngừng
thu không nhận đóng góp nữa nhưng vẫn có trong thống kê. Bấm nhầm thì bấm **Thu
trở lại**.

## 7. Chốt công nợ

Chốt công nợ là tính tiền phải nộp của mọi hộ cho một tháng. Phải chốt xong mới
nhập tiền điện, nước, internet, in thông báo và thu phí của tháng đó.

1. Mở **Chốt công nợ**, chọn tháng. Tháng chưa chốt thì bên dưới là các tháng đã
   chốt gần đây; bấm một tháng để mở tháng đó.
2. Bấm **Chốt công nợ**, đọc lại tháng trong hộp hỏi rồi bấm **Chốt công nợ**
   lần nữa. Chốt rồi thì không bỏ chốt được. Phần mềm báo số khoản, số hộ và
   tổng tiền.

![Màn Chốt công nợ](anh/huong-dan-su-dung/chot-cong-no.png)

- Chỉ chốt được tháng này hoặc tháng đã qua.
- Chốt xong mà có điều cần xem lại, ví dụ hộ chưa có diện tích nên không được
  tính phí, thì hiện nút **Có … lưu ý**; bấm để đọc.
- Chốt lại một tháng đã chốt thì chỉ thêm khoản còn thiếu, không đổi khoản đã
  có. Khoản thêm mới, kể cả của tháng cũ, tính theo đơn giá hiện nay ở Danh mục
  khoản thu.
- Sửa tiền của một hộ, ví dụ miễn giảm: chọn khoản, bấm **Sửa số tiền**, nhập
  số mới và lý do, bấm **Lưu số tiền**. Giảm tiền thì bắt buộc ghi lý do. Nhập 0
  nếu miễn hẳn. Khoản đã sửa có dấu "Đã sửa" dưới tên khoản; chọn khoản đó để
  biết ai sửa, lúc nào, từ bao nhiêu thành bao nhiêu.
- Khoản đã thu tiền thì phải hủy phiếu thu trước khi sửa.

## 8. Nhập tiền điện, nước, internet

Chuẩn bị một tệp CSV. Cách dễ nhất là gõ trong Excel, bốn cột như dưới đây, rồi
chọn Save As (Lưu thành) với kiểu **CSV UTF-8 (Comma delimited)**:

| ma_can_ho | loai_dich_vu | ky | so_tien |
|---|---|---|---|
| A0601 | DIEN | 12/2026 | 452000 |
| A0601 | NUOC | 12/2026 | 118000 |
| A1205 | INTERNET | 12/2026 | 220000 |

- Dòng đầu phải ghi đúng bốn tên cột như bảng.
- `loai_dich_vu` chỉ nhận `DIEN`, `NUOC`, `INTERNET`.
- `ky` là tháng thu tiền ở chung cư, dạng `12/2026`, và tháng đó phải đã chốt
  công nợ. Tiền điện tháng 11 mà thu trong tháng 12 thì ghi `12/2026`. Nên định
  dạng cột này là Văn bản (Text) trong Excel để không bị tự đổi thành ngày.
- `so_tien` viết liền, không dấu chấm, từ 1 đến 100000000.

Cách nhập:

1. Mở **Nhập tiền điện, nước, internet**, bấm **Chọn tệp CSV...**. Chưa có tệp thì
   bấm **Lưu tệp mẫu** để lấy tệp có sẵn bốn cột. Các tháng đã nhập hiện ngay bên dưới.
2. Xem cột **Kết quả**. Có dòng lỗi thì sửa trong tệp, lưu lại rồi bấm **Kiểm
   tra lại**.
3. Mọi dòng đều hợp lệ thì bấm **Nhập vào công nợ**.

![Tệp có dòng sai](anh/huong-dan-su-dung/nhap-thu-ho-tep-sai.png)

Chỉ cần một dòng sai là cả tệp chưa được nhập. Mỗi hộ, mỗi dịch vụ, mỗi tháng
chỉ nhập một lần; nhập rồi mà số tiền sai thì sửa ở màn Chốt công nợ.

## 9. Thông báo phí

1. Mở **Thông báo phí**, chọn tháng đã chốt.
2. Chọn một hộ, bấm **Xem trước** hoặc **In hộ này**.
3. Muốn in cả chung cư thì bấm **In cho tất cả**. Chỉ in các hộ đang ở và còn
   khoản phải nộp.

![Thông báo phí của một hộ](anh/huong-dan-su-dung/thong-bao-phi.png)

Thông báo ghi khoản của tháng, các khoản tháng trước chưa nộp và tổng phải nộp.
Khoản đã sửa tiền có dòng "Đã điều chỉnh, số tiền ban đầu là …"; lý do sửa không in. Khoản
qua hạn nộp tính tới ngày in thì ghi "Quá hạn".

Muốn thông báo ghi nơi nộp, số tài khoản và điện thoại liên hệ, nhờ người phụ
trách cài đặt điền tệp `thong-tin-thu-phi.properties` trong thư mục `config` (cách
điền ở [setup.md](setup.md), mục 3). Dòng nào để trống thì không in.

## 10. Thu tiền

Mở **Thu phí**. Tab **Tra cứu phí** cho biết cả tòa nhà còn nợ bao nhiêu, hộ còn
nợ đứng trước. Gõ mã căn hộ hoặc tên chủ hộ (không cần dấu) để tìm. Chọn hộ rồi bấm **Thu
tiền hộ này** để sang tab thu tiền với hộ đã chọn sẵn.

Thu tiền ở tab **Thu khoản bắt buộc**:

1. Bấm một hộ trong danh sách hộ còn nợ, hoặc gõ mã căn hộ, tên chủ hộ rồi nhấn
   Enter.
2. Đánh dấu các khoản hộ nộp. Hộ nộp hết thì bỏ qua bước này.
3. Hộ đóng thêm quỹ thì nhập số tiền ở khung **Đóng góp cùng phiếu**.
4. Chọn **Hình thức thanh toán**: Tiền mặt hoặc Chuyển khoản. Người nộp không
   phải chủ hộ thì ghi tên vào ô **Người nộp**; để trống thì phiếu ghi tên chủ
   hộ.
5. Đối chiếu hộ và **Tổng phiếu** với số tiền nhận được, rồi bấm **Xác nhận
   thu**. Hộ nộp hết thì bấm **Thu tất cả khoản còn nợ**, đọc lại hộ, số khoản, tổng tiền,
   hình thức trong hộp hỏi rồi bấm nút **Thu …**; công nợ của hộ về 0. Bấm
   **Hủy** thì chưa lưu gì. Chưa chọn hộ thì chưa có nút này;
   hộ không còn nợ thì nút này mờ; nút
   **Xác nhận thu** chỉ sáng khi đã chọn khoản hoặc nhập tiền quỹ (nhập 0 là
   ghi hộ không đóng), rê chuột vào nút mờ để
   xem cần làm gì. Lần nào thu tất cả phần mềm cũng hỏi như
   vậy, kể cả khi lần trước mất mạng lúc lưu.

![Thu khoản bắt buộc](anh/huong-dan-su-dung/thu-khoan.png)

Lập phiếu xong, bấm **In biên lai** cạnh câu báo để xem trước và in ngay (mục
12).

Bấm **Xác nhận thu** là phiếu được lập ngay, không hỏi lại. Chuyển qua lại giữa
ba tab không mất dữ liệu đang nhập; mỗi tab tự đọc lại số mới nhất. Mỗi khoản thu đủ
hoặc chưa thu, không thu một phần của một khoản. Lập nhầm thì hủy phiếu (mục
12) rồi lập lại.

## 11. Đóng góp tự nguyện

Hộ chỉ đóng quỹ thì dùng tab **Đóng góp tự nguyện** trong màn Thu phí:

1. Chọn hộ, nhập số tiền ở quỹ hộ muốn đóng.
2. Chọn hình thức thanh toán, bấm **Lưu đóng góp**.

![Đóng góp tự nguyện](anh/huong-dan-su-dung/dong-gop.png)

- **Để trống**: chưa hỏi hộ, chưa ghi gì.
- **Nhập 0**: đã hỏi, hộ không đóng.

Lập phiếu xong, bấm **In biên lai** cạnh câu báo để in ngay. Phiếu 0 đồng không
có nút này.

Một hộ đóng nhiều lần cho cùng một quỹ được; phần mềm cộng các lần lại.

## 12. In biên lai, hủy phiếu

Mở **Phiếu thu**: màn hiện phiếu của tháng này; tháng này chưa có phiếu thì hiện
tháng gần nhất có phiếu và ghi rõ. Chọn tháng khác hoặc **Tất cả các
tháng**, lọc theo trạng thái, hình thức thanh toán, hoặc gõ mã căn hộ. Gõ số
biên lai thì phần mềm tìm trong mọi tháng. Danh sách dài thì bấm **Xem thêm**.
Chọn một phiếu để thấy người nộp, ghi chú, từng khoản đã thu; phiếu đã hủy còn ghi ai
hủy, lúc nào, vì sao.

![Màn Phiếu thu](anh/huong-dan-su-dung/phieu-thu.png)

**In biên lai:** phiếu vừa lập thì in được ngay ở màn Thu phí (mục 10, 11).
Phiếu lập trước đó, hoặc in lại: chọn phiếu, bấm **Xem trước / In biên lai**, rồi
bấm **In** và chọn máy in. Từ lần in thứ hai, biên lai có chữ "BẢN IN LẠI". Phiếu 0 đồng
không in biên lai.

![Biên lai](anh/huong-dan-su-dung/bien-lai.png)

**Hủy phiếu lập nhầm:**

1. Chọn phiếu, bấm **Hủy phiếu**.
2. Nhập lý do, bấm **Tiếp tục**.
3. Đọc lại số tiền và mã căn hộ, bấm **Hủy phiếu** lần nữa.

![Hộp xác nhận hủy phiếu](anh/huong-dan-su-dung/huy-phieu.png)

Chỉ hủy được trong ngày lập phiếu; Thủ quỹ chỉ hủy phiếu của mình. Phiếu đã hủy
vẫn được lưu và không khôi phục được. Các khoản trong phiếu trở lại chưa nộp.

## 13. Nợ đọng, thống kê, báo cáo Excel

- **Hộ nợ đọng:** các hộ còn nợ từ 3 tháng đã chốt trở lên, kể cả hộ đã chuyển
  đi. Chọn **Nợ từ 1 tháng** hoặc **Nợ từ 2 tháng** để xem rộng hơn; không hộ nào
  nợ từ 3 tháng thì có sẵn nút xem mức 1 tháng. Bảng có
  số điện thoại và tháng nợ cũ nhất; cửa sổ rộng có thêm cột tiền điện, nước,
  internet. Bấm số **Nợ từ 3 tháng** hoặc **Nợ 1–2 tháng** ở trên bảng để chỉ xem
  các hộ đó, bấm lại để xem mọi hộ còn nợ. Bấm một hộ
  để xem từng khoản còn nợ ở bên cạnh. **Xuất Excel**
  lưu danh sách đang xem để gọi điện nhắc nợ.
- **Thống kê theo khoản thu:** mở màn là thấy mọi khoản bắt buộc của tháng chốt
  gần nhất: phải thu, đã thu, còn nợ; dòng **Tổng cộng** luôn nằm dưới
  bảng. Bấm một dòng, hoặc chọn ở ô **Khoản
  thu**, để xem hộ nào đã nộp, chưa nộp. Ở biểu đồ dưới bảng, thanh nhạt là phải
  thu, phần đậm là đã thu, cuối thanh ghi số còn nợ; bấm một thanh để chọn
  khoản đó. Khoản tự nguyện tính cả đợt, chỉ
  liệt kê hộ đã đóng góp. **Xuất Excel** lưu bảng đang xem. Số tính theo tháng
  của khoản: phí tháng 11 thu trong tháng 12 vẫn nằm ở tháng 11, nên có thể
  khác Báo cáo thu.
- **Báo cáo thu:** mở ở tháng này, chưa có phiếu thì mở tháng gần nhất có phiếu.
  Chọn tháng khác thì danh sách đổi ngay. Biểu đồ **Thu theo
  tuần** tách tiền mặt và chuyển khoản; **Cộng dồn trong tháng** cho biết tới mỗi
  ngày đã thu bao nhiêu.
  Bấm **Xuất Excel** ở phía trên, chọn nơi lưu tệp; xong thì bấm
  **Mở tệp** hoặc **Mở thư mục** để xem ngay. Ô chọn tháng gồm tháng này và mọi tháng đã có phiếu thu. Danh sách trên màn ghi
  đủ số tiền của từng biên lai; trong tệp Excel, bảng danh sách không gồm tiền
  điện, nước, internet nên có thể nhỏ hơn. Ô chọn hình thức lọc cả dải số tổng,
  biểu đồ và danh sách trên màn; tệp Excel luôn tính cả tháng.
  Không có phiếu nào thì **Xuất Excel** tắt.
- Cửa sổ thấp thì biểu đồ tự thu lại, bấm **Hiện biểu đồ** để mở.
- **Đối chiếu quỹ:** chọn **Tất cả hình thức**, dùng ba ô số trên cùng của Báo cáo thu. So **Tiền mặt**
  với tiền thu được trong két, **Chuyển khoản** với sao kê ngân hàng của tháng.
  **Tổng đã nhận** gồm cả tiền điện, nước, internet; bấm **(?)** cạnh số đó để
  xem riêng phần này.

![Báo cáo thu](anh/huong-dan-su-dung/bao-cao-thu.png)

Trong tệp Excel, mỗi phiếu thu là một dòng, mỗi khoản thu là một cột, có dòng
tổng. Phiếu đã hủy không được tính. Tiền điện, nước, internet nằm ở mục riêng vì
không phải tiền của chung cư. Hai cột cuối là hình thức và ghi chú của phiếu.
Cuối tệp có mục "Đối chiếu quỹ": Tổng đã nhận
bằng tổng của hai mục trên cộng lại.

## 14. Tài khoản và nhật ký

**Đổi mật khẩu của mình:** mở **Tài khoản**, tab **Tài khoản của tôi**, nhập mật
khẩu hiện tại và mật khẩu mới (ít nhất 8 ký tự), bấm **Đổi mật khẩu**. Nên đổi
ngay lần đăng nhập đầu tiên.

Quản trị viên có thêm hai tab:

- **Tạo tài khoản:** nhập tên đăng nhập, họ tên, vai trò, mật khẩu. Mỗi người
  dùng một tài khoản riêng để biết ai thu, ai hủy phiếu.
- **Quản lý tài khoản:** chọn một người để **Đổi vai trò**, **Khóa tài khoản**
  hoặc **Đặt lại mật khẩu**. Mật khẩu tạm chỉ hiện một lần, hãy báo cho người
  dùng ngay.

![Quản lý tài khoản](anh/huong-dan-su-dung/tai-khoan.png)

Bạn không tự khóa hay tự đổi vai trò của chính mình được.

**Nhật ký thao tác** cho biết ai sửa gì, lúc nào, giá trị cũ và mới. Nhật ký chỉ
để xem. Mở màn là thấy 30 ngày gần nhất; đổi ngày, chọn người thực hiện, chọn
loại thao tác hoặc gõ mã căn hộ, số biên lai, tên người để tìm. Mỗi lần hiện 200
dòng, bấm **Xem thêm** để xem tiếp. Chọn một dòng để đọc đủ nội dung.

## 15. Lỗi thường gặp

| Phần mềm báo | Cách xử lý |
|---|---|
| "Không thể kết nối tới máy chủ dữ liệu…" khi đang dùng | Kiểm tra mạng rồi bấm lại; không cần mở lại phần mềm. Mạng chập chờn thì cửa sổ có thể đứng tới khoảng 30 giây rồi mới báo. Vẫn lỗi thì báo Quản trị viên, kèm nội dung ở mục **Chi tiết kỹ thuật** dưới câu báo |
| "Không lưu được dữ liệu. Vui lòng thử lại." | Lần lưu đó chưa ghi gì, bấm lưu lại |
| "Dữ liệu đang được xử lý ở máy khác…" | Người khác đang lưu cùng dữ liệu. Chờ ít giây rồi bấm lại |
| "Chưa rõ nhân khẩu đã được lưu hay chưa…" | Bấm **Tải lại** và tìm tên người đó. Chưa có thì mới lưu lại, để không bị trùng |
| "Đã xảy ra lỗi ngoài dự kiến…" | Bấm lại. Vẫn lỗi thì báo Quản trị viên |
| "Phiếu chưa lưu. Nội dung đã nhập còn nguyên…" ở màn Thu phí | Phiếu chắc chắn chưa ghi. Có mạng lại thì bấm lưu lần nữa |
| "Chưa tải được dữ liệu." trong bảng | Bảng trống vì mất kết nối, không phải vì chưa có dữ liệu. Có mạng lại thì bấm **Tải lại**; màn không có nút đó thì mở lại màn |
| "Chưa rõ phiếu PT-… đã lưu hay chưa" | Đừng thu tiền lần nữa; câu này còn hiện tới khi kiểm xong phiếu. Có mạng lại thì bấm lưu: phần mềm kiểm phiếu đó trước và không ghi trùng. Cũng có thể mở màn Phiếu thu, tìm đúng số biên lai trong câu báo |
| "Không mở được BlueMoon" | Báo không kết nối được thì kiểm tra mạng rồi mở lại. Báo chưa được cài đặt, bị từ chối hoặc chưa được cấp quyền thì mở lại không hết: báo Quản trị viên, kèm nội dung ở mục **Chi tiết kỹ thuật** |
| "Tên đăng nhập hoặc mật khẩu không đúng." | Kiểm tra phím Caps Lock và bộ gõ tiếng Việt. Quên mật khẩu thì nhờ Quản trị viên đặt lại |
| "Tài khoản này đã bị khóa." | Nhờ Quản trị viên mở khóa |
| Không thấy một mục trên menu | Vai trò của bạn không dùng mục đó, xem bảng ở mục 1 |
| "Số CCCD phải gồm đúng 12 chữ số." | Nhập đủ 12 số, không có dấu cách |
| Báo biển số đang được, hoặc còn, gửi ở căn hộ khác | Kiểm tra lại biển số; xe đã đổi chủ thì ngừng gửi ở hộ cũ trước. Đã hẹn ngày ngừng thì đăng ký ở hộ mới từ ngày đó |
| Công nợ tháng chưa được chốt | Chốt tháng đó ở màn Chốt công nợ |
| Khoản đã thu tiền "nên không thể sửa" khi sửa số tiền | Hủy phiếu thu nêu trong câu báo rồi sửa |
| Nút **Hủy phiếu** bị mờ | Phiếu đã hủy, không lập trong hôm nay, hoặc do người khác lập (với Thủ quỹ) |
| Ô viền đỏ, dưới ô có câu "Vui lòng nhập…" hoặc "Vui lòng chọn…" | Điền ô đó rồi bấm lưu lại; con trỏ đã ở ô sai đầu tiên |
| "Vui lòng chọn hình thức thanh toán." | Chọn Tiền mặt hoặc Chuyển khoản |
| Tệp tiền điện, nước, internet báo sai dòng tiêu đề | Dòng đầu phải là `ma_can_ho,loai_dich_vu,ky,so_tien` |
| Tệp tiền điện, nước, internet báo tháng sai dạng | Excel đã đổi `12/2026` thành ngày; định dạng cột là Văn bản rồi gõ lại |
| "Chưa lưu được tệp Excel" | Đóng tệp đang mở trong Excel rồi xuất lại |
| "Tháng MM/yyyy không có dữ liệu thu." | Tháng đó chưa có phiếu thu nào còn hiệu lực; kiểm tra lại tháng đã chọn |
| "Chưa in được. Nếu bạn vừa hủy thì bỏ qua…" | Vừa bấm Hủy khi lưu PDF thì không cần làm gì; nếu không, kiểm tra máy in rồi in lại. Lần này không tính là đã in |
| "Không tìm thấy máy in." | Bật máy in, kiểm tra dây hoặc mạng, rồi in lại |

**Ngày giờ trên máy:** phần mềm luôn dùng giờ Việt Nam, nhưng "hôm nay" lấy theo
đồng hồ của máy đang dùng. Đồng hồ sai ngày thì thẻ "Tôi đã thu hôm nay", tháng mở
sẵn và danh sách quỹ đang thu cũng sai theo, nên bật tự chỉnh giờ trong Windows.
Giờ ghi trên phiếu thu và hạn hủy phiếu trong ngày theo giờ máy chủ.

Dữ liệu được sao lưu theo hướng dẫn ở [backup-restore.md](backup-restore.md),
do Quản trị viên làm.
