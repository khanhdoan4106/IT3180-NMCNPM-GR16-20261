Các giả định 1–50 đã được cả nhóm xác nhận ở họp Sprint Review 1 ngày
22/11/2026 ([biên bản](../meeting-notes/2026-11-22-sprint-review-1.md),
mục 4); giả định 51 chốt tại cùng buổi họp.

# 11. Chốt xác nhận và giả định của nhóm

## Xác nhận yêu cầu

Các bên liên quan (Ban quản trị, Thủ quỹ, Cư dân, Chính quyền) là vai mô
phỏng theo đề bài, chưa phỏng vấn người thật. Danh sách Epic, User Story và
Product Backlog là bản đề xuất ban đầu, nhóm chốt ở buổi họp đầu tiên. Thay
đổi yêu cầu sau đó ghi vào mục dưới kèm lý do và ngày chốt.

## Lưu ý và giả định của nhóm

1. Các phát biểu của Ban quản trị, Thủ quỹ, Cư dân, Chính quyền là mô phỏng phỏng vấn; sổ thu, sổ hộ khẩu, sổ quỹ, file Excel là tài liệu được phân tích.
2. **Tài khoản (RAW-025, RAW-035):** chỉ người được Quản trị viên cấp tài khoản mới đăng nhập được. Có hai vai trò: Quản trị viên và Thủ quỹ (tài liệu cũ gọi là Nhân viên thu phí). Chỉ Quản trị viên tạo được tài khoản mới (US-020). Cư dân không có tài khoản; thông tin của họ được bảo vệ bằng phân quyền (RAW-027).
3. **Ước lượng:** Story Point và phân Sprint chốt bằng họp Planning Poker đầu mỗi Sprint; điều chỉnh ghi vào Product Backlog.
4. Câu chuyện kỹ thuật (TS) và Tiêu chí hoàn thành (Definition of Done) là ghi chú bổ sung theo hướng dẫn.
5. **Số CCCD (US-002):** người từ đủ 14 tuổi bắt buộc nhập số CCCD; dưới 14 tuổi được để trống. Căn cứ: Luật Căn cước 2023, công dân từ đủ 14 tuổi phải làm thẻ căn cước, dưới 14 tuổi làm theo nhu cầu. Mục đích: báo cáo nhân khẩu cho công an phường (RAW-006, RAW-036) đủ dữ liệu.
6. **Trùng số CCCD (AC-008):** AC ghi "cảnh báo", hệ thống **chặn hẳn** và không lưu (chặt hơn AC). Chỉ chặn trùng giữa các nhân khẩu **đang ở**: người đã chuyển đi (cả hộ chuyển đi, hoặc một thành viên rời hộ khi chuyển căn, tách hộ) được khai báo lại ở hộ khác với cùng số CCCD. Mỗi nhân khẩu có trạng thái cư trú riêng (đang ở / đã chuyển đi); đánh dấu hộ chuyển đi thì toàn bộ thành viên cũng chuyển đi. Số thành viên của hộ (AC-005) chỉ đếm người đang ở.
7. **Nhân khẩu không bị xóa:** thành viên rời hộ được đánh dấu chuyển đi để giữ lịch sử. Chủ hộ không chuyển đi riêng được; đổi chủ hộ để ở US-026.
8. **Người tạm trú là nhân khẩu (US-003, AC-009):** người tạm trú được khai báo thành nhân khẩu của hộ, có loại cư trú "tạm trú" và nơi thường trú (bắt buộc với người tạm trú). Mỗi đợt tạm trú/tạm vắng được ghi riêng, có ngày bắt đầu và ngày kết thúc. Lý do: khớp AC-009 (tạm trú và tạm vắng đều gắn với nhân khẩu); dùng lại được chặn trùng CCCD, quy tắc CCCD từ đủ 14 tuổi và trạng thái chuyển đi của US-002; báo cáo cho công an (US-004) có đủ họ tên, CCCD, nơi thường trú, thời hạn.
9. **Thêm người tạm trú cùng đợt đầu tiên:** người tạm trú và đợt tạm trú đầu tiên được lưu cùng lúc (như thêm hộ kèm chủ hộ); lỗi giữa chừng thì không lưu gì. Lý do: không để có người tạm trú mà không có thời hạn nào.
10. **Chủ hộ được là người tạm trú:** ở chung cư, cả hộ thuê nhà có thể đều là tạm trú, nên khi thêm hộ được chọn chủ hộ tạm trú (kèm nơi thường trú và đợt tạm trú đầu tiên, lưu cùng lúc).
11. **Đợt nào cũng có hạn và không chồng ngày:** ngày bắt đầu và ngày kết thúc đều bắt buộc (AC-010), ngày kết thúc không trước ngày bắt đầu (AC-011). Các đợt của cùng một người, dù tạm trú hay tạm vắng, không được chồng ngày lên nhau, kể cả khi hai máy cùng lưu một lúc. Tạm trú chỉ ghi cho người tạm trú (gia hạn = thêm đợt mới), tạm vắng chỉ ghi cho người thường trú.
12. **"Đang tạm trú / đang tạm vắng" tính theo ngày:** có đợt chứa ngày hôm nay thì là đang tạm trú/tạm vắng; hết hạn thì tự hết. Trạng thái cư trú của US-002 vẫn chỉ là đang ở / đã chuyển đi.
13. **Loại cư trú chỉ là loại đăng ký:** loại cư trú (thường trú / tạm trú) không đổi theo ngày. Người tạm trú đã hết hạn mà chưa gia hạn vẫn đang ở, nên danh sách nhân khẩu có cột "Hạn tạm trú" tô đỏ khi đã qua hạn để Ban quản trị nhắc gia hạn (dữ liệu dùng lại cho báo cáo US-004).
14. **Đơn giá ngoài khoảng bị chặn (AC-017):** AC ghi "cảnh báo", hệ thống **chặn hẳn** như AC-008: phí dịch vụ ngoài 2.500–16.500 đ/m² hoặc phí quản lý dưới 7.000 đ/m² không lưu được. Căn cứ: đề bài nêu khoảng giá cố định (RAW-007, RAW-008).
15. **Chốt công nợ lại cùng tháng chỉ bổ sung (AC-028):** chốt lại không tạo trùng nhưng thêm khoản cho hộ chuyển đến hoặc khoản bắt buộc mới sau lần chốt đầu; khoản đã có, kể cả đã sửa, giữ nguyên. Hộ chuyển đến giữa tháng vẫn tính đủ tháng. Đầu tháng, màn hình chính nhắc chốt khi tháng hiện tại chưa chốt (thay cho lịch tự chạy, vì ứng dụng máy tính để bàn không chạy lúc nửa đêm).
16. **Khoản tự nguyện không tạo công nợ:** chỉ khoản bắt buộc vào danh sách phải nộp; tiền đóng góp ghi khi thu (US-007).
17. **Phân quyền hai lớp (US-022):** menu ẩn chức năng vai trò không được dùng, và hệ thống kiểm tra lại vai trò ở mỗi thao tác. Tài khoản vừa bị khóa bị đăng xuất ở lần mở màn hình kế tiếp; tài khoản vừa đổi vai trò thì menu đổi theo ở lần mở màn hình kế tiếp. Trên màn đang mở, mọi thao tác ghi kiểm tra lại tài khoản ngay trong giao dịch: đã bị khóa hoặc đổi vai trò thì không lưu gì và phải đăng nhập lại.
18. **Quản lý tài khoản (US-022, RAW-035):** Quản trị viên đổi vai trò, khóa/mở khóa và đặt lại mật khẩu tạm cho tài khoản khác; không tự khóa hay tự đổi vai trò của mình, nên luôn còn ít nhất một Quản trị viên. Tài khoản không bị xóa.
19. **Thông tin cá nhân (US-023):** người dùng tự sửa họ tên và số điện thoại; tên đăng nhập, vai trò do Quản trị viên quản lý. Mật khẩu mới phải nhập lại và khác mật khẩu cũ.
20. **Lịch sử biến động nhân khẩu (US-027):** mỗi lần nhân khẩu chuyển đến, chuyển đi, đăng ký tạm trú/tạm vắng được ghi một dòng (ngày, người ghi, ghi chú) cùng lúc với thao tác đó, thao tác lỗi thì không ghi; người dùng không sửa, không xóa được dòng lịch sử; ngày chỉ đổi theo khi đính chính hộ hoặc đợt tạm trú, tạm vắng (giả định 60). Căn cứ: Bộ bài tập chương 7 yêu cầu lưu lịch sử thay đổi nhân khẩu trong hộ.
21. **Hộ chuyển đi khi còn nợ:** vẫn đánh dấu chuyển đi được (ngoài đời cư dân có thể dọn đi trước khi đóng đủ), nhưng hệ thống hiện tổng nợ và hỏi xác nhận; khoản nợ được giữ nguyên. Tra cứu phí (US-010) tìm được cả hộ đã chuyển đi còn nợ để thu tiếp, và hộ đó vẫn tính trong báo cáo nợ đọng (US-017).
22. **Một đơn giá chung cho mọi loại căn hộ:** khoảng 2.500–16.500 đ/m² là phạm vi Ban quản trị được chọn; mỗi thời điểm áp dụng một mức chung cho căn hộ, kiot và penthouse, đổi được khi cần. Tháng đã chốt giữ đơn giá cũ.
23. **Đóng phí:** khoản bắt buộc phải đóng đủ số tiền của khoản (AC-033: công nợ về 0); khoản tự nguyện đóng bao nhiêu ghi bấy nhiêu, ghi 0 đ là "không đóng", khác "chưa thu" (AC-023).
24. **Tổng thu tháng (US-016, AC-046):** tính theo ngày thu tiền trên phiếu thu chưa hủy, để khớp sổ quỹ (tiền nợ tháng trước đóng trong tháng này tính vào tháng này). Màn hình chính hiện thêm tỷ lệ thu của công nợ tháng hiện tại.
25. **Nợ quá 3 tháng (US-017):** số tháng nợ là số tháng chốt công nợ còn ít nhất một khoản bắt buộc chưa đóng; lọc các hộ có từ 3 tháng trở lên, kể cả hộ đã chuyển đi. Khoản đã sửa về 0 đ không phải nợ (giả định 33) nên không tính.
26. **Đổi chủ hộ (US-026):** chủ hộ cũ đổi sang quan hệ Ban quản trị chọn (vợ/chồng, con, khác) hoặc rời hộ, rồi người được chọn mới thành chủ hộ, tất cả trong một lần lưu; ghi lịch sử "Đổi chủ hộ" (và "Chuyển đi" nếu chủ hộ cũ rời hộ).
27. **In ấn (US-004, US-013, US-015):** danh sách tạm vắng, biên lai và thông báo phí in trực tiếp ra máy in, có màn xem trước. Xuất tệp xem giả định 42.
28. **Hủy phiếu thu (US-014):** Thủ quỹ chỉ hủy được phiếu do chính mình lập; Quản trị viên hủy được mọi phiếu. Chỉ hủy trong ngày lập phiếu (AC-042) và bắt buộc nhập lý do. Phiếu hủy không bị xóa mà được giữ lại kèm người hủy, thời điểm hủy và lý do (AC-043); các khoản phải nộp trong phiếu trở về "chưa đóng" (AC-041), các lần đóng góp tự nguyện trong phiếu không còn được tính.
29. **Đóng góp tự nguyện (US-007):** một hộ được đóng góp nhiều lần cho cùng một quỹ trong một đợt; số đã đóng là tổng các lần thuộc phiếu chưa hủy. Mức 0 đ chỉ ghi được khi hộ chưa có lần nào cho quỹ đó, nghĩa là "đã hỏi, không đóng" (AC-023). Sau đó nếu hộ đóng một số tiền lớn hơn 0 thì quỹ đó tính là "đã đóng". Như vậy mỗi hộ, với mỗi quỹ, ở một trong ba trạng thái: chưa thu (chưa có lần nào), không đóng (chỉ có lần 0 đ), đã đóng (tổng lớn hơn 0).
30. **Phiếu chỉ gồm khoản 0 đ:** vẫn được lưu và có số biên lai như mọi phiếu, hiển thị "Không thu tiền" và không in biên lai.
31. **Số biên lai (AC-039):** có dạng `PT-<năm>-<5 chữ số>`, ví dụ `PT-2026-00001`; năm là năm lập phiếu, mỗi năm đánh lại từ 00001 và tăng liên tục, không có khoảng trống, kể cả khi hai máy cùng lập phiếu. Phiếu hủy vẫn giữ số của mình; số đó không được cấp lại.
32. **Chốt bù tháng cũ (US-009):** được chốt một tháng đã qua (ví dụ quên chốt), hệ thống tính hộ đã chuyển đến không sau ngày cuối tháng đó và khoản bắt buộc có hiệu lực trong tháng đó. Chỉ tính các hộ **còn đang ở tại lúc chốt**: hộ đã ở trong tháng đó nhưng chuyển đi trước lúc chốt bù sẽ không có khoản phải nộp của tháng đó. Vì vậy Ban quản trị nên chốt công nợ ngay trong tháng (màn hình chính nhắc khi tháng hiện tại chưa chốt, giả định 15).
33. **Khoản phải nộp 0 đ không phải nợ:** khoản đã sửa về 0 đ (US-008, ví dụ miễn phí cho hộ khó khăn) không hiện ở tra cứu phí, không tính vào tổng nợ và không cần thu.
34. **Thu không đủ thì không thu gì (US-011):** nếu một khoản trong phiếu vừa được thu hoặc vừa bị sửa ở máy khác, cả phiếu bị từ chối và người thu được nhắc tra cứu lại; không lập phiếu thiếu khoản mà người thu không thấy.
35. **Thông báo phí (US-015):** chỉ in cho tháng đã chốt; thông báo của mỗi hộ gồm khoản của tháng, các khoản tháng trước chưa đóng và tổng cần đóng. Một hộ nhiều khoản thì in nhiều trang: trang nào cũng lặp lại phần đầu (đơn vị, tháng, căn hộ, chủ hộ) và ghi "Trang i/n" đếm riêng theo hộ; dòng tổng cần đóng chỉ ở trang cuối, không bị cắt (thiếu chỗ thì sang trang mới cùng dòng cuối cùng). "In cho tất cả" chỉ gồm hộ đang ở còn khoản cần đóng, mỗi hộ bắt đầu ở trang mới; hộ đã chuyển đi in riêng từng hộ khi cần.
36. **Danh sách tạm vắng (US-004):** tính theo một ngày Ban quản trị chọn (mặc định hôm nay): người đang ở, thuộc hộ đang ở, có đợt tạm vắng chứa ngày đó. Gồm họ tên, ngày sinh, số CCCD, căn hộ, thời gian tạm vắng, lý do.
37. **Biên lai (US-013):** in số tiền bằng chữ và chỗ ký của người nộp, người thu; tên chủ hộ là chủ hộ tại lúc in. Số lần in được đếm sau khi máy in nhận lệnh, nên đóng màn xem trước mà không in thì lần sau vẫn là bản in đầu.
38. **Giờ hệ thống:** thời điểm lập/hủy phiếu, năm của số biên lai và điều kiện hủy trong ngày lấy theo giờ của máy chủ dữ liệu (ứng dụng đặt múi giờ phiên +07:00, giờ Việt Nam), không theo giờ máy thu ngân, để chỉnh lịch máy không hủy được phiếu cũ.
39. **Hộ đã chuyển đi chỉ thu các khoản còn nợ (US-007, US-010):** tra cứu phí vẫn tìm được hộ đã chuyển đi còn nợ để thu tiếp (giả định 21), nhưng hộ đó không còn ở tòa nhà nên không ghi đóng góp tự nguyện: màn thu phí không liệt kê quỹ nào cho hộ này, và lập phiếu có dòng đóng góp (kể cả 0 đ) bị từ chối với "Hộ đã chuyển đi chỉ thu các khoản còn nợ".
40. **Tìm kiếm không phân biệt hoa thường và dấu:** gõ "nguyen" tìm ra "Nguyễn", để tìm hộ, nhân khẩu bằng bàn phím không gõ dấu vẫn được.
41. **Báo cáo thu Excel (US-018, AC-050, AC-051):** theo tháng chọn; mỗi phiếu thu chưa hủy trong tháng một dòng, theo sổ thu (RAW-031): STT, mã căn hộ, chủ hộ, mỗi khoản/quỹ có tiền trong tháng một cột, tổng, ngày thu, số biên lai; dòng cuối cộng từng cột. Tháng không có phiếu thì báo "không có dữ liệu" và không tạo tệp.
42. **Xuất tệp (AC-014, US-018):** chỉ xuất `.xlsx`, dùng chung cho danh sách tạm vắng và báo cáo thu. Cần PDF thì in qua máy in PDF từ màn xem trước (giả định 27).
43. **Sao lưu (TS-001, AC-066, AC-067):** sao lưu tự động hằng ngày, tên tệp có ngày giờ, ghi lại thời điểm và kết quả từng lần, giữ các bản gần nhất; mật khẩu không ghi trong mã nguồn hay repo. Có hướng dẫn khôi phục; kiểm thử bằng cách khôi phục vào một CSDL MySQL riêng rồi đối chiếu số liệu.
44. **Nhật ký thao tác (TS-002, AC-068, AC-069):** ghi cùng lúc với thao tác (thao tác lỗi thì không ghi): lập/hủy phiếu thu, sửa số tiền phải nộp, tạo khoản thu tự nguyện và sửa đơn giá, sửa/đóng/mở lại khoản tự nguyện, chốt công nợ, thêm/sửa/chuyển đi hộ, thêm/sửa/chuyển đi nhân khẩu, đổi chủ hộ, ghi và sửa đợt tạm trú/tạm vắng, tạo tài khoản, đổi vai trò/khóa/mở khóa/đặt lại mật khẩu. Mỗi dòng có người làm, thời điểm (giờ máy chủ, giả định 38), thao tác, đối tượng, nội dung thay đổi. Nhật ký chỉ thêm, không sửa, không xóa được, kể cả bằng tài khoản ứng dụng. Chỉ Quản trị viên xem, mới nhất ở trên.
45. **Thống kê theo khoản (US-019, AC-052, AC-053):** "đợt" của khoản bắt buộc là tháng đã chốt; của khoản tự nguyện là khoảng thời gian thu của khoản (từ ngày – đến ngày). Chỉ tính phiếu chưa hủy; chưa có giao dịch thì tổng là 0 đ.
46. **Hạn nộp và biểu đồ công nợ 6 tháng (US-016):** hạn nộp các khoản bắt buộc của một tháng là **ngày cuối cùng của tháng được chốt công nợ**. Biểu đồ "Thu phí 6 tháng gần nhất" ở màn hình chính vẽ theo công nợ của từng tháng đã chốt, không theo ngày thu: mỗi cột là tổng phải nộp các khoản bắt buộc của tháng đó (không gồm quỹ tự nguyện; khoản đã sửa về 0 đ không tính, giả định 33), chia ba phần: "Thu đúng hạn" (phiếu chưa hủy lập không sau 23:59:59 ngày cuối tháng), "Thu trễ hạn" (phiếu chưa hủy lập từ ngày đầu tháng sau) và "Còn nợ". Tỷ lệ trên đầu cột là (đúng hạn + trễ hạn) / phải nộp, làm tròn xuống. Tháng chưa chốt không có cột, ghi "Chưa chốt". Phiếu đã hủy không tính: khoản trở lại "còn nợ" cho tới khi thu lại, và lần thu lại sau hạn là trễ hạn. Hệ quả: tháng được chốt bù sau khi đã qua (giả định 32) thì mọi khoản thu của tháng đó đều là trễ hạn. Thẻ "Đã thu tháng này" vẫn tính theo ngày thu (giả định 24), nên có thể khác cột tháng hiện tại: thẻ gồm cả tiền nợ tháng trước đóng trong tháng này và đóng góp tự nguyện.

