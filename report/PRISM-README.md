# RP08 — Gói nguồn để zip và compile

Zip **nội dung thư mục `exports/prism-report/`**, gồm `main.tex` và `images/`, rồi upload lên platform. Đặt `main.tex` làm root document. Giữ nguyên đường dẫn tương đối. Có 68 ảnh PNG được main.tex tham chiếu, gồm hình RP07, RP08 và ba ERD RP10 trong `images/rp10/`.

Thư mục này không cần Node, node_modules, nguồn DOT/JSON, TeX local hoặc report PDF. Nó là bản copy để upload; nguồn chỉnh sửa chuẩn vẫn ở `report/main.tex`, `report/images/` và `report/diagrams/rp08/`.

RP08 dùng cách review sau compile theo D30: kiểm tra format, cấu trúc, chữ, tính rõ ràng và mức độ doable. Đọc từng AD từ trên xuống; khi qua phần tiếp theo, nối đúng mã Cxx trong cùng AD. Sau đó xem sequence, state và domain. Không có thêm bước bắt duyệt từng diagram trước. Các RP sau trở lại pair review bình thường.

Assistant chưa compile hoặc kiểm tra PDF; không ghi nhận approval hoặc runtime/model validation. Bộ ảnh liên tục và SVG để xem toàn cảnh nằm trong workspace `report/images/rp08/`; gói upload chỉ chứa ảnh báo cáo thực sự dùng.
