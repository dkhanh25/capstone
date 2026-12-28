---
type: "Traceability Matrix"
title: "Ma trận truy vết yêu cầu chức năng"
description: "Functional scope approved under D21; design, NFR and verification execution remain pending."
tags: ["requirements", "RP04"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T08:33:30+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Approved RP03"}, {"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 scope proposal"}, {"id": "RP04R", "resource": "/docs/references/rp04-functional-evidence.md", "title": "Source basis and limits"}]
---

# Ma trận truy vết yêu cầu chức năng

**Trạng thái:** scope/82 AC RP04 đã duyệt theo [D21](../docs/decisions/d21.md); ma trận thiết kế còn tiếp tục hoàn thiện. 15 FR trong scope, 82 AC; FR14 không chọn, có ba boundary checks. UC đã có bản thảo RP07 gồm bốn diagram và luồng M/A/E; đã được user duyệt theo D27, chưa chứng minh hiện thực. Tài liệu design và implementation theo dõi độc lập.

| FR | Nhu cầu / actor | BR | UC dự kiến | AC / SC | Verification | Artifact cần hoàn thiện |
| --- | --- | --- | --- | --- | --- | --- |
| [FR01](../docs/requirements/functional/fr01.md) | UN02, UN05; A01 | BR06, BR15 | UC00, UC09 | AC01–AC05 | VF01 | UC access/lifecycle; quyền/API/data/UI; export/delete và NFR lifecycle |
| [FR02](../docs/requirements/functional/fr02.md) | UN01, UN04, UN05; A01 | BR05, BR11, BR12, BR16 | UC01, UC06 | AC01–AC07 | VF02 | UC goal/context; state/domain; data/API/UI; dependency plan |
| [FR03](../docs/requirements/functional/fr03.md) | UN01, UN03; A01 | BR05, BR10, BR13, BR16 | UC01, UC04 | AC01–AC05 | VF03 | UC catalog lookup; criterion/rubric/data/UI |
| [FR04](../docs/requirements/functional/fr04.md) | UN02; A01 | BR01, BR03, BR06, BR12, BR15 | UC02, UC09 | AC01–AC06 | VF04 | UC evidence; activity/sequence; revision/deletion data/API/UI |
| [FR05](../docs/requirements/functional/fr05.md) | UN02, UN03; A01, A03 | BR02, BR03, BR04, BR12 | UC03 | AC01–AC05 | VF05 | UC mapping review; sequence/inference/validation/data/UI |
| [FR06](../docs/requirements/functional/fr06.md) | UN03, UN05; A01, A03 | BR01, BR02, BR03, BR06, BR07, BR08, BR10, BR12, BR13 | UC03, UC06 | AC01–AC06 | VF06 | UC assessment; criterion semantics/snapshot/currentness/inference/eval |
| [FR07](../docs/requirements/functional/fr07.md) | UN03, UN04; A01 | BR02, BR08, BR11, BR12, BR16 | UC04 | AC01–AC05 | VF07 | UC gap/focus; explanation/priority/data/UI |
| [FR08](../docs/requirements/functional/fr08.md) | UN04, UN05; A01, A03 | BR04, BR07, BR11, BR12, BR16 | UC05, UC06 | AC01–AC06 | VF08 | UC plan/action; state/sequence; data/API/UI; personalization |
| [FR09](../docs/requirements/functional/fr09.md) | UN05; A01, A03 | BR03, BR06, BR07, BR09, BR11, BR12, BR13 | UC06 | AC01–AC06 | VF09 | UC review/reassess; activity/sequence; history/comparison/UI |
| [FR10](../docs/requirements/functional/fr10.md) | UN04, UN05; A01 | BR03, BR07, BR11 | UC05, UC06 | AC01–AC04 | VF10 | UC feedback; data/API/UI; revision use |
| [FR11](../docs/requirements/functional/fr11.md) | UN02, UN03, UN05; A01 | BR01, BR02, BR03, BR07 | UC10, UC02, UC06 | AC01–AC04 | VF11 | UC reflection/opinion; provenance/data/API/UI |
| [FR12](../docs/requirements/functional/fr12.md) | UN01, UN04; A01 | BR05, BR10, BR12, BR16 | UC11, UC01, UC05 | AC01–AC05 | VF12 | UC personal criteria; identity/version/dependency/data/API/UI |
| [FR13](../docs/requirements/functional/fr13.md) | UN05; A01, A04 | BR09, BR14, BR15 | UC08a, UC06 | AC01–AC06 | VF13 | UC reminders; state/sequence; data/API/UI/delivery/deploy |
| [FR14](../docs/requirements/functional/fr14.md) | UN02; A01 | BR03, BR06, BR12, BR15 | UC08b | SC01–SC03 | VF14 | Không có commitment import; bảo đảm FR04 không ngầm import |
| [FR15](../docs/requirements/functional/fr15.md) | UN01, UN03; A02 | BR04, BR05, BR10, BR13, BR15 | UC07 | AC01–AC06 | VF15 | UC publication; state/version/source/data/operator workflow |
| [FR16](../docs/requirements/functional/fr16.md) | UN04, UN05; A01 | BR02, BR07, BR09, BR11, BR14, BR16 | UC06 | AC01–AC06 | VF16 | UC return; activity/sequence; saved-state/UI/manual fallback |

Tất cả VF là nhóm kiểm tra kế hoạch, chưa có kết quả thực thi. Với từng FR trong scope, C07–C18 ở [sổ artifact](../docs/project/report-completeness.md) vẫn phải được hoàn thiện phù hợp; bảng này chỉ xác định nghĩa vụ, không đánh dấu diagram/design đã xong. Các trường dữ liệu/API/UI cụ thể được chốt ở RP09–RP15, không tự chọn kiến trúc từ tên artifact.

## Tiến độ hiện thực

Cập nhật 2026-12-28. "Backend" là phần API của AC, đã có test tự động đi kèm từng [ticket](../docs/project/tickets.md), không phải nghiệm thu cả AC. Chưa có nhóm VF hay VQ nào được chạy. Trạng thái giao diện đọc từ code frontend trên `main`. "Đang tắt" nghĩa là màn đã có, chạy với API giả và chờ backend.

| FR | Backend đã có | Backend còn thiếu | Giao diện |
| --- | --- | --- | --- |
| FR01 | AC01, AC02 | AC03 (BE-37), AC04 (BE-38), AC05 (BE-39) | Có màn tài khoản. Màn xuất và xóa dữ liệu đang tắt |
| FR02 | AC01–AC07 | — | Có |
| FR03 | AC01–AC04 | AC05 (BE-29) | Có phần chọn tiêu chí. Production chưa có tiêu chí công bố |
| FR04 | AC01–AC04, AC06 | AC05 (BE-38) | Có |
| FR05 | AC02, AC05 | AC01 (BE-21), AC03–AC04 (BE-22) | Đang tắt |
| FR06 | AC01–AC06, kết quả AI giả lập | AI thật (BE-40) | Có |
| FR07 | AC01, AC02, AC04, AC05, phần chọn của AC03 | Phần sắp xếp của AC03 (BE-20) | Có |
| FR08 | AC06, phần tạo thủ công của AC02 | AC01, AC03, AC05 (BE-23), AC04 (BE-18), phần còn lại của AC02 (BE-17, BE-19) | Có phần thêm bước. Phần sửa bước và đổi trạng thái đang tắt |
| FR09 | AC02 | AC01 (BE-26), AC03, AC06 (BE-27), AC04 (BE-18), AC05 (BE-25) | Đang tắt |
| FR10 | — | AC01–AC04 (BE-24) | Chỉ có với dữ liệu mẫu |
| FR11 | AC01–AC04 | — | Có |
| FR12 | — | AC01–AC04 (BE-29), AC05 (BE-30) | Đang tắt |
| FR13 | — | AC01, AC02 (BE-34), AC06 (BE-35), AC03–AC05 (BE-36) | Đang tắt |
| FR15 | — | AC01, AC04, AC06 (BE-31), AC02, AC03, AC05 (BE-32) | Đang tắt |
| FR16 | AC06 | AC01, AC04, AC05 (BE-28), AC02 (BE-25), AC03 (BE-18) | Có trang Hôm nay. Phần tiếp tục công việc đang tắt |

## UC theo đặc tả RP07 (approved under D27)

| Mã | Mục đích dự kiến | FR liên quan |
| --- | --- | --- |
| UC00 | Truy cập và khôi phục tài khoản | FR01 |
| UC01 | Mục tiêu/context và chọn tiêu chí | FR02, FR03, FR12 |
| UC02 | Quản lý evidence | FR04, FR11 |
| UC03 | Đối sánh, rà soát và nhận định | FR05, FR06 |
| UC04 | Giải thích gap và chọn ưu tiên | FR03, FR07 |
| UC05 | Lập/sửa plan và usefulness feedback | FR08, FR10, FR12 |
| UC06 | Review, reassessment và tiếp tục | FR02, FR06, FR08, FR09, FR10, FR11, FR13, FR16 |
| UC07 | Vận hành catalog | FR15 |
| UC08a | Nhắc review | FR13 |
| UC08b | Import tự động — không chọn | FR14 |
| UC09 | Export và xóa dữ liệu/tài khoản | FR01, FR04 |
| UC10 | Reflection và ý kiến bên ngoài | FR11 |
| UC11 | Tiêu chí cá nhân | FR12 |

## Phần còn mở

NFR01–NFR09/42 AC được duyệt baseline theo D25; AC số và release labels cũ không phải chuẩn hiện hành. Không đánh dấu traceability toàn hệ thống đã hoàn tất: nội dung rubric RP05, review mô tả/diagram RP07 và mô hình động RP08 và design/test chi tiết còn chưa chốt.

[Bản traceability trước RP04](../docs/requirements/history/traceability-before-rp04.txt) và [AT lịch sử](../docs/research/acceptance-v1.md) chỉ phục vụ đối chiếu. AC cùng ID trong hai ngữ cảnh không có nghĩa cùng acceptance text. [RP04 review](research/rp04-functional-requirements.md) · [Functional verification](../docs/research/functional-verification-plan.md).


RP05 semantic direction approved under D23; content publication still pending: [rubric contract](../docs/domain/skill-catalog-and-rubric.md) → FR03/05/06/07/12/15; [synthetic calibration cases](../docs/research/rubric-calibration-cases.md) → VF03/05/06/07/12/15. These links establish content obligations, not completed design or executed verification.


## RP06 — Quality baseline approved under D25 (no executed tests)

RP05 semantics are approved under [D23](../docs/decisions/d23.md). These NFR/ACs are approved under D25; earlier quality-baseline numbers/AT cases are historical. [Measurement contract](../docs/research/quality-measurement-contract.md) defines the workload and metrics.

| NFR | Functional drivers | BR | AC | Verification | Required design/evaluation artifact | State |
| --- | --- | --- | --- | --- | --- | --- |
| [NFR01](../docs/requirements/quality/nfr01.md) | FR01/04/05/06/11/12/13/15 | BR03/04/06/14/15 | AC01–AC05 | VQ01 | Actor/resource authorization and provider/log boundaries; negative cases | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR02](../docs/requirements/quality/nfr02.md) | FR03/05/06/07/08/09/10/11/12/15 | BR03/06/07/08/10/13 | AC01–AC04 | VQ02 | Revision/provenance dictionary and inspectable rationale UI | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR03](../docs/requirements/quality/nfr03.md) | FR01/04/05/06/08/09/13/16 | BR04/06/11/12/14 | AC01–AC05 | VQ03 | Pending/deadline/retry/cancel/idempotency and reminder/delivery failure paths | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR04](../docs/requirements/quality/nfr04.md) | FR02/04/05/06/07/08/09/12/15/16 | BR06/07/09/11/12/13 | AC01–AC04 | VQ04 | Dependency/currentness/state matrix and concurrency/restore cases | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR05](../docs/requirements/quality/nfr05.md) | FR01–FR13/FR15/FR16 | BR02/03/07/08/09/11/14/16 | AC01–AC04 | VQ05 | Owner/operator keyboard/reflow wireframes and authorized task/comprehension protocol | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR06](../docs/requirements/quality/nfr06.md) | FR01–FR13/FR15/FR16 | BR04/06/11/12/14 | AC01–AC05 | VQ06 | Admission/usage/cost envelopes; deployment/load instrumentation and reports | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR07](../docs/requirements/quality/nfr07.md) | FR01/04/06/09/11/12/13/16 | BR06/12/14/15 | AC01–AC05 | VQ07 | Export/deletion/retention data lifecycle; timed restore/deletion replay | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR08](../docs/requirements/quality/nfr08.md) | FR02/03/05/06/08/09/12/15 | BR04/05/06/10/12/13/16 | AC01–AC04 | VQ08 | Substitution/catalog-change contract cases and clean-environment reproduction | Specification approved; design/evaluation pending; implementation not evidenced |
| [NFR09](../docs/requirements/quality/nfr09.md) | FR03/05/06/07/08/09/10/12/16 | BR01/02/03/04/07/08/09/10/13/16 | AC01–AC06 | VQ09 | Reviewed criterion/annotation/QE manifest; semantic validators and scored output cases | Specification approved; design/evaluation pending; implementation not evidenced |


