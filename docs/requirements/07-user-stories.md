# 07. User Stories và Acceptance Criteria

## EPIC-01: Quản lý hộ gia đình và nhân khẩu

### US-001: Quản lý hộ gia đình

Là Ban quản trị, tôi muốn thêm thông tin hộ gia đình và diện tích căn hộ khi cư dân mới chuyển đến, để quản lý cư dân và làm cơ sở tính phí.

- **Epic / Feature:** EPIC-01 / F-01
- **Nguồn:** RAW-001
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** TS-003

**Acceptance Criteria**

- **AC-001:** **Giả sử** BQT đã đăng nhập, **khi** nhập đầy đủ mã căn hộ, tên chủ hộ, diện tích rồi lưu, **thì** hệ thống tạo hộ gia đình mới và hiển thị trong danh sách.
- **AC-002:** **Giả sử** đang nhập thông tin căn hộ, **khi** nhập diện tích căn hộ (m²), **thì** hệ thống lưu đúng giá trị diện tích đã nhập.
- **AC-003:** **Giả sử** thiếu thông tin bắt buộc, **khi** nhấn lưu, **thì** hệ thống báo các trường còn thiếu và không lưu.
- **AC-004:** **Giả sử** mã căn hộ đã tồn tại, **khi** thêm hộ trùng mã căn hộ, **thì** hệ thống báo trùng và không lưu.

### US-002: Quản lý nhân khẩu

Là Ban quản trị, tôi muốn lưu thông tin nhân khẩu và quan hệ với chủ hộ, để quản lý chính xác thành viên từng hộ.

- **Epic / Feature:** EPIC-01 / F-02
- **Nguồn:** RAW-002, RAW-003
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-001

**Acceptance Criteria**

- **AC-005:** **Giả sử** hộ đã tồn tại, **khi** thêm nhân khẩu với họ tên, ngày sinh, giới tính, số CCCD, **thì** hệ thống lưu nhân khẩu vào hộ và cập nhật số thành viên.
- **AC-006:** **Giả sử** đang khai báo nhân khẩu, **khi** chọn quan hệ với chủ hộ (chủ hộ, vợ/chồng, con, khác), **thì** hệ thống lưu quan hệ đã chọn.
- **AC-007:** **Giả sử** hộ đã có chủ hộ, **khi** khai báo thêm một chủ hộ thứ hai, **thì** hệ thống từ chối và báo mỗi hộ chỉ có một chủ hộ.
- **AC-008:** **Giả sử** số CCCD đã tồn tại, **khi** lưu nhân khẩu mới, **thì** hệ thống cảnh báo trùng số CCCD.

### US-003: Tạm trú, tạm vắng

Là Ban quản trị, tôi muốn ghi nhận tạm trú, tạm vắng kèm ngày bắt đầu và kết thúc, để theo dõi biến động nhân khẩu.

- **Epic / Feature:** EPIC-01 / F-03
- **Nguồn:** RAW-004, RAW-005
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-002

**Acceptance Criteria**

- **AC-009:** **Giả sử** nhân khẩu thuộc một hộ, **khi** ghi nhận tạm trú hoặc tạm vắng với ngày bắt đầu và ngày kết thúc, **thì** hệ thống lưu và cập nhật trạng thái cư trú.
- **AC-010:** **Giả sử** đang ghi nhận tạm trú/tạm vắng, **khi** để trống ngày bắt đầu hoặc ngày kết thúc, **thì** hệ thống báo lỗi và không lưu.
- **AC-011:** **Giả sử** ngày kết thúc trước ngày bắt đầu, **khi** lưu, **thì** hệ thống từ chối.

### US-004: Báo cáo nhân khẩu

Là Ban quản trị, tôi muốn xuất danh sách nhân khẩu tạm vắng, để cung cấp cho công an phường và cơ quan chức năng khi được yêu cầu.

- **Epic / Feature:** EPIC-01 / F-04
- **Nguồn:** RAW-006, RAW-036
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-003

**Acceptance Criteria**

- **AC-012:** **Giả sử** có nhân khẩu đang tạm vắng, **khi** BQT chọn xuất danh sách tạm vắng, **thì** hệ thống tạo danh sách gồm họ tên, căn hộ, thời gian tạm vắng.
- **AC-013:** **Giả sử** không có nhân khẩu tạm vắng, **khi** xuất danh sách, **thì** hệ thống thông báo không có dữ liệu.
- **AC-014:** **Giả sử** danh sách đã tạo, **khi** chọn xuất file, **thì** hệ thống tạo file Excel/PDF đủ các trường theo quy định báo cáo.

### US-026: Đổi chủ hộ

Là Ban quản trị, tôi muốn chuyển vai trò chủ hộ sang một thành viên khác của hộ, để cập nhật khi chủ hộ mất, chuyển đi hoặc tách hộ mà mỗi hộ vẫn có đúng một chủ hộ.

- **Epic / Feature:** EPIC-01 / F-02
- **Nguồn:** Rà soát US-002 (US-002 chưa cho đổi quan hệ của chủ hộ)
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-002

**Acceptance Criteria**

