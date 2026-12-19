---
type: "Analysis"
title: "RP09 — Lựa chọn kiến trúc theo đặc tính chất lượng"
description: "So sánh kiểu kiến trúc và kiểm chứng các quyết định về xử lý nền và inference."
tags: ["RP09", "architecture"]
status: "draft"
generated: {"by":"codex/gpt-6","at":"2026-12-17T09:00:00Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id":"D25","resource":"/docs/decisions/d25.md","title":"Approved quality baseline"},{"id":"D31","resource":"/docs/decisions/d31.md","title":"Start RP09 and defer component sequences"},{"id":"ADD","resource":"https://doi.org/10.1184/R1/6572066.v1","title":"SEI Attribute-Driven Design"},{"id":"LAYERS","resource":"https://learn.microsoft.com/en-us/dotnet/architecture/modern-web-apps-azure/common-web-application-architectures","title":"Common web application architectures"},{"id":"WQW","resource":"https://learn.microsoft.com/en-us/azure/architecture/guide/architecture-styles/web-queue-worker","title":"Web-Queue-Worker architecture style"},{"id":"MS","resource":"https://learn.microsoft.com/azure/architecture/guide/architecture-styles/microservices","title":"Microservices architecture style"}]
---

# RP09 — Lựa chọn kiến trúc theo đặc tính chất lượng

**Baseline kiến trúc đã duyệt theo [D32](../../docs/decisions/d32.md).** Các bảng dưới đây lưu lý do lựa chọn, điều kiện mở lại và phép kiểm chứng cần thực hiện.

## 1. Rút đặc tính kiến trúc từ NFR

