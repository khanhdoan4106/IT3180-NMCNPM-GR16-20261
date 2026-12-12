# Sao lưu và khôi phục MySQL (TS-001)

## 1. Phạm vi

Script `scripts/backup-mysql.ps1` sao lưu một CSDL bằng `mysqldump.exe` của
MySQL 8.0. CSDL mặc định là `bluemoon`, trừ khi truyền tên khác qua
`-Database` (chữ cái, chữ số và dấu gạch dưới).

- Tên tệp sao lưu: `<database>-yyyyMMdd-HHmmss.sql`.
- Thư mục sao lưu: `C:\BlueMoonBackups`.
- Tệp nhật ký: `C:\ProgramData\BlueMoon\backup.log`.
- Ngày sao lưu thành công gần nhất: `C:\ProgramData\BlueMoon\last-success.txt`.
- Giữ 7 bản sao lưu thành công mới nhất của mỗi CSDL.
- Dùng khóa tệp để hai tiến trình sao lưu không chạy cùng lúc.
- Một CSDL đã sao lưu thành công thì các lần chạy sau trong cùng ngày bị bỏ
  qua. CSDL khác `bluemoon` dùng tệp `last-success-<database>.txt` riêng.

## 2. Yêu cầu và cài đặt trên Windows

Cần MySQL Server 8.0 và MySQL Client 8.0. Script tìm:

```text
C:\Program Files\MySQL\MySQL Server 8.0\bin\mysqldump.exe
```

Tạo tài khoản sao lưu riêng bằng tài khoản quản trị MySQL:

```sql
CREATE USER IF NOT EXISTS 'bluemoon_backup'@'localhost'
IDENTIFIED BY 'REPLACE_WITH_A_PRIVATE_PASSWORD';

GRANT SELECT, SHOW VIEW, TRIGGER, EVENT ON bluemoon.*
TO 'bluemoon_backup'@'localhost';
```

Sao lưu CSDL tên khác thì cấp các quyền tương tự trên CSDL đó.

Nếu tài khoản đã có thì kiểm tra quyền của nó, không tạo tài khoản khác.
Không dùng tài khoản của ứng dụng hay root của MySQL để sao lưu hằng ngày.

Tạo các thư mục:

```powershell
New-Item -ItemType Directory -Force C:\BlueMoonBackups
New-Item -ItemType Directory -Force C:\ProgramData\BlueMoon
```

Tạo tệp `C:\ProgramData\BlueMoon\backup.cnf`:

```ini
[client]
host=localhost
port=3306
user=bluemoon_backup
password=REPLACE_WITH_PRIVATE_PASSWORD
```

Thay mật khẩu ngay trên máy. Tệp này chứa mật khẩu dạng chữ thường: không
commit, không tải lên, không gửi qua tin nhắn. Giới hạn quyền truy cập tệp,
chạy trong cửa sổ PowerShell có quyền quản trị:

```powershell
$config = "C:\ProgramData\BlueMoon\backup.cnf"
$identity = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
icacls $config /inheritance:r
icacls $config /grant:r "$($identity):(R)" "*S-1-5-18:(F)" "*S-1-5-32-544:(F)"
```

Kiểm tra lại quyền:

```powershell
icacls C:\ProgramData\BlueMoon\backup.cnf
```

## 3. Chạy khi đăng nhập Windows

Sao chép `scripts/start-backup.vbs.example` thành
`C:\ProgramData\BlueMoon\start-backup.vbs`. Sửa tệp VBS vừa sao chép để
đường dẫn trong đó trỏ đúng tới `scripts\backup-mysql.ps1` trên máy. Tệp
mẫu đang dùng đường dẫn máy phát triển
`C:\Users\Thinkpad\IdeaProjects\IT3180-NMCNPM-GR16-20261`; đổi lại nếu mã
nguồn nằm chỗ khác.

Tạo lối tắt trong thư mục Startup của người dùng hiện tại:

1. Nhấn `Win + R`, nhập `shell:startup`.
2. Tạo lối tắt (shortcut).
3. Đặt đích (target) là:

```text
C:\Windows\System32\wscript.exe "C:\ProgramData\BlueMoon\start-backup.vbs"
```

