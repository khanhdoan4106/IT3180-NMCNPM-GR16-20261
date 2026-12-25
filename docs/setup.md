# Cài đặt và chạy

## 1. Cài phần mềm

| Phần mềm | Ghi chú |
|---|---|
| IntelliJ IDEA (Community hoặc Ultimate) | Có sẵn Maven, không cần cài Maven riêng |
| JDK 21 (Eclipse Temurin) | IntelliJ: File → Project Structure → SDK → Download JDK → 21, Temurin |
| MySQL 8.0 + MySQL Workbench | MySQL Installer cho Windows, chọn Custom |
| Git | |
| Scene Builder (tùy chọn) | Sửa file `.fxml` bằng giao diện kéo thả |

## 2. Lấy mã nguồn

```bash
git clone https://github.com/khanhdoan4106/IT3180-NMCNPM-GR16-20261.git
```

IntelliJ → Open → chọn thư mục repo → Trust Project, chờ tải thư viện Maven.
Đặt tên và email Git: [workflow.md](workflow.md), mục 1.

## 3. Dựng cơ sở dữ liệu và cấu hình kết nối

1. Tạo CSDL rồi nạp `database/schema.sql`, sau đó `database/seed.sql`,
   bằng tài khoản root. Hai tệp **không tự chọn CSDL**, nên phải chọn
   trước. Cách dùng MySQL Workbench: mở một cửa sổ truy vấn, chạy
   ```sql
   CREATE DATABASE IF NOT EXISTS bluemoon
       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
   Trong khung SCHEMAS bấm làm mới, nhấp đúp `bluemoon` (tên in đậm là đang
   chọn), rồi mở từng tệp và chạy (biểu tượng tia sét). Hoặc dùng dòng lệnh
   tại thư mục gốc repo (PowerShell; `cmd /c` để tiếng Việt không bị đổi
   mã khi đưa tệp vào `mysql`):
   ```powershell
   $mysql = '"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"'
   cmd /c "$mysql -u root -p --default-character-set=utf8mb4 bluemoon < database\schema.sql"
   cmd /c "$mysql -u root -p --default-character-set=utf8mb4 bluemoon < database\seed.sql"
   ```
2. Tạo user cho ứng dụng, mỗi người tự đặt mật khẩu. User này chỉ được đọc,
   thêm và sửa dữ liệu; tạo bảng là việc của root:
   ```sql
   CREATE USER 'bluemoon'@'localhost' IDENTIFIED BY 'mat_khau_cua_ban';
   GRANT SELECT, INSERT, UPDATE ON bluemoon.* TO 'bluemoon'@'localhost';
   ```
3. Sao chép `config/db.properties.example` thành `config/db.properties`,
   điền `user` và `password`. File này nằm trong `.gitignore`, **không
   commit**; không viết mật khẩu vào mã nguồn.
   Không bắt buộc: muốn thông báo phí ghi nơi nộp, số tài khoản, điện thoại
   thì sao chép `config/thong-tin-thu-phi.properties.example` thành
   `config/thong-tin-thu-phi.properties`, thay chữ trong `<...>` bằng thông tin
   thật và lưu bằng mã UTF-8. Thiếu tệp, để trống hoặc giữ nguyên `<...>` ở
   dòng nào thì dòng đó không in. Sửa tệp xong in lại là có, không cần mở lại
   ứng dụng.
4. Chạy ứng dụng: mở lớp `com.bluemoon.Launcher` → Run, hoặc Maven →
   Plugins → javafx → `javafx:run` (dòng lệnh: `mvn javafx:run`). Thư mục
   chạy là thư mục gốc repo để ứng dụng tìm thấy `config/db.properties`.
   Không kết nối được CSDL thì ứng dụng báo lỗi rồi thoát; nguyên nhân và
   cách sửa ở mục "Chi tiết kỹ thuật" trong hộp báo.
   Kết nối được thì hiện màn đăng nhập: dùng tài khoản mẫu `admin` /
   `Admin@123` trong `seed.sql` (Quản trị viên).

## 4. Chạy test

IntelliJ → Maven → bluemoon → Lifecycle → `verify`. Kết quả mong đợi:
`BUILD SUCCESS`. Dòng lệnh (cần Maven 3.9+ trong PATH): `mvn clean verify`.
`mvn verify` gồm cả kiểm tra quy ước mã bằng Checkstyle.

Kiểm thử tích hợp với MySQL thật (lớp `*IT`): tạo một CSDL **riêng có chữ
`test` trong tên**, vì test được phép xóa và tạo lại bảng của CSDL đó.

```sql
CREATE DATABASE bluemoon_test CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
GRANT SELECT, INSERT, UPDATE ON bluemoon_test.* TO 'bluemoon'@'localhost';
```

Đặt biến môi trường rồi chạy `mvn verify -Pmysql` (PowerShell):

```powershell
$env:BLUEMOON_DB_URL = "jdbc:mysql://localhost:3306/bluemoon_test?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8"
$env:BLUEMOON_DB_USER = "bluemoon"
$env:BLUEMOON_DB_PASSWORD = "mat_khau_cua_ban"
# User được tạo bảng (thường là root): test xóa và tạo lại bảng
$env:BLUEMOON_DB_ADMIN_USER = "root"
$env:BLUEMOON_DB_ADMIN_PASSWORD = "mat_khau_root"
mvn verify -Pmysql
```

Trước mỗi test, bảng của `bluemoon_test` được xóa và tạo lại theo
`database/schema.sql` bằng user quản trị; test đọc, ghi bằng user ứng
dụng như khi chạy thật.

User ứng dụng trên máy chỉ nên có đúng `SELECT, INSERT, UPDATE` như trên CI.
Nếu trước đây đã cấp rộng hơn (vd `ALL PRIVILEGES` hoặc thêm `DELETE`) thì
code lỡ dùng quyền đó vẫn xanh trên máy nhưng đỏ trên CI. Kiểm bằng
`SHOW GRANTS FOR 'bluemoon'@'localhost';`, thấy thừa thì thu hồi bằng root
(vd `REVOKE DELETE ON bluemoon_test.* FROM 'bluemoon'@'localhost';`).

`mvn verify` không có `-Pmysql` không chạy kiểm thử tích hợp. Trên GitHub,
workflow `CI` có hai job chạy cho mọi Pull Request: `build` (`mvn -B
verify`) và `build-mysql` (MySQL 8.0, `mvn -B verify -Pmysql`).

## 5. Lỗi thường gặp

| Hiện tượng | Cách xử lý |
|---|---|
| Không thể kết nối tới máy chủ dữ liệu, hoặc máy chủ từ chối kết nối | Sai `user`/`password` trong `config/db.properties`, hoặc MySQL chưa chạy. Bật lại MySQL thì chỉ cần thử lại; vừa sửa tệp cấu hình thì tắt và mở lại ứng dụng |
| Ứng dụng trên máy này chưa được cài đặt kết nối | Chưa có `config/db.properties` (mục 3, bước 3) |
| `release version 21 not supported` | Chọn JDK 21 trong Project Structure |
| `'mvn' is not recognized` | Chạy bằng bảng Maven trong IntelliJ |
| `mvn verify` báo lỗi Checkstyle | Dòng quá 80 cột hoặc có tab: [quy ước mã](design/coding-convention.md) |
| `ERROR 1046: No database selected` khi chạy `schema.sql`, `seed.sql` | Chưa chọn CSDL (mục 3, bước 1) |
| `CREATE USER` báo user đã tồn tại | Bỏ qua, chạy tiếp `GRANT` |
| `command denied to user 'bluemoon'@'localhost'` khi chạy `schema.sql` | Đang chạy bằng user ứng dụng; các script trong `database/` chạy bằng root |

## 6. Cài đặt IDE

Để Pull Request chỉ gồm phần mình sửa (không đổi định dạng cả tệp), mọi
người dùng chung tệp [`.editorconfig`](../.editorconfig) ở gốc repo: UTF-8,
xuống dòng LF, thụt 4 dấu cách (YAML, PlantUML, Markdown thụt 2), Java tối
đa 80 cột, bỏ khoảng trắng cuối dòng, có dòng trống cuối tệp.

**IntelliJ IDEA**

1. Settings → Editor → Code Style: đánh dấu **Enable EditorConfig
   support** (thường đã bật sẵn).
2. Settings → Tools → **Actions on Save**: bỏ chọn **Reformat code** và
   **Optimize imports**; nếu muốn giữ Reformat code thì chọn phạm vi
   **Changed lines** (chỉ dòng mình sửa), không chọn Whole file.
3. Tự định dạng khi cần: chọn đoạn mình vừa viết rồi Ctrl+Alt+L, không bấm
   trên cả tệp.

**VS Code**

1. Cài tiện ích **EditorConfig for VS Code** (`EditorConfig.EditorConfig`).
2. Trong Settings (JSON) đặt:

   ```json
   "editor.formatOnSave": true,
   "editor.formatOnSaveMode": "modifications"
   ```

   hoặc tắt hẳn `"editor.formatOnSave": false`. Chế độ `modifications` chỉ
   định dạng phần đã sửa so với Git.

Trước khi commit, xem lại `git diff`: nếu thấy cả tệp đổi (thường do đổi
xuống dòng hoặc thụt lề) thì hoàn tác phần thừa rồi mới commit.

## 7. Nâng cấp CSDL

Chỉ áp dụng cho CSDL đã dựng trước bản ghi tương ứng. CSDL dựng mới từ
`database/schema.sql` đã đủ, không cần chạy. Chạy bằng root, mỗi lệnh một
lần trên từng CSDL.

### Bản sau v0.1.0: quan hệ Bố/Mẹ (US-002, giả định 52)

```sql
USE bluemoon;
ALTER TABLE nhan_khau
    MODIFY quan_he ENUM('CHU_HO', 'VO_CHONG', 'CON', 'BO_ME', 'KHAC')
    NOT NULL;