Các giả định 47–49 bổ sung khi đưa các trường dữ liệu của TV2 vào CSDL.

47. **Trường nhân khẩu bổ sung là tùy chọn:** bí danh, nơi sinh, quê quán, dân tộc, tôn giáo, nghề nghiệp, nơi làm việc, ngày cấp và nơi cấp CCCD, ghi chú đều không bắt buộc khi khai báo nhân khẩu. Mục đích là báo cáo nhân khẩu cho công an phường đủ trường khi cần (AC-014). Chưa có số CCCD thì không có ngày cấp, nơi cấp. Mười trường này nhập được ở form thêm và sửa nhân khẩu (US-029). Ngày cấp CCCD, nếu có, từ ngày sinh đến ngày hôm nay.
48. **Dân tộc, tôn giáo là dữ liệu cá nhân nhạy cảm** (Nghị định 13/2023/NĐ-CP về bảo vệ dữ liệu cá nhân): chỉ Quản trị viên xem được, và nhập khi thêm hoặc sửa nhân khẩu; Thủ quỹ không thấy hai trường này (NFR-009, US-022). Không điền sẵn giá trị mặc định cho hai trường này.
49. **Tạm vắng ghi nơi đến; phiếu thu ghi họ tên người nộp:** mỗi đợt tạm vắng có thể ghi nơi đến (để trống với đợt tạm trú, vì nơi thường trú đã ghi ở nhân khẩu) và số giấy tạm trú/tạm vắng nếu có. Phiếu thu ghi họ tên người đến nộp tiền, có thể khác chủ hộ, tách khỏi tài khoản Thủ quỹ đã thu (US-012); kèm ghi chú tùy chọn. Để trống thì lưu tên chủ hộ lúc thu, không lấy tên lúc in vì hộ có thể đã đổi chủ hộ; phiếu lập trước ngày 23/12/2026 giữ nguyên, in "(không ghi)".
50. **Độ dài mật khẩu (US-020, US-023):** mật khẩu tối thiểu 8 ký tự, áp dụng cho mọi mật khẩu của tài khoản. Căn cứ: `TaiKhoanService.MAT_KHAU_TOI_THIEU` (AC-056 chỉ ghi "độ dài tối thiểu", không nêu con số). Mã nguồn áp dụng khi tạo tài khoản (US-020) và đổi mật khẩu (US-023), kèm độ dài tối đa 64 ký tự (`MAT_KHAU_TOI_DA`). Đặt lại mật khẩu (US-022, giả định 18) không nhận mật khẩu nhập tay mà sinh mật khẩu tạm 12 ký tự có chữ hoa, chữ thường và chữ số, nên luôn đủ độ dài tối thiểu.

