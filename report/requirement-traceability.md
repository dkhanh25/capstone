---
type: "Traceability Matrix"
title: "Ma trận truy vết yêu cầu"
description: "Ma trận truy vết yêu cầu."
tags: ["requirement-traceability.md"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T10:12:12Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "TEX1", "resource": "/report/main.tex", "title": "LaTeX report source populated on 2026-11-01"}, {"resource":"/docs/requirements/baseline-v1.md","id":"B1","title":"Requirements baseline 1.0"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and research, 2026-11-01"},{"id":"S01","resource":"/report/sources/kick-off-extracted.md","title":"Historical kick-off proposal"},{"id":"S02","resource":"/report/sources/ideation-extracted.md","title":"Ideation proposal and annotations"},{"id":"S04","resource":"/report/sources/chat-evidence.md","title":"Agenda kick-off project chat excerpts"},{"id":"S05","resource":"/report/sources/chat-evidence.md","title":"Topic-selection project chat excerpts"},{"id":"requirements-baseline","resource":"/docs/requirements/overview.md","title":"Canonical English requirement baseline"}]
x-baseline-version: "1.0"
---

# Ma trận truy vết yêu cầu — baseline 1.0

> Phạm vi nguyên mẫu 1.1: FR01–09, FR15–16 được giữ với điều kiện tinh giản; FR10–14 để sau. NFR07 vận hành để sau; xóa, quyền và độ mới vẫn thuộc FR04/NFR01/NFR04. Xem bảng đối chiếu từng FR/NFR ở [baseline 1.1](../docs/requirements/baseline-v1-1.md) và phép kiểm chứng ở [thiết kế inference](../docs/architecture/inference-prototype.md). Ma trận dưới đây thuộc bản 1.0.

Bản này trình bày tiếng Việt của [baseline 1.0](../docs/requirements/baseline-v1.md). Đặc tả đã được hoàn thiện để thiết kế; human approval, nghiên cứu và nghiệm thu vẫn là trạng thái riêng. Các mã AC có điều kiện chuẩn trong tệp FR/NFR; AT là nhóm kịch bản ở [danh mục nghiệm thu](../docs/research/acceptance-v1.md), chưa phải test đã chạy.

## Yêu cầu chức năng

| Mã và nội dung | Nhu cầu | Ca sử dụng | AC bao phủ | Kịch bản | Phạm vi |
| --- | --- | --- | --- | --- | --- |
| [FR01](../docs/requirements/functional/fr01.md) Không gian cá nhân và vòng đời tài khoản | UN02–UN05 | UC01–UC06, UC09 | AC01–AC05 | AT01, AT11 | MVP |
| [FR02](../docs/requirements/functional/fr02.md) Mục tiêu nghề nghiệp | UN01 | UC01 | AC01–AC04 | AT02, AT13 | MVP |
| [FR03](../docs/requirements/functional/fr03.md) Tiêu chí vai trò | UN01 | UC01, UC04 | AC01–AC04 | AT02, AT05, AT12 | MVP |
| [FR04](../docs/requirements/functional/fr04.md) Quản lý minh chứng | UN02 | UC02 | AC01–AC05 | AT03, AT11 | MVP |
| [FR05](../docs/requirements/functional/fr05.md) Đối sánh có thể rà soát | UN02, UN03 | UC03 | AC01–AC05 | AT04, AT08, AT10 | MVP |
| [FR06](../docs/requirements/functional/fr06.md) Nhận định có giới hạn | UN03 | UC03 | AC01–AC05 | AT04, AT05, AT08, AT10 | MVP |
| [FR07](../docs/requirements/functional/fr07.md) Giải thích khoảng trống | UN03 | UC04 | AC01–AC05 | AT05, AT06, AT08 | MVP |
| [FR08](../docs/requirements/functional/fr08.md) Kế hoạch có thể chỉnh sửa | UN04 | UC05 | AC01–AC05 | AT06, AT10 | MVP |
| [FR09](../docs/requirements/functional/fr09.md) Review và đánh giá lại | UN05 | UC06 | AC01–AC05 | AT07, AT08, AT11 | MVP |
| [FR10](../docs/requirements/functional/fr10.md) Phản hồi mức hữu ích | UN04, UN05 | UC05–UC06 | AC01–AC04 | AT06 | MVP |
| [FR11](../docs/requirements/functional/fr11.md) Tự đánh giá và ý kiến bên thứ ba | UN02, UN03 | Deferred UC02 extension | AC01–AC03 | Deferred | Để sau |
| [FR12](../docs/requirements/functional/fr12.md) Năng lực tự định nghĩa | UN01, UN04 | Deferred UC01/UC05 extension | AC01–AC03 | Deferred | Để sau |
| [FR13](../docs/requirements/functional/fr13.md) Nhắc review có kiểm soát | UN05 | UC08a | AC01–AC05 | AT09, AT11 | MVP |
| [FR14](../docs/requirements/functional/fr14.md) Import minh chứng liên kết | UN02, UN05 | Deferred UC08b | AC01–AC03 | Deferred | Để sau |
| [FR15](../docs/requirements/functional/fr15.md) Công bố catalog | UN01, UN03 | UC07 | AC01–AC05 | AT02, AT12 | MVP |
| [FR16](../docs/requirements/functional/fr16.md) Tiếp tục và quay lại | UN04, UN05 | UC06 | AC01–AC05 | AT07, AT09, AT10 | MVP |

## Yêu cầu chất lượng

| Mã và nội dung | Nhu cầu | AC bao phủ | Kịch bản | Tính chất ngưỡng |
| --- | --- | --- | --- | --- |
| [NFR01](../docs/requirements/quality/nfr01.md) Quyền riêng tư và cách ly | UN02–UN05 | AC01–AC04 | AT01, AT04, AT09, AT11 | Mục tiêu v1.0, chưa đo |
| [NFR02](../docs/requirements/quality/nfr02.md) Truy vết và khả năng hiểu | UN01–UN05 | AC01–AC04 | AT04, AT05, AT06, AT08, AT12 | Mục tiêu v1.0, chưa đo |
| [NFR03](../docs/requirements/quality/nfr03.md) Phục hồi khi AI lỗi | UN02–UN05 | AC01–AC04 | AT03, AT07, AT10, AT14 | Mục tiêu v1.0, chưa đo |
| [NFR04](../docs/requirements/quality/nfr04.md) Tính hiện hành | UN03–UN05 | AC01–AC04 | AT02, AT08, AT11 | Mục tiêu v1.0, chưa đo |
| [NFR05](../docs/requirements/quality/nfr05.md) Khả dụng | UN01–UN05 | AC01–AC04 | AT13 | Mục tiêu v1.0, chưa đo |
| [NFR06](../docs/requirements/quality/nfr06.md) Độ trễ và chi phí | UN02–UN05 | AC01–AC05 | AT10, AT14 | Mục tiêu v1.0, chưa đo |
| [NFR07](../docs/requirements/quality/nfr07.md) Vòng đời và khôi phục | UN02, UN05 | AC01–AC05 | AT11, AT15 | Mục tiêu v1.0, chưa đo |
| [NFR08](../docs/requirements/quality/nfr08.md) Khả năng bảo trì | UN01–UN05 | AC01–AC04 | AT12, AT15 | Mục tiêu v1.0, chưa đo |
| [NFR09](../docs/requirements/quality/nfr09.md) Chất lượng đầu ra AI | UN02–UN04 | AC01–AC05 | AT04, AT05, AT16 | Mục tiêu v1.0, chưa đo |

## Căn cứ và giới hạn

- UN01–UN05 và H01–H05 có nguồn ý tưởng S02; H06–H09 là giả thuyết về công sức nhập, khả năng hiểu, minh chứng mới và quay lại có ích.
- [D11](../docs/decisions/d11.md) ghi nhận nhóm chuẩn bị thực tập và hướng phản tư/cá nhân hóa theo mục tiêu/minh chứng.
- [Nguồn finalization](../docs/references/finalization-2026-11-01.md) ghi nhận yêu cầu chốt FR/NFR; [D12](../docs/decisions/d12.md) phân biệt quyết định làm việc do trợ lý chọn với xác nhận từng chi tiết của con người.
- [Rubric](../docs/domain/backend-rubric-v1.md) và FR15 quy định nguồn, nhãn nội bộ và review trước công bố. Các nguồn kỹ thuật không xác lập ngưỡng numeric của NFR hay một chuẩn nghề nghiệp chung.
- Ba FR để sau không tạo điều kiện chặn release MVP. Toàn bộ AC thuộc 13 FR MVP và 9 NFR phải có bằng chứng pass; bảng này không xác nhận đã pass.

## Mức sẵn sàng báo cáo

| Nội dung | Trạng thái hiện tại | Cần có trước khi tuyên bố kết quả |
| --- | --- | --- |
| Đối tượng, phạm vi và hợp đồng hành vi | Đã cụ thể hóa baseline 1.0 | Content review thực tế nếu ghi là đã được con người chấp thuận |
| Catalog/rubric | Đã định nghĩa tám nhóm/24 điều kiện và quy tắc | Artifact công bố, reuse check và reviewer/date thật |
| FR/NFR và ca sử dụng | Đã có phạm vi, AC, kịch bản, truy vết | Mã nguồn và kiểm chứng trước khi ghi implemented/accepted by tests |
| Nghiên cứu người dùng | Có biểu mẫu và giao thức | Đồng ý tham gia, dữ liệu thật, tổng hợp và bằng chứng ngược |
| Hiệu quả/retention | Có chỉ số và giới hạn nghiên cứu | Follow-up, cohort/mẫu số và kết quả thực tế |
| LaTeX và hình | Năm phụ lục lịch sử lưu 110 AC; main.tex hiện trình bày phạm vi 1.1 | Compiler ứng dụng chưa khởi động được; cần compile, rà soát PDF và theo mẫu trường |

Định nghĩa chức năng và chất lượng chuẩn nằm tại từng record; khi đổi điều kiện phải sửa record và baseline/traceability cùng phiên bản, không chỉ sửa bản tiếng Việt.
