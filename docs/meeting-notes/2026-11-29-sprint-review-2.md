# Sprint Review 2, Retrospective và Sprint Planning 3

<!-- CẦN BỔ SUNG: giờ họp, hình thức, thư ký. -->
- **Thời gian:** Chủ nhật 29/11/2026, … · **Hình thức:** …
- **Thành phần:** Đoàn Quốc Khánh (TV1, Scrum Master, chủ trì), Nguyễn Đình
  Dũng (TV2), Đinh Phi Hùng (TV3), Cao Thành Đạt (TV4), Vũ Nhật Huy (TV5)
- **Vắng:** không
- **Thư ký:** …

## 1. Chương trình họp

Ba phần gộp một buổi như Sprint 1.

| # | Nội dung | Kết quả |
|---|---|---|
| 1 | Sprint Review 2: demo các story đã vào `main`, đối chiếu Sprint Goal | Mục 2 |
| 2 | Retrospective Sprint 2 | Mục 3 |
| 3 | Các nội dung cần chốt | Mục 4 |
| 4 | Sprint Planning 3 | Mục 5 |

## 2. Sprint Review 2

### 2.1. Sprint Goal Sprint 2

> Ban quản trị phân quyền được Quản trị viên và Thủ quỹ, đổi được chủ hộ và
> xem lịch sử biến động của từng hộ. Thủ quỹ có danh sách công nợ hằng
> tháng tự tính theo diện tích, và mọi thay đổi quan trọng đều có nhật ký.

**Kết luận: đạt phần phân quyền, nhật ký thao tác và tính phí theo diện
tích.** 18/31 SP đã vào `main`. Đổi chủ hộ, lịch sử biến động nhân khẩu và
chốt công nợ làm tiếp ở Sprint 3; chốt công nợ đang được review ở #118.
Nhóm demo các story đã vào `main` với dữ liệu mẫu.

### 2.2. Story của Sprint 2

| ID | Issue | Người phụ trách | SP | Kết quả | Pull Request |
|---|---|---|---|---|---|
| US-022 | #30 | TV1 Khánh | 5 | Đạt, đã phát hành ở `v0.1.0` | #94 |
| US-023 | #31 | TV1 Khánh | 3 | Đạt, đã phát hành ở `v0.1.0` | #93 |
| TS-002 | #33 | TV5 Huy | 5 | Đạt: nhật ký chỉ đọc, ghi cùng giao dịch với thao tác | #103 |
| US-005 | #13 | TV3 Hùng | 5 | Đạt: tính phí theo diện tích × đơn giá, đổi đơn giá; các góp ý review làm tiếp ở #117 | #108 |
| US-009 | #17 | TV3 Hùng, TV1 Khánh | 5 | Chuyển Sprint 3, đang review | #109, #118 |
| US-027 | #12 | TV2 Dũng | 5 | Chuyển Sprint 3 | |
| US-026 | #11 | TV2 Dũng | 3 | Chuyển Sprint 3 | |
| **Tổng** | | | **31** | **18 SP vào `main`** | |

