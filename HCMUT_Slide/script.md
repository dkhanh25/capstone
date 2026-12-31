# Kịch bản thuyết trình 15 phút

Thời gian ghi là thời gian nói. Số slide là số trang PDF. Trang 23–25 là phụ lục, chỉ mở khi hội đồng hỏi.

**Khánh nói slide 1–11** (bài toán, tổng quan, yêu cầu, phương án kiến trúc), khoảng 7:10.
**Nam nói slide 12–22** (chi tiết giải pháp, kết quả, kế hoạch, kết luận), khoảng 7:40.
Chỉ chuyển lời một lần, ở cuối slide 11.

| Slide | Người nói | Thời gian | Ý chính cần nói |
| --- | --- | --- | --- |
| 1 Bìa | Khánh | 0:20 | Chào hội đồng, giới thiệu tên đề tài và hai thành viên. Nói luôn: "Em trình bày phần bài toán, yêu cầu và hướng kiến trúc, bạn Nam trình bày chi tiết giải pháp và kết quả" |
| 2 Nội dung | Khánh | 0:15 | Bảy phần, đi theo thứ tự của phiếu chấm |
| 3 Bối cảnh | Khánh | 0:50 | Học SWE là một chu trình. Công cụ hiện có chỉ hỗ trợ từng phần. Đọc câu hỏi trung tâm |
| 4–5 Mục tiêu, phạm vi | Khánh | 1:00 | Ba mục tiêu gắn với tên đề tài. Bấm để hiện phần phạm vi: những gì có và những gì cố ý loại ra |
| 6 Ba vấn đề nền | Khánh | 1:00 | Ba vấn đề: tự điều chỉnh việc học, theo dõi tiến độ, độ tin cậy của AI. Mỗi nghiên cứu dẫn tới một quyết định thiết kế |
| 7 Giải pháp hiện có | Khánh | 0:50 | Bốn giải pháp, mỗi giải pháp thiếu một phần. Hướng của đề tài là liên kết kiểm tra được |
| 8 Tác nhân, UC | Khánh | 0:40 | Bốn tác nhân và quyền của từng tác nhân. Có 12 nhóm UC |
| 9 FR | Khánh | 0:40 | 15 FR có 82 AC, FR14 nằm ngoài phạm vi. Mỗi AC truy vết tới một bước trong UC |
| 10 NFR | Khánh | 0:45 | Nêu ba con số: p95 ≤ 2 giây, hạn 120 giây, macro-F1 ≥ 0,75. Nối sang slide sau: "Từ các yêu cầu này, nhóm cân nhắc ba phương án kiến trúc" |
| 11 Phương án kiến trúc | Khánh | 0:50 | So sánh ba phương án. Lý do chọn: quyền và dấu xóa nằm trong cùng giao dịch, ít thành phần phải vận hành. Nêu điều kiện xem lại. Chuyển lời: "Bạn Nam sẽ trình bày chi tiết kiến trúc này" |
| 12 Kiến trúc | Nam | 0:45 | Đi qua bốn bước, nhấn vào trả `202` và `SKIP LOCKED` |
| 13 Quyết định suy luận | Nam | 1:00 | Bốn cặp phương án A/B. Nói đánh đổi at-least-once |
| 14 Rubric | Nam | 0:55 | Năm bước trong luồng xử lý. Backend tự tính mức hỗ trợ. Kể ví dụ SWE-TST-02 cho ra `partial` |
| 15 Chọn model | Nam | 0:50 | Thử sáu model. Loại Flash-Lite vì có ca đạt oan. Dự phòng đặt ở nhà cung cấp khác |
| 16–17 ERD | Nam | 0:55 | Thực thể yếu dùng để lưu phiên bản. Đề xuất của model lưu tách khỏi quyết định của người dùng |
| 18 Công nghệ | Nam | 0:35 | Chọn SPA và shadcn/ui, sinh client từ OpenAPI. Chuyển từ Render sang Oracle vì Render ngủ khi không có truy cập |
| 19 Kết quả | Nam | 1:00 | Hệ thống đang chạy thật. Nêu số test và số ticket. Có thể mở demo nếu còn thời gian |
| 20 Kế hoạch | Nam | 0:50 | Năm mốc, có người phụ trách và kết quả mong đợi cho từng mốc |
| 21 Kết luận | Nam | 0:40 | Ba đóng góp, ba hạn chế. Đọc thông điệp chính |
| 22 Cảm ơn | Nam | 0:10 | Mời hội đồng đặt câu hỏi |

Tổng thời gian khoảng 14:50.

**Khi trả lời câu hỏi** thì chia theo phần mình làm: câu về frontend, UI, Figma do Khánh trả lời; câu về backend, DB, worker, model do Nam trả lời.

## Câu hỏi hội đồng có thể đặt

- **Sao không dùng microservices?** Hệ thống phải kiểm tra quyền, phiên bản và dấu xóa trong cùng một giao dịch. Nhóm có hai người. Đã ghi sẵn điều kiện để tách dịch vụ sau này (slide 11).
- **Số liệu chọn model có tin được không?** Các ca thử là dữ liệu tổng hợp, mỗi ca mới chạy một lần, nhãn chưa có người rà soát độc lập. Việc đánh giá trên tập held-out nằm trong kế hoạch tuần 4–7 (ticket BE-41).
- **AI chấm sai thì sao?** Người dùng phản biện được nhận định (UC03-A03), nhận định gốc vẫn được giữ. Mọi kết luận đều có trích dẫn đoạn căn cứ. Hệ thống không cấp chứng nhận năng lực.
- **Prompt injection?** Nội dung minh chứng được coi là dữ liệu, không phải chỉ thị. Model đã vượt qua 9/9 ca chèn lệnh. Backend loại mọi mã đoạn không có thật.
- **ERD dùng ký hiệu gì?** Ký hiệu Chen (Chen, 1976): thực thể yếu và quan hệ định danh vẽ viền kép, tham gia toàn phần vẽ đường kép.
