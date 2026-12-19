---
type: "Traceability"
title: "RP08 — Coverage đến từng bước và điều kiện chất lượng"
description: "RP08 analysis models and traceable per-diagram review."
tags: ["RP08", "analysis-models"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D28", "resource": "/docs/decisions/d28.md", "title": "User resumes full RP08 analysis and per-diagram review"}, {"id": "RP07", "resource": "/report/research/rp07-use-cases.md", "title": "Approved use-case flows"}, {"id": "MODEL", "resource": "/report/diagrams/rp08/manifest.json", "title": "Editable analysis model"}]
---

# RP08 — Coverage đến từng bước và điều kiện chất lượng

**Bản mô hình đầy đủ để review qua báo cáo compile theo D30.** 108 bước của 12 UC trong scope, 82 FR AC được nối tới các phần tử cụ thể; 42 NFR AC giữ nguyên và được phân loại theo nghĩa vụ kiểm chứng. FR14/UC08b import tự động vẫn loại trừ. Không thêm/bớt AC hoặc giảm target. Một step xuất hiện trên hình không chứng minh tất cả ngữ nghĩa đã đúng: dùng bảng này để kiểm tra với mô tả RP07.

Nguồn: [coverage.json](../diagrams/rp08/coverage.json), [manifest](../diagrams/rp08/manifest.json), [UC đã duyệt](rp07-use-cases.md), [worksheet từng hình](rp08-diagram-review.md). `AD/ST/DM:node` là ID phần tử; `eN:from->to` là cạnh; `SD:1.2.3` là đường dẫn 1-based qua message/operand trong manifest.

## UC → phần tử diagram

| Bước UC | FR AC | Phần tử thể hiện |
| --- | --- | --- |
| UC00-M01 | FR01-AC01 | AD01:N1; SD01:1 |
| UC00-M02 | FR01-AC01 | AD01:N2; AD01:N4; SD01:2.1.1; SD01:2.1.2 |
| UC00-M03 | FR01-AC02 | AD01:N5; SD01:3.1.1 |
| UC00-M04 | FR01-AC01 | AD01:N6; SD01:4.1.1; SD01:4.1.2 |
| UC00-A01 | FR01-AC01 | AD01:N1; AD01:N2; SD01:1 |
| UC00-A02 | FR01-AC01 | AD01:N1; AD01:N3; SD01:1; SD01:2.2.1; SD01:2.2.2 |
| UC00-E01 | FR01-AC02 | AD01:N4; AD01:N7; SD01:3.2.1 |
| UC00-E02 | FR01-AC05 | AD01:N7; SD01:3.2.1 |
| UC01-M01 | FR02-AC02 | AD02:N1; SD02:1; DM01:e1:Owner->Goal |
| UC01-M02 | FR02-AC01, FR03-AC01, FR03-AC02 | AD02:N1; AD02:N2; SD02:2; DM01:e8:CV->Source |
| UC01-M03 | FR03-AC04 | AD02:N2; SD02:2; DM01:e3:GR->Select; DM01:e4:Select->CV |
| UC01-M04 | FR02-AC01 | AD02:N8; SD02:4; ST01:e1:I->A |
| UC01-A01 | FR02-AC03 | AD02:N8; SD02:5.1.1; DM01:e2:Goal->GR |
| UC01-A02 | FR02-AC05 | AD02:N6; SD02:5.1.2 |
| UC01-A03 | FR03-AC05 | AD02:N4; SD02:3.1.1 |
| UC01-E01 | FR02-AC01 | AD02:N7; AD02:N10; SD02:5.2.1 |
| UC01-E02 | FR03-AC03 | AD02:N3; AD02:N7; SD02:5.2.1 |
| UC02-M01 | FR04-AC01 | AD03:N1; SD03:1 |
| UC02-M02 | FR04-AC01, FR04-AC06 | AD03:N2; SD03:2 |
| UC02-M03 | FR04-AC03 | AD03:N6; SD03:4.1.1; SD03:4.1.2; ST09:e1:I->A; DM02:e1:EV->ER |
| UC02-M04 | FR04-AC04 | AD03:N7; SD03:5.1.1 |
| UC02-A01 | FR04-AC03 | AD03:N1; SD03:1 |
| UC02-A02 | FR11-AC03 | AD03:N3 |
| UC02-A03 | FR04-AC05 | AD03:N8; AD03:N9; SD03:6.1.1 |
| UC02-E01 | FR04-AC02 | AD03:N4; AD03:N5; SD03:3; SD03:4.2.1 |
| UC02-E02 | FR04-AC04 | AD03:N7; AD03:N10; SD03:5.1.2 |
| UC03-M01 | FR04-AC04 | AD04:N1; AD04:N2; SD04:1; SD04:2; ST03:e1:I->P; DM02:e3:Scope->ER |
| UC03-M02 | FR05-AC02 | AD04:N4; AD04:N5; AD04:N6; SD04:3.2.1; SD04:3.2.2; SD04:3.2.3; SD04:3.2.4; DM02:e4:Scope->Run |
| UC03-M03 | FR05-AC01 | AD04:N9; SD04:3.2.5.4.1; ST04:e1:I->U; DM02:e2:Span->ER; DM02:e5:Run->Prop; DM02:e6:Prop->Span |
| UC03-M04 | FR05-AC03 | AD04:N10; AD04:N11; SD04:3.2.5.4.2.1.1; SD04:3.2.5.4.2.1.2; ST04:e2:U->Q; ST04:e6:Q->C; ST04:e7:Q->M; DM02:e7:Prop->Dec; DM02:e14:Dec->Span |
| UC03-M05 | FR05-AC04, FR06-AC01, FR06-AC02 | AD05:N1; AD05:N2; SD05:1; SD05:2; SD05:3.3.1; SD05:3.3.2; DM02:e8:Scope->Dec; DM02:e12:Snap->CA |
| UC03-M06 | FR06-AC04 | AD05:N4; SD05:3.3.3; SD05:3.3.4.1.1; ST03:e3:P->S; ST05:e2:ENTRY->C; DM02:e10:Snap->Scope; DM02:e11:Run->Snap |
| UC03-A01 | FR05-AC04 | AD04:N10; AD04:N12; AD05:N2; SD04:4; SD05:2; DM02:e9:Scope->Prop |
| UC03-A02 | FR06-AC03, FR05-AC04 | AD04:N11; AD05:N2; SD04:4; SD05:2; SD05:3.1.1; SD05:3.1.2; SD05:3.2.1; ST04:e8:Q->R |
| UC03-A03 | FR06-AC06 | AD05:N8; SD05:5.1.1; SD05:5.1.2 |
| UC03-E01 | FR05-AC05 | AD04:N3; AD04:N7; AD05:N3; SD04:3.1.1; SD04:3.2.5.2.1; SD05:3.3.4.2.1; ST03:e4:P->F |
| UC03-E02 | FR05-AC02 | AD04:N7; AD05:N3; SD04:3.2.5.2.1; SD05:3.3.4.2.1; ST03:e4:P->F |
| UC03-E03 | FR05-AC05, FR06-AC05 | AD04:N8; AD05:N3; SD04:3.2.5.1.1; SD04:3.2.5.3.1; SD05:3.3.4.2.1; ST03:e5:P->C; ST05:e3:ENTRY->H; ST05:e4:C->S |
| UC04-M01 | FR07-AC02 | AD05:N1; AD05:N5; SD05:4.1.1 |
| UC04-M02 | FR07-AC01 | AD05:N7; SD05:4.1.2 |
| UC04-M03 | FR07-AC03 | AD05:N8; SD05:4.1.1 |
| UC04-M04 | FR07-AC03 | AD05:N9; SD05:4.1.3 |
| UC04-A01 | FR07-AC04 | AD05:N7; SD05:4.1.2 |
| UC04-A02 | FR07-AC05 | AD05:N5; AD05:N6; SD05:3.2.1; SD05:4.1.2 |
| UC04-E01 | FR07-AC03 | AD05:N9; SD05:4.1.3 |
| UC04-E02 | FR07-AC02 | AD05:N5; AD05:N6; SD05:4.1.2; ST05:e4:C->S |
| UC05-M01 | FR08-AC02 | AD06:N1; SD06:1; DM03:e2:Goal->Action |
| UC05-M02 | FR08-AC03 | AD06:N3; SD06:2.2.1; SD06:2.2.2 |
| UC05-M03 | FR08-AC01 | AD06:N5; SD06:3.1.1 |
| UC05-M04 | FR08-AC05 | AD06:N6; SD06:3.1.2; SD06:3.1.3.1.1; DM03:e1:Goal->Plan; DM03:e3:Action->AR; DM03:e5:AR->Proposal |
| UC05-A01 | FR08-AC02 | AD06:N2; SD06:2.1.1; SD06:3.1.2; ST02:e5:P->Z; ST02:e6:R->Z; DM03:e4:Plan->AR |
| UC05-A02 | FR08-AC04 | AD06:N8; SD06:3.1.3.1.1; SD06:3.1.3.1.2; ST02:e2:P->R; ST02:e11:R->D; ST02:e13:D->P; ST02:e14:X->P; DM03:e6:Action->Result |
| UC05-A03 | FR08-AC05 | AD06:N5; AD06:N6; SD06:3.1.1 |
| UC05-A04 | FR10-AC01, FR10-AC02, FR10-AC03 | AD06:N9; SD06:4.1.1; SD06:4.1.2; DM03:e10:Feedback->Target |
| UC05-E01 | FR08-AC06 | AD06:N7; SD06:3.1.3.2.1; SD06:3.2.1 |
| UC05-E02 | FR08-AC06 | AD06:N4; SD06:2.2.3; SD06:3.2.1 |
| UC05-E03 | FR10-AC04 | AD06:N9; AD06:N10; SD06:4.1.2 |
| UC06-M01 | FR16-AC01 | AD07:N1; SD07:1 |
| UC06-M02 | FR02-AC07, FR09-AC05, FR16-AC01, FR16-AC05 | AD07:N3; SD07:2.2.1; ST01:e6:C->A |
| UC06-M03 | FR09-AC01, FR16-AC02 | AD07:N4; SD07:2.2.2; ST02:e3:R->B; ST02:e4:B->R; ST02:e7:B->Z; ST02:e12:P->X; DM03:e7:Goal->Review |
| UC06-M04 | FR09-AC04 | AD07:N6; SD07:2.2.4; SD07:2.2.5.2.1.5.1; DM03:e8:Review->Result |
| UC06-M05 | FR09-AC06 | AD07:N7; SD07:2.2.5.2.1.1.1; SD07:2.2.5.2.2; DM03:e9:Plan->Review |
| UC06-A01 | FR16-AC03 | AD07:N5; SD07:2.2.3.1.1 |
| UC06-A02 | FR02-AC06, FR16-AC05 | AD07:N4; SD07:2.2.2 |
| UC06-A03 | FR02-AC04, FR16-AC06 | AD07:N9; SD07:2.2.5.2.1.4.1; ST01:e2:A->P; ST01:e3:P->A; ST01:e4:A->C; ST01:e5:P->C; ST01:e6:C->A |
| UC06-A04 | FR09-AC02 | AD07:N8; SD07:2.2.5.2.1.2.1; ST05:e5:C->H |
| UC06-A05 | FR09-AC03, FR06-AC05 | AD07:N8; SD07:2.2.5.2.1.3.1; ST05:e5:C->H; ST05:e6:S->H |
| UC06-A06 | FR16-AC04 | AD07:N2; SD07:2.1.1 |
| UC06-E01 | FR09-AC01 | AD07:N6; AD07:N10; SD07:2.2.4; SD07:2.2.5.1.1 |
| UC06-E02 | FR09-AC05 | AD07:N3; SD07:2.2.1 |
| UC07-M01 | FR15-AC01 | AD08:N2; SD08:1; ST06:e1:I->D |
| UC07-M02 | FR15-AC01 | AD08:N3; SD08:3.1.1; ST06:e2:D->D |
| UC07-M03 | FR15-AC02 | AD08:N4; SD08:3.1.1; ST06:e2:D->D; DM01:e9:SC->Review |
| UC07-M04 | FR15-AC03 | AD08:N5; SD08:3.1.2; ST06:e3:D->P |
| UC07-M05 | FR15-AC04 | AD08:N7; SD08:3.1.3.1.1 |
| UC07-A01 | FR15-AC04 | AD08:N2; AD08:N7; SD08:3.1.3.1.1; SD08:4; ST06:e4:P->P |
| UC07-A02 | FR15-AC05 | AD08:N8; SD08:3.2.1; ST06:e5:P->R |
| UC07-E01 | FR15-AC06 | AD08:N1; SD08:2; SD08:3.3.1 |
| UC07-E02 | FR15-AC03 | AD08:N6; SD08:3.1.3.2.1; ST06:e2:D->D |
| UC08a-M01 | FR13-AC01 | AD09:N1; SD09:1; SD09:5.2.1; ST07:e1:I->E; ST07:e7:D->E; DM04:e1:Owner->CP |
| UC08a-M02 | FR13-AC01 | AD09:N2; SD09:2 |
| UC08a-M03 | FR13-AC04 | AD09:N3; AD09:N5; AD09:N0; SD09:4; ST08:e1:I->P; DM04:e2:CP->Goal; DM04:e3:CP->DO |
| UC08a-M04 | FR13-AC03 | AD09:N5; AD09:N11; AD09:e20:N5->N11; SD09:5.3.1 |
| UC08a-M05 | FR13-AC05 | AD09:N6; AD09:N11; SD09:5.3.2.1.1; ST08:e3:P->S; DM04:e4:DO->DA |
| UC08a-A01 | FR13-AC02 | AD09:N2; SD09:3.1.1; ST07:e2:E->E; ST07:e3:E->P; ST07:e4:P->E; ST07:e5:E->D; ST07:e6:P->D |
| UC08a-A02 | FR13-AC06 | AD09:N8; SD09:6.1.1; SD09:6.1.2.1.1; SD09:6.1.3 |
| UC08a-E01 | FR13-AC04 | AD09:N4; SD09:5.1.1; ST08:e2:P->X |
| UC08a-E02 | FR13-AC05 | AD09:N7; AD09:N11; SD09:5.3.2.2.1; ST08:e4:P->F; ST08:e5:P->U; ST08:e6:F->P; DM04:e4:DO->DA |
| UC09-M01 | FR01-AC03 | AD10:N1; SD10:1 |
| UC09-M02 | FR01-AC03 | AD10:N2; AD10:N3; SD10:2; SD10:3.1.1 |
| UC09-M03 | FR01-AC03 | AD10:N5; AD10:N7; SD10:3.1.2.1.1; SD10:3.1.2.1.2; SD10:3.1.2.1.4.1.1; DM04:e5:Owner->EX |
| UC09-A01 | FR01-AC04 | AD11:N1; AD11:N2; AD11:N5; SD11:1; SD11:2; SD11:3.1.1; SD11:3.1.2; SD11:3.1.6; ST09:e2:A->B |
| UC09-A02 | FR04-AC05 | AD11:N1; AD11:N2; AD11:N3; AD11:N5; SD11:1; SD11:2; SD11:3.1.1; SD11:3.1.3; SD11:3.1.4.1.1; ST05:e7:C->R; ST05:e8:S->R; ST05:e9:H->R; ST09:e2:A->B; ST09:e4:B->P |
| UC09-E01 | FR01-AC05 | AD10:N4; AD11:N4; AD11:N8; SD10:3.1.2.2.1; SD10:3.2.1; SD11:3.1.4.2.1; SD11:3.1.5.1.3.2.1; SD11:3.2.1; ST09:e3:B->B |
| UC09-E02 | FR01-AC03 | AD10:N4; AD10:N6; AD10:N8; AD11:N6; AD11:N7; SD10:3.1.2.1.3; SD10:3.1.2.1.4.2.1; SD10:3.1.2.2.1; SD11:3.1.5.1.1; SD11:3.1.5.1.2; SD11:3.1.5.1.3.1.1; DM04:e6:DEL->EX; DM04:e7:BAK->DEL |
| UC10-M01 | FR11-AC01 | AD03:N3; SD03:1 |
| UC10-M02 | FR11-AC01 | AD03:N3; SD03:2 |
| UC10-M03 | FR11-AC02 | AD03:N3; SD03:4.1.1 |
| UC10-M04 | FR11-AC03 | AD03:N6; SD03:4.1.1 |
| UC10-A01 | FR11-AC04 | AD03:N6; AD03:N8; AD03:N9; SD03:4.1.1; SD03:6.1.1 |
| UC10-E01 | FR11-AC01 | AD03:N4; AD03:N5; SD03:3; SD03:4.2.1 |
| UC11-M01 | FR12-AC01 | AD02:N4; SD02:3.1.1; DM01:e7:Owner->PC |
| UC11-M02 | FR12-AC01 | AD02:N4; SD02:3.1.1 |
| UC11-M03 | FR12-AC02 | AD02:N5; SD02:3.1.2 |
| UC11-M04 | FR12-AC03 | AD02:N5; SD02:4 |
| UC11-A01 | FR12-AC04 | AD02:N4; AD02:N8; SD02:3.1.2; SD02:5.1.1 |
| UC11-A02 | FR12-AC05 | AD02:N9; AD02:N11; SD02:6.1.1; SD02:6.1.2.1.1; SD02:6.1.2.2.1 |
| UC11-E01 | FR12-AC01 | AD02:N7; AD02:N10; SD02:5.2.1 |

## FR AC → bước đã được mô hình hóa

| FR AC | Bước UC (đối chiếu phần tử ở bảng trên) |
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

## NFR AC → ràng buộc mô hình và kiểm chứng còn lại

Tất cả các dòng dưới đây **chưa được kiểm chứng bằng ứng dụng**. NFR không phải mọi thứ đều thể hiện được bằng UML. Các mục không có diagram cần kiểm tra cấu hình, đo workload, đánh giá dữ liệu hoặc user study ở RP09–RP15; không coi là đã đạt chỉ vì có mapping. Các target gốc ở [measurement contract](../../docs/research/quality-measurement-contract.md) giữ nguyên.

| NFR AC | View liên quan | Nghĩa vụ kiểm chứng / giới hạn |
| --- | --- | --- |
| NFR01-AC01 | AD01, AD04, SD04, SD10, SD11, DM02 | Owner/permission guards; anonymous/two-owner/operator negative matrix still requires VQ01. |
| NFR01-AC02 | AD04, SD04 | Selected input disclosure and owner-triggered admission; inspect actual payloads/provider settings. |
| NFR01-AC03 | Non-graphical | Non-graphical VQ01: inspect encrypted transport/storage, password handling and secret placement. |
| NFR01-AC04 | AD09, SD09 | No evidence/narrative in email; logs/error payload redaction still needs configuration/traffic inspection. |
| NFR01-AC05 | AD04, SD04 | Block incompatible declared provider boundary; verify actual selected provider terms/settings before enabling personal input. |
| NFR02-AC01 | DM01, DM02 | Identity/revision/method/source provenance; verify persisted traces and rendered rationale. |
| NFR02-AC02 | AD04, SD04, DM02 | Validate permitted cited span references; citation fixtures still needed. |
| NFR02-AC03 | AD05, SD05 | Conditions/basis/limits remain readable; inspect actual UI and outputs. |
| NFR02-AC04 | DM02 | Non-graphical VQ02: inspect provenance/audit payloads, diagnostic minimization and no reliance on hidden chain-of-thought. |
| NFR03-AC01 | AD06, AD07, SD06, SD07 | Manual/return workflows preserve saved work; inject failures in application tests. |
| NFR03-AC02 | AD04, SD04, ST03 | Acknowledgement and end-to-end deadline modeled; instrument ≤2s/≤120s under approved workload. |
| NFR03-AC03 | ST03, SD04 | Terminal retry is a new run with bounded admission; verify no duplicate uncontrolled paid work. |
| NFR03-AC04 | ST03, ST09, SD11 | Cancellation/deletion/late-result guard; race tests required. |
| NFR03-AC05 | AD09, SD09, ST07, ST08 | Preference/target checks and handoff ≤5min; verify wall-clock timing, not inbox delivery. |
| NFR04-AC01 | AD03, ST05 | Revision invalidates affected currentness; verify actual dependency paths. |
| NFR04-AC02 | DM02, ST05 | Input-version scope and stale labeling; test unrelated context does not over-invalidate. |
| NFR04-AC03 | SD07, ST05 | Method change is not skill growth; verify comparable and incomparable snapshot pairs. |
| NFR04-AC04 | AD11, SD11, ST09 | Deletion marker and restore checks; replay race/restore tests required. |
| NFR05-AC01 | Non-graphical | Non-graphical VQ05: inspect keyboard order/labels/non-color status and actual assisted tasks. |
| NFR05-AC02 | Non-graphical | Non-graphical VQ05: inspect supported browser layouts and reflow. |
| NFR05-AC03 | Non-graphical | Non-graphical VQ05: conduct the approved five-participant formative study; no participant evidence yet. |
| NFR05-AC04 | AD07, SD07 | Re-entry context is modeled; comprehension/task success/time require the approved user study. |
| NFR06-AC01 | Non-graphical | Non-graphical VQ06: measure W1 p95 response under the approved workload. |
| NFR06-AC02 | AD04, SD04, ST03 | Run bounds are modeled; ≥90% useful completion under W2 requires measurement. |
| NFR06-AC03 | AD04, SD04 | Cost/quota admission before paid work; inspect actual accounting/provider limits. |
| NFR06-AC04 | AD04, AD06, SD06 | Rejection preserves manual work; quota/excess-load tests required. |
| NFR06-AC05 | Non-graphical | Non-graphical VQ06: reconcile actual usage, billing and declared configuration; no invented cost measurements. |
| NFR07-AC01 | AD10, SD10, DM04 | Protected export/expiry; verify WL generation time, schema and contents. |
| NFR07-AC02 | AD11, SD11, ST09 | Immediate access-stop then active purge ≤24h; timed deletion checks required. |
| NFR07-AC03 | AD11, DM02, ST05 | Mixed-source/redacted derived content cannot expose deleted input; adversarial dependency fixtures required. |
| NFR07-AC04 | DM04, ST09 | Backup ≤7day retention and current deletion-marker replay; inspect actual backup policy. |
| NFR07-AC05 | AD11, SD11, ST09 | Restore remains closed until checks; perform WL drill measuring RPO/RTO, not a diagram assertion. |
| NFR08-AC01 | AD04, SD04, AD08, SD08 | Permission/validation boundaries modeled; inspect enforcement independent of model output. |
| NFR08-AC02 | Non-graphical | Non-graphical VQ08: run the same business cases with a controlled inference substitute and selected live integration; no second paid provider required. |
| NFR08-AC03 | AD08, ST06, DM01 | New catalog versions preserve prior definitions; migration/version tests required. |
| NFR08-AC04 | Non-graphical | Non-graphical VQ08: reproduce the application in a clean declared environment. Reproducing these document images is not this application test. |
| NFR09-AC01 | AD04, SD04, AD06 | Validate cited refs and proposal resources; evaluate exact citation/source validity. |
| NFR09-AC02 | Non-graphical | Non-graphical VQ09: mapping precision/recall on frozen independently labeled QE data. |
| NFR09-AC03 | SD05, ST05 | Support categories/currentness separated; macro-F1 needs ground truth and executed evaluation. |
| NFR09-AC04 | AD06, SD06 | Action task/output/basis represented; approved 16/20 useful-action target requires held-out review. |
| NFR09-AC05 | Non-graphical | Non-graphical VQ09: independent annotation protocol, frozen split and disagreement handling. |
| NFR09-AC06 | SD07, ST05 | Comparable method/reuse scope explicit; held-out quality and invalidation evaluation still unrun. |
