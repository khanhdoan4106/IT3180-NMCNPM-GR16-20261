# Phương án giao diện 1

Phương án làm đẹp giao diện dựa trên thiết kế Figma (#70) và [ui.md](ui.md).
Phương án này giữ nguyên bố cục trái – đầu – thân, bảng màu A và mọi quy tắc
tương phản, cỡ chữ. Nghiệp vụ, DAO và model không đổi. Ảnh chụp ở
[anh/phuong-an-1](anh/phuong-an-1), gồm bản trước và bản sau ở cỡ
1440×1024.

## Thay đổi

| Phần | Trước | Sau |
|---|---|---|
| Menu trái | Ô viết tắt hai chữ (HG, NK…) | Biểu tượng 20 px cho từng mục (`BieuTuong`). Màn chưa có biểu tượng vẫn dùng `VietTat` |
| Thanh đầu | Đường dẫn và dòng phụ cố định "Quản lý vận hành chung cư"; tên người đăng nhập lặp lại với thẻ cuối menu | Đường dẫn bên trái, ngày hôm nay bên phải. Người đăng nhập chỉ hiện ở thẻ cuối menu, cạnh nút Đăng xuất |
| Khung, thẻ | Phẳng, chỉ có viền | Thêm bóng đổ rất nhẹ. Khung cách nhau 24, đệm trong 24 |
| Trang chính | Ô chữ HG/NK/TH; thẻ rộng không đều | Biểu tượng trong ô bo tròn; ba thẻ chia đều chiều ngang, chữ tự xuống dòng ở 1120×645. Thẻ nhắc chốt công nợ có vạch màu cảnh báo. Biểu đồ bỏ nền xám |
| Bảng | Tiêu đề cột căn giữa, ô căn trái; cột tiền viết `style` trong FXML | Tiêu đề căn trái như ô. Cột số và tiền dùng lớp `cot-so` nên căn phải cả tiêu đề. Dòng đổi nền khi rê chuột. Bảng viền mờ bo 8. Ô và tiêu đề cột lề 6 px mỗi bên; cột cố định rộng bằng chữ dài nhất + 18 px |
| Nhãn trạng thái | Chỉ có chữ | Thêm chấm tròn cùng màu chữ đứng trước |
| Đăng nhập | Nửa trái một màu phẳng; form không có khung | Nửa trái chuyển màu nhẹ, có vòng tròn trang trí mờ và ba dòng chức năng chính. Form nằm trong khung trắng rộng tối đa 440 px |
| Trang chưa xây dựng | Ba dòng chữ trơn | Khung báo trống căn giữa, có biểu tượng |
| Ô chỉ xem | Giống ô nhập | Ô `TextField` không sửa được có nền nhạt |
| Chữ hiển thị | "Quản lý nhân khẩu" (menu ghi "Nhân khẩu"); "Vui lòng chọn một hộ gia đình ở trên."; "Số liệu cư dân hiện tại." | "Nhân khẩu"; "Chọn một hộ gia đình ở trên để xem thành viên." hoặc "… để xem lịch sử khai báo."; "Số liệu cư dân và tình hình thu phí." |

Biểu tượng vẽ bằng `SVGPath`, đường vẽ lấy từ bộ Material Design Icons
(gói `@mdi/js` 7.4.47, giấy phép Apache 2.0), nên không thêm thư viện vào
`pom.xml`.

## Chưa làm trong phương án này

Hai việc dưới đây đã làm ở [giao diện hoàn thiện](giao-dien-hoan-thien.md).

- Lưới form 3 cột tự xuống 2 cột khi cửa sổ hẹp. Việc này cần sửa từng
  `GridPane` hoặc viết lớp tiện ích riêng.
- Ở 1366 px, bảng Hộ gia đình, Nhân khẩu và Báo cáo nhân khẩu hiện đủ chữ
  nhưng phải cuộn ngang, vì tổng bề rộng cột lớn hơn khung. Muốn vừa khung
  thì phải bỏ hoặc gộp cột.
- Bảng ít dòng vẫn cao theo khung. Chiều cao bảng đang do `VBox.vgrow`
  của từng màn quyết định.
