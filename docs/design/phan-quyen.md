# Phân quyền theo vai trò (US-022)

Bảng chức năng – vai trò cho cả nhóm, dùng khi làm US-022 và khi mỗi người
viết Service của mình. Hai vai trò theo `VaiTro`: **Quản trị viên**
(`QUAN_TRI`) và **Thủ quỹ** (`THU_QUY`), giả định 2 trong
[11-chot-va-gia-dinh.md](../requirements/11-chot-va-gia-dinh.md).

Căn cứ chính:

- **AC-060:** Thủ quỹ "chỉ dùng được chức năng thu phí và tra cứu".
- **AC-061:** Quản trị viên dùng được mọi chức năng, gồm quản lý tài khoản.
- **AC-062:** người không có quyền thì không thấy thông tin nhân khẩu và
  công nợ của hộ.
- **Giả định 17:** phân quyền hai lớp, menu ẩn chức năng không được dùng
  và Service kiểm tra lại vai trò ở mỗi thao tác.
- **Giả định 18:** chỉ Quản trị viên quản lý tài khoản, không tự khóa hay tự
  đổi vai trò của mình.
- **Giả định 28:** Thủ quỹ chỉ hủy phiếu thu do chính mình lập.
- **Giả định 51:** phạm vi "thu phí" của Thủ quỹ ở AC-060 (mục 2).

Bảng đã được nhóm chốt ở họp Sprint Review 1 ngày 22/11/2026
([biên bản](../meeting-notes/2026-11-22-sprint-review-1.md), mục 4).

## 1. Ma trận chức năng – vai trò

Ký hiệu: **Có** là dùng được; **Không** là không thấy trên menu và Service
từ chối.

### 1.1. Màn hình

Theo đúng thứ tự trong `ManHinh` (cũng là thứ tự trên menu trái).

| Màn hình (`ManHinh`) | Nhóm menu | US | Quản trị viên | Thủ quỹ | Căn cứ |
|---|---|---|---|---|---|
| Trang chính (`TRANG_CHINH`) | – | US-016 | Có | Có (trang mở đầu sau đăng nhập), gồm thẻ tổng thu tháng, tổng còn nợ | AC-061; giả định 51, 83 |
| Hộ gia đình (`HO_GIA_DINH`) | Hộ gia đình | US-001 | Có | Không | AC-060, AC-062 |
| Nhân khẩu (`NHAN_KHAU`) | Hộ gia đình | US-002 | Có | Không | AC-060, AC-062; giả định 48 |
| Tạm trú, tạm vắng (`TAM_TRU_TAM_VANG`) | Hộ gia đình | US-003 | Có | Không | AC-060, AC-062 |
| Phương tiện (`PHUONG_TIEN`) | Hộ gia đình | US-024 | Có | Không | AC-109 |
| Báo cáo nhân khẩu (`BAO_CAO_NHAN_KHAU`) | Hộ gia đình | US-004 | Có | Không | AC-060, AC-062 |
| Danh mục khoản thu (`DANH_MUC_KHOAN_THU`) | Khoản thu | US-005 (đổi đơn giá), US-006 | Có | Không | AC-016; US-006 "Là Ban quản trị"; giả định 51 |
| Chốt công nợ (`CHOT_CONG_NO`) | Khoản thu | US-009, US-008 (sửa khoản phải nộp của hộ) | Có | Có | Giả định 15, 32, 51 |
| Nhập tiền điện, nước, internet (`NHAP_THU_HO`) | Khoản thu | US-025 | Có | Không | AC-116 |
| Thông báo phí (`THONG_BAO_PHI`) | Khoản thu | US-015 | Có | Không | AC-060; US-015 "Là Ban quản trị" |
| Thu phí (`THU_PHI`) | Thu phí | US-007, US-010, US-011, US-012 | Có | Có | AC-060 (thu phí và tra cứu) |
| Phiếu thu (`PHIEU_THU`) | Thu phí | US-013, US-014 | Có | Có; hủy phiếu theo mục 1.2 | AC-060; giả định 28 |
| Hộ nợ đọng (`NO_DONG`) | Thống kê | US-017 | Có | Có; không có số điện thoại của hộ, cả trên màn lẫn trong tệp Excel | AC-060 (tra cứu), AC-062; giả định 51, 83 |
| Thống kê theo khoản thu (`THONG_KE_KHOAN_THU`) | Thống kê | US-019 | Có | Có, gồm xuất Excel | AC-060 (tra cứu); giả định 51 |
| Báo cáo thu (`BAO_CAO_THU`) | Thống kê | US-018 | Có | Có | Giả định 51 |
| Tài khoản (`TAI_KHOAN`) | Hệ thống | US-020, US-022, US-023 | Có | Chỉ phần tài khoản của mình (US-023); không thấy phần quản lý tài khoản | AC-061; giả định 18, 19 |
| Nhật ký thao tác (`NHAT_KY`) | Hệ thống | TS-002 | Có | Không | AC-069; giả định 44 |