- **AC-073:** **Giả sử** hộ đang ở có ít nhất một thành viên khác đang ở, **khi** BQT chọn thành viên đó làm chủ hộ mới và lưu, **thì** thành viên đó thành chủ hộ, chủ hộ cũ đổi sang quan hệ BQT chọn hoặc được đánh dấu chuyển đi, và hộ vẫn có đúng một chủ hộ.
- **AC-074:** **Giả sử** hộ không còn thành viên nào khác đang ở, **khi** BQT đổi chủ hộ, **thì** hệ thống từ chối và hướng dẫn đánh dấu cả hộ chuyển đi.
- **AC-075:** **Giả sử** thành viên được chọn đã chuyển đi, **khi** BQT đổi chủ hộ, **thì** hệ thống từ chối và giữ nguyên chủ hộ hiện tại.

### US-027: Lịch sử biến động nhân khẩu

Là Ban quản trị, tôi muốn xem lịch sử nhân khẩu chuyển đến, chuyển đi, tạm trú, tạm vắng của từng hộ, để tra cứu và báo cáo biến động dân cư khi chính quyền yêu cầu.

- **Epic / Feature:** EPIC-01 / F-02
- **Nguồn:** Bộ bài tập IT3180 chương 7 (lịch sử thay đổi nhân khẩu trong hộ), RAW-006
- **Ưu tiên:** Should
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-002, US-003

**Acceptance Criteria**

- **AC-076:** **Giả sử** BQT thêm hộ, thêm nhân khẩu hoặc đánh dấu nhân khẩu/hộ chuyển đi, **khi** lưu thành công, **thì** hệ thống ghi một dòng lịch sử cho từng nhân khẩu với loại biến động, ngày và người ghi.
- **AC-077:** **Giả sử** BQT ghi nhận một đợt tạm trú hoặc tạm vắng, **khi** lưu thành công, **thì** lịch sử có dòng tạm trú/tạm vắng kèm ngày bắt đầu và ngày kết thúc.
- **AC-078:** **Giả sử** thao tác bị từ chối hoặc lỗi giữa chừng, **khi** kết thúc, **thì** không có dòng lịch sử nào được ghi.
- **AC-079:** **Giả sử** BQT chọn một hộ, **khi** mở lịch sử, **thì** hệ thống hiện các biến động của hộ, mới nhất trước; lịch sử không sửa, không xóa được (ngày chỉ đổi theo khi đính chính thông tin hộ hoặc đợt tạm trú, tạm vắng, giả định 60).

### US-028: Sửa thông tin hộ gia đình

Là Ban quản trị, tôi muốn sửa thông tin hộ gia đình đã nhập (loại căn hộ, tầng, diện tích, số điện thoại, ngày chuyển đến), để sửa sai khi nhập nhầm mà không phải xóa rồi thêm lại.

- **Epic / Feature:** EPIC-01 / F-01
- **Nguồn:** RAW-001; kiểm thử nhóm 12/12/2026
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-001, TS-002

**Acceptance Criteria**

- **AC-080:** **Giả sử** BQT đã đăng nhập và chọn một hộ đang ở, **khi** sửa loại căn hộ, tầng, diện tích, số điện thoại hoặc ngày chuyển đến rồi lưu, **thì** hệ thống cập nhật hộ và danh sách hiện thông tin mới.
- **AC-081:** **Giả sử** đang sửa hộ, **khi** bỏ trống trường bắt buộc hoặc nhập giá trị không hợp lệ (diện tích ≤ 0, tầng ngoài 1–30), **thì** hệ thống báo đúng trường sai và không lưu.
- **AC-082:** **Giả sử** hộ đã có tháng chốt công nợ, **khi** sửa diện tích, **thì** hệ thống nhắc trước khi lưu rằng các tháng đã chốt giữ nguyên số tiền, chỉ các lần chốt sau tính theo diện tích mới; sau khi lưu, số tiền phải nộp các tháng đã chốt không đổi.
- **AC-083:** **Giả sử** sửa hộ thành công, **khi** kết thúc, **thì** hệ thống ghi một dòng nhật ký `SUA_HO` với giá trị cũ và mới của từng trường đã đổi, trong cùng giao dịch; thao tác lỗi hoặc hủy thì không ghi gì.

### US-029: Sửa thông tin nhân khẩu

Là Ban quản trị, tôi muốn sửa thông tin nhân khẩu đã nhập (họ tên, ngày sinh, giới tính, số CCCD và các trường lý lịch), để sửa sai khi nhập nhầm và giữ dữ liệu báo cáo công an phường chính xác.

- **Epic / Feature:** EPIC-01 / F-02
- **Nguồn:** RAW-002, RAW-003; kiểm thử nhóm 12/12/2026
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-002, US-026, TS-002

**Acceptance Criteria**

- **AC-084:** **Giả sử** BQT đã đăng nhập và chọn một nhân khẩu đang ở, **khi** sửa họ tên, ngày sinh, giới tính, số CCCD, nghề nghiệp, các trường lý lịch bổ sung, loại cư trú, nơi thường trú hoặc ghi chú rồi lưu, **thì** hệ thống cập nhật và mọi màn hiển thị (danh sách, chủ hộ ở Hộ gia đình, Thu phí, Thông báo phí, Báo cáo nhân khẩu) dùng thông tin mới.
- **AC-085:** **Giả sử** đang sửa nhân khẩu, **khi** bỏ trống trường bắt buộc, nhập CCCD không đủ 12 chữ số, hoặc nhập số CCCD trùng với một người đang ở khác, **thì** hệ thống báo lỗi đúng trường và không lưu.
- **AC-086:** **Giả sử** đang sửa nhân khẩu, **khi** đổi quan hệ với chủ hộ, **thì** chỉ đổi được giữa các quan hệ không phải "Chủ hộ"; muốn đổi chủ hộ phải dùng chức năng Đổi chủ hộ (US-026), hệ thống ghi rõ điều này cạnh ô quan hệ.
- **AC-087:** **Giả sử** người dùng không phải Quản trị viên, **khi** mở màn sửa nhân khẩu, **thì** không thấy và không sửa được dân tộc, tôn giáo (giả định 48, NFR-009).
- **AC-088:** **Giả sử** sửa nhân khẩu thành công, **khi** kết thúc, **thì** hệ thống ghi một dòng nhật ký `SUA_NHAN_KHAU` với giá trị cũ và mới, trong cùng giao dịch; không tạo dòng lịch sử biến động.

