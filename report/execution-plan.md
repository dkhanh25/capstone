---
type: "Report Execution Plan"
title: "Kế hoạch hoàn thiện báo cáo từ yêu cầu đến thiết kế"
description: "Lộ trình theo từng phần, đầu ra, quyết định và điều kiện chốt để viết một báo cáo hoàn chỉnh."
tags: ["report", "planning"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "U20261206", "resource": "/docs/decisions/d14.md", "title": "User direction: complete report, incremental execution"}, {"id": "EXAMPLE01", "resource": "/report/sources/examples/reference-report-guide.md", "title": "Structural analysis of the user-supplied sample"}]
---

# Kế hoạch hoàn thiện báo cáo từ yêu cầu đến thiết kế

**Đích đến là một báo cáo cho sản phẩm hoàn chỉnh đã thống nhất.** Một lần thử inference hoặc ba nhóm rubric không đại diện toàn bộ phạm vi báo cáo. Sprint chỉ chia việc hiện thực/kiểm thử/triển khai; tên chương, bài toán và yêu cầu không bị thu nhỏ theo sprint.

Tài liệu này là execution plan để cùng hoàn thiện từng mục, **không phải nguồn học thuật để trích trong báo cáo**. Nguồn LaTeX duy nhất là [main.tex](main.tex), giữ khả năng copy nguyên tệp lên Prism. [Bản đối chiếu mẫu](sources/examples/reference-report-guide.md) lưu chương, trang và giới hạn áp dụng.

## 1. Nguyên tắc thực hiện

1. Viết từ trên xuống: bài toán → nhu cầu/nghiệp vụ → yêu cầu → ca sử dụng/mô hình → thiết kế → quyết định công nghệ → giao thức kiểm chứng. Chưa thực hiện implementation trong đợt này.
2. Đầy đủ theo **nghiệp vụ được chọn**, không tự đưa mọi feature từng brainstorm thành bắt buộc. Tất cả record cũ phải được xem xét, nhưng chỉ người dùng/nhóm mới chốt scope cuối ở RP00–RP04.
3. Mỗi mục phải trả lời một câu hỏi thiết kế cụ thể. Tránh chương lý thuyết liệt kê pattern, framework hoặc trường hợp hiếm mà không phục vụ một yêu cầu.
4. Phân biệt phát hiện thật, giả thuyết, đề xuất và kết quả đo. Không dùng “đã xác nhận”, “đã khảo sát”, “đạt độ chính xác” nếu chưa có bằng chứng.
5. Tài liệu nguồn và lịch sử quyết định nội bộ vẫn được giữ để làm việc. **Báo cáo không dùng kickoff, code cá nhân, baseline hay execution plan làm bằng chứng học thuật.**
6. Chốt nội dung từng mục bằng một đầu ra cụ thể và câu hỏi đã giải quyết; đổi sau đó ghi lý do/ảnh hưởng thay vì ngại sửa. Không cần thêm nhãn “report 1.0/1.1”.

## 2. Cấu trúc đích và mức độ hoàn thiện hiện tại

Mạch 1–5 và kết luận bám theo báo cáo mẫu; kiểm thử và triển khai được tách riêng để rõ bằng chứng. Đây là cấu trúc làm việc, cần đối chiếu hướng dẫn học phần trước khi nộp.