Giả định 51 chốt ở họp Sprint Review 1 ngày 22/11/2026.

51. **Phạm vi "thu phí" của Thủ quỹ (AC-060, US-022):** "thu phí" gồm cả công việc trước và sau khi thu tiền, đúng như các story viết "Là Thủ quỹ": Thủ quỹ được chốt công nợ đầu tháng (US-009), sửa khoản phải nộp của hộ trước khi hộ đóng (US-008), xuất báo cáo thu (US-018) xem thẻ tổng thu tháng trên Trang chính (US-016), xem và xuất Excel hai màn Hộ nợ đọng (US-017), Thống kê theo khoản thu (US-019). Đổi đơn giá phí (US-005, AC-016), tạo khoản thu tự nguyện (US-006), quản lý hộ và nhân khẩu và quản lý tài khoản chỉ Quản trị viên. (Trước 24/12/2026, US-017 và US-019 chỉ Quản trị viên; đổi khi soát lỗi, căn cứ [03-visionary-scenario.md](03-visionary-scenario.md) mục 8.) Bảng chi tiết: `docs/design/phan-quyen.md`.

Giả định 52 bổ sung ngày 23/11/2026, đã thống nhất ở họp 29/11/2026
([biên bản](../meeting-notes/2026-11-29-sprint-review-2.md), mục 4).

