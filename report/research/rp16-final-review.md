# RP16 — Rà hồ sơ trước khi nộp

Đối chiếu [main.tex](../main.tex), [phiếu chấm và báo cáo mẫu](report-completeness-comparison.md) cùng các hợp đồng đã chốt trong checkout. Đây là rà nguồn và thiết kế. Kết quả kiểm thử và bố cục PDF vẫn theo bằng chứng của bản build và lần compile trên Prism.

| Chương | Kết quả đối chiếu | Câu hỏi giảng viên có thể đặt |
| --- | --- | --- |
| 1 · Tổng quan | Ba vấn đề nghiên cứu nối với quyết định sản phẩm. Bảng giải pháp liên quan dùng nguồn trực tiếp của roadmap.sh, Exercism, Duolingo và công cụ hỗ trợ theo ngữ cảnh. | Giá trị riêng của Eterate nằm ở chuỗi minh chứng có phiên bản → nhận định có căn cứ → kế hoạch do người dùng quyết định. |
| 2 · Yêu cầu và mô hình | 15 FR, 9 NFR, 12 nhóm UC và 124 điều kiện chấp nhận được giữ. Hướng dẫn đọc nối use case, activity, state/domain và sequence. | Chọn một bước UC04 để chỉ được actor, điều kiện chấp nhận, màn hình và thao tác ghi. |
| 3 · Thiết kế | Kiến trúc, ba ERD, chỉ mục dự kiến, sequence thành phần, bốn frame PNG 2× từ Figma và sáu endpoint đã chốt trong ba hình API. | Hình Figma chứng minh thiết kế màn hình. Hai nhánh cần đối chiếu khi tích hợp là hủy bản nháp và phản biện quay về đúng revision. Các route khác vẫn ở độ chi tiết RP10. |
| 4 · Công nghệ | Phân biệt tham chiếu Azure Functions, ví dụ Spring PetClinic và topology của Eterate. React, Vite, shadcn/ui và Spring Boot có tài liệu trực tiếp. | Model chính và dự phòng được chọn sau đánh giá. Tài liệu công cụ xác nhận tính năng, còn lựa chọn của nhóm dựa trên FR/NFR. |
| 5 · Hiện thực | Có phần đầu ra kỹ thuật hiện tại và phạm vi lát cắt đầu tiên. | Chưa có bản build. Khi có, ghi commit, môi trường, tính năng đã chạy và phần mô phỏng. |
| 6 · Kiểm thử | Có kế hoạch kiểm chứng, fixture, ngưỡng RP06 và cách phân loại kết quả. Trình bày Spring Boot và Playwright như công cụ dự kiến. | Chưa có test run, benchmark, đánh giá usability hoặc ma trận chi tiết từ Dot trong checkout. |
| 7 · Triển khai | Có hình đơn sắc cho Render Free, ứng dụng cùng origin, Neon Free, provider, backup và môi trường restore. | Chưa deploy. Nguồn dấu xóa phải tồn tại độc lập với dump được phục hồi và được kiểm tra trong diễn tập. |
| 8 · Kết luận và kế hoạch | Có bốn sprint từ 15/11/2026, lịch quy hoạch, vai trò chính và đầu ra. | Xác nhận lịch và cập nhật kết quả thực tế sau khi chạy lát cắt. |

## Đối chiếu trình bày

- Dùng citation tác giả–năm, xếp tài liệu tham khảo theo tác giả hoặc tổ chức. Giữ DOI và liên kết chính thức. Bản này theo cách trình bày gần APA và duy trì một file LaTeX nguồn.
- Hình Azure Functions trích từ Microsoft Azure Architecture Center, CC BY 4.0. Hình kiến trúc và triển khai Eterate do nhóm trình bày theo cấu hình đã chọn. Hình API được dựng từ fixture đã kiểm tra của nhóm.
- Kiểm tra bản PDF trên Prism sau khi upload ZIP, ưu tiên phần bảng dài, sơ đồ triển khai, cỡ chữ trong ảnh và hyperlink mục lục.