### US-031: Sửa đợt tạm trú, tạm vắng

Là Ban quản trị, tôi muốn sửa một đợt tạm trú hoặc tạm vắng đã ghi (gia hạn, về sớm, sửa ngày hay lý do nhập nhầm), để danh sách tạm vắng gửi công an phường đúng thực tế.

- **Epic / Feature:** EPIC-01 / F-03
- **Nguồn:** RAW-004, RAW-005, RAW-006; kiểm thử nhóm 12/12/2026
- **Ưu tiên:** Should
- **Ước lượng:** 2 SP
- **Phụ thuộc:** US-003, US-027, TS-002

**Acceptance Criteria**

- **AC-094:** **Giả sử** BQT chọn một đợt của nhân khẩu đang ở, **khi** sửa loại, từ ngày, đến ngày, số giấy, lý do hoặc nơi đến rồi lưu, **thì** hệ thống cập nhật và báo cáo tạm vắng, tạm trú theo ngày (US-004, US-032) dùng thông tin mới.
- **AC-095:** **Giả sử** đang sửa đợt, **khi** bỏ trống ngày bắt đầu hoặc ngày kết thúc, nhập đến ngày trước từ ngày, nhập số giấy trùng, hoặc ghi nơi đến cho đợt tạm trú, **thì** hệ thống báo đúng lỗi và không lưu.
- **AC-096:** **Giả sử** đang sửa đợt, **thì** không đổi được người của đợt (nhập nhầm người: xem giả định 58).
- **AC-097:** **Giả sử** sửa thành công, **khi** kết thúc, **thì** hệ thống ghi nhật ký `SUA_TAM_TRU_TAM_VANG` trong cùng giao dịch, và lịch sử biến động của hộ (US-027) hiện đúng ngày mới.

### US-032: Danh sách tạm trú cho công an phường

Là Ban quản trị, tôi muốn lập danh sách người đang tạm trú tại một ngày, để cung cấp cho công an phường cùng với danh sách tạm vắng.

- **Epic / Feature:** EPIC-01 / F-04
- **Nguồn:** RAW-004, RAW-005, NFR-006; kiểm thử nhóm 12/12/2026
- **Ưu tiên:** Should
- **Ước lượng:** 2 SP
- **Phụ thuộc:** US-003, US-004

**Acceptance Criteria**

- **AC-098:** **Giả sử** BQT mở Báo cáo nhân khẩu, **khi** chọn loại "Tạm trú" và một ngày, **thì** hệ thống hiện danh sách người đang tạm trú tại ngày đó gồm họ tên, ngày sinh, số CCCD, căn hộ, nơi thường trú, từ ngày, đến ngày, lý do, số giấy; chỉ gồm người đang ở, thuộc hộ đang ở.
- **AC-099:** **Giả sử** không có ai tạm trú tại ngày đã chọn, **khi** lập danh sách, **thì** hệ thống báo không có dữ liệu và không tạo tệp.
- **AC-100:** **Giả sử** danh sách đã lập, **khi** chọn xuất Excel hoặc in, **thì** tệp Excel và bản in (nhiều trang, có xem trước) đủ các cột, cùng cách với AC-014.

## EPIC-02: Quản lý danh mục và khoản thu

### US-005: Tính phí tự động

Là Thủ quỹ, tôi muốn hệ thống tự tính phí dịch vụ và phí quản lý theo diện tích × đơn giá, để tránh tính tay sai sót.

- **Epic / Feature:** EPIC-02 / F-05
- **Nguồn:** RAW-007, RAW-008
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-001

**Acceptance Criteria**

- **AC-015:** **Giả sử** căn hộ có diện tích và đơn giá phí dịch vụ trong khoảng 2.500–16.500 đ/m², **khi** hệ thống tính phí, **thì** phí dịch vụ = diện tích × đơn giá.
- **AC-016:** **Giả sử** căn hộ có diện tích, **khi** tính phí quản lý, **thì** hệ thống dùng đơn giá mặc định 7.000 đ/m² (BQT có thể thay đổi).
- **AC-017:** **Giả sử** đơn giá phí dịch vụ nằm ngoài khoảng 2.500–16.500 đ/m², **khi** lưu cấu hình, **thì** hệ thống cảnh báo.
- **AC-018:** **Giả sử** dữ liệu tính phí hợp lệ, **khi** xem khoản phí, **thì** tổng tiền hiển thị chính xác.

### US-006: Tạo khoản thu tự nguyện

Là Ban quản trị, tôi muốn tự tạo khoản thu tự nguyện mới theo từng đợt (VD Quỹ vì người nghèo), để quản lý linh hoạt các quỹ phát sinh.

- **Epic / Feature:** EPIC-02 / F-06
- **Nguồn:** RAW-009
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** (không)

**Acceptance Criteria**