| Phần báo cáo | Nội dung phải cover | Trạng thái sau lượt chuẩn bị này |
| --- | --- | --- |
| Phần đầu | Bìa, phân công thật, tóm tắt, mục lục; danh mục hình/bảng/viết tắt khi có | Giữ bìa người dùng đã sửa; thông tin học kỳ/học phần cần đối chiếu; abstract hoàn thiện cuối |
| 1. Giới thiệu | Bối cảnh, cách làm/giải pháp hiện có, vấn đề, mục tiêu/đóng góp dự kiến, phạm vi và bố cục | Sắp xếp lại nội dung hiện có; phát biểu vấn đề/phạm vi đầy đủ cần chốt ở RP00–RP02 |
| 2. Phân tích hệ thống | Stakeholder, actor/quyền, nghiệp vụ/thuật ngữ, FR/NFR, UC, activity/sequence và mô hình miền | Có các mảnh thiết kế trước; cần hợp nhất thành đặc tả toàn sản phẩm, không chỉ luồng demo |
| 3. Thiết kế hệ thống | Kiến trúc, dữ liệu, luồng inference, quy tắc đánh giá/gợi ý, hợp đồng API, UI và xử lý lỗi nhất quán | Có phương án inference; lựa chọn kiến trúc/schema/UI vẫn là việc cần làm |
| 4. Lựa chọn công nghệ và quyết định | Driver từ FR/NFR, ứng viên phù hợp, nguồn/đánh đổi, lý do chọn và ảnh hưởng | Tạo cấu trúc; chưa lựa chọn provider/framework chỉ để lấp nội dung |
| 5. Hiện thực hệ thống | Theo module/nghiệp vụ, liên hệ thiết kế và sprint; cách tích hợp, minh họa | Để giai đoạn sau; không viết kế hoạch ở thì đã hoàn thành |
| 6. Kiểm thử và đánh giá | Test strategy/cases, tập dữ liệu và giao thức AI, usability, hiệu năng/chi phí, kết quả và giới hạn | Viết thiết kế kiểm chứng ở RP14; kết quả chỉ thêm khi thực sự đo |
| 7. Triển khai và vận hành | Môi trường, cấu hình, bản dựng, cách chạy, giám sát/lỗi, bảo vệ dữ liệu và hướng dẫn tái hiện | Thiết kế dự kiến ở RP15; thao tác/thông số thực tế bổ sung sau |
| 8. Kết luận | Đối chiếu mục tiêu với kết quả, đóng góp, hạn chế, hướng phát triển | Không kết luận trước khi có kết quả |
| References/phụ lục | Nguồn ngoài thực sự dùng; vật liệu chi tiết cần cho kiểm chứng | Bỏ bibliography nội bộ ngay; không nhập references của mẫu |

## 3. Milestone chuẩn bị yêu cầu và thiết kế

Mỗi RP là một đơn vị refinement có thể làm trong một hoặc vài lượt trao đổi. Đây không phải lịch đã cam kết hoặc một chuỗi triển khai phần mềm. [RP00 đã duyệt](research/rp00-product-charter.md) theo D16; [RP01 đã được duyệt](research/rp01-context-problem.md) theo [D17](../docs/decisions/d17.md). [RP02/hướng B đã duyệt](research/rp02-related-solutions-feasibility.md) theo [D18](../docs/decisions/d18.md). [RP03 đã được duyệt](research/rp03-actors-domain-rules.md) theo [D19](../docs/decisions/d19.md); [RP04 đã duyệt](research/rp04-functional-requirements.md) theo [D21](../docs/decisions/d21.md); RP05 đã duyệt ngữ nghĩa theo [D23](../docs/decisions/d23.md); RP06 baseline đã duyệt theo D25; RP07 đã duyệt theo D27; RP08 có 35 hình sẵn sàng review qua bản compile theo D30 theo D28, RP09 đã duyệt theo [D32](../docs/decisions/d32.md), RP10 đã duyệt theo [D33](../docs/decisions/d33.md), RP11 đã duyệt theo [D34](../docs/decisions/d34.md). RP12 là bước tiếp theo.

### RP00 — Chốt đề bài và toàn cảnh sản phẩm

