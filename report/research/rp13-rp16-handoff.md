---
type: "Milestone record"
title: "Eterate RP13–RP16 decision synchronization"
tags: ["RP13", "RP14", "RP15", "RP16"]
status: "draft"
x-language: "vi"
x-review-state: "pending"
x-evidence-state: "confirmed-direction"
sources: [{"id": "USER", "title": "Bàn giao Capstone Eterate — RP12–RP16", "resource": "codex-thread:01a14fce-2124-7922-85a6-3366ce831855"}]
---

# Đồng bộ quyết định RP13–RP16

Nguồn quyết định là bàn giao của Khánh từ Dot. Các quyết định RP13–RP15 đã chốt. Checkout này nhận phần tóm tắt và cập nhật trực tiếp [main.tex](../main.tex). Bản LaTeX riêng trong Dot và ma trận test đầy đủ chưa được chuyển sang checkout.

## RP12 — Điều kiện đóng UI

[Bảng đối chiếu Eterate](rp12-ui-ux.md) giữ bằng chứng theo từng frame và nhánh. UC04 vẫn là batch đầu để Khánh review. [OpenAPI UC04](../../contracts/uc04/README.md) đã đặc tả liên kết R3 từ `gapId` qua `priorityId` đến bước lưu.

## RP13 — Stack đã chốt

