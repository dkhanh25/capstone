---
type: "Analysis"
title: "RP11 — Thiết kế inference và cá nhân hóa"
description: "Hợp đồng đầu vào, kiểm tra đầu ra và trường hợp chạy tay để pair review."
tags: ["RP11", "inference", "personalization"]
status: "draft"
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id":"D32","resource":"/docs/decisions/d32.md","title":"Approved architecture baseline"},{"id":"D33","resource":"/docs/decisions/d33.md","title":"Approved logical data and API design"},{"id":"PROV","resource":"https://www.w3.org/TR/prov-o/","title":"PROV-O"},{"id":"SCHEMA","resource":"https://json-schema.org/draft/2020-12/json-schema-validation","title":"Structural validation"},{"id":"NIST","resource":"https://doi.org/10.6028/NIST.AI.600-1","title":"Generative AI Profile"}]
---

# RP11 — Thiết kế inference và cá nhân hóa

**Thiết kế đã duyệt theo [D34](../../docs/decisions/d34.md).** Các ca dưới đây là ví dụ kiểm tra hợp đồng trên giấy. Đánh giá model và tải thực hiện theo QE và W1/W2.

Đề xuất dùng **ba loại tác vụ theo nhu cầu, mỗi lượt ưu tiên một lời gọi model**. Backend lấy ngữ cảnh đúng phiên bản, kiểm tra đề xuất và giữ quyền quyết định ở người dùng. Một lần sửa minh chứng không tự kích hoạt cả chuỗi đánh giá và lập kế hoạch. Baseline kiến trúc, vòng đời job và quyền dữ liệu lấy từ [RP09](../../docs/decisions/d32.md) và [RP10](../../docs/decisions/d33.md).

## 1. Hợp đồng theo tác vụ

| Tác vụ | Backend chuẩn bị gì | Model đề xuất gì | Ứng dụng quyết định gì |
| --- | --- | --- | --- |
| Mapping · FR05 | Goal revision, đoạn minh chứng, provenance/đóng góp và tập criterion ứng viên theo scope | Liên kết ứng viên với đoạn nguồn, lý do và điều cần làm rõ | Kiểm tra phạm vi và nguồn. Lưu proposal để owner xác nhận, sửa hoặc từ chối. |
| Assessment/gap · FR06/07 | Phiên bản tiêu chí và từng điều kiện bắt buộc, evidence phù hợp, các quyết định mapping áp dụng | Diễn giải từng điều kiện, nguồn hỗ trợ hoặc mâu thuẫn và giới hạn | Kiểm tra tham chiếu, tổng hợp support theo rubric, giữ phần provisional và xác định currentness tại lúc ghi. |
| Plan/re-entry · FR08/09/16 | Mục tiêu, thời gian và trở ngại hiện tại, căn cứ còn dùng được, hành động đang mở và review liên quan | Bước tiếp theo, lý do, thời lượng ước tính và kết quả quan sát được | Kiểm tra scope và tính khả thi theo ràng buộc. Owner chọn/sửa trước khi lưu bản kế hoạch mới. |

**Envelope đầu vào.** Backend giữ `runId`, `taskKind`, `goalRevisionId`, tham chiếu immutable tới evidence/criterion, mapping decision và action/review khi cần. Ghi `promptVersion`, `schemaVersion`, `methodVersion` và model/config thực dùng mỗi attempt. Provider chỉ nhận projection cần thiết cho tác vụ với ID cục bộ theo run. Lượt lập kế hoạch dùng căn cứ và hành động liên quan, hạn chế gửi lại đoạn minh chứng. Trước gửi, kiểm tra owner, trạng thái xóa, giới hạn dữ liệu và điều kiện provider đã công bố.

