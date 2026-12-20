# GLOSSARY_LOCK — Bảng thuật ngữ & Quy ước biên tập chuẩn

> **Khóa chuẩn tại Pha 1** — Áp dụng cho toàn bộ `report/main.tex` (dựa trên `report/research/terminology-review.md` và đối chiếu thực tế bản `cba5e2d`). Không sửa đổi nội dung gốc đã chốt mà chỉ chuẩn hóa cách gọi, viết hoa, dấu câu và nhất quán ngôn ngữ.

---

## 1. Bảng thuật ngữ chuẩn hóa (Mỗi khái niệm một cách gọi)

| Khái niệm | Chuẩn dùng trong lời văn | Chuẩn trong mã / endpoint / enum / nhãn UI | Cách gọi không nhất quán cần tránh |
| --- | --- | --- | --- |
| Use case diagram | `use case diagram` / `sơ đồ ca sử dụng` (tên mục có thể giữ tiếng Anh) | `UCD00–UCD03` | Viết lẫn `Use Cases Diagram` |
| Activity diagram | `activity diagram` / `sơ đồ hoạt động` | `AD01–AD11` | Viết hoa giữa câu `Activity Diagram` |
| Sequence diagram | `sequence diagram` / `sơ đồ trình tự` | `SD01–SD11`, `SD04b/c`, `SD11b` | Viết hoa giữa câu `Sequence Diagram` |
| State diagram | `state diagram` / `sơ đồ trạng thái` | `ST01–ST09` | Viết hoa giữa câu `State Diagram` |
| Domain model | `domain model` / `mô hình miền` | `DM01–DM04` | Viết lẫn `Mô hình miền và quan hệ` với `Domain model` không nhất quán |
| Deployment diagram | `deployment diagram` / `sơ đồ triển khai` | — | Viết hoa giữa câu `Deployment Diagram` |
| Acceptance criteria | `điều kiện chấp nhận` (giải nghĩa `acceptance criteria (AC)` lần đầu) | `FRxx-ACyy`, `NFRxx-ACyy` | Dùng lẫn `tiêu chí chấp nhận` / `Acceptance Criteria` giữa câu |
| Actor | `tác nhân` trong đoạn giải thích; `actor` trên nhãn UML | `A01–A04` | Viết hoa giữa câu **`Actor`** (20 dòng do replace hàng loạt) |
| Mapping | `đối sánh` (hoặc `mapping` khi nói tên đối tượng/endpoint; giải nghĩa lần đầu) | `mapping`, `mappingId` | Viết hoa giữa câu **`Mapping`** (21 dòng do replace hàng loạt) |
| Assessment | `nhận định` (giữ `Nhận định` khi là tên màn hình UI) | `assessment`, `assessmentId` | Dùng lẫn `đánh giá kỹ năng` cho cùng đối tượng `assessment` |
| Evidence | `minh chứng` (trong lời văn) | `evidence`, `evidenceId` | Viết hoa giữa câu **`Evidence`** (8 dòng do replace hàng loạt) |
| Evidence support | `mức hỗ trợ` / `mức hỗ trợ của minh chứng` | `supported`, `partial`, `insufficient`, `conflicting` | Viết lẫn `support level` / `mastery` |
| Result currentness | `tính hiện hành` / `độ mới` | `current`, `stale`, `historical`, `redacted` | Viết hoa giữa câu `Currentness` |
| Evidence gap | `khoảng trống minh chứng` (hoặc `evidence gap` khi nói hợp đồng; giải nghĩa lần đầu) | `gap`, `gapId` | Viết hoa giữa câu **`Evidence gap`** |
| Review | `rà soát` (cho thao tác người dùng) / `review` (viết thường khi mượn thuật ngữ kỹ thuật) | `review`, `reviewId` | Viết hoa giữa câu **`Review`** (54 dòng do replace hàng loạt) |
| Re-entry | `tiếp tục sau gián đoạn` (giải nghĩa `re-entry` lần đầu) | `re-entry` | Viết hoa giữa câu **`Re-entry`** (5 dòng do replace hàng loạt) |
| Inference | `suy luận` (giải nghĩa `inference` lần đầu; viết thường khi mượn từ) | `inference`, `inferenceRunId` | Viết hoa giữa câu **`Inference`** (31 dòng do replace hàng loạt) |
| Background worker | `bộ xử lý nền` (giải nghĩa `background worker` lần đầu) | `worker`, `job` | Viết hoa giữa câu **`Background worker`** |
| API contract | `hợp đồng API` (giải nghĩa `API contract` lần đầu) | `OpenAPI 3.1`, `/api/v1` | Dùng lẫn `Hợp đồng giao tiếp` / `API contract` không nhất quán |
| Traceability | `truy vết` (viết thường `traceability` nếu dùng tiếng Anh) | — | Viết hoa giữa câu **`Traceability`** (11 dòng do replace hàng loạt) |
| Provenance | `nguồn gốc / xuất xứ` (`provenance` lần đầu) | `PROV-O` | Đánh đồng `provenance` với độ đúng kỹ thuật |
| Implementation | `hiện thực hệ thống` | — | — |
| Revision | `phiên bản` (hoặc `revision` khi nói bản ghi dữ liệu kỹ thuật) | `versionNo`, `revisionId` | Viết hoa giữa câu `Revision` |
| Catalog / Rubric | `danh mục tiêu chí` / `catalog` (viết thường) và `rubric` (viết thường) | `SWE-TST-02`, `R1–R3`, `D1–D3` | Viết hoa giữa câu `Catalog`, `Rubric` |
| Owner / Operator | `chủ sở hữu` / `người dùng (owner)` và `người vận hành (operator)` | `A01`, `A02` | Viết hoa giữa câu `Owner`, `Operator` |
| Reflection | `tự phản ánh` (`reflection` viết thường trong ngoặc khi cần) | — | Dùng lẫn `phản tư` (trong lý thuyết Panadero giữ `phản tư`, trong FR11 dùng `tự phản ánh`) |
| Reminder / Checkpoint | `nhắc rà soát` / `mốc rà soát` (`checkpoint` viết thường) | `UC08a`, `ST07`, `ST08` | Dùng lẫn `nhắc việc` / `lời nhắc` ở cùng ngữ cảnh |
| Fixture | `dữ liệu tổng hợp (fixture)` | — | Dùng lẫn `dữ liệu mẫu` / `fixture` không phân biệt |

