# Đặc tả yêu cầu phần mềm (SRS) – BlueMoon v1.0

**Bản v2.0.1**, cập nhật ngày 22/12/2026, theo bản phát hành
[v2.0.1](../releases/v2.0.1.md). Trạng thái các chức năng tính theo nhánh
`main` tại commit phát hành; kết quả UAT ở
[uat-lan-2.md](../testing/uat-lan-2.md).

Tài liệu đặc tả yêu cầu phần mềm (Software Requirements Specification,
viết tắt SRS) mô tả phần mềm phải làm gì, cho ai và trong điều kiện nào,
để mọi người trong nhóm và người chấm hiểu cùng một cách. Bố cục theo
chuẩn IEEE 830 rút gọn. Tài liệu không chép lại nguyên văn các tệp yêu cầu
gốc mà tóm tắt và dẫn link tới đó; khi hai nơi khác nhau, **tệp gốc là
căn cứ**.

## Mục lục

1. [Giới thiệu](#1-giới-thiệu)
2. [Mô tả tổng quan](#2-mô-tả-tổng-quan)
3. [Yêu cầu chức năng](#3-yêu-cầu-chức-năng)
4. [Yêu cầu phi chức năng](#4-yêu-cầu-phi-chức-năng)
5. [Yêu cầu dữ liệu](#5-yêu-cầu-dữ-liệu)
6. [Giao diện](#6-giao-diện)
7. [Hạn chế và việc còn lại](#7-hạn-chế-và-việc-còn-lại)
8. [Phụ lục A. Truy vết US – UC – AC](#8-phụ-lục-a-truy-vết-us--uc--ac)

## 1. Giới thiệu

### 1.1. Mục đích

Tài liệu này đặc tả yêu cầu của **BlueMoon**, phần mềm quản lý cư dân và
thu phí cho chung cư BlueMoon, làm trong môn Nhập môn Công nghệ phần mềm
(IT3180) của nhóm 16. Người đọc gồm giảng viên, các thành viên nhóm (để
làm và kiểm thử đúng yêu cầu) và người đóng vai Ban quản trị khi nghiệm
thu.

### 1.2. Phạm vi sản phẩm (v1.0)

BlueMoon là ứng dụng máy tính để bàn viết bằng Java, dữ liệu lưu tập trung
trên một máy chủ MySQL để nhiều máy cùng dùng. Bản v1.0 thay cho sổ hộ
khẩu, sổ thu và các tệp Excel đang dùng (xem
[02-as-is-scenario.md](02-as-is-scenario.md)), gồm bảy nhóm chức năng:

| Nhóm | Phần mềm làm gì |
|---|---|
| Cư trú | Quản lý hộ gia đình, nhân khẩu, tạm trú, tạm vắng, đổi chủ hộ, chuyển đi, lịch sử biến động, báo cáo cho công an phường |
| Khoản thu | Đơn giá phí dịch vụ, phí quản lý; khoản thu tự nguyện theo đợt; chốt công nợ hằng tháng; sửa khoản phải nộp; thông báo phí |
| Thu phí | Tra cứu theo mã phòng, thu tiền, ghi đóng góp tự nguyện, in biên lai, hủy phiếu thu |
| Thống kê | Tổng thu tháng, hộ nợ quá 3 tháng, thống kê theo khoản thu, xuất báo cáo Excel |
| Hệ thống | Tài khoản, đăng nhập, phân quyền, nhật ký thao tác, sao lưu |
| Phí gửi xe (v2.0) | Đăng ký, sửa, ngừng phương tiện theo hộ; tự tính phí gửi xe khi chốt công nợ |
| Thu hộ (v2.0) | Nhập tệp CSV tiền điện, nước, internet; thu cùng phí chung cư, tách riêng trong thống kê, báo cáo |

Phí gửi xe (US-024) và thu hộ điện, nước, internet (US-025) có từ bản
v2.0.0. Cư dân không có tài khoản và không dùng phần mềm
(giả định 2).

### 1.3. Thuật ngữ và chữ viết tắt

Thuật ngữ nghiệp vụ (hộ gia đình, khoản thu, chốt công nợ, phiếu thu, số
biên lai…) dùng đúng một tên theo [thuat-ngu.md](../thuat-ngu.md). Bảng
dưới chỉ giải thích các chữ viết tắt và thuật ngữ về yêu cầu dùng trong
tài liệu này.

| Thuật ngữ | Nghĩa |
|---|---|
| SRS | Đặc tả yêu cầu phần mềm, chính là tài liệu này |
| BQT | Ban quản trị chung cư; dùng phần mềm với vai trò Quản trị viên |
| User story (US) | Một yêu cầu viết dạng "Là …, tôi muốn …, để …", mã US-xxx. Câu chuyện kỹ thuật có mã TS-xxx |
| Use case (UC) | Một chức năng nhìn từ phía người dùng, có tác nhân và luồng bước; mã UC001 – UC024 |
| Tiêu chí chấp nhận (AC) | Điều kiện cụ thể để một user story được coi là làm xong, dạng "Giả sử … khi … thì …", mã AC-xxx |
| Giả định | Quyết định nhóm tự chốt khi đề bài chưa nói rõ; đánh số 1–52 trong [11-chot-va-gia-dinh.md](11-chot-va-gia-dinh.md) |
| Yêu cầu phi chức năng (NFR) | Yêu cầu về chất lượng (bảo mật, hiệu năng, dễ dùng…), không phải một chức năng cụ thể; mã NFR-xxx |
| Epic, Feature | Nhóm lớn (EPIC-01 – EPIC-07) và nhóm nhỏ (F-01 – F-21) gom các user story |
| MoSCoW | Cách xếp ưu tiên: Must (bắt buộc), Should (nên có), Could (có thì tốt), Won't (không làm ở bản này) |
| Truy vết | Đối chiếu hai chiều giữa các mức yêu cầu: mong muốn thô (RAW) → user story → use case → AC → test |
| CSDL | Cơ sở dữ liệu (MySQL) |
| CCCD | Căn cước công dân |
| Sprint | Một vòng làm việc một tuần của nhóm theo Scrum |

### 1.4. Tài liệu tham khảo

| Tài liệu | Nội dung |
|---|---|
| [01-wish-list.md](01-wish-list.md) | 40 mong muốn thô RAW-001 – RAW-040 thu từ các bên liên quan và tài liệu |
| [02-as-is-scenario.md](02-as-is-scenario.md), [03-visionary-scenario.md](03-visionary-scenario.md) | Quy trình hiện tại và quy trình kỳ vọng |
| [04-nfr.md](04-nfr.md) | Yêu cầu phi chức năng NFR-001 – NFR-009 |
| [05-raw-log.md](05-raw-log.md) | Nhật ký thu thập yêu cầu |
| [06-epic-feature-list.md](06-epic-feature-list.md) | Danh sách Epic, Feature |
| [07-user-stories.md](07-user-stories.md) | Nội dung đầy đủ của 27 user story, 4 câu chuyện kỹ thuật và 79 AC |
| [08-product-backlog.md](08-product-backlog.md) | Ưu tiên MoSCoW, Story Point |
| [09-traceability-matrix.md](09-traceability-matrix.md) | Ma trận RAW – Epic – Feature – US – AC |
| [10-definition-of-done.md](10-definition-of-done.md) | Tiêu chí hoàn thành một story |
| [11-chot-va-gia-dinh.md](11-chot-va-gia-dinh.md) | 52 giả định đã chốt |
| [phan-quyen.md](../design/phan-quyen.md) | Ma trận chức năng – vai trò |
| [nhat-ky-thao-tac.md](../design/nhat-ky-thao-tac.md) | Danh sách thao tác phải ghi nhật ký |
| [ui.md](../design/ui.md) | Quy tắc giao diện chung |
| [so-do/README.md](../design/so-do/README.md) | Use case, ERD, DFD, lược đồ CSDL, máy trạng thái, đặc tả UC009, UC014, UC017, UC024 |
| [kien-truc.md](../design/kien-truc.md) | Kiến trúc mã nguồn |
| [database/schema.sql](../../database/schema.sql) | Lược đồ CSDL cài đặt |
| [testing/test-case.md](../testing/test-case.md) | Tài liệu kiểm thử, bảng truy vết AC → test |
| Bộ bài tập IT3180 | Đề bài, kích thước màn hình, chương 7 (lịch sử nhân khẩu), chương 9 (kiểm thử) |

### 1.5. Cách đọc tài liệu

Mục 2 cho bức tranh chung: ai dùng, dùng để làm gì, luồng công việc chính.
Mục 3 liệt kê từng chức năng kèm mã US, UC, AC và trạng thái. Mục 4 – 6 là
yêu cầu chất lượng, dữ liệu và giao diện. Mục 7 nói thẳng phần chưa làm.
Phụ lục A dùng để tra từ một mã sang các mã liên quan.

## 2. Mô tả tổng quan

### 2.1. Bối cảnh sản phẩm

Hiện nay Ban quản trị ghi hộ khẩu bằng sổ và Excel, Thủ quỹ ghi tiền thu
vào sổ thu rồi cộng bằng tay. Các điểm đau chính: hay cộng nhầm, không
biết ai đã thu, khó tìm hộ nợ lâu, thiếu lịch sử thay đổi nhân khẩu
([02-as-is-scenario.md](02-as-is-scenario.md)). BlueMoon gom mọi dữ liệu
về một CSDL dùng chung, tự tính phí, tự cộng tổng và ghi lại người làm.

Sơ đồ luồng dữ liệu mức ngữ cảnh dưới đây cho thấy phần mềm là một khối,
trao đổi dữ liệu với hai vai trò người dùng.

![DFD mức ngữ cảnh](../design/so-do/dfd-ngu-canh.png)

### 2.2. Tác nhân

Phần mềm có hai vai trò đăng nhập (giả định 2). Quyền chi tiết theo từng
màn hình ở [phan-quyen.md](../design/phan-quyen.md).

| Tác nhân | Là ai | Được làm |
|---|---|---|
| Quản trị viên | Thành viên Ban quản trị | Mọi chức năng, gồm quản lý tài khoản, hộ và nhân khẩu, đơn giá, khoản thu tự nguyện, xem nhật ký (AC-061) |
| Thủ quỹ | Người của Ban quản trị phụ trách thu phí; Bộ bài tập gọi là Kế toán | Thu phí, tra cứu phí, ghi đóng góp; chốt công nợ, sửa khoản phải nộp, xuất báo cáo thu, xem tổng thu tháng, hộ nợ đọng (không có số điện thoại), thống kê theo khoản thu (giả định 51); không xem được nhân khẩu (AC-060, AC-062) |

Cư dân và công an phường **không** dùng phần mềm: cư dân nhận biên lai và
thông báo phí in ra; công an nhận danh sách tạm vắng do Quản trị viên xuất.

### 2.3. Sơ đồ use case tổng quan

Sơ đồ dưới đây có 24 use case UC001 – UC024, chia bốn nhóm cộng nhóm tài
khoản. "Người dùng" là tác nhân chung; Quản trị viên và Thủ quỹ kế thừa
nó. Bảng mã UC đầy đủ ở [so-do/README.md, mục 2](../design/so-do/README.md#2-use-case-mã-chung).

![Use case tổng quan](../design/so-do/use-case-tong-quan.png)

Sơ đồ use case từng nhóm:
[Cư trú](../design/so-do/use-case-cu-tru.png),
[Khoản thu](../design/so-do/use-case-khoan-thu.png),
[Thu phí](../design/so-do/use-case-thu-phi.png),
[Thống kê](../design/so-do/use-case-thong-ke.png).

### 2.4. Luồng nghiệp vụ chính

Luồng dưới đây là một tháng làm việc điển hình, từ lúc đăng nhập tới khi
xem kết quả thu. Mỗi bước ghi chức năng và trạng thái trên `main`.

1. **Đăng nhập** (UC001, US-021). Quản trị viên hoặc Thủ quỹ gõ tên đăng
   nhập và mật khẩu. Đúng thì vào Trang chính, menu chỉ hiện các mục vai
   trò đó được dùng (US-022). *Đã có.*
2. **Chuẩn bị danh mục khoản thu** (UC011, UC012; US-005, US-006). Quản trị
   viên kiểm tra đơn giá phí dịch vụ (2.500 – 16.500 đ/m²) và phí quản lý
   (từ 7.000 đ/m²); khi có đợt vận động thì tạo khoản thu tự nguyện, vd
   "Quỹ vì người nghèo 2026" thu từ 01/12/2026 đến 31/01/2027. *Đã có.*
3. **Chốt công nợ đầu tháng** (UC014, US-009). Trang chính nhắc "Công nợ
   tháng 12/2026 chưa được chốt." Thủ quỹ mở màn Chốt công nợ, chọn tháng
   rồi bấm chốt; phần mềm tạo khoản phải nộp cho mọi hộ đang ở, số tiền =
   diện tích × đơn giá, vd căn 72,5 m² với phí dịch vụ 5.000 đ/m² phải nộp
   362.500 đ. *Đã có.*
4. **Sửa khoản phải nộp nếu cần** (UC013, US-008), vd miễn phí cho hộ khó
   khăn; giảm tiền phải ghi lý do (giả định 74); khoản đã có phiếu thu thì
   không sửa được. *Đã có (AC-025,
   AC-026).*
5. **In thông báo phí** cho từng hộ (UC015, US-015), có màn xem trước.
   *Đã có.*
6. **Thu phí khi cư dân đến đóng.** Thủ quỹ gõ mã phòng để xem các khoản
   chưa đóng (UC016, US-010), chọn tiền mặt hoặc chuyển khoản, bấm "Thu tất
   cả" hoặc chọn từng khoản rồi xác nhận (UC017, US-011, US-012). *Đã có.* Cùng
   lúc, Thủ quỹ ghi đóng góp tự nguyện cho các
   quỹ đang mở (UC018, US-007), mỗi lần lưu là một phiếu thu có số biên
   lai `PT-2026-00001`. *Đã có.*
7. **In biên lai, hủy phiếu thu nhầm trong ngày** (UC019, UC020; US-013,
   US-014). *Đã có* (hủy phiếu ở #178).
8. **Xem kết quả thu** (UC021 – UC024; US-016 – US-019): tổng thu tháng
   trên Trang chính, hộ nợ từ 3 tháng, tổng thu từng quỹ, xuất báo cáo
   Excel theo mẫu sổ thu cũ. *Đã có: tổng thu tháng, tỷ lệ thu tháng,
   biểu đồ 6 tháng, Hộ nợ đọng, Thống kê theo khoản thu, Báo cáo thu.*

Mọi bước ghi dữ liệu ở trên đều tự ghi một dòng nhật ký thao tác (TS-002),
Quản trị viên xem lại được ở màn Nhật ký thao tác.

Nhận xét: cả tám bước đã chạy được trên `main`; UAT đã chạy từ bước
thêm hộ đến hủy phiếu thu.

### 2.5. Ràng buộc

| Ràng buộc | Nội dung | Căn cứ |
|---|---|---|
| Nền tảng | Ứng dụng máy tính để bàn Java 21, giao diện JavaFX; CSDL MySQL 8 tập trung | RAW-024, NFR-007, TS-003 |
| Kiến trúc | Bốn tầng View → Controller → Service → DAO; mỗi tầng chỉ gọi tầng ngay dưới | [kien-truc.md](../design/kien-truc.md) |
| Tiền tệ | Số tiền tính theo đồng, không có phần lẻ; làm tròn đến đồng | AC-018, giả định 23 |
| Giờ hệ thống | Thời điểm lập phiếu, năm của số biên lai lấy theo giờ máy chủ dữ liệu (múi giờ Việt Nam) | Giả định 38 |
| Không xóa dữ liệu | Hộ, nhân khẩu chỉ đổi trạng thái "đã chuyển đi"; phiếu hủy vẫn giữ; nhật ký không sửa, xóa được | Giả định 7, 28, 44 |
| Pháp lý | CCCD bắt buộc từ đủ 14 tuổi (Luật Căn cước 2023); dân tộc, tôn giáo là dữ liệu nhạy cảm (Nghị định 13/2023/NĐ-CP) | Giả định 5, 48 |
| Màn hình | Màn chính 1440×1024, các màn chức năng 1120×645 theo Bộ bài tập | [ui.md](../design/ui.md) |
| Thời gian | Bốn Sprint một tuần và một tuần chốt; phát hành v1.0.0 ngày 15/12/2026, v2.0.0 ngày 21/12/2026, bản vá v2.0.1 ngày 22/12/2026 | Issue #74 |

### 2.6. Giả định và phụ thuộc

Nhóm đã chốt 76 giả định cho những chỗ đề bài chưa nói rõ; toàn văn và
ngày chốt ở [11-chot-va-gia-dinh.md](11-chot-va-gia-dinh.md). Các giả định
ảnh hưởng nhiều tới yêu cầu:

- Có đúng hai vai trò; chỉ Quản trị viên tạo tài khoản (giả định 2, 18).
- Đơn giá ngoài khoảng bị **chặn**, không chỉ cảnh báo; trùng CCCD cũng bị
  chặn (giả định 6, 14).
- Chốt lại cùng tháng chỉ bổ sung khoản còn thiếu; hộ chưa có diện tích bị
  bỏ qua (giả định 15, AC-029).
- Ghi 0 đ cho quỹ là "không đóng", khác "chưa thu" (giả định 29).
- Số biên lai `PT-<năm>-<5 chữ số>`, liên tục, đánh lại mỗi năm (giả
  định 31).
- Thủ quỹ được chốt công nợ, sửa khoản phải nộp, xuất báo cáo thu (giả
  định 51).

Phụ thuộc: máy chủ MySQL phải chạy trong mạng nội bộ của Ban quản trị; máy
in và Excel cần cho các chức năng in, xuất tệp.

## 3. Yêu cầu chức năng

Mỗi nhóm chức năng mở đầu bằng một đoạn mô tả nghiệp vụ (ai làm, làm khi
nào, kết quả gì), sau đó là bảng chức năng. Cách đọc bảng:

- Cột **AC** tóm tắt các tiêu chí chấp nhận; nội dung đầy đủ ở
  [07-user-stories.md](07-user-stories.md).
- Cột **Trạng thái**: "Đã có trên `main`" là đã merge và có test; "v2.0" là
  ngoài phạm vi bản này.

### 3.1. Cư trú

Quản trị viên khai báo hộ khi cư dân mới chuyển đến (mã căn hộ, diện tích,
chủ hộ), thêm từng nhân khẩu với quan hệ với chủ hộ, ghi các đợt tạm trú,
tạm vắng khi có người đến ở hoặc đi vắng, và đánh dấu chuyển đi khi hộ
hoặc người rời chung cư. Mỗi thay đổi tự ghi vào lịch sử biến động của hộ.
Kết quả là danh sách cư dân luôn đúng để tính phí và để báo cáo cho công
an phường khi được yêu cầu. Thủ quỹ không xem được nhóm này.

| US | UC | Chức năng | AC (tóm tắt) | Trạng thái |
|---|---|---|---|---|
| US-001, US-028 | UC005 | Thêm, sửa hộ gia đình; đánh dấu hộ chuyển đi | AC-001 – AC-004: thêm hộ đủ thông tin thì hiện trong danh sách, lưu đúng diện tích, báo ô còn thiếu, chặn trùng mã căn hộ. AC-080 – AC-083: sửa thông tin hộ (trừ mã căn hộ), nhắc khi đổi diện tích của hộ đã chốt công nợ, ghi nhật ký | Đã có trên `main` |
| US-002 | UC006 | Khai báo nhân khẩu; đánh dấu nhân khẩu chuyển đi | AC-005 – AC-008: lưu nhân khẩu và cập nhật số thành viên, lưu quan hệ với chủ hộ (thêm Bố/Mẹ, giả định 52), từ chối chủ hộ thứ hai, chặn trùng CCCD | Đã có trên `main` (gồm sửa nhân khẩu, US-029). Từ bản sau v2.0.1 xem được đủ lý lịch bằng "Xem chi tiết", kể cả người đã chuyển đi (giả định 88) |
| US-003 | UC007 | Ghi tạm trú, tạm vắng | AC-009 – AC-011: lưu đợt có ngày bắt đầu, kết thúc; thiếu ngày thì báo; ngày kết thúc trước ngày bắt đầu thì từ chối | Đã có trên `main` |
| US-004 | UC008 | Xuất danh sách tạm vắng cho công an | AC-012 – AC-014: danh sách gồm họ tên, căn hộ, thời gian tạm vắng; không có ai thì báo không có dữ liệu; xuất tệp Excel đủ trường | Đã có trên `main`, có hộp xem trước khi in (giả định 27; UAT G09 đạt) |
| US-026 | UC009 | Đổi chủ hộ | AC-073 – AC-075: thành viên được chọn thành chủ hộ, chủ hộ cũ đổi quan hệ hoặc rời hộ; hộ không còn ai khác thì từ chối; người đã chuyển đi không được chọn | Đã có trên `main` |
| US-027 | UC010 | Lịch sử biến động nhân khẩu | AC-076 – AC-079: mỗi lần chuyển đến, chuyển đi, tạm trú, tạm vắng ghi một dòng; thao tác lỗi thì không ghi; xem theo hộ, mới nhất trước, không sửa, xóa được (ngày chỉ đổi theo khi đính chính, giả định 60) | Đã có trên `main` |

Nhận xét: nhóm Cư trú đã có đủ story. Đặc tả chi tiết UC009 ở
[dac-ta-uc009-doi-chu-ho.md](../design/so-do/dac-ta-uc009-doi-chu-ho.md).

### 3.2. Khoản thu

Quản trị viên đặt đơn giá phí dịch vụ và phí quản lý (đơn giá chung cho
mọi căn, giả định 22), và tạo khoản thu tự nguyện mỗi khi có đợt vận động.
Đầu mỗi tháng, Thủ quỹ hoặc Quản trị viên chốt công nợ: phần mềm tự tạo
khoản phải nộp cho mọi hộ đang ở theo diện tích × đơn giá. Trước khi hộ
đóng, Thủ quỹ sửa được số tiền phải nộp của một hộ. Kết quả là danh sách
công nợ của tháng, không phải lập tay.

| US | UC | Chức năng | AC (tóm tắt) | Trạng thái |
|---|---|---|---|---|
| US-005 | UC011 | Tính phí tự động, cập nhật đơn giá | AC-015 – AC-018: phí = diện tích × đơn giá; phí quản lý mặc định 7.000 đ/m², đổi được; đơn giá phí dịch vụ ngoài 2.500 – 16.500 đ/m² bị chặn; tổng hiển thị chính xác | Đã có trên `main` |
| US-006 | UC012 | Tạo khoản thu tự nguyện | AC-019 – AC-021: khoản mới hiện trong danh mục; trùng tên trong cùng đợt thì báo; không nhập số tiền cố định vẫn lưu được | Đã có trên `main` |
| US-008 | UC013 | Sửa khoản phải nộp của một hộ | AC-025 – AC-026: chưa có thanh toán thì lưu giá trị mới; đã có thanh toán thì từ chối, yêu cầu hủy phiếu trước; giảm tiền thì bắt buộc ghi lý do (giả định 74) | Đã có trên `main`. Từ bản sau v2.0.1, khoản đã sửa có dấu "Đã sửa" và cho biết ai sửa, lúc nào, từ bao nhiêu thành bao nhiêu |
| US-009 | UC014 | Chốt công nợ | AC-027 – AC-029: tạo khoản phải nộp cho mọi hộ đang ở; chốt lại không tạo trùng; hộ chưa có diện tích bị bỏ qua và cảnh báo | Đã có trên `main` (gồm nhắc chốt trên Trang chính) |
| US-015 | UC015 | In thông báo phí cho từng hộ | AC-044 – AC-045: thông báo liệt kê khoản và số tiền cần đóng; hộ không có khoản thì báo | Đã có trên `main` (màn Thông báo phí, có xem trước, in nhiều trang) |

Nhận xét: cả nhóm khoản thu đã có trên `main`: tạo công nợ, sửa khoản phải
nộp (chặn sửa khoản đã có phiếu thu) và thông báo phí. Đặc tả chi tiết UC014 ở
[dac-ta-uc014-chot-cong-no.md](../design/so-do/dac-ta-uc014-chot-cong-no.md).

### 3.3. Thu phí

Khi cư dân đến đóng tiền, Thủ quỹ gõ mã phòng để thấy các khoản chưa đóng,
thu tất cả hoặc một số khoản, chọn tiền mặt hay chuyển khoản; phần mềm tự
cộng tổng, tự lưu người thu và thời điểm, cấp số biên lai rồi in biên lai.
Cũng ở màn Thu phí, Thủ quỹ ghi số tiền hộ đóng góp cho từng quỹ, kể cả
0 đ. Phiếu thu nhầm được hủy trong ngày kèm lý do và vẫn được lưu lại.

| US | UC | Chức năng | AC (tóm tắt) | Trạng thái |
|---|---|---|---|---|
| US-010 | UC016 | Tra cứu phí theo mã phòng | AC-030 – AC-032: hiện hộ và các khoản chưa đóng; mã không có thì báo "Không tìm thấy hộ"; kết quả dưới 3 giây | Đã có trên `main` (màn Thu phí, tab Tra cứu phí); AC-032 kiểm bằng tay, chưa đo |
| US-011 | UC017 | Thu tất cả các khoản | AC-033 – AC-035: "Thu tất cả" đưa công nợ về 0; chỉ thu khoản được chọn; tổng tự cộng, có ngày thu | Đã có trên `main` (#172). Từ bản sau v2.0.1, lần nào bấm "Thu tất cả" cũng hỏi lại rồi mới lập phiếu (giả định 85) |
| US-012 | UC017 | Hình thức thanh toán, người thu | AC-036 – AC-038: lưu tiền mặt hay chuyển khoản; tự lưu tài khoản thu và thời điểm; chưa chọn hình thức thì báo lỗi | Đã có trên `main` (#173); dùng chung quy trình lập phiếu cho khoản bắt buộc và đóng góp |
| US-007 | UC018 | Ghi nhận đóng góp tự nguyện | AC-022 – AC-024: lưu đúng số tiền bất kỳ; ghi 0 đ là "không đóng", khác "chưa thu"; nhiều quỹ lưu riêng từng dòng của cùng một phiếu | Đã có trên `main` |
| US-013 | UC019 | In biên lai | AC-039 – AC-040: biên lai có số biên lai, hộ, khoản, số tiền, ngày thu, người thu; in lại ghi "bản in lại" | Đã có trên `main` (#174); in ra Microsoft Print to PDF đạt (K1); chưa thử máy in giấy. Từ bản sau v2.0.1, phiếu vừa lập ở Thu khoản bắt buộc, Đóng góp tự nguyện có nút "In biên lai" ngay cạnh câu báo; màn Phiếu thu tìm số biên lai trong mọi tháng nên phiếu cũ luôn in lại được (giả định 80) |
| US-014 | UC020 | Hủy phiếu thu | AC-041 – AC-043: hủy trong ngày kèm lý do, khoản phải nộp trở lại chưa đóng; phiếu ngày trước không hủy được; phiếu hủy vẫn giữ vết người hủy | Đã có trên `main` (#178) |

Nhận xét: đây là nhóm còn nhiều việc nhất. Phần lập phiếu thu (số biên
lai liên tục, người thu, giờ máy chủ, ghi nhật ký) đã có cùng US-007 và
được viết để US-011 dùng lại. Đặc tả chi tiết UC017 ở
[dac-ta-uc017-thu-phi.md](../design/so-do/dac-ta-uc017-thu-phi.md).

### 3.4. Thống kê

Quản trị viên mở Trang chính là thấy tổng tiền đã thu trong tháng; định kỳ
lọc các hộ nợ từ 3 tháng để nhắc, xem tổng thu của từng quỹ sau mỗi đợt.
Thủ quỹ xuất báo cáo thu tiền ra Excel theo mẫu sổ thu cũ để lưu trữ.

| US | UC | Chức năng | AC (tóm tắt) | Trạng thái |
|---|---|---|---|---|
| US-016 | UC021 | Tổng thu tháng trên Trang chính | AC-046 – AC-047: hiện tổng đã thu trong tháng; tháng chưa có giao dịch thì hiện 0 | Đã có trên `main`: thẻ "Đã thu tháng này" (AC-046, AC-047), tỷ lệ thu tháng (giả định 24) và biểu đồ 6 tháng (giả định 46) ở Trang chính. Từ bản sau v2.0.1 có thêm thẻ "Còn nợ" (giả định 83), phần thu hộ ghi riêng dưới số đã thu, nhắc tháng bị bỏ quên (giả định 84) |
| US-017 | UC022 | Lọc hộ nợ đọng | AC-048 – AC-049: chỉ hiện hộ nợ từ 3 tháng; danh sách có mã phòng, chủ hộ, số tháng nợ, tổng nợ | Đã có trên `main` (màn Hộ nợ đọng). Từ bản sau v2.0.1: chọn mức nợ từ 1, 2, 3 tháng (mặc định 3), có số điện thoại, tháng nợ cũ nhất, chi tiết từng khoản, xuất Excel (giả định 78); Thủ quỹ xem được, không có số điện thoại (giả định 83) |
| US-018 | UC023 | Xuất báo cáo Excel | AC-050 – AC-051: tệp có các cột giống mẫu sổ thu cũ; kỳ chưa có giao dịch thì báo không có dữ liệu | Đã có trên `main` (màn Báo cáo thu). Từ bản sau v2.0.1 có thêm "Đối chiếu quỹ" theo tháng, trên màn và cuối tệp Excel: Tiền mặt + Chuyển khoản = Tổng đã nhận = tiền chung cư + tiền thu hộ; chỉ tính phiếu chưa hủy; thêm cột Hình thức (giả định 82) và Ghi chú (giả định 87) ở cuối tệp |
| US-019 | UC024 | Thống kê theo khoản thu | AC-052 – AC-053: hiện tổng thu của một khoản trong một đợt; chưa có giao dịch thì bằng 0 | Đã có trên `main` (màn Thống kê theo khoản thu). Từ bản sau v2.0.1: tổng quan các khoản bắt buộc của tháng, phải thu, đã thu, còn thiếu, tình hình từng hộ, xuất Excel (giả định 77); Thủ quỹ xem được (giả định 51) |

Nhận xét: cả bốn story thống kê đã có trên `main`. Tiền thu khoản bắt buộc
đã vào số liệu từ khi US-011 có trên `main`. Đặc tả chi tiết UC024 ở
[dac-ta-uc024-thong-ke-khoan-thu.md](../design/so-do/dac-ta-uc024-thong-ke-khoan-thu.md).

### 3.5. Hệ thống

Quản trị viên tạo tài khoản cho người dùng mới, đổi vai trò, khóa hoặc mở
khóa và đặt lại mật khẩu tạm khi cần. Mỗi người tự đổi mật khẩu và sửa họ
tên, số điện thoại của mình. Phía sau, phần mềm ghi nhật ký mọi thao tác
thay đổi dữ liệu quan trọng, sao lưu CSDL hằng ngày và dùng chung một CSDL
cho nhiều máy.

| US | UC | Chức năng | AC (tóm tắt) | Trạng thái |
|---|---|---|---|---|
| US-020 | UC002 | Tạo tài khoản | AC-054 – AC-056: thông tin hợp lệ thì tạo; trùng tên đăng nhập thì báo; mật khẩu dưới 8 ký tự thì báo (giả định 50) | Đã có trên `main` |
| US-021 | UC001 | Đăng nhập | AC-057 – AC-059: đúng thì vào; sai mật khẩu thì từ chối; chưa đăng nhập thì phải đăng nhập | Đã có trên `main` |
| US-022 | UC003 | Phân quyền | AC-060 – AC-062: Thủ quỹ chỉ dùng thu phí và tra cứu; Quản trị viên dùng mọi chức năng; người không có quyền không thấy nhân khẩu, công nợ của hộ | Đã có trên `main` |
| US-023 | UC004 | Cập nhật tài khoản cá nhân | AC-063 – AC-065: đổi mật khẩu khi mật khẩu cũ đúng; mật khẩu cũ sai thì từ chối; sửa thông tin cá nhân | Đã có trên `main` |
| TS-001 | – | Sao lưu dữ liệu | AC-066 – AC-067: sao lưu theo lịch, ghi thời điểm; khôi phục thử đủ dữ liệu | Đã có trên `main` (script, hướng dẫn ở [backup-restore.md](../backup-restore.md)) |
| TS-002 | – | Nhật ký thao tác | AC-068 – AC-069: ghi người sửa, nội dung, thời điểm; xem theo thời gian, không sửa, xóa được | Đã có trên `main` cho các thao tác hiện có; mọi thao tác ghi dữ liệu của v1.0.0 đều ghi nhật ký. Từ bản sau v2.0.1 lọc được theo ngày, người, thao tác, chữ (giả định 79) |
| TS-003 | – | Nền tảng Java + MySQL | AC-070 – AC-071: ứng dụng kết nối CSDL tập trung; máy khác thấy dữ liệu vừa ghi | Đã có trên `main` |
| TS-004 | – | Giao diện thân thiện | AC-072: người lớn tuổi thu một hộ trong tối đa 5 bước, chữ đọc rõ | Đã rà soát: thu một hộ 5 bước (H15 đạt). K8, người lớn tuổi thử thật, chờ người dùng thật, không chặn phát hành |

Nhận xét: nhóm Hệ thống đã có đủ 8 mục; TS-004 còn bước K8 chờ người dùng thật. Câu chuyện kỹ thuật (TS) không
có UC riêng vì không phải chức năng người dùng gọi trực tiếp
([so-do/README.md](../design/so-do/README.md), giả định khác 2).

## 4. Yêu cầu phi chức năng

Yêu cầu phi chức năng nói phần mềm phải tốt đến mức nào, không nói nó làm
gì. Bảng dưới lấy chín yêu cầu ở [04-nfr.md](04-nfr.md) và gắn mỗi yêu cầu
với một số đo hoặc cách kiểm cụ thể, lấy từ AC, giả định hoặc quy tắc giao
diện đã chốt.

| Mã | Yêu cầu | Số đo, cách kiểm | Trạng thái |
|---|---|---|---|
| NFR-001 | Xác thực trước khi truy cập | Mọi màn trừ Đăng nhập đều cần phiên đăng nhập (AC-059); mật khẩu lưu dạng băm BCrypt, dài 8 – 64 ký tự (giả định 50); sai tên hay sai mật khẩu báo cùng một câu | Đạt trên `main` |
| NFR-002 | Phân quyền rõ ràng | Hai lớp: menu ẩn mục không được dùng và mỗi thao tác kiểm lại vai trò (giả định 17); 100% màn hình có dòng trong ma trận [phan-quyen.md](../design/phan-quyen.md), có test tự động đối chiếu | Đạt trên `main` |
| NFR-003 | Sao lưu định kỳ | Sao lưu tự động hằng ngày, tên tệp có ngày giờ, giữ các bản gần nhất; khôi phục thử vào CSDL riêng, số bản ghi `ho_gia_dinh`, `nhan_khau`, `phieu_thu` khớp bản gốc (giả định 43) | Đạt, kiểm bằng tay |
| NFR-004 | Nhật ký thao tác | Mỗi thao tác trong danh sách ở [nhat-ky-thao-tac.md](../design/nhat-ky-thao-tac.md) ghi đúng một dòng trong cùng giao dịch; thao tác lỗi thì không ghi; tài khoản ứng dụng không có quyền sửa, xóa bảng nhật ký (giả định 44) | Đạt cho thao tác hiện có |
| NFR-005 | Tra cứu nhanh | Tra cứu theo mã phòng trả kết quả dưới 3 giây với dữ liệu bình thường (AC-032) | Đạt ở tầng nghiệp vụ: `HieuNangTraCuuIT`, 500 hộ, 12 tháng đã chốt, danh sách tra cứu mất khoảng 1,3 giây ở lần chạy đầu, khoản nợ một hộ dưới 0,1 giây |
| NFR-006 | Tuân thủ quy định | CCCD bắt buộc từ đủ 14 tuổi (giả định 5); danh sách tạm vắng có họ tên, ngày sinh, CCCD, căn hộ, thời gian, lý do (giả định 36); dân tộc, tôn giáo chỉ Quản trị viên xem (giả định 48) | Đạt trên `main` |
| NFR-007 | Java máy tính để bàn, MySQL tập trung | Java 21, JavaFX, MySQL 8; hai máy cùng dùng thì máy này thấy dữ liệu máy kia vừa ghi (AC-071); hai máy cùng lập phiếu không trùng số biên lai (giả định 31) | Đạt trên `main` |
| NFR-008 | Dễ dùng cho người lớn tuổi | Không chữ nào dưới 14 px; nút cao từ 44 px; mọi cặp chữ/nền tương phản từ 4,5:1; dùng đủ ở cửa sổ 1120×645 không mất nút, không cắt chữ ([ui.md](../design/ui.md)); thu phí một hộ tối đa 5 bước (AC-072) | Quy tắc chữ, nút, tương phản áp dụng cho các màn hiện có; số bước thu phí đo ở UAT (H15: 5 bước) |
| NFR-009 | Bảo vệ thông tin cư dân | Thủ quỹ không mở được màn Hộ gia đình, Nhân khẩu, Tạm trú tạm vắng, lịch sử biến động (AC-062), không thấy số điện thoại ở Hộ nợ đọng (giả định 83); bị từ chối ở cả menu và tầng nghiệp vụ | Đạt trên `main` |

Nhận xét: tám trên chín yêu cầu đã đạt và có cách kiểm; phần số bước của
NFR-008 chỉ đo được khi màn Thu phí bắt buộc có trên `main`.

## 5. Yêu cầu dữ liệu

Phần mềm lưu dữ liệu trong 12 bảng MySQL. Lược đồ cài đặt là
[database/schema.sql](../../database/schema.sql); sơ đồ thực thể – liên
kết (ERD) và lược đồ CSDL ở [so-do/README.md](../design/so-do/README.md),
mục 3 và 5. Bảng dưới tóm tắt mỗi bảng lưu gì và các ràng buộc chính.

| Bảng | Lưu gì | Ràng buộc chính |
|---|---|---|
| `tai_khoan` | Tài khoản đăng nhập, vai trò, trạng thái hoạt động | Tên đăng nhập duy nhất; mật khẩu chỉ lưu dạng băm |
| `ho_gia_dinh` | Hộ: mã căn hộ, loại căn hộ, tầng, diện tích, ngày chuyển đến, trạng thái | Mã căn hộ không trùng giữa các hộ đang ở; diện tích lớn hơn 0 |
| `nhan_khau` | Nhân khẩu, quan hệ với chủ hộ, loại cư trú, trạng thái | Mỗi hộ tối đa một chủ hộ; số CCCD không trùng giữa người đang ở |
| `tam_tru_tam_vang` | Các đợt tạm trú, tạm vắng | Ngày kết thúc không trước ngày bắt đầu; ứng dụng chặn các đợt chồng ngày của cùng một người, kể cả khi hai máy cùng lưu |
| `bien_dong_nhan_khau` | Lịch sử chuyển đến, chuyển đi, tạm trú, tạm vắng, đổi chủ hộ | Ứng dụng chỉ thêm, không xóa; chỉ sửa khi đính chính thông tin gốc (giả định 20, 60) |
| `khoan_phi` | Khoản thu bắt buộc và tự nguyện, cách tính, đơn giá, thời gian thu | Tên không trùng trong cùng đợt (cùng ngày bắt đầu); khoản bắt buộc phải có đơn giá; ngày kết thúc không trước ngày bắt đầu |
| `dot_thu` | Mỗi tháng đã chốt công nợ | Mỗi tháng một dòng |
| `phai_nop` | Khoản phải nộp của mỗi hộ, mỗi khoản, mỗi tháng; lưu diện tích, đơn giá lúc chốt | Không trùng hộ – khoản – tháng; số tiền không âm |
| `bo_dem_bien_lai` | Số biên lai đã cấp của mỗi năm | Tối đa 99.999 số mỗi năm; khóa dòng khi cấp số để không trùng, không nhảy số |
| `phieu_thu` | Phiếu thu: số biên lai, hộ, hình thức, người thu, thời điểm, người nộp, thông tin hủy | Năm và số biên lai duy nhất; có tiền thì phải có hình thức thanh toán; năm khớp thời điểm lập |
| `phieu_thu_chi_tiet` | Từng dòng của phiếu: khoản phải nộp được thu hoặc quỹ được đóng góp | Một khoản phải nộp chỉ được thu một lần (trừ phiếu đã hủy) |
| `nhat_ky` | Nhật ký thao tác: người làm, thời điểm, thao tác, đối tượng, nội dung | Chỉ thêm; tài khoản ứng dụng không có quyền sửa, xóa (giả định 44) |

![ERD khái niệm](../design/so-do/erd-khai-niem.png)

Nhận xét: CSDL đã có đủ bảng cho mọi chức năng v1.0, kể cả các chức năng
Sprint 3, Sprint 4 (thu phí, hủy phiếu, thống kê), nên các story còn lại
không cần đổi lược đồ.

## 6. Giao diện

### 6.1. Khung chung

Mọi màn hình theo cùng một bố cục và bảng màu đã chốt trên Figma; quy tắc
đầy đủ ở [ui.md](../design/ui.md). Tóm tắt:

- Bố cục trái – đầu – thân: menu trái nền đậm có logo, các mục chia nhóm
  Hộ gia đình, Khoản thu, Thu phí, Thống kê, Hệ thống; thanh đầu có đường
  dẫn "BlueMoon / Nhóm / Màn hình" và ngày hôm nay; người đăng nhập và nút
  Đăng xuất ở cuối menu.
- Menu chỉ hiện mục vai trò được dùng (US-022).
- Mỗi màn có hàng tiêu đề, một dòng mô tả và **tối đa một nút chính** ở góc
  phải; nội dung chia thành các khung bo góc, tiêu đề khung in hoa.
- Lỗi nhập liệu hiện ngay dưới ô sai; thao tác không hoàn tác được (vd
  đánh dấu chuyển đi) hỏi xác nhận, nút mặc định là "Hủy".
- Chữ tiếng Việt có dấu, câu ngắn; số tiền viết dạng 1.250.000 đ, ngày
  dạng 03/12/2026.

### 6.2. Kích thước và khả năng tiếp cận

Theo Bộ bài tập: màn hình chính 1440×1024, màn đăng nhập và các màn chức
năng 1120×645. Chữ từ 14 px, nút cao từ 44 px, tương phản từ 4,5:1 (mục 4,
NFR-008).

### 6.3. Ảnh chụp màn hình

Bảng dưới dẫn tới ảnh chụp cửa sổ ứng dụng thật, lưu trong `docs/anh/`,
`docs/design/anh/` và `docs/testing/anh/`. Ảnh của các bản trước v2.0.0 chưa có
mục Phương tiện, "Nhập tiền điện, nước, internet" trên menu.

| Màn hình | Ảnh |
|---|---|
| Đăng nhập | [sau-dang-nhap-1120x645.png](../design/anh/giao-dien-figma/sau-dang-nhap-1120x645.png) |
| Trang chính (Quản trị viên) | [sau-trang-chinh-1440x1024.png](../design/anh/giao-dien-figma/sau-trang-chinh-1440x1024.png) |
| Hộ gia đình | [sau-ho-gia-dinh-1120x645.png](../design/anh/giao-dien-figma/sau-ho-gia-dinh-1120x645.png) |
| Xác nhận chuyển đi | [sau-xac-nhan-chuyen-di.png](../design/anh/giao-dien-figma/sau-xac-nhan-chuyen-di.png) |
| Đổi chủ hộ | [sau-doi-chu-ho.png](../design/anh/giao-dien-figma/sau-doi-chu-ho.png) |
| Lịch sử biến động | [sau-lich-su-bien-dong.png](../design/anh/giao-dien-figma/sau-lich-su-bien-dong.png) |
| Chốt công nợ | [sau-chot-cong-no-1120x645.png](../design/anh/giao-dien-figma/sau-chot-cong-no-1120x645.png) |
| Thu phí, tab Đóng góp tự nguyện | [sau-thu-phi-1120x645.png](../design/anh/giao-dien-figma/sau-thu-phi-1120x645.png) |
| Menu Thủ quỹ | [menu-thu-quy.png](../design/anh/us-022/menu-thu-quy.png) |
| Tài khoản cá nhân | [man-tai-khoan.png](../design/anh/us-023/man-tai-khoan.png) |
| Trang chính (Thủ quỹ) | [thu-quy.png](../anh/huong-dan-su-dung/thu-quy.png) |
| Nhân khẩu | [nhan-khau.png](../anh/huong-dan-su-dung/nhan-khau.png) |
| Tạm trú, tạm vắng | [tam-tru.png](../anh/huong-dan-su-dung/tam-tru.png) |
| Phương tiện | [phuong-tien.png](../testing/anh/uat-v2/phuong-tien.png) |
| Báo cáo nhân khẩu, tạm vắng và tạm trú | [G07-tam-vang.png](../testing/anh/uat-lan-2/G07-tam-vang.png), [G10-tam-tru.png](../testing/anh/uat-lan-2/G10-tam-tru.png) |
| Danh mục khoản thu | [danh-muc-khoan-thu.png](../anh/huong-dan-su-dung/danh-muc-khoan-thu.png) |
| Nhập thu hộ (tên lúc đó) | [nhap-thu-ho-tep-sai.png](../testing/anh/uat-v2/nhap-thu-ho-tep-sai.png) |
| Thông báo phí, xem trước | [thong-bao-phi.png](../testing/anh/uat-v2/thong-bao-phi.png) |
| Thu phí, tab Tra cứu phí | [D02-tra-cuu.png](../testing/anh/uat-lan-2/D02-tra-cuu.png) |
| Thu phí, tab Thu khoản bắt buộc | [thu-khoan.png](../anh/huong-dan-su-dung/thu-khoan.png) |
| Phiếu thu, biên lai | [phieu-thu.png](../anh/huong-dan-su-dung/phieu-thu.png), [bien-lai.png](../testing/anh/uat-v2/bien-lai.png) |
| Hộ nợ đọng | [no-dong.png](../testing/anh/uat-v2/no-dong.png) |
| Thống kê theo khoản thu | [G05-thong-ke-phi.png](../testing/anh/uat-lan-2/G05-thong-ke-phi.png) |
| Báo cáo thu | [bao-cao-thu.png](../anh/huong-dan-su-dung/bao-cao-thu.png) |
| Nhật ký thao tác | [H14-nhat-ky.png](../testing/anh/uat-lan-2/H14-nhat-ky.png) |
| Báo lỗi không kết nối MySQL | [loi-may-chu.png](../design/anh/ts-003/loi-may-chu.png) |

![Trang chính](../design/anh/giao-dien-figma/sau-trang-chinh-1440x1024.png)

Mọi màn trên menu đều có ảnh ở bảng trên; cách dùng từng màn ở
[huong-dan-su-dung.md](../huong-dan-su-dung.md). Thiết kế gốc ở tệp Figma dẫn
trong [figma-link.md](../design/figma-link.md).

### 6.4. Giao diện với phần cứng và phần mềm khác

| Đối tượng | Dùng để | Trạng thái |
|---|---|---|
| MySQL Server 8 | Lưu toàn bộ dữ liệu; nhiều máy cùng kết nối | Đã có |
| Máy in (có màn xem trước) | In biên lai, thông báo phí, báo cáo nhân khẩu (giả định 27) | Cả ba in được, đủ mọi trang, có màn xem trước; đã thử với Microsoft Print to PDF (K1, K2, K4), chưa thử máy in giấy; khổ ngang ra PDF bị xoay 90° |
| Tệp Excel `.xlsx` | Xuất danh sách tạm vắng, danh sách tạm trú và báo cáo thu (giả định 42) | Đã có cho cả ba. Từ v2.0.1 (#211), các ô tiền và dòng tổng của báo cáo thu là ô kiểu số, cộng và lọc được trong Excel |

## 7. Hạn chế và việc còn lại

Mục này tổng hợp mọi chỗ trong tài liệu ghi "chưa có trên `main`" hoặc
"chưa làm", kèm thời điểm dự kiến.

| Phần chưa có | Story | Dự kiến |
|---|---|---|
| Người lớn tuổi thử thu một hộ (K8) | TS-004 (AC-072) | Chờ người dùng thật, không chặn phát hành |
| In thử máy in giấy; khổ ngang ra Microsoft Print to PDF bị xoay 90° | US-004, US-013, US-015 | Thử trên máy in thật |

Hạn chế khác của bản này:

- Hiệu năng tra cứu (NFR-005, AC-032) mới đo ở tầng nghiệp vụ trên máy
  phát triển (`HieuNangTraCuuIT`), chưa đo trên máy dùng thật.
- Sao lưu định kỳ (TS-001) chạy khi người dùng đăng nhập Windows; chưa thử
  đăng nhập lại và giữ 7 bản (K5 đạt một phần).
- Danh sách đầy đủ ở mục "Hạn chế còn lại" của
  [ghi chú phát hành v2.0.1](../releases/v2.0.1.md).

## 8. Phụ lục A. Truy vết US – UC – AC

Bảng dưới cho phép tra từ một mong muốn thô (RAW) hoặc một user story sang
use case, AC và trạng thái. Ma trận gốc có thêm cột Epic, Feature ở
[09-traceability-matrix.md](09-traceability-matrix.md); bảng AC → test ở
[testing/test-case.md](../testing/test-case.md), mục 5.

| US / TS | RAW | UC | AC | Nhóm | Trạng thái |
|---|---|---|---|---|---|
| US-001 | RAW-001 | UC005 | AC-001 – AC-004 | Cư trú | Đã có |
| US-028 | RAW-001 | UC005 | AC-080 – AC-083 | Cư trú | Đã có |
| US-002 | RAW-002, RAW-003 | UC006 | AC-005 – AC-008 | Cư trú | Đã có |
| US-003 | RAW-004, RAW-005 | UC007 | AC-009 – AC-011 | Cư trú | Đã có |
| US-004 | RAW-006, RAW-036 | UC008 | AC-012 – AC-014 | Cư trú | Đã có |
| US-026 | RAW-002 (rà soát) | UC009 | AC-073 – AC-075 | Cư trú | Đã có |
| US-027 | Bộ bài tập ch. 7, RAW-006 | UC010 | AC-076 – AC-079 | Cư trú | Đã có |
| US-005 | RAW-007, RAW-008 | UC011 | AC-015 – AC-018 | Khoản thu | Đã có |
| US-006 | RAW-009 | UC012 | AC-019 – AC-021 | Khoản thu | Đã có |
| US-008 | RAW-012 | UC013 | AC-025 – AC-026 | Khoản thu | Đã có |
| US-009 | RAW-011 | UC014 | AC-027 – AC-029 | Khoản thu | Đã có |
| US-015 | RAW-038 | UC015 | AC-044 – AC-045 | Khoản thu | Đã có |
| US-010 | RAW-013, RAW-028 | UC016 | AC-030 – AC-032 | Thu phí | Đã có |
| US-011 | RAW-014, RAW-018 | UC017 | AC-033 – AC-035 | Thu phí | Đã có |
| US-012 | RAW-015, RAW-017 | UC017 | AC-036 – AC-038 | Thu phí | Đã có |
| US-007 | RAW-010, RAW-031 | UC018 | AC-022 – AC-024 | Thu phí | Đã có |
| US-013 | RAW-016, RAW-032 | UC019 | AC-039 – AC-040 | Thu phí | Đã có |
| US-014 | RAW-019 | UC020 | AC-041 – AC-043 | Thu phí | Đã có |
| US-016 | RAW-020 | UC021 | AC-046 – AC-047 | Thống kê | Đã có |
| US-017 | RAW-021 | UC022 | AC-048 – AC-049 | Thống kê | Đã có |
| US-018 | RAW-022 | UC023 | AC-050 – AC-051 | Thống kê | Đã có |
| US-019 | RAW-023 | UC024 | AC-052 – AC-053 | Thống kê | Đã có |
| US-020 | RAW-039 | UC002 | AC-054 – AC-056 | Hệ thống | Đã có |
| US-021 | RAW-025 | UC001 | AC-057 – AC-059 | Hệ thống | Đã có |
| US-022 | RAW-027, RAW-035 | UC003 | AC-060 – AC-062 | Hệ thống | Đã có |
| US-023 | RAW-026, RAW-040 | UC004 | AC-063 – AC-065 | Hệ thống | Đã có |
| TS-001 | RAW-034 | – | AC-066 – AC-067 | Hệ thống | Đã có |
| TS-002 | RAW-033, RAW-017 | – | AC-068 – AC-069 | Hệ thống | Đã có |
| TS-003 | RAW-024 | – | AC-070 – AC-071 | Hệ thống | Đã có |
| TS-004 | RAW-037 | – | AC-072 | Hệ thống | Đã có (K8 chờ) |
| US-024 | RAW-029 | – | AC-101 – AC-109 | Phí gửi xe | Đã có |
| US-025 | RAW-030 | – | AC-110 – AC-119 | Thu hộ | Đã có |

Nhận xét: cả 36 mục đã có trên `main`; US-024, US-025 có từ v2.0.0 và
chưa vẽ use case riêng. Mỗi user story
v1.0 ứng đúng một UC, riêng UC017 gồm US-011 và US-012.