- Frontend dùng TanStack Start trên Vite ở SPA mode, React/TypeScript, TanStack Router, Query và shadcn/ui. OpenAPI là nguồn sinh kiểu và client TypeScript để nối Spring Boot. [TanStack SPA mode](https://tanstack.com/start/latest/docs/framework/react/guide/spa-mode) · [OpenAPI Generator](https://openapi-generator.tech/docs/generators/typescript-fetch/).
- Backend là Spring Boot modular monolith. PostgreSQL lưu dữ liệu lẫn job bền vững, với hai slot inference cùng process. Giữ lease, giới hạn retry và chỉ cho lượt còn hiệu lực ghi kết quả. Mỗi job có tối đa một kết quả cuối. Sau restart, một job có thể gọi provider nhiều lần. PostgreSQL có cơ chế khóa hàng phù hợp để đánh giá khi triển khai nhận việc từ bảng job. [PostgreSQL SELECT locking clause](https://www.postgresql.org/docs/current/sql-select.html).
- Benchmark công khai sàng lọc khoảng năm ứng viên. Sau RP14, chốt một model chính và một fallback theo chất lượng trước, rồi mới xét độ trễ và chi phí. Giữ tuyến model theo cấu hình. Trạng thái model chính và fallback vẫn chờ chạy đánh giá.

## RP14 — Kế hoạch kiểm thử đã chốt

Theo bàn giao, RP14 đã lập ca và kết quả kỳ vọng cho 82 AC chức năng và 42 AC chất lượng. Bản chi tiết từng ca cần đồng bộ từ Dot. Giữ ngưỡng [RP06](rp06-quality-requirements.md).

| Ca trọng tâm | Kỳ vọng |
| --- | --- |
| Luồng đầu-cuối với AI giả lập | Theo dõi được trạng thái job và người dùng có thể lưu bước tương ứng. |
| Restart giữa job | Giữ job ID. Lượt mất lease không thể ghi kết quả. Có tối đa một kết quả cuối. |
| Minh chứng có revision mới | Kết quả cũ không thành hiện hành. Lịch sử chỉ hiển thị nếu còn quyền. |
| Provider lỗi hoặc timeout | Giữ dữ liệu đã lưu, cho thử lại hoặc lập kế hoạch thủ công. Phân biệt với kết quả hợp lệ “chưa đủ căn cứ”. |
| So sánh model | Cùng bộ ca và rubric, bộ chấm tách khỏi tập chỉnh prompt. Ghi chất lượng, sau đó độ trễ và chi phí. |

Actual, verdict, benchmark và phản hồi người dùng đều chờ thực thi.

## RP15 — Thiết kế triển khai đã chốt

- Render Free và Neon Free chạy theo yêu cầu. App và API chung origin. Readiness yêu cầu backend và DB đều dùng được. App ngủ thì job và nhắc dừng. Khi thức bỏ nhắc đã hết hạn. W1 vẫn giữ mục tiêu bàn giao email trong 5 phút theo NFR03-AC05. Ghi riêng hành vi lạnh/ngủ và báo cáo giới hạn demo. [Render Free](https://render.com/docs/free) · [Neon Plans](https://neon.com/docs/introduction/plans).
- Dev mặc định AI giả lập. Secrets ở backend, log theo mã job, bỏ prompt và minh chứng khỏi log. Chạy luồng giả lập xuyên suốt rồi mới gắn LLM thật bằng dữ liệu tổng hợp. Rollback app và xử lý schema là các thao tác riêng.
- GitHub Actions tạo sao lưu độc lập, mã hóa bản pg_dump trước khi đưa lên artifact của repo riêng tư, giữ tối đa 7 ngày và lưu khóa riêng. Restore trong môi trường cách ly, áp lại yêu cầu xóa rồi mới mở app. Chưa đo RPO 24 giờ hoặc RTO 4 giờ. [pg_dump](https://www.postgresql.org/docs/current/app-pgdump.html) · [GitHub Actions retention](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/enabling-features-for-your-repository/managing-github-actions-settings-for-a-repository).
- Nam phụ trách backend, migration, auth và API chính gồm tạo/xem job. Khánh lead frontend và xử lý inference đầu tiên, gồm retry/restart và ghi kết quả. Hai người chốt contract job rồi ghép một luồng giả lập xuyên suốt.

## RP16 — Bản nguồn và phần còn thiếu

Đã đồng bộ bìa, nội dung thiết kế UI Chương 3, stack Chương 4, kế hoạch test Chương 6 và thiết kế triển khai Chương 7. Các sơ đồ RP08 và ERD giữ nguyên.

- Chương 3 còn chờ frame Hôm nay, Nhận định và mobile đã kiểm tra, xuất trực tiếp từ [Eterate](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-181).
- Theo [D31](../../docs/decisions/d31.md), [bộ sequence thành phần](../images/component-sequences/index.md) đã được đưa vào Chương 3 để pair review. SD05 và SD06 dùng định danh trong hợp đồng UC04. Prototype vẫn chờ review. Các sơ đồ ở mức phân tích được giữ để truy vết.
- Chương 5–8 sẽ bổ sung phần hiện thực, bảng actual, log và số đo kèm môi trường, bài diễn tập phục hồi và kết luận theo mục tiêu. Bản PDF cuối cần đối chiếu sau khi người dùng compile trên Prism.

### Các điểm cần chốt theo thứ tự thực hiện

| Khi nào | Điểm cần chốt | Bằng chứng hoặc đầu ra |
| --- | --- | --- |
| Lát cắt đầu tiên giữa frontend và backend | Hợp đồng tạo/đọc job nhận định và fixture AI giả lập đã được ghi theo RP10, SD04b và SD04c. | [OpenAPI và fixture](../../contracts/assessment/README.md) sẵn sàng cho ghép client, API và worker. Còn chờ tích hợp và chạy test. |
| UC04 và UC03 | UC04 đã có hợp đồng giữ căn cứ đến bản nháp. UC03-A03 đã có hợp đồng ghi phản biện trên nhận định gốc và quay lại rà minh chứng hoặc đối sánh. | [Fixture UC04](../../contracts/uc04/fixture.json) và [fixture UC03-A03](../../contracts/uc03-dispute/fixture.json) sẵn sàng đối chiếu khi tích hợp. Prototype và runtime chờ kiểm tra. |
| Trước khi hiện thực từng luồng phụ thuộc | UC00/UC08a cần chốt tích hợp email và xử lý bàn giao chưa rõ. UC09 cần chốt cách tải export, tra trạng thái sau khi phiên tài khoản bị thu hồi nếu cần, và nguồn dấu xóa tồn tại độc lập với bản sao đang phục hồi. | Contract theo từng UC và kỳ vọng lỗi. Kiểm chứng quy trình restore bằng dữ liệu tổng hợp với yêu cầu xóa phát sinh sau mốc sao lưu. |
| Đóng hồ sơ thiết kế | Review UC04 trước, rồi rà đủ RP12 trên Eterate. Hoàn thiện hình kiến trúc/triển khai, bảng khóa và chỉ mục theo truy vấn, và nhập ma trận 124 AC từ Dot. | Nối actor và AC của FR/NFR với UC, API, hình và ca kiểm thử. Đưa hình Eterate đã xác minh vào Chương 3. Rà trình bày trên Prism. |
| Sau khi có luồng chạy | Đánh giá model chính/fallback, test chất lượng và usability, đo W1/W2 và diễn tập RPO/RTO. | Bảng actual có điều kiện, mẫu số và bằng chứng. Giữ RP06 làm ngưỡng đối chiếu. |
