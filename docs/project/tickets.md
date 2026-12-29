---
type: "Project Plan"
title: "Backend tickets"
description: "Backend work split into tickets by milestone, with dependencies, open decisions and acceptance criteria."
tags: ["planning", "backend"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-25T02:58:35+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "RP04", "resource": "/report/research/rp04-functional-requirements.md", "title": "Functional requirements"}, {"id": "RP10", "resource": "/report/research/rp10-data-api.md", "title": "Data and API design"}, {"id": "RP13", "resource": "/report/research/rp13-rp16-handoff.md", "title": "Stack, test and deployment handoff"}, {"id": "MAP", "resource": "/docs/backend/domain-map.md", "title": "Endpoint inventory"}, {"id": "PENDING", "resource": "/contracts/PENDING.md", "title": "Unwritten contracts and open points"}]
---

# Ticket backend Eterate

File này để Nam theo dõi việc backend. Phần frontend của Khánh không rã ở đây, chỉ ghi chỗ backend phải chờ. Thứ tự và cỡ ticket là đề xuất, chưa phải lịch đã chốt.

**Cách dùng:** đổi cột "Trạng thái" trong bảng khi làm: `Chưa làm` → `Đang làm` → `Xong`. Chỉ bắt đầu ticket khi mọi mục ở cột "Chờ" đã xong. Cỡ: S nhỏ, M vừa, L lớn (nên tách nhiều PR).