- **AC-019:** **Giả sử** BQT ở màn hình quản lý khoản thu, **khi** tạo khoản thu tự nguyện mới (tên, thời gian), **thì** khoản thu xuất hiện trong danh mục.
- **AC-020:** **Giả sử** tên khoản thu đã tồn tại trong cùng đợt, **khi** lưu, **thì** hệ thống báo trùng.
- **AC-021:** **Giả sử** tạo khoản thu tự nguyện, **khi** không nhập số tiền cố định, **thì** hệ thống vẫn cho lưu.

### US-007: Ghi nhận đóng góp tự nguyện

Là Thủ quỹ, tôi muốn ghi nhận số tiền đóng góp tùy ý (kể cả 0đ) cho nhiều quỹ của một hộ, để phản ánh đúng tinh thần tự nguyện.

- **Epic / Feature:** EPIC-02 / F-06
- **Nguồn:** RAW-010, RAW-031
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-006

**Acceptance Criteria**

- **AC-022:** **Giả sử** khoản thu tự nguyện đang mở, **khi** ghi nhận hộ đóng số tiền bất kỳ, **thì** hệ thống lưu đúng số tiền.
- **AC-023:** **Giả sử** hộ không đóng quỹ, **khi** ghi nhận 0đ, **thì** hệ thống lưu trạng thái "không đóng", khác "chưa thu".
- **AC-024:** **Giả sử** hộ đóng nhiều quỹ, **khi** nhập các khoản trên cùng màn hình, **thì** hệ thống lưu riêng từng khoản cho từng quỹ.

### US-008: Sửa khoản thu

Là Thủ quỹ, tôi muốn cập nhật lại giá trị khoản thu của một hộ trước khi hộ đóng, để sửa kịp thời khi nhập sai.

- **Epic / Feature:** EPIC-02 / F-06
- **Nguồn:** RAW-012
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-006

**Acceptance Criteria**

- **AC-025:** **Giả sử** khoản thu của hộ chưa có thanh toán, **khi** thủ quỹ cập nhật giá trị, **thì** hệ thống lưu giá trị mới.
- **AC-026:** **Giả sử** khoản thu đã có thanh toán, **khi** cố sửa giá trị, **thì** hệ thống từ chối và yêu cầu hủy phiếu thu trước.

### US-009: Chốt công nợ

Là Thủ quỹ, tôi muốn hệ thống tự tạo danh sách công nợ cho tất cả các phòng vào đầu mỗi tháng, để có danh sách đi thu mà không phải lập tay.

- **Epic / Feature:** EPIC-02 / F-07
- **Nguồn:** RAW-011
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-005, US-006

**Acceptance Criteria**

- **AC-027:** **Giả sử** đầu tháng và đã có danh mục phí, **khi** hệ thống chốt công nợ, **thì** tạo danh sách khoản phải thu cho tất cả các phòng.
- **AC-028:** **Giả sử** công nợ tháng đã được tạo, **khi** chốt lại cùng tháng, **thì** hệ thống không tạo trùng.
- **AC-029:** **Giả sử** hộ chưa có diện tích, **khi** chốt công nợ, **thì** hệ thống cảnh báo và bỏ qua hộ đó.

### US-030: Sửa và đóng khoản thu tự nguyện

Là Ban quản trị, tôi muốn sửa tên, thời gian, số tiền của một khoản thu tự nguyện đã tạo và đóng khoản khi vận động xong, để sửa sai khi nhập nhầm, gia hạn hoặc kết thúc đợt vận động.

- **Epic / Feature:** EPIC-02 / F-06
- **Nguồn:** RAW-009; kiểm thử nhóm 12/12/2026
- **Ưu tiên:** Should
- **Ước lượng:** 2 SP
- **Phụ thuộc:** US-006, US-007, TS-002

**Acceptance Criteria**

- **AC-089:** **Giả sử** BQT chọn một khoản tự nguyện đang thu, **khi** sửa tên, từ ngày, đến ngày, số tiền cố định (hoặc bỏ số tiền cố định) hay ghi chú rồi lưu, **thì** danh mục và màn Đóng góp hiện thông tin mới.
- **AC-090:** **Giả sử** đang sửa, **khi** tên trùng với khoản khác cùng ngày bắt đầu, hoặc đến ngày trước từ ngày, **thì** hệ thống báo đúng lỗi và không lưu.
- **AC-091:** **Giả sử** khoản đã có đóng góp, **khi** sửa, **thì** các phiếu đã lập giữ nguyên số tiền; không cho rút đến ngày về trước ngày của phiếu gần nhất và không cho đổi từ ngày sang sau ngày của phiếu sớm nhất (chỉ tính phiếu chưa hủy).
- **AC-092:** **Giả sử** khoản tự nguyện đang thu, **khi** BQT bấm "Ngừng thu" và xác nhận, **thì** khoản chuyển sang Đã ngừng thu: không còn ở màn Đóng góp nhưng vẫn có trong thống kê, báo cáo; khoản đã ngừng thu có thể thu trở lại.
- **AC-093:** **Giả sử** sửa, ngừng thu hoặc thu trở lại khoản thành công, **khi** kết thúc, **thì** hệ thống ghi một dòng nhật ký `SUA_KHOAN_TU_NGUYEN` (giá trị cũ → mới) trong cùng giao dịch. Khoản bắt buộc không sửa ở đây (đơn giá dùng chức năng sửa đơn giá hiện có).

## EPIC-03: Thu phí và thanh toán

