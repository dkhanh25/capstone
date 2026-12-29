# P1 · Người học muốn tiến bộ ở đâu sau một buổi luyện?

Ghi nhận từ Khánh ngày 28/12/2026. Ưu tiên cao cho vòng rà soát sản phẩm tiếp theo.
Đây là giả thuyết cần thử với người học. Các đề xuất dưới đây chưa thay đổi phạm vi đã chốt.

## Vấn đề cần kiểm chứng

Khánh thấy luồng hiện tại giống một chuỗi điền dữ liệu để mở nút chấm bài. Người học
phải hiểu mục tiêu, phiên bản, vai trò và minh chứng trước khi nhận được giá trị.
Ở trang Minh chứng, ô chọn nhỏ và nút chấm nằm xa bài đang đọc. Trên điện thoại
người học dễ mất dấu bài nào đã chọn và việc gì còn thiếu.

Theo [RP12](../../report/research/rp12-ui-ux.md) và [ma trận yêu cầu](../../report/requirement-traceability.md),
cần kiểm tra liệu người học có tự chọn được một việc vừa sức, thử làm, nhìn lại
kết quả và biết mình muốn làm gì tiếp theo.

| Ưu tiên | Tình huống | Thử trong vòng refine | Dấu hiệu để Khánh kiểm tra |
| --- | --- | --- | --- |
| P1 · FR04, FR05, FR06 | Đã có bài làm | Cho xem trước đúng đoạn và phiên bản đã chọn. Đặt câu hỏi cụ thể cạnh bài, chẳng hạn “Bài này đã thử cả hai phía của ngưỡng chưa?”. Giữ quyền sửa phạm vi và phản biện. | Trước khi gửi, người học chỉ được bài và điều kiện nào AI sẽ xem, bỏ chọn được bằng một tay. |
| P1 · FR08, FR16 | Có 15 phút để luyện | Mở thẳng việc đang làm, cho ghi kết quả ngắn hoặc trở ngại, rồi chọn tiếp tục, đổi bước hay nghỉ. | Có thể hoàn tất một buổi mà không cần gọi AI. Quay lại thấy đúng bước và kết quả vừa ghi. |
| P1 · FR07, FR09 | Nhận phản hồi | Đặt trích dẫn và điều còn thiếu cạnh nhau. Cho thử bổ sung rồi so sánh hai lần làm khi cùng cơ sở đánh giá. | Người học giải thích được mình đã sửa gì. Hoàn thành một bước không tự nâng mức kỹ năng. |

## Phản biện và câu hỏi cho buổi review

Chọn minh chứng rõ ràng giúp tránh gửi nhầm bài riêng tư (FR04-AC04). Tự chọn hết
có thể giảm số lần bấm nhưng làm mất quyền kiểm soát. Thử giữ thao tác chọn rõ ràng
và chỉ mở tùy chọn nâng cao khi cần. Với mục tiêu chưa có tiêu chí, xem [đề xuất sau M7](tickets.md#m7-tiêu-chí-cá-nhân-và-catalog).

Thử hai điểm bắt đầu với cùng bài kiểm thử giá trị biên. Một người có bài sẵn,
một người chỉ có 15 phút và chưa viết gì. Quan sát chỗ họ phải quay lại, có hiểu
vì sao cần cặp 499.999 và 500.000 đồng hay không, và bước họ chọn sau phản hồi.
Hỏi “Nếu đóng ứng dụng bây giờ, bạn sẽ thử gì tiếp?” trước khi hướng dẫn thêm.
Ghi riêng số người tự đi tiếp, số lần cần trợ giúp và trường hợp chọn nhầm bài.
