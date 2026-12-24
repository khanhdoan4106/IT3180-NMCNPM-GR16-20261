# Sơ đồ tổng thể

Các sơ đồ mô hình hoá yêu cầu và thiết kế của BlueMoon v1.0, viết bằng văn
bản (PlantUML, DBML). Nguồn: [user story](../../requirements/07-user-stories.md),
[Epic/Feature](../../requirements/06-epic-feature-list.md),
[chốt và giả định](../../requirements/11-chot-va-gia-dinh.md),
[schema.sql](../../../database/schema.sql), [kiến trúc](../kien-truc.md),
[thuật ngữ](../../thuat-ngu.md) và mã nguồn trong `src/`.

**Mã UC và tên thực thể ở tệp này là mã chung cho cả nhóm.** Sơ đồ của thành
viên dùng đúng các mã, tên này; cần thêm hoặc đổi thì báo TV1 sửa tệp này
trước.

## 1. Danh sách sơ đồ

| Sơ đồ | Tệp nguồn | Ảnh | Người phụ trách |
|---|---|---|---|
| Use case tổng quan | [use-case-tong-quan.puml](use-case-tong-quan.puml) | [use-case-tong-quan.png](use-case-tong-quan.png) | TV1 Khánh |
| ERD khái niệm (Chen) | [erd-khai-niem.puml](erd-khai-niem.puml) | [erd-khai-niem.png](erd-khai-niem.png) | TV1 Khánh |
| Lược đồ CSDL (13 bảng) | [luoc-do-csdl.dbml](luoc-do-csdl.dbml), [luoc-do-csdl.puml](luoc-do-csdl.puml) | [luoc-do-csdl.png](luoc-do-csdl.png) | TV1 Khánh |
| DFD mức ngữ cảnh | [dfd-ngu-canh.puml](dfd-ngu-canh.puml) | [dfd-ngu-canh.png](dfd-ngu-canh.png) | TV1 Khánh |
| DFD mức 1 | [dfd-muc-1.puml](dfd-muc-1.puml) | [dfd-muc-1.png](dfd-muc-1.png) | TV1 Khánh |
| Biểu đồ lớp tầng model | [bieu-do-lop-model.puml](bieu-do-lop-model.puml) | [bieu-do-lop-model.png](bieu-do-lop-model.png) | TV1 Khánh |
| Use case nhóm Cư trú | [use-case-cu-tru.puml](use-case-cu-tru.puml) | [use-case-cu-tru.png](use-case-cu-tru.png) | TV1 Khánh |
| Use case nhóm Khoản thu | [use-case-khoan-thu.puml](use-case-khoan-thu.puml) | [use-case-khoan-thu.png](use-case-khoan-thu.png) | TV1 Khánh |
| Use case nhóm Thu phí | [use-case-thu-phi.puml](use-case-thu-phi.puml) | [use-case-thu-phi.png](use-case-thu-phi.png) | TV1 Khánh |
| Use case nhóm Thống kê | [use-case-thong-ke.puml](use-case-thong-ke.puml) | [use-case-thong-ke.png](use-case-thong-ke.png) | TV5 Huy |
| Máy trạng thái cư trú của Nhân khẩu | [trang-thai-nhan-khau.puml](trang-thai-nhan-khau.puml) | [trang-thai-nhan-khau.png](trang-thai-nhan-khau.png) | TV1 Khánh |
| Máy trạng thái Khoản phải nộp | [trang-thai-khoan-phai-nop.puml](trang-thai-khoan-phai-nop.puml) | [trang-thai-khoan-phai-nop.png](trang-thai-khoan-phai-nop.png) | TV1 Khánh |
| Máy trạng thái Phiếu thu | [trang-thai-phieu-thu.puml](trang-thai-phieu-thu.puml) | [trang-thai-phieu-thu.png](trang-thai-phieu-thu.png) | TV1 Khánh |
| Hoạt động UC009 – Đổi chủ hộ | [hoat-dong-uc009-doi-chu-ho.puml](hoat-dong-uc009-doi-chu-ho.puml) | [hoat-dong-uc009-doi-chu-ho.png](hoat-dong-uc009-doi-chu-ho.png) | TV1 Khánh |
| Hoạt động UC014 – Chốt công nợ | [hoat-dong-uc014-chot-cong-no.puml](hoat-dong-uc014-chot-cong-no.puml) | [hoat-dong-uc014-chot-cong-no.png](hoat-dong-uc014-chot-cong-no.png) | TV1 Khánh |
| Hoạt động UC017 – Thu phí | [hoat-dong-uc017-thu-phi.puml](hoat-dong-uc017-thu-phi.puml) | [hoat-dong-uc017-thu-phi.png](hoat-dong-uc017-thu-phi.png) | TV1 Khánh |
| Hoạt động UC024 – Thống kê theo khoản thu | [hoat-dong-uc024-thong-ke-khoan-thu.puml](hoat-dong-uc024-thong-ke-khoan-thu.puml) | [hoat-dong-uc024-thong-ke-khoan-thu.png](hoat-dong-uc024-thong-ke-khoan-thu.png) | TV5 Huy |
| Tuần tự UC009 – Đổi chủ hộ | [tuan-tu-uc009-doi-chu-ho.puml](tuan-tu-uc009-doi-chu-ho.puml) | [tuan-tu-uc009-doi-chu-ho.png](tuan-tu-uc009-doi-chu-ho.png) | TV1 Khánh |
| Tuần tự UC017 – Thu phí | [tuan-tu-uc017-thu-phi.puml](tuan-tu-uc017-thu-phi.puml) | [tuan-tu-uc017-thu-phi.png](tuan-tu-uc017-thu-phi.png) | TV1 Khánh |
| Tuần tự UC023 – Xuất báo cáo thu | [tuan-tu-uc023-xuat-bao-cao.puml](tuan-tu-uc023-xuat-bao-cao.puml) | [tuan-tu-uc023-xuat-bao-cao.png](tuan-tu-uc023-xuat-bao-cao.png) | TV5 Huy |
| Sơ đồ triển khai | [so-do-trien-khai.puml](so-do-trien-khai.puml) | [so-do-trien-khai.png](so-do-trien-khai.png) | TV1 Khánh |