52. **Quan hệ Bố/Mẹ (US-002, AC-006):** ngoài bốn quan hệ AC-006 nêu, nhân khẩu được khai báo quan hệ Bố/Mẹ với chủ hộ (hộ có bố mẹ sống cùng con là chủ hộ). Bổ sung khi hoàn thiện US-002, đã thống nhất ở họp 29/11.

Giả định 53–60 bổ sung ngày 12/12/2026 sau buổi kiểm thử nhóm, cho các
chức năng bổ sung ở tuần chốt (US-028 – US-032).

53. **Không sửa mã căn hộ (US-028):** mã căn hộ gắn với phiếu thu, biên lai, công nợ; nhập sai mã thì đánh dấu hộ chuyển đi và thêm lại. Hộ, nhân khẩu đã chuyển đi chỉ xem, không sửa.
54. **Sửa diện tích không tính lại tháng đã chốt (US-028, AC-082):** `phai_nop.so_tien` đã lưu khi chốt nên giữ nguyên; muốn sửa tiền của tháng đã chốt thì dùng US-008.
55. **Sửa là đính chính (US-029):** biên lai, thông báo phí in lại sau khi sửa hiện tên đã sửa; nhật ký giữ tên cũ; họ tên người nộp (`nguoi_nop`) trên phiếu không đổi.
56. **Phiếu thu không có chức năng sửa:** lập sai thì hủy và lập lại (US-014).
57. **Sửa khoản thu tự nguyện đã có đóng góp (US-030):** vẫn sửa được tên và ghi chú; phiếu đã lập không đổi số tiền; thời gian thu phải gồm ngày của mọi phiếu chưa hủy (AC-091). Khoản bắt buộc không sửa tên, thời gian.
58. **Đợt tạm trú, tạm vắng không đổi người (US-031, AC-096):** nhập nhầm người thì sửa đến ngày bằng từ ngày và ghi lý do "nhập nhầm", rồi ghi đợt mới cho đúng người. Đợt sau khi sửa vẫn theo giả định 11 (không chồng ngày với đợt khác của cùng người).
59. **Ngừng thu và thu trở lại khoản tự nguyện (US-030, AC-092):** ngừng thu là kết thúc đợt vận động sớm hơn đến ngày; khoản đã ngừng thu không nhận đóng góp mới, phiếu đã lập giữ nguyên. Bấm nhầm thì thu trở lại được.
60. **Sửa là đính chính cả lịch sử biến động (US-028, US-031):** sửa ngày chuyển đến của hộ thì ngày của các dòng "chuyển đến" cùng hộ trong Lịch sử biến động đổi theo trong cùng giao dịch; chỉ đổi dòng có ngày trùng ngày cũ của hộ, người vào hộ ngày khác giữ ngày của họ. Sửa đợt tạm trú, tạm vắng cũng cập nhật dòng lịch sử của đợt đó. Không thêm dòng mới; người ghi và thời điểm ghi giữ nguyên; giá trị cũ nằm ở Nhật ký.
61. **Mức tối đa của đơn giá và số tiền cố định (US-005, US-006, US-030):** 100.000.000 đồng (đ/m² với khoản theo diện tích), không quá 2 chữ số thập phân; lớn hơn hoặc lẻ hơn thì báo dưới ô, không lưu. Mức này để diện tích lớn nhất (9.999,99 m²) nhân đơn giá vẫn lưu được.

