# Điểm cần review và nhu cầu ngoài danh mục API

Đã có bản nháp cho [56 thao tác](README.md). Khánh đã chọn hướng cho các mục dưới đây. Nam cần review trước khi triển khai.

## Cần chốt trước

- [ ] **1. Đăng nhập và phiên** · Khánh chọn email, mật khẩu, xác minh email và Bearer token lưu trong localStorage. Nam review [D36](../docs/decisions/d36.md) và [8 API tài khoản](uc00-accounts/README.md), nhất là rủi ro XSS, thu hồi token và xác minh email. D12.01–02 cần đổi form. DEC-9 vẫn mở.
- [ ] **2. Đối sánh theo điều kiện** · Khánh chọn từng đoạn trích và từng điều kiện. Nam review [D37](../docs/decisions/d37.md), [lượt chạy](assessment/README.md) và [đọc, quyết định đề xuất](uc03-mapping/README.md).
- [ ] **3. Nhận định nhiều tiêu chí** (Nam + Khánh). [Bản nháp BE-07](uc03-assessments/README.md) theo hướng Khánh chọn để review. Một lượt thành công trả một mã nhận định, từng tiêu chí có mức hỗ trợ và độ mới riêng. Cần Nam review mô hình lưu và cách UC04 xử lý khi chỉ một tiêu chí hết hiệu lực. DEC-8 về `observed_unmet` vẫn mở.

[D35](../docs/decisions/d35.md) đã chốt DEC-4 và DEC-5. UI cần đổi thông báo lưu bước và danh sách loại minh chứng.

## 10 thao tác mới chờ Nam review

[D38](../docs/decisions/d38.md) ghi hướng Khánh đã chọn. Các chi tiết dưới đây còn cần thống nhất.

- [UC05](uc05-progress/README.md) · DEC-7 giữ cả thêm bước thủ công và ghi kết quả khi bước còn mở. Review cách dùng lại resultId và sửa hoặc gỡ phản hồi. BE-23 vẫn cần cấp ID gợi ý.
- [UC06](uc06-reviews/README.md) · DEC-10 tách quan sát khỏi chuyển trạng thái. Review nextChoice, sự kiện lịch sử và dữ liệu bản nháp. BE-25 vẫn cần API lưu nháp.
- [UC08a](uc08a-checkpoints/README.md) · DEC-11 lấy mốc đến hạn và sắp tới theo mục tiêu trong khoảng thời gian. Review biên thời gian và điều kiện ẩn.
- [UC09](uc09-deletions/README.md) · DEC-12 hỗ trợ bốn phạm vi và biên nhận chỉ xem trạng thái khi xóa tài khoản. Review thời điểm cấp, hạn biên nhận và nơi giữ dấu xóa.

## UI có nhưng chưa có endpoint

| Màn hình | Cần endpoint | Ghi chú |
| --- | --- | --- |
| D18.07, D35.07 | Đọc gợi ý bước | Cần trước API phản hồi |
| D14.05 | Danh sách tiêu chí cá nhân | Hiện chỉ đọc được phiên bản khi đã biết ID |
| D30.05–06 | Lưu trữ tiêu chí cá nhân | FR12-AC05 yêu cầu |
| D20.01, D26.02 | Đọc bản nháp và lịch sử công bố của catalog | Thiếu thì operator tải lại trang sẽ mất bản nháp đang mở |
| D11.02, D13.07 | Xem và sửa tên hiển thị | Docs chưa nhắc tới hồ sơ |
| D04.02, D24 | Lưu và đọc bản nháp kết quả | FR16-AC02 yêu cầu |
| D33.01–05 | Sắp xếp thứ tự ưu tiên | FR07-AC03 yêu cầu; contract UC04 chỉ giữ một ưu tiên hiện tại |
| D34.02–06 | Tách bước, đổi thứ tự bước | FR08-AC02 yêu cầu |
| D35.04–05 | So sánh hai lần nhận định | Có thể làm ở UI với danh sách nhận định BE-07 |
| D01.05 | Tìm kiếm trong mục tiêu | Docs không có; có thể lọc ở UI |

## Chỗ đã viết contract nhưng UI còn khác

Khi khác nhau, contract theo docs. Cần Khánh xác nhận hoặc sửa UI.

| Contract | UI | Contract đang viết |
| --- | --- | --- |
| [uc05-actions](uc05-actions/README.md) | Mở lại bước thì về "Đang làm" (D34.08) | Về `planned` theo ST02 |
| [uc05-actions](uc05-actions/README.md) | Bỏ qua được bước đang làm (D19.04) | Chỉ bỏ qua từ `planned` theo ST02 |
| [uc02-evidence](uc02-evidence/README.md) | Sửa được loại nguồn (D06.01) | Loại nguồn cố định sau khi tạo |
| [uc02-evidence](uc02-evidence/README.md) | Có nhãn và bộ lọc "Đang dùng" (D05.02) | Chưa có trường này vì chưa rõ định nghĩa |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Chặn điều kiện chưa rõ (D15.02) | Chỉ chặn điều kiện trống |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Hiện mã `API-02` | Không trả mã |
| [uc08a-reminders](uc08a-reminders/README.md) | Lời nhắc gắn với bước 03 (D21.01) | Chỉ gắn với mục tiêu |
| [uc07-catalog](uc07-catalog/README.md) | Nhập tên người rà soát (D20.03) | Lấy từ tài khoản đang đăng nhập |

## Giả định nhỏ, chỉ cần xác nhận

- [ ] Thiếu `If-Match` trả `400 invalid_request`.
- [ ] Danh sách nhận `limit` 1–100, mặc định 20.
- [ ] Nội dung minh chứng tối đa 20.000 ký tự.
- [ ] Lỗi `422` có thêm `errors` để UI biết trường nào sai.
- [ ] Xuất dữ liệu được theo một mục tiêu, không chỉ cả tài khoản.
- [ ] Hoàn thành được bước đang `planned` nếu đã làm ở ngoài.
- [ ] Tạo phiên bản mới của tiêu chí cá nhân chưa làm nhận định cũ; chỉ khi mục tiêu chọn phiên bản đó. FR12-AC04 có thể hiểu khác.