**Xuất ảnh.** Tải `plantuml.jar` từ
[trang phát hành PlantUML](https://github.com/plantuml/plantuml/releases) về
một thư mục ngoài repo (không commit), rồi ở thư mục gốc repo chạy:

```bash
java -jar <đường-dẫn>/plantuml.jar -charset UTF-8 -nometadata -tpng docs/design/so-do/*.puml
```

Ảnh `.png` ra cạnh tệp nguồn, cùng tên; commit cả ảnh để chèn báo cáo. Các
sơ đồ dùng `!pragma layout smetana` nên không cần cài Graphviz. Lược đồ DBML
xem trực tiếp bằng cách dán `luoc-do-csdl.dbml` vào
[dbdiagram.io](https://dbdiagram.io); ảnh lấy từ `luoc-do-csdl.puml` (cùng
nội dung, ký pháp IE). Sửa `schema.sql` thì sửa cả hai tệp lược đồ.

## 2. Use case (mã chung)

![Use case tổng quan](use-case-tong-quan.png)

**Tác nhân.** "Người dùng" là tác nhân trừu tượng; "Quản trị viên" và "Thủ
quỹ" kế thừa nó. UC ghi "Người dùng" là chức năng chung cả hai vai trò dùng;
UC ghi "Quản trị viên" chỉ Quản trị viên dùng (Quản trị viên dùng được mọi
chức năng, AC-061). Cư dân, công an phường không dùng phần mềm nên không phải
tác nhân (giả định 2 trong tệp 11).

**Tiền điều kiện chung.** Mọi UC trừ UC001 có tiền điều kiện "Người dùng đã
đăng nhập"; sơ đồ không vẽ `<<include>>` Đăng nhập.

Mỗi UC ứng một user story v1.0, riêng UC017 Thu phí gồm US-011 và US-012
(chọn hình thức thanh toán, lưu người thu là một bước của lần thu, không
phải UC riêng). US-024, US-025 thuộc v2.0, không vẽ.

| Mã UC | Tên | Tác nhân | US nguồn | Nhóm |
|---|---|---|---|---|
| UC001 | Đăng nhập | Người dùng | US-021 | Tài khoản |
| UC002 | Tạo tài khoản | Quản trị viên | US-020 | Tài khoản |
| UC003 | Phân quyền tài khoản | Quản trị viên | US-022 | Tài khoản |
| UC004 | Cập nhật tài khoản cá nhân | Người dùng | US-023 | Tài khoản |
| UC005 | Thêm hộ gia đình | Quản trị viên | US-001 | Cư trú |
| UC006 | Khai báo nhân khẩu | Quản trị viên | US-002 | Cư trú |
| UC007 | Ghi nhận tạm trú, tạm vắng | Quản trị viên | US-003 | Cư trú |
| UC008 | Xuất danh sách tạm vắng | Quản trị viên | US-004 | Cư trú |
| UC009 | Đổi chủ hộ | Quản trị viên | US-026 | Cư trú |
| UC010 | Xem lịch sử biến động nhân khẩu | Quản trị viên | US-027 | Cư trú |
| UC011 | Cập nhật đơn giá phí | Quản trị viên | US-005 | Khoản thu |
| UC012 | Tạo khoản thu tự nguyện | Quản trị viên | US-006 | Khoản thu |
| UC013 | Sửa khoản phải nộp | Người dùng | US-008 | Khoản thu |
| UC014 | Chốt công nợ | Người dùng | US-009 | Khoản thu |
| UC015 | In thông báo phí | Quản trị viên | US-015 | Khoản thu |
| UC016 | Tra cứu phí | Người dùng | US-010 | Thu phí |
| UC017 | Thu phí | Người dùng | US-011, US-012 | Thu phí |
| UC018 | Ghi nhận đóng góp tự nguyện | Người dùng | US-007 | Thu phí |
| UC019 | In biên lai | Người dùng | US-013 | Thu phí |
| UC020 | Hủy phiếu thu | Người dùng | US-014 | Thu phí |
| UC021 | Xem tổng thu tháng | Người dùng | US-016 | Thống kê |
| UC022 | Lọc hộ nợ đọng | Người dùng | US-017 | Thống kê |
| UC023 | Xuất báo cáo thu | Người dùng | US-018 | Thống kê |
| UC024 | Thống kê theo khoản thu | Người dùng | US-019 | Thống kê |

## 3. ERD khái niệm (tên thực thể chung)

![ERD khái niệm](erd-khai-niem.png)

Sơ đồ chỉ vẽ thuộc tính khóa, thuộc tính chính và mọi thuộc tính của quan
hệ; bảng dưới liệt kê đủ. Không vẽ giá trị tính được (tổng tiền phiếu thu,
công nợ, số tháng nợ, "đang tạm trú/tạm vắng" tính theo ngày).

| Thực thể | Thuộc tính (khóa in đậm) | Bảng |
|---|---|---|
| TÀI KHOẢN | **Tên đăng nhập**, Mật khẩu (đã băm), Họ tên, Vai trò, Hoạt động, Số điện thoại, Email, Ngày tạo | `tai_khoan` |
| HỘ GIA ĐÌNH | **Mã hộ**, Mã căn hộ, Loại căn hộ, Tầng, Diện tích, Số điện thoại, Ngày chuyển đến, Trạng thái | `ho_gia_dinh` |
| NHÂN KHẨU | **Mã nhân khẩu**, Họ tên, Ngày sinh, Giới tính, Số CCCD, Ngày cấp, Nơi cấp, Lý lịch bổ sung (bí danh, nơi sinh, quê quán, dân tộc, tôn giáo, nghề nghiệp, nơi làm việc), Loại cư trú, Nơi thường trú, Trạng thái, Ghi chú | `nhan_khau` |
| ĐỢT TẠM TRÚ, TẠM VẮNG | **Mã đợt**, Loại, Số giấy, Từ ngày, Đến ngày, Lý do, Nơi đến | `tam_tru_tam_vang` |
| BIẾN ĐỘNG NHÂN KHẨU | **Mã biến động**, Loại, Ngày, Ghi chú, Thời điểm ghi | `bien_dong_nhan_khau` |
| KHOẢN THU | **Mã khoản**, Tên, Loại, Cách tính, Đơn giá, Từ ngày, Đến ngày, Trạng thái, Ghi chú | `khoan_phi` |
| ĐỢT THU | **Tháng** | `dot_thu` |
| KHOẢN PHẢI NỘP | **Mã khoản phải nộp**, Số lượng lúc chốt (số xe, v2.0), Diện tích lúc chốt, Đơn giá lúc chốt, Số tiền gốc, Số tiền | `phai_nop` |
| PHƯƠNG TIỆN (v2.0) | **Mã phương tiện**, Loại (xe máy, ô tô), Biển số, Ngày bắt đầu, Ngày ngừng | `phuong_tien` |
| PHIẾU THU | **Số biên lai** (Năm, Số), Hình thức, Thời điểm, Số lần in, Ghi chú | `phieu_thu` |
| NHẬT KÝ THAO TÁC | **Mã nhật ký**, Thời điểm, Thao tác, Đối tượng, Nội dung | `nhat_ky` |

| Quan hệ | Giữa | Bản số | Thuộc tính của quan hệ | Cột trong `schema.sql` |
|---|---|---|---|---|
| Thuộc | NHÂN KHẨU – HỘ GIA ĐÌNH | N : 1 | Quan hệ với chủ hộ | `nhan_khau.ho_id`, `.quan_he` |
| Là chủ hộ | NHÂN KHẨU – HỘ GIA ĐÌNH | 1 : 1 | – | `nhan_khau.chu_ho_cua` (cột sinh, UNIQUE: mỗi hộ tối đa một chủ hộ) |
| Đăng ký | NHÂN KHẨU – ĐỢT TẠM TRÚ, TẠM VẮNG | 1 : N | – | `tam_tru_tam_vang.nhan_khau_id` |
| Xảy ra với | NHÂN KHẨU – BIẾN ĐỘNG NHÂN KHẨU | 1 : N | – | `bien_dong_nhan_khau.nhan_khau_id` |
| Xảy ra ở | HỘ GIA ĐÌNH – BIẾN ĐỘNG NHÂN KHẨU | 1 : N | – | `bien_dong_nhan_khau.ho_id` |
| Ghi | TÀI KHOẢN – BIẾN ĐỘNG NHÂN KHẨU | 1 : N | – | `bien_dong_nhan_khau.nguoi_ghi` |
| Chốt | TÀI KHOẢN – ĐỢT THU | 1 : N | Ngày chốt | `dot_thu.nguoi_chot`, `.ngay_chot` |
| Gồm | ĐỢT THU – KHOẢN PHẢI NỘP | 1 : N | – | `phai_nop.dot_thu_id` |
| Phải nộp | HỘ GIA ĐÌNH – KHOẢN PHẢI NỘP | 1 : N | – | `phai_nop.ho_id` |
| Áp dụng | KHOẢN THU – KHOẢN PHẢI NỘP | 1 : N | – | `phai_nop.khoan_phi_id` |
| Sửa | TÀI KHOẢN – KHOẢN PHẢI NỘP | 1 : N | Ngày sửa, Lý do sửa | `phai_nop.nguoi_sua`, `.ngay_sua`, `.ghi_chu` |
| Nộp | HỘ GIA ĐÌNH – PHIẾU THU | 1 : N | Người nộp | `phieu_thu.ho_id`, `.nguoi_nop` |
| Lập | TÀI KHOẢN – PHIẾU THU | 1 : N | – | `phieu_thu.nguoi_thu` |
| Hủy | TÀI KHOẢN – PHIẾU THU | 1 : N | Thời điểm hủy, Lý do hủy | `phieu_thu.nguoi_huy`, `.thoi_diem_huy`, `.ly_do_huy` |
| Thu | PHIẾU THU – KHOẢN PHẢI NỘP | M : N | Số tiền thu | `phieu_thu_chi_tiet` (có `phai_nop_id`) |
| Đóng góp | PHIẾU THU – KHOẢN THU | M : N | Số tiền đóng | `phieu_thu_chi_tiet` (`phai_nop_id` trống) |
| Thực hiện | TÀI KHOẢN – NHẬT KÝ THAO TÁC | 1 : N | – | `nhat_ky.tai_khoan_id` |
| Gửi xe (v2.0) | HỘ GIA ĐÌNH – PHƯƠNG TIỆN | 1 : N | – | `phuong_tien.ho_id` |

Cách tính của KHOẢN THU (`khoan_phi.cach_tinh`): `THEO_DIEN_TICH`,
`CO_DINH_THEO_HO`, `KHONG_CO_DINH`; v2.0 thêm `THEO_XE_MAY`, `THEO_O_TO`
(phí gửi xe, US-024) và `THU_HO` (tiền điện, nước, internet, US-025).

Chỉ có ở mức cài đặt, không có trong ERD khái niệm: bảng `bo_dem_bien_lai`
(bộ đếm số biên lai), cột `phieu_thu.tong_tien` (giá trị tính được), cột
`phieu_thu_chi_tiet.con_hieu_luc` và các cột sinh `ma_dang_o`, `chu_ho_cua`,
`cccd_dang_o`, `phai_nop_da_thu`, `bien_so_dang_gui` (phục vụ ràng buộc
duy nhất).

## 4. DFD

![DFD mức ngữ cảnh](dfd-ngu-canh.png)

![DFD mức 1](dfd-muc-1.png)

| Tiến trình | UC tương ứng | Kho đọc, ghi |
|---|---|---|
| 1.0 Quản lý tài khoản | UC001 – UC004 | D1, D10 |
| 2.0 Quản lý cư trú | UC005 – UC010 | D2 – D5, ghi D10 |
| 3.0 Quản lý khoản thu | UC011, UC012 | D6, ghi D10 |
| 4.0 Lập công nợ (tự tính diện tích × đơn giá) | UC013 – UC015 | đọc D2, D6, D9; D7, D8; ghi D10 |
| 5.0 Thu phí | UC016 – UC020 | đọc D2, D3, D6, D8; D9; ghi D10 |
| 6.0 Lập báo cáo thống kê | UC021 – UC024 | đọc D2, D3, D6 – D9 |

Mọi luồng giữa tiến trình và kho đều có tên. Đọc và ghi khác nội dung thì vẽ
hai mũi tên một chiều (vd 5.0 → D9 "Phiếu thu mới, phiếu hủy", D9 → 5.0
"Phiếu đã thu"); giống nhau thì một mũi tên hai đầu với một tên.

| Kho | Thực thể / quan hệ ERD |
|---|---|
| D1 | TÀI KHOẢN |
| D2 | HỘ GIA ĐÌNH |
| D3 | NHÂN KHẨU (gồm quan hệ Thuộc, Là chủ hộ) |
| D4 | ĐỢT TẠM TRÚ, TẠM VẮNG |
| D5 | BIẾN ĐỘNG NHÂN KHẨU |
| D6 | KHOẢN THU |
| D7 | ĐỢT THU |
| D8 | KHOẢN PHẢI NỘP |
| D9 | PHIẾU THU (gồm quan hệ Thu, Đóng góp) |
| D10 | NHẬT KÝ THAO TÁC |

## 5. Lược đồ CSDL và biểu đồ lớp

![Lược đồ CSDL](luoc-do-csdl.png)

![Biểu đồ lớp tầng model](bieu-do-lop-model.png)

Lược đồ CSDL, ERD và biểu đồ lớp gồm phần v2.0: bảng `phuong_tien`, cột
`phai_nop.so_luong`, các cách tính `THEO_XE_MAY`, `THEO_O_TO`, `THU_HO`;
lớp `PhuongTien`, `LoaiPhuongTien`.

Biểu đồ lớp vẽ theo mã nguồn trong `src/main/java/com/bluemoon/model`: mọi
lớp trên hình đều có trong mã, thuộc tính và kiểu là thành phần của record;
quan hệ theo khóa ngoại trong `schema.sql`. Chỉ vẽ các lớp nghiệp vụ chính,
không vẽ lớp yêu cầu (`YeuCau...`), kết quả, thống kê, in và báo cáo. Dòng
của phiếu thu là `DongPhieuThu` (bảng `phieu_thu_chi_tiet`); cách tính là
`CachTinhPhi`, hình thức là `HinhThucThanhToan`.

## 6. Sơ đồ triển khai

![Sơ đồ triển khai](so-do-trien-khai.png)

Vẽ hai cách đặt máy, chỉ gồm phần có thật theo [setup.md](../../setup.md),
[backup-restore.md](../../backup-restore.md) và `config/db.properties.example`:

| Cách | Mô tả |
|---|---|
| 1. MySQL cùng máy | Ứng dụng JavaFX chạy trên JDK 21, đọc `config/db.properties` (`localhost:3306`), kết nối MySQL Server 8.0 trên cùng máy qua MySQL Connector/J (JDBC, TCP 3306) |
| 2. Nhiều máy, một máy chủ | Mỗi máy trạm chạy ứng dụng, `url` trỏ tới máy chủ MySQL trong mạng nội bộ cổng 3306 (TS-003, AC-071) |

- **Sao lưu (TS-001)** chạy trên máy có MySQL: thư mục Startup gọi
  `start-backup.vbs` → `scripts/backup-mysql.ps1` → `mysqldump.exe`, ghi vào
  `C:\BlueMoonBackups`, giữ 7 bản. Chỉ chạy khi người dùng Windows đăng
  nhập; Windows Task Scheduler **chưa cấu hình** (backup-restore.md mục 3),
  nên sơ đồ không vẽ.
- **Máy in** nối với máy chạy ứng dụng, in qua hộp thoại in của Windows;
  mới thử với Microsoft Print to PDF (srs.md mục 6.4).
- Cách 2 cần cấp user MySQL của ứng dụng cho các máy trạm; setup.md hiện
  chỉ hướng dẫn `'bluemoon'@'localhost'`.

## 7. Sơ đồ thành viên bổ sung

| Thành viên | Sơ đồ |
|---|---|
| TV2 Dũng | Review ERD khái niệm và lược đồ CSDL. Biểu đồ UC nhóm Cư trú (UC005 – UC010), máy trạng thái Nhân khẩu, đặc tả, biểu đồ hoạt động và biểu đồ tuần tự "Đổi chủ hộ" (UC009): TV1 Khánh, đặc tả [dac-ta-uc009-doi-chu-ho.md](dac-ta-uc009-doi-chu-ho.md) |
| TV3 Hùng | Biểu đồ UC nhóm Khoản thu (UC011 – UC015), máy trạng thái Khoản phải nộp, đặc tả và biểu đồ hoạt động "Chốt công nợ đầu tháng" (UC014): TV1 Khánh, đặc tả [dac-ta-uc014-chot-cong-no.md](dac-ta-uc014-chot-cong-no.md) |
| TV4 Đạt | Biểu đồ UC nhóm Thu phí (UC016 – UC020), máy trạng thái Phiếu thu, đặc tả, biểu đồ hoạt động và biểu đồ tuần tự "Thu phí" (UC017): TV1 Khánh, đặc tả [dac-ta-uc017-thu-phi.md](dac-ta-uc017-thu-phi.md) |
| TV5 Huy | Biểu đồ UC nhóm Thống kê (UC021 – UC024); đặc tả và biểu đồ hoạt động "Thống kê khoản thu" (UC024); biểu đồ tuần tự Xuất báo cáo (UC023). Đặc tả UC024: [dac-ta-uc024-thong-ke-khoan-thu.md](dac-ta-uc024-thong-ke-khoan-thu.md) |

Ghi chú:

- Dùng đúng mã UC (mục 2) và tên thực thể, quan hệ (mục 3) ở trên; sự kiện
  trong máy trạng thái ghi mã UC sinh ra nó.
- Đặt tệp trong thư mục này (`docs/design/so-do/`), tệp nguồn và ảnh `.png`
  cùng tên; thêm một dòng vào bảng ở mục 1.
- Biểu đồ tuần tự đi đúng tầng View → Controller → Service → DAO theo
  [kien-truc.md](../kien-truc.md).

## Giả định

### Đã chốt ở họp 22/11

Theo [biên bản Sprint Review 1](../../meeting-notes/2026-11-22-sprint-review-1.md),
mục 4, và giả định 51.

- **(a) Quyền của Thủ quỹ.** UC013, UC014, UC021, UC023 nối với "Người
  dùng" (cả hai vai trò); UC011 chỉ Quản trị viên. Từ 24/12/2026 thêm
  UC022, UC024 (giả định 51).
- **(b) UC011** đổi tên thành "Cập nhật đơn giá phí" (AC-016). Việc tính
  diện tích × đơn giá là bước tự động khi chốt công nợ (UC014), nằm trong
  tiến trình 4.0 của DFD.

### Giả định khác

1. **US-021 "Là Ban quản trị"** nhưng Thủ quỹ cũng phải đăng nhập, nên UC001
   nối với "Người dùng".
2. **Câu chuyện kỹ thuật không thành UC** (TS-001 sao lưu, TS-002 nhật ký,
   TS-003 nền tảng, TS-004 giao diện) vì không phải user story. Riêng phần
   xem nhật ký của TS-002 (AC-069) có trong DFD (tiến trình 1.0, kho D10) để
   kho nhật ký có tiến trình đọc.
3. **Quản trị viên trong DFD.** Luồng của các chức năng dùng chung chỉ vẽ ở
   Thủ quỹ cho dễ đọc; Quản trị viên cũng gửi, nhận được các luồng đó
   (AC-061). Luồng đăng nhập vẽ cho cả hai.
4. **Khoản phải nộp là thực thể** (thực thể kết hợp) chứ không phải quan hệ ba
   ngôi Hộ – Khoản thu – Đợt thu, vì nó còn tham gia quan hệ Thu và Sửa.
5. **Thu và Đóng góp là hai quan hệ** dù cùng lưu ở `phieu_thu_chi_tiet`: Thu
   nối với khoản phải nộp, Đóng góp nối thẳng với khoản thu tự nguyện (giả
   định 16 trong tệp 11: khoản tự nguyện không tạo công nợ).
6. **Biến động nối cả hộ và nhân khẩu**, vì nhân khẩu có thể chuyển hộ (giả
   định 6) mà lịch sử vẫn xem theo hộ cũ (AC-079).
7. **Là chủ hộ tách khỏi Thuộc.** "Thuộc" (N : 1, thuộc tính "Quan hệ với
   chủ hộ") cho biết nhân khẩu ở hộ nào; "Là chủ hộ" (1 : 1) theo cột
   `chu_ho_cua` UNIQUE trong `schema.sql`. Mỗi hộ có **đúng** một chủ hộ
   (AC-007) do ứng dụng bảo đảm khi thêm hộ cùng chủ hộ trong một giao dịch;
   CSDL chỉ chặn được "tối đa một".
8. **Khóa tự sinh** cho Mã hộ, Mã nhân khẩu, Mã đợt, Mã khoản, Mã biến động,
   Mã nhật ký, Mã khoản phải nộp: nghiệp vụ không có khóa tự nhiên (mã căn
   hộ dùng lại khi hộ cũ chuyển đi, số CCCD có thể trống).
9. **Email tài khoản** có trong `schema.sql` nhưng không story hay giả định
   nào nhắc tới; vẫn ghi trong bảng thuộc tính.
10. **Lớp model** lấy theo mã nguồn (gói `com.bluemoon.model`). Giới tính,
    quan hệ với chủ hộ (`NhanKhau`) và loại tạm trú, tạm vắng
    (`TamTruTamVang`) giữ dạng chuỗi như cột trong `schema.sql`; `QuanHe` là
    kiểu liệt kê dùng khi đọc và kiểm giá trị quan hệ. `TaiKhoan` có
    `soDienThoai`; cột `email`, `ngay_tao` chỉ có trong `schema.sql`.
11. **Chuyển đi thuộc UC nào.** Bảng mã UC không có UC riêng cho việc đánh
    dấu chuyển đi. Máy trạng thái Nhân khẩu ghi: một nhân khẩu chuyển đi là
    một phần của UC006 (US-002, giả định 7); cả hộ chuyển đi là một phần của
    UC005 (US-001, giả định 6, 21); chủ hộ cũ rời hộ khi đổi chủ hộ thuộc
    UC009 (giả định 26).
12. **Trạng thái cư trú tính theo ngày.** Thường trú, tạm vắng, tạm trú còn
    hạn, quá hạn không phải cột trong `schema.sql` mà suy ra từ loại cư trú
    và đợt có chứa ngày hôm nay (giả định 12, 13). Sự kiện "đến ngày bắt
    đầu", "qua ngày kết thúc" là sự kiện thời gian; sơ đồ ghi UC tạo ra đợt
    đó.
13. **Khoản phải nộp 0 đ sửa lại được.** Khoản đã sửa về 0 đ chưa có thanh
    toán nên UC013 sửa lại thành số lớn hơn 0 được (AC-025); khi đó khoản
    trở lại "Chưa đóng".
14. **Phiếu thu lập ở UC017 hoặc UC018.** Một phiếu có thể gồm khoản phải
    nộp và đóng góp tự nguyện trên cùng màn hình (AC-024, bảng
    `phieu_thu_chi_tiet`), nên máy trạng thái Phiếu thu ghi cả hai UC cho
    sự kiện lập phiếu.
15. **Đổi chủ hộ (UC009)** đặt ở màn Nhân khẩu, vì `ManHinh` chưa có màn
    riêng cho US-026. Quan hệ của các thành viên khác giữ nguyên khi đổi chủ
    hộ; cần thì Quản trị viên sửa từng nhân khẩu. Chủ hộ cũ rời hộ vẫn chỉ
    ghi một dòng nhật ký `DOI_CHU_HO`, nội dung ghi rõ việc rời hộ; lịch sử
    biến động ghi cả "Đổi chủ hộ" và "Chuyển đi" (giả định 26).
16. **Chốt lại không có khoản mới (UC014)** thì không ghi nhật ký, cùng
    cách `nhat-ky-thao-tac.md` xử lý thao tác không đổi dữ liệu.
17. **Hộ chưa có diện tích (AC-029).** `schema.sql` bắt buộc diện tích lớn
    hơn 0 (`chk_ho_dien_tich`), nên nhánh 7a của UC014 chỉ là kiểm tra phòng
    thủ.
18. **Tên lớp Thu phí (UC017).** `ThuPhiController`, `ThuPhiService`,
    `PhieuThuDao`/`PhieuThuDaoJdbc`, `thu-phi.fxml` chưa có trong mã nguồn;
    đặt theo quy ước ở `kien-truc.md` mục 3, có thể đổi khi cài.