Ghi chú:

- Thủ quỹ không mở màn Hộ gia đình, Nhân khẩu, nhưng màn Thu phí vẫn hiện
  những gì cần để thu tiền: mã căn hộ, tên chủ hộ, các khoản chưa đóng
  của hộ đang tra cứu (AC-060 "tra cứu").
- Dân tộc, tôn giáo chỉ Quản trị viên xem và sửa (giả định 48). Màn hình
  nào có hiện nhân khẩu thì không đưa hai trường này cho Thủ quỹ.
- Mỗi màn hình chỉ gồm các story cùng một mức quyền, để Service kiểm tra
  bằng `PhanQuyen.yeuCau(ManHinh)` là đủ. Vì vậy US-008 đặt ở màn Chốt công
  nợ (Thủ quỹ được dùng) thay vì Danh mục khoản thu, và US-018 có màn Báo
  cáo thu riêng, tách khỏi Thống kê theo khoản thu (US-019).

### 1.2. Thao tác đặc biệt

| Thao tác | US | Quản trị viên | Thủ quỹ | Căn cứ |
|---|---|---|---|---|
| Quản lý tài khoản: tạo tài khoản, đổi vai trò, khóa/mở khóa, đặt lại mật khẩu | US-020, US-022 | Có, trừ tự khóa hay tự đổi vai trò của mình | Không | AC-061; giả định 2, 18 |
| Hủy phiếu thu | US-014 | Có, mọi phiếu, trong ngày lập phiếu | Chỉ phiếu do mình lập, trong ngày lập phiếu | AC-041, AC-042; giả định 28, 38 |
| Xem nhật ký thao tác | TS-002 | Có | Không | AC-069; giả định 44 |

## 2. Quyền của Thủ quỹ (chốt 22/11, sửa 24/12)

Bốn story US-005, US-008, US-009, US-018 viết "Là Thủ quỹ", trong khi AC-060
cho Thủ quỹ "thu phí và tra cứu". Nhóm thống nhất hiểu "thu phí" gồm cả
công việc trước và sau khi thu tiền (giả định 51):

| Story | Nội dung | Màn hình | UC | Thủ quỹ |
|---|---|---|---|---|
| US-005 | Đổi đơn giá phí dịch vụ, phí quản lý (AC-016) | Danh mục khoản thu | UC011 "Cập nhật đơn giá phí" | Không |
| US-008 | Sửa khoản phải nộp của một hộ trước khi hộ đóng | Chốt công nợ | UC013 | Có |
| US-009 | Chốt công nợ đầu tháng | Chốt công nợ | UC014 | Có |
| US-018 | Xuất báo cáo thu tiền ra Excel | Báo cáo thu | UC023 | Có |
| US-016 | Thẻ tổng thu tháng trên Trang chính | Trang chính | UC021 | Có |
| US-017 | Xem, xuất Excel hộ nợ đọng, không có số điện thoại | Hộ nợ đọng | UC022 | Có (từ 24/12) |
| US-019 | Xem, xuất Excel thống kê theo khoản thu | Thống kê theo khoản thu | UC024 | Có (từ 24/12) |

