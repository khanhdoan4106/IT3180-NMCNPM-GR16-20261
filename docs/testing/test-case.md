# Tài liệu kiểm thử và test case – BlueMoon v1.0

Tài liệu này trình bày cách nhóm kiểm thử phần mềm quản lý chung cư
BlueMoon. Tài liệu gồm kế hoạch kiểm thử, các test case thiết kế theo kỹ
thuật hộp đen và hộp trắng (Bộ bài tập IT3180, chương 9), bảng đối chiếu
từng tiêu chí chấp nhận với test, và kết quả chạy test. Người đọc không cần
đọc mã nguồn: mỗi test case ghi dữ liệu vào, các bước và điều người dùng
thấy trên màn hình. Tên lớp và hàm test nằm ở cột riêng để ai muốn kiểm tra
lại thì tìm được.

Quy ước chung về kiểm thử của nhóm (loại test, quy tắc đặt tên, cách chạy
trên CI) ở [testing.md](../testing.md). Tài liệu này dựa trên các user
story và tiêu chí chấp nhận ở
[07-user-stories.md](../requirements/07-user-stories.md) và các giả định ở
[11-chot-va-gia-dinh.md](../requirements/11-chot-va-gia-dinh.md).

## Mục lục

1. [Thuật ngữ](#1-thuật-ngữ)
2. [Kế hoạch kiểm thử](#2-kế-hoạch-kiểm-thử)
3. [Kiểm thử hộp đen](#3-kiểm-thử-hộp-đen)
   - 3.1. Đăng nhập (US-021)
   - 3.2. Tạo khoản thu (US-005, US-006)
   - 3.3. Nộp tiền (US-007)
   - 3.4. Sửa số tiền phải nộp (US-008)
   - 3.5. Sửa hộ gia đình (US-028)
   - 3.6. Sửa nhân khẩu (US-029)
   - 3.7. Sửa và đóng khoản thu tự nguyện (US-030)
   - 3.8. Sửa đợt tạm trú, tạm vắng (US-031)
   - 3.9. Danh sách tạm trú (US-032)
   - 3.10. Thống kê theo khoản thu, Hộ nợ đọng (US-017, US-019)
   - 3.11. Tra cứu nhật ký, phiếu thu, nhân khẩu, báo cáo thu
4. [Kiểm thử hộp trắng](#4-kiểm-thử-hộp-trắng)
   - 4.1. Hàm kiểm tra đăng nhập
   - 4.2. Hàm kiểm tra phiếu thu
5. [Bảng truy vết AC → test](#5-bảng-truy-vết-ac--test)
6. [Kết quả chạy test](#6-kết-quả-chạy-test)
7. [Hạn chế và việc còn lại](#7-hạn-chế-và-việc-còn-lại)

## 1. Thuật ngữ

Bảng dưới giải thích các thuật ngữ kiểm thử dùng trong tài liệu. Thuật ngữ
nghiệp vụ (hộ gia đình, khoản thu, phiếu thu…) theo
[thuat-ngu.md](../thuat-ngu.md).

| Thuật ngữ | Nghĩa |
|---|---|
| User story (US) | Một yêu cầu viết theo dạng "Là …, tôi muốn …, để …", vd US-021 Đăng nhập |
| Tiêu chí chấp nhận (AC) | Điều kiện cụ thể để một user story được coi là làm xong, viết dạng "Giả sử … khi … thì …", vd AC-058 "sai mật khẩu thì hệ thống từ chối". Mỗi AC có mã AC-xxx |
| Giả định | Quyết định nhóm tự chốt khi đề bài chưa nói rõ, đánh số 1–59 trong [11-chot-va-gia-dinh.md](../requirements/11-chot-va-gia-dinh.md) |
| Test case (TC) | Một lần thử: dữ liệu vào, các bước làm và kết quả mong đợi. Mỗi TC có mã riêng, vd DN-04 |
| Test tự động | Đoạn mã chạy lại test case và tự so kết quả, không cần người bấm. Ghi theo dạng `TênLớp.tênHàm` |
| Kiểm thử thủ công | Người kiểm thử tự mở ứng dụng, làm theo các bước và nhìn kết quả trên màn hình |
| Kiểm thử hộp đen | Thiết kế test chỉ dựa trên yêu cầu (đầu vào và kết quả mong đợi), không nhìn vào mã nguồn |
| Phân hoạch tương đương | Chia dữ liệu vào thành các nhóm mà hệ thống xử lý giống nhau; mỗi nhóm chỉ cần thử một giá trị đại diện |
| Giá trị biên | Giá trị nằm ngay ở ranh giới giữa hai nhóm (vd 2.499 và 2.500 đ/m²). Lỗi hay xảy ra ở biên nên thử cả hai phía của ranh giới |
| Kiểm thử hộp trắng | Thiết kế test dựa trên cấu trúc mã nguồn, sao cho mỗi nhánh rẽ của chương trình đều được chạy qua |
| Đồ thị luồng | Hình vẽ các bước của một hàm: mỗi nút là một bước hoặc một câu hỏi rẽ nhánh, mỗi mũi tên là đường đi tiếp |
| Độ phức tạp cyclomatic V(G) | Số đường đi độc lập tối đa qua đồ thị luồng, tính bằng số nút rẽ nhánh cộng 1, hoặc số cạnh − số nút + 2. Cũng là số test tối thiểu để mọi nhánh được chạy qua theo phương pháp đường cơ bản |
| Đường cơ bản | Một đường đi từ đầu đến cuối hàm có ít nhất một cạnh mà các đường trước chưa đi qua. Tập V(G) đường cơ bản phủ được mọi cạnh của đồ thị |
| Truy vết | Đối chiếu hai chiều giữa yêu cầu và test: mỗi AC được kiểm bằng test nào, mỗi test kiểm AC nào |
| Kiểm thử đơn vị | Test một lớp nghiệp vụ riêng lẻ, dữ liệu giữ trong bộ nhớ, không cần MySQL |
| Kiểm thử tích hợp | Test chạy trên MySQL thật để kiểm câu lệnh SQL, ràng buộc CSDL và giao dịch |
| UAT | Kiểm thử chấp nhận người dùng: người đóng vai Ban quản trị, Thủ quỹ dùng thử ứng dụng theo kịch bản thật |
| CI | Hệ thống GitHub Actions tự chạy toàn bộ test mỗi khi có Pull Request vào nhánh `main` |

## 2. Kế hoạch kiểm thử

Kế hoạch kiểm thử cho biết kiểm cái gì, kiểm ở mức nào, trên môi trường
nào và khi nào thì coi là đạt.

### 2.1. Phạm vi

Phạm vi là các user story **đã có trên nhánh `main`** tại ngày 04/12/2026
(sau khi gộp Sprint 3: #133, #134, #135, #136):

| Nhóm | Story đã có trên `main` |
|---|---|
| Cư trú | US-001, US-002, US-003, US-004, US-026, US-027 |
| Khoản thu | US-005, US-006, US-008 (AC-025), US-009 |
| Thu phí | US-007 (đóng góp tự nguyện; phần lập phiếu dùng chung), US-010 (tra cứu phí), US-011 – US-013 (gộp trong tuần chốt) |
| Thống kê | US-016 (tổng thu tháng trên Trang chính) |
| Hệ thống | US-020, US-021, US-022, US-023, TS-001, TS-002, TS-003 |

Từ ngày đó đến bản v1.0.0, US-011 – US-015, US-017 – US-019, TS-004 và
AC-026 của US-008 đã vào `main`; mục 3 và mục 5 ghi test của từng story.
US-024, US-025 thuộc bản v2.0: test tự động và kết quả chạy trên giao diện
ở [uat-v2.md](uat-v2.md). Kiểm thử v1.0 trên giao diện thật ở
[uat-lan-2.md](uat-lan-2.md).

### 2.2. Các mức kiểm thử

Nhóm kiểm thử ở ba mức. Mức thấp chạy nhanh, chạy mỗi lần sửa mã; mức cao
gần với cách người dùng thật dùng ứng dụng.

| Mức | Kiểm gì | Ví dụ | Khi nào chạy |
|---|---|---|---|
| Kiểm thử đơn vị | Quy tắc nghiệp vụ, câu báo lỗi, phân quyền, cách đọc số và ngày trên màn hình. Dữ liệu giữ trong bộ nhớ (DAO giả) | `DangNhapServiceTest`, `KhoanPhiServiceTest`, `PhieuThuServiceTest` | Mỗi lần chạy `mvn verify`, trên máy người làm và trên CI |
| Kiểm thử tích hợp MySQL | Câu lệnh SQL, ràng buộc CSDL, giao dịch (lỗi giữa chừng thì không lưu gì), hai máy cùng ghi | `PhieuThuDaoJdbcIT`, `ChotCongNoIT`, `ChuyenDiIT` | `mvn verify -Pmysql`; CI chạy cho mọi Pull Request |
| Kiểm thử thủ công, UAT | Màn hình, luồng thao tác, chữ hiển thị theo [ui.md](../design/ui.md), các AC cần nhìn giao diện | Bấm "Chốt công nợ" lần hai, xem câu báo | Trước khi mở Pull Request (ghi trong mô tả PR, kèm ảnh); UAT ngày 15/12/2026 |

Nhìn bảng: phần lớn quy tắc nghiệp vụ được kiểm tự động ở mức đơn vị;
mức tích hợp kiểm phần mà bộ nhớ không giả lập được (ràng buộc duy nhất,
khóa dòng, hoàn tác giao dịch); mức thủ công dành cho những gì phải nhìn
bằng mắt.

### 2.3. Môi trường

| Thành phần | Phiên bản, cấu hình |
|---|---|
| Ngôn ngữ, giao diện | Java 21, JavaFX |
| Công cụ xây dựng | Maven 3.9 trở lên; JUnit 5; Checkstyle (dòng tối đa 80 cột) |
| Cơ sở dữ liệu | MySQL 8.0. Kiểm thử tích hợp dùng một CSDL riêng có chữ `test` trong tên (vd `bluemoon_test`), vì bảng bị xóa và tạo lại trước mỗi test |
| Dữ liệu mẫu | `database/seed.sql`: tài khoản Quản trị viên `admin`, hộ `A0601`, `A1205`, quỹ "Quỹ vì người nghèo <năm>" và "Quỹ biển đảo" (50.000 đ/hộ) |
| CI | GitHub Actions, hai job: `build` (`mvn -B verify`) và `build-mysql` (MySQL 8.0, `mvn -B verify -Pmysql`) |
| Màn hình kiểm thủ công | Windows 10/11; cửa sổ 1120×645 và 1440×1024 theo [ui.md](../design/ui.md) |

### 2.4. Cách chạy

Cài đặt và tạo CSDL kiểm thử theo [setup.md, mục 4](../setup.md#4-chạy-test).

| Lệnh | Chạy gì |
|---|---|
| `mvn verify` | Biên dịch, toàn bộ kiểm thử đơn vị và Checkstyle. Không cần MySQL |
| `mvn verify -Pmysql` | Thêm kiểm thử tích hợp (lớp tên kết thúc bằng `IT`); cần đặt các biến môi trường `BLUEMOON_DB_*` trỏ tới CSDL kiểm thử |

### 2.5. Tiêu chí đạt

Một story được coi là kiểm thử đạt khi đủ cả bốn điều kiện sau, khớp với
[Definition of Done](../requirements/10-definition-of-done.md):

1. Mỗi AC của story có ít nhất một test tự động, hoặc một bước kiểm thử
   tay ghi trong Pull Request nếu AC chỉ kiểm được bằng mắt.
2. `mvn verify` và `mvn verify -Pmysql` không có test nào lỗi.
3. CI xanh cả hai job `build` và `build-mysql` trước khi merge.
4. Người review đã chạy thử các bước kiểm thử tay ghi trong Pull Request.

## 3. Kiểm thử hộp đen

Kiểm thử hộp đen thiết kế test chỉ từ yêu cầu: với mỗi chức năng, nhóm
liệt kê các ô dữ liệu vào, chia mỗi ô thành các lớp tương đương (hợp lệ và
không hợp lệ), chọn giá trị biên ở ranh giới các lớp, rồi viết test case
phủ mỗi lớp và mỗi biên ít nhất một lần.

Cách đọc các bảng ở mục này:

- **Bảng phân hoạch** liệt kê lớp tương đương của từng ô. Mã lớp (vd T1, M2)
  dùng lại ở cột "Lớp phủ" của bảng test case. Lớp ghi "hợp lệ" là lớp hệ
  thống chấp nhận.
- **Bảng test case** có cột "Kết quả mong đợi" viết theo điều người dùng
  thấy trên màn hình. Cột "Test tự động" ghi `Lớp.hàm` của test chạy lại
  test case đó; "Thủ công" nghĩa là chỉ kiểm bằng tay.

### 3.1. Đăng nhập (US-021)

Người dùng gõ tên đăng nhập và mật khẩu ở màn Đăng nhập rồi bấm "Đăng
nhập". Đúng thì vào Trang chính; sai thì ở lại màn Đăng nhập và thấy câu
báo. Sai tên hay sai mật khẩu đều báo chung một câu để người ngoài không
dò được tên nào có thật (AC-058).

Bảng dưới chia dữ liệu vào của màn Đăng nhập thành các lớp tương đương.
Trạng thái tài khoản không phải ô nhập nhưng làm kết quả khác nhau nên
cũng được chia lớp.

| Ô / điều kiện | Lớp | Mô tả lớp | Hợp lệ |
|---|---|---|---|
| Tên đăng nhập | T1 | Tên có trong hệ thống, gõ đúng | Có |
| | T2 | Tên có trong hệ thống, khác chữ hoa thường hoặc thừa dấu cách hai đầu | Có (hệ thống bỏ dấu cách hai đầu, không phân biệt hoa thường) |
| | T3 | Tên không có trong hệ thống | Không |
| | T4 | Để trống hoặc chỉ có dấu cách | Không |
| Mật khẩu | M1 | Đúng mật khẩu | Có |
| | M2 | Sai mật khẩu, kể cả chỉ khác chữ hoa thường hoặc thừa một dấu cách | Không |
| | M3 | Để trống | Không |
| Trạng thái tài khoản | S1 | Đang hoạt động | Có |
| | S2 | Đã bị Quản trị viên khóa | Không |

Giá trị biên của màn Đăng nhập nằm ở ranh giới "trống / không trống" và
"đúng / thừa một ký tự":

| Biên | Giá trị thử | Lớp |
|---|---|---|
| Tên chỉ gồm dấu cách | `"   "` | T4 (coi như trống) |
| Tên có một dấu cách hai đầu | `" admin "` | T2 (vẫn đăng nhập được) |
| Mật khẩu một dấu cách | `" "` | M2 (không coi là trống, báo sai thông tin) |
| Mật khẩu thừa một dấu cách cuối | `"Admin@123 "` | M2 |

Bảng test case dưới phủ mọi lớp ở trên. Tài khoản `admin` / `Admin@123`
là tài khoản mẫu trong `database/seed.sql`.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | Lớp phủ | AC | Test tự động |
|---|---|---|---|---|---|---|---|
| DN-01 | Đăng nhập đúng | `admin` / `Admin@123` | 1. Mở ứng dụng. 2. Gõ tên, mật khẩu. 3. Bấm "Đăng nhập" | Vào Trang chính; góc phải thanh đầu và thẻ cuối menu hiện họ tên người đăng nhập; menu có đủ mục của Quản trị viên | T1, M1, S1 | AC-057, AC-061 | `DangNhapServiceTest.ac057DungThongTinThiVaoDuocVaCoPhien`; `PhanQuyenTest.ac061QuanTriVienDungMoiChucNang` |
| DN-02 | Tên khác chữ hoa thường | `ThuQuy01` / mật khẩu đúng của `thuquy01` | Như DN-01 | Vào Trang chính với vai trò Thủ quỹ; menu chỉ có mục thu phí và tra cứu | T2, M1, S1 | AC-057, AC-060 | `DangNhapServiceTest.tenDangNhapKhongPhanBietHoaThuong`; `PhanQuyenTest.ac060ThuQuyChiThuPhiVaTraCuu` |
| DN-03 | Tên thừa dấu cách hai đầu | `" admin "` / `Admin@123` | Như DN-01 | Vào Trang chính như DN-01 | T2, M1 | AC-057 | `DangNhapServiceTest.ac057DungThongTinThiVaoDuocVaCoPhien` |
| DN-04 | Sai mật khẩu | `admin` / `admin@123` | Như DN-01 | Ở lại màn Đăng nhập, hiện "Tên đăng nhập hoặc mật khẩu không đúng."; không mở được màn nào khác | T1, M2 | AC-058 | `DangNhapServiceTest.ac058SaiMatKhauBiTuChoiVaKhongCoPhien` |
| DN-05 | Mật khẩu thừa một dấu cách hoặc chỉ là một dấu cách | `admin` / `"Admin@123 "`; `admin` / `" "` | Như DN-01 | Như DN-04 | T1, M2 (biên) | AC-058 | `DangNhapServiceTest.ac058MatKhauKhongBiCatKhoangTrangVaPhanBietHoaThuong` |
| DN-06 | Tên không có trong hệ thống | `khongco` / `Admin@123` | Như DN-01 | Như DN-04, cùng một câu báo | T3, M1 | AC-058 | `DangNhapServiceTest.ac058SaiTenBaoCungMotCauVaVanKiemTraMatKhau` |
| DN-07 | Để trống tên | `"   "` / `Admin@123` | Như DN-01 | Dưới ô Tên đăng nhập hiện "Vui lòng nhập tên đăng nhập."; ô Mật khẩu không báo gì | T4, M1 | AC-058 | `DangNhapServiceTest.chiTrongTenThiChiBaoOTen` |
| DN-08 | Để trống mật khẩu | `admin` / (trống) | Như DN-01 | Dưới ô Mật khẩu hiện "Vui lòng nhập mật khẩu."; ô Tên không báo gì | T1, M3 | AC-058 | `DangNhapServiceTest.chiTrongMatKhauThiChiBaoOMatKhau` |
| DN-09 | Để trống cả hai ô | (trống) / (trống) | Bấm "Đăng nhập" ngay | Hai câu báo ở hai ô cùng lúc | T4, M3 | AC-058 | `DangNhapServiceTest.deTrongBaoTheoTungO` |
| DN-10 | Tài khoản bị khóa, đúng mật khẩu | Tài khoản đã bị khóa ở màn Tài khoản | 1. Quản trị viên khóa tài khoản. 2. Đăng nhập bằng tài khoản đó | Hiện "Tài khoản này đã bị khóa. Vui lòng liên hệ Quản trị viên để mở khóa."; không vào được | T1, M1, S2 | AC-058 (giả định 18) | `DangNhapServiceTest.taiKhoanBiKhoaKhongDangNhapDuoc` |
| DN-11 | Tài khoản bị khóa, sai mật khẩu | Như DN-10 nhưng sai mật khẩu | Như DN-10 | Hiện "Tên đăng nhập hoặc mật khẩu không đúng." (không lộ là tài khoản bị khóa) | T1, M2, S2 | AC-058 | `DangNhapServiceTest.taiKhoanBiKhoaSaiMatKhauChiBaoSaiThongTin` |
| DN-12 | Đang dùng thì bị khóa | Thủ quỹ đang đăng nhập; Quản trị viên khóa ở máy khác | Thủ quỹ mở một màn bất kỳ | Bị đưa về màn Đăng nhập với câu "Tài khoản của bạn vừa bị khóa nên đã được đăng xuất. …" | S2 | US-022 (giả định 17) | `DangNhapServiceTest.biKhoaKhiDangDungThiKetThucPhien` |
| DN-13 | Đang mở màn thì bị khóa hoặc đổi vai trò | Đang ở màn Đóng góp; Quản trị viên khóa tài khoản (hoặc đổi vai trò) ở máy khác | Nhập số tiền rồi lưu | Không có phiếu nào được lập; về màn Đăng nhập với câu "Tài khoản đã bị khóa hoặc đổi quyền. Vui lòng đăng nhập lại." | S2 | US-022 (giả định 17) | `KhoaTaiKhoanChanGhiIT` (6 test); `LoiTaiKhoanHetQuyenTest` |
| DN-15 | Chưa đăng nhập mà mở chức năng | Không đăng nhập | Tìm cách mở màn quản lý | Luôn quay về màn Đăng nhập | – | AC-059 | `DieuHuongTest.ac059ChuaDangNhapThiVeManDangNhap` |
| DN-14 | Máy chủ MySQL tắt | MySQL dừng | Mở ứng dụng | Hộp thoại "Không mở được BlueMoon", câu "Không thể kết nối tới máy chủ dữ liệu. …" rồi ứng dụng thoát | – | AC-070 | `LoiCsdlTest.mayChuChuaChay`; thủ công (ảnh `docs/design/anh/ts-003/loi-may-chu.png`) |

Nhận xét: mọi lớp tương đương và giá trị biên của màn Đăng nhập đều có
test tự động ở mức đơn vị. Phần "vào Trang chính, menu theo vai trò" ở
DN-01, DN-02 còn kiểm thủ công vì cần nhìn giao diện; ảnh chụp ở
`docs/design/anh/us-021/` và `docs/design/anh/us-022/`.

### 3.2. Tạo khoản thu (US-005, US-006)

Màn Danh mục khoản thu chỉ Quản trị viên dùng (giả định 51). Có hai việc:
cập nhật đơn giá của hai khoản bắt buộc (phí dịch vụ, phí quản lý; US-005)
và tạo khoản thu tự nguyện mới (US-006). Số tiền phải nộp hằng tháng của
mỗi hộ được tính tự động bằng diện tích × đơn giá khi chốt công nợ.

#### 3.2.1. Cập nhật đơn giá và tính phí (US-005)

Bảng dưới chia ô "Đơn giá mới" thành các lớp. Khoảng hợp lệ lấy từ đề bài
(AC-015, AC-016); ngoài khoảng thì hệ thống chặn, không chỉ cảnh báo
(giả định 14).

| Ô | Lớp | Mô tả lớp | Hợp lệ |
|---|---|---|---|
| Đơn giá phí dịch vụ | G1 | Từ 2.500 đến 16.500 đ/m² | Có |
| | G2 | Dưới 2.500 đ/m² (lớn hơn 0) | Không |
| | G3 | Trên 16.500 đ/m² | Không |
| Đơn giá phí quản lý | G4 | Từ 7.000 đ/m² trở lên | Có |
| | G5 | Dưới 7.000 đ/m² (lớn hơn 0) | Không |
| Mọi đơn giá | G6 | Bằng 0 | Không |
| | G7 | Để trống | Không |
| | G8 | Có chữ, dấu trừ hoặc dấu phẩy (vd `-5000`, `7,5`) | Không |
| Vai trò | R1 | Quản trị viên | Có |
| | R2 | Thủ quỹ | Không (không thấy mục Danh mục khoản thu) |

Các giá trị biên được thử nằm ngay hai phía của 2.500, 16.500 và 7.000:

| Biên | Giá trị thử | Kết quả |
|---|---|---|
| Dưới cận dưới phí dịch vụ | 2.499 | Bị chặn |
| Đúng cận dưới phí dịch vụ | 2.500 | Lưu được |
| Đúng cận trên phí dịch vụ | 16.500 | Lưu được |
| Trên cận trên phí dịch vụ | 16.501 | Bị chặn |
| Dưới mức tối thiểu phí quản lý | 6.999 | Bị chặn |
| Đúng mức tối thiểu phí quản lý | 7.000 | Lưu được |
| Làm tròn nửa đồng | 10,1 m² × 5.005 đ/m² = 50.550,5 đ | 50.551 đ |

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | Lớp phủ | AC | Test tự động |
|---|---|---|---|---|---|---|---|
| KT-01 | Đổi đơn giá phí dịch vụ hợp lệ | 10.000 | 1. Đăng nhập Quản trị viên. 2. Mở Danh mục khoản thu. 3. Chọn Phí dịch vụ trong danh sách, nhập "Đơn giá mới" ở phần chi tiết. 4. Bấm "Cập nhật đơn giá" | Hiện "Đã cập nhật đơn giá Phí dịch vụ … thành 10.000 đ/m²."; dòng khoản thu trong bảng hiện đơn giá mới | G1, R1 | AC-015 | `KhoanPhiServiceTest.quanTriVienCapNhatDonGiaPhiDichVu`; `KhoanPhiDaoJdbcIT.capNhatDonGiaVaGhiNhatKy` |
| KT-02 | Biên dưới, biên trên phí dịch vụ | 2.499; 2.500; 16.500; 16.501 | Như KT-01, lần lượt từng giá trị | 2.500 và 16.500 lưu được; 2.499 và 16.501 hiện dưới ô "Đơn giá phí dịch vụ phải từ 2.500 đến 16.500 đ/m²." và đơn giá cũ giữ nguyên | G1, G2, G3 | AC-017 | `KhoanPhiServiceTest.ac017_bienDonGiaPhiDichVu`, `ac017_donGiaPhiDichVuDuoi2500BiChan`, `ac017_donGiaPhiDichVuTren16500BiChan` |
| KT-03 | Đổi đơn giá phí quản lý | 8.000 | Như KT-01 với "Phí quản lý" | Hiện câu báo thành công; nhật ký thao tác có dòng "Đổi đơn giá từ 7.000 đ/m² thành 8.000 đ/m²" | G4 | AC-016, AC-068 | `KhoanPhiServiceTest.ac016_quanTriVienCapNhatDonGiaPhiQuanLy` |
| KT-04 | Biên phí quản lý | 6.999; 7.000 | Như KT-03 | 7.000 lưu được; 6.999 hiện "Đơn giá phí quản lý phải từ 7.000 đ/m² trở lên." | G4, G5 | AC-016 | `KhoanPhiServiceTest.bienDonGiaPhiQuanLy`, `donGiaPhiQuanLyDuoi7000BiChan` |
| KT-05 | Đơn giá 0, để trống, có dấu trừ | 0; (trống); `-5000` | Như KT-01 | 0: "Đơn giá phải lớn hơn 0 đ/m²."; trống: "Vui lòng nhập đơn giá mới."; `-5000`: "Đơn giá chỉ gồm chữ số, vd 8.000." | G6, G7, G8 | AC-017 | `KhoanPhiServiceTest.capNhatDonGiaAmHoacBangKhong`; thủ công cho câu báo của ô nhập |
| KT-06 | Thủ quỹ không đổi được đơn giá | Đăng nhập Thủ quỹ | Xem menu | Menu không có mục Danh mục khoản thu | R2 | AC-060 | `KhoanPhiServiceTest.thuQuyKhongDuocDoiDonGia`, `thuQuyDoiDonGiaBiTuChoiTruocKhiGhi`; `PhanQuyenTest.ac060ThuQuyChiThuPhiVaTraCuu` |
| KT-07 | Tính phí theo diện tích | Đơn giá phí dịch vụ đang áp dụng 5.000 đ/m²; diện tích 72,5 m² | Chọn Phí dịch vụ, ở mục "Tính thử phí theo diện tích" nhập diện tích, bấm "Tính phí" | Dòng "Phí dịch vụ" hiện 362.500 đ; "Tổng phí hằng tháng" bằng phí dịch vụ cộng phí quản lý | – | AC-015, AC-018 | `KhoanPhiServiceTest.ac015_tinhPhiDichVuTheoDienTichVaDonGia` |
| KT-08 | Làm tròn đến đồng | Đơn giá phí dịch vụ 5.005 đ/m²; diện tích 10,1 m² (tích là 50.550,5 đ) | Như KT-07 | Dòng "Phí dịch vụ" hiện 50.551 đ | Biên làm tròn | AC-018 | `KhoanPhiServiceTest.ac018_tinhPhiQuanLyLamTronChinhXac`, `ac018_lamTronNuaDongLen`; `ChotCongNoServiceTest.soTienLamTronDenDong` |

Nhận xét: cả ba cận của khoảng đơn giá (2.500, 16.500, 7.000) đều được thử
ở hai phía. Câu báo dưới ô nhập khi gõ ký tự không phải số (KT-05) do màn
hình kiểm trước khi gọi tầng nghiệp vụ nên hiện kiểm thủ công.

#### 3.2.2. Tạo khoản thu tự nguyện (US-006)

Một khoản thu tự nguyện (quỹ) có tên, hình thức đóng góp, thời gian thu
(từ ngày – đến ngày) và ghi chú. "Đợt" của quỹ được xác định bởi ngày bắt
đầu: cùng tên trong cùng đợt là trùng (AC-020).

| Ô | Lớp | Mô tả lớp | Hợp lệ |
|---|---|---|---|
| Tên | N1 | 1–100 ký tự, chưa có trong đợt | Có |
| | N2 | Để trống | Không |
| | N3 | Trên 100 ký tự | Không |
| | N4 | Trùng tên một khoản có cùng ngày bắt đầu | Không |
| | N5 | Trùng tên một khoản khác ngày bắt đầu | Có |
| Hình thức đóng góp | H1 | Hộ tự chọn mức đóng góp | Có, không cần số tiền (AC-021) |
| | H2 | Mức đóng góp cố định cho mỗi hộ, số tiền lớn hơn 0 | Có |
| | H3 | Mức đóng góp cố định cho mỗi hộ, số tiền trống, 0 hoặc âm | Không |
| | H4 | Chưa chọn | Không |
| Thời gian thu | D1 | Có ngày bắt đầu và ngày kết thúc, kết thúc không trước bắt đầu | Có |
| | D2 | Thiếu ngày bắt đầu | Không |
| | D3 | Thiếu ngày kết thúc | Không |
| | D4 | Ngày kết thúc trước ngày bắt đầu | Không |

| Biên | Giá trị thử | Kết quả |
|---|---|---|
| Độ dài tên | 100 ký tự; 101 ký tự | 100 lưu được; 101 bị chặn |
| Số tiền cố định | 0 đ; 1 đ | 0 bị chặn; 1 đ lưu được |
| Thời gian thu | kết thúc = bắt đầu (01/08/2026 – 01/08/2026); kết thúc sớm hơn 5 ngày | Bằng nhau lưu được; sớm hơn bị chặn |

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | Lớp phủ | AC | Test tự động |
|---|---|---|---|---|---|---|---|
| KT-09 | Tạo quỹ, hộ tự chọn mức đóng góp | "Quỹ vì người nghèo 2026", không cố định, 01/11/2026 – 31/12/2026, ghi chú "Ủng hộ bà con nghèo" | 1. Đăng nhập Quản trị viên. 2. Mở Danh mục khoản thu, bấm "Tạo khoản thu". 3. Nhập các ô ở khung "Tạo khoản thu tự nguyện", bấm "Lưu khoản thu" | Hiện "Đã tạo khoản thu Quỹ vì người nghèo 2026."; bảng danh mục có dòng mới, trạng thái "Đang thu"; không cần ô số tiền | N1, H1, D1 | AC-019, AC-021 | `KhoanPhiServiceTest.ac019_taoKhoanTuNguyenThanhCong`, `ac021_khoanTuNguyenKhongNhapSoTienCoDinhVanLuuDuoc`; `KhoanPhiDaoJdbcIT.themVaLayDanhSachKhoanTuNguyen` |
| KT-10 | Trùng tên trong cùng đợt | Tạo "Quỹ biển đảo" 01/11/2026 hai lần | Như KT-09 hai lần | Lần hai: dưới ô Tên hiện "Tên khoản thu “Quỹ biển đảo” đã tồn tại trong đợt này."; danh mục chỉ có một dòng | N4 | AC-020 | `KhoanPhiServiceTest.ac020_trungTenTrongCungDotBiChan`; `KhoanPhiDaoJdbcIT.tonTaiTenTrongDot` |
| KT-11 | Trùng tên khác đợt | "Quỹ vì người nghèo" 01/05/2026 và 01/11/2026 | Như KT-09 hai lần | Cả hai lưu được | N5 | AC-020 | `KhoanPhiServiceTest.trungTenKhacDotChoPhepLuu` |
| KT-12 | Bỏ trống các ô bắt buộc | Mọi ô trống | Bấm "Lưu khoản thu" | Đồng thời hiện "Vui lòng nhập tên khoản thu.", "Vui lòng chọn hình thức đóng góp.", "Vui lòng chọn ngày bắt đầu.", "Vui lòng chọn ngày kết thúc." dưới từng ô | N2, H4, D2, D3 | AC-019 | `KhoanPhiServiceTest.kiemTraCacTruongBatBuoc` |
| KT-13 | Biên độ dài tên | 100 ký tự; 101 ký tự | Như KT-09 | 100 ký tự lưu được; 101 ký tự hiện "Tên khoản thu không được dài quá 100 ký tự." | N1, N3 | AC-019 | `KhoanPhiServiceTest.bienDoDaiTenKhoanThu`, `tenDaiQuaGioiHanBiBaoLoi` |
| KT-14 | Mức đóng góp cố định | Số tiền trống; −1; 1 đ | Chọn "Mức đóng góp cố định cho mỗi hộ" | Trống, âm: "Số tiền cố định phải lớn hơn 0 đ."; 1 đ lưu được | H2, H3 | AC-021 | `KhoanPhiServiceTest.coDinhTheoHoYeuCauDonGiaLonHonKhong`, `coDinhTheoHo1dLaHopLe` |
| KT-15 | Thời gian thu | 15/08/2026 – 10/08/2026; 01/08/2026 – 01/08/2026 | Như KT-09 | Lần đầu: "Ngày kết thúc không được trước ngày bắt đầu."; lần hai lưu được | D1, D4 | AC-019 | `KhoanPhiServiceTest.ngayKetThucTruocNgayBatDauBiBaoLoi`, `ngayKetThucBangNgayBatDauDuocLuu` |
| KT-16 | Thủ quỹ không tạo được quỹ | Đăng nhập Thủ quỹ | Xem menu | Không có mục Danh mục khoản thu | R2 | AC-060 | `KhoanPhiServiceTest.thuQuyKhongCoQuyenTaoKhoanThu` |
| KT-17 | Tạo quỹ ghi nhật ký cùng lúc | Như KT-09; giả lập lỗi khi ghi nhật ký | Lưu | Nhật ký có dòng "Tạo khoản thu tự nguyện"; nếu ghi nhật ký lỗi thì quỹ cũng không được lưu | – | AC-068 | `KhoanPhiDaoJdbcIT.taoKhoanTuNguyenVaGhiNhatKyCungGiaoDich`, `loiGhiNhatKyThiRollbackKhoanTuNguyen` |

Nhận xét: mọi lớp tương đương của US-006 có test tự động. KT-17 kiểm ở
mức tích hợp vì cần MySQL để thấy giao dịch bị hoàn tác.

### 3.3. Nộp tiền (US-007)

Thủ quỹ hoặc Quản trị viên mở màn Thu phí, tab "Đóng góp tự nguyện", chọn
một hộ đang ở, nhập số tiền cho các quỹ đang mở rồi bấm "Lưu đóng góp".
Mỗi lần lưu tạo một phiếu thu có số biên lai dạng `PT-<năm>-<5 chữ số>`.
Ghi 0 đ nghĩa là "đã hỏi, hộ không đóng", khác "chưa thu" (AC-023).

Phần thu khoản bắt buộc (US-011) dùng chung phiếu thu với US-007. Theo
US-012, người thu chọn Tiền mặt hoặc Chuyển khoản; hệ thống lưu tài khoản
đang đăng nhập và thời điểm lấy từ máy chủ CSDL. Khi tổng tiền lớn hơn 0,
chưa chọn hình thức thì không được xác nhận. Đóng góp tự nguyện có thể
được ghi chung trên phiếu.
Để in, mở menu
"Phiếu thu", chọn phiếu còn hiệu lực có tiền, xem trước rồi chọn máy in.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Test tự động |
|---|---|---|---|---|---|---|
| TK-01 | Thu tất cả | Hộ có hai khoản nợ | Chọn hộ, bấm "Thu tất cả khoản còn nợ", xác nhận | Một phiếu hai dòng, tổng đúng và hết nợ | AC-033, AC-035 | `PhieuThuDaoJdbcIT.ac033_thuTatCaMotPhieuVaCapNhatCongNo` |
| TK-02 | Thu một phần | Hộ có hai khoản nợ | Chỉ chọn một khoản, xác nhận | Phiếu chỉ có khoản đã chọn; khoản kia còn nợ | AC-034 | `PhieuThuDaoJdbcIT.ac034_chiThuKhoanDuocChon` |
| TK-03 | Công nợ vừa bị sửa | Số tiền trên màn hình cũ | Máy khác sửa khoản rồi xác nhận thu | Từ chối phiếu, không cấp số biên lai | Giả định 34 | `PhieuThuDaoJdbcIT.khoanNoVuaSuaThiTuChoiVaKhongCapSoBienLai` |
| TK-04 | Gộp khoản bắt buộc và quỹ | Có nợ và quỹ đang mở | Chọn khoản nợ, nhập đóng góp, xác nhận | Một phiếu có hai dòng, tổng đúng | AC-033, AC-035 | `PhieuThuDaoJdbcIT.ac033_gopKhoanBatBuocVaDongGopCungPhieu` |
| TK-05 | Hai máy thu cùng khoản | Hai yêu cầu cho cùng khoản nợ | Xác nhận gần như đồng thời | Chỉ một phiếu được lưu | AC-033 | `PhieuThuDaoJdbcIT.haiMayThuCungKhoanChiMotPhieuDuocLap` |
| TK-06 | Chuyển khoản và truy vết người thu, thời điểm | Một khoản/quỹ thu 25.000 đ; chọn Chuyển khoản; đăng nhập thủ quỹ | Xác nhận thu | Phiếu lưu `CHUYEN_KHOAN`, đúng tài khoản người thu; thời điểm trong DB trùng thời điểm máy chủ trả về trên phiếu | AC-036, AC-037 | `PhieuThuDaoJdbcIT.ac036_ac037_luuChuyenKhoanNguoiThuVaThoiDiemMayChu` |
| TK-07 | Có tiền nhưng bỏ trống hình thức | Tổng tiền 1 đ; không chọn hình thức | Xác nhận thu | Báo "Vui lòng chọn hình thức thanh toán."; không lập phiếu | AC-038 | `PhieuThuServiceTest.k7_coTienMaChuaChonHinhThucBiTuChoi` |
| TK-08 | In biên lai lần đầu | Phiếu còn hiệu lực, tổng lớn hơn 0 | Mở Phiếu thu, chọn phiếu, xem trước, chọn máy in và in | Biên lai có số, căn hộ, khoản, tổng bằng số và chữ, ngày thu, người nộp, người thu, chỗ ký; số lần in tăng lên 1 | AC-039 | `PhieuThuDaoJdbcIT.ac039_ac040_docDuLieuBienLaiVaDemSoLanIn`; `SoTienBangChuTest` |
| TK-09 | In lại biên lai | Phiếu đã in ít nhất một lần | Chọn phiếu và xem trước / in lại | Bản xem trước và bản in ghi "BẢN IN LẠI" cạnh tiêu đề, phiếu 7 khoản vẫn một trang; số lần in tăng thêm 1 | AC-040 | `PhieuThuDaoJdbcIT.ac039_ac040_docDuLieuBienLaiVaDemSoLanIn`; kiểm tra máy in thủ công |
| TK-10 | Phiếu 0 đồng | Chọn phiếu không thu tiền | Mở danh sách phiếu thu | Không thể chọn nút in; nghiệp vụ cũng từ chối in | Giả định 30 | `BienLaiServiceTest.chiChoInPhieuCoTienKeCaDaHuy`; `PhieuThuDaoJdbcIT.phieuKhongThuTienKhongDuocGhiNhanIn` |
| TK-11 | In biên lai ngay sau khi lập phiếu | Phiếu 25.000 đ ở tab Thu khoản bắt buộc; phiếu 25.000 đ và phiếu 0 đ ở tab Đóng góp tự nguyện | Lập từng phiếu, xem câu báo; có nút thì bấm "In biên lai" | Phiếu có tiền: nút cạnh câu báo, mở hộp xem trước của đúng phiếu vừa lập. Phiếu 0 đ: không có nút. Lập phiếu lỗi hoặc nhập lại: nút mất | AC-039; giả định 30 | `BienLaiServiceTest.chiPhieuCoThuTienMoiCoBienLai`; bước mở hộp chạy tay |
| TK-12 | Đối chiếu quỹ theo tháng | Trong tháng: phiếu gộp phí chung cư và thu hộ trả tiền mặt, phiếu chuyển khoản, phiếu 0 đ, phiếu đã hủy; tháng sau có phiếu khác | Báo cáo thu, chọn tháng; xuất Excel | Tiền mặt + Chuyển khoản = Tổng đã nhận = tiền chung cư + tiền thu hộ; phiếu đã hủy, phiếu tháng khác không tính; tệp có mục "Đối chiếu quỹ" cùng số | AC-050, AC-118 | `BaoCaoThuServiceTest.doiChieuQuyBangTienChungCuCongThuHoKeCaPhieuGopVaPhieu0Dong`, `thangChiCoPhieu0DongThiDoiChieuQuyBang0`; `ThuHoTachSoThuIT.doiChieuQuyKhopTienChungCuCongThuHo`, `ac050_ac118_baoCaoThuTuMySqlRaTepExcelDungTongVaTachThuHo` |
| TK-13 | Biên lai nhiều khoản | Phiếu 2, 7, 8, 9, 10 khoản | In ra Microsoft Print to PDF, khổ A5 | Chỗ ký cao hơn 2 cm. Tới 7 khoản: một trang. Từ 8 khoản: hai trang, trang cuối có ít nhất một khoản đi cùng tổng và chỗ ký | AC-039 | `ChiaTrangTest.moiSoDongTrangCuoiDeuCoDongDiCungTong`, `trangCuoiVuaDayThiDongCuoiDiCungTong`; `InBienLaiTest.choKyCaoItNhatHaiXentimet`; bản in kiểm tay |
| TK-14 | Mất kết nối MySQL khi đang dùng | Tắt MySQL | Mở Báo cáo thu, Hộ gia đình; bật lại MySQL rồi thử lại | Câu báo màu đỏ trên màn, ghi "rồi thử lại"; bật lại thì dùng tiếp được | – | `LoiCsdlTest.loiCauHinhKhongBaoThuLai`, `LoiCsdlTest.mayChuChuaChay`; chạy tay |
| TK-15 | Form thêm thu gọn, báo lỗi dưới ô | Cửa sổ 1120×645 | Mở Hộ gia đình, Nhân khẩu, Danh mục khoản thu; bấm nút thêm; lưu khi để trống; bấm Sửa rồi Hủy | Thấy ngay danh sách; form mở khi thêm hoặc sửa. Ở Hộ gia đình, Nhân khẩu, mọi ô sai viền đỏ, có câu báo dưới ô, con trỏ ở ô sai đầu tiên; hủy thì form thu lại | AC-003 | `EnterTrongFormTest.moManThayDanhSachFormThuGonSan`, `HoGiaDinhServiceTest.moiOSaiCoCauBaoRieng`, `NhanKhauServiceTest.moiOSaiCoCauBaoRieng`; chạy tay |
| TK-16 | Bảng và thẻ ở cửa sổ nhỏ nhất | Cửa sổ 1120×645; tổng thu 999.999.999 đ | Mở Trang chính, Nhật ký, Báo cáo thu; xếp lần lượt từng cột ở Hộ gia đình | Thẻ đủ chữ; đọc đủ Nội dung thay đổi và giờ thu; tiêu đề không bị mũi tên che, bảng không rộng dần | – | `BangDungChungTest.oTrongGhiGachNgang`; chạy tay |
| TK-17 | Thông báo phí hộ nợ nhiều tháng | Hộ nợ 6 khoản tháng trước và 3 khoản tháng này, có thu hộ | In ra Microsoft Print to PDF, khổ A4 | Đầu trang 1 ghi "Tổng phải nộp"; vừa một trang; khoản thu hộ ghi "Theo hóa đơn của nhà cung cấp" | – | `ThongBaoPhiControllerTest`; bản in kiểm tay |
| TK-18 | Hỏi trước khi chốt bù | Tháng đã chốt, tháng cũ chưa chốt, tháng này | Bấm Chốt công nợ, đọc hộp hỏi | Đã chốt: chỉ thêm khoản còn thiếu, giữ nguyên khoản đã có. Tháng cũ: khoản mới tính theo đơn giá hiện nay | AC-028 | `ChotCongNoControllerTest.hoiChotBuNoiRoChiThemKhoanThieuVaDonGia` |
| TK-19 | Đổi chủ hộ cho người chưa đủ 18 tuổi | Hộ 3 người, có con 16 tuổi | Để trống quan hệ rồi lưu; chọn quan hệ rồi lưu | Thiếu quan hệ thì báo dưới ô; hỏi lại vì chưa đủ 18 tuổi, "Vẫn lưu" thì lưu; xong nhắc xem lại quan hệ của thành viên khác | AC-073 | `DoiChuHoTest`; chạy tay |

Để hủy phiếu lập nhầm, mở menu "Phiếu thu", chọn phiếu, bấm "Hủy phiếu",
nhập lý do rồi xác nhận.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Test tự động |
|---|---|---|---|---|---|---|
| HP-01 | Hủy phiếu trong ngày | Phiếu vừa lập có khoản bắt buộc và quỹ | Chọn phiếu, "Hủy phiếu", nhập lý do, "Tiếp tục", "Hủy phiếu" | Báo "Đã hủy phiếu …"; trạng thái "Đã hủy"; tra cứu phí hiện lại khoản nợ, tổng thu tháng giảm, đóng góp không còn tính | AC-041 | `PhieuThuHuyIT.ac041_huyThiCongNoVaSoLieuThuTroLaiNhuChuaThu` |
| HP-02 | Thiếu lý do hoặc không xác nhận | Lý do để trống | Bấm "Tiếp tục"; sau đó nhập lý do rồi bấm "Quay lại" | Báo "Vui lòng nhập lý do hủy phiếu."; bấm "Quay lại" thì phiếu giữ nguyên | AC-041 | `PhieuThuServiceTest.us014_thieuLyDoHoacQuaDaiThiKhongHuy`; bước xác nhận chạy tay |
| HP-03 | Phiếu ngày trước | Phiếu lập hôm qua; đăng nhập Quản trị viên | Chọn phiếu trong danh sách | Nút "Hủy phiếu" mờ, dưới bảng ghi "phiếu không lập trong hôm nay"; nghiệp vụ cũng từ chối | AC-042 | `PhieuThuHuyIT.ac042_phieuNgayTruocKhongHuyDuocKeCaQuanTri` |
| HP-04 | Lưu vết phiếu hủy | Phiếu đã hủy ở HP-01 | Chọn phiếu trong danh sách | Dòng dưới bảng ghi người hủy, thời điểm, lý do; phiếu vẫn còn, giữ số biên lai | AC-043 | `PhieuThuHuyIT.ac043_phieuHuyConNguyenKemNguoiHuyThoiDiemLyDoVaNhatKy` |
| HP-05 | Biên lai phiếu đã hủy | Phiếu đã hủy | "Xem trước / In biên lai" | Có chữ "ĐÃ HỦY", người hủy và lý do; in nhiều trang thì trang nào cũng có "ĐÃ HỦY" | AC-043 | `BienLaiServiceTest.chiChoInPhieuCoTienKeCaDaHuy`; bản in chạy tay |
| HP-06 | Hủy lần hai | Phiếu đã hủy | Chọn phiếu | Nút "Hủy phiếu" tắt; nghiệp vụ cũng từ chối | AC-041 | `PhieuThuHuyIT.khongHuyDuocPhieuDaHuy`, `haiMayCungHuyChiMotMayThanhCong` |
| HP-07 | Thủ quỹ hủy phiếu người khác | Phiếu do Quản trị viên lập; đăng nhập Thủ quỹ | Chọn phiếu trong danh sách | Nút "Hủy phiếu" mờ, dưới bảng ghi phiếu do người khác lập; nghiệp vụ cũng từ chối | Giả định 28 | `PhieuThuHuyIT.thuQuyKhongHuyDuocPhieuNguoiKhacLap`; `BienLaiServiceTest.lyDoKhongHuyTheoNgayVaNguoiLap` |
| HP-08 | Tài khoản vừa bị khóa | Khóa tài khoản đang mở màn Phiếu thu | Hủy như HP-01 | Không hủy, đưa về màn đăng nhập | Giả định 17 | `PhieuThuHuyIT.taiKhoanBiKhoaKhongHuyDuoc`, `loiGhiNhatKyThiHoanTacCaGiaoDich` |
| HP-09 | Tìm phiếu | Có nhiều phiếu | Gõ một phần số biên lai hoặc mã căn hộ vào ô tìm | Bảng chỉ còn phiếu khớp; xóa ô tìm thì hiện lại đủ | Không có AC (khung Figma 19) | `TraCuuDayDuIT.phieuThuLocTheoThangTrangThaiHinhThucVaSoBienLai` |

| Ô / điều kiện | Lớp | Mô tả lớp | Hợp lệ |
|---|---|---|---|
| Hộ | O1 | Hộ đang ở, đã chọn | Có |
| | O2 | Chưa chọn hộ | Không |
| | O3 | Hộ đã chuyển đi | Không (không có trong danh sách; nếu cố ghi thì bị từ chối, giả định 39) |
| Số tiền một quỹ | S1 | Số nguyên đồng từ 1 đến 999.999.999.999, được viết dấu chấm hàng nghìn (vd `50.000`) | Có |
| | S2 | 0 khi hộ chưa có lần ghi nào cho quỹ | Có, là "không đóng" |
| | S3 | 0 khi hộ đã có lần ghi cho quỹ | Không (giả định 29) |
| | S4 | Để trống | Bỏ qua quỹ đó |
| | S5 | Có dấu trừ, dấu phẩy, chữ, khoảng trắng giữa số, phần lẻ sau dấu chấm (`10.5`), nhóm sau dấu chấm không đủ 3 chữ số (`1.25.000`), hoặc từ 13 chữ số | Không |
| Số quỹ được nhập | Q1 | Một quỹ | Có |
| | Q2 | Nhiều quỹ | Có, mỗi quỹ một dòng của cùng một phiếu |
| | Q3 | Không quỹ nào | Không |
| Hình thức thanh toán | P1 | Đã chọn khi tổng lớn hơn 0 | Có |
| | P2 | Chưa chọn khi tổng lớn hơn 0 | Không |
| | P3 | Tổng bằng 0 (có chọn hay không) | Có, phiếu "không thu tiền" |
| Họ tên người nộp | U1 | Trống hoặc tối đa 100 ký tự | Có |
| | U2 | Trên 100 ký tự | Không |

| Biên | Giá trị thử | Kết quả |
|---|---|---|
| Số tiền nhỏ nhất có thu tiền | 1 đ | Lưu, cần hình thức thanh toán |
| Số tiền 0 | 0 đ | Lưu là "Không đóng", không cần hình thức |
| Số dưới 0 | −1 | Bị chặn |
| Độ dài số | `999.999.999.999` (12 chữ số); `1.000.000.000.000` (13 chữ số) | 12 chữ số đọc được; 13 chữ số bị chặn |
| Họ tên người nộp | 100; 101 ký tự | 100 lưu được; 101 bị chặn |
| Ghi chú | 255; 256 ký tự | 255 lưu được; 256 bị chặn |

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | Lớp phủ | AC | Test tự động |
|---|---|---|---|---|---|---|---|
| NT-01 | Đóng một quỹ | Hộ A0601; "Quỹ vì người nghèo" 50.000; Tiền mặt | 1. Đăng nhập Thủ quỹ. 2. Thu phí, tab Đóng góp tự nguyện. 3. Chọn hộ, nhập số tiền, chọn hình thức. 4. Bấm "Lưu đóng góp" | Hiện "Đã lưu phiếu PT-2026-00001 cho hộ A0601, tổng 50.000 đ."; cột "Đã ghi" của quỹ đổi thành "Đã đóng" | O1, S1, Q1, P1 | AC-022 | `PhieuThuServiceTest.k11_ac022_dongGop1dCoHinhThucLaHopLe`; `DongGopServiceTest.ac024_nhieuQuyLuuRiengTungDongTrongMotPhieu` |
| NT-02 | Nhiều quỹ một lần | Quỹ vì người nghèo 50.000; Quỹ biển đảo 50.000 | Như NT-01 | Một phiếu, tổng 100.000 đ; mỗi quỹ một dòng riêng; hai quỹ đều "Đã đóng" | Q2 | AC-024 | `DongGopServiceTest.ac024_nhieuQuyLuuRiengTungDongTrongMotPhieu`; `PhieuThuDaoJdbcIT.ac024_nhieuQuyMotPhieuLuuRiengTungDong` |
| NT-03 | Hộ không đóng | Quỹ biển đảo 0; không chọn hình thức | Như NT-01 | Hiện "Đã lưu phiếu PT-… cho hộ A0601, không thu tiền."; cột "Đã đóng góp trước đó" hiện "Không đóng góp", khác quỹ chưa ghi vẫn là "Chưa đóng góp" | S2, P3 | AC-023 | `DongGopServiceTest.ac023_ghi0dLaKhongDongVaKhongCanHinhThuc`; `PhieuThuDaoJdbcIT.ac023_phieuChi0dLaKhongDongVaKhongThuTien`; `PhieuThuServiceTest.k10_phieuToan0dThiBoHinhThucThanhToan` |
| NT-04 | Ghi 0 cho quỹ đã có lần ghi | Sau NT-01, nhập 0 cho Quỹ vì người nghèo | Như NT-01 | Hiện "Hộ đã có lần ghi cho Quỹ vì người nghèo … nên không thể ghi 0 đ."; không lập phiếu | S3 | AC-023 | `DongGopServiceTest.giaDinh29_khongGhi0dChoQuyDaCoLanGhi` |
| NT-05 | Chưa chọn hộ | Không chọn hộ, đã nhập tiền quỹ | Bấm "Lưu đóng góp" | Hiện "Vui lòng chọn hộ gia đình." | O2 | AC-022 | `DongGopServiceTest.thieuDuLieuBiTuChoiTruocKhiGhi`; `PhieuThuServiceTest.k1_chuaChonHoBiTuChoi` |
| NT-06 | Không nhập quỹ nào | Mọi ô số tiền trống | Như NT-01 | Hiện "Vui lòng nhập số tiền cho ít nhất một quỹ. Ghi 0 nếu hộ không đóng góp." | Q3, S4 | AC-022 | `DongGopServiceTest.thieuDuLieuBiTuChoiTruocKhiGhi` |
| NT-07 | Số tiền sai dạng | `-1`; `50,5`; `50 000`; `10.5`; `1.25.000`; `năm mươi nghìn`; `1.000.000.000.000` | Như NT-01 | Mọi ô sai bị viền đỏ, dưới ô hiện "Số tiền ghi theo đồng, ví dụ 10.500 hoặc 10500."; con trỏ về ô sai đầu tiên; không lập phiếu | S5 | AC-022 | `DongGopControllerTest.soAmChuVaDauPhayBiTuChoi`, `phanLeSauDauChamBiTuChoi`, `bienMuoiHaiChuSo`; `SoTienTest` |
| NT-08 | Số tiền có dấu chấm hàng nghìn | `50.000`; `999.999.999.999` | Như NT-01 | Lưu đúng 50.000 đ; số 12 chữ số đọc được | S1 (biên) | AC-022 | `DongGopControllerTest.soNguyenCoDauChamNganCachHangNghin`, `bienMuoiHaiChuSo` |
| NT-09 | Có tiền mà chưa chọn hình thức | 1 đ; không chọn hình thức | Như NT-01 | Hiện "Vui lòng chọn hình thức thanh toán." | S1, P2 | AC-022 (AC-038) | `PhieuThuServiceTest.k7_coTienMaChuaChonHinhThucBiTuChoi` |
| NT-10 | Họ và tên người nộp, ghi chú | Người nộp 100 / 101 ký tự; ghi chú 255 / 256 ký tự | Như NT-01 | 100 và 255 lưu được; 101: "Họ và tên người nộp tối đa 100 ký tự."; 256: "Ghi chú tối đa 255 ký tự." | U1, U2 | Giả định 49 | `PhieuThuServiceTest.k8_bienDoDaiHoTenNguoiNop`, `k9_bienDoDaiGhiChu` |
| NT-11 | Quỹ vừa hết hạn khi đang nhập | Quỹ đóng ở máy khác trước khi bấm lưu | Như NT-01 | Hiện "Quỹ được chọn không còn mở. Vui lòng bấm “Tải lại” rồi chọn lại." | – | AC-022 | `DongGopServiceTest.quyKhongConMoBiTuChoi` |
| NT-12 | Hộ đã chuyển đi | Hộ đã đánh dấu chuyển đi | Mở danh sách hộ của tab | Hộ không có trong danh sách; nếu dữ liệu cũ vẫn gửi xuống thì bị từ chối với "Hộ đã chuyển đi, chỉ thu các khoản còn nợ." | O3 | Giả định 39 | `PhieuThuDaoJdbcIT.giaDinh39_hoDaChuyenDiKhongGhiDongGop` |
| NT-13 | Số biên lai liên tục | Lập ba phiếu liên tiếp, một lần lỗi giữa chừng | Như NT-01 | Số biên lai tăng 1 mỗi phiếu, không nhảy số khi một lần lưu bị lỗi | – | Giả định 31 | `PhieuThuDaoJdbcIT.soBienLaiLienTucVaKhongTangKhiHoanTac` |
| NT-14 | Người thu là người đăng nhập | Đăng nhập `thuquy01` | Như NT-01 | Phiếu ghi người thu là tài khoản đang đăng nhập | – | AC-037 | `PhieuThuServiceTest.ac037_nguoiThuLaNguoiDangDangNhap`; `DongGopServiceTest.quanTriVienCungGhiDuoc` |
| NT-15 | Mất mạng sau khi máy chủ đã lưu | Đứt kết nối ngay sau lệnh commit; phiếu khoản bắt buộc, đóng góp, gộp cả hai | Như NT-01, bấm lưu ba lần khi mạng chưa có rồi có lại | Kiểm được ngay thì báo đã lưu. Chưa kiểm được thì báo "Chưa rõ phiếu PT-… đã lưu hay chưa"; có mạng, bấm lại báo "đã được lưu từ lần trước. Không lập thêm phiếu."; CSDL có đúng 1 phiếu, bộ đếm là 1 | – | Giả định 76 | `PhieuThuDutMangIT.dutSauCommitMaKiemDuocThiBaoThanhCong`, `dutSauCommitBamLaiHaiLanVanMotPhieu`, `chuyenTabBamLuuVanKiemPhieuTruoc` |
| NT-16 | Mất mạng trước khi máy chủ lưu | Đứt lúc đang ghi hoặc lệnh commit không tới máy chủ | Như NT-15 | Báo "Phiếu chưa lưu"; bấm lại lập đúng 1 phiếu, số biên lai không nhảy | – | Giả định 76 | `PhieuThuDutMangIT.commitKhongToiMayChuThiBaoChuaLuuVaBamLaiDuoc`, `commitKhongToiMayChuBamLaiHaiLanVanMotPhieu`, `dutKhiDangGhiThiChacChanChuaLuu`, `soDaCapChoPhieuKhacThiKhongNhanNham` |
| NT-17 | Câu báo khi đang thu tiền | Mọi loại lỗi CSDL | – | Câu đầu nói phiếu đã lưu, chưa lưu hay chưa rõ; không có chữ MySQL, config | – | Giả định 76 | `CauBaoThuPhiTest` |
| NT-18 | Quên chọn hình thức thanh toán | Có khoản hoặc quỹ, chưa chọn hình thức; tab Thu khoản và tab Đóng góp | Bấm lưu ở cửa sổ 1120×645 | Câu báo ngay dưới ô, ô viền đỏ và nằm trong màn; chọn xong thì câu báo mất | – | AC-038 | Chạy tay |
| NT-19 | Hộ cạnh tổng tiền | Hộ A0101 | Chọn hộ ở từng tab | Khung xác nhận ghi "Hộ A0101 – (tên chủ hộ)" cạnh tổng; chưa chọn hộ thì ghi "Chưa chọn hộ" | – | – | `CauBaoThuPhiTest.ghiHoCanhTongTien`; chạy tay |
| NT-20 | Để trống Người nộp | Ô trống hoặc chỉ có dấu cách; sau đó đổi tên chủ hộ | Lưu phiếu, xem biên lai | Phiếu lưu tên chủ hộ lúc thu, đổi chủ hộ sau đó thì phiếu không đổi | – | Giả định 49 | `PhieuThuDaoJdbcIT.giaDinh49_deTrongNguoiNopThiLuuTenChuHoLucThu` |
| NT-21 | Cột ngày giờ | Chuỗi ngày giờ dài nhất theo phông của ứng dụng | Mở Phiếu thu, Báo cáo thu, Nhật ký ở hai cỡ cửa sổ | Thấy đủ giờ phút, không có "…" | – | – | `CotNgayGioTest`; chạy tay |
| NT-22 | Tải lại khi còn phiếu chưa rõ | Đã có câu "Chưa rõ phiếu PT-…" | Bấm "Tải lại" lúc chưa có mạng, rồi khi đã có mạng; đổi hộ | Câu "Đừng thu tiền lần nữa" vẫn còn; chỉ mất khi phiếu đã được kiểm xong | – | Giả định 76 | `CauBaoThuPhiTest.conPhieuChuaRoThiDocHongVanDanDungThuLai`; chạy tay |

Nhận xét: mọi lớp và biên của tab Đóng góp tự nguyện đều có test tự động.
Cột "Đã đóng góp trước đó" hiện nhãn bo tròn ("Chưa đóng góp", "Không đóng
góp", "Đã đóng góp"; trong ảnh cũ là "Đã ghi", "Chưa thu", "Không đóng") nên
màu nhãn được kiểm thủ công; ảnh ở
`docs/design/anh/giao-dien-figma/sau-thu-phi-1120x645.png`.

### 3.4. Sửa số tiền phải nộp (US-008)

Quản trị viên hoặc Thủ quỹ mở màn Chốt công nợ, chọn một khoản phải nộp
trong bảng, bấm "Sửa số tiền". Hộp thoại hiện số tiền ban đầu (lúc chốt), số
tiền hiện tại, ô "Số tiền mới (đ)" và ô ghi chú. Số tiền ban đầu luôn giữ
nguyên; 0 đ nghĩa là hộ được miễn khoản đó (giả định 33). Khoản đã có
thanh toán thì không sửa được: bấm "Sửa số tiền" thì hộp thoại không mở,
hệ thống nêu số biên lai và yêu cầu hủy phiếu thu trước; hủy phiếu xong
(US-014) thì sửa lại được (AC-026). Số mới nhỏ hơn số đang lưu thì phải ghi
lý do, nhãn ô ghi chú có dấu * (giả định 74).

Ô "Số tiền mới" đọc như mọi ô tiền khác (`SoTien`): số nguyên đồng, dấu
chấm ngăn cách phải đúng nhóm 3 chữ số hoặc viết liền, tối đa 12 chữ số.

| Ô / điều kiện | Lớp | Mô tả lớp | Hợp lệ |
|---|---|---|---|
| Số tiền mới | M1 | Số nguyên đồng từ 1 đến 999.999.999.999, viết `300.000` hoặc `300000` | Có |
| | M2 | 0 | Có, là miễn đóng |
| | M3 | Để trống | Không |
| | M4 | Có dấu trừ | Không |
| | M5 | Phần lẻ sau dấu chấm (`10.5`), khoảng trắng giữa số (`300 000`), dấu phẩy (`10,5`), nhóm sau dấu chấm không đủ 3 chữ số, chữ | Không |
| | M6 | Từ 13 chữ số | Không |
| Ghi chú | G1 | Trống (khi không giảm tiền) hoặc tối đa 200 ký tự | Có |
| | G2 | Trên 200 ký tự | Không |
| | G3 | Trống trong khi số tiền mới nhỏ hơn số đang lưu | Không |

| Biên | Giá trị thử | Kết quả |
|---|---|---|
| Số nhỏ nhất | 0 đ | Lưu, khoản thành 0 đ |
| Dưới 0 | −1 | Bị chặn |
| Độ dài số | `999.999.999.999` (12 chữ số); `1.000.000.000.000` (13 chữ số) | 12 chữ số lưu được; 13 chữ số bị chặn |
| Ghi chú | 200; 201 ký tự | 200 lưu được; 201 bị chặn |

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | Lớp phủ | AC | Test tự động |
|---|---|---|---|---|---|---|---|
| ST-01 | Sửa số tiền hợp lệ | Khoản "Phí dịch vụ" hộ A-101 tháng 11/2026; số tiền mới `300.000` | 1. Đăng nhập Thủ quỹ. 2. Chốt công nợ, chọn tháng, chọn dòng. 3. Bấm "Sửa số tiền", nhập số, bấm lưu | Hiện "Đã cập nhật Phí dịch vụ hộ A-101 thành 300.000 đ."; cột Tiền gốc giữ nguyên | M1, G1 | AC-025 | `ChotCongNoServiceTest.ac025_suaSoTienLuuGiaTriMoiVaGiuSoTienGoc`; `ChotCongNoIT.ac025_suaSoTienGiuSoTienGocVaGhiNhatKy`; `ChotCongNoControllerTest.soHopLeKhongBaoLoi` |
| ST-02 | Miễn đóng | Số tiền mới `0` | Như ST-01 | Khoản thành 0 đ, không còn tính là nợ | M2 | AC-025, giả định 33 | `ChotCongNoServiceTest.giaDinh33_suaVe0dVaSuaLaiLonHon0d` |
| ST-03 | Để trống | Xóa trắng ô | Như ST-01 | Dưới ô hiện "Vui lòng nhập số tiền mới."; hộp thoại không đóng, không lưu | M3 | AC-025 | `ChotCongNoControllerTest.trongBaoNhapSoTien` |
| ST-04 | Số âm | `-1`; `-300.000` | Như ST-01 | Dưới ô hiện "Số tiền phải nộp không được âm."; không lưu | M4 | AC-025 | `ChotCongNoControllerTest.soAmBaoKhongDuocAm`; `ChotCongNoServiceTest.suaSoTienKhongHopLeBiTuChoi` |
| ST-05 | Phần lẻ sau dấu chấm | `10.5` | Như ST-01 | Dưới ô hiện "Số tiền ghi theo đồng, ví dụ 10.500 hoặc 10500."; không lưu (trước đây lưu thành 105 đ) | M5 | AC-025 | `ChotCongNoControllerTest.phanLeSauDauChamBaoSaiDinhDang` |
| ST-06 | Khoảng trắng giữa số, dấu phẩy, chữ | `300 000`; `10,5`; `abc` | Như ST-01 | Như ST-05 | M5 | AC-025 | `ChotCongNoControllerTest.khoangTrangGiuaSoBaoSaiDinhDang`, `dauPhayVaChuBaoSaiDinhDang`; `SoTienTest` |
| ST-07 | Quá 12 chữ số | `1.000.000.000.000`; `1000000000000` | Như ST-01 | Như ST-05 | M6 | AC-025 | `ChotCongNoControllerTest.quaMuoiHaiChuSoBaoSaiDinhDang`; `SoTienTest.toiDaMuoiHaiChuSo` |
| ST-08 | Ghi chú quá dài | Ghi chú 201 ký tự | Như ST-01 | Dưới ô ghi chú hiện "Ghi chú tối đa 200 ký tự."; không lưu | G2 | AC-025 | `ChotCongNoServiceTest.suaSoTienKhongHopLeBiTuChoi` |
| ST-09 | Lỗi ghi nhật ký | Nhật ký không ghi được | Như ST-01 | Số tiền giữ giá trị cũ, không có dòng nhật ký | – | TS-002 | `ChotCongNoIT.suaSoTienGhiNhatKyLoiThiRollback` |
| ST-10 | Khoản đã có thanh toán | Khoản "Phí dịch vụ" hộ A-101 tháng 11/2026 đã thu bằng một phiếu thu chưa hủy | 1. Đăng nhập Thủ quỹ. 2. Thu phí khoản đó (lập phiếu). 3. Chốt công nợ, chọn tháng, chọn dòng của khoản đó. 4. Bấm "Sửa số tiền" | Hộp thoại không mở; hiện "Khoản này đã thu ở phiếu PT-… nên không thể sửa. Vui lòng hủy phiếu thu trước."; số tiền giữ nguyên | – | AC-026 | `ChotCongNoServiceTest.ac026_khoanDaCoThanhToanBiTuChoiVaYeuCauHuyPhieuTruoc`; `ChotCongNoIT.ac026_khoanDaCoPhieuThuBiChanVaHuyPhieuXongDuocSua` |
| ST-11 | Sửa sau khi hủy phiếu | Phiếu ở ST-10 hủy trong ngày, kèm lý do; số tiền mới `300.000` | 1. Hủy phiếu ở màn Phiếu thu (US-014). 2. Làm lại bước 3, 4 của ST-10, nhập số, bấm lưu | Hộp thoại mở; lưu được, hiện như ST-01 | M1, G1 | AC-026 | `ChotCongNoServiceTest.ac026_sauKhiHuyPhieuThuDuocSuaLai`; `ChotCongNoIT.ac026_khoanDaCoPhieuThuBiChanVaHuyPhieuXongDuocSua` |
| ST-12 | Giảm tiền thiếu lý do | Khoản 362.500 đ; số tiền mới `362.499`; ghi chú trống hoặc toàn dấu cách | Như ST-01 | Nhãn ô thành "Ghi chú / lý do *"; dưới ô hiện "Vui lòng ghi lý do khi giảm số tiền phải nộp."; không lưu, không ghi nhật ký | G3 | Giả định 74 | `ChotCongNoServiceTest.giaDinh74_giamTienPhaiGhiLyDo`; `ChotCongNoIT.giaDinh74_giamTienThieuLyDoThiKhongGhiGi` |
| ST-13 | Lưu khi không đổi gì | Giữ nguyên số tiền, ghi chú | Như ST-01 | Hiện "Chưa có thay đổi nào để lưu."; không ghi CSDL, không có dòng nhật ký | M1, G1 | Giả định 74 | `ChotCongNoServiceTest.chiDoiGhiChuThiNhatKyKhongGhiSuaSoTien`; `ChotCongNoControllerTest.khongDoiKhiSoTienVaGhiChuNhuCu` |

Nhận xét: mọi lớp và biên của ô "Số tiền mới" có test tự động. ST-05 –
ST-07 là lỗi tìm thấy sau khi gộp Sprint 3: ô này từng bỏ mọi dấu chấm và
không giới hạn số chữ số, nay dùng chung cách đọc với các ô tiền khác.
ST-10, ST-11 (AC-026) có test tự động ở tầng nghiệp vụ và trên MySQL; việc
hộp thoại không mở kiểm tay, đã chạy ở UAT, bước F19
([uat-lan-2.md](uat-lan-2.md)).

### 3.5. Sửa hộ gia đình (US-028)

Mục 3.5 – 3.9 viết trước khi làm code. Cột "Kết quả" điền test tự động và
kết quả kiểm thử tay ở Pull Request của từng story.

Các bước chung: đăng nhập Quản trị viên, mở Hộ gia đình, chọn hộ A1205
đang ở, bấm "Sửa thông tin hộ" (hoặc nhấp đúp dòng), sửa ô nêu ở cột dữ liệu vào, lưu.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| SH-01 | Sửa thông tin hợp lệ | Loại căn hộ Penthouse, tầng 13, diện tích 80,5, số điện thoại mới, ngày chuyển đến lùi 1 ngày | Như trên | Form sửa điền sẵn dữ liệu cũ, mã căn hộ không sửa được; lưu xong danh sách hiện thông tin mới | AC-080 | Đạt (12/12) |
| SH-02 | Bỏ trống trường bắt buộc | Xóa trắng tầng, diện tích, ngày chuyển đến | Như trên | Báo đúng các trường còn thiếu, form giữ nguyên chế độ sửa, không lưu | AC-081 | Đạt (12/12) |
| SH-03 | Giá trị biên của tầng | 0; 1; 30; 31 | Như trên | 1 và 30 lưu được; 0 và 31 báo lỗi ở tầng | AC-081 | Đạt (12/12) |
| SH-04 | Diện tích không hợp lệ | 0; −5; chữ | Như trên | Báo lỗi ở diện tích, không lưu | AC-081 | Đạt (12/12) |
| SH-05 | Sửa diện tích hộ đã chốt công nợ | Diện tích khác giá trị cũ | Như trên, bấm đồng ý ở hộp xác nhận | Hộp xác nhận nêu tháng chốt gần nhất và việc tháng đã chốt giữ nguyên; lưu xong số tiền ở Chốt công nợ không đổi | AC-082 | Đạt (12/12) |
| SH-06 | Không đồng ý ở hộp xác nhận | Như SH-05 | Bấm hủy ở hộp xác nhận | Hộ giữ diện tích cũ, không có dòng nhật ký | AC-082, AC-083 | Đạt (12/12) |
| SH-07 | Ghi nhật ký | Đổi hai trường | Như trên, rồi mở Nhật ký | Một dòng "Sửa hộ" có giá trị cũ và mới của đúng hai trường | AC-083 | Đạt (12/12) |
| SH-08 | Lỗi giữa chừng | Giả lập lỗi khi ghi nhật ký | Lưu | Hộ giữ thông tin cũ, không có dòng nhật ký | AC-083 | Đạt (12/12) |
| SH-09 | Không có thay đổi | Không sửa gì | Lưu | Báo "Chưa có thay đổi", không ghi nhật ký | AC-083 | Đạt (12/12) |
| SH-10 | Hộ đã chuyển đi | Bật "Hiện cả hộ đã chuyển đi", chọn hộ đã chuyển đi | Xem nút "Sửa thông tin hộ" | Nút tắt; gọi thẳng nghiệp vụ cũng bị từ chối | AC-080, giả định 53 | Đạt (12/12) |
| SH-11 | Sửa ngày chuyển đến | Ngày chuyển đến lùi 5 ngày; hộ có một người vào sau | Như trên, rồi mở Lịch sử biến động của hộ ở màn Nhân khẩu | Dòng "Chuyển đến" của người đến cùng hộ mang ngày mới; người vào sau giữ ngày cũ; không có dòng mới; Nhật ký có ngày cũ và mới | AC-080, giả định 60 | Đạt (12/12) |

### 3.6. Sửa nhân khẩu (US-029)

Các bước chung: đăng nhập Quản trị viên, mở Nhân khẩu, chọn hộ, chọn một
người đang ở, bấm "Sửa thông tin" (hoặc nhấp đúp dòng), sửa, lưu.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| SN-01 | Sửa họ tên sai chính tả | Họ tên của chủ hộ | Như trên; mở Hộ gia đình, Thu phí, Thông báo phí, Báo cáo nhân khẩu | Mọi màn hiện tên mới | AC-084 | Đạt (22/12): [Nhân khẩu](anh/bo-sung/sn-01-nhan-khau.png), [Hộ gia đình](anh/bo-sung/sn-01-ho-gia-dinh.png), [Thu phí](anh/bo-sung/sn-01-thu-phi.png), [Thông báo phí](anh/bo-sung/sn-01-thong-bao-phi.png), [Báo cáo nhân khẩu](anh/bo-sung/sn-01-bao-cao-nhan-khau.png) |
| SN-02 | Sửa các trường lý lịch | Bí danh, nơi sinh, quê quán, nơi làm việc, ngày cấp, nơi cấp CCCD, ghi chú | Như trên, bấm "Sửa thông tin" lại | Form điền sẵn giá trị vừa lưu | AC-084 | Đạt (12/12) |
| SN-03 | Bỏ trống trường bắt buộc | Xóa họ tên, ngày sinh | Như trên | Báo đúng trường còn thiếu, không lưu | AC-085 | Đạt (12/12) |
| SN-04 | CCCD sai định dạng | 11 số; 13 số; có chữ | Như trên | Báo số CCCD phải đủ 12 chữ số, không lưu | AC-085 | Đạt (12/12) |
| SN-05 | CCCD trùng người đang ở khác | Số CCCD của người khác đang ở | Như trên | Báo trùng số CCCD, không lưu | AC-085 | Đạt (12/12) |
| SN-06 | Bỏ số CCCD còn ngày cấp | Người dưới 14 tuổi, xóa số CCCD | Như trên | Không còn ngày cấp, nơi cấp của số CCCD đã bỏ, hoặc báo lỗi đúng trường | AC-085, giả định 47 | Đạt (12/12) |
| SN-07 | Đổi quan hệ | Con thành Khác | Như trên | Lưu được; danh sách chọn không có "Chủ hộ"; cạnh ô có lời nhắc dùng Đổi chủ hộ | AC-086 | Đạt (12/12) |
| SN-08 | Sửa chủ hộ | Chọn chủ hộ | Như trên | Ô quan hệ khóa ở "Chủ hộ"; gọi thẳng nghiệp vụ để đổi cũng bị từ chối | AC-086 | Đạt (12/12) |
| SN-09 | Dân tộc, tôn giáo | Đăng nhập Thủ quỹ | Mở ứng dụng; gọi thẳng nghiệp vụ sửa | Không mở được màn sửa, không thấy hai trường; nghiệp vụ từ chối | AC-087 | Đạt (12/12) |
| SN-10 | Ghi nhật ký | Đổi họ tên | Như trên, mở Nhật ký và Lịch sử biến động | Một dòng "Sửa nhân khẩu" có tên cũ và mới; lịch sử biến động không có dòng mới | AC-088 | Đạt (12/12) |
| SN-11 | Lỗi giữa chừng | Giả lập lỗi khi ghi nhật ký | Lưu | Nhân khẩu giữ thông tin cũ, không có dòng nhật ký | AC-088 | Đạt (12/12) |
| SN-12 | Người đã chuyển đi | Chọn người đã chuyển đi | Xem nút "Sửa thông tin" | Nút tắt; nghiệp vụ từ chối | AC-084, giả định 53 | Đạt (12/12) |

### 3.7. Sửa và đóng khoản thu tự nguyện (US-030)

Các bước chung: đăng nhập Quản trị viên, mở Danh mục khoản thu, chọn một
khoản tự nguyện đang thu, bấm "Sửa khoản thu" (hoặc nhấp đúp dòng), sửa, lưu. Ảnh ngày
22/12 chụp khi nút còn tên "Đóng khoản", "Mở lại khoản", trạng thái "Đã đóng".

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| SK-01 | Sửa tên, gia hạn | Tên mới, đến ngày lùi thêm 1 tháng | Như trên, rồi mở Đóng góp | Danh mục và Đóng góp hiện tên và thời gian mới | AC-089 | Đạt (22/12): [Danh mục](anh/bo-sung/sk-01-danh-muc.png), [Đóng góp](anh/bo-sung/sk-01-dong-gop.png) |
| SK-02 | Đặt rồi bỏ số tiền cố định | Cố định 50.000 đ; sau đó không cố định | Như trên, hai lần | Cả hai lần lưu được, danh mục hiện đúng | AC-089 | Đạt (22/12): [cố định](anh/bo-sung/sk-02-co-dinh.png), [tùy tâm](anh/bo-sung/sk-02-khong-co-dinh.png) |
| SK-03 | Trùng tên cùng ngày bắt đầu | Tên và từ ngày của khoản khác | Như trên | Báo tên đã tồn tại trong đợt, không lưu | AC-090 | Đạt (12/12) |
| SK-04 | Đến ngày trước từ ngày | Đến ngày sớm hơn từ ngày | Như trên | Báo lỗi ở đến ngày, không lưu | AC-090 | Đạt (12/12) |
| SK-05 | Rút đến ngày về trước phiếu gần nhất | Khoản có phiếu ngày 10/12; đến ngày 09/12; 10/12 | Như trên | 09/12 bị từ chối, 10/12 lưu được | AC-091 | Đạt (12/12) |
| SK-06 | Đổi từ ngày sang sau phiếu sớm nhất | Khoản có phiếu ngày 10/12; từ ngày 11/12; 10/12 | Như trên | 11/12 bị từ chối, 10/12 lưu được | AC-091 | Đạt (12/12) |
| SK-07 | Phiếu đã lập không đổi | Khoản đã có đóng góp, đổi số tiền cố định | Như trên, xem lại phiếu | Số tiền trên phiếu giữ nguyên | AC-091 | Đạt (12/12) |
| SK-08 | Phiếu đã hủy không chặn | Khoản chỉ có phiếu đã hủy | Như SK-05 | Lưu được | AC-091 | Đạt (12/12) |
| SK-09 | Ghi nhật ký, lỗi giữa chừng | Đổi tên; giả lập lỗi khi ghi nhật ký | Lưu | Một dòng nhật ký cũ → mới; nếu lỗi thì khoản giữ như cũ | AC-093 | Đạt (12/12) |
| SK-10 | Khoản bắt buộc | Chọn Phí dịch vụ | Như trên | Không sửa được tên, thời gian; đơn giá sửa ở chức năng hiện có | AC-093, giả định 57 | Đạt (12/12) |
| SK-11 | Ngừng thu | Khoản đang thu | Bấm "Ngừng thu", đồng ý ở hộp xác nhận; mở Đóng góp, Thống kê theo khoản thu | Danh mục ghi Đã ngừng thu; Đóng góp không còn khoản này; thống kê vẫn có | AC-092 | Đạt (22/12): [hộp xác nhận](anh/bo-sung/sk-11-xac-nhan.png), [Danh mục](anh/bo-sung/sk-11-danh-muc.png), [Đóng góp](anh/bo-sung/sk-11-dong-gop.png), [Thống kê](anh/bo-sung/sk-11-thong-ke.png) |
| SK-12 | Không đồng ý ngừng thu | Như SK-11 | Bấm hủy ở hộp xác nhận | Khoản vẫn Đang thu, không có dòng nhật ký | AC-092 | Đạt (12/12) |
| SK-13 | Thu trở lại khoản đã ngừng thu | Khoản đã ngừng thu | Bấm "Thu trở lại" | Khoản trở lại màn Đóng góp; nhật ký có dòng thu trở lại | AC-092, AC-093 | Đạt (22/12): [Đóng góp](anh/bo-sung/sk-13-dong-gop.png), [Nhật ký](anh/bo-sung/sk-13-nhat-ky.png) |

### 3.8. Sửa đợt tạm trú, tạm vắng (US-031)

Các bước chung: đăng nhập Quản trị viên, mở Tạm trú/tạm vắng, chọn một đợt
của người đang ở, bấm "Sửa khai báo" (hoặc nhấp đúp dòng), sửa, lưu.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| SD-01 | Về sớm | Đợt tạm vắng, đến ngày lùi về hôm qua | Như trên; lập Báo cáo nhân khẩu ngày hôm nay | Danh sách đợt hiện ngày mới; báo cáo hôm nay không còn người này | AC-094 | Đạt (22/12): [danh sách đợt](anh/bo-sung/sd-01-danh-sach-dot.png), [báo cáo](anh/bo-sung/sd-01-bao-cao.png) |
| SD-02 | Gia hạn | Đến ngày thêm 1 tháng | Như trên; lập báo cáo ngày nằm trong phần gia hạn | Báo cáo có người này | AC-094 | Đạt (22/12): [danh sách đợt](anh/bo-sung/sd-02-danh-sach-dot.png), [báo cáo](anh/bo-sung/sd-02-bao-cao.png) |
| SD-03 | Bỏ trống ngày | Xóa từ ngày; xóa đến ngày | Như trên | Báo đúng ngày còn thiếu, không lưu | AC-095 | Đạt (12/12) |
| SD-04 | Đến ngày trước từ ngày | Đến ngày sớm hơn 1 ngày; bằng từ ngày | Như trên | Sớm hơn bị từ chối, bằng nhau lưu được | AC-095 | Đạt (12/12) |
| SD-05 | Số giấy trùng | Số giấy của đợt khác | Như trên | Báo số giấy đã có, không lưu | AC-095 | Đạt (12/12) |
| SD-06 | Nơi đến cho đợt tạm trú | Đợt tạm trú, ghi nơi đến | Gọi thẳng nghiệp vụ | Báo lỗi ở nơi đến, không lưu | AC-095 | Đạt (12/12) |
| SD-07 | Chồng ngày với đợt khác | Ngày nằm trong một đợt khác của cùng người | Như trên | Báo trùng thời gian, không lưu; không tự chồng với chính đợt đang sửa | AC-095, giả định 11 | Đạt (12/12) |
| SD-08 | Không đổi người | Bất kỳ đợt nào | Bấm "Sửa khai báo" | Người của đợt chỉ hiện, không chọn lại được | AC-096 | Đạt (12/12) |
| SD-09 | Nhật ký và lịch sử biến động | Đổi từ ngày | Như trên; mở Nhật ký và Lịch sử biến động | Một dòng nhật ký cũ → mới; dòng lịch sử của đợt hiện ngày mới, không thêm dòng | AC-097 | Đạt (12/12) |
| SD-10 | Lỗi giữa chừng | Giả lập lỗi khi ghi nhật ký | Lưu | Đợt và lịch sử giữ như cũ, không có dòng nhật ký | AC-097 | Đạt (12/12) |

### 3.9. Danh sách tạm trú (US-032)

Các bước chung: đăng nhập Quản trị viên, mở Báo cáo nhân khẩu, chọn loại
"Tạm trú", chọn ngày, bấm "Lập báo cáo".

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| TT-01 | Có người đang tạm trú | Ngày nằm trong một đợt tạm trú; đúng từ ngày; đúng đến ngày | Như trên | Danh sách có người đó, đủ họ tên, ngày sinh, CCCD, căn hộ, nơi thường trú, từ ngày, đến ngày, lý do, số giấy | AC-098 | Đạt (12/12) |
| TT-02 | Ngoài thời hạn | Trước từ ngày 1 ngày; sau đến ngày 1 ngày | Như trên | Không có người đó | AC-098 | Đạt (12/12) |
| TT-03 | Người, hộ đã chuyển đi | Đợt tạm trú của người đã chuyển đi | Như trên | Không có người đó | AC-098 | Đạt (12/12) |
| TT-04 | Không có ai | Ngày không có đợt tạm trú nào | Như trên | Báo không có dữ liệu; nút xuất, in tắt | AC-099 | Đạt (12/12) |
| TT-05 | Xuất Excel | Danh sách có dữ liệu | Bấm "Xuất Excel" | Tệp đủ các cột | AC-100 | Đạt (22/12): [danh sách](anh/bo-sung/tt-05-danh-sach.png), [đã xuất](anh/bo-sung/tt-05-da-xuat.png) |
| TT-06 | In nhiều trang | Danh sách dài hơn một trang | Bấm "In báo cáo" | Xem trước được từng trang rồi mới gửi máy in | AC-100 | Đạt (22/12): [trang 1](anh/bo-sung/tt-06-xem-truoc-trang-1.png), [trang 2](anh/bo-sung/tt-06-xem-truoc-trang-2.png), [trang 5](anh/bo-sung/tt-06-xem-truoc-trang-5.png), [trang PDF đã in](anh/bo-sung/tt-06-trang-da-in-1.png) |
| TT-07 | Tạm vắng giữ như cũ | Mở màn lần đầu | Không chọn loại | Loại mặc định là Tạm vắng, kết quả như trước | AC-012 – AC-014 | Đạt (12/12) |
| TT-08 | Lịch tiếng Việt trên Windows tiếng Anh | Máy đặt ngôn ngữ tiếng Anh (Mỹ) | Mở lịch ở một ô ngày; xem số tiền, diện tích; xuất Excel; nhập tệp CSV | Lịch ghi "Tháng 12", "Th 2" tới "CN", tuần bắt đầu từ Thứ Hai; số tiền "1.250.000 đ", diện tích "75,50 m²"; ô tiền trong Excel vẫn là số | – | `LauncherTest`; chạy tay |
| TT-09 | Bảng khi không đọc được dữ liệu | Ngắt kết nối MySQL | Mở lần lượt các màn có bảng; nối lại rồi bấm "Tải lại" | Bảng ghi "Chưa tải được dữ liệu. Bấm “Tải lại” để thử lại.", không ghi "Chưa có…"; tải lại được thì câu này mất | – | `BangChuaTaiDuocTest`; chạy tay |
| TT-10 | In báo cáo nhân khẩu nhiều trang | 47 người tạm trú, 47 người tạm vắng; có tên dài, ô trống, số giấy 16 ký tự | In ra Microsoft Print to PDF, khổ A4 ngang | Chữ từ 12 px; số giấy, CCCD, ngày trên một dòng; ô trống ghi "–"; mỗi trang có lại tiêu đề và "Trang i/n", không dòng nào bị cắt | – | `InBaoCaoNhanKhauTest.cotChuDaiChiaDeuPhanGiayConLai`; bản in kiểm tay |

### 3.10. Thống kê theo khoản thu, Hộ nợ đọng (US-017, US-019)

Các bước chung: đăng nhập Quản trị viên, đã chốt công nợ ít nhất một tháng.

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| TH-01 | Tổng quan của tháng | Tháng có phiếu đã hủy, khoản đã sửa tiền, khoản 0 đ, khoản thu hộ, hộ đã chuyển đi | Mở Thống kê theo khoản thu | Mỗi khoản bắt buộc một dòng, có dòng tổng; không có thu hộ; Phải thu = Đã thu + Còn nợ, bằng cột của tháng ở biểu đồ Trang chính | AC-052, AC-117 | `ThongKeKhoanThuDaoJdbcIT.tongQuanTungHoVaBieuDoKhopNhau`; chạy tay |
| TH-02 | Từng hộ của khoản bắt buộc | Như TH-01 | Bấm một dòng; lọc Chưa nộp, Đã nộp; tìm không dấu, tìm "%" | Tổng cột bằng số trên thẻ; khoản 0 đ không có trong bảng; "%" và "_" tìm như chữ thường | AC-052 | `ThongKeKhoanThuControllerTest`; chạy tay |
| TH-03 | Khoản tự nguyện | Phiếu ở giây đầu, giây cuối của đợt; phiếu sau đợt; phiếu đã hủy | Chọn quỹ | Cộng theo hộ, chỉ phiếu trong đợt chưa hủy; không ghi "còn thiếu" | AC-052, AC-053 | `ThongKeKhoanThuDaoJdbcIT.dongGopCongTheoHoTrongCaDot` |
| TH-04 | Xếp cột ở bảng tổng quan | – | Bấm từng tiêu đề cột, cả hai chiều | Dòng "Tổng cộng" luôn ở dưới bảng | – | `BieuDoNoiBatTest.thongKe_XepCotNaoDongTongCungODuoiBang` |
| TH-05 | Mức nợ | Hộ nợ 2 tháng, tháng cũ nhất ở năm trước | Mở Hộ nợ đọng; chọn Nợ từ 2 tháng, 1 tháng | Mở màn chỉ có hộ nợ từ 3 tháng; chọn mức thấp hơn thì có hộ đó, "Nợ từ tháng" ghi đúng tháng năm trước | AC-048, AC-049 | `NoDongDaoJdbcIT.mucNoSoDienThoaiVaTungKhoanKhopTraCuuPhi`; chạy tay |
| TH-06 | Chi tiết nợ | Hộ nợ nhiều khoản, hộ không có số điện thoại | Bấm một hộ | Từng khoản có tháng, số tiền, hạn nộp; tổng bằng Tra cứu phí và Thông báo phí; không có số điện thoại thì ghi "–" | AC-049, AC-119 | `NoDongDaoJdbcIT.mucNoSoDienThoaiVaTungKhoanKhopTraCuuPhi`; chạy tay |
| TH-07 | Xuất Excel hai màn | Danh sách đang lọc | Bấm "Xuất Excel" | Tệp có đúng các dòng đang xem, dòng cộng ở cuối; tiền là số, số điện thoại giữ số 0 đầu | – | `NoDongControllerTest`, `ThongKeKhoanThuControllerTest.excelCoDongCongKhopTungHo`; chạy tay |
| TH-08 | Thủ quỹ | Đăng nhập Thủ quỹ | Gọi các chức năng của hai màn | Bản v2.0.1: bị từ chối ở Service, menu không có hai màn. Từ v2.1.0: thay bằng TH-09, TH-10 | AC-060 | Thay bằng TH-09, TH-10 |
| TH-09 | Thủ quỹ xem Hộ nợ đọng | Đăng nhập Thủ quỹ; hộ nợ có số điện thoại | Mở Hộ nợ đọng, bấm một hộ, xuất Excel | Có danh sách, chi tiết; không có cột Số điện thoại trên màn và trong tệp; Service trả về không kèm số | AC-062 | `NoDongServiceTest.thuQuyXemNoDongKhongCoSoDienThoai`, `NoDongControllerTest.tepCuaThuQuyKhongCoCotSoDienThoai` |
| TH-10 | Quyền từng màn của Thủ quỹ | Đăng nhập Thủ quỹ | Xem menu; gọi Service của từng màn | Mở được 8 màn theo bảng quyền; các màn cư dân, danh mục, thu hộ, thông báo phí, nhật ký bị từ chối | AC-060 | `ManHinhTest.bangQuyenKhopPhanQuyenMd`, `PhanQuyenTest.ac060ThuQuyChiThuPhiVaTraCuu` |

### 3.11. Tra cứu nhật ký, phiếu thu, nhân khẩu, báo cáo thu

| Mã TC | Mô tả | Dữ liệu vào | Các bước | Kết quả mong đợi | AC | Kết quả |
|---|---|---|---|---|---|---|
| TR-01 | Lọc nhật ký | Dòng ở giây cuối năm trước, giây đầu và giây cuối năm nay, giây đầu năm sau | Lọc theo ngày, người, thao tác; tìm "doi ten duc", "%", "_" | Đúng các dòng trong khoảng; "%", "_" tìm như chữ thường | AC-069 | `TraCuuDayDuIT.nhatKyLocTheoNgayNguoiThaoTacVaChu` |
| TR-02 | Xem thêm nhật ký | Có dòng mới ghi giữa hai lần tải | Bấm "Xem thêm" | Không lặp, không sót dòng | AC-069 | `TraCuuDayDuIT.nhatKyTaiTungPhanKhongLapKhongSot` |
| TR-03 | Khoảng ngày ngược, sai vai trò | Đến ngày trước Từ ngày; Thủ quỹ | Tìm nhật ký | Báo lỗi; Thủ quỹ bị từ chối ở Service | AC-060, AC-069 | `NhatKyServiceTest` |
| TR-04 | Lọc phiếu thu | Phiếu ở giây cuối tháng 11, giây đầu và giây cuối tháng 12, giây đầu năm sau; phiếu đã hủy | Chọn tháng, trạng thái, hình thức; tìm mã căn hộ, số biên lai | Đúng tháng; số biên lai cũ ra được dù đang chọn tháng khác | AC-039, AC-040 | `TraCuuDayDuIT.phieuThuLocTheoThangTrangThaiHinhThucVaSoBienLai` |
| TR-05 | Hơn 500 phiếu | 520 phiếu | Bấm "Xem thêm" tới hết | Đủ 520 phiếu, không lặp | – | `TraCuuDayDuIT.phieuThuTaiTungPhanQuaMocNamTramPhieu` |
| TR-06 | Tìm người | Người đang ở, người đã chuyển đi | Gõ "duc", số CCCD, "%%"; bật "Hiện cả người đã chuyển đi" | "duc" ra "Đức"; bật ô chọn thì gồm người đã chuyển đi; "%%" không ra ai | – | `NhanKhauControllerTest.moManLaThayMoiNguoiDangO`, `NhanKhauControllerTest.timNguoiDaChuyenDi` |
| TR-07 | Hình thức ở Báo cáo thu | Phiếu tiền mặt, chuyển khoản | Lọc trên màn; xuất Excel | Đối chiếu quỹ không đổi; Hình thức là cột cuối tệp | AC-050 | `TraCuuDayDuTest`, `XuatExcelTest`, `ThuHoTachSoThuIT` |

### 3.12. Trang chính và luồng thu phí

| Mã | Tên | Dữ liệu | Các bước | Kết quả mong đợi | AC | Test tự động |
|---|---|---|---|---|---|---|
| TC-01 | Thẻ Còn nợ | Khoản thường, thu hộ, khoản 0 đ, hộ đã chuyển đi, khoản đã đóng | So thẻ với Tra cứu phí, Hộ nợ đọng | Ba số bằng nhau; số hộ nợ từ 3 tháng khớp Hộ nợ đọng | – | `ThongKeDaoJdbcIT.conNoKhopTraCuuPhiVaHoNoDong` |
| TC-02 | Đã thu và thu hộ | Phiếu có cả tiền chung cư và thu hộ, phiếu đã hủy | So thẻ với Báo cáo thu | Đã thu + thu hộ = Tổng đã nhận | AC-046 | `ThongKeDaoJdbcIT.daThuCongThuHoBangTongDaNhan` |
| TC-03 | Tháng không có khoản phải nộp | Đã chốt, tổng phải nộp 0 đ | Xem biểu đồ | "Không có khoản phải nộp", không ghi 0% | – | `TrangChinhControllerTest` |
| TC-04 | Nhắc tháng bỏ quên | Chốt 08, 10/2026; nay là 11/2026 | Mở Trang chính, bấm nút nhắc | Nhắc 09 và 11/2026; Chốt công nợ mở ở 09/2026 | – | `ChotCongNoServiceTest.giaDinh84_*` |
| TC-05 | Sang ngày mới | Phần mềm mở qua đêm, cả đêm 31/12 | Để yên | Ngày trên thanh đầu và Ngày thu dự kiến tự đổi | – | `HomNayTest` |
| TC-06 | Bấm thẻ | Hai vai trò | Bấm chuột, Tab rồi Enter | Mở đúng màn; Thủ quỹ không bấm được Hộ, Nhân khẩu | AC-061 | `TrangChinhControllerTest`, `DieuHuongTest` |
| TC-07 | Thu tất cả | Hộ nợ nhiều khoản, có gõ tiền quỹ | Chọn hình thức, bấm "Thu tất cả khoản còn nợ"; bấm Hủy, rồi làm lại và đồng ý | Hủy thì không lưu gì; đồng ý thì một phiếu đủ khoản và quỹ, công nợ về 0 | AC-033, AC-072 | `ThuTienControllerTest`, `PhieuThuDaoJdbcIT` |
| TC-08 | Ba tab cùng dữ liệu | Phiếu nhập dở ở một tab | Lập phiếu ở tab này, chuyển sang tab kia | Tab kia đúng ngay; phiếu nhập dở còn nguyên | – | Chạy tay |
| TC-09 | Thu tiền hộ này | Hộ còn nợ, hộ hết nợ | Chọn ở Tra cứu phí, bấm nút | Mở tab thu với hộ đã chọn; hết nợ thì nút mờ, có câu nói vì sao | – | `TraCuuPhiControllerTest` |
| TC-10 | Thu tất cả sau khi đứt mạng | Phiếu hộ A đứt mạng lúc lưu | (a) Lưu lại được rồi Thu tất cả hộ B; (b) chuyển ngay sang hộ B rồi Thu tất cả; bấm Hủy ở hộp hỏi | Luôn hỏi trước; bấm Hủy thì không có phiếu nào của hộ B; phiếu hộ A đã lưu rồi thì không lập thêm | Giả định 85 | `ThuTatCaTest`, `DongGopDutMangTest` |
| TC-11 | Tôi đã thu hôm nay | Phiếu tiền mặt, chuyển khoản, có thu hộ, đã hủy, của người khác, hôm qua | Xem thẻ | Chỉ cộng phiếu còn hiệu lực của mình trong ngày, gồm thu hộ | Giả định 92 | `ThongKeDaoJdbcIT.toiThuHomNayChiPhieuConHieuLucCuaMinh`, `ThongKeServiceTest` |
| TC-12 | Bảng công việc | Hơn 8 hộ nợ, có phiếu vừa lập | Bấm một hộ, một phiếu | Nợ lâu nhất trước, tối đa 8 hộ; mở Thu khoản bắt buộc với hộ đó, mở Phiếu thu ở phiếu đó | Giả định 93 | `BangCongViecTest` |
| TC-13 | Hộ chưa nộp đủ | Hai tháng đã chốt | Xem thẻ; thu đủ rồi xem lại | Tính ở tháng chốt gần nhất; chưa chốt thì ghi "Chưa chốt tháng nào" | Giả định 93 | `ThongKeDaoJdbcIT.hoChuaDongDuCuaThangChotGanNhat`, `BangCongViecTest` |
| TC-14 | Tạm vắng, tạm trú ở Trang chính | Đợt đang hiệu lực, hết hạn, người đã chuyển đi | Quản trị viên bấm số | Bằng số ở Tạm trú, tạm vắng; mở đúng bộ lọc | Giả định 90 | `BangCongViecTest.quanTriVienThaySoTamVangTamTruBamDuoc` |
| TC-15 | Bấm cột tháng | Tháng 10/2026 đã chốt, tháng này chưa chốt | Rê chuột, bấm cột 10/2026; bấm tháng chưa chốt | Hiện đủ phải thu, đã thu, còn nợ; mở Thống kê theo khoản thu ở 10/2026; tháng chưa chốt không bấm được | – | `TrangChinhControllerTest.reChuotVaoCotDuBonSo`; bấm: chạy tay |
| TC-16 | Ngưỡng màu | 0, 1, 2, 3 tháng nợ; tháng này, tháng trước | Xem nhãn số tháng nợ, số Còn nợ | 1–2 tháng cam, từ 3 tháng đỏ; Còn nợ chỉ đỏ khi đã quá hạn | – | `MucDoTest`, `BieuDoNoiBatTest` |
| TC-17 | Hai số ở Hộ nợ đọng | Hộ nợ 1, 2, 3, 4, 7 tháng; không hộ nào nợ | Bấm Nợ 1–2 tháng, bấm lại, đổi ô "Nợ từ" | Bảng và tổng nợ theo số đang bấm; bấm lại thì hiện mọi hộ còn nợ; không ai nợ thì ẩn hai số | – | `BieuDoNoiBatTest.hoNoDong_BamHaiSoDeLoc`, `hoNoDong_KhongAiNoThiAnHaiSo` |
| TC-18 | Biểu đồ Thống kê theo khoản | Bốn khoản, hai tên dài gần giống nhau | So với dòng Tổng cộng; bấm một thanh | Tổng đã thu, còn thiếu bằng bảng; chọn đúng khoản trong bảng | – | `BieuDoNoiBatTest.thongKe_TongThanhBangTongBangVaBamThanhThiChonKhoan` |
| TC-19 | Biểu đồ Báo cáo thu | Phiếu tiền mặt, chuyển khoản ở hai ngày | Lọc Hình thức | Tổng các cột, điểm cuối của đường và tổng của bảng bằng nhau, cả khi đang lọc | – | `BieuDoNoiBatTest.baoCaoThu_TongCotBangTongBangKeCaKhiLocHinhThuc` |
| TC-20 | Biểu đồ khi không có số liệu, cửa sổ thấp | Không hộ nào nợ; cửa sổ 1120×645 | Mở màn; bấm "Hiện biểu đồ" | Một câu ngắn thay cho biểu đồ; cửa sổ thấp thì thu gọn, bấm nút thì hiện | – | `BieuDoNoiBatTest` |
| TC-21 | Tiền điện, nước, internet ở thẻ Đã thu | Tháng có khoản này, tháng không có | Mở Trang chính, mở (?) cạnh tên thẻ | Ghi "Chưa gồm tiền điện, nước, internet: …" | – | `BangCongViecTest` |
| TC-22 | Tạm trú theo loại và theo đợt | Ba người loại Tạm trú: đợt còn hạn tới hôm nay, đợt hết hạn hôm qua, chưa khai đợt | Xem số ở Nhân khẩu; rê vào dấu (!), bấm, bấm lại | Tạm trú 3, dấu (!) ghi 2; khung chi tiết nêu tên và lý do từng người; bấm thì lọc đúng hai người, bấm lại thì bỏ lọc; không ai chênh thì không có dấu (!) | – | `NhanKhauControllerTest.tamTruThieuDotConHan`, `dauLuuYNeuTenVaLyDo`, `aiCungConHanThiKhongGhiChenh`, `TraCuuDayDuIT.tamTruTheoLoaiTruNguoiHetDotBangSoDotConHan` |
| TC-23 | Nút ở Thu khoản bắt buộc | Chưa chọn hộ, đã chọn hộ | Mở tab, chọn hộ | Chưa chọn thì không có "Bỏ chọn tất cả", "Thu tất cả khoản còn nợ"; chọn rồi thì hiện | – | `NutThuTest.hoHetNo` |
| TC-24 | Mã căn hộ hiện đủ | 60 người, cửa sổ rộng 1120 | Mở Nhân khẩu | Mã không bị cắt "…" khi bảng có thanh cuộn | – | `NhanKhauControllerTest.maCanHoKhongBiCat` |
| TC-25 | Chia tuần của tháng | Tháng 28, 29, 30, 31 ngày | Mở Báo cáo thu | Bốn hoặc năm khoảng ngày, không trùng, không sót ngày nào | – | `ThuTheoThangTest.chiaTuanTheoDoDaiThang` |
| TC-26 | Đường cộng dồn | Phiếu ở vài ngày, hôm nay chưa có phiếu | Xem đường, rê vào từng chấm | Chấm chỉ ở ngày có phiếu; đường không vượt giá trị hai đầu, kéo ngang tới hôm nay | – | `BieuDoVeTest.duongKhongVuotGiaTriHaiDau`, `chamChiONgayCoPhieu`, `ThuTheoThangTest.duongDungOHomNay` |
| TC-27 | Tỷ lệ tiền mặt, chuyển khoản | Các cặp số khi làm tròn dễ thành 99% hoặc 101% | Xem dải số Báo cáo thu | Hai tỷ lệ cộng đủ 100% | – | `ThuTheoThangTest.haiTyLeLuonDuMotTram` |
| TC-28 | Biểu đồ Tỷ lệ thu | Tháng đã chốt, tháng chưa chốt | Mở Trang chính | Mọi điểm ghi %; tháng chưa chốt không có điểm, không thành 0% | – | `BieuDoVeTest.tyLeGhiMoiDiemVaBoThangChuaChot`, `TrangChinhControllerTest.thangChuaChotKhongThanhKhongPhanTram` |
| TC-29 | Thẻ Còn nợ và biểu đồ | Còn nợ phí thường và tiền điện, nước, internet | So thẻ với tổng các cột còn nợ | Chênh đúng bằng phần tiền điện, nước, internet, ghi ở (?) của thẻ và (?) của biểu đồ | – | `TrangChinhControllerTest.theConNoVaBieuDoGhiRoPhanThuHo`, `ThongKeDaoJdbcIT` |
| TC-30 | Nhắc ở nút đang tắt | Chưa chọn dòng, đã chọn dòng | Rê chuột vào nút tắt | Thấy vì sao tắt; nút bật thì không nhắc | – | `BieuDoVeTest.nutTatNoiViSaoTheoDongDangChon` |
| TC-31 | Tương phản của biểu đồ | Màu cột, thanh, đường trên nền trắng và nền rê chuột | – | Phần tô từ 3:1, chữ từ 4,5:1 | NFR-008 | `BieuDoVeTest.mauPhanToDuTuongPhan` |
| TC-32 | Sửa ngày chuyển đến trước ngày sinh chủ hộ | Chủ hộ sinh sau ngày chuyển đến mới; hộ cũ có ngày sai sẵn | (a) Đổi ngày chuyển đến; (b) giữ ngày cũ, sửa trường khác | (a) Báo dưới ô, không lưu; (b) lưu được | Giả định 94 | `HoGiaDinhServiceTest.suaNgayDenTruocNgaySinhChuHoBaoDungO`, `SuaHoIT.chiChanNgayTruocNgaySinhKhiDoiNgay` |
| TC-33 | Nhật ký lập phiếu có tiền điện | Hộ nợ tiền điện | Lập phiếu, mở Nhật ký thao tác | Nội dung ghi "Tiền điện" | – | `PhieuThuDaoJdbcIT.nhatKyLapPhieuGhiTenKhoanNhuTrenManHinh` |
| TC-34 | Hủy ở hộp lưu PDF | Máy in "Microsoft Print to PDF" | Bấm In, bấm Hủy ở hộp lưu tệp; làm lại lần nữa | Không báo lỗi, không báo thành công, nút vẫn dùng được | – | `InAnTest.huyLuuTepThiKhongBaoLoiMayInGiayThiCoBao`; chạy tay |
| TC-35 | Nhãn phần trăm ở Tỷ lệ thu | Tỷ lệ tăng giảm mạnh | Mở Trang chính ở nhiều bề rộng | Đường không chạy qua số | – | `BieuDoVeTest.nhanPhanTramKhongBiDuongChayQua` |

### 3.13. Nút và ô nhập có tác dụng

| Mã | Tên | Dữ liệu | Các bước | Kết quả mong đợi | AC | Test tự động |
|---|---|---|---|---|---|---|
| NX-01 | Mọi nút có xử lý | Mọi tệp FXML | – | Nút nào cũng gắn việc; hàm khai báo đều có thật | – | `NutCoXuLyTest` |
| NX-02 | Mọi mục menu có màn thật | `ManHinh` | – | Tệp FXML của từng mục mở được | – | `ManHinhTest` |
| NX-03 | Ghi chú phiếu thu | Phiếu có và không có ghi chú | Chọn phiếu; xuất Báo cáo thu | Thấy ghi chú ở chi tiết và cột cuối tệp Excel | Giả định 87 | `TraCuuDayDuIT.ghiChuPhieuDocLaiDuocODanhSachVaChiTiet`, `BienLaiControllerTest`, `XuatExcelTest` |
| NX-04 | Xem chi tiết nhân khẩu | Người đang ở, người đã chuyển đi | Chọn người, bấm "Xem chi tiết" | Thấy đủ lý lịch, ô trống ghi "–" | Giả định 88 | `ChiTietNhanKhauTest`, `SuaNhanKhauIT.xemLaiLyLichCuaNguoiDaChuyenDi` |
| NX-05 | Giờ cập nhật | Có mạng, mất mạng | Bấm "Tải lại" | Giờ đổi; mất mạng thì có câu lỗi, giờ giữ nguyên | Giả định 89 | `NutCoXuLyTest`; mất mạng chạy tay |
| NX-06 | Khoản đã sửa tiền | Khoản sửa từ 362.500 đ | Mở Chốt công nợ ở cửa sổ 1120×645, chọn dòng | Thấy dấu "Đã sửa" dưới tên khoản mà không cuộn ngang; câu trên bảng nói ai sửa, lúc nào, từ bao nhiêu thành bao nhiêu | AC-025 | `ChotCongNoIT.ac025_*`, `ChotCongNoControllerTest`, `DauDaSuaTest` |
| NX-07 | Chọn ngày trên lịch | Nhật ký thao tác | Bấm một ngày ở lịch của "Đến ngày" | Ô đổi ngày, danh sách lọc theo ngày đó | – | `OLocTest.chonNgayTrenLichThiLocTheoNgayMoi` |
| NX-08 | Lọc sau khi Tải lại | Phiếu thu, Nhật ký | Bấm "Tải lại", chọn "Tất cả các tháng", "Mọi người" | Danh sách đổi theo | – | `OLocTest.phieuThuTaiLaiRoiChonTatCaCacThangThiDanhSachDoi`, `OLocTest.nhatKyTaiLaiRoiChonMoiNguoiThiDanhSachDoi` |
| NX-09 | Chọn khoản tiền điện, nước, internet | Danh mục khoản thu | Chọn khoản đó, rê vào nút "Sửa khoản thu" đang tắt | Lời nhắc chỉ sang màn Nhập tiền điện, nước, internet | – | `DanhMucKhoanThuControllerTest` |

## 4. Kiểm thử hộp trắng

Kiểm thử hộp trắng nhìn vào mã nguồn để bảo đảm mỗi nhánh rẽ đều được
chạy ít nhất một lần. Nhóm dùng phương pháp đường cơ bản:

1. Vẽ đồ thị luồng của hàm; đánh số nút khớp với chú thích trong đoạn mã.
2. Tính độ phức tạp cyclomatic V(G). Mỗi câu `if`, vòng lặp, toán tử
   `? :` là một nút rẽ nhánh; điều kiện ghép bằng `||`, `&&` trong cùng
   một `if` tính là một nút. V(G) = số nút rẽ nhánh + 1, và cũng bằng số
   cạnh − số nút + 2.
3. Liệt kê V(G) đường cơ bản và viết một test cho mỗi đường.

Hai hàm được chọn là hai hàm có nhiều nhánh nhất trong các chức năng ở
mục 3: hàm kiểm tra đăng nhập và hàm kiểm tra phiếu thu dùng chung cho
mọi lần thu tiền.

### 4.1. Hàm kiểm tra đăng nhập

Hàm `DangNhapService.dangNhap` nhận tên đăng nhập và mật khẩu, kiểm tra
rồi mở phiên làm việc. Đoạn mã rút gọn dưới đây có số nút ghi ở cuối dòng.

```java
String ten = tenDangNhap == null ? "" : tenDangNhap.strip(); // 1, 2, 3
String mk = matKhau == null ? "" : matKhau;                  // 4, 5, 6
if (ten.isEmpty()) {                                         // 7
    loi.put(O.TEN_DANG_NHAP, "Vui lòng nhập tên đăng nhập."); // 8
}
if (mk.isEmpty()) {                                          // 9
    loi.put(O.MAT_KHAU, "Vui lòng nhập mật khẩu.");      // 10
}
if (!loi.isEmpty()) {                                        // 11
    throw new LoiNhapLieu(loi);                              // 12
}
Optional<TaiKhoan> timThay = taiKhoanDao.timTheoTenDangNhap(ten);
boolean khop = khopMatKhau.test(mk, …);
if (timThay.isEmpty() || !khop) {                            // 13
    throw new LoiDangNhap(SAI_THONG_TIN);                    // 14
}
if (!taiKhoan.hoatDong()) {                                  // 15
    throw new LoiDangNhap(BI_KHOA);                          // 16
}
PhienDangNhap.batDau(nguoiDung);                             // 17
return nguoiDung;
```

Đồ thị luồng dưới đây có một nút kết thúc chung (18). Hình thoi là nút rẽ
nhánh.

```mermaid
flowchart TD
    N1{"(1) Tên là null?"} -->|có| N2["(2) tên = rỗng"]
    N1 -->|không| N3["(3) tên = bỏ dấu cách hai đầu"]
    N2 --> N4{"(4) Mật khẩu là null?"}
    N3 --> N4
    N4 -->|có| N5["(5) mật khẩu = rỗng"]
    N4 -->|không| N6["(6) giữ nguyên mật khẩu"]
    N5 --> N7{"(7) Tên rỗng?"}
    N6 --> N7
    N7 -->|có| N8["(8) Ghi lỗi ô tên"]
    N7 -->|không| N9{"(9) Mật khẩu rỗng?"}
    N8 --> N9
    N9 -->|có| N10["(10) Ghi lỗi ô mật khẩu"]
    N9 -->|không| N11{"(11) Có lỗi nhập liệu?"}
    N10 --> N11
    N11 -->|có| N12["(12) Báo lỗi dưới ô"]
    N11 -->|không| N13{"(13) Không có tài khoản<br/>hoặc sai mật khẩu?"}
    N13 -->|có| N14["(14) Báo sai thông tin"]
    N13 -->|không| N15{"(15) Tài khoản bị khóa?"}
    N15 -->|có| N16["(16) Báo bị khóa"]
    N15 -->|không| N17["(17) Mở phiên, vào Trang chính"]
    N12 --> N18(["(18) Kết thúc"])
    N14 --> N18
    N16 --> N18
    N17 --> N18
```

**Độ phức tạp cyclomatic.** Đồ thị có 7 nút rẽ nhánh (1, 4, 7, 9, 11, 13,
15), nên V(G) = 7 + 1 = 8. Kiểm lại bằng công thức cạnh – nút: 24 cạnh,
18 nút, V(G) = 24 − 18 + 2 = 8. Vậy cần 8 đường cơ bản.

Bảng dưới liệt kê 8 đường cơ bản, mỗi đường một test. Cột "Đường đi" ghi
dãy nút; cột "Ý nghĩa" giải thích đường đó bằng lời.

| Đường | Đường đi | Ý nghĩa | Test tự động | Trước PR này |
|---|---|---|---|---|
| Đ1 | 1-3-4-6-7-9-11-13-15-17-18 | Tên và mật khẩu đúng, tài khoản hoạt động → vào được hệ thống | `DangNhapServiceTest.ac057DungThongTinThiVaoDuocVaCoPhien` | Đã có |
| Đ2 | 1-3-4-6-7-9-11-13-15-16-18 | Đúng mật khẩu nhưng tài khoản bị khóa → báo bị khóa, không đăng nhập | `DangNhapServiceTest.taiKhoanBiKhoaKhongDangNhapDuoc` | Đã có |
| Đ3 | 1-3-4-6-7-9-11-13-14-18 | Mật khẩu sai, hoặc tên không có → báo sai thông tin, không đăng nhập | `DangNhapServiceTest.ac058SaiMatKhauBiTuChoiVaKhongCoPhien`, `ac058SaiTenBaoCungMotCauVaVanKiemTraMatKhau` | Đã có |
| Đ4 | 1-3-4-6-7-8-9-11-12-18 | Tên chỉ có dấu cách, mật khẩu có → chỉ báo ô tên | `DangNhapServiceTest.chiTrongTenThiChiBaoOTen` | Thêm mới |
| Đ5 | 1-3-4-6-7-9-10-11-12-18 | Tên có, mật khẩu trống → chỉ báo ô mật khẩu | `DangNhapServiceTest.chiTrongMatKhauThiChiBaoOMatKhau` | Thêm mới |
| Đ6 | 1-2-4-6-7-8-9-11-12-18 | Tên là null (màn hình chưa gửi giá trị) → xử lý như để trống | `DangNhapServiceTest.nullDuocXuLyNhuDeTrong` | Thêm mới |
| Đ7 | 1-3-4-5-7-9-10-11-12-18 | Mật khẩu là null → xử lý như để trống | `DangNhapServiceTest.nullDuocXuLyNhuDeTrong` | Thêm mới |
| Đ8 | 1-3-4-6-7-8-9-10-11-12-18 | Cả hai ô trống → báo cả hai ô cùng lúc | `DangNhapServiceTest.deTrongBaoTheoTungO` | Đã có |

Nhận xét: tám đường đều có test, nên mọi cạnh của đồ thị đã được đi qua.
Không có đường nào đi từ nút 8 hoặc 10 tới nút 13, vì khi đã ghi lỗi thì
nút 11 luôn rẽ sang 12; đó là đường không khả thi nên không cần test.
Nút 13 có điều kiện ghép, nên Đ3 được thử bằng cả hai cách (sai mật khẩu
và sai tên) để phủ từng vế của điều kiện.

### 4.2. Hàm kiểm tra phiếu thu

Hàm `PhieuThuService.kiemTra` kiểm tra mọi phiếu thu trước khi lưu, dùng
chung cho đóng góp tự nguyện (US-007) và sau này cho thu khoản bắt buộc
(US-011). Đoạn mã rút gọn:

```java
if (yc == null || yc.hoId() <= 0) {                          // 1
    throw new LoiNghiepVu("Vui lòng chọn hộ gia đình.");      // 2
}
if (cacDong == null || cacDong.isEmpty()) {                  // 3
    throw new LoiNghiepVu("Phiếu chưa có khoản nào.");        // 4
}
for (DongPhieuThu d : cacDong) {                             // 5
    if (soTien == null || soTien.signum() < 0) {             // 6
        throw …("Số tiền không được để trống hoặc âm.");      // 7
    }
    if (soTien.stripTrailingZeros().scale() > 0) {           // 8
        throw …("Số tiền tính theo đồng, không có số lẻ.");  // 9
    }
    boolean trung = d.laDongGop()                            // 10
            ? !quyDaCo.add(d.khoanPhiId())                   // 11
            : !phaiNopDaCo.add(d.phaiNopId());               // 12
    if (trung) {                                             // 13
        throw …("Mỗi khoản chỉ ghi một lần trong một phiếu."); // 14
    }
    tong = tong.add(soTien);                                 // 15
}
if (tong.signum() > 0 && yc.hinhThuc() == null) {            // 16
    throw …("Vui lòng chọn hình thức thanh toán.");          // 17
}
if (nguoiNop != null && nguoiNop.strip().length() > 100) {   // 18
    throw …("Họ và tên người nộp tối đa 100 ký tự.");           // 19
}
if (ghiChu != null && ghiChu.strip().length() > 255) {       // 20
    throw …("Ghi chú tối đa 255 ký tự.");                    // 21
}
return tong.signum() == 0 && yc.hinhThuc() != null           // 22
        ? phiếu bỏ hình thức thanh toán                      // 23
        : yc;                                                // 24
```

```mermaid
flowchart TD
    N1{"(1) Chưa chọn hộ?"} -->|có| N2["(2) Báo chọn hộ"]
    N1 -->|không| N3{"(3) Không có dòng nào?"}
    N3 -->|có| N4["(4) Báo phiếu trống"]
    N3 -->|không| N5{"(5) Còn dòng chưa xét?"}
    N5 -->|có| N6{"(6) Số tiền trống hoặc âm?"}
    N6 -->|có| N7["(7) Báo số tiền sai"]
    N6 -->|không| N8{"(8) Có số lẻ?"}
    N8 -->|có| N9["(9) Báo số lẻ"]
    N8 -->|không| N10{"(10) Dòng đóng góp?"}
    N10 -->|có| N11["(11) Ghi nhận quỹ"]
    N10 -->|không| N12["(12) Ghi nhận khoản phải nộp"]
    N11 --> N13{"(13) Trùng trong phiếu?"}
    N12 --> N13
    N13 -->|có| N14["(14) Báo trùng"]
    N13 -->|không| N15["(15) Cộng vào tổng"]
    N15 --> N5
    N5 -->|không| N16{"(16) Tổng > 0 mà<br/>chưa chọn hình thức?"}
    N16 -->|có| N17["(17) Báo chọn hình thức"]
    N16 -->|không| N18{"(18) Người nộp > 100 ký tự?"}
    N18 -->|có| N19["(19) Báo người nộp quá dài"]
    N18 -->|không| N20{"(20) Ghi chú > 255 ký tự?"}
    N20 -->|có| N21["(21) Báo ghi chú quá dài"]
    N20 -->|không| N22{"(22) Tổng = 0 mà<br/>có hình thức?"}
    N22 -->|có| N23["(23) Trả phiếu bỏ hình thức"]
    N22 -->|không| N24["(24) Trả phiếu như cũ"]
    N2 --> N25(["(25) Kết thúc"])
    N4 --> N25
    N7 --> N25
    N9 --> N25
    N14 --> N25
    N17 --> N25
    N19 --> N25
    N21 --> N25
    N23 --> N25
    N24 --> N25
```

**Độ phức tạp cyclomatic.** Có 11 nút rẽ nhánh (1, 3, 5, 6, 8, 10, 13, 16,
18, 20, 22), nên V(G) = 11 + 1 = 12. Kiểm lại: 35 cạnh, 25 nút,
V(G) = 35 − 25 + 2 = 12. Cần 12 đường cơ bản.

Trong bảng dưới, "…" ở đầu đường đi là đoạn chung 1-3-5-6-8-10-11-13-15-5
(một dòng đóng góp hợp lệ đi hết một vòng lặp).

| Đường | Đường đi | Ý nghĩa | Test tự động | Trước PR này |
|---|---|---|---|---|
| K1 | 1-2-25 | Chưa chọn hộ → báo "Vui lòng chọn hộ gia đình." | `PhieuThuServiceTest.k1_chuaChonHoBiTuChoi` | Thêm mới |
| K2 | 1-3-4-25 | Phiếu không có dòng nào → báo "Phiếu chưa có khoản nào." | `PhieuThuServiceTest.k2_phieuKhongCoDongNaoBiTuChoi` | Đã có (`DongGopServiceTest.phanLapPhieuDungChungNhanKhoanPhaiNop`) |
| K3 | 1-3-5-6-7-25 | Số tiền âm hoặc trống → báo, không lưu | `PhieuThuServiceTest.k3_soTienAmHoacTrongBiTuChoi` | Đã có (`DongGopServiceTest.thieuDuLieuBiTuChoiTruocKhiGhi`) |
| K4 | 1-3-5-6-8-9-25 | Số tiền có phần lẻ (50.000,5 đ) → báo | `PhieuThuServiceTest.k4_soTienCoSoLeBiTuChoi` | Đã có (cùng test trên) |
| K5 | …-6-8-10-11-13-14-25 | Hai dòng cùng một quỹ → báo trùng | `PhieuThuServiceTest.k5_haiDongCungMotQuyBiTuChoi` | Thêm mới |
| K6 | 1-3-5-6-8-10-12-13-15-5-6-8-10-12-13-14-25 | Hai dòng cùng một khoản phải nộp → báo trùng | `PhieuThuServiceTest.k6_haiDongCungMotKhoanPhaiNopBiTuChoi` | Đã có (`DongGopServiceTest.phanLapPhieuDungChungNhanKhoanPhaiNop`) |
| K7 | …-16-17-25 | Có tiền mà chưa chọn hình thức → báo | `PhieuThuServiceTest.k7_coTienMaChuaChonHinhThucBiTuChoi` | Đã có (`DongGopServiceTest.thieuDuLieuBiTuChoiTruocKhiGhi`) |
| K8 | …-16-18-19-25 | Họ tên người nộp 101 ký tự → báo; 100 ký tự qua | `PhieuThuServiceTest.k8_bienDoDaiHoTenNguoiNop` | Đã có phần 101 ký tự; thêm biên 100 |
| K9 | …-16-18-20-21-25 | Ghi chú 256 ký tự → báo; 255 ký tự qua | `PhieuThuServiceTest.k9_bienDoDaiGhiChu` | Thêm mới |
| K10 | …-16-18-20-22-23-25 | Phiếu toàn 0 đ có chọn hình thức → lưu, bỏ hình thức (phiếu "không thu tiền") | `PhieuThuServiceTest.k10_phieuToan0dThiBoHinhThucThanhToan` | Đã có (`DongGopServiceTest.ac023_ghi0dLaKhongDongVaKhongCanHinhThuc`) |
| K11 | …-16-18-20-22-24-25 | Đóng góp có tiền, có hình thức → phiếu hợp lệ giữ nguyên | `PhieuThuServiceTest.k11_ac022_dongGop1dCoHinhThucLaHopLe` | Đã có (`DongGopServiceTest.ac024_nhieuQuyLuuRiengTungDongTrongMotPhieu`) |
| K12 | 1-3-5-6-8-10-12-13-15-5-16-18-20-22-24-25 | Dòng khoản phải nộp hợp lệ → phiếu hợp lệ (đường US-011 sẽ dùng) | `PhieuThuServiceTest.k12_dongKhoanPhaiNopHopLe` | Đã có một phần (`DongGopServiceTest.phanLapPhieuDungChungNhanKhoanPhaiNop`) |

Nhận xét: trước PR này, 9 trên 12 đường đã được test gián tiếp qua
`DongGopServiceTest`; ba đường K1, K5, K9 chưa có. Lớp
`PhieuThuServiceTest` mới gọi thẳng hàm `kiemTra` để mỗi đường có một test
riêng, đặt tên theo mã đường. Đường "vòng lặp không chạy lần nào" (5 → 16
ngay lần đầu) không khả thi vì phiếu không có dòng đã bị chặn ở nút 3.

## 5. Bảng truy vết AC → test

Bảng truy vết cho biết mỗi tiêu chí chấp nhận của các story đã có trên
`main` được kiểm bằng test nào. Cột "Test tự động" ghi `Lớp.hàm`; lớp tên
kết thúc bằng `IT` là kiểm thử tích hợp MySQL. Cột "Kiểm thử tay" ghi bước
cần người làm khi AC phụ thuộc giao diện hoặc môi trường. Ô ghi **Chưa có**
là chỗ cần bổ sung.

### 5.1. Cư trú

| Story | AC | Nội dung ngắn | Test tự động | Kiểm thử tay |
|---|---|---|---|---|
| US-001 | AC-001 | Thêm hộ đủ thông tin thì hiện trong danh sách | `HoGiaDinhServiceTest.themHoHopLeLuuDungDienTichVaHienTrongDanhSach`; `HoGiaDinhDaoJdbcIT.a_themHoGiaDinh_TraVeDungDanhSachVaSoThanhVien` | |
| US-001 | AC-002 | Lưu đúng diện tích đã nhập | `HoGiaDinhServiceTest.themHoHopLeLuuDungDienTichVaHienTrongDanhSach`; `DienTichTest` (cách hiện diện tích) | |
| US-001 | AC-003 | Thiếu thông tin bắt buộc thì báo, không lưu | `HoGiaDinhServiceTest.thieuThongTinBatBuocBaoTruongConThieuVaKhongLuu` | |
| US-001 | AC-004 | Trùng mã căn hộ thì báo, không lưu | `HoGiaDinhServiceTest.trungMaCanHoDangOBaoTrungVaKhongLuu`; `HoGiaDinhDaoJdbcIT.c_tonTaiMaCanHoDangO_KiemTraChinhXac` | |
| US-002 | AC-005 | Thêm nhân khẩu, cập nhật số thành viên | `NhanKhauDaoJdbcIT.themVaLayNhanKhau_ThanhCong`; `HoGiaDinhDaoJdbcIT.a_themHoGiaDinh_TraVeDungDanhSachVaSoThanhVien`; `CuDanDaoJdbcIT.chiDemHoVaNhanKhauDangO` | |
| US-002 | AC-006 | Lưu quan hệ với chủ hộ | `NhanKhauServiceTest.quanHeBoMe_LuuDungMa`, `quanHeKhongHopLe_BaoLoi`, `nhanQuanHe_HienChu`; `NhanKhauCuTruDaoJdbcIT.luuQuanHeBoMe` | |
| US-002 | AC-007 | Chủ hộ thứ hai bị từ chối | `NhanKhauServiceTest.themChuHoThuHai_BaoLoi` | |
| US-002 | AC-008 | Trùng số CCCD bị chặn | `NhanKhauServiceTest.themNhanKhau_TrungCccd_BaoLoi`; `HoGiaDinhDaoJdbcIT.d_tonTaiCccdDangO_KiemTraChinhXac` | |
| US-003 | AC-009 | Ghi tạm trú, tạm vắng có ngày bắt đầu, kết thúc | `TamTruTamVangServiceTest.tamVangChoNguoiThuongTru_DuocLuu`; `TamTruTamVangDaoJdbcIT.themVaLayKhaiBao_ThanhCong`; `NhanKhauCuTruDaoJdbcIT.tamTruLuuCungDotDauTien` | |
| US-003 | AC-010 | Thiếu ngày thì báo lỗi | `TamTruTamVangServiceTest.thieuNgayBatDau_BaoLoi`, `thieuNgayKetThuc_BaoLoi` | |
| US-003 | AC-011 | Ngày kết thúc trước ngày bắt đầu bị từ chối | `TamTruTamVangServiceTest.themKhaiBao_NgayBatDauLonHonNgayKetThuc_BaoLoi`; `TamTruTamVangDaoJdbcIT.dotChongNgay_DaoTuChoiVaKhongGhiNhatKy` | |
| US-004 | AC-012 | Lập danh sách tạm vắng gồm họ tên, căn hộ, thời gian | `BaoCaoNhanKhauServiceTest.lapBaoCao_TraVeDanhSachTheoNgayDuocChon`, `lapBaoCao_ThieuNgay_BaoLoi`, `thuQuyKhongDuocLapBaoCao` | Màn Báo cáo nhân khẩu: chọn ngày, bấm "Lập báo cáo", bảng có đủ cột |
| US-004 | AC-013 | Không có ai tạm vắng thì báo không có dữ liệu | `BaoCaoNhanKhauServiceTest.lapBaoCao_KhongCoDuLieu_TraVeDanhSachRong` | Chọn ngày không có ai tạm vắng: hiện "Không có dữ liệu nhân khẩu tạm vắng tại ngày …", nút "Xuất Excel", "In báo cáo" bị khóa |
| US-004 | AC-014 | Xuất tệp đủ các trường | `XuatExcelTest.xuatTamVang_TaoTepDuCotVaDuLieu`, `xuatBang_SaiSoCot_BaoLoi` | Bấm "In báo cáo", chọn máy in PDF: tệp có đủ cột |
| US-026 | AC-073 | Đổi chủ hộ, hộ vẫn đúng một chủ hộ | `NhanKhauServiceTest.doiChuHo_HopLe_GoiDao`; `NhanKhauDaoJdbcIT.doiChuHo_ThanhCongVaGhiBienDongNhatKy`, `doiChuHo_ChuHoCuRoiHo_DanhDauChuyenDi`; `ChuyenDiIT.doiChuHoRoiHoDungPhanChuyenDi` | |
| US-026 | AC-074 | Hộ không còn thành viên khác thì từ chối | `NhanKhauDaoJdbcIT.doiChuHo_HoChiCoMotNguoi_TuChoi`; `ChuyenDiIT.chuHoKhongChuyenDiMotMinh` | |
| US-026 | AC-075 | Chọn thành viên đã chuyển đi thì từ chối, giữ chủ hộ | `NhanKhauDaoJdbcIT.ac075_chonThanhVienDaChuyenDiThiGiuNguyenChuHo` (thêm ở PR này) | |
| US-027 | AC-076 | Thêm hộ, nhân khẩu, chuyển đi ghi một dòng lịch sử mỗi người | `BienDongNhanKhauDaoJdbcIT.themHoVaNhanKhauVaTamVang_GhiDuLichSuMoiNhatTruoc`; `ChuyenDiIT.thanhVienChuyenDiGhiBienDongVaNhatKy`, `hoChuyenDiCungMoiNhanKhauVaGiuKhoanPhaiNop` | |
| US-027 | AC-077 | Đợt tạm trú, tạm vắng có dòng lịch sử kèm ngày | `BienDongNhanKhauDaoJdbcIT.themHoVaNhanKhauVaTamVang_GhiDuLichSuMoiNhatTruoc` | |
| US-027 | AC-078 | Thao tác lỗi thì không ghi lịch sử | `BienDongNhanKhauDaoJdbcIT.loiGhiNhatKy_RollbackKhongDeLaiLichSuBienDong`; `ChuyenDiIT.hoChuyenDiLoiNhatKyThiKhongLuuGi`, `thanhVienChuyenDiLoiNhatKyThiKhongLuuGi` | |
| US-027 | AC-079 | Xem lịch sử theo hộ, mới nhất trước, không sửa xóa được | `BienDongNhanKhauServiceTest.quanTriVienXemDuocLichSuTheoHo`; `BienDongNhanKhauDaoJdbcIT.themHoVaNhanKhauVaTamVang_GhiDuLichSuMoiNhatTruoc` | Màn Nhân khẩu, nút "Lịch sử biến động": danh sách chỉ đọc, không có nút sửa, xóa |
| US-028 | AC-080 | Sửa thông tin hộ, danh sách hiện thông tin mới | `SuaHoIT.ac080_ac083_capNhatVaGhiMotDongNhatKy`, `hoDaChuyenDiHoacKhongCoThiTuChoi`, `doiNgayChuyenDenThiLichSuDoiTheo`; `HoGiaDinhServiceTest.ac080_suaHoChuanHoaRoiGoiDao` | SH-01, SH-10, SH-11 |
| US-028 | AC-081 | Thiếu hoặc sai dữ liệu thì báo đúng trường, không lưu | `HoGiaDinhServiceTest.ac081_suaHoSaiDuLieuThiBaoDungTruongVaKhongLuu` | SH-02 – SH-04 |
| US-028 | AC-082 | Sửa diện tích: nhắc trước khi lưu, tháng đã chốt giữ nguyên | `SuaHoIT.ac082_thangDaChotGiuNguyenSoTien`; `HoGiaDinhServiceTest.ac082_chiNhacKhiDoiDienTichCuaHoDaChot` | SH-05, SH-06 |
| US-028 | AC-083 | Nhật ký `SUA_HO` cùng giao dịch | `SuaHoIT.ac080_ac083_capNhatVaGhiMotDongNhatKy`, `ghiNhatKyLoiThiRollback` | SH-06 – SH-09 |
| US-029 | AC-084 | Sửa nhân khẩu, mọi màn dùng thông tin mới | `NhanKhauServiceTest.ac084_suaChuanHoaLyLichRoiGoiDao`; `SuaNhanKhauIT.ac084_ac088_luuDuBayTruongVaGhiMotDongNhatKy`, `nguoiDaChuyenDiThiTuChoi` | SN-01, SN-02, SN-12 |
| US-029 | AC-085 | Thiếu, sai hoặc trùng CCCD thì báo, không lưu | `NhanKhauServiceTest.ac085_thieuSaiHoacTrungThiBaoVaKhongLuu`, `chuaCoCccdThiKhongNhanNgayCapNoiCap`; `SuaNhanKhauIT.ac085_cccdTrungNguoiKhacBiCsdlChan` | SN-03 – SN-06 |
| US-029 | AC-086 | Không đổi quan hệ từ hoặc sang Chủ hộ | `SuaNhanKhauIT.ac086_khongDoiDuocChuHoQuaChucNangSua` | SN-07, SN-08 |
| US-029 | AC-087 | Chỉ Quản trị viên thấy, sửa dân tộc, tôn giáo | `NhanKhauServiceTest.khongDuQuyenThiKhongXemKhongSuaDuoc`; `SuaNhanKhauIT.biDoiVaiTroGiuaChungThiKhongSuaDuoc` | SN-09 |
| US-029 | AC-088 | Nhật ký `SUA_NHAN_KHAU`, không có biến động mới | `SuaNhanKhauIT.ac084_ac088_luuDuBayTruongVaGhiMotDongNhatKy`, `khongThayDoiThiKhongGhi`, `ghiNhatKyLoiThiRollback` | SN-10, SN-11 |
| US-031 | AC-094 | Sửa đợt, báo cáo tạm vắng dùng thông tin mới | `TamTruTamVangServiceTest.ac094_suaDotChuanHoaRoiGoiDao`; `SuaTamTruTamVangIT.ac094_ac097_suaDotThiLichSuVaBaoCaoDungNgayMoi` | SD-01, SD-02 |
| US-031 | AC-095 | Thiếu ngày, sai ngày, trùng số giấy, sai nơi đến thì báo | `TamTruTamVangServiceTest.ac095_thieuNgaySaiThuTuHoacGhiNoiDenChoTamTru`; `SuaTamTruTamVangIT.ac095_chongDotKhacHoacTrungSoGiayBiTuChoi`, `ac095_khongDoiSangTamTruChoNguoiThuongTru` | SD-03 – SD-07 |
| US-031 | AC-096 | Không đổi được người của đợt | `SuaTamTruTamVangIT.ac096_nguoiCuaDotKhongDoi` | SD-08 |
| US-031 | AC-097 | Nhật ký và lịch sử biến động theo ngày mới | `SuaTamTruTamVangIT.ac094_ac097_suaDotThiLichSuVaBaoCaoDungNgayMoi`, `ac097_ghiNhatKyLoiThiRollbackCaLichSu` | SD-09, SD-10 |
| US-032 | AC-098 | Danh sách người đang tạm trú tại ngày chọn | `BaoCaoNhanKhauDaoJdbcIT.ac098_tamTruCoNoiThuongTruSoGiayVaDungThoiHan`, `ac098_tamTruCuaNguoiHoDaChuyenDiKhongCoTrongDanhSach`; `BaoCaoNhanKhauServiceTest.ac098_lapDanhSachTamTruTheoNgayDuocChon` | TT-01 – TT-03 |
| US-032 | AC-099 | Không có ai thì báo, không tạo tệp | Chạy tay TT-04 | TT-04 |
| US-032 | AC-100 | Xuất Excel, in nhiều trang có xem trước | `XuatExcelTest.ac100_xuatTamTruDuCot`; xem trước chạy tay, chưa in ra máy in | TT-05, TT-06 |

Nhận xét: mọi AC của US-001 – US-004, US-026, US-027 đều có test tự động;
AC-075 trước đây chưa có, đã thêm ở PR #130. AC-013, AC-014 có thêm bước kiểm thử tay vì phần
khóa nút và bản in nằm ở màn hình. Riêng phần "không sửa, xóa được" của AC-079 kiểm
bằng tay vì đó là việc màn hình không có nút sửa, xóa.

### 5.2. Khoản thu và thu phí

| Story | AC | Nội dung ngắn | Test tự động | Kiểm thử tay |
|---|---|---|---|---|
| US-005 | AC-015 | Phí dịch vụ = diện tích × đơn giá | `KhoanPhiServiceTest.ac015_tinhPhiDichVuTheoDienTichVaDonGia`; `ChotCongNoServiceTest.soTienLamTronDenDong` | |
| US-005 | AC-016 | Phí quản lý mặc định 7.000 đ/m², đổi được | `KhoanPhiServiceTest.ac016_quanTriVienCapNhatDonGiaPhiQuanLy`, `bienDonGiaPhiQuanLy`; `KhoanPhiDaoJdbcIT.capNhatDonGiaVaGhiNhatKy` | |
| US-005 | AC-017 | Đơn giá ngoài 2.500–16.500 đ/m² bị chặn | `KhoanPhiServiceTest.ac017_bienDonGiaPhiDichVu`, `ac017_donGiaPhiDichVuDuoi2500BiChan`, `ac017_donGiaPhiDichVuTren16500BiChan` | |
| US-005 | AC-018 | Tổng tiền hiển thị chính xác | `KhoanPhiServiceTest.ac018_tinhPhiQuanLyLamTronChinhXac`, `ac018_lamTronNuaDongLen` | Mục "Tính thử phí theo diện tích" hiện đúng phí dịch vụ, phí quản lý và tổng |
| US-006 | AC-019 | Tạo quỹ, quỹ xuất hiện trong danh mục | `KhoanPhiServiceTest.ac019_taoKhoanTuNguyenThanhCong`; `KhoanPhiDaoJdbcIT.themVaLayDanhSachKhoanTuNguyen` | |
| US-006 | AC-020 | Trùng tên trong cùng đợt thì báo | `KhoanPhiServiceTest.ac020_trungTenTrongCungDotBiChan`; `KhoanPhiDaoJdbcIT.tonTaiTenTrongDot` | |
| US-006 | AC-021 | Không nhập số tiền cố định vẫn lưu được | `KhoanPhiServiceTest.ac021_khoanTuNguyenKhongNhapSoTienCoDinhVanLuuDuoc` | |
| US-009 | AC-027 | Chốt công nợ tạo khoản cho mọi hộ đang ở | `ChotCongNoServiceTest.ac027_taoKhoanChoMoiHoDangOVaMoiKhoanBatBuoc`, `giaDinh32_chotBuThangCuChiTinhHoVaKhoanCoTrongThang`; `ChotCongNoIT.chotTaoKhoanChoHoDangOVaBoQuaHoDaChuyenDi` | Màn Chốt công nợ: chốt tháng hiện tại, bảng hiện đủ khoản của các hộ đang ở |
| US-009 | AC-028 | Chốt lại cùng tháng không tạo trùng | `ChotCongNoServiceTest.ac028_chotLaiCungThangKhongTaoTrung`, `chotLaiChiBoSungHoMoiChuyenDen`, `chotLaiChiDemHoCoKhoanMoi`; `ChotCongNoIT.chotTrungThangKhongTaoTrung`, `chotLaiChiDemHoCoKhoanMoi`, `csdlChanTrungThangVaTrungKhoan` | Bấm "Chốt công nợ" lần hai: báo đã chốt đủ, không có khoản mới |
| US-009 | AC-029 | Hộ chưa có diện tích bị bỏ qua, có cảnh báo | `ChotCongNoServiceTest.ac029_hoChuaCoDienTichBiBoQuaVaCanhBao` | |
| US-008 | AC-025 | Khoản chưa thanh toán thì lưu giá trị mới | `ChotCongNoServiceTest.ac025_suaSoTienLuuGiaTriMoiVaGiuSoTienGoc`, `giaDinh33_suaVe0dVaSuaLaiLonHon0d`, `giaDinh51_thuQuyDuocSuaSoTien`, `suaSoTienKhongHopLeBiTuChoi`; `ChotCongNoIT.ac025_suaSoTienGiuSoTienGocVaGhiNhatKy`; `ChotCongNoControllerTest` (mục 3.4) | |
| US-008 | AC-026 | Khoản đã có thanh toán thì từ chối, yêu cầu hủy phiếu thu trước | `ChotCongNoServiceTest.ac026_khoanDaCoThanhToanBiTuChoiVaYeuCauHuyPhieuTruoc`, `ac026_sauKhiHuyPhieuThuDuocSuaLai`; `ChotCongNoIT.ac026_khoanDaCoPhieuThuBiChanVaHuyPhieuXongDuocSua` | ST-10, ST-11 (mục 3.4); UAT F19 |
| US-007 | AC-022 | Lưu đúng số tiền đóng góp | `DongGopServiceTest.ac024_nhieuQuyLuuRiengTungDongTrongMotPhieu`; `PhieuThuServiceTest.k11_ac022_dongGop1dCoHinhThucLaHopLe`; `DongGopControllerTest.soNguyenCoDauChamNganCachHangNghin`; `PhieuThuDaoJdbcIT.ac024_nhieuQuyMotPhieuLuuRiengTungDong` | Ghi một số tiền bất kỳ cho một quỹ, xem câu báo và số biên lai |
| US-007 | AC-023 | Ghi 0 đ là "không đóng", khác "chưa thu" | `DongGopServiceTest.ac023_ghi0dLaKhongDongVaKhongCanHinhThuc`, `giaDinh29_khongGhi0dChoQuyDaCoLanGhi`; `PhieuThuDaoJdbcIT.ac023_phieuChi0dLaKhongDongVaKhongThuTien` | Ghi 0: cột "Đã đóng góp trước đó" hiện "Không đóng góp" |
| US-007 | AC-024 | Nhiều quỹ lưu riêng từng dòng | `DongGopServiceTest.ac024_nhieuQuyLuuRiengTungDongTrongMotPhieu`; `PhieuThuDaoJdbcIT.ac024_nhieuQuyMotPhieuLuuRiengTungDong` | |
| US-010 | AC-030 | Mã phòng có thì hiện hộ và các khoản chưa đóng | `TraCuuPhiServiceTest.thuQuyTimTheoMaCanHoVaTenKhongDau`, `layCongNoBoQuaKhoanKhongDongVaTinhDungTong`; `TraCuuPhiDaoJdbcIT.traCuuGomHoChuyenDiConNoVaBoQuaKhoanKhongDong`; `TraCuuPhiControllerTest.ac030_motHoKhopThiTuChon`, `ac030_nhieuHoThiChonHoDungMaDaGo` | Thu phí, tab Tra cứu phí: gõ mã căn hộ, Enter; bảng dưới hiện các khoản chưa đóng và tổng còn nợ |
| US-010 | AC-031 | Mã phòng không có thì báo "Không tìm thấy hộ" | `TraCuuPhiControllerTest.ac031_khongCoHoKhopBaoKhongTimThayPhong` | Gõ mã không có: dưới ô tìm hiện "Không tìm thấy hộ …" |
| US-010 | AC-032 | Kết quả dưới 3 giây | `HieuNangTraCuuIT.traCuuPhiDuoi3Giay` (500 hộ, 12 tháng đã chốt) | Đo từ lúc gõ xong mã căn hộ tới khi bảng hiện, trên dữ liệu mẫu `seed.sql` (NFR-005) |
| US-014 | AC-041 | Hủy trong ngày kèm lý do, khôi phục công nợ | `PhieuThuHuyIT.ac041_huyThiCongNoVaSoLieuThuTroLaiNhuChuaThu`; `PhieuThuServiceTest.us014_thieuLyDoHoacQuaDaiThiKhongHuy` | HP-01, HP-02 |
| US-014 | AC-042 | Phiếu ngày trước không hủy được | `PhieuThuHuyIT.ac042_phieuNgayTruocKhongHuyDuocKeCaQuanTri` | HP-03 |
| US-014 | AC-043 | Giữ phiếu hủy kèm người hủy | `PhieuThuHuyIT.ac043_phieuHuyConNguyenKemNguoiHuyThoiDiemLyDoVaNhatKy` | HP-04, HP-05 |
| US-015 | AC-044 | Tháng đã chốt: thông báo cho hộ liệt kê các khoản và số tiền cần đóng | `ThongBaoPhiServiceTest.ac044_taoThongBaoChoHoGomKhoanThangVaNoThangTruoc` (khoản tháng này, nợ tháng trước, bỏ khoản 0 đ, đúng các tổng); `ThongBaoPhiDaoJdbcIT.thongBaoLoaiKhoanDaThuKhoan0dVaHoDaChuyenDiKhiInTatCa` (phần AC-044, trên MySQL); `ThongBaoPhiControllerTest` (cách ghi dòng phí theo diện tích, số xe, thu hộ, khoản đã điều chỉnh, câu nhắc hạn nộp); `ThongTinThuPhiTest` (nơi nộp, số tài khoản, giả định 75) | UAT C10 (xem trước), K2 (in ra Microsoft Print to PDF) |
| US-015 | AC-045 | Hộ không có khoản phải đóng thì báo không có khoản cần đóng | `ThongBaoPhiServiceTest.ac045_hoKhongCoKhoanCanDongBiBaoLoi` (câu báo "Hộ A-101 không có khoản phải nộp."); `ThongBaoPhiDaoJdbcIT.thongBaoLoaiKhoanDaThuKhoan0dVaHoDaChuyenDiKhiInTatCa` (phần AC-045: hộ đã thu hết) | UAT G13 |
| US-030 | AC-089 | Sửa khoản tự nguyện, danh mục và Đóng góp hiện thông tin mới | `KhoanPhiServiceTest.ac089_suaKhoanChuanHoaRoiGoiDao`; `SuaKhoanTuNguyenIT.ac089_ac093_suaDuThongTinVaGhiCuMoi` | SK-01, SK-02 |
| US-030 | AC-090 | Trùng tên trong đợt, sai ngày thì báo | `KhoanPhiServiceTest.ac090_trungTenHoacSaiNgayThiKhongLuu`; `SuaKhoanTuNguyenIT.ac090_trungTenCungDotBiCsdlChan` | SK-03, SK-04 |
| US-030 | AC-091 | Phiếu đã lập giữ nguyên; thời gian thu phải gồm ngày các phiếu | `SuaKhoanTuNguyenIT.ac091_thoiGianPhaiGomNgayPhieuChuaHuy`, `ac091_phieuDaHuyKhongChan` | SK-05 – SK-08 |
| US-030 | AC-092 | Đóng khoản, mở lại khoản | `KhoanPhiServiceTest.ac092_dongVaMoLaiGoiDao`; `SuaKhoanTuNguyenIT.ac092_dongRoiMoLaiVaKhongSuaKhoanDaDong` | SK-11 – SK-13 |
| US-030 | AC-093 | Nhật ký cùng giao dịch; không sửa khoản bắt buộc | `SuaKhoanTuNguyenIT.ac093_khoanBatBuocKhongSuaODay`, `ac093_ghiNhatKyLoiThiRollback`; `KhoanPhiServiceTest.thuQuyKhongSuaKhongDongDuocKhoan` | SK-09, SK-10, SK-13 |

Nhận xét: mọi AC của US-005 – US-009 có test tự động, kể cả AC-026 (từ
chối sửa khoản đã có thanh toán). US-010 có test tự động cho AC-030 –
AC-032; AC-032 đo ở tầng nghiệp vụ, chưa gồm thời gian vẽ giao diện. US-015
có test tự động cho AC-044, AC-045 ở tầng nghiệp vụ và trên MySQL; bản in
thật kiểm tay (K2).
AC-018, AC-027, AC-028, AC-030, AC-031 có thêm bước kiểm thử tay để xem
con số và câu báo trên màn hình.

### 5.3. Thống kê

| Story | AC | Nội dung ngắn | Test tự động | Kiểm thử tay |
|---|---|---|---|---|
| US-016 | AC-046 | Trang chính hiện tổng tiền đã thu trong tháng | `ThongKeServiceTest.ac046_tongThuChiTinhPhieuChuaHuyTrongThangHienTai`, `chuaDangNhapBiTuChoi`, `vaiTroKhongDuocPhepBiTuChoi`; `ThongKeDaoJdbcIT.ac046_chiCongPhieuChuaHuyTrongThangDuocChon` | Lập một phiếu thu rồi mở Trang chính: thẻ "Đã thu tháng này" tăng đúng số tiền |
| US-016 | AC-047 | Tháng chưa có giao dịch thì hiện 0 | `ThongKeServiceTest.ac047_thangChuaCoGiaoDichTraVeKhong`; `ThongKeDaoJdbcIT.ac047_khongCoPhieuTraVeKhong` | |
| US-017 | AC-048 | Lọc "nợ quá 3 tháng" chỉ hiện hộ nợ từ 3 tháng trở lên | `NoDongServiceTest.ac048_ac049_chiLayHoNoTuBaThangDaChot` (Service đọc với ngưỡng 3 tháng); `NoDongDaoJdbcIT.demThangNoKhongTinhKhoanDaThuVaKhoanDaSuaVeKhong` (đếm tháng nợ trên MySQL, không tính khoản đã thu, khoản 0 đ); `ThuHoTachSoThuIT.noDong_TinhCaThuHoKhoiPhucKhiHuyPhieuVaTachRoCotThuHo` | UAT G02 |
| US-017 | AC-049 | Danh sách có mã phòng, chủ hộ, số tháng nợ, tổng tiền nợ | `NoDongServiceTest.ac048_ac049_chiLayHoNoTuBaThangDaChot`; `NoDongDaoJdbcIT.demThangNoKhongTinhKhoanDaThuVaKhoanDaSuaVeKhong` (kiểm đủ bốn trường) | UAT G02: bảng có đủ bốn cột |
| US-018 | AC-050 | Xuất Excel có các cột giống mẫu thủ công cũ | `BaoCaoThuServiceTest.tongHopMoiPhieuMotDongVaCongTongTheoKhoan` (mỗi phiếu một dòng, mỗi khoản một cột, tổng theo khoản); `ThuHoThongKeVaBaoCaoTest.baoCaoThu_TachPhieuGopVaXuatExcelCoMucThuHo`, `baoCaoThu_ThangChiCoThuHoVanXuatDuocExcel` (tệp có cột theo khoản và mục "Thu hộ"); `ThuHoTachSoThuIT.thongKeVaBaoCaoThu_LoaiTienThuHoKeCaPhieuGop`. `ThuHoTachSoThuIT.ac050_ac118_baoCaoThuTuMySqlRaTepExcelDungTongVaTachThuHo` (từ MySQL ra tệp `.xlsx`, đọc lại: ô tiền kiểu số, tổng đúng, phiếu đã hủy không tính, mục "Thu hộ" tách riêng); `XuatExcelTest.baoCaoThu_CotTienVaDongTongLaSo_CongDuocTrongExcel` (thứ tự cột tiêu đề, ô số). **Chưa phủ:** chưa có mẫu sổ thu cũ để đối chiếu cột (mục 7) | UAT G03, K3 (tệp lưu qua hộp thoại, đọc lại bằng Apache POI) |
| US-018 | AC-051 | Kỳ chưa có giao dịch thì báo không có dữ liệu | `BaoCaoThuServiceTest.thangKhongCoPhieuTraBaoCaoRong` (Service trả báo cáo rỗng); `BaoCaoThuControllerTest.ac051_thangKhongCoPhieuThuBaoKhongCoDuLieu` (câu báo "Tháng MM/yyyy không có dữ liệu thu."); `XuatExcelTest.ac051_baoCaoThuRongBiTuChoiVaKhongTaoTep` | UAT G05 |
| US-019 | AC-052 | Chọn khoản và đợt thu thì hiện tổng thu của khoản đó | `ThongKeKhoanThuServiceTest.ac052_thongKeKhoanBatBuocTheoThangDaChot`; `ThongKeKhoanThuDaoJdbcIT.ac052_khoanBatBuocChiTinhPhieuChuaHuyTheoThang`, `ac052_quyTuNguyenChiTinhGiaoDichTrongKhoangVaChuaHuy` | UAT G06 |
| US-019 | AC-053 | Khoản chưa có giao dịch thì tổng thu bằng 0 | `ThongKeKhoanThuServiceTest.ac053_khongCoGiaoDichTongBangKhong`; `ThongKeKhoanThuDaoJdbcIT.ac053_khoanKhongCoGiaoDichTraVeKhong` | UAT G07 |

Nhận xét: hai AC của US-016 có test tự động ở cả lớp nghiệp vụ và truy vấn
MySQL; phiếu đã hủy không được cộng. US-017 và US-019 cũng có test ở cả hai
tầng. US-018 còn AC-050 chưa đủ: có test cho cách tổng hợp, thứ tự cột và
nội dung tệp đi từ MySQL, nhưng chưa có mẫu cũ để đối chiếu cột; phần này
mới kiểm tay ở UAT (G03, K3) theo bản ứng dụng xuất.

### 5.4. Hệ thống

| Story | AC | Nội dung ngắn | Test tự động | Kiểm thử tay |
|---|---|---|---|---|
| US-020 | AC-054 | Tạo tài khoản hợp lệ | `TaiKhoanServiceTest.ac054TaoTaiKhoanHopLe`; `TaiKhoanDaoJdbcIT.ac054GhiTaiKhoanMoi` | |
| US-020 | AC-055 | Trùng tên đăng nhập thì báo | `TaiKhoanServiceTest.ac055BaoTrungTenDangNhap`; `TaiKhoanDaoJdbcIT.ac055TrungTenDangNhapTraFalse` | |
| US-020 | AC-056 | Mật khẩu ngắn hơn 8 ký tự thì báo | `TaiKhoanServiceTest.ac056BaoMatKhauQuaNgan`, `matKhauDuTamKyTuLaDuoc` | |
| US-021 | AC-057 | Đúng thông tin thì vào được | `DangNhapServiceTest.ac057DungThongTinThiVaoDuocVaCoPhien`, `tenDangNhapKhongPhanBietHoaThuong` | |
| US-021 | AC-058 | Sai mật khẩu bị từ chối | `DangNhapServiceTest.ac058SaiMatKhauBiTuChoiVaKhongCoPhien`, `ac058SaiTenBaoCungMotCauVaVanKiemTraMatKhau`, `ac058MatKhauKhongBiCatKhoangTrangVaPhanBietHoaThuong` | |
| US-021 | AC-059 | Chưa đăng nhập thì phải đăng nhập | `DieuHuongTest.ac059ChuaDangNhapThiVeManDangNhap` | |
| US-022 | AC-060 | Thủ quỹ chỉ dùng thu phí và tra cứu | `PhanQuyenTest.ac060ThuQuyChiThuPhiVaTraCuu`; `TaiKhoanServiceTest.ac060ThuQuyKhongDuocQuanLyTaiKhoan`; `ManHinhTest.bangQuyenKhopPhanQuyenMd` | Đăng nhập Thủ quỹ: menu chỉ có các mục theo [phan-quyen.md](../design/phan-quyen.md) |
| US-022 | AC-061 | Quản trị viên dùng mọi chức năng | `PhanQuyenTest.ac061QuanTriVienDungMoiChucNang`; `TaiKhoanServiceTest.ac061QuanTriVienXemDanhSachTaiKhoan` | |
| US-022 | AC-062 | Người không có quyền không thấy nhân khẩu, công nợ của hộ | `HoGiaDinhServiceTest.thuQuyKhongDuocXemDanhSachHo`; `NhanKhauServiceTest.thuQuyKhongDuocXemThanhVienHo`; `TamTruTamVangServiceTest.thuQuyKhongDuocXemTamTruTamVang`; `BienDongNhanKhauServiceTest.thuQuyKhongDuocXemLichSu`; `PhanQuyenTest.chuaDangNhapBiTuChoiMoiChucNang`; `TraCuuPhiServiceTest.chuaDangNhap_BiTuChoi` (công nợ của hộ) | |
| US-023 | AC-063 | Đổi mật khẩu khi mật khẩu cũ đúng | `TaiKhoanServiceTest.ac063DoiMatKhauKhiMatKhauCuDung`; `TaiKhoanDaoJdbcIT.ac063DoiMatKhau` | |
| US-023 | AC-064 | Mật khẩu cũ sai thì từ chối | `TaiKhoanServiceTest.ac064MatKhauCuSaiThiTuChoi` | |
| US-023 | AC-065 | Sửa thông tin cá nhân | `TaiKhoanServiceTest.ac065SuaHoTenVaSoDienThoai`, `ac065DeTrongSoDienThoaiThiXoaSo`; `TaiKhoanDaoJdbcIT.ac065CapNhatThongTin` | |
| TS-001 | AC-066 | Sao lưu định kỳ, ghi thời điểm | **Chưa có** test tự động | Chạy script sao lưu; tệp SQL không rỗng, nhật ký ghi thành công, chạy lại trong ngày thì bỏ qua ([backup-restore.md](../backup-restore.md)) |
| TS-001 | AC-067 | Khôi phục đủ dữ liệu | **Chưa có** test tự động | Khôi phục vào `bluemoon_restore_test`, đối chiếu số bản ghi `ho_gia_dinh`, `nhan_khau`, `phieu_thu` |
| TS-002 | AC-068 | Ghi nhật ký người sửa, nội dung, thời điểm | `NhatKyDaoJdbcIT.ghiCungGiaoDichVaRollbackCungNghiepVu`, `ghiVaCommitThiDongThoiTonTai`; `ChotCongNoIT.ghiNhatKyLoiThiRollbackToanBo`; `TaiKhoanDaoJdbcIT.datLaiMatKhauGhiNhatKyKhongLoMatKhau`; `ThaoTacTest` | |
| TS-002 | AC-069 | Xem nhật ký theo thời gian, không sửa xóa được | `NhatKyServiceTest.quanTriVienXemDuocKemTongSoDong`, `thuQuyKhongDuocXemNhatKy`; `TraCuuDayDuIT.nhatKyLocTheoNgayNguoiThaoTacVaChu`; `NhatKyDaoJdbcIT.khongTheSuaHoacXoaNhatKy` | |
| TS-003 | AC-070 | Ứng dụng kết nối CSDL tập trung | `KetNoiCsdlTest.docDuCauHinh`, `thieuTepThiBaoLoi`, `thieuUrlThiBaoLoi`; `LoiCsdlTest` | Mở ứng dụng khi MySQL tắt: hộp thoại báo lỗi rồi thoát |
| TS-003 | AC-071 | Máy khác thấy dữ liệu vừa ghi | `CuDanDaoJdbcIT.ac071MayKhacThayDuLieuVuaGhi` | |

Nhận xét: nhóm Hệ thống còn hai AC chưa có test tự động là AC-066 và
AC-067 (sao lưu, khôi phục), vì chúng chạy bằng script của hệ điều hành
và cần một máy chủ MySQL thứ hai; hai AC này đã có bước kiểm thử tay. AC-062
đủ cả phần nhân khẩu và phần công nợ của hộ (tra cứu phí, US-010).

### 5.5. Tổng hợp

Đếm theo các bảng ở mục 5.1 – 5.4. "Chưa đủ" là AC có test tự động nhưng
chưa phủ hết nội dung AC; phần còn thiếu ghi ở ô "Test tự động" của AC đó.

| Nhóm | Số AC trong bảng | Có test tự động | Chỉ kiểm thử tay | Chưa đủ |
|---|---|---|---|---|
| Cư trú | 37 | 36 | 1 (AC-099) | 0 |
| Khoản thu và thu phí | 28 | 28 | 0 | 0 |
| Thống kê | 8 | 7 | 0 | 1 (AC-050) |
| Hệ thống | 18 | 16 | 2 (AC-066, AC-067) | 0 |
| **Tổng** | **91** | **87** | **3** | **1** |

Bảng chưa gồm AC-033 – AC-040 (US-011 – US-013, thu phí, biên lai; test ở
mục 3.3), AC-072 (TS-004, chờ người dùng thật, mục 7) và AC-101 –
AC-119 (v2.0, ở [uat-v2.md](uat-v2.md)). Bản v1.0.0 có 388 test đơn vị và
145 test tích hợp (mục 6); đối chiếu AC theo story ở mục 5.1 – 5.4 và
uat-lan-2.md.

## 6. Kết quả chạy test

Mục này ghi kết quả của lần chạy thật gần nhất. Số test tích hợp lấy từ
job `build-mysql` của CI vì máy người viết không đặt biến môi trường
`BLUEMOON_DB_*`.

| Lần chạy | Ngày | Lệnh | Số test | Lỗi | Bỏ qua |
|---|---|---|---|---|---|
| Kiểm thử đơn vị, máy người viết, nhánh phát hành v0.4.0 | 14/12/2026 | `mvn clean verify` | 365 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, CI job `build-mysql` trên `main` 9520fcc | 14/12/2026 | `mvn -B verify -Pmysql` | 365 đơn vị + 125 tích hợp = 490 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, máy người viết, CSDL tạm riêng, `main` af7438a (bản phát hành v1.0.0) | 15/12/2026 | `mvn clean verify -Pmysql` | 388 đơn vị (50 lớp) + 145 tích hợp (26 lớp) = 533 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, CI job `build-mysql`, bản phát hành v2.0.0 (188e423) | 21/12/2026 | `mvn -B verify -Pmysql` | 427 đơn vị + 157 tích hợp = 584 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, máy người viết, CSDL `bluemoon_test`, nhánh `test/bo-sung-kiem-thu-dong-goi` | 22/12/2026 | `mvn clean verify -Pmysql` | 432 đơn vị + 158 tích hợp = 590 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, máy người viết, CSDL `bluemoon_test`, nhánh `release/v2.0.1` | 22/12/2026 | `mvn clean verify -Pmysql` | 455 đơn vị + 159 tích hợp = 614 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, máy người viết, CSDL `bluemoon_test`, nhánh `fix/ra-soat-giao-dien` | 25/12/2026 | `mvn test`, rồi test tích hợp (`-Pmysql`) và Checkstyle | 755 đơn vị + 221 tích hợp = 976 | 0 | 0 |
| Kiểm thử đơn vị và tích hợp, máy người viết, CSDL `bluemoon_test`, nhánh `release/v2.1.0` | 25/12/2026 | `mvn clean verify -Pmysql` | 755 đơn vị + 221 tích hợp = 976 | 0 | 0 |

Hai dòng đầu là bản v0.4.0; dòng thứ ba là bản v1.0.0, chạy trên af7438a; sau
đó #192, #193 thêm test, CI `main` ở bc9c2dc và 646d5b9 xanh. Dòng thứ năm là bản
đang phát triển sau v2.0.0: #211 thêm 3 test đơn vị, nhánh này thêm 2 test đơn
vị và 1 test tích hợp. Dòng thứ sáu là bản v2.0.1: #215 – #217 thêm 23 test đơn vị
và 1 test tích hợp; chạy tay ở [v2.0.1.md](../releases/v2.0.1.md#kiểm-thử).
Dòng thứ bảy là bản đang phát triển sau v2.0.1, gồm #244 và #245. Dòng cuối là bản
v2.1.0: #246, #247 chỉ đổi tài liệu và script nên số test không đổi; phần kiểm khác ở
[v2.1.0.md](../releases/v2.1.0.md#kiểm-thử).
Số test theo nhóm lớp dưới đây là của bản
v0.4.0; bản v1.0.0 chưa tách theo nhóm. UAT: 98 bước, 95 đạt ngay, 3
lỗi đã sửa và chạy lại đạt; K1 – K8 ở [uat-lan-2.md](uat-lan-2.md).

Chạy tay bổ sung ngày 22/12/2026: chín ca trước đó chưa chạy là SN-01,
SK-01, SK-02, SK-11, SK-13, SD-01, SD-02, TT-05, TT-06, cả chín đều đạt.
Chạy ứng dụng thật trên CSDL riêng `bluemoon_uat` (dữ liệu `seed.sql` và
`uat-du-lieu.sql`), tài khoản `admin`; các bước bấm, nhập do một script điều
khiển, ảnh ở [anh/bo-sung](anh/bo-sung). Riêng TT-05, TT-06 thêm sẵn 40 người
tạm trú bằng SQL để danh sách dài nhiều trang: tệp Excel có đủ 41 người và 10
cột; bản in có 5 trang, đủ 41 người, in ra Microsoft Print to PDF chứ chưa
phải máy in giấy.

Số test theo nhóm lớp ở bản v0.4.0:

| Nhóm | Số lớp | Số test |
|---|---|---|
| Nghiệp vụ (`service`) | 20 | 254 |
| Tiện ích, cấu hình, mô hình, giao diện (`util`, `config`, `model`, `dao`, `controller`; không cần MySQL) | 24 | 111 |
| Tích hợp MySQL (`*IT`) | 25 | 125 |

So với bản v0.3.0 (304 đơn vị, 72 tích hợp): thêm test cho thông báo phí,
hộ nợ đọng, báo cáo thu, thống kê theo khoản thu, US-028 – US-032 và đo thời
gian các màn tra cứu (NFR-005).

## 7. Hạn chế và việc còn lại

Mục này nói rõ phần chưa kiểm được và kế hoạch bổ sung.

| Việc còn lại | Lý do | Khi nào |
|---|---|---|
| AC-032 mới đo ở tầng nghiệp vụ, chưa gồm vẽ giao diện và máy dùng thật | `HieuNangTraCuuIT` không mở màn hình | Đo trên máy dùng thật |
| AC-066, AC-067 chưa có test tự động | Sao lưu chạy bằng script hệ điều hành, khôi phục cần CSDL thứ hai | Kiểm tay: UAT H16, H17, K5 (đạt một phần), K6 |
| Khổ ngang ra Microsoft Print to PDF bị xoay 90° | Đã in ra giấy trên máy thật ngày 25/12/2026, không lưu lại biên bản từng mẫu | Chưa có lịch |
| AC-072: người lớn tuổi thử thu một hộ (K8) | Cần người dùng thật; đo 5 bước ở H15 | Chờ người dùng thật, không chặn phát hành |
| AC-050: chưa có mẫu sổ thu cũ để đối chiếu | Nhóm không có mẫu; cột kiểm theo bản ứng dụng xuất | Khi có mẫu |
| Kiểm thử giao diện chưa tự động | Màn hình JavaFX kiểm bằng tay (UAT: 98 bước, ảnh chụp) | Giữ kiểm tay |
