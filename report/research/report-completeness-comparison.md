# Đối chiếu dự thảo Eterate với báo cáo mẫu

Đối chiếu bản `report/main.tex` tại HEAD `f63d05c` với [PDF mẫu Reeldemy](../sources/examples/sample-capstone-report.pdf). Bản PDF trong repo có cùng SHA-256 với file gốc người dùng cung cấp. Số trang dưới đây theo số in trong PDF. Đối chiếu mục lục và nội dung các trang tiêu biểu. Bản Eterate được rà từ nguồn LaTeX, nên bố cục PDF thành phẩm chưa đối chiếu.

**Cập nhật sau bàn giao:** Bìa và phần văn bản Ch. 3/4/6/7 đã được đồng bộ theo [RP13–RP16](rp13-rp16-handoff.md). [Sequence thành phần](../images/component-sequences/index.md) đã đưa vào Ch. 3 để review. Bảng dưới ghi nhận baseline trước đồng bộ. Các gap về hình UI trực tiếp từ Eterate, ma trận test chi tiết và bằng chứng chạy thật vẫn còn.

| Mẫu | Eterate tại checkout này | Việc còn thiếu để đạt mức hoàn chỉnh tương đương |
| --- | --- | --- |
| Ch. 1, tr. 15–17: bối cảnh, hệ thống hiện có, vấn đề, mục tiêu, phạm vi | Có đủ các nhóm nội dung trong Ch. 1. | Khi có kết quả, đồng bộ tóm tắt, mục tiêu và phạm vi đã thực hiện. |
| Ch. 2, tr. 18–70: actor, FR/NFR, UC, sequence, activity, class | Có đặc tả UC/AC và bộ activity, state, domain, sequence phân tích. | Sequence thiết kế thành phần còn theo D31. Chốt đường UI–API–job–DB cho các luồng chính và đối chiếu hình với hợp đồng cuối. |
| Ch. 3.1, tr. 71–75: phương án, lựa chọn và hình kiến trúc | Có rationale ba tầng và cách xử lý nền. | Thêm hình context/container hoặc hình tương đương, ranh giới provider, quyền và dữ liệu. |
| Ch. 3.2, tr. 76–90: ERD, thuộc tính từng entity, chỉ mục và quan hệ | Có 3 ERD và giải thích giao dịch trong report. RP10 có bảng chi tiết hơn. | Đưa bảng khóa/thuộc tính/bội số và chỉ mục theo truy vấn quan trọng vào Ch. 3. Chốt các chi tiết phụ thuộc DB đã chọn từ hồ sơ RP13. |
| Ch. 3.3, tr. 91–95: thuật toán và ví dụ đi xuyên đến đầu ra | Có quy tắc inference, điều kiện rubric và ví dụ SWE-TST-02. | Có thể minh họa bằng hình hoặc bảng input → kiểm tra → kết quả → lựa chọn owner, theo đúng phương pháp của Eterate. |
| Ch. 3.4, tr. 96–109: flow summary, sơ đồ luồng và hình màn hình có giải thích | Mục UI trong main.tex còn đoạn định hướng. Figma có nhiều màn độc lập. | Sau audit RP12, thêm sơ đồ điều hướng, bảng UC → frame và hình Eterate theo luồng, có caption nêu thao tác và nhánh quan trọng. |
| Ch. 4, tr. 110–125: so sánh và kết luận lựa chọn | Có khung và tiêu chí. Các mục lựa chọn cụ thể vẫn chủ yếu là placeholder. | Đồng bộ các quyết định RP13 đã chốt ở chat khác khi có hồ sơ nguồn. So sánh theo nhu cầu của Eterate. |
| Ch. 5, tr. 126–141: module, màn hình và API đã hiện thực | Có mục và kế hoạch. RP10 có hợp đồng logic và ví dụ. | Khi có implementation, bổ sung ảnh sản phẩm, module thật, lệnh chạy, OpenAPI và bảng API triển khai. |
| Mục 5.4, tr. 141–143 và Ch. 6, tr. 144: kế hoạch test, kết quả hoặc phạm vi đã làm và phần tiếp theo | Có NFR đo được, fixture hiệu chỉnh và kế hoạch đánh giá từng phần. Ch. 7 triển khai còn khung và kết luận còn trống. | Đồng bộ thiết kế kiểm thử RP14 và kế hoạch triển khai RP15. Chờ implementation cho actual, benchmark, restore drill và kết luận theo mục tiêu. |