### US-010: Tra cứu phí

Là Thủ quỹ, tôi muốn nhập mã phòng để xem ngay các khoản chưa đóng, để thu tiền nhanh khi cư dân đến đóng.

- **Epic / Feature:** EPIC-03 / F-08
- **Nguồn:** RAW-013, RAW-028
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-001, US-009

**Acceptance Criteria**

- **AC-030:** **Giả sử** mã phòng tồn tại, **khi** thủ quỹ nhập mã phòng, **thì** hệ thống hiển thị thông tin hộ và các khoản chưa đóng.
- **AC-031:** **Giả sử** mã phòng không tồn tại, **khi** tìm kiếm, **thì** hệ thống báo "Không tìm thấy hộ".
- **AC-032:** **Giả sử** dữ liệu bình thường, **khi** tìm kiếm theo mã phòng, **thì** kết quả hiển thị trong dưới 3 giây.

### US-011: Thu tất cả các khoản

Là Thủ quỹ, tôi muốn thu tất cả các khoản của hộ bằng một nút và hệ thống tự cộng tổng, để thu nhanh và không cộng nhầm.

- **Epic / Feature:** EPIC-03 / F-09
- **Nguồn:** RAW-014, RAW-018
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-010

**Acceptance Criteria**

- **AC-033:** **Giả sử** hộ có nhiều khoản chưa đóng, **khi** thủ quỹ nhấn "Thu tất cả", **thì** hệ thống ghi nhận thu toàn bộ các khoản và công nợ về 0.
- **AC-034:** **Giả sử** thủ quỹ chỉ chọn một số khoản, **khi** xác nhận thu, **thì** hệ thống chỉ ghi nhận các khoản được chọn.
- **AC-035:** **Giả sử** giao dịch đã ghi nhận, **khi** xem tổng tiền, **thì** tổng tự cộng chính xác theo các khoản và có ngày thu.

### US-012: Hình thức thanh toán và người thu

Là Thủ quỹ, tôi muốn chọn tiền mặt hoặc chuyển khoản và hệ thống tự lưu người thu, để đối soát và truy vết trách nhiệm.

- **Epic / Feature:** EPIC-03 / F-09
- **Nguồn:** RAW-015, RAW-017
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-011

**Acceptance Criteria**

- **AC-036:** **Giả sử** đang thu tiền, **khi** chọn "Tiền mặt" hoặc "Chuyển khoản", **thì** hệ thống lưu hình thức thanh toán.
- **AC-037:** **Giả sử** giao dịch được xác nhận, **khi** lưu, **thì** hệ thống tự động lưu tên tài khoản thu ngân và thời điểm.
- **AC-038:** **Giả sử** chưa chọn hình thức thanh toán, **khi** xác nhận, **thì** hệ thống báo lỗi.

### US-013: In biên lai

Là Thủ quỹ, tôi muốn in biên lai từ phần mềm sau khi thu, để cư dân có chứng từ đối chiếu.

- **Epic / Feature:** EPIC-03 / F-10
- **Nguồn:** RAW-016, RAW-032
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-011

**Acceptance Criteria**

- **AC-039:** **Giả sử** giao dịch thu đã ghi nhận, **khi** thủ quỹ chọn in biên lai, **thì** hệ thống tạo biên lai gồm mã biên lai, hộ, khoản, số tiền, ngày thu, người thu.
- **AC-040:** **Giả sử** biên lai đã in, **khi** in lại, **thì** hệ thống ghi rõ "bản in lại".

### US-014: Hủy phiếu thu

Là Thủ quỹ, tôi muốn hủy phiếu thu nhầm trong ngày, để sửa sai mà vẫn truy vết được.

- **Epic / Feature:** EPIC-03 / F-10
- **Nguồn:** RAW-019
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-011

**Acceptance Criteria**

- **AC-041:** **Giả sử** giao dịch được tạo trong ngày, **khi** thủ quỹ hủy phiếu thu và nhập lý do, **thì** hệ thống hủy giao dịch và khôi phục công nợ.
- **AC-042:** **Giả sử** giao dịch của ngày trước, **khi** cố hủy, **thì** hệ thống từ chối.
- **AC-043:** **Giả sử** phiếu đã hủy, **khi** xem lịch sử, **thì** hệ thống vẫn lưu vết phiếu hủy kèm người hủy.

### US-015: Thông báo thu phí

Là Ban quản trị, tôi muốn in thông báo các khoản phí hàng tháng cho từng hộ, để cư dân biết rõ khoản phải đóng.

- **Epic / Feature:** EPIC-03 / F-11
- **Nguồn:** RAW-038
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-009

**Acceptance Criteria**

- **AC-044:** **Giả sử** công nợ tháng đã chốt, **khi** chọn in thông báo cho hộ, **thì** hệ thống tạo thông báo liệt kê các khoản và số tiền cần đóng.
- **AC-045:** **Giả sử** hộ không có khoản phải đóng, **khi** in thông báo, **thì** hệ thống báo không có khoản cần đóng.

## EPIC-04: Thống kê và báo cáo

### US-016: Tổng thu tháng

Là Ban quản trị, tôi muốn xem tổng tiền đã thu trong tháng ngay trên màn hình chính, để nắm nhanh tình hình thu.

- **Epic / Feature:** EPIC-04 / F-12
- **Nguồn:** RAW-020
- **Ưu tiên:** Should
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-011

**Acceptance Criteria**

