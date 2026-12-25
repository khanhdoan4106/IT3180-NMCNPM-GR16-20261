# 08. Product Backlog (MoSCoW)

## Tổng hợp

**Theo MoSCoW** (tính trên 36 mục US và TS):

| Ưu tiên | Số mục |
|---|---|
| Must | 15 |
| Should | 18 |
| Could | 3 |
| Won't | 0 |

Cột **Sprint** và **Phụ trách** để trống, nhóm điền ở buổi Sprint Planning.
Story Point là ước lượng ban đầu, chốt lại bằng Planning Poker (giả định 3,
[11-chot-va-gia-dinh.md](11-chot-va-gia-dinh.md)).

**Kết quả Sprint 3** (v0.3.0, Scrum Master chốt 07/12/2026): đạt 27/35 SP.
US-011, US-012 chưa có trên `main`, chuyển sang Sprint 4, vẫn do TV4 Đạt
làm (đã gộp trong tuần chốt: #172, #173). US-016 thuộc Sprint 4, làm sớm một phần trong Sprint 3. Dự án có
một lần UAT, ngày 15/12/2026 ([biên bản](../testing/uat-lan-2.md)). Cột
**Phụ trách** là người được giao ở Sprint Planning; người làm thực tế (theo
git) ghi trong cột Trạng thái khi khác người được giao.

**Tuần chốt** (bổ sung 12/12/2026, sau buổi kiểm thử nhóm): US-028 – US-032,
12 SP, TV1 Khánh làm. Các chức năng này thuộc F-01 – F-04, F-06 nhưng trước đây
chưa có story riêng.

**v2.0** (15/12 – 21/12/2026): US-024, US-025, 16 SP. US-025 ước lượng ban đầu
5 SP, chốt lại 8 SP khi tách thành hai phần (nhập tệp 5 SP, tách số thu 3 SP).

## EPIC-01: Quản lý hộ gia đình và nhân khẩu

Ưu tiên epic: **Must**

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-001 | Thêm thông tin hộ gia đình và diện tích căn hộ khi cư dân mới chuyển đến | Must | Sprint 1 | TV2 Dũng | Hoàn thành | 3 |
| US-002 | Lưu thông tin nhân khẩu và quan hệ với chủ hộ | Must | Sprint 1, Sprint 2 | TV2 Dũng | Hoàn thành (#98, #106) | 5 |
| US-003 | Ghi nhận tạm trú, tạm vắng kèm ngày bắt đầu và kết thúc | Must | Sprint 1 | TV2 Dũng | Hoàn thành | 5 |
| US-004 | Xuất danh sách nhân khẩu tạm vắng | Should | Sprint 3 | TV5 Huy | Hoàn thành (#133, #138); có hộp xem trước khi in | 3 |
| US-026 | Đổi chủ hộ (chủ hộ mất, chuyển đi, tách hộ) | Should | Sprint 2, Sprint 3 | TV2 Dũng | Hoàn thành (#123) | 3 |
| US-027 | Lịch sử biến động nhân khẩu trong hộ | Should | Sprint 2, Sprint 3 | TV2 Dũng | Hoàn thành (#122, #127, #128) | 5 |
| US-028 | Sửa thông tin hộ gia đình đã nhập | Must | Tuần chốt | TV1 Khánh | Hoàn thành (#159) | 3 |
| US-029 | Sửa thông tin nhân khẩu đã nhập | Must | Tuần chốt | TV1 Khánh | Hoàn thành (#160) | 3 |
| US-031 | Sửa đợt tạm trú, tạm vắng đã ghi | Should | Tuần chốt | TV1 Khánh | Hoàn thành (#162) | 2 |
| US-032 | Lập danh sách người đang tạm trú cho công an phường | Should | Tuần chốt | TV1 Khánh | Hoàn thành (#163) | 2 |

## EPIC-02: Quản lý danh mục và khoản thu

Ưu tiên epic: **Must**

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-005 | Hệ thống tự tính phí dịch vụ và phí quản lý theo diện tích × đơn giá | Must | Sprint 2 | TV3 Hùng | Hoàn thành (#108) | 5 |
| US-006 | Tự tạo khoản thu tự nguyện mới theo từng đợt (VD Quỹ vì người nghèo) | Must | Sprint 1, Sprint 2 | TV3 Hùng | Hoàn thành (#97) | 3 |
| US-007 | Ghi nhận số tiền đóng góp tùy ý (kể cả 0đ) cho nhiều quỹ của một hộ | Must | Sprint 3 | TV4 Đạt | Hoàn thành (#129, #132), TV1 Khánh làm | 5 |
| US-008 | Cập nhật lại giá trị khoản thu của một hộ trước khi hộ đóng | Should | Sprint 3, Sprint 4 | TV3 Hùng | Hoàn thành (#134, #137: AC-025; #140: AC-026) | 3 |
| US-009 | Hệ thống tự tạo danh sách công nợ cho tất cả các phòng vào đầu mỗi tháng | Must | Sprint 2, Sprint 3 | TV1 Khánh, TV3 Hùng | Hoàn thành (#109, #118, #119) | 5 |
| US-030 | Sửa tên, thời gian, số tiền của khoản thu tự nguyện; đóng, mở lại khoản | Should | Tuần chốt | TV1 Khánh | Hoàn thành (#161) | 2 |

## EPIC-03: Thu phí và thanh toán

Ưu tiên epic: **Must**

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-010 | Nhập mã phòng để xem ngay các khoản chưa đóng | Must | Sprint 3 | TV4 Đạt | Hoàn thành (#135, #137), TV2 Dũng làm | 3 |
| US-011 | Thu tất cả các khoản của hộ bằng một nút và hệ thống tự cộng tổng | Must | Sprint 4 | TV4 Đạt | Hoàn thành (#172) | 5 |
| US-012 | Chọn tiền mặt hoặc chuyển khoản và hệ thống tự lưu người thu | Must | Sprint 4 | TV4 Đạt | Hoàn thành (#173); kiểm thử AC-036 – AC-038 | 3 |
| US-013 | In biên lai từ phần mềm sau khi thu | Should | Sprint 4 | TV4 Đạt | Hoàn thành (#174); in ra Microsoft Print to PDF đạt (UAT K1), in ra giấy ngày 25/12/2026 | 3 |
| US-014 | Hủy phiếu thu nhầm trong ngày | Should | Sprint 4 | TV4 Đạt | Hoàn thành (#178) | 3 |
| US-015 | In thông báo các khoản phí hàng tháng cho từng hộ | Should | Sprint 4 | TV3 Hùng | Hoàn thành (#141; #149 in nhiều trang, TV1 Khánh làm) | 3 |

## EPIC-04: Thống kê và báo cáo

Ưu tiên epic: **Should**

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-016 | Xem tổng tiền đã thu trong tháng ngay trên màn hình chính | Should | Sprint 3, Sprint 4 | TV5 Huy | Hoàn thành AC-046, AC-047 và giả định 24, 46 (biểu đồ công nợ 6 tháng, tỷ lệ thu tháng) | 5 |
| US-017 | Lọc danh sách hộ nợ phí quá 3 tháng | Should | Sprint 4 | TV5 Huy | Hoàn thành (#146) | 3 |
| US-018 | Xuất báo cáo thu tiền ra Excel theo mẫu thủ công cũ | Could | Sprint 4 | TV5 Huy | Hoàn thành (#147) | 5 |
| US-019 | Xem tổng thu của từng khoản/quỹ theo đợt | Should | Sprint 4 | TV5 Huy | Hoàn thành (#148) | 3 |

## EPIC-05: Tài khoản, bảo mật và nền tảng hệ thống

Ưu tiên epic: **Must**

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-020 | Đăng ký tài khoản đăng nhập | Must | Sprint 1 | TV1 Khánh | Hoàn thành | 3 |
| US-021 | Đăng nhập bằng tên đăng nhập và mật khẩu | Must | Sprint 1 | TV1 Khánh | Hoàn thành | 3 |
| US-022 | Phân quyền Quản trị viên và Thủ quỹ | Should | Sprint 2 | TV1 Khánh | Hoàn thành | 5 |
| US-023 | Đổi mật khẩu và cập nhật thông tin cá nhân | Should | Sprint 2 | TV1 Khánh | Hoàn thành | 3 |
| TS-001 | Sao lưu dữ liệu MySQL định kỳ (hàng ngày/tuần) để tránh mất dữ liệu | Should | Sprint 1 | TV5 Huy | Hoàn thành | 5 |
| TS-002 | Ghi nhật ký mọi thao tác thay đổi dữ liệu quan trọng | Should | Sprint 2 | TV5 Huy | Hoàn thành (#103) | 5 |
| TS-003 | Thiết lập ứng dụng Java máy tính để bàn kết nối CSDL MySQL tập trung | Must | Sprint 1 | TV1 Khánh | Hoàn thành | 5 |
| TS-004 | Rà soát giao diện dễ dùng cho người lớn tuổi (chữ rõ, ít bước thao tác) | Could | Sprint 4 | TV2 Dũng | Hoàn thành rà soát (UAT H15: 5 bước); K8 chờ người dùng thật, không chặn phát hành | 2 |

## EPIC-06: Phí gửi xe (v2.0)

Ưu tiên epic: **Should** (v2.0)

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-024 | Quản lý biển số và tự tính phí gửi xe (70.000 đ/xe máy, 1.200.000 đ/ô tô) | Should | v2.0 | TV2 Dũng, TV3 Hùng | Hoàn thành (#205, #207) | 8 |

## EPIC-07: Thu hộ điện, nước, internet (v2.0)

Ưu tiên epic: **Could** (v2.0)

| ID | Mô tả ngắn | Ưu tiên | Sprint | Phụ trách | Trạng thái | SP |
|---|---|---|---|---|---|---|
| US-025 | Import file thông báo từ điện lực, nhà mạng; tách thu hộ khỏi số thu của chung cư | Could | v2.0 | TV4 Đạt, TV2 Dũng | Hoàn thành (#209, #206) | 8 |