**RP13–RP15 đã chốt ở Dot** và bản tóm tắt quyết định đã được đồng bộ vào checkout. Ma trận test từng ca và bản nguồn riêng trong Dot chưa được chuyển. Các mục cần dữ liệu triển khai tiếp tục là kế hoạch cho tới khi có kết quả.

Thứ tự walkthrough còn lại: (1) coverage và khả năng tự tìm đường của RP12, (2) đóng gói Ch. 3 với hình và bảng đã kiểm chứng, (3) bổ sung ma trận chi tiết RP14 và rà theo RP16 liên kết yêu cầu → thiết kế → kiểm thử, (4) cập nhật Ch. 5–8 bằng bằng chứng triển khai, rồi đối chiếu bản PDF compile.

## Rà trước buổi báo cáo, 20/12/2026

Đọc phiếu chấm người dùng cung cấp, hai trang, và đối chiếu với PDF mẫu Reeldemy. Bảng dưới chỉ ra chỗ đặt bằng chứng trong báo cáo, không dự đoán điểm. Phiếu chấm và báo cáo mẫu là tài liệu đối chiếu nội bộ, không đưa vào thư mục tài liệu tham khảo học thuật.

| Câu trong phiếu | Tiêu chí | Eterate sau cập nhật | Cần chốt |
| --- | --- | --- | --- |
| 1 · 10 điểm | Mục tiêu rõ, phù hợp đề tài | Tóm tắt và Chương 1 mô tả mục tiêu, đầu vào, kết quả và giới hạn. | Khi có build, cập nhật câu tóm tắt về phần đã trình diễn. |
| 2 · 10 điểm | Yêu cầu rõ ràng và khả thi | Chương 2 có 15 FR, 9 NFR, 12 nhóm UC và điều kiện chấp nhận. | Chuẩn bị một ví dụ truy từ mục tiêu, qua FR/UC, đến màn hình và đầu ra. Giữ toàn bộ phạm vi đặc tả. |
| 3 · 10 điểm | Ít nhất ba vấn đề và ba nghiên cứu liên quan ở mức A | Chương 1 nối tự điều chỉnh, theo dõi/lập hành động và độ tin cậy của AI với các nghiên cứu đã dẫn. | Khi thuyết trình, nêu từng vấn đề và ảnh hưởng cụ thể lên thiết kế. |
| 4 · 30 điểm | Nhiều phương án, biện luận lựa chọn | Chương 3–4 có hình kiến trúc và bảng trade-off về request/job, PostgreSQL/broker và nguồn ghim/RAG. Có ERD, chỉ mục dự kiến và sequence thành phần. | Đưa ảnh frame Figma chính vào bản in. Chuẩn bị giải thích vì sao giữ job trong PostgreSQL và khi nào cần xem lại. |
| 5 · 10 điểm | Kế hoạch có nội dung, thời gian, nhân sự và đầu ra | Chương 8 thêm mốc báo cáo và tuần tiếp theo, ghi phân công và đầu ra dự kiến. | Hai thành viên xác nhận lịch dự kiến và phần việc. |
| 6 · 10 điểm | Báo cáo mạch lạc, có quá trình và kết quả | Đã thêm tóm tắt, bảng màn hình và phần phạm vi trình diễn. Chương 6 là kế hoạch, có dữ liệu, kỳ vọng và cách ghi kết quả. | Ghi commit/build, các chức năng thực sự chạy, phần giả lập và một vài ảnh/log. Kiểm bố cục Prism, nhất là ảnh và bảng dài. |
| 7 · 20 điểm | Trình bày đầy đủ, rõ ràng, quản lý thời gian | Có thể dùng ví dụ SWE-TST-02 R3 xuyên từ vấn đề tới thiết kế và trình diễn. | Chốt thứ tự nói, thời lượng theo thông báo của hội đồng và chạy thử đúng phần có bằng chứng. |

So với mẫu, Chương 3 đã thêm phần còn thiếu về ranh giới kiến trúc, đường truy vấn và màn hình. Gap chính còn lại là ảnh Figma tại Chương 3 và bằng chứng bản build tại Chương 5. Mẫu có mục Testing Plan. Chương 6 của Eterate giữ kế hoạch cho toàn phạm vi, kể cả khi buổi báo cáo chỉ trình diễn một lát cắt. Kết luận cập nhật theo kết quả thực tế của lát cắt ấy.