Giả định 62–73 cho bản v2.0 (US-024, US-025), **đã chốt (15/12)**. Thiết kế đi kèm: [thiet-ke-v2.md](../design/thiet-ke-v2.md).

62. **Xe tính phí trong tháng (US-024):** xe được tính đủ tháng nếu ngày bắt đầu gửi không sau ngày cuối tháng và ngày ngừng (nếu có) không trước ngày đầu tháng. Đăng ký hay ngừng giữa tháng đều tính cả tháng, không chia theo ngày, giống hộ chuyển đến giữa tháng (giả định 15).
63. **Đổi xe cùng loại thì sửa biển số**, không ngừng rồi đăng ký mới, để tháng đó không tính hai xe.
64. **Chốt lại không tính lại số xe (US-024):** tháng đã chốt mà hộ đã có khoản gửi xe thì giữ nguyên (giả định 15); cần thu thêm hoặc bớt thì sửa bằng US-008. Hộ chưa có khoản gửi xe thì chốt lại sẽ bổ sung.
65. **Đơn giá gửi xe** đổi ở Danh mục khoản thu như đơn giá khác, tối đa theo giả định 61; khoảng giá ở giả định 14 chỉ áp dụng cho phí dịch vụ, phí quản lý.
66. **Biển số** lưu ở dạng chữ hoa, bỏ dấu cách, chấm, gạch; chỉ duy nhất trong các xe đang gửi. Xe đạp, xe đạp điện không quản lý.
67. **Hộ chuyển đi** thì mọi xe đang gửi của hộ được ngừng trong cùng giao dịch, ngày ngừng là ngày chuyển đi.
68. **Kỳ trong tệp thu hộ** là tháng phải nộp ở chung cư (tháng thu), không phải tháng tiêu thụ; dạng `MM/yyyy` và phải là tháng đã chốt công nợ: tiền điện tháng 11 thu trong tháng 12 thì ghi `12/2027`.
69. **Tệp CSV:** UTF-8, dòng đầu `ma_can_ho,loai_dich_vu,ky,so_tien`, phân cách bằng dấu phẩy hoặc chấm phẩy (Excel tiếng Việt), loại dịch vụ `DIEN`, `NUOC`, `INTERNET`, số tiền viết liền không dấu chấm, từ 1 đến 100.000.000 đồng.
70. **Một dòng sai thì không nhập cả tệp**; hệ thống báo hết các dòng sai trong một lần để sửa tệp rồi nhập lại.
71. **Trùng kỳ:** mỗi hộ, mỗi dịch vụ, mỗi tháng một khoản. Tệp sau không ghi đè; muốn đổi số thì sửa bằng US-008.
72. **Tiền thu hộ không phải thu của chung cư:** không tính vào tổng thu tháng, tỷ lệ thu, biểu đồ công nợ, thống kê theo khoản thu và báo cáo thu; báo cáo thu có mục "Thu hộ" riêng. Loại theo từng dòng của phiếu: phiếu gồm cả phí chung cư và thu hộ thì biên lai vẫn ghi đủ tổng tiền cư dân đã nộp. Vì vậy tổng thu của chung cư cộng tổng thu hộ mới khớp sổ quỹ (bổ sung cho giả định 24).
73. **Nợ đọng gồm cả khoản thu hộ chưa đóng** khi đếm số tháng nợ và cộng tiền nợ; phần thu hộ hiển thị tách rõ là khoản thu hộ.

