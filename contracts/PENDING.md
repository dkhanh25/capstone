# Điểm cần review và nhu cầu ngoài danh mục API

Cả [69 API](README.md) đã có contract, và Nam đã duyệt hướng ngày 25/12 trong [D39](../docs/decisions/d39.md). Danh sách việc còn phải chốt nằm ở [file theo dõi](../docs/project/dec-review.md).

**Mới ngày 28/12:** thêm bốn API cho D33.01–05 và D34.02–06, xem [uc04](uc04/README.md) và [uc05-actions](uc05-actions/README.md). Màn hình và API giả chưa có. Cùng ngày có thêm lượt chạy gợi ý bước và API đọc gợi ý cho D18.07, D35.07, xem [uc05-progress](uc05-progress/README.md#suggested-steps). Thẻ "Gợi ý mẫu" ở trang kế hoạch và chữ ở D33.06 đang cho sẵn đáp án, cần đổi theo [RP20](../report/research/rp20-next-step-instruction.md#2-rủi-ro-lớn-nhất-gợi-ý-viết-sẵn-đáp-án).

**Mới ngày 29/12:** [uc11-personal-criteria](uc11-personal-criteria/README.md) có danh sách và lưu trữ cho D14.05, D30.05–06, nên màn chọn tiêu chí không cần nhập ID nữa. [uc07-catalog](uc07-catalog/README.md) có danh sách bản nháp, lịch sử và mở lại một bản cho D20.01, D26.02. Backend của cả hai đã xong.

Cùng ngày, [uc06-reviews](uc06-reviews/README.md) có API bản nháp cho D04.02, D24. Nháp lưu trên máy chủ, gửi xong tự xóa. Backend của cả UC06 đã xong.

**Khánh cần biết:** D39 đổi 6 chỗ trong contract viết ngày 24/12, nên cần sinh lại client.

## UI có nhưng chưa có endpoint

| Màn hình | Cần endpoint | Ghi chú |
| --- | --- | --- |
| D35.04–05 | So sánh hai lần nhận định | Có thể làm ở UI với danh sách nhận định BE-07 |
| D01.05 | Tìm kiếm trong mục tiêu | Docs không có; có thể lọc ở UI |

## UI cần sửa theo contract

Nam đã chốt theo contract trong D39. Khánh sửa các màn này.

| Contract | UI | Contract đang viết |
| --- | --- | --- |
| [uc05-actions](uc05-actions/README.md) | Mở lại bước thì về "Đang làm" (D34.08) | Về `planned` theo ST02 |
| [uc05-actions](uc05-actions/README.md) | Bỏ qua được bước đang làm (D19.04) | Chỉ bỏ qua từ `planned`. Bước đã bắt đầu thì tạm dừng |
| [uc02-evidence](uc02-evidence/README.md) | Sửa được loại nguồn (D06.01) | Loại nguồn cố định sau khi tạo |
| [uc02-evidence](uc02-evidence/README.md) | Có nhãn và bộ lọc "Đang dùng" (D05.02) | Đã có trường `inUse`: nhận định hiện hành đang dùng minh chứng này |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Chặn điều kiện chưa rõ (D15.02) | Chỉ chặn điều kiện trống |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Hiện mã `API-02` | Không trả mã |
| [uc08a-reminders](uc08a-reminders/README.md) | Lời nhắc gắn với bước 03 (D21.01) | Chỉ gắn với mục tiêu |
| [uc07-catalog](uc07-catalog/README.md) | Nhập tên người rà soát (D20.03) | Lấy từ tài khoản đang đăng nhập |

### Sửa chữ ở D33 và M33

Theo DEC-14, chỉ khoảng trống mới được xếp ưu tiên. Màn đang xếp R2 dù "đã có căn cứ". Đổi sang ví dụ "Kiểm thử biên trên v1" của D32.04, nơi R2 và R3 đều còn thiếu. Áp dụng cho cả desktop và mobile. **Chưa sửa trên Figma.**

| Màn | Chữ hiện tại | Đổi thành |
| --- | --- | --- |
| 01–09 | Kiểm thử biên dưới v8 | Kiểm thử biên trên v1 |
| 01 | Làm rõ vì sao ca 0 không kiểm tra biên trên. | Nêu ca 6 còn bỏ sót trường hợp nào. |
| 01 | Ôn thêm bằng ví dụ lỗi biên dưới. R2 đã có căn cứ. | Chỉ ra lỗi cụ thể mà ca 6 phát hiện được. |
| 02 | Tôi muốn kiểm tra lại lỗi chấp nhận 0 trước khi thêm ca 6. | Tôi muốn chỉ ra lỗi chấp nhận 6 trước khi nói về giới hạn. |
| 03 | Bạn có thể chuẩn bị bước ôn lỗi biên dưới. Chỉ lưu bước mới thay kế hoạch. | Bạn có thể chuẩn bị một bước cho R2. Kế hoạch chỉ đổi khi bạn lưu bước đó. |
| 04 | Có thể chuyển R3 lên trước để kiểm tra giới hạn của ca 0. | Có thể chuyển R3 lên trước để kiểm tra giới hạn của ca 6. |
| 05 | Ca 0 bỏ sót biên trên. Kế hoạch hiện tại không đổi. | Ca 6 bỏ sót biên dưới. Kế hoạch hiện tại không đổi. |
| 06, 07 | R2 · Lỗi biên dưới | R2 · Lỗi biên trên |
| 06 | Căn cứ · v8 | Căn cứ · v1 |
| 06 | Kiểm tra lỗi chấp nhận 0 trước khi thêm ca 6. | Chỉ ra lỗi chấp nhận 6 mà phép thử phát hiện. |
| 06 | Đổi điều kiện n < 1 thành n < 0 trong bản thử. Giải thích vì sao assert not is_valid(0) thất bại. | Đổi điều kiện n > 5 thành n > 6 trong bản thử. Giải thích vì sao assert not is_valid(6) thất bại. |
| 07 | So sánh kết quả của 0 trước và sau khi thay n < 1 bằng n < 0. Ghi lại assertion thất bại. | So sánh kết quả của 6 trước và sau khi thay n > 5 bằng n > 6. Ghi lại assertion thất bại. |
| 08 | Đổi điều kiện và giải thích vì sao phép thử với 0 thất bại. R3 vẫn là ưu tiên tiếp theo. | Đổi điều kiện và giải thích vì sao phép thử với 6 thất bại. R3 vẫn là ưu tiên tiếp theo. |
| 09 | So sánh kết quả của 0 trước và sau thay đổi. Ghi lại assertion thất bại. | So sánh kết quả của 6 trước và sau thay đổi. Ghi lại assertion thất bại. |

Cùng các màn này, theo [D35](../docs/decisions/d35.md) thì lưu là thêm bước mới:

| Màn | Chữ hiện tại | Đổi thành |
| --- | --- | --- |
| 06, 07 | Bước 03 | Bước mới |
| 08, 09 | Đã cập nhật bước 03 | Đã thêm bước 05 |
| 08, 09 | Kế hoạch · 2/4 đã xong | Kế hoạch · 2/5 đã xong |

## Giả định nhỏ đã nhận

- Thiếu `If-Match` trả `400 invalid_request`.
- Danh sách nhận `limit` 1–100, mặc định 20.
- Nội dung minh chứng tối đa 20.000 ký tự.
- Lỗi `422` có thêm `errors` để UI biết trường nào sai.
- Xuất dữ liệu được theo một mục tiêu, không chỉ cả tài khoản.
- Hoàn thành được bước đang `planned` nếu đã làm ở ngoài.
- Tạo phiên bản mới của tiêu chí cá nhân chưa làm nhận định cũ; chỉ khi mục tiêu chọn phiên bản đó. FR12-AC04 có thể hiểu khác.