Hai dòng cuối đổi ngày 24/12/2026 khi soát lỗi. Căn cứ:
[03-visionary-scenario.md](../requirements/03-visionary-scenario.md) mục 8
ghi người dùng phần thống kê và báo cáo là "Ban quản trị, Thủ quỹ". Hai màn
này chỉ đọc số tiền; số điện thoại là thông tin của hộ nên
`NoDongService` bỏ trước khi trả về cho Thủ quỹ (AC-062).

## 3. Cài đặt trong mã

Hai lớp kiểm tra theo giả định 17, đã cài ở US-022 (#94).

### 3.1. Lớp 1: menu và điều hướng

- **`ManHinh`** (`util`): mỗi màn hình ghi thêm vai trò được mở, theo cột
  Quản trị viên, Thủ quỹ ở mục 1.1. Đây là chỗ duy nhất ghi quyền mở màn
  hình.
- **`CuaSoChinhController.taoMenu()`**: đang duyệt `ManHinh.values()` và
  tạo nút cho mọi màn hình. Bỏ qua màn hình vai trò hiện tại không được
  mở; `NhomMenu` không còn mục nào thì không hiện tên nhóm.
- **`DieuHuong.mo()`**: đang chặn chưa đăng nhập. Thêm chặn khi vai trò
  không được mở màn hình đó (không mở, về Trang chính).
- **Giả định 17, đọc lại tài khoản:** trước mỗi lần mở màn hình, đọc lại
  tài khoản từ CSDL theo `id` của người trong `PhienDangNhap`. Tài khoản đã
  khóa (`tai_khoan.hoat_dong = FALSE`) thì `PhienDangNhap.ketThuc()` và về
  màn đăng nhập; vai trò đã đổi thì cập nhật phiên và tạo lại menu.

- **Đang ở trên màn (giả định 17):** tài khoản bị khóa hoặc đổi vai trò khi
  màn đang mở thì lần lưu kế tiếp bị từ chối, xem
  [nhat-ky-thao-tac.md](nhat-ky-thao-tac.md).

### 3.2. Lớp 2: Service

- Mỗi hàm `public` của Service thay đổi hoặc đọc dữ liệu lấy người đang
  đăng nhập bằng `PhienDangNhap.nguoiDung()` rồi kiểm tra
  `NguoiDung.vaiTro()` theo bảng mục 1, trước khi gọi DAO. Chưa đăng nhập
  hoặc sai vai trò thì báo lỗi, không gọi DAO.
- Ví dụ trên `main`: `TaiKhoanService.taoTaiKhoan()` chưa kiểm tra vai trò;
  US-022 thêm kiểm tra chỉ `QUAN_TRI` (AC-061).
- Quy tắc theo người làm, không chỉ theo vai trò, cũng nằm ở Service: hủy
  phiếu thu so người lập phiếu với `NguoiDung.id()` (giả định 28); không
  tự khóa, tự đổi vai trò (giả định 18).
- Không dựa vào việc menu đã ẩn: Service vẫn kiểm tra, vì Controller khác
  hoặc test có thể gọi thẳng Service.

### 3.3. Kiểm thử

- Test Service đặt người đăng nhập bằng `PhienDangNhap.batDau()` (hàm
  `package-private`, test cùng gói `com.bluemoon.service` gọi được) và
  `PhienDangNhap.ketThuc()` sau mỗi test.
- Mỗi Service có ít nhất một test Thủ quỹ bị từ chối ở thao tác chỉ dành
  cho Quản trị viên, và một test khi chưa đăng nhập.
- Thêm test cho menu: với từng vai trò, danh sách `ManHinh` hiện ra khớp
  bảng mục 1.1 (đặt cạnh các test của `ManHinhTest`).