Giả định 74–75 bổ sung ngày 23/12/2026, sau lượt kiểm tra theo vai trò.

74. **Giảm số tiền phải nộp phải ghi lý do (US-008):** số tiền mới nhỏ hơn số tiền đang lưu thì ô ghi chú là bắt buộc, để trống thì không lưu; tăng tiền hoặc giữ nguyên thì không bắt buộc. Lý do nằm trong ghi chú của khoản và trong nhật ký, không in lên giấy gửi cư dân. Lưu mà số tiền và ghi chú đều không đổi thì không ghi gì.
75. **Nơi nộp, số tài khoản trên thông báo phí (US-015):** đọc từ tệp `config/thong-tin-thu-phi.properties` của từng nơi cài đặt, không bắt buộc, không lưu trong CSDL. Thiếu tệp hoặc để trống dòng nào thì không in dòng đó và không báo lỗi. Khoản đã sửa tiền in kèm số gốc; khoản có hạn nộp trước ngày in thì ghi "Quá hạn".

Giả định 76 bổ sung ngày 23/12/2026, sau lượt rà soát ba vai.

76. **Mất kết nối đúng lúc lưu phiếu thu:** lỗi xảy ra trước khi gửi lệnh lưu thì chắc chắn chưa lưu. Lỗi ở chính lệnh lưu thì chưa biết, nên phần mềm mở kết nối mới, khóa dòng hộ để chờ giao dịch cũ kết thúc rồi tìm phiếu theo số biên lai, hộ, người thu, thời điểm và tổng tiền. Tìm thấy là đã lưu; không thấy là chưa lưu và thu lại được. Chưa kiểm được thì phần mềm giữ thông tin phiếu tới khi tắt ứng dụng, và không lập phiếu nào khác trước khi kiểm xong.

