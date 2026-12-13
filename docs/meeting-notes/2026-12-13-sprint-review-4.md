# Sprint Review 4, Retrospective và kế hoạch tuần chốt

- **Thời gian:** Chủ nhật 13/12/2026
- **Thành phần:** Đoàn Quốc Khánh (TV1, Scrum Master, chủ trì), Nguyễn Đình
  Dũng (TV2), Đinh Phi Hùng (TV3), Cao Thành Đạt (TV4), Vũ Nhật Huy (TV5)
- **Vắng:** không

Phần Sprint 3 của buổi họp ghi ở
[biên bản Sprint Review 3](2026-12-13-sprint-review-3.md). Số liệu dưới đây
lấy từ `main` và GitHub sáng 13/12.

## 1. Chương trình họp

| # | Nội dung | Kết quả |
|---|---|---|
| 1 | Sprint Review 4: đối chiếu Sprint Goal và story | Mục 2 |
| 2 | Các quyết định giữa hai buổi họp | Mục 3 |
| 3 | Retrospective Sprint 4 | Mục 4 |
| 4 | Các nội dung đã chốt | Mục 5 |
| 5 | Kế hoạch tuần chốt | Mục 6 |

## 2. Sprint Review 4

Sprint 4: Thứ Hai 07/12/2026 – Chủ nhật 13/12/2026, mốc `v0.4.0`. Kế hoạch
ở Issue #74.

### 2.1. Sprint Goal Sprint 4

> Thủ quỹ in được biên lai cho cư dân và hủy được phiếu thu nhầm; không sửa
> được khoản đã có phiếu thu. Ban quản trị in được thông báo phí cho từng
> hộ. Ban quản trị nắm ngay tổng thu tháng, hộ nợ quá 3 tháng, kết quả từng
> quỹ và xuất được báo cáo Excel như sổ cũ; giao diện dễ dùng với người lớn
> tuổi. Phát hành v0.4.0 đủ tính năng, để tuần chốt chỉ còn sửa lỗi và bàn
> giao v1.0.0.

**Kết luận: đạt phần Ban quản trị, giao diện và chặn sửa khoản đã có phiếu
thu; chưa đạt phần Thủ quỹ in biên lai và hủy phiếu thu.** 33/47 SP đã vào
`main`. 47 SP gồm 27 SP theo Issue #74, 8 SP chuyển từ Sprint 3 (US-011,
US-012) và 12 SP bổ sung ngày 12/12.

### 2.2. Story của Sprint 4

| ID | Issue | Người làm | SP | Kết quả | Pull Request |
|---|---|---|---|---|---|
| US-016 | #24 | TV5 Huy | 5 | Đạt | #136, #142, #145, #150 |
| US-017 | #25 | TV5 Huy | 3 | Đạt | #146 |
| US-019 | #27 | TV5 Huy | 3 | Đạt | #148 |
| US-018 | #26 | TV5 Huy | 5 | Đạt | #147 |
| US-015 | #23 | TV3 Hùng | 3 | Đạt; #149 của TV1 Khánh sửa phần in nhiều trang | #141, #149 |
| US-008 (AC-026) | #16 | TV3 Hùng | – | Đạt (SP đã tính ở Sprint 3) | #140 |
| TS-004 | #35 | TV1 Khánh (chuyển từ TV2 Dũng) | 2 | Đạt | #154, #156 (thay #153) |
| US-028 | | TV1 Khánh | 3 | Đạt, bổ sung 12/12 | #159 |
| US-029 | | TV1 Khánh | 3 | Đạt, bổ sung 12/12 | #160 |
| US-030 | | TV1 Khánh | 2 | Đạt, bổ sung 12/12 | #161 |
| US-031 | | TV1 Khánh | 2 | Đạt, bổ sung 12/12 | #162 |
| US-032 | | TV1 Khánh | 2 | Đạt, bổ sung 12/12 | #163 |
| US-011 | #19 | TV4 Đạt | 5 | Chưa vào `main`: nhánh `feature/US-011-thu-tat-ca-cac-khoan` có 1 commit ngày 12/12, chưa mở Pull Request | |
| US-012 | #20 | TV4 Đạt | 3 | Chưa vào `main` | |
| US-013 | #21 | TV4 Đạt | 3 | Chưa vào `main` | |
| US-014 | #22 | TV4 Đạt | 3 | Chưa vào `main` | |
| **Tổng** | | | **47** | **33 SP vào `main`** | |

### 2.3. Pull Request đã merge trong Sprint 4

Trên `main` sáng 13/12: 365 test đơn vị và 125 test tích hợp trên MySQL,
0 lỗi.

| Nhóm việc | Pull Request |
|---|---|
| Phát hành `v0.3.0`, bắt đầu Sprint 4 | #143, #144 |
| Thu phí: US-008 AC-026, US-015, kiểm tra khoản phải nộp khi lập phiếu | #140, #141, #149, #152 |
| Báo cáo, thống kê: US-016 – US-019 | #142, #145, #146, #147, #148, #150 |
| Giao diện (TS-004) | #154, #156 |
| Story bổ sung: US-028 – US-032 | #157, #159, #160, #161, #162, #163 |
| Sửa lỗi, cài đặt, tài liệu | #151, #155, #158, #164, #165, #166, #168 |
| Đo thời gian các màn tra cứu (NFR-005) | #167 |

## 3. Quyết định Scrum Master giữa hai buổi họp

Cả nhóm đồng ý các quyết định dưới đây.