Tệp VBS mở PowerShell ở chế độ ẩn và chạy script trong mã nguồn.

**Hạn chế về lịch:** Startup chỉ chạy khi đúng người dùng Windows này đăng
nhập, không phải lịch cố định hằng ngày. Nếu nhiều ngày không đăng nhập thì
lần đăng nhập sau chỉ tạo một bản sao lưu cho ngày đó, không bù các ngày đã
lỡ. Nếu AC-066 yêu cầu chạy đúng giờ kể cả khi không ai đăng nhập thì cấu
hình Windows Task Scheduler với tài khoản chạy phù hợp, sau khi nhóm thống
nhất.

## 4. Chạy tay và xem kết quả

Chạy từ thư mục gốc của mã nguồn:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "scripts\backup-mysql.ps1"
```

Với CSDL khác, thêm `-Database <tên>` (thêm cả trong `start-backup.vbs` nếu
bản tự động phải dùng CSDL đó):

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "scripts\backup-mysql.ps1" -Database bluemoon_nhom16
```

Xem bản sao lưu, nhật ký và tệp đánh dấu:

```powershell
Get-ChildItem C:\BlueMoonBackups
Get-Content C:\ProgramData\BlueMoon\backup.log -Tail 10
Get-Content C:\ProgramData\BlueMoon\last-success.txt
```

Tệp SQL phải khác rỗng và ở dạng UTF-8. Script dùng
`Start-Process -RedirectStandardOutput` để Windows PowerShell 5.1 không đổi
đầu ra của mysqldump sang UTF-16 như khi dùng `1>`.

## 5. Khôi phục vào một CSDL thử riêng

Không bao giờ khôi phục thử đè lên CSDL `bluemoon` đang dùng.

Tạo một CSDL riêng:

```sql
CREATE DATABASE bluemoon_restore_test
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Khôi phục một bản sao lưu đã chọn (thay tên tệp):

```powershell
cmd /c '"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" --default-character-set=utf8mb4 -u root -p bluemoon_restore_test < "C:\BlueMoonBackups\bluemoon-yyyyMMdd-HHmmss.sql"'
```

Kiểm tra cấu trúc sau khi khôi phục:

```sql
USE bluemoon_restore_test;
SHOW TABLES;
```

So số dòng giữa CSDL nguồn và CSDL đã khôi phục:

```sql
SELECT 'bluemoon' AS db_name,
       (SELECT COUNT(*) FROM bluemoon.ho_gia_dinh) AS ho_gia_dinh,
       (SELECT COUNT(*) FROM bluemoon.nhan_khau) AS nhan_khau,
       (SELECT COUNT(*) FROM bluemoon.phieu_thu) AS phieu_thu
UNION ALL
SELECT 'bluemoon_restore_test',
       (SELECT COUNT(*) FROM bluemoon_restore_test.ho_gia_dinh),
       (SELECT COUNT(*) FROM bluemoon_restore_test.nhan_khau),
       (SELECT COUNT(*) FROM bluemoon_restore_test.phieu_thu);
```

Hai dòng phải giống nhau nếu CSDL nguồn không đổi từ lúc sao lưu. Đây mới là
kiểm số dòng của các bảng chính; kiểm khôi phục kỹ hơn thì so thêm các bảng
nghiệp vụ khác.

Thử xong, khi đã chắc không cần nữa thì xóa CSDL thử:

```sql
DROP DATABASE bluemoon_restore_test;
```

## 6. Xử lý sự cố

- Thiếu `mysqldump.exe`: kiểm tra đường dẫn MySQL 8.0 trong script.
- Lỗi đăng nhập MySQL: kiểm tra tài khoản sao lưu, quyền và `backup.cnf`;
  không ghi mật khẩu vào script.
- Không có bản sao lưu mới: xem `backup.log` và `last-success.txt`; script
  bỏ qua các lần chạy thêm trong ngày đã sao lưu thành công.
- Sai bảng mã tệp: xem bằng `Format-Hex`. Tệp đúng bắt đầu bằng các byte
  `2D 2D 20` (các ký tự `-- `), không phải `FF FE`.
