# Sprint Review 3 và Retrospective 3 (họp muộn)

- **Thời gian:** Chủ nhật 13/12/2026, đầu buổi Sprint Review 4
- **Thành phần:** ⟨ghi sau họp⟩
- **Vắng:** ⟨ghi sau họp⟩

Buổi Sprint Review 3, Retrospective 3 và Sprint Planning 4 dự kiến Chủ nhật
06/12 không họp được. Scrum Master chốt các quyết định ngày 07/12 và phát
hành `v0.3.0` cùng ngày; Sprint 4 làm theo kế hoạch ở Issue #74. Phần
review và retrospective Sprint 3 làm muộn ở đầu buổi họp 13/12.

## 1. Chương trình họp

| # | Nội dung | Kết quả |
|---|---|---|
| 1 | Sprint Review 3: đối chiếu Sprint Goal và story | Mục 2 |
| 2 | Xác nhận các quyết định ngày 07/12 | Mục 3 |
| 3 | Retrospective Sprint 3 | Mục 4 |

## 2. Sprint Review 3

Sprint 3: Thứ Hai 30/11/2026 – Chủ nhật 06/12/2026.

### 2.1. Sprint Goal Sprint 3

> Thủ quỹ gõ mã phòng là thấy ngay các khoản chưa đóng, thu tiền cả hộ
> trong một lần với tổng tự cộng, hình thức thanh toán và người thu được
> lưu lại, và ghi được đóng góp tự nguyện của từng hộ cho các quỹ. Ban
> quản trị in được thông báo phí cho từng hộ và danh sách tạm vắng nộp
> công an phường. Công nợ được chốt hằng tháng; Ban quản trị đổi được chủ
> hộ và xem được lịch sử biến động của hộ.

**Kết luận: đạt một phần.** 27/35 SP đã vào `main`. Thủ quỹ chưa thu được
tiền cả hộ trong một lần và chưa lưu được hình thức thanh toán (US-011,
US-012). Phần thông báo phí (US-015) đã chuyển sang Sprint 4 trong kế
hoạch Issue #73.

### 2.2. Story của Sprint 3

| ID | Issue | Người làm | SP | Kết quả | Pull Request |
|---|---|---|---|---|---|
| US-010 | #18 | TV2 Dũng | 3 | Đạt | #135, #137 |
| US-011 | #19 | TV4 Đạt | 5 | Chưa vào `main`, chuyển Sprint 4 | |
| US-012 | #20 | TV4 Đạt | 3 | Chưa vào `main`, chuyển Sprint 4 | |
| US-007 | #15 | TV1 Khánh | 5 | Đạt | #129, #132 |
| US-008 (AC-025) | #16 | TV3 Hùng | 3 | Đạt; AC-026 làm ở Sprint 4 | #134, #137 |
| US-004 | #10 | TV5 Huy | 3 | Đạt; xem trước khi in làm sau | #133, #138 |
| US-009 | #17 | TV1 Khánh, tiếp phần của TV3 Hùng | 5 | Đạt | #109, #118, #119 |
| US-027 | #12 | TV2 Dũng | 5 | Đạt | #122, #127 |
| US-026 | #11 | TV2 Dũng | 3 | Đạt | #123 |
| **Tổng** | | | **35** | **27 SP vào `main`** | |

### 2.3. Việc ngoài kế hoạch đã vào `main`

| Việc | Người làm | Pull Request |
|---|---|---|
| Đánh dấu hộ và nhân khẩu chuyển đi (US-001, US-002) | TV1 Khánh | #128 |
| Thẻ "Đã thu tháng này" ở Trang chính (một phần US-016, làm sớm) | TV5 Huy | #136 |
| Giao diện theo thiết kế Figma | TV1 Khánh | #121 |

## 3. Quyết định Scrum Master ngày 07/12

Bốn quyết định dưới đây chốt khi phát hành, chưa qua họp nhóm.

| # | Quyết định | Ý kiến nhóm |
|---|---|---|
| 1 | US-011, US-012 chuyển sang Sprint 4, vẫn do TV4 Đạt làm. Sprint 3 đạt 27/35 SP. | |
| 2 | US-004 ghi người làm là TV5 Huy (#133, #138). | |
| 3 | UAT lần 1 chưa chạy, dời sang đầu Sprint 4, chạy trên `v0.3.0`. | |
| 4 | #140, #141, #142 không vào `v0.3.0`, vào `v0.4.0`. | |

## 4. Retrospective Sprint 3

Cột "Đề xuất để thảo luận" là đề xuất của Scrum Master, chưa phải ý kiến
của nhóm.

| Câu hỏi | Đề xuất để thảo luận (Scrum Master) | Ý kiến của nhóm |
|---|---|---|
| Giữ | Pull Request theo story, CI xanh cả hai job mới merge. Sau khi gộp thì chạy thử lại trên `main` và sửa ngay bằng Pull Request riêng (#137, #138). | ⟨ghi sau họp⟩ |
| Bỏ | Chuỗi việc nối tiếp qua nhiều người (US-010 → US-011 → US-012): US-011 chưa vào `main` kéo theo US-012 và AC-026. Merge màn hình chưa gắn vào ứng dụng (tab Tra cứu phí của US-010 đến #137 mới dùng được). | ⟨ghi sau họp⟩ |
| Thử | Mỗi Pull Request ghi các bước chạy tay trên ứng dụng kèm ảnh. Không họp được thì trong ngày hôm đó chốt bằng văn bản trong nhóm chat. | ⟨ghi sau họp⟩ |