- **Mục cần viết:** bản tóm tắt sản phẩm một trang và các mục 1.3–1.5.
- **Đầu vào:** định hướng phát triển kỹ năng SWE cho sinh viên và người đi làm; mục tiêu theo vai trò hoặc kỹ năng, bối cảnh/kinh nghiệm/phản hồi cá nhân; không huấn luyện hoặc tự phát hành mô hình.
- **Việc làm:** mô tả ai gặp khó, lúc nào, họ đang ra quyết định gì; kiểm tra bằng tình huống thực hiện–nhận phản hồi và tiếp tục khi bối cảnh thay đổi; đầu ra có ích, kế hoạch khả thi và tiếp tục sau gián đoạn; ranh giới sản phẩm hoàn chỉnh.
- **Cần quyết định:** kết quả chủ đạo là hồ sơ/nhận định, hành động phát triển hay cả chu trình; mức thay đổi mục tiêu; ai duy trì bộ tiêu chí; input có thể cung cấp trên thực tế.
- **Điều kiện chốt:** đọc một trang hiểu vấn đề, người dùng, giá trị và giới hạn; không có “chỉ BE01/BE02/BE07” như một giới hạn báo cáo do trợ lý tự áp đặt. Tên đăng ký/học phần/mốc học kỳ là thông tin hành chính cần xác nhận riêng.

### RP01 — Viết bối cảnh và phát biểu vấn đề

- **Mục:** 1.1 và 1.3. **Phụ thuộc:** RP00.
- **Việc làm:** tách khó khăn dự kiến của người phát triển kỹ năng SWE khỏi tuyên bố đã quan sát; xác định phần nào cần nghiên cứu ngoài và phần nào cần phỏng vấn thực tế.
- **Đầu ra:** hai đến bốn đoạn đi từ bối cảnh đến vấn đề; bảng làm việc claim → loại bằng chứng → nguồn/tình trạng.
- **Điều kiện chốt:** mỗi factual claim có nguồn trực tiếp hoặc được viết đúng là giả thuyết. Không bịa mức phổ biến, tỷ lệ sinh viên hoặc hiệu quả của AI.

### RP02 — Đối chiếu giải pháp liên quan và mục tiêu

- **Mục:** 1.2, 1.4 và phần liên quan ở 3.3. **Phụ thuộc:** RP00–RP01.
- **Việc làm:** chọn hai đến bốn giải pháp/framework thực sự liên quan; dùng cùng tình huống/hồ sơ mẫu để so cách tổ chức mục tiêu, minh chứng, giải thích, hành động và review.
- **Đầu ra:** bảng so sánh có tiêu chí/nguồn/ngày kiểm tra; giới hạn tài liệu so với chạy thử; hành vi đầu vào/đầu ra cụ thể; inventory bao phủ FR; độ phức tạp định tính, giới hạn khả thi và mục tiêu có cách kiểm chứng. Không suy ra số tuần/ngân sách khi chưa biết năng lực thực tế và chất lượng dữ liệu/model.
- **Điều kiện chốt:** không nói công cụ khác “không có AI/cá nhân hóa” nếu chưa kiểm tra; không khẳng định độc nhất hoặc ưu việt từ một roadmap/blog. Mục tiêu sản phẩm không được viết thành danh sách công nghệ.

### RP03 — Stakeholder, actor và quy tắc miền

- **Mục:** Các bên liên quan, Tác nhân và quyền, Thuật ngữ và Quy tắc nghiệp vụ ở Chương 2. **Phụ thuộc:** RP00.
- **Việc làm:** phân biệt stakeholder với người có tài khoản; ai được xem/sửa dữ liệu nào; định nghĩa goal, role, competency, evidence, mapping, assessment, gap, action và review.
- **Đầu ra:** ma trận actor–quyền; glossary; quy tắc nghiệp vụ và vòng đời dữ liệu cần thiết.
- **Cần quyết định:** operator catalog có cần UI/tài khoản riêng không; quyền tự sửa nhận định; thay mục tiêu/nguồn/xóa minh chứng ảnh hưởng gì; “có căn cứ” và “đạt mức” khác nhau thế nào.
- **Điều kiện chốt:** không để AI thành actor được tự cấp quyền; không mặc định giảng viên/mentor/admin được xem mọi hồ sơ. Thiếu minh chứng không là thiếu năng lực.

### RP04 — Hoàn chỉnh FR theo toàn bộ nghiệp vụ được chọn

