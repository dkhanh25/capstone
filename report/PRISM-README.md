# Gói nguồn báo cáo cho Prism

Upload `exports/eterate-prism-source.zip` lên Prism và dùng `main.tex` làm root document. Gói chứa nguồn LaTeX và 90 PNG, gồm bốn frame [Eterate](images/eterate/index.md), ba hình hợp đồng API và hình tham chiếu Microsoft. Giữ nguyên đường dẫn tương đối khi thay tài sản.

Thư mục này không cần Node, node_modules, nguồn DOT/JSON, TeX local hoặc report PDF. Nó là bản copy để upload; nguồn chỉnh sửa chuẩn vẫn ở `report/main.tex`, `report/images/` và `report/diagrams/rp08/`.

RP08 dùng cách review sau compile theo D30: kiểm tra format, cấu trúc, chữ, tính rõ ràng và mức độ doable. Đọc từng AD từ trên xuống; khi qua phần tiếp theo, nối đúng mã Cxx trong cùng AD. Sau đó xem sequence, state và domain. Không có thêm bước bắt duyệt từng diagram trước. Các RP sau trở lại pair review bình thường.

Assistant chưa compile hoặc kiểm tra PDF; không ghi nhận approval hoặc runtime/model validation. Bộ ảnh liên tục và SVG để xem toàn cảnh nằm trong workspace `report/images/rp08/`; gói upload chỉ chứa ảnh báo cáo thực sự dùng.