```

Lệnh giữ nguyên dữ liệu đang có. Bản này không thêm cột mới: `loai_cu_tru`
và `noi_thuong_tru` đã có trong `schema.sql`. Chưa chạy lệnh thì lưu nhân
khẩu có quan hệ Bố/Mẹ sẽ báo lỗi.

### Bản sau v0.1.0: nhật ký thao tác tài khoản (TS-002)

Chạy một lần bằng root: mở `database/migration_ts002_tai_khoan.sql` trong
MySQL Workbench rồi chạy (biểu tượng tia sét), chọn đúng CSDL `bluemoon`.
Tệp thay ràng buộc `chk_nky_thao_tac` của bảng `nhat_ky` để thêm hai mã
`SUA_THONG_TIN_TAI_KHOAN` và `DOI_MAT_KHAU`; dữ liệu nhật ký đang có được
giữ nguyên. Chưa chạy thì đổi mật khẩu hoặc sửa thông tin cá nhân sẽ báo
lỗi CSDL và thao tác bị hủy.

### v0.3.0: không đổi cấu trúc bảng

Sprint 3 dùng các bảng đã có trong `schema.sql` từ v0.2.0 (`dot_thu`,
`phai_nop`, `phieu_thu`, `phieu_thu_chi_tiet`, `bo_dem_bien_lai`,
`bien_dong_nhan_khau`). CSDL đang dùng từ v0.2.0 không cần chạy gì. CSDL
từ v0.1.0 chỉ cần chạy hai mục "Bản sau v0.1.0" ở trên.

### Tuần chốt: nhật ký sửa khoản tự nguyện, sửa tạm trú (US-030, US-031)

Chạy một lần bằng root trên từng CSDL đang dùng. Trong PowerShell, đứng ở
thư mục dự án (đổi `bluemoon` thành tên CSDL cần nâng cấp):

```powershell
Get-Content database/migration_us030_us031_nhat_ky.sql -Raw | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p --default-character-set=utf8mb4 bluemoon
```

Tệp thay ràng buộc `chk_nky_thao_tac` của bảng `nhat_ky` để thêm hai mã
`SUA_KHOAN_TU_NGUYEN` và `SUA_TAM_TRU_TAM_VANG`; dữ liệu nhật ký đang có
được giữ nguyên. Chưa chạy thì sửa, đóng, mở lại khoản tự nguyện hoặc sửa
đợt tạm trú sẽ báo lỗi CSDL và thao tác bị hủy.

### v1.0.0: không đổi cấu trúc bảng

`schema.sql` không đổi so với v0.4.0. CSDL đang dùng từ v0.4.0 không cần
chạy gì; từ bản cũ hơn thì chạy các mục ở trên theo thứ tự.

### v2.0.0: phương tiện, phí gửi xe, thu hộ (US-024, US-025)

CSDL đang dùng từ v1.0.0 phải chạy `database/migration_v2.sql` đúng **một
lần**, bằng root. Làm theo thứ tự, trong PowerShell, đứng ở thư mục dự án
(đổi `bluemoon` thành tên CSDL cần nâng cấp):

1. Đóng ứng dụng trên mọi máy: sau khi nâng cấp, bản v1.0 không đọc được các
   khoản thu mới.
2. Sao lưu bằng `-Force`, để không bị bỏ qua khi hôm nay đã sao lưu rồi:

   ```powershell
   powershell.exe -NoProfile -ExecutionPolicy Bypass -File "scripts\backup-mysql.ps1" -Database bluemoon -Force
   ```

   Chỉ đi tiếp khi màn hình in `THANH CONG`. Kiểm tra giờ trong tên tệp vừa
   tạo (`bluemoon-yyyyMMdd-HHmmss.sql`) là giờ vừa chạy. Lần đầu dùng script
   thì cài đặt theo [backup-restore.md](backup-restore.md), mục 2.
3. Chạy tệp nâng cấp:

   ```powershell
   cmd /c '"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p --default-character-set=utf8mb4 bluemoon < database\migration_v2.sql'
   ```

Tệp thêm bảng `phuong_tien`, cột `phai_nop.so_luong`, năm khoản thu (gửi xe
máy, gửi ô tô, thu hộ điện, nước, internet) và bốn mã nhật ký; dữ liệu đang
có giữ nguyên. CSDL dựng mới từ `schema.sql` của bản này không cần chạy.

### v2.0.1: không đổi cấu trúc bảng

`schema.sql`, `seed.sql` không đổi so với v2.0.0. CSDL đang dùng từ v2.0.0
không cần chạy gì; từ v1.0.0 thì chạy `migration_v2.sql` một lần như mục
trên.

### v2.1.0: không đổi cấu trúc bảng

`schema.sql`, `seed.sql` không đổi so với v2.0.1. CSDL đang dùng từ v2.0.0,
v2.0.1 không cần chạy gì; từ v1.0.0 thì chạy `migration_v2.sql` một lần như
mục "v2.0.0" ở trên. Chuyển từ v2.0.1 sang, trên từng máy:

1. Đóng ứng dụng.
2. Giải nén bản mới ra một thư mục mới, không giải nén đè lên bản cũ.
3. Chép `config\db.properties` của bản cũ sang `config` của bản mới, cả
   `thong-tin-thu-phi.properties` nếu có.
4. Mở `BlueMoon.exe`: cuối màn đăng nhập phải ghi "Phiên bản 2.1.0". Đăng nhập
   được, số ở Trang chính đúng thì mới xóa thư mục cũ.

## 8. Đóng gói bản chạy trên Windows

Tạo thư mục có `BlueMoon.exe` để chạy trên máy không cài Java. Cần JDK 21 và
Maven 3.9+, không cần cài WiX. Trong PowerShell, đứng ở thư mục dự án:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\dong-goi.ps1
```