- **Mục:** Yêu cầu chức năng ở Chương 2. **Phụ thuộc:** RP00, RP03.
- **Việc làm:** xem toàn bộ FR01–FR16; giữ/sửa/gộp/không chọn có lý do. Tách tính năng cuối cùng khỏi lát cắt thực hiện đầu tiên. Không phục hồi tất cả tính năng chỉ vì chúng từng có trong tài liệu.
- **Đầu ra:** bảng FR có mã ổn định, actor, trigger/input, kết quả, điều kiện nghiệm thu, nguồn nhu cầu và UC liên quan.
- **Nhóm cần duyệt:** tài khoản/quyền; mục tiêu/catalog; minh chứng; mapping/nhận định/gap; kế hoạch/hành động; progress/review; vận hành dữ liệu. Feedback, tự đánh giá, custom criteria, reminders và imports phải được quyết định rõ chứ không tự mở rộng hoặc tự bỏ.
- **Điều kiện chốt:** đủ happy path, dữ liệu thiếu và lỗi nghiệp vụ quan trọng; không trộn framework/provider, quota tùy ý hoặc thuật toán triển khai vào FR. Đầu ra của milestone này là **một product scope thống nhất**, chưa phải phần mềm đã xây.

### RP05 — Rubric, nguồn dữ liệu và ý nghĩa kết quả

- **Mục:** Thuật ngữ/quy tắc ở Chương 2 và thiết kế nhận định ở 3.3; dữ liệu tương ứng ở 3.2. **Phụ thuộc:** RP03–RP04.
- **Việc làm:** chọn nguồn vai trò/năng lực; xác định tập tiêu chí toàn sản phẩm, mức đích, loại minh chứng và ví dụ đủ/thiếu/mâu thuẫn. Nguồn kỹ thuật không tự công nhận nhãn level của nhóm.
- **Đầu ra:** mẫu một competency hoàn chỉnh, bảng provenance, quy tắc đánh giá và vài ví dụ hiệu chỉnh; sau khi chốt cách làm mới mở rộng catalog.
- **Cần quyết định:** tiêu chí bắt buộc/tùy chọn; nhãn do nguồn hay nhóm tổng hợp; xử lý tự khai, đồ án nhóm, sửa mapping và diễn giải lại; phương án rà soát và quyền tái sử dụng nguồn.
- **Điều kiện chốt:** đọc ví dụ biết vì sao có kết luận, điều gì chưa biết và dữ liệu nào có thể thay đổi kết luận. Không cần giả định một điểm tuyển dụng phổ quát.

### RP06 — NFR có điều kiện đo và lý do

- **Mục:** Yêu cầu phi chức năng ở Chương 2. **Phụ thuộc:** RP04–RP05.
- **Việc làm:** duyệt NFR01–NFR09 về bảo mật, truy vết, độ đúng/giới hạn AI, độ mới, khả dụng, độ trễ/chi phí, độ tin cậy và bảo trì.
- **Đầu ra:** quality scenario: nguồn kích thích, tình huống, phản hồi và cách đo; nêu điều kiện tải/dataset và cách xác định ngưỡng.
- **Điều kiện chốt:** có thể kiểm chứng, nhưng không dùng 30 USD/tháng, 90 giây, số người hoặc precision bất kỳ như sự thật được nghiên cứu chứng minh. Nếu là target do nhóm đặt, ghi rõ rationale và tính khả thi cần thử. Không sao chép SLA của mẫu.

### RP07 — Sơ đồ và mô tả use case

- **Mục:** các mục Sơ đồ ca sử dụng và Mô tả chi tiết ca sử dụng của Chương 2. **Phụ thuộc:** RP03–RP06.
- **Đầu ra:** sơ đồ tổng quan, tách nhóm khi cần; mỗi UC quan trọng có actor, mục tiêu, trigger, tiền/hậu điều kiện, luồng chính, thay thế, exception và FR liên quan.
- **Ưu tiên:** nhập/sửa minh chứng; phân tích/rà soát; giải thích gap; tạo/điều chỉnh hành động; bổ sung kết quả/đánh giá lại; duy trì catalog nếu đã chọn. Luồng tài khoản mô tả vừa đủ, không cần lặp hàng trang cho mọi CRUD.
- **Điều kiện chốt:** không có feature vô chủ hoặc UC ngoài scope không giải thích; không nhầm include/extend với thứ tự màn hình; lỗi AI và không đủ bằng chứng là hai kết quả khác nhau.

