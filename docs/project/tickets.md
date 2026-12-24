---
type: "Project Plan"
title: "Backend tickets"
description: "Backend work split into tickets by milestone, with dependencies, open decisions and acceptance criteria."
tags: ["planning", "backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-23T13:02:09+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "RP04", "resource": "/report/research/rp04-functional-requirements.md", "title": "Functional requirements"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}, {"id": "RP13", "resource": "/report/research/rp13-rp16-handoff.md", "title": "Stack, test and deployment handoff"}, {"id": "MAP", "resource": "/docs/backend/domain-map.md", "title": "Endpoint inventory"}, {"id": "PENDING", "resource": "/contracts/PENDING.md", "title": "Unwritten contracts and open points"}]
---

# Ticket backend Eterate

File này để Nam theo dõi việc backend. Phần frontend của Khánh không rã ở đây, chỉ ghi chỗ backend phải chờ. Thứ tự và cỡ ticket là đề xuất, chưa phải lịch đã chốt.

**Cách dùng:** đổi cột "Trạng thái" trong bảng khi làm: `Chưa làm` → `Đang làm` → `Xong`. Chỉ bắt đầu ticket khi mọi mục ở cột "Chờ" đã xong. Cỡ: S nhỏ, M vừa, L lớn (nên tách nhiều PR).

**Làm tiếp ngay:** BE-03 → BE-04 → BE-05. Song song, Nam review DEC-1, DEC-2 và DEC-3.

## Feature và ticket tương ứng

| Feature | FR | Ticket |
| --- | --- | --- |
| Tài khoản, phiên, khôi phục | FR01 | BE-14, BE-15, BE-16 |
| Xuất và xóa dữ liệu | FR01, FR04 | BE-37, BE-38, BE-39 |
| Mục tiêu và bối cảnh | FR02 | BE-04 |
| Tra cứu bộ tiêu chí chung | FR03 | BE-03 |
| Minh chứng, tự phản ánh, ý kiến bên ngoài | FR04, FR11 | BE-05 |
| Đối sánh minh chứng với tiêu chí (mapping) | FR05 | BE-21, BE-22 |
| Nhận định kỹ năng bằng AI, phản biện | FR06 | BE-06, BE-07, KH-01, BE-08, BE-12 |
| Khoảng trống và ưu tiên | FR07 | BE-09, BE-10, BE-20 |
| Kế hoạch và các bước | FR08 | BE-11, BE-17, BE-18, BE-19, BE-23 |
| Rà soát và lịch sử | FR09 | BE-26, BE-27 |
| Phản hồi gợi ý | FR10 | BE-24 |
| Tiêu chí cá nhân | FR12 | BE-29, BE-30 |
| Nhắc rà soát | FR13 | BE-34, BE-35, BE-36 |
| Vận hành catalog (operator) | FR15 | BE-31, BE-32, BE-33 |
| Quay lại sau gián đoạn | FR16 | BE-25, BE-28 |

FR14 (tự động import) đã bị loại khỏi phạm vi, không làm.

## Quyết định cần chốt

Chi tiết và đề xuất nằm ở [PENDING](../../contracts/PENDING.md). Chốt xong thì ghi lại quyết định và cập nhật PENDING.

| Mã | Cần chốt | Ai | Ảnh hưởng | Trạng thái |
| --- | --- | --- | --- | --- |
| DEC-1 | Đăng nhập, Bearer token, `WWW-Authenticate` | Nam + Khánh | **Chặn** BE-14 | [D36](../decisions/d36.md) · Khánh đã chọn, chờ Nam |
| DEC-2 | Mapping gắn vào điều kiện hay cả tiêu chí | Nam + Khánh | **Chặn** BE-21 | [D37](../decisions/d37.md) · Khánh đã chọn, chờ Nam |
| DEC-3 | Một lượt nhận định nhiều tiêu chí thì trả gì | Nam + Khánh | **Chặn** BE-07, nằm trong lát cắt đầu | [Bản nháp](../../contracts/uc03-assessments/README.md) chờ Nam review |
| DEC-4 | Lưu bước là thêm hay thay | Khánh | BE-11 | [D35](../decisions/d35.md) · Thêm bước mới |
| DEC-5 | Loại minh chứng: có thêm "Đoạn mã", "Tài liệu" không | Khánh | BE-05 | [D35](../decisions/d35.md) · Giữ loại theo FR04 |
| DEC-6 | Khánh review 29 API đề xuất 0.1.0 và các giả định nhỏ | Khánh | Có thể đổi mọi ticket dùng contract 0.1.0 | Chưa chốt |
| DEC-7 | Giữ thêm bước thủ công và kết quả độc lập | Nam + Khánh | BE-11, BE-18 | [D38](../decisions/d38.md) · Chờ Nam |
| DEC-8 | `observed_unmet` có trong contract UC04 nhưng RP11 không tạo ra được | Nam + Khánh | **Chặn** BE-09 | Chưa chốt |
| DEC-9 | Nhà cung cấp email và cách đối soát khi gửi không rõ kết quả | Nam + Khánh | **Chặn** BE-15 (xác minh email), BE-16, BE-36 | Chưa chốt |
| DEC-10 | Cách lưu nháp, giá trị `nextChoice`, loại sự kiện lịch sử, nghĩa của "Bỏ qua" ở D19 | Nam + Khánh | **Chặn** BE-25, BE-26, BE-27 | [D38](../decisions/d38.md) · Chờ Nam |
| DEC-11 | Checkpoint lấy khoảng thời gian nào, khi nào biến mất, có gắn bước không | Nam + Khánh | **Chặn** BE-35 | [D38](../decisions/d38.md) · Chờ Nam |
| DEC-12 | Phạm vi được xóa, xem trạng thái sau khi xóa tài khoản, nơi giữ dấu xóa ngoài bản sao lưu | Nam + Khánh | **Chặn** BE-38, BE-43 | [D38](../decisions/d38.md) · Chờ Nam |

## Bảng ticket

Cột "Contract" ghi phiên bản gốc, xem [bản review](../../contracts/README.md) cho các thay đổi gần đây. `1.0` đã chốt, `0.1` đề xuất chờ Khánh review, `Thiếu` phải viết trước khi code, `—` không cần.

### M0. Nền tảng

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-01 | Scaffold Spring Boot | — | — | M | Xong |
| BE-02 | CI chạy test cho mỗi PR | — | — | S | Chưa làm |

### M1. Lát cắt đầu tiên với AI giả lập

Mục tiêu → minh chứng → nhận định → khoảng trống → lưu một bước. Đây là phần nên demo được sớm nhất.

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-03 | Bảng tiêu chí và danh sách đã công bố | 0.1 | BE-01 | M | Chưa làm |
| BE-04 | Mục tiêu | 0.1 | BE-03 | L | Chưa làm |
| BE-05 | Minh chứng và ý kiến bên ngoài | 0.1 | BE-04 | M | Chưa làm |
| BE-06 | Tạo và xem lượt phân tích, bảng `job` | 1.0 | BE-05 | L | Chưa làm |
| BE-07 | Lưu và đọc nhận định | 0.1 (DEC-3) | BE-06, DEC-3 | L | Chưa làm |
| KH-01 | Worker xử lý lượt phân tích với AI giả lập (Khánh) | 1.0 | BE-06, BE-07 | L | Chưa làm |
| BE-08 | Hủy lượt phân tích | 0.1 | BE-06 | S | Chưa làm |
| BE-09 | Đọc khoảng trống | 1.0 | BE-07, DEC-8 | M | Chưa làm |
| BE-10 | Chọn ưu tiên | 1.0 | BE-09 | M | Chưa làm |
| BE-11 | Lưu bước vào kế hoạch và đọc danh sách bước | 1.0 và 0.1 | BE-10 | L | Chưa làm |
| BE-12 | Phản biện nhận định | 1.0 | BE-07 | S | Chưa làm |
| BE-13 | Test đầu-cuối của lát cắt | — | KH-01, BE-08, BE-11, BE-12 | M | Chưa làm |

### M2. Tài khoản

Làm song song với M1 ngay khi chốt DEC-1. Trước đó test đăng nhập giả qua `CurrentUser`, nhưng frontend chưa ghép thật được.

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-14 | Viết contract auth và security scheme chung | 0.1 (review) | DEC-1 | S | Chờ Nam review |
| BE-15 | Đăng ký, đăng nhập, đăng xuất, xác minh email, quyền | 0.1 (review) | BE-14, DEC-9 (email) | L | Chưa làm |
| BE-16 | Khôi phục truy cập | 0.1 (review) | BE-15, DEC-9 | M | Chưa làm |

### M3. Kế hoạch và các bước

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-17 | Sửa bước | 0.1 | BE-11 | M | Chưa làm |
| BE-18 | Đổi trạng thái bước và ghi kết quả | 0.1 | BE-11 | M | Chưa làm |
| BE-19 | Đổi thứ tự và tách bước | Thiếu | BE-17 | M | Chưa làm |
| BE-20 | Sắp xếp thứ tự ưu tiên | Thiếu | BE-10 | M | Chưa làm |

### M4. Mapping

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-21 | Lượt chạy mapping và đọc đề xuất | 0.1 (review) | BE-06, DEC-2 | L | Chưa làm |
| BE-22 | Xác nhận, sửa, từ chối đề xuất | 0.1 (review) | BE-21, BE-07 | M | Chưa làm |

### M5. Gợi ý bước và phản hồi

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-23 | Lượt chạy gợi ý kế hoạch và đọc gợi ý | Thiếu | BE-11, KH-01 | L | Chưa làm |
| BE-24 | Gửi, sửa, gỡ phản hồi | 0.1 (review) | BE-23 | S | Chưa làm |

### M6. Rà soát và quay lại

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-25 | Lưu và đọc bản nháp | Thiếu | BE-18, DEC-10 | S | Chưa làm |
| BE-26 | Ghi rà soát | 0.1 (review) | BE-18, DEC-10 | M | Chưa làm |
| BE-27 | Lịch sử mục tiêu | 0.1 (review) | BE-26, DEC-10 | M | Chưa làm |
| BE-28 | Tiếp tục công việc | 0.1 (review) | BE-25, BE-26 | M | Chưa làm |

### M7. Tiêu chí cá nhân và catalog

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-29 | Tạo và xem phiên bản tiêu chí cá nhân | 0.1 | BE-04 | M | Chưa làm |
| BE-30 | Danh sách và lưu trữ tiêu chí cá nhân | Thiếu | BE-29 | S | Chưa làm |
| BE-31 | Operator soạn bản nháp | 0.1 | BE-03 | M | Chưa làm |
| BE-32 | Operator rà soát, công bố, ngừng dùng | 0.1 | BE-31 | M | Chưa làm |
| BE-33 | Operator đọc lại bản nháp và lịch sử công bố | Thiếu | BE-31 | S | Chưa làm |

### M8. Nhắc rà soát

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-34 | Đọc và lưu lịch nhắc | 0.1 | BE-04 | M | Chưa làm |
| BE-35 | Checkpoint trong ứng dụng | 0.1 (review) | BE-34, DEC-11 | S | Chưa làm |
| BE-36 | Gửi email nhắc và xem trạng thái gửi | 0.1 | BE-06, BE-15, BE-34, DEC-9 | L | Chưa làm |

### M9. Xuất và xóa dữ liệu

Làm sau khi các bảng dữ liệu riêng tư đã ổn định, vì cả hai phải đi qua mọi bảng đó.

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-37 | Xuất dữ liệu | 0.1 | BE-06, BE-22, BE-24, BE-26 | L | Chưa làm |
| BE-38 | Xem trước và yêu cầu xóa, chặn đọc ngay | 0.1 (review) | BE-15, BE-36, BE-37, DEC-12 | L | Chưa làm |
| BE-39 | Dọn dữ liệu trong 24 giờ và xem trạng thái | 0.1 (review) | BE-38 | L | Chưa làm |

### M10. AI thật, triển khai và đo

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-40 | Nối AI thật và giới hạn chi phí (cùng Khánh) | — | BE-13 | L | Chưa làm |
| BE-41 | Đánh giá model trên bộ ca đã đóng băng (cùng Khánh) | — | BE-22, BE-23, BE-40 | L | Chưa làm |
| BE-42 | Triển khai Render và Neon | — | BE-13, BE-15 | M | Chưa làm |
| BE-43 | Sao lưu và diễn tập phục hồi | — | BE-39, BE-42, DEC-12 | M | Chưa làm |
| BE-44 | Đo tải W1 và W2 | — | BE-40, BE-42 | M | Chưa làm |

## Chi tiết ticket

Mọi ticket API đều phải qua [danh sách kiểm tra của một slice](../backend/api-slice.md): đúng contract, người khác nhận `404`, gửi lại không tạo trùng, `./mvnw verify` qua. Phần dưới chỉ ghi điều riêng của từng ticket. AC là phần backend phải đáp ứng; nhiều AC còn phần giao diện của Khánh.

### M0

**BE-01. Scaffold.** Đã merge ở [PR 1](https://github.com/dkhanh25/capstone/pull/1): xử lý lỗi, idempotency, entity gốc, test.

**BE-02. CI.** Việc đề xuất thêm, docs chưa yêu cầu.
- GitHub Actions chạy build và test cho mỗi PR vào `main`.
- Runner Linux: gọi `sh mvnw verify`, vì `mvnw` chưa có quyền thực thi.

### M1

**BE-03. Bảng tiêu chí và danh sách đã công bố.** Contract [uc07-catalog](../../contracts/uc07-catalog/README.md).
- API: `GET /catalog/criteria`
- Bảng tiêu chí, phiên bản, điều kiện, nguồn. Chỉ trả bản đã công bố.
- Nạp SWE-TST-02 (R1–R3) làm dữ liệu dev/test. Nội dung này chưa được rà soát thật, không ghi là đã duyệt.
- AC: FR03-AC01, FR03-AC02, FR03-AC04

**BE-04. Mục tiêu.** Contract [uc01-goals](../../contracts/uc01-goals/README.md).
- API: `POST /goals`, `GET /goals`, `GET /goals/{id}`, `PATCH /goals/{id}`, `POST /goals/{id}/transitions`
- Đây là bảng riêng tư đầu tiên, nên tạo luôn bảng `account` tối thiểu để có khóa chủ sở hữu.
- Sửa thì thêm phiên bản, đổi trạng thái thì không. Làm mẫu phân trang và `If-Match` cho các ticket sau.
- AC: FR02-AC01, FR02-AC02, FR02-AC03, FR02-AC04, FR02-AC05, FR02-AC06, FR02-AC07, FR03-AC03, FR16-AC06

**BE-05. Minh chứng và ý kiến bên ngoài.** Contract [uc02-evidence](../../contracts/uc02-evidence/README.md).
- API: `GET /goals/{id}/evidence`, `POST /goals/{id}/evidence`, `GET /evidence/{id}/revisions`, `PATCH /evidence/{id}`
- Lưu link nhưng không bao giờ tải nội dung link. Phần thiếu để trống, không tự điền.
- AC: FR04-AC01, FR04-AC02, FR04-AC03, FR04-AC06, FR11-AC01, FR11-AC02, FR11-AC03, FR11-AC04

**BE-06. Tạo và xem lượt phân tích.** Contract [assessment](../../contracts/assessment/README.md), hướng dẫn [jobs](../backend/jobs.md).
- API: `POST /goals/{id}/inference-runs`, `GET /inference-runs/{id}`
- Bảng lượt chạy, đầu vào đã ghim, `job` và ngân sách. Tạo tất cả trong một giao dịch.
- Quá hạn 120 giây thì đọc ra `failed/timed_out`, kể cả khi worker chưa ghi.
- Chốt với Khánh cách nhận và hoàn tất job trước khi merge.
- AC: FR04-AC04

**BE-07. Lưu và đọc nhận định.** [Bản nháp](../../contracts/uc03-assessments/README.md) chờ thống nhất DEC-3.
- API: `GET /goals/{id}/assessments`
- Kết quả từng điều kiện, trích dẫn, phương pháp, mức hỗ trợ tách khỏi độ mới.
- Mỗi mục tiêu và tiêu chí chỉ có một nhận định hiện hành. Sửa mục tiêu hoặc minh chứng làm nhận định cũ hết hiệu lực trong cùng giao dịch.
- AC: FR06-AC01, FR06-AC02, FR06-AC04, FR06-AC05, FR09-AC02

**KH-01. Worker với AI giả lập.** Khánh làm, Nam review phần chạm bảng `job`.
- Nhận job, giữ lượt, gọi AI giả lập, kiểm tra đầu ra, ghi kết quả tối đa một lần.
- Chạy đúng các tình huống worker trong [fixture](../../contracts/assessment/fixture.json).
- AC: FR05-AC02, FR05-AC05, FR06-AC03

**BE-08. Hủy lượt phân tích.** Contract [uc03-cancel](../../contracts/uc03-cancel/README.md).
- API: `POST /inference-runs/{id}/cancel`
- Hủy và hoàn tất tranh cùng một dòng, bên commit trước thắng. Test cạnh tranh.

**BE-09. Đọc khoảng trống.** Contract [uc04](../../contracts/uc04/README.md).
- API: `GET /assessments/{id}/gaps`
- `gapId` ổn định cho mỗi điều kiện trong một nhận định. Thiếu minh chứng không được diễn đạt là thiếu năng lực.
- AC: FR07-AC01, FR07-AC02, FR07-AC04, FR07-AC05

**BE-10. Chọn ưu tiên.** Contract [uc04](../../contracts/uc04/README.md).
- API: `POST /goals/{id}/priorities`
- Hai tab cùng chọn: một thành công, một nhận `409 priority_changed`.
- AC: FR07-AC03 (phần chọn; phần sắp xếp ở BE-20)

**BE-11. Lưu bước và đọc danh sách bước.** Contract [uc04](../../contracts/uc04/README.md) và [uc05-actions](../../contracts/uc05-actions/README.md).
- API: `POST /goals/{id}/plan-revisions`, `GET /goals/{id}/actions`, [thêm bước thủ công](../../contracts/uc05-progress/README.md)
- Bước thủ công (`priorityId: null`) phải chạy được khi không có AI hay nhận định. Có thể làm nhánh này trước.
- AC: FR08-AC02 (phần tạo thủ công), FR08-AC06

**BE-12. Phản biện nhận định.** Contract [uc03-dispute](../../contracts/uc03-dispute/README.md).
- API: `POST /assessments/{id}/disputes`
- Không sửa nhận định gốc. Nội dung phản biện không vào log.
- AC: FR06-AC06

**BE-13. Test đầu-cuối của lát cắt.**
- Luồng chính đi từ tạo mục tiêu tới lưu bước.
- Bốn ca bắt buộc: restart giữa job, minh chứng có phiên bản mới giữa lượt chạy, AI timeout, người khác truy cập nhận `404`.

### M2

**BE-14. Contract auth.** Nam review [8 API tài khoản](../../contracts/uc00-accounts/README.md) và Bearer trong mọi contract.

**BE-15. Đăng ký, đăng nhập, đăng xuất.**
- API: `POST /accounts`, `POST /sessions`, `GET /sessions/current`, `DELETE /sessions/current`, `POST /email-verifications`, `POST /email-verifications/{id}/confirm`
- Đăng xuất thu hồi phiên ngay. Kiểm tra token, giới hạn 30 phút không hoạt động và 24 giờ tuyệt đối.
- Quyền operator tách khỏi quyền xem dữ liệu cá nhân.
- AC: FR01-AC01, FR01-AC02

**BE-16. Khôi phục truy cập.** Link dùng một lần trong 15 phút. Đổi mật khẩu xong thu hồi mọi token.
- API: `POST /recoveries`, `POST /recoveries/{id}/confirm`
- Trả lời giống nhau dù email có tồn tại hay không. Mã hết hạn hoặc dùng lại bị từ chối. Giới hạn số lần gọi.
- AC: FR01-AC01 (phần lấy lại quyền truy cập)

### M3

**BE-17. Sửa bước.** Contract [uc05-actions](../../contracts/uc05-actions/README.md).
- API: `PATCH /actions/{id}`
- Sửa bước tạo phiên bản kế hoạch mới. Bản cũ hơn nhận `412`.
- AC: FR08-AC02 (phần sửa)

**BE-18. Đổi trạng thái bước.** Contract [uc05-actions](../../contracts/uc05-actions/README.md).
- API: `POST /actions/{id}/transitions`, `POST /actions/{id}/results` (ghi kết quả riêng, giữ nguyên trạng thái)
- Hoàn thành phải lưu kết quả trong cùng giao dịch, không đổi nhận định. Tạm dừng nhớ trạng thái trước đó. Mở lại giữ kết quả cũ.
- AC: FR08-AC04, FR09-AC04, FR16-AC03

**BE-19. Đổi thứ tự và tách bước.** API mới, chưa có trong RP10. Xem màn D34.02–06.
- AC: FR08-AC02 (phần sắp lại, chia nhỏ)

**BE-20. Sắp xếp ưu tiên.** API mới, chưa có trong RP10. Contract UC04 hiện chỉ giữ một ưu tiên. Xem màn D33.01–05.
- AC: FR07-AC03 (phần sắp xếp)

### M4

**BE-21. Lượt chạy mapping và đọc đề xuất.**
- Mở rộng `POST /goals/{id}/inference-runs` với `taskKind: mapping`, đọc [đề xuất theo điều kiện](../../contracts/uc03-mapping/README.md) qua `GET /inference-runs/{id}/mapping-proposals`. Cần Khánh thêm phần xử lý trong worker.
- Đoạn trích phải khớp đúng phiên bản minh chứng.
- AC: FR05-AC01

**BE-22. Quyết định mapping.**
- API: `POST /mapping-proposals/{id}/decisions`
- Quyết định là bản ghi riêng, không sửa đề xuất. Mapping bị từ chối không được dùng làm căn cứ.
- AC: FR05-AC03, FR05-AC04

### M5

**BE-23. Gợi ý kế hoạch.**
- Lượt chạy tạo gợi ý và API đọc gợi ý, cả hai chưa có contract. Cần Khánh thêm phần xử lý trong worker.
- Gợi ý không tự ghi đè kế hoạch. Không bịa link học tập.
- AC: FR08-AC01, FR08-AC03, FR08-AC05

**BE-24. Phản hồi gợi ý.**
- API: `POST /suggestions/{id}/feedback`, [ghi phiên bản phản hồi hoặc gỡ](../../contracts/uc05-progress/README.md).
- AC: FR10-AC01, FR10-AC02, FR10-AC03, FR10-AC04

### M6

**BE-25. Bản nháp.** API mới, chưa có trong RP10. Xem màn D04.02, D24.
- AC: FR09-AC05, FR16-AC02

**BE-26. Ghi rà soát.** [UC06](../../contracts/uc06-reviews/README.md) dùng chung với BE-27, BE-28.
- API: `POST /goals/{id}/reviews`
- Nhận được cả khi chưa làm gì hoặc bị chặn, không bắt nộp minh chứng mới.
- AC: FR09-AC01

**BE-27. Lịch sử.**
- API: `GET /goals/{id}/history`
- Khi tiêu chí hoặc phương pháp đã đổi thì cảnh báo không so sánh được, không tính chênh lệch năng lực.
- AC: FR09-AC03, FR09-AC06

**BE-28. Tiếp tục công việc.**
- API: `GET /goals/{id}/resume`
- Trả bước đang làm, bản nháp và rà soát gần nhất. Vẫn dùng được khi AI lỗi.
- AC: FR16-AC01, FR16-AC04, FR16-AC05

### M7

**BE-29. Tiêu chí cá nhân.** Contract [uc11-personal-criteria](../../contracts/uc11-personal-criteria/README.md).
- API: `POST /personal-criteria`, `POST /personal-criteria/{id}/versions`, `GET /personal-criteria/{id}/versions`
- AC: FR03-AC05, FR12-AC01, FR12-AC02, FR12-AC03, FR12-AC04

**BE-30. Danh sách và lưu trữ tiêu chí cá nhân.** API mới, chưa có trong RP10. Màn chọn tiêu chí D14.05 cần danh sách này.
- AC: FR12-AC05

**BE-31. Operator soạn bản nháp.** Contract [uc07-catalog](../../contracts/uc07-catalog/README.md).
- API: `POST /catalog/criteria`, `POST /catalog/criteria/{id}/versions`, `PATCH /catalog/versions/{id}`
- Chạy test được bằng quyền giả; dùng thật cần BE-15.
- AC: FR15-AC01, FR15-AC04, FR15-AC06

**BE-32. Rà soát, công bố, ngừng dùng.** Contract [uc07-catalog](../../contracts/uc07-catalog/README.md).
- API: `POST /catalog/versions/{id}/reviews`, `POST /catalog/versions/{id}/publish`, `POST /catalog/versions/{id}/retire`
- Sửa bản nháp làm mất hiệu lực lần rà soát trước. Bản đã công bố không sửa được.
- AC: FR15-AC02, FR15-AC03, FR15-AC05

**BE-33. Đọc lại bản nháp.** API mới, chưa có trong RP10. Thiếu nó thì operator tải lại trang sẽ không mở lại được bản đang soạn.

### M8

**BE-34. Lịch nhắc.** Contract [uc08a-reminders](../../contracts/uc08a-reminders/README.md).
- API: `GET /goals/{id}/reminder`, `PUT /goals/{id}/reminder`
- Lưu cả giờ địa phương và múi giờ. Email tắt cho tới khi người dùng bật.
- AC: FR13-AC01, FR13-AC02

**BE-35. Checkpoint trong ứng dụng.** [UC08a](../../contracts/uc08a-checkpoints/README.md).
- API: `GET /checkpoints`
- AC: FR13-AC06

**BE-36. Gửi email nhắc.** Contract [uc08a-reminders](../../contracts/uc08a-reminders/README.md).
- API: `GET /reminders/{id}/deliveries`
- Kiểm tra lại lựa chọn và lịch ngay trước khi gửi. Kết quả không rõ thì không tự gửi lại. App ngủ dậy thì bỏ lời nhắc đã hết hạn.
- Email không chứa minh chứng hay nhận định.
- AC: FR13-AC03, FR13-AC04, FR13-AC05

### M9

**BE-37. Xuất dữ liệu.** Contract [uc09-exports](../../contracts/uc09-exports/README.md).
- API: `POST /exports`, `GET /exports/{id}`, `GET /exports/{id}/download`
- Phải mô tả cấu trúc file trước, contract hiện chưa có phần này.
- AC: FR01-AC03

**BE-38. Yêu cầu xóa.** [UC09](../../contracts/uc09-deletions/README.md) dùng chung với BE-39.
- API: `POST /deletion-previews`, `POST /deletion-requests`
- Trả lời xong là chặn đọc ngay, gồm file xuất, email và lượt AI đang chạy.
- AC: FR01-AC04, FR04-AC05

**BE-39. Dọn dữ liệu.**
- API: `GET /deletion-requests/{id}`
- Xóa thật trong 24 giờ, gồm cả nội dung suy ra từ minh chứng đã xóa. Chỉ giữ ID và phạm vi.
- AC: FR01-AC05

### M10

**BE-40. Nối AI thật.** Khánh lead phần inference.
- Mặc định vẫn là AI giả lập. Không có giới hạn chi phí thì không cho chạy bản trả phí.
- Dùng dữ liệu tổng hợp cho tới khi ghi rõ chính sách lưu dữ liệu của nhà cung cấp. NFR: NFR01, NFR06, NFR08.

**BE-41. Đánh giá model.** Theo ngưỡng [NFR09](../requirements/quality/nfr09.md): precision ≥ 0,85, recall ≥ 0,70, macro-F1 ≥ 0,75, 16/20 ca kế hoạch. Chọn model chính và dự phòng từ kết quả này.

**BE-42. Triển khai.** Render Free và Neon Free, app và API chung origin. Migration dùng URL trực tiếp của Neon, không dùng URL pooler. Máy build là Linux nên lưu ý `sh mvnw`.

**BE-43. Sao lưu và phục hồi.** `pg_dump` mã hóa, giữ tối đa 7 ngày. Khi phục hồi phải áp lại dấu xóa trước khi mở app. Mục tiêu RPO 24 giờ, RTO 4 giờ theo [NFR07](../requirements/quality/nfr07.md).

**BE-44. Đo tải.** W1 và W2 theo [hợp đồng đo](../research/quality-measurement-contract.md). Ghi số thật kèm môi trường, kể cả khi không đạt.

## Chưa thành ticket

Ba thứ UI có nhưng chưa đủ căn cứ để làm backend, xem [PENDING](../../contracts/PENDING.md):
- Sửa tên hiển thị (D11.02, D13.07): docs chưa nhắc tới hồ sơ.
- So sánh hai lần nhận định (D35.04–05): có thể làm ở UI sau BE-07.
- Tìm kiếm trong mục tiêu (D01.05): có thể lọc ở UI.