## RP07 — FR acceptance to numbered flow (approved under D27)

All 82 included FR ACs are mapped below; FR14 remains excluded under SC01–SC03. Flow descriptions: [RP07](research/rp07-use-cases.md); conventions/actors: [interaction contract](../docs/domain/use-case-contracts.md). UCD00 covers all twelve families, UCD01 UC00/01/02/09/11, UCD02 UC03/04/05/06/10, UCD03 UC07/08a. These are approved specification and inspected image artifacts, not a compiled/visually validated report PDF or executed tests.

| AC | Numbered flow step(s) |
| --- | --- |
| FR01-AC01 | UC00-M01, UC00-M02, UC00-M04, UC00-A01, UC00-A02 |
| FR01-AC02 | UC00-M03, UC00-E01 |
| FR01-AC03 | UC09-M01, UC09-M02, UC09-M03, UC09-E02 |
| FR01-AC04 | UC09-A01 |
| FR01-AC05 | UC00-E02, UC09-E01 |
| FR02-AC01 | UC01-M02, UC01-M04, UC01-E01 |
| FR02-AC02 | UC01-M01 |
| FR02-AC03 | UC01-A01 |
| FR02-AC04 | UC06-A03 |
| FR02-AC05 | UC01-A02 |
| FR02-AC06 | UC06-A02 |
| FR02-AC07 | UC06-M02 |
| FR03-AC01 | UC01-M02 |
| FR03-AC02 | UC01-M02 |
| FR03-AC03 | UC01-E02 |
| FR03-AC04 | UC01-M03 |
| FR03-AC05 | UC01-A03 |
| FR04-AC01 | UC02-M01, UC02-M02 |
| FR04-AC02 | UC02-E01 |
| FR04-AC03 | UC02-M03, UC02-A01 |
| FR04-AC04 | UC02-M04, UC02-E02, UC03-M01 |
| FR04-AC05 | UC02-A03, UC09-A02 |
| FR04-AC06 | UC02-M02 |
| FR05-AC01 | UC03-M03 |
| FR05-AC02 | UC03-M02, UC03-E02 |
| FR05-AC03 | UC03-M04 |
| FR05-AC04 | UC03-M05, UC03-A01, UC03-A02 |
| FR05-AC05 | UC03-E01, UC03-E03 |
| FR06-AC01 | UC03-M05 |
| FR06-AC02 | UC03-M05 |
| FR06-AC03 | UC03-A02 |
| FR06-AC04 | UC03-M06 |
| FR06-AC05 | UC03-E03, UC06-A05 |
| FR06-AC06 | UC03-A03 |
| FR07-AC01 | UC04-M02 |
| FR07-AC02 | UC04-M01, UC04-E02 |
| FR07-AC03 | UC04-M03, UC04-M04, UC04-E01 |
| FR07-AC04 | UC04-A01 |
| FR07-AC05 | UC04-A02 |
| FR08-AC01 | UC05-M03 |
| FR08-AC02 | UC05-M01, UC05-A01 |
| FR08-AC03 | UC05-M02 |
| FR08-AC04 | UC05-A02 |
| FR08-AC05 | UC05-M04, UC05-A03 |
| FR08-AC06 | UC05-E01, UC05-E02 |
| FR09-AC01 | UC06-M03, UC06-E01 |
| FR09-AC02 | UC06-A04 |
| FR09-AC03 | UC06-A05 |
| FR09-AC04 | UC06-M04 |
| FR09-AC05 | UC06-M02, UC06-E02 |
| FR09-AC06 | UC06-M05 |
| FR10-AC01 | UC05-A04 |
| FR10-AC02 | UC05-A04 |
| FR10-AC03 | UC05-A04 |
| FR10-AC04 | UC05-E03 |
| FR11-AC01 | UC10-M01, UC10-M02, UC10-E01 |
| FR11-AC02 | UC10-M03 |
| FR11-AC03 | UC02-A02, UC10-M04 |
| FR11-AC04 | UC10-A01 |
| FR12-AC01 | UC11-M01, UC11-M02, UC11-E01 |
| FR12-AC02 | UC11-M03 |
| FR12-AC03 | UC11-M04 |
| FR12-AC04 | UC11-A01 |
| FR12-AC05 | UC11-A02 |
| FR13-AC01 | UC08a-M01, UC08a-M02 |
| FR13-AC02 | UC08a-A01 |
| FR13-AC03 | UC08a-M04 |
| FR13-AC04 | UC08a-M03, UC08a-E01 |
| FR13-AC05 | UC08a-M05, UC08a-E02 |
| FR13-AC06 | UC08a-A02 |
| FR15-AC01 | UC07-M01, UC07-M02 |
| FR15-AC02 | UC07-M03 |
| FR15-AC03 | UC07-M04, UC07-E02 |
| FR15-AC04 | UC07-M05, UC07-A01 |
| FR15-AC05 | UC07-A02 |
| FR15-AC06 | UC07-E01 |
| FR16-AC01 | UC06-M01, UC06-M02 |
| FR16-AC02 | UC06-M03 |
| FR16-AC03 | UC06-A01 |
| FR16-AC04 | UC06-A06 |
| FR16-AC05 | UC06-M02, UC06-A02 |
| FR16-AC06 | UC06-A03 |