### RP08 — Activity, sequence, state và mô hình miền

- **Mục:** các mục Sơ đồ hoạt động, Sơ đồ trình tự và Mô hình miền của Chương 2. **Phụ thuộc:** RP07.
- **Đầu ra đã chuẩn bị, chờ review:** 11 activity, 11 system sequence, 9 state, 4 domain view; 35 mô hình logic, gồm 37 panel activity và 24 hình sequence/state/domain, kèm nguồn SVG chỉnh sửa, main.tex đã cập nhật. [Review bản compile](research/rp08-diagram-review.md), [coverage](research/rp08-coverage.md), [D29](../docs/decisions/d29.md) tách các lựa chọn mới Q1–Q4.
- **Điều kiện chốt:** tên và trạng thái nhất quán giữa sơ đồ/bảng UC; không gắn framework/database vào mô hình phân tích. SD01–SD11 là bản phân tích. Theo [D31](../docs/decisions/d31.md#reminder-and-re-entry), mở lại Sequence khi kiến trúc, UI, API, lưu trữ và dependency liên quan đủ rõ cho từng luồng.

**Mốc A — Yêu cầu đủ để thiết kế:** RP00–RP08 đã chốt nội dung, nguồn và câu hỏi quan trọng. Không cần chờ implementation; cũng không coi việc có bảng/sơ đồ là bằng chứng nghiên cứu đã hoàn thành.

### RP09 — Kiến trúc theo driver và phương án thay thế

- **Mục:** 3.1. **Đã duyệt:** [RP09](research/rp09-architecture.md) theo [D32](../docs/decisions/d32.md). [D31](../docs/decisions/d31.md) cho phép bắt đầu từ baseline hiện tại và đưa Sequence thành phần về sau.
- **Đầu ra:** context/container/component hoặc các view tương đương; trách nhiệm, trust boundary, luồng dữ liệu và các quyết định quan trọng.
- **Cần quyết định:** modular application hay service riêng; request đồng bộ hay job; nơi kiểm tra/quản lý trạng thái và AI adapter; điều gì thực sự cần cache/queue/worker.
- **Điều kiện chốt:** so sánh một số phương án có lý do, truy được tới FR/NFR. Không chọn queue/sidecar/Feature Store để giống môn MLOps hay mẫu. Mỗi view giải thích một vấn đề; không cần mọi loại sơ đồ chỉ để đủ số lượng.

### RP10 — Thiết kế dữ liệu và API

- **Mục:** 3.2 và 3.4. **Đã duyệt:** [RP10](research/rp10-data-api.md) theo [D33](../docs/decisions/d33.md). **Đầu vào:** hợp đồng miền RP08 và baseline RP09 đã duyệt.
- **Đầu ra:** entity/attribute/relationship, logical schema, key/constraint/index theo truy vấn; hợp đồng request/response/error/quyền và liên hệ UC.
- **Cần quyết định:** lưu revision và snapshot, user correction, trạng thái job, catalog version; dữ liệu suy ra khác nguồn gốc và kết quả thế nào; xóa/làm mới/so sánh lịch sử.
- **Điều kiện chốt:** trình bày được toàn bộ hành trình dữ liệu từ nhập đến nhận định mới; không mâu thuẫn quyền sở hữu và tính mới. Không dùng database cụ thể trước khi có rationale.

### RP11 — Thiết kế AI/inference và hoạt động cá nhân hóa

- **Mục:** 3.3. **Đã duyệt:** [RP11](research/rp11-inference.md) theo [D34](../docs/decisions/d34.md). **Đầu vào:** RP05, RP09 và RP10 đã duyệt.
- **Đầu ra:** input/output contract; chuẩn bị ngữ cảnh; chọn tiêu chí/retrieval nếu cần; prompt/schema/configuration; validation và giới hạn suy luận; cách từ gap sinh hành động và review.
- **Cần quyết định:** span coordinate, source attribution, nhãn bất định, refusal/lỗi, retry/cancellation, output cũ, log; dữ liệu nào nên tính trước/tái sử dụng và cách invalidation.
- **Điều kiện chốt:** một ví dụ chạy tay đầu-cuối và một ví dụ lỗi/thiếu dữ liệu đi được qua mọi bước. Structured output không tự chứng minh đúng ngữ nghĩa. Tái sử dụng input chỉ được gọi là Feature Store nếu thực sự có hợp đồng đặc trưng phù hợp; không xây model/registry để tăng scope.

### RP12 — UI/UX và trạng thái tương tác

- **Mục:** 3.5. **Bản pair review:** [RP12](research/rp12-ui-ux.md). **Phụ thuộc:** RP07, RP10–RP11.
- **Đầu ra:** user flow, danh sách màn hình/wireframe, dữ liệu và thao tác, trạng thái empty/loading/error/stale và cách hiển thị căn cứ.
- **Điều kiện chốt:** người dùng hiểu mình đang xem gợi ý hay kết quả đã rà soát; sửa/từ chối/đổi bước tiếp theo thực hiện được; UI không khẳng định đạt nghề nghiệp vượt dữ liệu. Không cần màn admin hay dashboard nhiều số khi chưa có nhu cầu.

### RP13 — Chốt công nghệ và các quyết định có căn cứ

**Trạng thái:** Đã chốt stack, còn chờ lựa chọn model sau RP14. Xem [bàn giao](research/rp13-rp16-handoff.md#rp13--stack-đã-chốt).

- **Mục:** Chương 4; giải thích quyết định tại mục thiết kế tương ứng. **Phụ thuộc:** RP09–RP12.
- **Đầu ra cho mỗi quyết định:** vấn đề/driver → hai hoặc ba ứng viên liên quan → tiêu chí và nguồn → trade-off → lựa chọn và lý do → ảnh hưởng/điều kiện xem lại.
- **Phạm vi:** frontend/backend, dữ liệu, provider/model/API, tác vụ nền, dữ liệu phục vụ inference, hosting/observability khi thực sự cần.
- **Điều kiện chốt:** tính năng công cụ được dẫn tài liệu chính thức đúng phiên bản; hiệu năng/chi phí dùng điều kiện đo hoặc tài liệu giá tại thời điểm chọn. Trọng số do nhóm đặt được nói rõ. Không chép catalogue pattern hay “X tốt hơn Y” nếu không có căn cứ.

### RP14 — Thiết kế kiểm thử và đánh giá trước khi hiện thực

**Trạng thái:** Đã chốt kế hoạch, chưa chạy. Ma trận chi tiết từng ca chưa được chuyển từ Dot. Xem [bàn giao](research/rp13-rp16-handoff.md#rp14--kế-hoạch-kiểm-thử-đã-chốt).

- **Mục:** 6.1–6.5. **Phụ thuộc:** RP04–RP13.
- **Đầu ra:** test matrix FR/NFR → test case/expected outcome; unit/integration/E2E; negative/failure cases; dataset protocol, cách gán nhãn và metric; usability và performance protocol.
- **So sánh kỹ thuật dự kiến:** ngữ cảnh toàn bộ với shortlist; tính lại với tái sử dụng input, cùng phiên bản/model/điều kiện để tách tác động. Các so sánh này cần được quyết định sau khi thiết kế phù hợp, không được viết như kết quả đã có.
- **Điều kiện chốt:** phân biệt tuning/evaluation; quy định mẫu số, trường hợp không có kết quả, bất đồng reviewer, kiểm tra trích dẫn và chất lượng ngữ nghĩa. Rõ giới hạn giữa usefulness, thay đổi artifact và tiến bộ thật. Phần kết quả ở 6.6 để trống đến khi chạy thật.

### RP15 — Thiết kế triển khai và chia công việc thực hiện

**Trạng thái:** Đã chốt thiết kế, chưa triển khai. Xem [bàn giao](research/rp13-rp16-handoff.md#rp15--thiết-kế-triển-khai-đã-chốt).

- **Mục:** Chương 7 ở dạng thiết kế; kế hoạch thực hiện phục vụ Chương 5. **Phụ thuộc:** RP13–RP14.
- **Đầu ra:** môi trường dự kiến, cấu hình/bí mật, lưu trữ, health/logging, lỗi/provider downtime, quy trình build/deploy/tái hiện; sơ đồ dependency cho các lát cắt thực hiện.
- **Điều kiện chốt:** triển khai phục vụ scope và khả năng nhóm; không nhập SLA production hoặc hạ tầng thừa. Không ghi lệnh, endpoint hay ảnh deploy chưa tồn tại như đã kiểm chứng.

### RP16 — Rà soát tính hoàn chỉnh và học thuật

**Trạng thái:** Đã đồng bộ bản nguồn theo bàn giao. Rà độ bao phủ RP12, xuất hình từ Eterate và bổ sung bằng chứng sau hiện thực. Xem [bàn giao](research/rp13-rp16-handoff.md#rp16--bản-nguồn-và-phần-còn-thiếu).

- **Mục:** toàn báo cáo, abstract, kết luận và references.
- **Việc làm:** đối chiếu mục tiêu → FR/NFR → UC → design/decision → test protocol; kiểm tra claim/citation, thuật ngữ, sơ đồ, đánh số, caption, lỗi LaTeX và độ trùng nội dung.
- **Điều kiện chốt ở giai đoạn thiết kế:** không có yêu cầu quan trọng thiếu thiết kế/cách kiểm chứng; không còn prototype 1.1 là phạm vi báo cáo; không dẫn nội bộ như học thuật; các mục implementation/results được gắn trạng thái chưa thực hiện thay vì bịa nội dung.
- **Điều kiện nộp sau này:** thay các chỗ chờ bằng kết quả thật; người dùng compile và xem PDF trên Prism; đối chiếu mẫu chính thức/hướng dẫn giảng viên. Chưa đạt điều này chỉ vì đã hoàn thiện dàn ý.

**Mốc B — Hồ sơ thiết kế sẵn sàng hiện thực:** Mốc A và RP09–RP15 đã có đầu ra nhất quán; RP16 rà soát bản thiết kế. Đây là đích của đợt làm việc trước implementation.

## 4. Nguyên tắc reference và quyết định

| Loại nội dung | Viết thế nào | Nguồn phù hợp |
| --- | --- | --- |
| Kiến thức/định nghĩa, quan sát từ nghiên cứu ngoài | Claim cụ thể, nguồn đặt sát claim, không suy rộng quá phạm vi | Bài nghiên cứu gốc, tiêu chuẩn, sách chuyên môn, tài liệu chính thức |
| Đặc tính/giá/giới hạn của công cụ | Đúng sản phẩm/phiên bản, ngày kiểm tra; kết luận có điều kiện | Documentation, specification, pricing gốc; benchmark có workload rõ |
| Chủ đề và gợi ý rubric từ community | Giữ tác giả/ngày/bối cảnh; đối chiếu với nguồn gốc; nhãn do nhóm tổng hợp phải nói rõ | Community/blog có trách nhiệm tác giả; tài liệu/course gốc kiểm tra hành vi |
| Nhu cầu hoặc quyết định của nhóm | Mô tả là nhu cầu/giả thuyết/lựa chọn; nêu lý do và ảnh hưởng | Không cần trích chính kickoff, chat hay baseline làm học thuật |
| Rubric/phương pháp do nhóm đề xuất | Nêu là đóng góp/thiết kế của nhóm; dẫn cơ sở bên ngoài nếu dùng | Dẫn nguồn cơ sở, không dẫn tệp rubric của mình để chứng minh tính đúng |
| Kết quả riêng | Trình bày phương pháp, điều kiện, dataset và bảng/figure kết quả | Dẫn sang phần/bảng trong báo cáo; không thay bằng link code cá nhân |
| Báo cáo mẫu/kế hoạch/ADR nội bộ | Dùng trong quá trình làm và traceability | Không nằm trong bibliography học thuật của báo cáo |

Mỗi mục có lập luận chuyên môn cần ít nhất một đến hai nguồn ngoài liên quan theo yêu cầu người dùng; nguồn phải hỗ trợ claim, không chèn citation hình thức. Mỗi nguồn ngoài được dùng cần một dòng làm việc: **claim cần hỗ trợ; tác giả/tên/URL hoặc DOI; mục/trang/phiên bản; ngày đọc; kết luận nguồn thực sự hỗ trợ; cách nhóm dùng; giới hạn**. Chỉ đưa vào bibliography khi có citation thực sự trong nội dung. Không cite nguồn chưa đọc vì nó xuất hiện trong references của mẫu.

Mỗi quyết định cần: **driver FR/NFR; phương án; căn cứ nguồn; trade-off; lựa chọn/lý do; tác động; điều kiện xem lại**. Không dùng citation để che việc chưa có rationale. Dữ liệu thật và quyết định người dùng có thể giữ ở hồ sơ provenance nội bộ mà không được quảng bá thành nghiên cứu học thuật.

## 5. Tách sprint khỏi phạm vi sản phẩm

Sau khi hồ sơ yêu cầu/thiết kế đủ rõ mới chia các lát cắt như ví dụ dưới đây. Không phải cam kết sáu sprint, deadline, phân công hay scope được tự duyệt:

| Lát cắt ví dụ | Đầu ra tích hợp | Cách dùng trong báo cáo |
| --- | --- | --- |
| Nền tảng dữ liệu/quyền/mục tiêu | Catalog và evidence revision có ownership | Hiện thực một phần thiết kế đã có, không thay toàn bộ bài toán |
| Inference và rà soát | Mapping/assessment có validation, trace, lỗi | Một luồng đầu-cuối dùng một tập tiêu chí đại diện |
| Hành động và review | Kế hoạch/hành động, bổ sung kết quả, so sánh | Hoàn thiện chu trình người dùng đã được chọn |
| Các nghiệp vụ còn lại trong scope | Tích hợp theo ưu tiên/dependency | Không thêm feature chưa chốt chỉ vì còn thời gian |
| Kiểm thử/đánh giá | Chạy giao thức, ghi lỗi và kết quả thật | Điền Chương 6, không sửa mục tiêu để khớp demo |
| Triển khai/hoàn tất | Deployment, hướng dẫn, demo và rà soát | Điền Chương 7, abstract/kết luận cuối |

## 6. Checkpoint hiện tại — RP08 sẵn sàng review qua bản compile theo D30

[D28](../docs/decisions/d28.md) mở lại RP08 ngày 13/12/2026, thay phần tạm dừng của D27. [Worksheet](research/rp08-diagram-review.md) có 35 mục riêng; [coverage](research/rp08-coverage.md) nối 108 bước UC / 82 FR AC và tách nghĩa vụ kiểm chứng 42 NFR AC. [D29](../docs/decisions/d29.md) là proposed, không phải approval của người dùng.

main.tex đã chứa 61 PNG RP08; upload toàn bộ `images/rp08/` cùng bốn PNG `images/use-cases/` và các asset cũ vào Prism. SVG để zoom; không compile LaTeX trong môi trường local. Người dùng review nội dung và kiểm tra dàn trang ở Prism. Chỉ chuyển baseline RP08 sang approved khi có phản hồi tương ứng; D31 đã chuyển trọng tâm sang RP09 và hoãn Sequence thành phần theo mốc phụ thuộc.


RP08 review update (D30): named vertical swimlanes and complete main.tex output are prepared before the user compiles on the platform. No advance per-diagram/Q1–Q4 gate; later RPs retain paired review. [Drawing standard](../docs/governance/activity-diagram-standard.md).