Chuyển từ Sprint 1 và đã vào `main`: US-006 tạo khoản thu tự nguyện (#14,
TV3 Hùng, #97), TS-001 sao lưu CSDL (#32, TV5 Huy, #101), bốn điểm hoàn
thiện US-002 (#106).

### 2.3. Pull Request đã merge trong Sprint 2

Tất cả thay đổi vào `main` qua Pull Request, có người duyệt và CI xanh cả
hai job `build` và `build-mysql`. Trên `main` cuối Sprint: 171 test đơn vị
và 39 test tích hợp trên MySQL.

| Nhóm việc | Pull Request |
|---|---|
| Khoản thu: US-005, US-006 | #97, #108 |
| Nhật ký thao tác (TS-002) | #103, #116 |
| Sao lưu CSDL (TS-001) | #101 |
| Hộ gia đình, nhân khẩu, tạm trú/tạm vắng; phân quyền ở hàm đọc | #106, #113, #114, #115 |
| Sơ đồ mô hình, đặc tả UC009, UC014, UC017 | #102, #110, #111, #112 |
| Phát hành `v0.1.0`, biên bản họp 22/11, quy trình | #96, #104, #105, #107 |

## 3. Retrospective Sprint 2

| Câu hỏi | Ý kiến của nhóm |
|---|---|
| Giữ | Pull Request nhỏ theo từng story, CI xanh mới merge. Thống nhất cách ghi nhật ký từ đầu Sprint nên các chức năng ghi nhật ký nhất quán: cùng giao dịch, lỗi thì rollback, nội dung dễ đọc. |
| Bỏ | Nhánh chồng nhiều tầng (US-006 → US-005 → US-009): mỗi tầng phải chờ tầng dưới merge, nên việc merge dồn về cuối Sprint. Bài học chung: phụ thuộc giữa các story nên tách bằng phần nền nhỏ merge sớm vào `main`, không chồng nhánh. |
| Thử ở Sprint 3 | Mỗi story một nhánh tách từ `main`. Pull Request đủ duyệt và CI xanh thì merge trong 24 giờ. Việc chưa bắt đầu sau 2 ngày thì báo "vướng" trong Daily để cả nhóm hỗ trợ sớm. |

## 4. Nội dung đã chốt

Cả nhóm thảo luận từng mục và thống nhất như sau.

| # | Nội dung | Quyết định |
|---|---|---|
| 1 | Giả định 52 (quan hệ Bố/Mẹ, [11-chot-va-gia-dinh.md](../requirements/11-chot-va-gia-dinh.md)) | Cả nhóm đồng ý; cập nhật trạng thái giả định "đã thống nhất ở họp 29/11". |
| 2 | US-009 chốt công nợ | Chuyển sang Sprint 3. TV1 Khánh hoàn thiện tiếp trên phần model của TV3 Hùng, merge trước 01/12, TV3 Hùng review. Phần nhắc chốt trên Trang chính (giả định 15) làm ngay sau. |
| 3 | US-027, US-026 | Chuyển sang Sprint 3 cho TV2 Dũng: US-027 merge trước 02/12, US-026 trước 05/12, TV3 Hùng review. |
| 4 | Thiết kế Figma (TV4 Đạt) | Màn tra cứu phí và thu tiền trước 01/12; các màn Sprint 3 còn lại trước 03/12; màn Sprint 4 trước 06/12. Màn chưa có Figma thì làm giao diện theo [ui.md](../design/ui.md), không chờ. |
| 5 | Góp ý review US-005 | Làm ở #117. |
| 6 | Phát hành `v0.2.0` | Phát hành với các story đã vào `main`, theo [workflow.md](../workflow.md) mục 5. |

## 5. Sprint Planning 3

Sprint 3: Thứ Hai 30/11/2026 – Chủ nhật 06/12/2026, mốc `v0.3.0` và UAT
lần 1. Kế hoạch chi tiết ở Issue #73.

### 5.1. Story của Sprint 3

| ID | Issue | Mô tả ngắn | Người làm | SP | Review |
|---|---|---|---|---|---|
| US-010 | #18 | Tra cứu phí theo mã phòng | TV4 Đạt | 3 | TV1 Khánh |
| US-011 | #19 | Thu tất cả các khoản của hộ | TV4 Đạt | 5 | TV1 Khánh |
| US-012 | #20 | Hình thức thanh toán và người thu | TV4 Đạt | 3 | TV1 Khánh |
| US-007 | #15 | Ghi nhận đóng góp tự nguyện | TV4 Đạt | 5 | TV1 Khánh |
| US-008 | #16 | Sửa khoản thu của hộ | TV3 Hùng | 3 | TV5 Huy |
| US-015 | #23 | Thông báo thu phí | TV3 Hùng | 3 | TV5 Huy |
| US-004 | #10 | Báo cáo nhân khẩu | TV5 Huy | 3 | TV2 Dũng |
| US-009 | #17 | Chốt công nợ | TV1 Khánh | 5 | TV3 Hùng |
| US-027 | #12 | Lịch sử biến động nhân khẩu | TV2 Dũng | 5 | TV3 Hùng |
| US-026 | #11 | Đổi chủ hộ | TV2 Dũng | 3 | TV3 Hùng |
| **Tổng** | | | | **38** | |

### 5.2. Sprint Goal Sprint 3

> Thủ quỹ gõ mã phòng là thấy ngay các khoản chưa đóng, thu tiền cả hộ
> trong một lần với tổng tự cộng, hình thức thanh toán và người thu được
> lưu lại, và ghi được đóng góp tự nguyện của từng hộ cho các quỹ. Ban
> quản trị in được thông báo phí cho từng hộ và danh sách tạm vắng nộp
> công an phường. Công nợ được chốt hằng tháng; Ban quản trị đổi được chủ
> hộ và xem được lịch sử biến động của hộ.

Chốt tính năng cho UAT lần 1 ngày 05/12. US-011 trễ quá 04/12 thì AC-026
(US-008) và US-015 chuyển sang Sprint 4.

### 5.3. Phụ thuộc chéo

| Ai cần | Của ai | Cần gì | Trước ngày |
|---|---|---|---|
| TV4 Đạt, TV3 Hùng (US-015) | TV1 Khánh | US-009 merge để có khoản phải nộp của tháng | 01/12 |
| TV2 Dũng | TV2 Dũng | US-027 merge trước để US-026 ghi lịch sử "Đổi chủ hộ" | 02/12 |
| Cả nhóm | TV4 Đạt | Màn hình Figma tra cứu phí và thu tiền | 01/12 |
| TV3 Hùng | TV4 Đạt | Phần lập phiếu thu của US-011 vào `main` để làm AC-026 | 04/12 |

## 6. Việc cần làm

Theo dõi trạng thái trong bảng Project "BlueMoon – Scrum".

| # | Việc | Người phụ trách | Hạn |
|---|---|---|---|
| 1 | Phát hành `v0.2.0` | TV1 Khánh | 30/11 |
| 2 | Merge US-009 (#118), rồi phần nhắc chốt trên Trang chính (#119) | TV1 Khánh, review TV3 Hùng | 01/12 |
| 3 | US-027, rồi US-026 | TV2 Dũng, review TV3 Hùng | 02/12, 05/12 |
| 4 | Figma màn tra cứu phí, thu tiền; các màn Sprint 3 còn lại; màn Sprint 4 | TV4 Đạt | 01/12, 03/12, 06/12 |
| 5 | Góp ý review US-005 (#117) | TV1 Khánh | |
| 6 | Chốt tính năng cho UAT lần 1 | Cả nhóm | 05/12 |
| 7 | Sprint Review 3, Retrospective, Sprint Planning 4, phát hành `v0.3.0` | Cả nhóm | 06/12 |