## RP08 — Mô hình phân tích chờ review

[Coverage từng phần tử](research/rp08-coverage.md) bổ sung 108 UC step → node/message/transition, 82 FR AC → step đã mô hình hóa và 42 NFR AC → constraint/verification obligation. [Worksheet](research/rp08-diagram-review.md) giữ trạng thái từng hình pending. Cột dưới đây là tài liệu draft, không là implementation evidence hay test pass; FR14/UC08b vẫn loại trừ.

| FR | Activity / sequence / state / domain có liên quan | Review |
| --- | --- | --- |
| FR01 | AD01, AD10, AD11, SD01, SD10, SD11, ST09, DM01, DM04 | pending |
| FR02 | AD02, AD07, SD02, SD07, ST01, DM01 | pending |
| FR03 | AD02, AD05, SD02, SD05, ST06, DM01 | pending |
| FR04 | AD03, AD04, AD11, SD03, SD04, SD11, ST05, ST09, DM02, DM04 | pending |
| FR05 | AD04, SD04, ST03, ST04, ST05, DM02 | pending |
| FR06 | AD05, AD07, SD05, SD07, ST03, ST04, ST05, DM02 | pending |
| FR07 | AD05, SD05, ST05, DM03 | pending |
| FR08 | AD06, AD07, SD06, SD07, ST02, ST03, DM03 | pending |
| FR09 | AD07, SD07, ST02, ST03, ST05, DM03 | pending |
| FR10 | AD06, AD07, SD06, SD07, DM03 | pending |
| FR11 | AD03, AD07, SD03, SD07, ST09, DM02 | pending |
| FR12 | AD02, AD06, SD02, SD06, ST09, DM01 | pending |
| FR13 | AD07, AD09, SD07, SD09, ST07, ST08, DM04 | pending |
| FR15 | AD08, SD08, ST06, DM01 | pending |
| FR16 | AD07, SD07, ST01, ST02, ST07, DM03 | pending |

Architecture/data/API/UI và test cases tiếp tục ở RP09–RP15; không coi traceability draft là hoàn thành toàn bộ design. Các AC gốc và workload/target không đổi.