Maven không có trong PATH thì thêm `-Maven "<đường dẫn tới mvn.cmd>"`; chưa
đặt `JAVA_HOME` thì thêm `-Jdk "<thư mục JDK 21>"`. Script không chạy test,
nên chạy `mvn clean verify` trước.

Kết quả ở `target/dong-goi/BlueMoon/` (khoảng 180 MB):

| Mục | Nội dung |
|---|---|
| `BlueMoon.exe` | Nhấp đúp để mở ứng dụng |
| `config/db.properties.example` | Mẫu cấu hình kết nối |
| `config/thong-tin-thu-phi.properties.example` | Mẫu nơi nộp, số tài khoản, điện thoại in trên thông báo phí (không bắt buộc) |
| `app/`, `runtime/` | Ứng dụng, thư viện và Java đi kèm; phải để cạnh tệp exe |

Đưa sang máy khác:

1. Chép **cả thư mục** `BlueMoon`, không chỉ tệp exe. Trên Windows 10 bản
   1903 trở lên, đặt ở đâu cũng được, kể cả thư mục có tên tiếng Việt như
   `Đồ án`. Windows cũ hơn thì đặt ở nơi có tên không dấu, ví dụ
   `C:\BlueMoon`; nếu không, nhấp đúp sẽ không thấy gì hiện ra.
2. Trong `config`, chép `db.properties.example` thành `db.properties` rồi
   điền địa chỉ MySQL, user, mật khẩu như mục 3. Thiếu tệp này, ứng dụng báo
   "Không mở được BlueMoon".
3. Nhấp đúp `BlueMoon.exe`. Tệp chưa ký số nên Windows có thể hỏi lại ở lần
   mở đầu tiên.

Để mở được từ thư mục có tên tiếng Việt, sau khi jpackage tạo xong, script
thêm mục `activeCodePage` bằng `UTF-8` vào manifest của `BlueMoon.exe`, không
cần cài Windows SDK. Đổi bản JDK mà script báo "Manifest cua exe khac mau da
biet" thì xem lại hàm `Add-BangMaUtf8` trong script.

Script không bao giờ chép `db.properties` vì tệp này chứa mật khẩu; đã điền
mật khẩu rồi thì không gửi thư mục cho người khác. `target/` nằm trong
`.gitignore`, không commit bản đóng gói.