- **AC-046:** **Giả sử** có dữ liệu thu của tháng, **khi** BQT mở màn hình chính, **thì** hệ thống hiển thị tổng số tiền đã thu trong tháng.
- **AC-047:** **Giả sử** tháng chưa có giao dịch, **khi** mở màn hình chính, **thì** tổng thu hiển thị 0.

### US-017: Lọc nợ đọng

Là Ban quản trị, tôi muốn lọc danh sách hộ nợ phí quá 3 tháng, để nhắc nhở kịp thời.

- **Epic / Feature:** EPIC-04 / F-13
- **Nguồn:** RAW-021
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-009, US-011

**Acceptance Criteria**

- **AC-048:** **Giả sử** có hộ nợ phí, **khi** BQT lọc "nợ quá 3 tháng", **thì** hệ thống chỉ hiển thị các hộ nợ từ 3 tháng trở lên.
- **AC-049:** **Giả sử** danh sách đã lọc, **khi** xem danh sách, **thì** hiển thị mã phòng, chủ hộ, số tháng nợ, tổng tiền nợ.

### US-018: Xuất báo cáo Excel

Là Thủ quỹ, tôi muốn xuất báo cáo thu tiền ra Excel theo mẫu thủ công cũ, để lưu trữ và đối chiếu với quy trình cũ.

- **Epic / Feature:** EPIC-04 / F-14
- **Nguồn:** RAW-022
- **Ưu tiên:** Could
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-011

**Acceptance Criteria**

- **AC-050:** **Giả sử** có dữ liệu thu, **khi** thủ quỹ chọn xuất Excel, **thì** hệ thống tạo file có các cột giống mẫu thủ công cũ.
- **AC-051:** **Giả sử** kỳ chưa có giao dịch, **khi** xuất báo cáo, **thì** hệ thống thông báo không có dữ liệu.

### US-019: Thống kê theo khoản thu

Là Ban quản trị, tôi muốn xem tổng thu của từng khoản/quỹ theo đợt, để báo cáo kết quả từng quỹ.

- **Epic / Feature:** EPIC-04 / F-15
- **Nguồn:** RAW-023
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-007, US-011

**Acceptance Criteria**

- **AC-052:** **Giả sử** có nhiều khoản thu, **khi** BQT chọn một khoản (VD quỹ vì biển đảo) và đợt thu, **thì** hệ thống hiển thị tổng thu của khoản đó.
- **AC-053:** **Giả sử** khoản thu chưa có giao dịch, **khi** thống kê, **thì** tổng thu bằng 0.

US-017, US-019: từ 24/12/2026 Thủ quỹ cũng dùng được (giả định 51, 83 trong [11-chot-va-gia-dinh.md](11-chot-va-gia-dinh.md)).

## EPIC-05: Tài khoản, bảo mật và nền tảng hệ thống

### US-020: Đăng ký tài khoản

Là Ban quản trị, tôi muốn đăng ký tài khoản đăng nhập, để người có quyền được dùng hệ thống.

- **Epic / Feature:** EPIC-05 / F-16
- **Nguồn:** RAW-039
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** TS-003

**Acceptance Criteria**

- **AC-054:** **Giả sử** thông tin đăng ký hợp lệ (tên đăng nhập, mật khẩu), **khi** đăng ký, **thì** hệ thống tạo tài khoản.
- **AC-055:** **Giả sử** tên đăng nhập đã tồn tại, **khi** đăng ký, **thì** hệ thống báo trùng.
- **AC-056:** **Giả sử** mật khẩu không đạt độ dài tối thiểu, **khi** đăng ký, **thì** hệ thống báo lỗi.

### US-021: Đăng nhập

Là Ban quản trị, tôi muốn đăng nhập bằng tên đăng nhập và mật khẩu, để chỉ người có tài khoản truy cập được dữ liệu.

- **Epic / Feature:** EPIC-05 / F-17
- **Nguồn:** RAW-025
- **Ưu tiên:** Must
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-020

**Acceptance Criteria**

- **AC-057:** **Giả sử** tài khoản hợp lệ, **khi** nhập đúng tên đăng nhập và mật khẩu, **thì** vào được hệ thống.
- **AC-058:** **Giả sử** sai mật khẩu, **khi** đăng nhập, **thì** hệ thống từ chối, không truy cập được dữ liệu.
- **AC-059:** **Giả sử** chưa đăng nhập, **khi** truy cập chức năng quản lý, **thì** hệ thống yêu cầu đăng nhập.

### US-022: Phân quyền

Là Quản trị viên, tôi muốn phân quyền Quản trị viên và Thủ quỹ, để mỗi người chỉ dùng chức năng được giao và thông tin cư dân không bị lộ.

- **Epic / Feature:** EPIC-05 / F-17
- **Nguồn:** RAW-027, RAW-035
- **Ưu tiên:** Should
- **Ước lượng:** 5 SP
- **Phụ thuộc:** US-021

**Acceptance Criteria**

- **AC-060:** **Giả sử** tài khoản vai trò Thủ quỹ, **khi** đăng nhập, **thì** chỉ dùng được chức năng thu phí và tra cứu.
- **AC-061:** **Giả sử** tài khoản Quản trị viên, **khi** đăng nhập, **thì** dùng được mọi chức năng gồm quản lý tài khoản.
- **AC-062:** **Giả sử** thông tin nhân khẩu và công nợ của một hộ, **khi** người không có quyền truy cập, **thì** hệ thống không hiển thị dữ liệu.