Giả định 77–78 bổ sung ngày 24/12/2026, khi làm đủ các màn thống kê.

77. **Thống kê theo khoản thu (bổ sung cho giả định 45):** tính theo tháng của khoản, không theo ngày thu tiền, nên có thể khác Báo cáo thu. Phải thu lấy số tiền hiện tại của khoản, kể cả khoản đã sửa và hộ đã chuyển đi; khoản 0 đ không tính vào số hộ. Phải thu = Đã thu + Còn nợ; tỷ lệ phần trăm làm tròn xuống. Khoản tự nguyện không có "còn nợ"; trung bình chỉ chia cho hộ có tổng đóng góp lớn hơn 0 đ, tròn đến đồng.
78. **Mức nợ ở Hộ nợ đọng (bổ sung cho giả định 25):** mặc định từ 3 tháng, có thể xem từ 1 hoặc 2 tháng. "Nợ từ tháng" là tháng cũ nhất còn khoản chưa đóng. Số điện thoại là số của hộ, hộ chưa ghi thì để "–".

Giả định 79–82 bổ sung ngày 24/12/2026, khi làm đủ các màn tra cứu.

79. **Tra cứu nhật ký (bổ sung cho giả định 44):** mở màn hiện 30 ngày gần nhất, tính cả hôm nay; hai đầu khoảng ngày đều được tính. Tìm không phân biệt hoa thường, dấu, và coi "đ" như "d"; ký tự % và _ tìm như chữ thường. Mỗi lần tải 200 dòng, mới nhất trước.
80. **Danh sách phiếu thu:** tháng là tháng của ngày lập phiếu. Chữ gõ khớp mã căn hộ thì theo tháng đang chọn, khớp số biên lai thì tìm trong mọi tháng; bộ lọc trạng thái, hình thức luôn được áp dụng.
81. **Tìm người trong cả tòa nhà:** gõ họ tên, số CCCD hoặc mã căn hộ thì danh sách ở màn Nhân khẩu thu hẹp ngay, xóa chữ thì về đủ. Mặc định chỉ hiện người đang ở; chọn "Hiện cả người đã chuyển đi" thì hiện cả hai. Danh sách không hiện dân tộc, tôn giáo (giả định 48). Chỉ Quản trị viên dùng được, như màn Nhân khẩu.
82. **Hình thức ở Báo cáo thu (bổ sung cho AC-050):** bộ lọc áp dụng cho dải số tổng, biểu đồ và danh sách trên màn. Tệp Excel, kể cả mục Đối chiếu quỹ, luôn tính cả tháng. Cột Hình thức nằm cuối tệp để các cột theo mẫu sổ cũ không đổi chỗ.

Giả định 83–86 bổ sung ngày 24/12/2026, khi làm chắc Trang chính và Thu phí.

83. **Thẻ "Còn nợ":** cộng mọi khoản bắt buộc chưa đóng của các tháng đã chốt, gồm thu hộ và hộ đã chuyển đi, nên bằng tổng cột Tổng nợ ở Tra cứu phí. Thủ quỹ xem cả danh sách ở màn Hộ nợ đọng nhưng không có số điện thoại của hộ, kể cả trong tệp Excel, vì đó là thông tin của hộ (AC-062). Bấm thẻ thì màn Hộ nợ đọng mở ở mức từ 1 tháng để tổng khớp thẻ. (Trước 24/12/2026, Thủ quỹ chỉ xem số tổng; đổi khi soát lỗi, cùng căn cứ giả định 51.)
84. **Nhắc chốt tháng bị bỏ quên (bổ sung cho giả định 15):** chỉ nhắc các tháng trong 6 tháng gần nhất, tính cả tháng này, và sau lần chốt đầu tiên. Chưa chốt lần nào thì chỉ nhắc tháng này. Nút mở màn Chốt công nợ ở tháng cũ nhất đang bị nhắc.
85. **"Thu tất cả" (bổ sung cho AC-033):** hỏi lại một lần rồi lập phiếu ngay. Tiền quỹ đã gõ được tính cùng phiếu và ghi rõ trong hộp hỏi. Chưa chọn hình thức thanh toán thì báo ở ô đó, các khoản vẫn được chọn sẵn. Lần nào bấm cũng hỏi, kể cả khi phiếu trước đứt mạng lúc lưu; phần mềm vẫn kiểm phiếu đó trước, đã lưu rồi thì không lập thêm.
86. **Tháng đã chốt mà tổng phải nộp bằng 0** (vd mọi khoản được miễn) ghi "Không có khoản phải nộp", không ghi 0%.

Giả định 87–89 bổ sung ngày 24/12/2026, khi kiểm từng nút, từng ô nhập.