Dùng một vòng thiết kế theo Attribute-Driven Design (ADD): đọc yêu cầu và ràng buộc, chọn các đặc tính chi phối cấu trúc hệ thống, so sánh các kiểu kiến trúc, rồi phân rã trách nhiệm và kiểm tra bằng kịch bản. Bảng đánh đổi dùng cách phân tích theo thuộc tính chất lượng của SEI. [SEI ADD 2.0](https://doi.org/10.1184/R1/6572066.v1), [SEI Quality Attribute Models and Analysis](https://www.sei.cmu.edu/library/steps-in-an-architecture-tradeoff-analysis-method-quality-attribute-models-and-analysis/).

| Đặc tính | Kích thích và phản hồi cần đạt | Chỉ số hoặc cách quan sát |
| --- | --- | --- |
| Hiệu năng tương tác và khả năng đáp ứng (NFR03/05/06) | Owner gửi phân tích trên W2 trong lúc các thao tác thông thường tiếp tục trên W1. UI trả trạng thái khởi đầu và cho người dùng theo dõi kết quả. | W1 p95 ≤ 2 giây và ≥99% request hợp lệ thành công theo lớp. W2 pending trong 2 giây, trạng thái cuối trong 120 giây từ submit và ≥90% run đã nhận có output hợp lệ dùng được khi provider hoạt động. |
| Cô lập lỗi và khôi phục (NFR03/07) | Provider lỗi, hoặc tiến trình dừng giữa một tác vụ. Luồng thủ công tiếp tục khi riêng model lỗi. Tác vụ đã ack có trạng thái truy được. | W1 khi model outage. Đếm job mất, ghi trùng và kết quả muộn thành current. Restore drill RPO ≤ 24 giờ, RTO ≤ 4 giờ. |
| Riêng tư, nhất quán và truy vết (NFR01/02/04/07) | Hai owner truy cập chéo hoặc một owner sửa/xóa trong lúc xử lý. Kiểm tra quyền và phiên bản trước khi đọc, gửi và công bố. | Không truy cập trái quyền hoặc promote stale. Sau ack xóa, lần truy cập thành công tiếp theo chặn nội dung đã gỡ. Purge active trong 24 giờ, backup tối đa 7 ngày. |
| Khả năng sửa đổi và kiểm thử (NFR08/09) | Thay model, prompt hoặc phiên bản rubric. Backend duy trì chính sách, định danh và quy tắc nguồn. | Bộ case hợp đồng trên model giả lập và tích hợp live. Kiểm tra ID/locator/trích dẫn, sau đó đo ngữ nghĩa trên QE theo NFR09. |
| Khả năng vận hành, tải và chi phí (NFR06/08) | Tải lên gần giới hạn ngân sách hoặc phần việc nền tăng. Team cần định vị sự cố và dựng lại môi trường. | Đo độ trễ chờ, thời lượng xử lý, số tiến trình và dependency phải vận hành, chi phí hosting và inference, mức dùng pool DB, số lần retry và thời gian khôi phục. Các ước lượng vận hành phục vụ so sánh thiết kế. |

Các điều kiện nghiệm thu giữ nguyên tại [baseline RP06](rp06-quality-requirements.md). Kiến trúc phải có cơ chế cho các điều kiện bắt buộc trước khi xét chi phí vận hành và khả năng mở rộng. Dùng cùng workload và cùng giả định provider cho mọi phương án. Các mức trong ma trận dưới đây là phán đoán định tính có lý do, cần đo bằng các kịch bản ở mục 5.

## 2. So sánh các kiểu kiến trúc phổ biến

**Kiến trúc phân lớp** mô tả cách chia logic thành presentation, nghiệp vụ và truy cập dữ liệu. **Ba tầng** mô tả cách bố trí runtime UI, ứng dụng và dữ liệu. **Monolith** nói về ranh giới phát hành của backend. Một backend chia lớp và mô-đun có thể là một đơn vị phát hành trong hệ thống web ba tầng. Web–Queue–Worker mô tả một kiểu bố trí xử lý nền khác, với Web giao việc qua message queue cho worker. Microservices tổ chức nghiệp vụ thành các dịch vụ có thể phát hành độc lập và sở hữu dữ liệu của mình. [Microsoft Common Web Application Architectures](https://learn.microsoft.com/en-us/dotnet/architecture/modern-web-apps-azure/common-web-application-architectures), [Web–Queue–Worker](https://learn.microsoft.com/en-us/azure/architecture/guide/architecture-styles/web-queue-worker), [Microservices](https://learn.microsoft.com/azure/architecture/guide/architecture-styles/microservices).

| Tiêu chí và chiều ưu tiên | A. Web ba tầng, backend monolith chia mô-đun | B. Web–Queue–Worker với broker và worker riêng | C. Microservices theo miền nghiệp vụ |
| --- | --- | --- | --- |
| Ack nhanh, deadline riêng | Khả thi với job lưu bền vững và xử lý nền trong cùng host. Gọi model đồng bộ trong request gây phụ thuộc vào độ trễ provider. | Tách thời gian nhận job khỏi thời gian xử lý. Cần đo thời gian chờ broker và deadline tổng. | Có thể cấp API trạng thái và xử lý nền. Thêm điểm lỗi và thời gian qua biên dịch vụ. |
| Cô lập lỗi và tải | Giới hạn concurrency/pool có thể bảo vệ W1. API và tác vụ nền cùng chịu restart hoặc cạn tài nguyên tiến trình. | Worker có vòng đời và tài nguyên riêng nếu hosting cấp riêng. DB hoặc provider dùng chung vẫn có thể gây nghẽn. | Có thể cô lập theo dịch vụ nếu phụ thuộc và tài nguyên được thiết kế tương ứng. Cần xử lý lỗi từng phần. |
| Nhất quán, truy vết, xóa | Một ranh giới transaction thuận lợi cho revision, trạng thái job và điều kiện ghi kết quả. DB chung cần phân quyền theo tài nguyên. | DB và broker tạo hai điểm ghi nhận việc. Cần cơ chế publish tin cậy và xử lý nhận trùng. | Dữ liệu theo dịch vụ giúp cô lập quyền sở hữu. Currentness, xóa và restore qua nhiều kho cần điều phối. |
| Thay đổi và kiểm thử | Có thể thay adapter qua hợp đồng. Phát hành cùng phiên bản và giữ kỷ luật giữa mô-đun. | Có thể thay cách chạy việc nền. Cần tương thích job payload giữa các phiên bản triển khai. | Có thể phát hành độc lập. Thêm hợp đồng mạng, tương thích phiên bản và kiểm thử tích hợp xuyên dịch vụ. |
| Mở rộng và chi phí | Ít dependency vận hành. Cần tăng cả host hoặc đo để xác định phần nghẽn khi tải hỗn hợp. | Có thể scale web và worker riêng. Thêm broker, worker và monitoring. | Scale theo dịch vụ. Chi phí điều phối, quan sát và triển khai cao hơn với phạm vi hiện tại. |
| Khôi phục sau restart | Job bền vững có thể được nhận lại. Cần cơ chế nhận việc có thời hạn và ghi kết quả an toàn. | Broker hỗ trợ bàn giao lại tùy sản phẩm. Hệ thống vẫn quản lý trạng thái, chặn xử lý trùng và phục hồi DB. | Cần khôi phục từng dịch vụ và kiểm tra trạng thái, quyền và dấu xóa trên toàn luồng. |

A là ứng viên ưu tiên vì đáp ứng được mô hình phân quyền, revision và trạng thái chung với ít biên phân tán. B đáng cân nhắc nếu tác vụ nền cần tài nguyên hoặc lịch triển khai độc lập. C có lợi nếu nhóm thực sự cần quyền sở hữu dữ liệu và phát hành theo miền. Baseline hiện tại chưa cung cấp nhu cầu đó. Kết luận phụ thuộc vào khả năng A vượt các phép kiểm tra W1/W2, restart và lifecycle.

## 3. Chọn cách chạy tác vụ nền trong phương án A

NFR03 và NFR06 yêu cầu tách **thời gian phản hồi** khỏi **thời gian làm việc**. NFR07 và lịch email cũng có việc cần tiến triển sau khi người dùng rời trang. Đây là căn cứ cho xử lý nền bền vững. Việc tách **tiến trình** là quyết định triển khai riêng, dựa trên bằng chứng về tải, lỗi và giới hạn hosting. [Asynchronous Request-Reply](https://learn.microsoft.com/en-gb/azure/architecture/patterns/asynchronous-request-reply), [Azure Well-Architected: Background Jobs](https://learn.microsoft.com/en-us/azure/well-architected/design-guides/background-jobs).

| Cách chạy | Runtime | Lợi ích và giới hạn | Quyết định đề xuất |
| --- | --- | --- | --- |
| Xử lý đồng bộ trong request | API thực hiện toàn bộ công việc trước khi trả kết quả | Đơn giản cho tác vụ ngắn. Nếu gọi model ở đây, thời gian phản hồi phụ thuộc provider. | Giữ xử lý đồng bộ cho CRUD, kiểm tra quyền, nhận hoặc từ chối yêu cầu và đọc trạng thái. Đưa lời gọi model vào công việc nền. |
| Background job cùng tiến trình | API và vòng xử lý nền chạy trong một backend host. Database giữ job và trạng thái. | Một đơn vị phát hành. Cần giới hạn concurrency, pool và thời gian chờ. API và vòng xử lý cùng dừng khi host restart. | Baseline để kiểm chứng. Phụ thuộc vào việc host hỗ trợ tiến trình chạy liên tục hoặc cơ chế đánh thức tác vụ đáng tin cậy. |
| Worker riêng, cùng backend và DB | API và worker là hai tiến trình. Worker nhận job từ DB. Cả hai dùng cùng hợp đồng, schema và phiên bản phát hành tương thích. | Tách vòng đời và có thể đặt giới hạn tài nguyên riêng. DB vẫn dùng chung. | Chọn nếu host không bảo đảm chạy nền, hoặc kết quả cho thấy tải/lỗi nền làm W1 vi phạm dù đã giới hạn concurrency. |
| Worker riêng với broker | API và worker bàn giao qua broker. DB vẫn lưu trạng thái nghiệp vụ và quyền truy cập. | Điều tiết bàn giao/tải độc lập, thêm đồng bộ DB–broker, retry và vận hành. | So sánh lại nếu phép đo chỉ ra tranh chấp trong DB job hoặc nhu cầu bàn giao độc lập có thể đo. |

Tên đầy đủ để dùng khi review: **kiến trúc web ba tầng với backend nguyên khối mô-đun và tác vụ nền lưu bền vững** (*three-tier web architecture with a modular monolith backend and durable background jobs*). Baseline có **một tiến trình backend**. Cách dùng bảng job cho phép ghi trạng thái pending, định danh thao tác, tham chiếu input và reservation trong một transaction nếu RP10 đặt chúng trong cùng DB. RP10 cần xác minh claim nguyên tử, hạn nhận việc, điều kiện ghi kết quả và chi phí quét job. DB engine được quyết định ở mốc công nghệ.

## 4. Thành phần, biên tin cậy và nơi inference chạy

```text
Owner / Catalog operator
         │
       Web UI
         │ HTTPS
         ▼
Backend host
  API ────────────► Application modules ───► Relational DB
  Background job ─► Application modules ───► job + versioned data
  Background job ─► Inference adapter ─────► External model endpoint
  Background job ─► Email adapter ─────────► External email provider
```

| Nơi chạy | Thành phần và trách nhiệm |
| --- | --- |
| Trình duyệt | UI hiển thị mục tiêu, evidence, trạng thái job, kết quả và thao tác owner review. UI truy cập dữ liệu qua API. |
| Backend host, đường request | API xác thực và kiểm tra quyền từng tài nguyên. Mô-đun tài khoản, catalog, minh chứng, nhận định, kế hoạch và rà soát giữ quy tắc nghiệp vụ. API nhận inference, cố định tham chiếu phiên bản, kiểm tra budget và trả mã sau khi commit job. |
| Backend host, đường xử lý nền | Vòng lặp nhận job theo giới hạn từng loại việc. Orchestrator chuẩn bị ngữ cảnh, gọi adapter, kiểm tra output và lưu. Export/purge/email có handler và giới hạn riêng để tránh model chậm chiếm toàn bộ năng lực xử lý. |
| Backend host, adapter inference | Adapter ánh xạ hợp đồng ứng dụng sang request/response của provider, đặt timeout và ghi metadata cần thiết. Backend giữ secret, kiểm tra dữ liệu được phép gửi và chỉ gửi revision/context đủ cho tác vụ. |
| Hạ tầng của provider model | Endpoint nhận request và **chạy mô hình tại provider**. Mô-đun trong capstone điều phối inference và kiểm chứng kết quả. Chọn provider/config sau khi kiểm tra retention, timeout, cost và khả năng đáp ứng hợp đồng. |
| Database quan hệ trong biên ứng dụng | Giữ trạng thái nguồn và phiên bản, quyền theo tài nguyên, job, kết quả, lịch và dấu xóa. API kiểm soát mọi lần đọc trạng thái. |
| Hạ tầng của provider email | Bàn giao email theo consent, lịch và quyền hiện tại. Payload giới hạn ở thông tin giao và đường quay lại. |

Luồng kiểm tra thiết kế: UI gửi yêu cầu → API kiểm tra quyền/budget và commit pending → UI đọc trạng thái theo mã → tác vụ nền nhận job → backend chuẩn bị input và gọi endpoint model → kiểm tra output → cập nhật trạng thái và lưu có điều kiện → UI hiển thị đề xuất. Giao dịch claim kết thúc trước khi gọi mạng. Khi lưu, kiểm tra lại deadline, quyền, revision, dấu xóa và quyền nhận việc hiện hành trong cùng ranh giới ghi. Request tới provider có thể lặp sau lỗi, vì vậy ngân sách tính theo attempt và ghi kết quả cần idempotent. Owner correction đi qua hợp đồng riêng. RP11 đi sâu vào chuẩn bị đầu vào, provenance và đánh giá chất lượng inference. Khả năng tái sử dụng input cần số đo chi phí và kiểm tra invalidation trước khi bổ sung một kho chuyên dụng.

## 5. Bằng chứng cần để xác nhận thiết kế

| Phép kiểm tra | Điều kiện giữ phương án A hoặc mở lại quyết định |
| --- | --- |
| W1 và W2 chạy đồng thời, có model chậm hoặc outage | Đo p95, tỷ lệ thành công, thời gian chờ job và thời gian hoàn tất theo NFR03/06. Nếu đường nền gây tranh chấp host sau khi đã giới hạn tài nguyên, so sánh worker riêng trên cùng workload. |
| Restart giữa pending, giữa lời gọi model và trước commit kết quả | Job đã nhận vẫn theo dõi được. Retry nằm trong deadline và budget. Có tối đa một kết quả nghiệp vụ commit cho một thao tác logic. Kết quả đến muộn không được promote. |
| Owner khác đọc job, owner sửa/xóa khi job chạy, restore backup cũ | Quyền và revision được kiểm tra trước gửi và trước công bố. Dấu xóa được áp lại trước khi mở truy cập. Kiểm tra cả đề xuất phụ thuộc và file export. |
| Hai loại việc chạy cùng lúc và hàng đợi tăng | Đo thời gian chờ, mức dùng DB pool, truy vấn và việc email/purge bị chậm. Nếu chứng minh cách lưu job gây nghẽn, so sánh broker cùng cơ chế bảo đảm bàn giao. |
| Đổi inference adapter giữa fixture và tích hợp live | Bộ case quyền, schema, provenance và hợp đồng nghiệp vụ chạy trên cả hai. Bài đánh giá QE kiểm chứng chất lượng riêng. |

Các phép kiểm tra này phân biệt lý do chọn kiến trúc với kết quả hiện thực. Bản pair review chốt lần lượt mức ưu tiên của các NFR, kiểu web ba tầng với backend modular monolith và giả định kiểm chứng tác vụ nền trong cùng tiến trình. RP10–RP13 chi tiết hóa data/API, inference, UI và dependency. Các đầu vào đã chốt sẽ dùng để mở lại Sequence theo [D31](../../docs/decisions/d31.md#reminder-and-re-entry).

## 6. Chọn mức song song và cách chuẩn bị ngữ cảnh inference

### Tải inference và số lượt chạy cùng lúc

[Hợp đồng W1/W2](../../docs/research/quality-measurement-contract.md) quy định 80 thao tác thông thường mỗi phút trong W1. W2 bổ sung hai thao tác inference đã nhận chạy chồng nhau và tối thiểu 30 run qua ba nhóm tác vụ, mỗi nhóm ít nhất 10. Số run là cỡ mẫu kiểm thử. Để dự báo tải thực tế cần thêm tốc độ submit và độ dồn theo giờ, số lần gọi và retry mỗi run, token input/output, độ trễ provider và quota đã cấu hình. Một run là một thao tác nghiệp vụ, có thể gồm nhiều attempt. Quota request/phút và token/phút là hai giới hạn cần đo riêng khi provider công bố chúng. [Ví dụ giới hạn API của OpenAI](https://developers.openai.com/api/docs/guides/rate-limits).

| Cấu hình | Hệ quả ở W2 | Lựa chọn |
| --- | --- | --- |
| Một tiến trình, một lượt xử lý tại một thời điểm | Hai submit có thể được ack sớm, nhưng lượt thứ hai phải đợi lượt thứ nhất. Ví dụ hai job cùng vào và mỗi job tốn 70 giây xử lý thì lượt sau cần ít nhất 140 giây. | Dùng làm đối chứng để thấy chi phí chờ tuần tự. |
| Một tiến trình, hai lượt inference đồng thời có giới hạn | Một vòng nhận việc chạy với hai slot đang xử lý. Job bền vững giữ trạng thái khi backend restart. Lời gọi provider dùng I/O bất đồng bộ và giải phóng kết nối DB sau bước claim. | Baseline W2, với quota và ngân sách đủ cho hai job đã nhận. Trạng thái UI được đọc theo mã run và quyền owner. |
| Worker riêng hoặc thêm replica | Có thể tách vòng đời hoặc tài nguyên nếu backend bị tranh chấp. Quota provider và giới hạn toàn cục của ứng dụng vẫn áp dụng cho mọi replica. | So sánh khi đo được điểm nghẽn nội bộ. Nếu nghẽn ở provider, ưu tiên quản lý admission, giảm payload/lần gọi hoặc chọn cấu hình đáp ứng được quota. |

Đo theo từng run: **thời gian admission + chờ slot + chuẩn bị ngữ cảnh + mọi lần gọi/retry + kiểm tra/lưu + thời gian đến khi UI thấy trạng thái cuối**. Chạy W1 cùng W2 và ghi phần thời gian của từng bước, số lần gọi, token, lỗi quota, tỷ lệ hoàn tất dùng được và tỷ lệ từ chối. Hai slot đáp ứng mức chồng lấp thiết kế của W2, còn mục tiêu 120 giây và ≥90% hoàn tất hữu ích cần kiểm chứng live. Tác vụ inference có giới hạn riêng để email/export/purge và đường thao tác W1 tiếp tục hoạt động. Admission từ chối rõ khi quota, ngân sách hoặc thời gian còn lại không cho phép nhận thêm.

### Cách cung cấp dữ liệu cho model

Mỗi run W2 dùng một goal, tối đa năm excerpt với tổng 20.000 ký tự Unicode, tối đa sáu phiên bản criterion và mười action/review liên quan gần nhất. Đây là profile đo, còn token lấy từ payload thực tế. Trước khi gọi model, backend lấy dữ liệu theo ID/phiên bản và quyền, chọn các trường liên quan theo loại tác vụ, đính kèm định danh nguồn và gửi ngữ cảnh có cấu trúc. Với mapping, có thể lọc tập ứng viên catalog theo scope và metadata trước khi model đối sánh. Sau inference, backend kiểm tra ID, locator, trích dẫn và điều kiện lưu. Đây là phần chuẩn bị ngữ cảnh có chủ đích và có truy vết.

| Phương án | Vấn đề giải quyết | Giá phải trả và điều kiện chọn |
| --- | --- | --- |
| Ghép ngữ cảnh theo ID/phiên bản và lọc có cấu trúc trong DB ứng dụng | Tác vụ đã biết goal, evidence và rubric, hoặc tìm được tập ứng viên từ catalog theo scope. Xác định được đầu vào chính xác của từng run. | Chọn làm baseline. Đo token và thời gian chuẩn bị. Nếu mapping bỏ sót criterion, đo recall của bước chọn ứng viên trước khi đổi model. |
| RAG với tìm kiếm văn bản hoặc truy hồi ngữ nghĩa | Phải tìm đoạn liên quan trong lượng lớn tài liệu mà input chưa chỉ đích danh. Ví dụ tìm rubric phù hợp khi catalog mở rộng, hoặc tìm mục trong nguồn kỹ thuật đã được cho phép. | Thử lọc metadata và tìm kiếm văn bản trước. So sánh thêm truy hồi ngữ nghĩa khi cách này bỏ sót. Cần đo recall@k của nguồn đúng, chất lượng QE cuối, token, độ trễ và kiểm tra quyền, version, purge của index. |
| Tái sử dụng dữ liệu đã chuẩn bị trong DB | Đọc hoặc biến đổi cùng một revision lặp lại trở thành phần đáng kể của độ trễ hoặc chi phí. | Có thể lưu kết quả chuẩn hóa/đoạn đã tách theo owner, revision và phiên bản xử lý. Đo tỷ lệ tái sử dụng và kiểm tra quyền, độ mới, xóa trước khi dùng. |
| Feature Store | Nhiều tác vụ hoặc consumer cần dùng chung các đặc trưng có định nghĩa, độ mới và hợp đồng phục vụ nhất quán. | Xem xét khi đo được nhu cầu phục vụ độc lập mà cách tái sử dụng trong DB không đáp ứng. Thêm pipeline materialization, giám sát freshness, quyền và vòng đời xóa vào chi phí so sánh. |

RAG bổ sung bước truy tìm nguồn, còn Feature Store phục vụ giá trị đặc trưng được quản lý. Cả hai có thể thay đổi chi phí chuẩn bị hoặc số token nếu bài toán có nhu cầu tương ứng. Khả năng xử lý nhiều run đồng thời vẫn phụ thuộc vào thời gian chạy, slot, quota và ngân sách. Nghiên cứu RAG trên tác vụ cần kiến thức ngoài là căn cứ để thử truy hồi, còn tác động trên rubric và minh chứng của dự án phải đo bằng QE. [Lewis và cộng sự, NeurIPS 2020](https://arxiv.org/abs/2005.11401). Feast mô tả nhiều kiểu phục vụ inference, bao gồm online inference có hoặc không có online features. [Feast, Feature Serving and Model Inference](https://docs.feast.dev/getting-started/architecture/model-inference).

**Lựa chọn để review:** một backend host, job bền vững, hai slot inference giới hạn trong W2, ghép context từ dữ liệu đã chọn và gọi model qua adapter. RP11 dùng cùng model/config và cùng bộ QE để so sánh nếu cần thêm retrieval. Giữ RAG khi nó cải thiện kết quả QE hoặc giảm token mà vẫn đạt chất lượng và quyền truy cập. Giữ lớp lưu dữ liệu chuẩn bị khi số đo chứng minh lợi ích tái sử dụng. Chỉ xem xét Feature Store khi có nhu cầu phục vụ đặc trưng riêng đã được xác định.