### US-023: Quản lý tài khoản

Là Người dùng, tôi muốn đổi mật khẩu và cập nhật thông tin cá nhân, để giữ an toàn tài khoản.

- **Epic / Feature:** EPIC-05 / F-18
- **Nguồn:** RAW-026, RAW-040
- **Ưu tiên:** Should
- **Ước lượng:** 3 SP
- **Phụ thuộc:** US-021

**Acceptance Criteria**

- **AC-063:** **Giả sử** đã đăng nhập, **khi** nhập mật khẩu cũ đúng và mật khẩu mới hợp lệ, **thì** đổi mật khẩu thành công.
- **AC-064:** **Giả sử** mật khẩu cũ sai, **khi** đổi mật khẩu, **thì** hệ thống từ chối.
- **AC-065:** **Giả sử** đã đăng nhập, **khi** sửa thông tin cá nhân và lưu, **thì** hệ thống cập nhật thông tin.

### TS-001: Sao lưu dữ liệu

Câu chuyện kỹ thuật: sao lưu dữ liệu MySQL định kỳ (hàng ngày/tuần) để tránh mất dữ liệu.

- **Epic / Feature:** EPIC-05 / F-21
- **Nguồn:** RAW-034
- **Ưu tiên:** Should
- **Ước lượng:** 5 SP
- **Phụ thuộc:** TS-003

**Acceptance Criteria**

- **AC-066:** **Giả sử** MySQL đang hoạt động, **khi** đến lịch sao lưu định kỳ, **thì** hệ thống tạo bản sao lưu và ghi nhận thời điểm.
- **AC-067:** **Giả sử** có bản sao lưu, **khi** khôi phục thử, **thì** dữ liệu thu phí và nhân khẩu phục hồi đầy đủ.

### TS-002: Nhật ký thao tác

Câu chuyện kỹ thuật: ghi nhật ký mọi thao tác thay đổi dữ liệu quan trọng.

- **Epic / Feature:** EPIC-05 / F-21
- **Nguồn:** RAW-033, RAW-017
- **Ưu tiên:** Should
- **Ước lượng:** 5 SP
- **Phụ thuộc:** TS-003

**Acceptance Criteria**

- **AC-068:** **Giả sử** người dùng sửa dữ liệu quan trọng, **khi** lưu, **thì** hệ thống ghi nhật ký gồm người sửa, nội dung sửa, thời điểm.
- **AC-069:** **Giả sử** nhật ký đã có dữ liệu, **khi** BQT xem nhật ký, **thì** hiển thị theo thời gian và không cho sửa/xóa.

### TS-003: Nền tảng Java máy tính để bàn + MySQL

Câu chuyện kỹ thuật: thiết lập ứng dụng Java máy tính để bàn kết nối CSDL MySQL tập trung.

- **Epic / Feature:** EPIC-05 / F-21
- **Nguồn:** RAW-024
- **Ưu tiên:** Must
- **Ước lượng:** 5 SP
- **Phụ thuộc:** (không)

**Acceptance Criteria**

- **AC-070:** **Giả sử** máy chủ MySQL đang chạy, **khi** ứng dụng Java máy tính để bàn khởi động, **thì** ứng dụng kết nối tới CSDL tập trung.
- **AC-071:** **Giả sử** hai máy cùng dùng ứng dụng, **khi** một máy ghi dữ liệu, **thì** máy còn lại thấy cùng dữ liệu.

### TS-004: Giao diện thân thiện

Câu chuyện kỹ thuật: rà soát giao diện dễ dùng cho người lớn tuổi (chữ rõ, ít bước thao tác).

- **Epic / Feature:** EPIC-05 / F-21
- **Nguồn:** RAW-037
- **Ưu tiên:** Could
- **Ước lượng:** 2 SP
- **Phụ thuộc:** (không)

**Acceptance Criteria**

- **AC-072:** **Giả sử** giao diện thu phí, **khi** người lớn tuổi thao tác thử thu một hộ, **thì** hoàn thành trong tối đa 5 bước, chữ đọc rõ.

## EPIC-06: Phí gửi xe (v2.0)

### US-024: Phí gửi xe (v2.0)

Là Ban quản trị, tôi muốn quản lý biển số và tự tính phí gửi xe (70.000 đ/xe máy, 1.200.000 đ/ô tô), để thu đúng theo phương tiện (v2.0).

- **Epic / Feature:** EPIC-06 / F-19
- **Nguồn:** RAW-029
- **Ưu tiên:** Should (v2.0)
- **Ước lượng:** 8 SP
- **Phụ thuộc:** US-001, US-005, US-009, US-011

**Acceptance Criteria**

