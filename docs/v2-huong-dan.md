# Làm v2.0 trên nhánh `v2`

**Đã xong, phát hành v2.0.0 ngày 21/12/2026.** Tệp này giữ lại cách chia
việc lúc phát triển, **không cần làm theo nữa**; nâng cấp CSDL xem
[setup.md mục 7](setup.md#7-nâng-cấp-csdl).

Hạn: **17/12**. Yêu cầu: AC-101 – AC-119 trong
[07-user-stories.md](requirements/07-user-stories.md), giả định 62–73 trong
[11-chot-va-gia-dinh.md](requirements/11-chot-va-gia-dinh.md), thiết kế ở
[thiet-ke-v2.md](design/thiet-ke-v2.md).

## 1. Khung đã có

- `schema.sql` (cài mới), `migration_v2.sql` (nâng cấp), 5 khoản thu mới và
  vài xe mẫu trong `seed.sql`.
- Model: `PhuongTien`, `LoaiPhuongTien`, `LoaiDichVuThuHo`, `DongTepThuHo`,
  `KhoanThuHo`, `KetQuaNhapThuHo`; thêm giá trị cho `CachTinhPhi`, `ThaoTac`.
- `PhuongTienDao`, `PhuongTienService`, `PhuongTienController` và CRUD
  phương tiện AC-101–105 (#205); tính phí gửi xe, nhật ký AC-106–109 (#207).
- `ThuHoDao`, `ThuHoDaoJdbc`, `ThuHoService`, `NhapThuHoController` và
  `DocCsvThuHo` cho màn "Nhập tiền điện, nước, internet" (#209); tách tiền thu hộ khỏi thống kê, báo cáo
  (#206).
- Menu "Phương tiện", "Nhập tiền điện, nước, internet" chỉ dành cho Quản trị viên.
- Tệp mẫu: [thu-ho-mau.csv](../src/test/resources/thu-ho/thu-ho-mau.csv) và
  [thu-ho-dong-sai.csv](../src/test/resources/thu-ho/thu-ho-dong-sai.csv).
  Kỳ 12/2026 phải chốt công nợ trước khi nhập. Tệp sai: dòng 2 đúng; dòng 3
  căn hộ không có; 4 dịch vụ lạ; 5 kỳ sai dạng; 6 kỳ chưa chốt; 7, 8 số
  tiền sai; 9 trùng dòng 2.

## 2. Ai làm gì, sửa tệp nào

Chỉ sửa tệp trong phần của mình; tệp mới thì đặt như cột "tạo mới".

| Người | AC | Sửa | Tạo mới |
|---|---|---|---|
| TV2 Dũng | US-024: AC-101 – AC-105 | `PhuongTienDaoJdbc` (trừ `danhSachTinhPhi`), `phuong-tien.fxml` | `PhuongTienService`, `PhuongTienController`, test |
| TV2 Dũng | US-025: AC-114, AC-117 – AC-119 | `ThongKeDaoJdbc`, `ThongKeKhoanThuDaoJdbc`, `ThongKeKhoanThuService`, `BaoCaoThuDaoJdbc` và phần xuất Excel, `NoDongDaoJdbc`, màn Hộ nợ đọng | model cho mục "Thu hộ" |
| TV3 Hùng | US-024: AC-106 – AC-109 | `ChotCongNoService`, `PhaiNop`, `PhaiNopDaoJdbc`, biên lai, thông báo phí, `KhoanPhiService`, `DanhMucKhoanThuController`, `PhuongTienDaoJdbc.danhSachTinhPhi` | test |
| TV4 Đạt | US-025: AC-110 – AC-113, AC-115, AC-116 | `ThuHoDaoJdbc`, `nhap-thu-ho.fxml` | đọc CSV, `ThuHoService`, `NhapThuHoController`, test |

Chỗ cần phối hợp:

- **AC-109 (nhật ký xe)** nằm trong hàm ghi của `PhuongTienDaoJdbc`: Dũng
  gộp phần AC-101 – AC-105 vào `v2` trước, Hùng thêm nhật ký sau (đã có
  trường `nhatKyDao`).
- **Hộ chuyển đi thì ngừng xe** (giả định 67) không thuộc AC nào trong bảng;
  đề xuất Dũng làm trong `HoGiaDinhDaoJdbc`.
- **AC-115** dùng màn sửa số tiền ở Chốt công nợ sẵn có: Đạt kiểm và viết
  test, cần sửa `PhaiNopDaoJdbc` thì báo Hùng.
- **AC-116:** menu đã ẩn với Thủ quỹ; `ThuHoService` vẫn phải gọi
  `PhanQuyen.yeuCau(ManHinh.NHAP_THU_HO)`, tương tự với `PHUONG_TIEN`.
- Tệp chung (`schema.sql`, `migration_v2.sql`, `ManHinh`, `CachTinhPhi`,
  `ThaoTac`): cần sửa thì mở PR nhỏ riêng và báo nhóm.

Cả hai story đã gộp vào `v2` rồi vào `main` (#210).

## 3. Nhánh và PR

```powershell
git fetch origin
```
```powershell
git switch -c feature/US-024-ten-viec origin/v2
```

Mở PR nháp sớm, **base là `v2`**, không phải `main`:

```powershell
git push -u origin HEAD
```
```powershell
gh pr create --draft --base v2
```

CI (`build`, `build-mysql`) chạy cho PR vào `v2`. Khi `v2` có thay đổi mới,
`git fetch` rồi `git merge origin/v2` vào nhánh của mình; không force-push.

## 4. CSDL trên máy mình

Dùng **CSDL riêng `bluemoon_v2`**: ứng dụng v1.0 không đọc được CSDL đã có
khoản thu v2.0. Lệnh chạy ở thư mục gốc repo, bằng root (PowerShell):

```powershell
$mysql = '"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"'
```
```powershell
cmd /c "$mysql -u root -p -e ""CREATE DATABASE bluemoon_v2 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; GRANT SELECT, INSERT, UPDATE ON bluemoon_v2.* TO 'bluemoon'@'localhost';"""
```

Cài mới (khuyên dùng):

```powershell
cmd /c "$mysql -u root -p --default-character-set=utf8mb4 bluemoon_v2 < database\schema.sql"
```
```powershell
cmd /c "$mysql -u root -p --default-character-set=utf8mb4 bluemoon_v2 < database\seed.sql"
```

Nếu muốn giữ dữ liệu v1.0 đang có: chép dữ liệu sang `bluemoon_v2` (sao lưu
rồi phục hồi), chạy **một lần** `database\migration_v2.sql` như lệnh trên,
rồi mới chạy `seed.sql` nếu cần xe mẫu (migration phải chạy trước seed).

Sau đó sửa `url` trong `config/db.properties` từ `bluemoon` thành
`bluemoon_v2`. Test tích hợp vẫn dùng `bluemoon_test`
([setup.md](setup.md), mục 4).
