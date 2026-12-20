# Sơ đồ trình tự mức thành phần

Các mũi tên Web UI → Spring Boot ghi method và path RP10. Mọi path dùng tiền tố `/api/v1`. Xử lý nền nằm trong cùng process với API. Cột PostgreSQL biểu diễn thao tác lưu trữ quan trọng. Chi tiết controller, hàm và SQL thuộc hợp đồng hoặc mã hiện thực.

| Mã | Luồng | Phạm vi | Ảnh |
| --- | --- | --- | --- |
| SD01 | Truy cập và khôi phục tài khoản | UC00 | [PNG](sd01.png) · [SVG](sd01.svg) |
| SD02 | Mục tiêu và tiêu chí cá nhân | UC01, UC11 | [PNG](sd02.png) · [SVG](sd02.svg) |
| SD03 | Minh chứng và nguồn được thuật lại | UC02, UC10 | [PNG](sd03.png) · [SVG](sd03.svg) |
| SD04 | Đối sánh và xác nhận liên kết | UC03 | [PNG](sd04.png) · [SVG](sd04.svg) |
| SD04b | Thực thi job inference dùng chung | UC03, UC05, UC06 | [PNG](sd04b.png) · [SVG](sd04b.svg) |
| SD04c | Theo dõi và hủy job inference | UC03, UC05, UC06 | [PNG](sd04c.png) · [SVG](sd04c.svg) |
| SD05 | Nhận định và chọn ưu tiên | UC03, UC04 | [PNG](sd05.png) · [SVG](sd05.svg) |
| SD06 | Soạn bước, lưu kế hoạch và ghi kết quả | UC05 | [PNG](sd06.png) · [SVG](sd06.svg) |
| SD07 | Quay lại sau gián đoạn | UC06 | [PNG](sd07.png) · [SVG](sd07.svg) |
| SD08 | Rà soát và công bố catalog | UC07 | [PNG](sd08.png) · [SVG](sd08.svg) |
| SD09 | Nhắc rà soát và quay lại mục tiêu | UC08a | [PNG](sd09.png) · [SVG](sd09.svg) |
| SD10 | Xuất dữ liệu và tải có kiểm quyền | UC09 | [PNG](sd10.png) · [SVG](sd10.svg) |
| SD11 | Xác nhận xóa và dọn dữ liệu | UC09 | [PNG](sd11.png) · [SVG](sd11.svg) |
| SD11b | Khôi phục trước khi mở ứng dụng | UC09, NFR07 | [PNG](sd11b.png) · [SVG](sd11b.svg) |

## Ghi chú hiện thực

- SD04b và SD04c là hai tương tác dùng chung. Polling và hủy không chặn worker. Retry tự động giữ run ID và giới hạn của cùng job. Retry do owner sau trạng thái cuối tạo run mới. Lease cũ không ghi được. Phản hồi cũ chỉ lưu lịch sử nếu quyền và trạng thái xóa cho phép.
- SD05 và SD06 dùng [hợp đồng UC04](../../contracts/uc04/README.md): `gapId` chọn đúng R3, `priorityId` giữ căn cứ đến lúc lưu bước. Nhánh phản biện SD05 dùng [hợp đồng UC03-A03](../../contracts/uc03-dispute/README.md). Prototype chờ review.
- SD01 biểu diễn gửi link như một trách nhiệm nền. Cơ chế chuyển việc gửi recovery và provider còn là chi tiết triển khai. SD09 dùng opt-in, preflight, trạng thái submitted/failed/unknown và đối soát khi chưa biết kết quả bàn giao.
- SD10 giữ trách nhiệm lưu export tại PostgreSQL ở mức thiết kế logic. Cách lưu artifact cụ thể kiểm tra khi hiện thực. SD11 chỉ biểu diễn đọc trạng thái qua phiên còn hợp lệ. Receipt sau khi xóa tài khoản vẫn là phương án chưa chốt. SD11b cần nguồn dấu xóa tồn tại độc lập với bản sao đang nạp, bao phủ mọi bản sao có thể phục hồi.
- Các sơ đồ phân tích và chỉ số bước cũ vẫn dùng cho truy vết nghiệp vụ. [Nguồn component sequence](../../diagrams/rp08/component-sequences.txt) · [Hợp đồng RP10](../../research/rp10-data-api.md) · [Bàn giao RP13–RP16](../../research/rp13-rp16-handoff.md).