---

## 2. Quy tắc viết hoa giữa câu

- **KHÔNG** viết hoa giữa câu các từ mượn tiếng Anh: `actor`, `mapping`, `review`, `inference`, `traceability`, `evidence`, `evidence gap`, `re-entry`, `background worker`, `catalog`, `rubric`, `revision`, `owner`, `operator`, `acceptance criteria`.
- **Chỉ viết hoa** khi:
  1. Đứng đầu câu, đầu mục (`\section`, `\subsection`, `\subsubsection`, `\paragraph`), đầu ô tiêu đề bảng hoặc đầu mục danh sách sau `\item`.
  2. Tên riêng sản phẩm/công nghệ/tổ chức: `Eterate`, `Software Engineering`, `React`, `TypeScript`, `TanStack Start`, `Vite`, `Spring Boot`, `PostgreSQL`, `Render Free`, `Neon Free`, `Figma`, `GitHub Actions`, `Playwright`, `OpenAPI 3.1`, `OpenTelemetry`, `JSON Schema`, `PROV-O`, `OWASP`, `NIST`, `WCAG`, `CheckList`, `SWEBOK`, `HTTP`, `HTTPS`, `TLS`.
  3. Tên màn hình UI chính thức trích trực tiếp trong lời văn: `Hôm nay`, `Nhận định`, `Kế hoạch`, `Lịch sử`.
  4. Từ viết tắt chuẩn (`FR`, `NFR`, `AC`, `UC`, `AD`, `SD`, `ST`, `DM`, `ERD`, `API`, `SPA`, `UI`, `DB`, `SWE`, `AI`, `LLM`, `SLI`, `SLO`, `SLA`, `RPO`, `RTO`, `RAG`, `ADD`, `MVP`, `ORM`, `CSS`, `URL`, `ID`, `W1`, `W2`, `WL`, `QE`, `VQ`, `SC`, `BR`).

---

## 3. Quy tắc đặt dấu thanh tiếng Việt

Khóa theo **kiểu cũ** (vì baseline `cba5e2d` đang nhất quán 100% ở toàn bộ 13 cặp kiểm tra):
- `hóa`, `khóa`, `thỏa`, `xóa`, `hủy`, `tùy`, `lũy`, `quý`, `tọa` (0 trường hợp kiểu mới).
- `kỹ`, `lý`, `tỷ`, `kỳ` (0 trường hợp `kĩ`, `lí`, `tỉ`, `kì`).
- Ngoại lệ tên riêng/từ có vần `-oà-`: `Hoàng`, `toàn`, `hoàn` giữ nguyên theo chính tả chuẩn.

---

## 4. Quy tắc đại từ nhân xưng

| Phần | Đại từ chuẩn | Không dùng |
| --- | --- | --- |
| `Lời cảm ơn` | `chúng em`, `nhóm` (chữ ký: `Nhóm sinh viên thực hiện,`) | `tác giả`, `nhóm tác giả`, `chúng tôi` |
| `Lời cam đoan` | `Nhóm sinh viên thực hiện`, `nhóm` | `nhóm tác giả`, `tôi` |
| `Tóm tắt` & `Chương 1–8` | `nhóm` (hoặc câu bị động/khách quan học thuật: `hệ thống`, `đề tài`, `báo cáo`) | `tôi`, `chúng em`, `nhóm tác giả` |

---

## 5. Bảng từ viết tắt & trạng thái giải nghĩa lần đầu