| Ngày | Quyết định |
|---|---|
| 07/12 | Bốn quyết định khi phát hành `v0.3.0`, ghi ở [biên bản Sprint Review 3](2026-12-13-sprint-review-3.md) mục 3. |
| 11/12 | TS-004 chuyển từ TV2 Dũng sang TV1 Khánh. |
| 12/12 | Yêu cầu thay đổi từ buổi kiểm thử nhóm: Feature F-01, F-02, F-04, F-06 có "sửa" hoặc "tạm trú" nhưng bị bỏ sót khi tách story. Bổ sung US-028 – US-032 (12 SP, AC-080 – AC-100, giả định 53 – 59); US-031 sửa đợt tạm trú, tạm vắng (F-03) bổ sung cùng đợt. |
| 12/12 | Phiếu thu không sửa; lập sai thì hủy và lập lại (US-014). |

## 4. Retrospective Sprint 4

| Câu hỏi | Nội dung nhóm thống nhất |
|---|---|
| Giữ | Rà soát sau khi gộp, trước khi phát hành (#145, #149, #150, #152, #154). Pull Request có ảnh và bước kiểm tra tay. Người viết phần code gốc làm reviewer khi người khác sửa (#150). |
| Bỏ | Code đẩy lên muộn: #141, #142 mở ngày 06/12, cuối Sprint 3; nhánh US-011 đến 12/12 mới có commit, chưa mở Pull Request. Tự gộp Pull Request sát lúc phát hành (07/12: #142 gộp 15:30, PR phát hành #143 gộp 15:33). Bảng Project không khớp repo: Issue đã đóng (#10, #15, #16, #18, #23 – #27) vẫn ở cột Sprint Backlog hoặc Product Backlog. |
| Thử ở tuần chốt | Chỉ Scrum Master gộp vào `main`. Mở Pull Request nháp ngay khi có commit đầu tiên. Bảng Project chỉ ghi "Đang làm" khi repo đã có nhánh hoặc Pull Request; cập nhật cột khi merge. |

## 5. Nội dung đã chốt

| # | Nội dung | Quyết định |
|---|---|---|
| 1 | US-011 | TV4 Đạt gộp `main` vào nhánh `feature/US-011-thu-tat-ca-cac-khoan`, giữ phần đã có trên `main` (#140, #152), mở Pull Request trong buổi chiều 13/12, TV1 Khánh review. Chiều 13/12 TV4 Đạt chưa làm thì TV1 Khánh nhận US-011 – US-014: US-011 làm tiếp trên nhánh của TV4 Đạt, giữ commit `a10ef79` của TV4 Đạt. |
| 2 | US-012 – US-014 | TV4 Đạt làm ngay sau khi US-011 vào `main`, gộp trước 16/12; quá 16/12 chưa có Pull Request thì Scrum Master chia lại để kịp UAT lần 2. Trường hợp TV1 Khánh đã nhận theo mục 1 thì TV1 Khánh làm, gộp trước 16/12. |
| 3 | UAT | Bỏ UAT lần 1. UAT lần 2 ngày 17/12. TV2 Dũng soạn kịch bản theo AC của mọi story trên `main` và dữ liệu mẫu trước 15/12, TV1 Khánh review. |
| 4 | `v0.4.0` | Phát hành ngày 13/12 với các story đã có trên `main`; US-011 – US-014 ghi là hạn chế. |
| 5 | Hồ sơ nộp cuối kỳ (Issue #74 mục 7) | Báo cáo: TV1 Khánh tổng hợp, mỗi thành viên viết phần story mình làm trước 17/12. Slide và kịch bản demo: TV3 Hùng. SRS, tài liệu kiểm thử, hướng dẫn cài đặt: TV1 Khánh cập nhật lần cuối. Hạn chung 18/12. |
| 6 | Mốc nộp | Phát hành `v1.0.0` ngày 19/12, nộp bài trước 20/12. |

## 6. Kế hoạch tuần chốt

Thứ Hai 14/12/2026 – Chủ nhật 20/12/2026. Không nhận story mới; chỉ làm nốt
US-011 – US-014, sửa lỗi, sửa theo kết quả kiểm thử và hoàn thiện tài liệu
nộp.

| # | Việc | Người phụ trách | Hạn |
|---|---|---|---|
| 1 | Mở Pull Request US-011 | TV4 Đạt (chưa làm thì TV1 Khánh nhận) | Chiều 13/12 |
| 2 | US-011 – US-014 vào `main` | TV4 Đạt hoặc TV1 Khánh theo mục 5 | Trước 16/12 |
| 3 | Góp ý review Báo cáo thu, tỷ lệ đầu cột biểu đồ, test case AC-048 – AC-053 | TV5 Huy | 15/12 |
| 4 | Test case AC-026, AC-044, AC-045; Javadoc `ThongBaoPhiService` | TV3 Hùng | 15/12 |
| 5 | Kịch bản và dữ liệu mẫu UAT lần 2 | TV2 Dũng, TV1 Khánh review | Trước 15/12 |
| 6 | Chạy UAT lần 2, sửa lỗi phát hiện | Cả nhóm | Chạy 17/12, sửa xong trước 19/12 |
| 7 | Phần báo cáo của từng story | Mỗi thành viên | Trước 17/12 |
| 8 | Tổng hợp báo cáo | TV1 Khánh | 18/12 |
| 9 | Slide và kịch bản demo | TV3 Hùng | 18/12 |
| 10 | SRS, tài liệu kiểm thử, hướng dẫn cài đặt bản cuối | TV1 Khánh | 18/12 |
| 11 | Phát hành `v1.0.0` | TV1 Khánh | 19/12 |
| 12 | Nộp bài | Cả nhóm | Trước 20/12 |