**Lựa chọn nguồn.** Assessment dùng các tiêu chí được chọn và đủ điều kiện. Mapping lọc catalog theo scope và metadata, giữ tập ứng viên để đo recall. Link do người dùng nhập mang provenance và giới hạn nguồn. Nếu context vượt giới hạn, báo scope nhỏ hơn để người dùng chọn theo baseline, hoặc từ chối có lý do. RAG chỉ được so sánh khi số đo cho thấy bước chọn nguồn bỏ sót. Dữ liệu chuẩn bị được tính theo lượt, với tái sử dụng theo revision và phiên bản xử lý nếu RP11 đo được lợi ích. Quan hệ nguồn, hoạt động và kết quả bám theo mô hình provenance của [W3C PROV-O](https://www.w3.org/TR/prov-o/).

## 2. Locator và kiểm tra đầu ra

Backend chuẩn hóa bản văn theo một phiên bản xử lý được ghi nhận, tách đoạn với `segmentId` ổn định trong revision. Tọa độ dùng **offset Unicode code point, bắt đầu từ 0, khoảng nửa mở [start,end)** trên văn bản chuẩn hóa. Mỗi segment lưu offset gốc trong revision. Model chọn segment trong allowlist. Backend tự trích đoạn đã lưu để hiển thị. Nếu cần dẫn một phần segment, backend đối chiếu đoạn trích với nguồn và chỉ giữ locator con khi khớp duy nhất. UI dùng đoạn trích backend trả về để tránh khác biệt cách tính offset.

| Lớp kiểm tra | Quy tắc |
| --- | --- |
| Cấu trúc | Schema riêng cho từng task. Kiểm tra kiểu, enum, trường bắt buộc, giới hạn số phần tử và trường thừa. [JSON Schema Validation](https://json-schema.org/draft/2020-12/json-schema-validation). |
| Tham chiếu | Mã criterion, condition, segment và action phải thuộc allowlist đúng loại. Nếu model chép lại nội dung, so với văn bản nguồn trước khi chấp nhận. Ràng buộc DB và policy kiểm tra owner và phiên bản. |
| Quy tắc nghiệp vụ | Chỉ dùng mapping còn hiệu lực và được phép. Giữ căn cứ chưa review ở trạng thái provisional. Không nâng support từ việc tick hoàn thành hoặc vì owner xác nhận mapping. Model không có quyền ghi trực tiếp. |
| Ngữ nghĩa | Câu trả lời hợp schema vẫn có thể diễn giải sai căn cứ. Kiểm tra bằng annotation độc lập và đánh giá QE, trước khi owner sửa. [NIST Generative AI Profile, §2.2](https://doi.org/10.6028/NIST.AI.600-1). |
| Ghi kết quả | Kiểm tra claim, deadline, quyền, dấu xóa và phiên bản theo RP10. Chỉ coi kết quả là current khi căn cứ hiện hành còn hợp lệ. Log mã run/job, attempts, duration, usage và lý do cuối theo correlation ID gốc. |

Với assessment, mỗi điều kiện nhận nhãn `supported`, `missing` hoặc `conflicting` và nguồn tương ứng. [D39](../../docs/decisions/d39.md) bổ sung `unmet` khi minh chứng cho thấy điều kiện chưa đạt, bắt buộc có trích dẫn và không được tính là có hỗ trợ. Một mâu thuẫn áp dụng cần chỉ rõ hai phía trong phạm vi có thể so sánh. Quy tắc tổng hợp của backend ưu tiên mâu thuẫn áp dụng chưa giải quyết, sau đó xét đủ, một phần hoặc không có điều kiện nào được hỗ trợ. Trạng thái kết quả lần lượt là `conflicting`, `supported`, `partial` hoặc `insufficient`. Nếu tiêu chí thiếu điều kiện dùng được, trả giới hạn coverage và mở luồng thủ công. Văn bản từ nguồn là dữ liệu. Các thao tác đọc nguồn, thực thi hành động và gọi tích hợp chỉ do ứng dụng cho phép theo hợp đồng.

## 3. Chạy tay một ca chuẩn và các ca biên

**Fixture minh họa.** Goal `g1/gr3` muốn giải thích khả năng phát hiện lỗi của ca kiểm thử. Criterion ứng viên SWE-TST-02 phiên bản 0.1 có ba điều kiện R1–R3. Evidence `e1/er8` cung cấp S1 “Chấp nhận từ 1 đến 5. Bài test gửi 0 và yêu cầu từ chối” và S2 “Nếu điều kiện biên dưới nhầm thành nhỏ hơn 0, chương trình chấp nhận 0 và assertion sẽ thất bại”. Cả hai đoạn do owner chọn trong fixture. [Rubric làm việc SWE-TST-02](../../docs/domain/skill-catalog-and-rubric.md#5-worked-criterion-swe-tst-02-candidate-01).

1. **Mapping.** Model liên kết S1/S2 với tiêu chí, backend kiểm tra ID và owner xác nhận liên kết. Quyết định giữ riêng với proposal.
2. **Nhận định.** R1 có S1, R2 có S2, R3 thiếu giải thích phạm vi chưa được kiểm tra. Backend tổng hợp `partial` và ghi giới hạn là phân tích lời giải thích đã nộp. Hình thức output minh họa nằm dưới đây.
3. **Bước tiếp theo.** Nếu owner có 15 phút, gợi ý bổ sung 2–3 câu về việc assertion kiểm tra biên dưới và chưa bao quát biên trên hoặc input không nguyên. Đầu ra quan sát được là đoạn giải thích được gắn vào revision mới. Owner có thể sửa hoặc bỏ bước này.
4. **Rà soát.** Khi owner lưu `er9`, snapshot dựa trên `er8` mất hiệu lực current theo hợp đồng. Owner chọn đánh giá lại khi sẵn sàng. Nếu quay lại sau gián đoạn và chỉ còn ít thời gian, UI khôi phục hành động và đề xuất bước khả thi theo context mới.

```json
{
  "criterionRef": "cv1",
  "conditions": [
    {"ref": "R1", "finding": "supported", "segmentRefs": ["S1"]},
    {"ref": "R2", "finding": "supported", "segmentRefs": ["S2"]},
    {"ref": "R3", "finding": "missing", "segmentRefs": []}
  ],
  "limitation": "Minh chứng là lời giải thích về ca kiểm thử."
}
```

| Ca biên | Kết quả kỳ vọng |
| --- | --- |
| Tiêu chí dùng được, chỉ có link hoặc thiếu đoạn đủ làm căn cứ | Có thể trả `insufficient` với lý do và yêu cầu bổ sung cụ thể. |
| Tiêu chí cá nhân chưa có điều kiện quan sát rõ | Trả giới hạn coverage và hướng làm rõ hoặc lập kế hoạch thủ công. |
| Model viện dẫn S99 ngoài allowlist, trả sai schema hoặc từ chối sinh | Phân loại `invalid_output` hoặc `provider_refusal`. Retry chỉ theo policy lỗi, budget và thời hạn. UI thấy trạng thái cuối và đường tiếp tục thủ công. |
| Provider timeout, owner hủy hoặc nguồn bị xóa trước commit | Theo RP10, timeout biểu diễn `failed/timed_out`, hủy theo trạng thái run, dữ liệu đã xóa chặn đọc và công bố. Kết quả về muộn không đổi quyết định. |
| Không tìm được căn cứ để đề xuất hoạt động | Đề nghị làm rõ mục tiêu, ràng buộc hoặc minh chứng. Người dùng có thể ghi một bước thủ công để tiếp tục. |

## 4. Kiểm chứng và điểm pair review

- **Hợp đồng xác định.** Chạy fixture schema, code-point locator tiếng Việt, mapping bị từ chối, quyền khác owner, deadline, xóa đồng thời và cùng một job được nhận lại. Chạy cùng suite trên adapter giả lập và tích hợp live được chọn.
- **Chất lượng QE.** Đóng băng criterion, fixture và hướng dẫn annotation trước đánh giá. Đo mapping micro-precision ≥0.85, micro-recall ≥0.70, support macro-F1 ≥0.75 và ít nhất 16/20 ca plan/re-entry đạt tiêu chí baseline. Ghi kết quả trước sửa, confusion matrix, giới hạn nguồn và số ca abstain. Bộ QE và reviewer còn cần chuẩn bị theo [hợp đồng đo RP06](../../docs/research/quality-measurement-contract.md).
- **Tải và chi phí.** Với W1 chạy cùng W2, đo input/output token, thời gian chuẩn bị, lượt gọi, retry, thời gian chờ và kết quả dùng được. Chỉ so thêm tìm kiếm hoặc lưu dữ liệu chuẩn bị khi có bằng chứng về lỗi chọn nguồn hoặc chi phí lặp. Giữ cùng model, scope và bộ đánh giá khi so sánh.

Điểm cần chốt gồm cách chia ba loại tác vụ, chọn locator do backend xác định, quy tắc tổng hợp support và cách UI xử lý khi thiếu căn cứ. RP12 dùng các hành vi này để thiết kế màn hình và phản hồi. RP13 tiếp tục chọn provider và stack theo ràng buộc. Sequence mở lại theo [D31](../../docs/decisions/d31.md#reminder-and-re-entry) khi đủ đầu vào liên quan.
