# BlueMoon – UI Design (Figma)

**Figma:** [BlueMoon – UI Design](https://www.figma.com/design/1JVmtDW4UetdW4hcKxae0H/BlueMoon-%E2%80%93-UI-Design)

## Chuẩn giao diện

Theo quyết định ngày 02/12, **giao diện của ứng dụng đang chạy là chuẩn**.
File Figma là tài liệu tham khảo; chỗ nào Figma khác ứng dụng thì lấy ứng
dụng và [ui.md](ui.md).

## Phạm vi thiết kế theo Sprint

### Sprint 1

Các màn hình đã có trong nhóm **Sprint 1 (prototype)** của Figma:

- Đăng nhập
- Đăng ký tài khoản
- Trang chính
- Quản lý hộ gia đình và form thêm/sửa
- Quản lý nhân khẩu và form thêm/sửa
- Tạm trú / tạm vắng
- Tạo khoản thu tự nguyện

### Sprint 2

Các màn hình đã có trong nhóm **Sprint 2 (prototype)** của Figma:

- Phân quyền
- Quản lý tài khoản
- Tính phí
- Chốt công nợ
- Ghi nhận đóng góp
- Đổi chủ hộ
- Lịch sử biến động

### Sprint 3

Rà soát các story Sprint 3 theo backlog. Không vẽ lại các màn đã có trong
ứng dụng:

- Tra cứu phí: đã có trong ứng dụng, không cần thiết kế lại.
- Sửa khoản thu: đã có trong ứng dụng, không cần thiết kế lại.
- Màn thu tiền (hình thức thanh toán, người thu): chuyển sang phạm vi thiết
  kế Sprint 4 để thống nhất với luồng biên lai và hủy phiếu.

### Sprint 4 – màn 17–24

8 màn đã dựng xong trong nhóm "Sprint 3–4 (handoff)" của file Figma (TV1
xác nhận trên Figma ngày 14/12/2026), theo khung giao diện hiện tại:

1. **Thu tiền:** chọn hình thức thanh toán, hiển thị/chọn người thu và
   thông tin người nộp; thiết kế luồng xác nhận lập phiếu.
2. **Biên lai:** danh sách/tìm kiếm phiếu thu và xem chi tiết biên lai.
3. **Hủy phiếu:** xác nhận hủy, nêu lý do và hiển thị kết quả/trạng thái.
4. **Thông báo phí:** danh sách thông báo, nội dung và trạng thái gửi.
5. **Tổng thu tháng:** tổng hợp số thu theo tháng và các chỉ số có dữ liệu.
6. **Lọc nợ:** bộ lọc hộ còn nợ, kỳ thu, khoản thu và trạng thái phù hợp
   với dữ liệu ứng dụng.
7. **Thống kê:** màn hình thống kê theo các tiêu chí có trong backlog.
8. **Xuất báo cáo:** chọn loại báo cáo/kỳ lọc, xem trước nếu có và xuất
   tệp.

Không tạo lại màn Tra cứu phí hoặc màn Sửa khoản thu. Không tự thêm trường,
trạng thái, chỉ số hay thao tác mà ứng dụng và backlog không hỗ trợ.

### v2.0 – màn 25–26

Các màn v2.0 đã dựng trong nhóm **"v2.0"** của file Figma (Issue #203, theo
AC trong #179, khung giao diện thực tế và [ui.md](ui.md), kích thước
1120×645, chỉ Quản trị viên được mở):

1. **Phương tiện (`25-phuong-tien`, `25b-phuong-tien-ngung-gui`):** nhóm
   menu *Hộ gia đình / Phương tiện* (US-024, AC-101 – AC-105). Form 2×2
   đăng ký/sửa phương tiện (hộ gia đình đang ở, loại xe máy/ô tô, biển số
   chuẩn hóa, ngày bắt đầu gửi), nút chính "Lưu phương tiện", thanh tìm
   kiếm theo biển số/căn hộ và hành động "Sửa", "Ngừng gửi", bảng 6 cột
   kèm nhãn trạng thái "Đang gửi" / "Đã ngừng". Kèm trạng thái lỗi trùng
   biển số (AC-102) và hộp thoại xác nhận "Ngừng gửi phương tiện" có ô
   "Ngày ngừng gửi *" (AC-105).
2. **Nhập thu hộ (tên lúc đó) (`26-nhap-thu-ho`, `26b-nhap-thu-ho-hop-le`):** nhóm menu
   *Khoản thu / Nhập thu hộ* (US-025, AC-110 – AC-113, AC-115, AC-116).
   Khung chọn tệp CSV UTF-8 (`ma_can_ho, loai_dich_vu, ky, so_tien`), nút
   "Chọn tệp CSV...", "Kiểm tra lại", "Xóa danh sách", bảng xem trước 7
   cột kèm nhãn "Hợp lệ" / "Lỗi" và cột "Chi tiết lỗi". Thể hiện đủ hai
   trạng thái: tệp có dòng sai (khóa nút chính "Nhập vào công nợ", băng
   cảnh báo liệt kê đủ số dòng sai và không nhập cả tệp) và tệp 0 lỗi (nút
   chính sẵn sàng, thông báo nhập thành công kèm số khoản, tổng tiền và
   nhật ký `NHAP_THU_HO`). Quyền Thủ quỹ ẩn màn này (AC-116); sửa số tiền
   khoản thu hộ chưa thu dùng màn *Chốt công nợ* hiện có (AC-115).

## Tiêu chí bàn giao từng màn

Mỗi màn thiết kế cần thể hiện đủ:

- Khung ứng dụng trái – đầu – thân và vị trí trong menu.
- Tiêu đề, mô tả ngắn, nút chính; tối đa một nút chính theo [ui.md](ui.md).
- Thành phần nhập liệu, bảng, bộ lọc, thông tin và hành động.
- Trạng thái rỗng, lỗi xác thực, thành công và xác nhận thao tác nguy hiểm
  khi phù hợp.
- Tên trường/dữ liệu, quy tắc nhập và thông báo lỗi để người code dựng
  JavaFX không phải tự suy đoán.
- Khả năng hiển thị ở 1120×645; không cắt chữ, nút hoặc trường nhập.
- Dùng đúng thuật ngữ tiếng Việt, màu, chữ, kích thước, tương phản và
  component đã chốt trong [ui.md](ui.md).

## Ghi chú

- Các phương án màu trong Figma không phải quyết định; màu đang dùng ghi ở
  [ui.md](ui.md).
- Figma là bản thiết kế tham khảo; giao diện ứng dụng đang chạy là chuẩn.
- Chỉ đánh dấu hoàn thành trong Issue #70 sau khi màn tương ứng đã được
  dựng trong Figma, được rà soát theo [ui.md](ui.md) và có thể bàn giao
  cho thành viên lập trình.
- Quy chuẩn giao diện chung: [ui.md](ui.md).