- **AC-101:** **Giả sử** BQT chọn một hộ đang ở, **khi** nhập loại xe (xe máy hoặc ô tô), biển số, ngày bắt đầu gửi rồi lưu, **thì** phương tiện hiện trong danh sách của hộ với trạng thái "Đang gửi".
- **AC-102:** **Giả sử** biển số đang được một xe "Đang gửi" khác dùng, **khi** đăng ký hoặc sửa thành biển số đó (không phân biệt hoa thường, dấu cách, dấu chấm, dấu gạch), **thì** hệ thống báo trùng kèm căn hộ đang giữ và không lưu.
- **AC-103:** **Giả sử** đang đăng ký hoặc sửa, **khi** bỏ trống loại xe, biển số hoặc ngày bắt đầu, hay nhập biển số sai dạng, **thì** hệ thống báo đúng trường sai và không lưu.
- **AC-104:** **Giả sử** một xe đang gửi, **khi** BQT sửa biển số, loại xe hoặc ngày bắt đầu rồi lưu, **thì** hệ thống cập nhật; các tháng đã chốt giữ nguyên số tiền.
- **AC-105:** **Giả sử** một xe đang gửi, **khi** BQT ngừng gửi, nhập ngày ngừng và xác nhận, **thì** xe chuyển sang "Đã ngừng", không bị xóa, không tính phí từ tháng sau và biển số đăng ký lại được.
- **AC-106:** **Giả sử** hộ có N xe máy và M ô tô được tính trong tháng (xe đăng ký hoặc ngừng giữa tháng tính cả tháng, giả định 62), **khi** chốt công nợ, **thì** hộ có khoản "Phí gửi xe máy" bằng N × đơn giá và "Phí gửi ô tô" bằng M × đơn giá; hộ không có xe loại nào thì không có khoản loại đó.
- **AC-107:** **Giả sử** đơn giá gửi xe mặc định là 70.000 đ/xe máy, 1.200.000 đ/ô tô mỗi tháng, **khi** Quản trị viên đổi đơn giá ở Danh mục khoản thu, **thì** đơn giá mới chỉ áp dụng cho các lần chốt sau.
- **AC-108:** **Giả sử** hộ có khoản phí gửi xe chưa đóng, **khi** tra cứu, thu tiền, in biên lai, in thông báo phí hoặc hủy phiếu, **thì** khoản được xử lý như khoản bắt buộc khác, biên lai và thông báo ghi số xe.
- **AC-109:** **Giả sử** đăng ký, sửa hoặc ngừng phương tiện thành công, **khi** kết thúc, **thì** hệ thống ghi nhật ký trong cùng giao dịch; người không phải Quản trị viên không mở được màn Phương tiện.

## EPIC-07: Thu hộ điện, nước, internet (v2.0)

### US-025: Thu hộ điện nước internet (v2.0)

Là Ban quản trị, tôi muốn nhập file thông báo từ điện lực, nhà mạng, để thu hộ điện, nước, internet (v2.0).

- **Epic / Feature:** EPIC-07 / F-20
- **Nguồn:** RAW-030
- **Ưu tiên:** Could (v2.0)
- **Ước lượng:** 8 SP
- **Phụ thuộc:** US-009, US-011, US-016 – US-019

**Acceptance Criteria**

- **AC-110:** **Giả sử** Quản trị viên có tệp CSV gồm mã căn hộ, loại dịch vụ (điện, nước, internet), kỳ, số tiền, **khi** chọn tệp, **thì** hệ thống hiện từng dòng kèm kết quả kiểm tra, chưa ghi gì vào CSDL.
- **AC-111:** **Giả sử** tệp có dòng sai (căn hộ không có hộ đang ở, loại dịch vụ lạ, kỳ sai dạng hoặc chưa chốt công nợ, số tiền không phải số nguyên dương), **khi** kiểm tra, **thì** hệ thống nêu trong một lần số dòng và lý do của tất cả dòng sai, và không nhập dòng nào của tệp.
- **AC-112:** **Giả sử** hai dòng trong tệp trùng căn hộ, dịch vụ, kỳ, hoặc khoản đó đã được nhập trước, **khi** kiểm tra, **thì** hệ thống báo trùng ở đúng dòng và không ghi đè số đã nhập.
- **AC-113:** **Giả sử** mọi dòng hợp lệ, **khi** Quản trị viên xác nhận nhập, **thì** hệ thống tạo khoản phải nộp thu hộ cho kỳ đó, báo số khoản và tổng tiền, và ghi nhật ký; tất cả trong một giao dịch, lỗi giữa chừng thì không còn gì.
- **AC-114:** **Giả sử** hộ có khoản thu hộ chưa đóng, **khi** tra cứu, thu tiền, in biên lai hoặc hủy phiếu, **thì** khoản được xử lý như khoản bắt buộc khác, trừ số liệu thu của chung cư (AC-117, AC-118).
- **AC-115:** **Giả sử** khoản thu hộ nhập sai số tiền và chưa thu, **khi** sửa ở màn Chốt công nợ kèm lý do, **thì** hệ thống lưu số mới như khoản phải nộp khác (US-008); khoản đã thu thì phải hủy phiếu trước.
- **AC-116:** **Giả sử** người dùng là Thủ quỹ, **khi** dùng phần mềm, **thì** thu được khoản thu hộ nhưng không mở được màn "Nhập tiền điện, nước, internet".
- **AC-117:** **Giả sử** có phiếu chưa hủy gồm khoản thu hộ, **khi** xem tổng thu tháng, tỷ lệ thu, biểu đồ công nợ hoặc thống kê theo khoản thu, **thì** số liệu không gồm tiền thu hộ, kể cả khi cùng phiếu có phí chung cư.
- **AC-118:** **Giả sử** trong tháng có thu tiền hộ, **khi** xuất báo cáo thu, **thì** phần thu của chung cư không gồm tiền thu hộ và tệp có mục "Thu hộ" riêng: mỗi phiếu một dòng, mỗi dịch vụ một cột, có dòng tổng.
- **AC-119:** **Giả sử** hộ còn khoản thu hộ chưa đóng, **khi** xem Hộ nợ đọng, **thì** khoản đó được tính vào số tháng nợ và tổng nợ, và số tiền thu hộ hiện tách rõ.