| Từ viết tắt | Nghĩa đầy đủ | Lần xuất hiện đầu (baseline) | Trạng thái |
| --- | --- | --- | --- |
| `SPA` | Single-Page Application (ứng dụng web đơn trang) | L267 (`Tóm tắt`) | Đã giải nghĩa |
| `SWE` | Software Engineering (Kỹ thuật phần mềm) | L261 (`Tóm tắt`: đã viết đầy đủ), L323 (`Ch.1`: dùng `SWE` chưa gắn ngoặc lần đầu) | Cần gắn `(SWE)` ở `Ch.1` L321 |
| `AI` | Artificial Intelligence (Trí tuệ nhân tạo) | L340 (`Ch.1`) | Nên giải nghĩa `AI` ở lần đầu |
| `API` | Application Programming Interface (Giao diện lập trình ứng dụng) | L267 (`Tóm tắt`), L281 (`Phân công`) | Nên giải nghĩa ở lần đầu trong `Ch.1` hoặc `Ch.3` |
| `JSON` | JavaScript Object Notation | L267 (`Tóm tắt`) | Thuật ngữ chuẩn, OK |
| `LLM` | Large Language Model (Mô hình ngôn ngữ lớn) | L233 (`Lời cảm ơn`: viết đầy đủ), L491 (`Ch.2`: dùng `LLM` không ngoặc) | Cần gắn `(LLM)` hoặc giải nghĩa ở L491 |
| `FR` / `NFR` | Functional / Non-Functional Requirement (Yêu cầu chức năng / phi chức năng) | L406 (`Ch.2`), L613 (`Ch.2`) | Nên giải nghĩa ở mục 2.6 / 2.7 |
| `AC` | Acceptance Criteria (Điều kiện chấp nhận) | L578 / L609 (`Ch.2`) | Nên giải nghĩa `điều kiện chấp nhận (AC)` ở lần đầu |
| `BR` | Business Rule (Quy tắc nghiệp vụ) | L476 (`Ch.2`) | Nên giải nghĩa ở đầu bảng `BR01–BR16` |
| `UC` | Use Case (Ca sử dụng) | L406 (`Ch.2`) | Nên giải nghĩa `ca sử dụng (UC)` ở lần đầu |
| `AD` / `SD` / `ST` / `DM` | Activity / Sequence / State Diagram, Domain Model | L1448–L1953 (`Ch.2`) | Có giải nghĩa theo tiêu đề mục |
| `ERD` | Entity-Relationship Diagram (Sơ đồ thực thể--liên kết) | Ch.3 (Mục 3.2) | Nên giải nghĩa lần đầu ở Mục 3.2 |
| `UI` | User Interface (Giao diện người dùng) | L2012 (`Ch.3`) | Nên giải nghĩa lần đầu ở Ch.3 |
| `DB` | Database (Cơ sở dữ liệu) | L2018 (`Ch.3`) | Nên dùng `cơ sở dữ liệu` hoặc giải nghĩa `(DB)` lần đầu |
| `ORM` | Object-Relational Mapping | L1956 (`Ch.2`) | Ghi rõ nếu cần |
| `ADD` | Attribute-Driven Design | L2008 (`Ch.3`) | Chưa mở rộng nghĩa đầy đủ trong văn bản |
| `RAG` | Retrieval-Augmented Generation | L2018 (`Ch.3`) | Chưa mở rộng nghĩa đầy đủ trong văn bản |
| `SLI` / `SLO` / `SLA` | Service Level Indicator / Objective / Agreement | L882 (`Ch.2`) | Đã nhắc kèm nguồn Google SRE |
| `RPO` / `RTO` | Recovery Point / Time Objective | L896 (`Ch.2`) | Đã nhắc kèm nguồn AWS |
| `WCAG` | Web Content Accessibility Guidelines | L966 (`Ch.2`) | Đã có trong tài liệu tham khảo |
| `PROV-O` | The PROV Ontology (W3C) | L451 (`Ch.2`) | Đã có trong tài liệu tham khảo |
| `W1` / `W2` / `WL` / `QE` | Các hồ sơ tải/đánh giá (workload & quality evaluation profiles) | L886–L892 (`Ch.2`) | Đã định nghĩa tại Mục 2.7.1 |
| `VQ` | Verification group (Nhóm kiểm chứng chất lượng) | L919 (`Ch.2`) | Cần ghi rõ giải nghĩa `VQ` (nhóm kiểm chứng NFR) ở lần đầu |
| `SC` | Scope Check (Kiểm tra ranh giới cho mục loại trừ `FR14`) | L609 (`Ch.2`) | Cần ghi rõ giải nghĩa `SC` ở bảng `tab:functional-disposition` |
| `MVP` | Minimum Viable Product | L882 (`Ch.2`) | Giải nghĩa nếu giữ |
| `CSS` | Cascading Style Sheets | L966 (`Ch.2`) | Thuật ngữ chuẩn, OK |
| `URL` / `ID` / `HTTP` / `HTTPS` / `TLS` | Thuật ngữ chuẩn ngành CNTT | Rải rác | Thuật ngữ chuẩn, OK |