87. **Ghi chú phiếu thu:** xem lại ở chi tiết phiếu (màn Phiếu thu) và cột cuối tệp Excel Báo cáo thu, sau Hình thức. Không in lên biên lai vì mẫu biên lai đã chốt.
88. **Xem chi tiết nhân khẩu:** chỉ xem, dùng được cả với người đã chuyển đi; ai mở được màn Nhân khẩu thì xem được, như quyền sửa.
89. **"Cập nhật lúc":** là giờ trên máy người dùng của lần đọc dữ liệu thành công gần nhất, hiện khi rê chuột vào nút "Tải lại". Đọc lỗi thì giữ giờ cũ.

Giả định 90–93 bổ sung ngày 24/12/2026 khi soát lỗi, để mở màn là thấy số liệu, căn cứ [03-visionary-scenario.md](03-visionary-scenario.md) mục 8.

90. **Tạm trú, tạm vắng của cả tòa nhà:** "đang" tạm trú, tạm vắng tính như Báo cáo nhân khẩu: hôm nay nằm trong đợt, người và hộ còn đang ở. "Sắp hết hạn" là đợt đang hiệu lực còn từ 0 đến 7 ngày, tính cả ngày cuối. Danh sách xếp đợt đang hiệu lực trước (sắp hết hạn lên đầu), rồi đợt sắp tới, rồi đợt đã hết hạn mới nhất trước. Người hoặc hộ đã chuyển đi không tính vào "đang", vẫn thấy ở "Tất cả" và ghi "Đã chuyển đi".
91. **Tháng mở sẵn (bổ sung cho giả định 80):** Phiếu thu, Báo cáo thu mở ở tháng này; tháng này chưa có phiếu thì mở tháng gần nhất trước đó có phiếu và ghi rõ. Phiếu thu tính cả phiếu đã hủy, Báo cáo thu chỉ tính phiếu còn hiệu lực. Người dùng tự chọn tháng trống thì giữ đúng tháng đó.
92. **"Tôi đã thu hôm nay" (Trang chính của Thủ quỹ):** tổng tiền các phiếu còn hiệu lực do người đang đăng nhập lập trong ngày hôm nay, tách tiền mặt và chuyển khoản. Gồm mọi khoản trong phiếu, kể cả quỹ tự nguyện và thu hộ, vì là số để đối chiếu tiền đang giữ. Phiếu đã hủy, phiếu người khác lập không tính.
93. **"Hộ chưa nộp đủ":** tính ở tháng đã chốt gần nhất, là số hộ còn ít nhất một khoản lớn hơn 0 đ chưa đóng trên số hộ có khoản phải nộp, gồm cả thu hộ. "Hộ cần thu" xếp hộ nợ nhiều tháng trước, tối đa 8 hộ; "Phiếu tôi lập gần đây" là 5 phiếu gần nhất, kể cả phiếu đã hủy.

Giả định 94–98 bổ sung ngày 25/12/2026 khi rà soát trước v2.1.0.

94. **Số liệu lạ thì hỏi lại, không chặn:** chủ hộ chưa đủ 18 tuổi khi thêm hộ (như khi đổi chủ hộ), người trên 120 tuổi, đợt tạm trú, tạm vắng dài hơn 5 năm, xe bắt đầu gửi trước ngày hộ chuyển đến. Vẫn có thể đúng nên người dùng đọc lại rồi quyết định. Chặn hẳn các trường hợp chắc chắn sai: khi thêm hộ, hoặc khi sửa hộ mà đổi ngày chuyển đến, ngày đó trước ngày sinh của chủ hộ hiện tại; đợt tạm trú, tạm vắng bắt đầu trước ngày sinh; mã căn hộ, biển số không có cả chữ và số. Sửa mà giữ nguyên giá trị cũ thì không hỏi, không chặn lại.
95. **Một biển số chỉ tính một lần trong một hộ (bổ sung cho giả định 62, 63):** ngừng gửi nhầm rồi đăng ký lại cùng biển số trong tháng thì tháng đó vẫn tính một xe, theo loại xe của lần đăng ký mới nhất. Xe chuyển sang hộ khác trong tháng vẫn tính ở cả hai hộ.
96. **Xe đã hẹn ngày ngừng:** vẫn là đang gửi tới ngày đó. Hộ khác đăng ký cùng biển số chỉ được bắt đầu từ ngày ngừng trở đi.
97. **Thời gian chờ máy chủ:** không tới được máy chủ thì báo lỗi sau 5 giây; máy chủ nhận lệnh mà không trả lời thì sau 30 giây; chờ máy khác nhả dữ liệu tối đa 10 giây. Tệp cấu hình ghi giá trị riêng thì theo tệp. Mất kết nối đúng lúc lưu nhân khẩu thì phần mềm không biết máy chủ đã lưu hay chưa, nên nhắc xem lại danh sách trước khi lưu lại.
98. **Ngày giờ:** phần mềm luôn dùng giờ Việt Nam dù Windows đặt múi giờ khác. Giờ trên phiếu thu, nhật ký và hạn hủy phiếu trong ngày theo giờ máy chủ. Hạn chế đã biết: "hôm nay" ở các chỗ khác (thẻ "Tôi đã thu hôm nay", tháng mở sẵn, quỹ đang thu, kiểm tra ngày nhập) lấy theo đồng hồ của máy đang dùng, đồng hồ sai ngày thì các chỗ này sai theo.