**M1 và M2 đã xong phần backend ngày 26/12**, cộng BE-31, BE-32, M3, M4, M5 ngày 28/12, M6 và M7 ngày 29/12, tức 59/69 API. BE-40 bật AI thật trên web ngày 28/12. Tiến độ theo từng FR ở [ma trận truy vết](../../report/requirement-traceability.md#tiến-độ-hiện-thực). Cách làm chung ở [plan M1](m1-plan.md).

## Thứ tự làm tiếp

Ưu tiên cao cho vòng cải tiến tiếp theo · [Rà soát trải nghiệm từ buổi luyện đến phản hồi](ux-review.md).

Cập nhật 29/12. Nhóm bảo vệ và demo ngày **05/01/2027**. BE-31, BE-32 và BE-40 đã lên web thật, AI thật đã bật. SWE-TST-01 bản 1.0 đã công bố.

**Đã đi hết luồng chính trên web thật ngày 29/12** bằng dữ liệu mẫu: mục tiêu, minh chứng, AI đánh giá, ưu tiên, thêm bước, sửa minh chứng, đánh giá lại. Lần đầu AI báo thiếu đúng một điều kiện, sau khi bổ sung thì đủ cả ba. Lần đầu mất hơn 60 giây nên hệ thống gọi thêm model dự phòng. Đối chiếu, gợi ý và sửa bước chưa thử được trên web vì màn chưa bật.

| Thiếu | Ai làm |
| --- | --- |
| Cần kiểm tra toàn bộ luồng trên web thật | Dùng `SWE-TST-01` bản 1.0 do Khánh công bố ngày 28/12. Gắn vào mục tiêu kiểm thử giá trị biên, nộp minh chứng, kiểm tra đánh giá và lưu bước tiếp theo. |

Màn hình đang hiện mã dài (ID của mục tiêu, minh chứng, tiêu chí) ở phần đánh giá và khoảng trống. Khánh nên thay bằng tên.

Các màn sửa bước, quản trị tiêu chí, tiêu chí cá nhân, rà soát, nhắc lịch, xuất và xóa dữ liệu đã có ở frontend với API giả và đang tắt. Backend làm xong ticket nào thì Khánh bật cờ tương ứng.

M3, M4, M5 có code ngày 28/12, M6 và M7 ngày 29/12. Nam chốt ngày 28/12: làm lần lượt theo milestone, không lấy ngày bảo vệ làm rào cản. Thứ tự đề xuất:

1. Khánh rà soát và công bố bốn tiêu chí còn lại ([RP18](../../report/research/rp18-catalog-criteria.md), [lệnh công bố](../../catalog/README.md#review-and-publish)).
2. M8, M9, rồi BE-41, BE-43, BE-44.
3. Đổi email gửi thư sang tài khoản Google riêng của Eterate, lúc nào tiện cũng được.

## Feature và ticket tương ứng

| Feature | FR | Ticket |
| --- | --- | --- |
| Tài khoản, phiên, khôi phục | FR01 | BE-14, BE-46, BE-15, BE-16, BE-47 |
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

Khác biệt, khuyến nghị và từng điểm nhỏ còn mở nằm ở [file theo dõi](dec-review.md). Chênh lệch UI nằm ở [PENDING](../../contracts/PENDING.md).

| Mã | Cần chốt | Ảnh hưởng | Trạng thái |
| --- | --- | --- | --- |
| DEC-1 | Đăng nhập, Bearer token, `WWW-Authenticate` | BE-14 | Đã chốt ([D36](../decisions/d36.md), [D39](../decisions/d39.md)) |
| DEC-2 | Mapping gắn theo từng điều kiện | BE-21 | Đã chốt ([D37](../decisions/d37.md), [D39](../decisions/d39.md)) |
| DEC-3 | Một nhận định chứa nhiều tiêu chí | BE-07 | Đã chốt ([D39](../decisions/d39.md)) |
| DEC-4 | Lưu bước là thêm bước mới | BE-11 | Đã chốt ([D35](../decisions/d35.md)) |
| DEC-5 | Giữ loại minh chứng theo FR04 | BE-05 | Đã chốt ([D35](../decisions/d35.md)) |
| DEC-6 | 8 chỗ UI khác contract và 7 giả định nhỏ | Có thể đổi BE-04, BE-05, BE-17, BE-18, BE-29, BE-31, BE-34 | Đã chốt theo contract ([D39](../decisions/d39.md)) |
| DEC-7 | Giữ thêm bước thủ công và ghi kết quả riêng | BE-11, BE-18 | Đã chốt ([D38](../decisions/d38.md), [D39](../decisions/d39.md)) |
| DEC-8 | `observed_unmet` chưa có nguồn tạo ra | BE-09 | Đã chốt: giữ, thêm `unmet` ([D39](../decisions/d39.md)) |
| DEC-9 | Nhà cung cấp email và cách đối soát | BE-47 | Đã chốt: Gmail cho demo ([D39](../decisions/d39.md)) |
| DEC-10 | Rà soát, lịch sử, `nextChoice`, bản nháp | BE-25 đến BE-28 | Đã chốt ([D38](../decisions/d38.md), [D39](../decisions/d39.md)). Nháp lưu trên máy chủ, Nam chốt 29/12 |
| DEC-11 | Khoảng thời gian và điều kiện ẩn checkpoint | BE-35 | Đã chốt ([D38](../decisions/d38.md), [D39](../decisions/d39.md)) |
| DEC-12 | Phạm vi xóa, biên nhận, nơi giữ dấu xóa | BE-38, BE-43 | Đã chốt ([D38](../decisions/d38.md), [D39](../decisions/d39.md)) |
| DEC-13 | Ai rà soát năm tiêu chí ở RP18 để công bố | Công bố thật | Nam chốt 28/12: Khánh rà soát. Đang chờ Khánh |
| DEC-14 | Chỉ xếp các khoảng trống, mục đầu là ưu tiên hiện tại | BE-20 | Đã chốt ([D39](../decisions/d39.md)) |
| DEC-15 | Có API sửa tên hiển thị | BE-15 | Đã chốt: có ([D39](../decisions/d39.md)) |
| DEC-16 | Thêm `errors` vào 8 contract có `422` | BE-06 và các ticket dùng 8 contract đó | Đã chốt ([D39](../decisions/d39.md)) |
| DEC-17 | Model AI cho buổi bảo vệ | BE-40 | Nam chốt 28/12: DeepSeek V4.1 Flash, dự phòng Helium. Cần báo Khánh |
| DEC-19 | Cách tách bước, đổi thứ tự và xếp ưu tiên trong bốn API mới của M3 | Có thể đổi BE-19, BE-20 | Trợ lý chọn theo D33, D34 và DEC-14. Chờ Nam và Khánh xem |
| DEC-20 | Cách đối chiếu minh chứng, gồm chia theo câu và dữ liệu gửi cho bước nhận định | BE-21, BE-22 | Nam chốt 28/12 ([RP19](../../report/research/rp19-mapping-instruction.md)). Cần báo Khánh |
| DEC-21 | Cách AI gợi ý bước: không cho sẵn đáp án, phạm vi, phản hồi và nguồn tài liệu | BE-23, BE-24 | Nam chốt 28/12 ([RP20](../../report/research/rp20-next-step-instruction.md#8-nam-đã-chốt-28122026)). Cần báo Khánh |
| DEC-22 | Lưu trữ tiêu chí cá nhân không hoàn tác được, giới hạn độ dài, cách đọc lại bản nháp và lịch sử catalog | Có thể đổi BE-30, BE-33 | Trợ lý chọn theo FR12, FR15. Chờ Nam và Khánh xem |
| DEC-23 | Nối lần sửa kế hoạch với tổng kết, cách gợi ý việc tiếp theo, cách so sánh hai lần đánh giá, nháp ghi sau đè nháp trước | Có thể đổi BE-25, BE-27, BE-28 | Trợ lý chọn theo FR09, FR16. Chờ Nam và Khánh xem |
| DEC-18 | App chạy trên Oracle, PostgreSQL ở Neon Free | BE-06, BE-42, BE-47 | Đã chốt ([D40](../decisions/d40.md)), cần báo Khánh |

## Bảng ticket

Cột "Contract": `Có` đã có OpenAPI và fixture, hướng đã duyệt, `Thiếu` phải viết trước khi code, `—` không cần. Xem [danh mục 69 API](../../contracts/README.md).

### M0. Nền tảng

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-01 | Scaffold Spring Boot | — | — | M | Xong |
| BE-45 | Khớp scaffold với contract mới (sửa test đang hỏng) | Có | BE-01 | S | Xong |
| BE-02 | CI chạy test cho mỗi PR | — | BE-45 | S | Xong |

### M1. Lát cắt đầu tiên với AI giả lập

Mục tiêu → minh chứng → nhận định → khoảng trống → lưu một bước. Đây là phần nên demo được sớm nhất.

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-03 | Bảng tiêu chí và danh sách đã công bố | Có | BE-45 | M | Xong |
| BE-04 | Mục tiêu | Có | BE-03 | L | Xong |
| BE-05 | Minh chứng và ý kiến bên ngoài | Có | BE-04 | M | Xong |
| BE-06 | Tạo và xem lượt phân tích, bảng `job` | Có | BE-05 | L | Xong |
| BE-07 | Lưu và đọc nhận định | Có | BE-06 | L | Xong |
| KH-01 | Worker xử lý lượt phân tích với AI giả lập | Có | BE-06, BE-07 | L | Xong |
| BE-08 | Hủy lượt phân tích | Có | BE-06 | S | Xong |
| BE-09 | Đọc khoảng trống | Có | BE-07 | M | Xong |
| BE-10 | Chọn ưu tiên | Có | BE-09 | M | Xong |
| BE-11 | Lưu bước vào kế hoạch và đọc danh sách bước | Có | BE-10 | L | Xong |
| BE-12 | Phản biện nhận định | Có | BE-07 | S | Xong |
| BE-13 | Test đầu-cuối của lát cắt | — | KH-01, BE-08, BE-11, BE-12 | M | Xong |

### M2. Tài khoản

Backend xong ngày 26/12. Khánh đã làm các màn tương ứng.

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-14 | Viết contract auth và security scheme chung | Có | BE-01 | S | Xong |
| BE-46 | Khung gửi email và bản xem thư trên máy dev | — | BE-45 | S | Xong |
| BE-15 | Đăng ký, đăng nhập, đăng xuất, xác minh email, quyền | Có | BE-14, BE-46 | L | Xong |
| BE-16 | Khôi phục truy cập | Có | BE-15 | M | Xong |
| BE-47 | Nối nhà cung cấp email thật | — | BE-46 | S | Xong |

### M3. Kế hoạch và các bước

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-17 | Sửa bước | Có | BE-11 | M | Xong |
| BE-18 | Đổi trạng thái bước và ghi kết quả | Có | BE-11 | M | Xong |
| BE-19 | Đổi thứ tự và tách bước | Có | BE-17 | M | Xong |
| BE-20 | Sắp xếp thứ tự ưu tiên | Có | BE-10 | M | Xong |

### M4. Mapping

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-21 | Lượt chạy mapping và đọc đề xuất | Có | BE-06 | L | Xong |
| BE-22 | Xác nhận, sửa, từ chối đề xuất | Có | BE-21, BE-07 | M | Xong |

### M5. Gợi ý bước và phản hồi

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-23 | Lượt chạy gợi ý kế hoạch và đọc gợi ý | Có | BE-11, KH-01 | L | Xong |
| BE-24 | Gửi, sửa, gỡ phản hồi | Có | BE-23 | S | Xong |

### M6. Rà soát và quay lại

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-25 | Lưu và đọc bản nháp | Có | BE-18, DEC-10 | S | Xong |
| BE-26 | Ghi rà soát | Có | BE-18 | M | Xong |
| BE-27 | Lịch sử mục tiêu | Có | BE-26 | M | Xong |
| BE-28 | Tiếp tục công việc | Có | BE-25, BE-26 | M | Xong |

### M7. Tiêu chí cá nhân và catalog

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-29 | Tạo và xem phiên bản tiêu chí cá nhân | Có | BE-04 | M | Xong |
| BE-30 | Danh sách và lưu trữ tiêu chí cá nhân | Có | BE-29 | S | Xong |
| BE-31 | Operator soạn bản nháp | Có | BE-03 | M | Xong |
| BE-32 | Operator rà soát, công bố, ngừng dùng | Có | BE-31 | M | Xong |
| BE-33 | Operator đọc lại bản nháp và lịch sử công bố | Có | BE-31 | S | Xong |

**Đề xuất cho giai đoạn sau M7 — chọn tiêu chí khi tạo mục tiêu.** Từ nội dung mục tiêu, gợi ý các phiên bản đã công bố và giải thích lý do phù hợp. Người học chọn trước khi gắn. Nếu chưa có tiêu chí phù hợp, cho phép AI soạn bản nháp cá nhân gồm điều kiện quan sát được, minh chứng cần nộp và ví dụ. Người học sửa và xác nhận trước khi dùng riêng (FR12, BE-29/30). Cần thống nhất API sinh bản nháp với Nam. Công bố vào bộ chung vẫn qua rà soát FR15. Luôn cho phép lưu mục tiêu và lập kế hoạch thủ công.

### M8. Nhắc rà soát

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-34 | Đọc và lưu lịch nhắc | Có | BE-04 | M | Chưa làm |
| BE-35 | Checkpoint trong ứng dụng | Có | BE-34 | S | Chưa làm |
| BE-36 | Gửi email nhắc và xem trạng thái gửi | Có | BE-06, BE-15, BE-34, BE-47 | L | Chưa làm |

### M9. Xuất và xóa dữ liệu

Làm sau khi các bảng dữ liệu riêng tư đã ổn định, vì cả hai phải đi qua mọi bảng đó.

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-37 | Xuất dữ liệu | Có | BE-06, BE-22, BE-24, BE-26 | L | Chưa làm |
| BE-38 | Xem trước và yêu cầu xóa, chặn đọc ngay | Có | BE-15, BE-36, BE-37 | L | Chưa làm |
| BE-39 | Dọn dữ liệu trong 24 giờ và xem trạng thái | Có | BE-38 | L | Chưa làm |

### M10. AI thật, triển khai và đo

| Mã | Việc | Contract | Chờ | Cỡ | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| BE-40 | Nối AI thật và giới hạn chi phí (cùng Khánh) | — | BE-13 | L | Xong |
| BE-41 | Đánh giá model trên bộ ca đã đóng băng (cùng Khánh) | — | BE-22, BE-23, BE-40 | L | Chưa làm |
| BE-42 | Triển khai lên Oracle và Neon | — | BE-13, BE-15, BE-47 | M | Xong |
| BE-43 | Sao lưu và diễn tập phục hồi | — | BE-39, BE-42 | M | Chưa làm |
| BE-44 | Đo tải W1 và W2 | — | BE-40, BE-42 | M | Chưa làm |

## Chi tiết ticket

Mọi ticket API đều phải qua [danh sách kiểm tra của một slice](../backend/api-slice.md): đúng contract, người khác nhận `404`, gửi lại không tạo trùng, `./mvnw verify` qua. Phần dưới chỉ ghi điều riêng của từng ticket. AC là phần backend phải đáp ứng; nhiều AC còn phần giao diện của Khánh.

### M0

**BE-01. Scaffold.** Đã merge ở [PR 1](https://github.com/dkhanh25/capstone/pull/1): xử lý lỗi, idempotency, entity gốc, test.

**BE-02. CI.** Việc đề xuất thêm, docs chưa yêu cầu.
- [backend.yml](../../.github/workflows/backend.yml) chạy `sh mvnw verify` trên Linux cho mỗi PR vào `main`. Khi push lên `main`, [deploy.yml](../../.github/workflows/deploy.yml) gọi lại đúng phần test này trước khi build.
- Chỉ chạy khi `backend/`, `contracts/` hoặc workflow thay đổi, vì test backend đối chiếu trực tiếp với contract. Chỉ sửa docs thì không chạy.

**BE-45. Khớp scaffold với contract mới.** Contract ngày 24/12 đổi mã lỗi nên test `missingRoleIs403` bị hỏng.
- Đổi mã `catalog_permission_required` thành `forbidden` trong `ErrorCode`, handler và test.
- Đổi `WWW-Authenticate: Session` thành `Bearer realm="eterate"` theo [D36](../decisions/d36.md), test đúng giá trị.

### M1

**BE-03. Bảng tiêu chí và danh sách đã công bố.** Contract [uc07-catalog](../../contracts/uc07-catalog/README.md).
- API: `GET /catalog/criteria`
- Bảng tiêu chí, phiên bản, điều kiện, nguồn. Chỉ trả bản đã công bố.
- Nạp SWE-TST-02 (R1–R3) làm dữ liệu dev/test. Nội dung này chưa được rà soát thật, không ghi là đã duyệt.
- AC: FR03-AC01, FR03-AC02, FR03-AC04 (phần nguồn; vai trò `target` và `exploration` ở BE-04)

**BE-04. Mục tiêu.** Contract [uc01-goals](../../contracts/uc01-goals/README.md).
- API: `POST /goals`, `GET /goals`, `GET /goals/{id}`, `PATCH /goals/{id}`, `POST /goals/{id}/transitions`
- Đây là bảng riêng tư đầu tiên, nên tạo luôn bảng `account` tối thiểu để có khóa chủ sở hữu.
- Sửa thì thêm phiên bản, đổi trạng thái thì không. Làm mẫu phân trang và `If-Match` cho các ticket sau.
- Đánh dấu nhận định cũ khi sửa mục tiêu nằm ở BE-07.
- AC: FR02-AC01, FR02-AC02, FR02-AC03, FR02-AC04, FR02-AC05, FR02-AC06, FR02-AC07, FR03-AC03, FR16-AC06

**BE-05. Minh chứng và ý kiến bên ngoài.** Contract [uc02-evidence](../../contracts/uc02-evidence/README.md).
- API: `GET /goals/{id}/evidence`, `POST /goals/{id}/evidence`, `GET /evidence/{id}/revisions`, `PATCH /evidence/{id}`
- Lưu link nhưng không bao giờ tải nội dung link. Phần thiếu để trống, không tự điền.
- `inUse` luôn là `false` tới BE-07. Đánh dấu nhận định cũ khi sửa minh chứng cũng nằm ở BE-07.
- AC: FR04-AC01, FR04-AC02, FR04-AC03, FR04-AC06, FR11-AC01, FR11-AC02, FR11-AC03, FR11-AC04

**BE-06. Tạo và xem lượt phân tích.** Contract [assessment](../../contracts/assessment/README.md), hướng dẫn [jobs](../backend/jobs.md).
- API: `POST /goals/{id}/inference-runs`, `GET /inference-runs/{id}`
- Bảng lượt chạy, đầu vào đã ghim, `job` và ngân sách. Tạo tất cả trong một giao dịch.
- Ticket này chỉ làm `taskKind: assessment`. Nhánh `mapping` thuộc BE-21, tới lúc đó trả `422 invalid_input`.
- Chưa có worker, nên tới KH-01 mọi lượt chạy đều hết hạn sau 120 giây.
- Quá hạn 120 giây thì đọc ra `failed/timed_out`, kể cả khi worker chưa ghi.
- Không quét bảng `job` liên tục: báo worker ngay sau commit, chỉ quét dự phòng tối đa 30 phút một lần để Neon ngủ được.
- AC: FR04-AC04

**BE-07. Lưu và đọc nhận định.** Contract [uc03-assessments](../../contracts/uc03-assessments/README.md).
- API: `GET /goals/{id}/assessments`
- Lưu một nhận định chung và một dòng kết quả cho mỗi tiêu chí, có mức hỗ trợ và độ mới riêng.
- Trả kết quả từng điều kiện, trích dẫn và phương pháp. Kết quả `unmet` bắt buộc có trích dẫn và không tính là có hỗ trợ.
- Bật trường `inUse` của danh sách minh chứng.
- Mỗi mục tiêu và tiêu chí chỉ có một nhận định hiện hành. Sửa mục tiêu hoặc minh chứng làm nhận định cũ hết hiệu lực trong cùng giao dịch.
- AC: FR06-AC01, FR06-AC02, FR06-AC04, FR06-AC05, FR09-AC02

**KH-01. Worker với AI giả lập.** Nam làm, nhận từ Khánh ngày 25/12. Giữ mã cũ để không gãy liên kết.
- Nhận job, giữ lượt, gọi AI giả lập, kiểm tra đầu ra, ghi kết quả tối đa một lần.
- Chạy đúng các tình huống worker trong [fixture](../../contracts/assessment/fixture.json).
- Mỗi tiêu chí một lần gọi, các tiêu chí của một lượt chạy cùng lúc. AI bận thì chờ rồi thử lại, trả lời hỏng thì hỏi lại một lần.
- Nam đã duyệt system instruction và năm quyết định ở [RP17](../../report/research/rp17-assessment-instruction.md#7-nam-đã-quyết-25122026) ngày 25/12.
- Bản giả lập vẫn dùng ở máy dev và tự ghi rõ là giả lập.
- AC: FR05-AC02, FR05-AC05, FR06-AC03

**BE-08. Hủy lượt phân tích.** Contract [uc03-cancel](../../contracts/uc03-cancel/README.md).
- API: `POST /inference-runs/{id}/cancel`
- Hủy và hoàn tất tranh cùng một dòng, bên commit trước thắng. Test cạnh tranh.

**BE-09. Đọc khoảng trống.** Contract [uc04](../../contracts/uc04/README.md).
- API: `GET /assessments/{id}/gaps`
- `gapId` ổn định cho mỗi điều kiện trong một nhận định. Thiếu minh chứng không được diễn đạt là thiếu năng lực.
- `currentness` theo từng khoảng trống, lấy từ kết quả của tiêu chí đó. Kết quả `unmet` thành loại `observed_unmet`.
- AC: FR07-AC01, FR07-AC02, FR07-AC04, FR07-AC05

**BE-10. Chọn ưu tiên.** Contract [uc04](../../contracts/uc04/README.md).
- API: `POST /goals/{id}/priorities`
- Hai tab cùng chọn: một thành công, một nhận `409 priority_changed`.
- AC: FR07-AC03 (phần chọn; phần sắp xếp ở BE-20)

**BE-11. Lưu bước và đọc danh sách bước.** Contract [uc04](../../contracts/uc04/README.md) và [uc05-actions](../../contracts/uc05-actions/README.md).
- API: `POST /goals/{id}/plan-revisions`, `GET /goals/{id}/actions`, `POST /goals/{id}/actions`
- [Thêm bước thủ công](../../contracts/uc05-progress/README.md) dùng chung service với `plan-revisions`, không viết logic hai lần.
- Bước thủ công (`priorityId: null`) phải chạy được khi không có AI hay nhận định. Nhánh này là BE-11a, `plan-revisions` với ưu tiên là BE-11b. Cả hai đã xong.
- AC: FR08-AC02 (phần tạo thủ công), FR08-AC06

**BE-12. Phản biện nhận định.** Contract [uc03-dispute](../../contracts/uc03-dispute/README.md).
- API: `POST /assessments/{id}/disputes`
- Không sửa nhận định gốc. Nội dung phản biện không vào log.
- AC: FR06-AC06

**BE-13. Test đầu-cuối của lát cắt.**
- Luồng chính đi từ tạo mục tiêu tới lưu bước.
- Nằm ở `FirstSliceTests`, chạy worker thật và chỉ gọi qua HTTP.
- Bốn ca bắt buộc: restart giữa job, minh chứng có phiên bản mới giữa lượt chạy, AI timeout, người khác truy cập nhận `404`.

### M2

**BE-46. Khung gửi email.** Tách interface gửi email khỏi nhà cung cấp. Bản dev đưa thư vào hộp thư giả trên máy để lấy link, không ghi link ra log. Gửi sau khi commit; mất thư thì người dùng bấm gửi lại.

**BE-47. Nối email thật.** Demo dùng một tài khoản Google riêng, gửi qua SMTP cổng 587 với mật khẩu ứng dụng, không cần tên miền.
- Nếu quay lại Render Free thì phải đổi sang Gmail API, vì Render Free chặn SMTP.
- Không có khóa chống gửi trùng: kết quả không rõ thì giữ `unknown`, không tự gửi lại.
- Mật khẩu ứng dụng không đưa vào repo.
- Code xong: bắt buộc mã hóa, kiểm tra chứng chỉ và đăng nhập. Nam đã [nhập tài khoản trên VM](../../deploy/README.md#turn-on-email) và thư xác minh thật đã được gửi đi (25/12).
- Đang gửi từ tài khoản cá nhân. Đổi sang tài khoản Google riêng trước buổi demo.

**BE-14. Contract auth.** Khánh đã viết 8 API, Nam thêm API sửa tên thành [9 API tài khoản](../../contracts/uc00-accounts/README.md) và Bearer trong mọi contract. Nam duyệt ở [D39](../decisions/d39.md).

**BE-15. Đăng ký, đăng nhập, đăng xuất.**
- API: `POST /accounts`, `POST /sessions`, `GET /sessions/current`, `DELETE /sessions/current`, `POST /email-verifications`, `POST /email-verifications/{id}/confirm`, `PATCH /accounts/current`
- Link xác minh sống 15 phút. Mỗi email gửi lại tối đa 3 lần trong 15 phút, tính cả email chưa đăng ký.
- Đăng xuất thu hồi phiên ngay. Kiểm tra token, giới hạn 30 phút không hoạt động và 24 giờ tuyệt đối.
- Mỗi request hợp lệ dời hạn 30 phút. Contract tính theo từng request, nên cân nhắc số lần ghi database.
- Quyền operator tách khỏi quyền xem dữ liệu cá nhân. Chưa có API cấp quyền, đặt cột `account.operator` bằng tay.
- Đăng nhập tối đa 10 lần trong 15 phút cho mỗi email và địa chỉ IP, đăng nhập đúng thì tính lại. Đăng ký tối đa 3 lần cho mỗi email. Hai số này là đề xuất, nằm trong `application.yaml`.
- AC: FR01-AC01, FR01-AC02

**BE-16. Khôi phục truy cập.** Link dùng một lần trong 15 phút. Đổi mật khẩu xong thu hồi mọi token.
- API: `POST /recoveries`, `POST /recoveries/{id}/confirm`
- Trả lời giống nhau dù email có tồn tại hay không. Mã hết hạn hoặc dùng lại bị từ chối. Mỗi email yêu cầu được 1 lần và gửi lại 3 lần trong 15 phút, tính cả email chưa đăng ký.
- Link trong thư mở trang `/reset-password`. Khánh đã làm trang này.
- Đăng nhập bằng mật khẩu cũ đúng lúc đang đổi mật khẩu cũng bị từ chối.
- AC: FR01-AC01 (phần lấy lại quyền truy cập)

### M3

**BE-17. Sửa bước.** Contract [uc05-actions](../../contracts/uc05-actions/README.md).
- API: `PATCH /actions/{id}`
- Sửa bước tạo phiên bản kế hoạch mới. Bản cũ hơn nhận `412`.
- AC: FR08-AC02 (phần sửa)

**BE-18. Đổi trạng thái bước.** Contract [uc05-actions](../../contracts/uc05-actions/README.md).
- API: `POST /actions/{id}/transitions`, `POST /actions/{id}/results` (ghi kết quả riêng, giữ nguyên trạng thái)
- Hoàn thành nhận kết quả mới hoặc `resultId` đã lưu của đúng phiên bản bước, trong cùng giao dịch, không đổi nhận định. Tạm dừng nhớ trạng thái trước đó. Mở lại giữ kết quả cũ.
- AC: FR08-AC04, FR09-AC04, FR16-AC03

**BE-19. Đổi thứ tự và tách bước.** Contract [uc05-actions](../../contracts/uc05-actions/README.md), theo màn D34.02–06.
- API: `PUT /goals/{id}/actions/order`, `POST /actions/{id}/split`
- Tách bước 03 thì bước 03 giữ trạng thái và kết quả, nhận nội dung phần đầu. Phần sau là bước mới, nằm ngay bên dưới.
- AC: FR08-AC02 (phần sắp lại, chia nhỏ)

**BE-20. Sắp xếp ưu tiên.** Contract [uc04](../../contracts/uc04/README.md), theo màn D33.01–05.
- API: `GET` và `PUT /goals/{id}/priorities`
- Chọn một ưu tiên bằng `POST` như trước thì nó lên đầu, các ưu tiên khác còn hiện hành lùi xuống.
- Chỉ nhận `gapId`. Mục đầu danh sách là ưu tiên hiện tại. Điều kiện đã đủ căn cứ thì người dùng thêm bước thủ công.
- AC: FR07-AC03 (phần sắp xếp)

### M4

**BE-21. Lượt chạy mapping và đọc đề xuất.**
- Nam đã duyệt năm quyết định ở [RP19](../../report/research/rp19-mapping-instruction.md#9-nam-đã-chốt-28122026) ngày 28/12. Kết quả thử ở mục 8. Helium chưa được thử với việc đối chiếu.
- API: `GET /inference-runs/{id}/mapping-proposals`
- Mở rộng `POST /goals/{id}/inference-runs` với `taskKind: mapping`. Mỗi [đề xuất](../../contracts/uc03-mapping/README.md) gắn một đoạn trích với một điều kiện. Thêm phần xử lý trong worker.
- Đoạn trích phải khớp đúng phiên bản minh chứng.
- AC: FR05-AC01

**BE-22. Quyết định mapping.**
- API: `POST /mapping-proposals/{id}/decisions`
- Quyết định là bản ghi riêng, không sửa đề xuất. Mapping bị từ chối không được dùng làm căn cứ.
- Hai tab cùng quyết định: một thành công, một nhận `409 decision_changed`.
- AC: FR05-AC03, FR05-AC04

### M5

**BE-23. Gợi ý kế hoạch.**
- API: `GET /goals/{id}/suggestions`, và mở rộng `POST /goals/{id}/inference-runs` với `taskKind: plan`. Xem [contract](../../contracts/uc05-progress/README.md#suggested-steps).
- Nam đã duyệt năm quyết định ở [RP20](../../report/research/rp20-next-step-instruction.md#8-nam-đã-chốt-28122026) ngày 28/12. Kết quả thử ở mục 7. Helium chưa được thử với việc gợi ý.
- Lưu bước mới và sửa bước nhận thêm `suggestionVersionId` để nhớ bước đến từ gợi ý nào.
- Gợi ý không tự ghi đè kế hoạch. Không bịa link học tập.
- AC: FR08-AC01, FR08-AC03, FR08-AC05

**BE-24. Phản hồi gợi ý.**
- API: `POST /suggestions/{id}/feedback`, [ghi phiên bản phản hồi hoặc gỡ](../../contracts/uc05-progress/README.md).
- AC: FR10-AC01, FR10-AC02, FR10-AC03, FR10-AC04

### M6

**BE-25. Bản nháp.** Contract nằm chung ở [UC06](../../contracts/uc06-reviews/README.md#drafts). Màn D04.02, D24.
- API: `GET /goals/{id}/drafts`, `PUT /goals/{id}/drafts`, `DELETE /drafts/{id}`
- Mỗi bước một nháp kết quả, mỗi mục tiêu một nháp tổng kết. Gửi xong thì nháp tự xóa.
- AC: FR09-AC05, FR16-AC02

**BE-26. Ghi rà soát.** [UC06](../../contracts/uc06-reviews/README.md) dùng chung với BE-27, BE-28.
- API: `POST /goals/{id}/reviews`
- Nhận được cả khi chưa làm gì hoặc bị chặn, không bắt nộp minh chứng mới. Không đổi trạng thái bước.
- AC: FR09-AC01

**BE-27. Lịch sử.**
- API: `GET /goals/{id}/history`
- Đọc từ view `goal_event`, gom mọi bảng có sự kiện của mục tiêu. Tạm dừng, đóng, mở lại mục tiêu chỉ có từ bản này trở đi.
- Lần sửa kế hoạch tự nối với tổng kết gần nhất nếu tổng kết đó chọn sửa kế hoạch.
- Khi tiêu chí hoặc phương pháp đã đổi thì cảnh báo không so sánh được, không tính chênh lệch năng lực.
- AC: FR09-AC03, FR09-AC06

**BE-28. Tiếp tục công việc.**
- API: `GET /goals/{id}/resume`
- Trả bước đang làm, bản nháp và rà soát gần nhất. Không gọi AI.
- Việc nên làm tiếp theo lựa chọn trong tổng kết, chỉ khi chưa có việc gì mới hơn. Còn lại thì theo trạng thái hiện tại.
- AC: FR16-AC01, FR16-AC04, FR16-AC05

### M7

**BE-29. Tiêu chí cá nhân.** Contract [uc11-personal-criteria](../../contracts/uc11-personal-criteria/README.md).
- API: `POST /personal-criteria`, `POST /personal-criteria/{id}/versions`, `GET /personal-criteria/{id}/versions`
- Lưu chung bảng với tiêu chí chung nhưng có chủ và trạng thái riêng, nên không câu truy vấn catalog nào trả ra. Người khác và operator đều nhận `404`.
- AI chỉ nhận tên và các điều kiện người dùng đã viết, các ô còn lại để trống. Chưa thử chất lượng AI với tiêu chí cá nhân.
- AC: FR03-AC05, FR12-AC01, FR12-AC02, FR12-AC03, FR12-AC04

**BE-30. Danh sách và lưu trữ tiêu chí cá nhân.** API mới, chưa có trong RP10. Màn chọn tiêu chí D14.05 cần danh sách này.
- API: `GET /personal-criteria`, `POST /personal-criteria/{id}/archive`
- Lưu trữ rồi thì không chọn mới, không thêm phiên bản. Mục tiêu đang dùng vẫn giữ. Phần xóa thuộc BE-38.
- AC: FR12-AC05

**BE-31. Operator soạn bản nháp.** Contract [uc07-catalog](../../contracts/uc07-catalog/README.md).
- API: `POST /catalog/criteria`, `POST /catalog/criteria/{id}/versions`, `PATCH /catalog/versions/{id}`
- Chạy test được bằng quyền giả; dùng thật cần BE-15.
- AC: FR15-AC01, FR15-AC04, FR15-AC06

**BE-32. Rà soát, công bố, ngừng dùng.** Contract [uc07-catalog](../../contracts/uc07-catalog/README.md).
- API: `POST /catalog/versions/{id}/reviews`, `POST /catalog/versions/{id}/publish`, `POST /catalog/versions/{id}/retire`
- Sửa bản nháp làm mất hiệu lực lần rà soát trước. Bản đã công bố không sửa được.
- Quyền được kiểm ở `SecurityConfig`, trước khi đọc nội dung gửi lên.
- AC: FR15-AC02, FR15-AC03, FR15-AC05

**BE-33. Đọc lại bản nháp.** API mới, chưa có trong RP10. Operator tải lại trang vẫn mở lại được bản đang soạn.
- API: `GET /catalog/versions`, `GET /catalog/versions/{id}`
- Chỉ operator đọc được. Lọc theo `status` để tìm bản nháp, theo `criterionId` để xem lịch sử.
- AC: FR15-AC01, FR15-AC05

### M8

**BE-34. Lịch nhắc.** Contract [uc08a-reminders](../../contracts/uc08a-reminders/README.md).
- API: `GET /goals/{id}/reminder`, `PUT /goals/{id}/reminder`
- Lưu cả giờ địa phương và múi giờ. Email tắt cho tới khi người dùng bật.
- AC: FR13-AC01, FR13-AC02

**BE-35. Checkpoint trong ứng dụng.** [UC08a](../../contracts/uc08a-checkpoints/README.md).
- API: `GET /checkpoints`
- Ẩn mốc đến hạn khi mục tiêu đã có rà soát từ giờ hẹn trở đi. Chỉ bấm mở thì chưa ẩn.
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
- Tải file cần header Bearer, nên frontend phải tải bằng code, không dùng link thường.
- AC: FR01-AC03

**BE-38. Yêu cầu xóa.** [UC09](../../contracts/uc09-deletions/README.md) dùng chung với BE-39.
- API: `POST /deletion-previews`, `POST /deletion-requests`
- Trả lời xong là chặn đọc ngay, gồm file xuất, email và lượt AI đang chạy.
- Biên nhận xóa tài khoản hạn 7 ngày, không lưu dạng rõ trong bảng idempotency.
- Ghi thêm dấu xóa vào một project Neon riêng, chỉ gồm ID và phạm vi.
- AC: FR01-AC04, FR04-AC05

**BE-39. Dọn dữ liệu.**
- API: `GET /deletion-requests/{id}`
- Xóa thật trong 24 giờ, gồm cả nội dung suy ra từ minh chứng đã xóa. Chỉ giữ ID và phạm vi.
- Dọn luôn `account_registration` không bao giờ được xác minh. BE-15 chỉ xóa bản cũ khi email đó đăng ký lại.
- AC: FR01-AC05

### M10

**BE-40. Nối AI thật.** Khánh lead phần inference.
- Mặc định trong code vẫn là AI giả lập, web thật bật bằng `INFERENCE_LIVE=true`. Không có giới hạn chi phí thì không cho chạy bản trả phí.
- Giới hạn mỗi lượt đã có từ KH-01: 5 minh chứng, 20.000 ký tự, 6 tiêu chí ([NFR06-AC03](../requirements/quality/nfr06.md)).
- **Nam chốt ngày 28/12 cho buổi bảo vệ 05/01/2027:** DeepSeek V4.1 Flash trên AMD Token Lab làm chính, Gemini Helium dự phòng. Nam cho chọn giữa Hydrogen và Helium; Helium trả lời nhanh hơn trong hạn 120 giây ([số liệu](../../report/research/rp17-assessment-instruction.md#so-các-model-cho-buổi-bảo-vệ-ngày-28122026)). Cần báo Khánh.
- **Code xong ngày 28/12.** Đã thử thật trên máy: V4.1 trả kết quả sau 41 giây; khi key AMD hỏng, Helium trả sau 51 giây. Cách chạy ở [jobs](../backend/jobs.md#live-models). Nam đã nhập key trên VM bằng [lệnh `ai`](../../deploy/README.md#turn-on-the-live-models) ngày 28/12. Chưa có lượt phân tích thật nào trên web vì chưa có tiêu chí. Việc để lại: ghi chi phí từng lần gọi trước khi dùng bản trả phí.
- Phần dựng yêu cầu và đọc trả lời Khánh viết trong `GeminiAssessmentModel` được tách ra dùng chung. Đã sửa thứ tự trường trong schema, vì `Map.of` làm thứ tự ngẫu nhiên.
- Ghi chi phí từng lần gọi, kể cả lần thử lại. KH-01 chỉ ghi log vì AI giả lập không tốn tiền.
- Dùng dữ liệu tổng hợp cho tới khi ghi rõ chính sách lưu dữ liệu của nhà cung cấp. NFR: NFR01, NFR06, NFR08.
- Quota free xem trong AI Studio ngày 2026-12-24: Helium, Hydrogen và 3.8 Flash 5 request/phút, 20 request/ngày mỗi model; 3.5 Flash Lite 15 request/phút, 500 request/ngày. [Quota tính theo project](https://ai.google.dev/gemini-api/docs/rate-limits), reset 0h giờ Pacific (15h Việt Nam vào mùa đông, 14h vào mùa hè) và có thể thay đổi.
- Gói free chỉ gửi dữ liệu tổng hợp: [Google dùng nội dung để cải thiện sản phẩm và có thể có người đọc](https://ai.google.dev/gemini-api/terms).
- Ngày demo: giữ quota, để sẵn AI giả lập phòng khi hết lượt hoặc mất mạng.
- Để `base-url`, `api-key` và `model` trong cấu hình. Key không đưa vào repo.
- Không dùng key Claude bán lại qua gateway bên thứ ba: khó kiểm chứng đúng model và chính sách lưu dữ liệu.

**BE-41. Đánh giá model.** Theo ngưỡng [NFR09](../requirements/quality/nfr09.md): precision ≥ 0,85, recall ≥ 0,70, macro-F1 ≥ 0,75, 16/20 ca kế hoạch. Chọn model chính và dự phòng từ kết quả này.
- Quota free 20 request/ngày không đủ: cần ít nhất 96 ca nhận định và 20 ca kế hoạch, tức khoảng 6 ngày cho một model nếu mỗi ca một request. Dự kiến bật trả phí và đặt giới hạn chi phí trước khi chạy. BE-44 cũng vậy vì W2 cần ít nhất 30 lượt.

**BE-42. Triển khai.** Theo [D40](../decisions/d40.md), cách làm ở [hướng dẫn deploy](../../deploy/README.md).
- Đã có: image Docker, Compose, script deploy và quay lại bản cũ, cấu hình nginx, workflow [deploy.yml](../../.github/workflows/deploy.yml). Đã chạy thử trọn quy trình trên máy local và cài lên VM ngày 25/12.
- Tên miền: `eterate.dpdns.org`, quản lý DNS ở Cloudflare, để DNS only. HTTPS đã bật trên VM ngày 25/12, chứng chỉ hạn tới 25/3/2027 và tự gia hạn.
- Đã điền thông tin Neon trên VM và thêm secrets vào GitHub ngày 25/12.
- Backend đã chạy tại `https://eterate.dpdns.org/api/v1` từ ngày 25/12. Mỗi lần push backend lên `main` sẽ tự test và deploy.
- Frontend đã deploy cùng origin từ ngày 25/12.
- Health check của container dùng liveness để Neon ngủ được. Giới hạn compute Neon ở 0,25 CU. Migration dùng URL trực tiếp, không dùng URL pooler.
- Đo lại ngày 26/12 với M1: container dùng khoảng 380 MB trên mức tối đa 1 GB, chưa có tải.

**BE-43. Sao lưu và phục hồi.** `pg_dump` mã hóa, giữ tối đa 7 ngày. Khi phục hồi phải áp lại dấu xóa trước khi mở app. Mục tiêu RPO 24 giờ, RTO 4 giờ theo [NFR07](../requirements/quality/nfr07.md).

**BE-44. Đo tải.** W1 và W2 theo [hợp đồng đo](../research/quality-measurement-contract.md). Ghi số thật kèm môi trường, kể cả khi không đạt.

## Chưa thành ticket

Hai thứ UI có nhưng chưa đủ căn cứ để làm backend, xem [PENDING](../../contracts/PENDING.md):
- So sánh hai lần nhận định (D35.04–05): có thể làm ở UI sau BE-07.
- Tìm kiếm trong mục tiêu (D01.05): có thể lọc ở UI.
