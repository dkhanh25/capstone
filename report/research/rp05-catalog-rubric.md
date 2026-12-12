---
type: "Requirements Review"
title: "RP05 — Catalog, rubric và ý nghĩa của nhận định"
description: "Đề xuất có nguồn, một criterion hoàn chỉnh và các tình huống hiệu chỉnh để pair review."
tags: ["requirements", "RP05"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:19:41Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D21", "resource": "/docs/decisions/d21.md", "title": "RP04 approved"}, {"id": "RUBRIC", "resource": "/docs/domain/skill-catalog-and-rubric.md", "title": "Canonical proposed contract"}, {"id": "EVIDENCE", "resource": "/docs/references/rp05-catalog-evidence.md", "title": "External facts and limits"}, {"id": "CASES", "resource": "/docs/research/rubric-calibration-cases.md", "title": "Synthetic calibration examples"}]
---

# RP05 — Catalog, rubric và ý nghĩa của nhận định

**Trạng thái:** RP05 được người dùng duyệt ngày 12/12/2026 theo [D23](../../docs/decisions/d23.md); phần dưới giữ nội dung và lập luận đã review. Chưa công bố catalog, chưa có expert review, chưa chạy model hoặc đánh giá thực nghiệm. Phần tương ứng đã đưa vào main.tex để báo cáo phát triển liên tục, không tạo report phiên bản nhỏ.

[D22](../../docs/decisions/d22.md) lưu lựa chọn, phương án thay thế, lý do và hệ quả; đã được duyệt về định hướng ngữ nghĩa theo D23, không phải kết quả hiệu chỉnh thực nghiệm.

## A. Đề xuất để review nhanh

### 1. Catalog mô tả điều có thể quan sát, không chấm một con người

Mỗi tiêu chí phải cho biết task gì, trong bối cảnh nào, cần thấy điều kiện nào, nguồn nào dẫn tới nội dung kỹ thuật và phần nào do nhóm tổng hợp. SWEBOK là bản đồ kiến thức SWE; các tài liệu thực hành cung cấp nội dung cụ thể. **Không nguồn nào được viện dẫn như đã công nhận thang level của chúng ta.** [Nguồn và locator](../../docs/references/rp05-catalog-evidence.md).

Đề xuất tám nhóm khởi đầu bên dưới, mỗi nhóm ba task ứng viên. Đây là phạm vi soạn nội dung ban đầu để kiểm tra cách làm, không phải toàn bộ SWE, giới hạn cố định của sản phẩm hoặc 24 tiêu chí đã được hiệu chỉnh. Với mục tiêu chưa được catalog bao phủ, hệ thống thông báo giới hạn bao phủ và cho dùng tiêu chí riêng FR12; không coi đó là điểm yếu của user.

| Nhóm | Nội dung task D1 → D2 → D3 | Nguồn nội dung |
| --- | --- | --- |
| SWE-REQ: Yêu cầu và nghiệm thu | Nêu kết quả người dùng, bối cảnh và điều kiện nghiệm thu quan sát được. → Giải thích điểm mơ hồ/xung đột và sửa điều kiện để phân biệt hành vi chấp nhận được. → So sánh phương án khi đổi ràng buộc, giải thích phạm vi và hệ quả kiểm chứng. | [NASA](https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/) |
| SWE-DES: Thiết kế phần mềm | Mô tả trách nhiệm và tương tác đáp ứng một hành vi phần mềm. → Giải thích coupling/độ phức tạp qua tình huống thay đổi hoặc lỗi cụ thể. → So sánh thiết kế khi đổi ràng buộc, giải thích trade-off và giới hạn. | [GOOGLE](https://google.github.io/eng-practices/review/reviewer/looking-for.html) |
| SWE-IMP: Hiện thực và gỡ lỗi | Đưa đoạn code hiện thực hành vi có input/output và xử lý lỗi rõ. → Giải thích lỗi từ biểu hiện tái hiện được đến nguyên nhân và cách sửa. → Điều chỉnh hiện thực khi đổi ràng buộc, đối chiếu hệ quả correctness/complexity có căn cứ. | [GOOGLE](https://google.github.io/eng-practices/review/reviewer/looking-for.html) |
| SWE-TST: Thiết kế và diễn giải kiểm thử | Thiết kế ca thường, biên và không hợp lệ, có input/expected gắn với hành vi. → Giải thích assertion cụ thể phân biệt hành vi lỗi với hành vi đúng như thế nào. → Sửa chiến lược kiểm thử khi đổi ràng buộc, so sánh khả năng phát hiện và giới hạn. | [PYTEST](https://docs.pytest.org/en/stable/how-to/parametrize.html) |
| SWE-SEC: Lập luận về phân quyền | Nêu chủ thể, tài nguyên, thao tác của quyền và một ca bị từ chối. → Giải thích cách từ chối request trực tiếp sai quyền bằng kiểm tra ownership/permission. → So sánh thiết kế quyền khi đổi role/resource, nêu kiểm tra và rủi ro còn lại. | [OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html) |
| SWE-DAT: Toàn vẹn dữ liệu và đồng thời | Mô tả bất biến dữ liệu và ranh giới transaction của thao tác. → Giải thích anomaly qua thứ tự xen kẽ thao tác và ảnh hưởng lên bất biến. → So sánh kiểm soát đồng thời khi đổi tải, giải thích consistency/retry/throughput. | [PG](https://www.postgresql.org/docs/19/transaction-iso.html) |
| SWE-CHG: Quản lý thay đổi và cộng tác | Trình bày thay đổi có phiên bản, mục đích và nội dung trước/sau liên quan. → Giải thích cách dùng history/so sánh branch để xác định nguyên nhân và phần đóng góp. → So sánh cách tích hợp thay đổi xung đột, giải thích lựa chọn và cách kiểm chứng. | [MIT](https://missing.csail.mit.edu/2026/version-control/) |
| SWE-OPS: Quan sát và xử lý sự cố | Xác định các bước request và trace context liên quan đến tương tác. → Dùng đoạn trace giải thích vị trí nghi lỗi/chậm và điều chưa được chứng minh. → So sánh instrumentation khi đổi tình huống lỗi, nêu ích lợi chẩn đoán và giới hạn thu thập. | [OTEL](https://opentelemetry.io/docs/concepts/signals/traces/) |

### 2. Tách bốn câu hỏi trước khi sinh kết quả

- **Mục tiêu đang chọn:** chỉ tiêu chí/version phù hợp goal mới là đích đối chiếu. Không bắt người dùng hoàn tất toàn bộ catalog.
- **Task sâu đến đâu:** D1 làm rõ/thể hiện hành vi giới hạn; D2 giải thích/kiểm tra cơ chế hoặc lỗi; D3 điều chỉnh/so sánh khi đổi ràng buộc. Đây là nhãn do nhóm đề xuất, không phải Beginner/Junior/Senior; không tự suy D3 đã đủ mọi task D1/D2.
- **Minh chứng hỗ trợ tới đâu:** supported, partial, insufficient, conflicting. Các nhãn áp dụng theo điều kiện và minh chứng đã nộp, không phải verdict về năng lực thật.
- **Kết luận dựa trên gì và còn áp dụng không:** tự khai/đoạn tài liệu/ý kiến được thuật lại; đóng góp cá nhân; version/context; current/stale/historical/redacted. Mức hỗ trợ không trộn với độ mới hay xác thực tác giả.

Đây là lựa chọn thiết kế của nhóm dựa trên yêu cầu truy vết đã duyệt; PROV-O cung cấp khái niệm entity/activity/agent, không tự chứng minh tính xác thực của artifact. Không tạo % thành thạo hoặc điểm trung bình từ các nhãn.

### 3. Một criterion đủ cụ thể để developer có thể triển khai

**SWE-TST-02 — Giải thích vì sao một test phát hiện lỗi, D2, candidate 0.1.** Nguồn: mục Tests của Google Engineering Practices và ví dụ input/expected của pytest. R1: hành vi đúng, input/expected và assertion xác định được. R2: một lỗi cụ thể và liên hệ lỗi với input/assertion. R3: giải thích test phân biệt đúng/sai và điều chưa kiểm tra. Cả ba bắt buộc; output chạy test là bổ sung tùy chọn vì đây là task giải thích, không phải chứng nhận thực thi.

Ví dụ: số lần thử nguyên từ 1 đến 5 được chấp nhận; 0 phải bị từ chối. Lỗi dùng `< 0` thay vì `< 1` sẽ chấp nhận 0. Một assertion yêu cầu từ chối 0 phân biệt được lỗi đó; không kiểm tra cận trên hay input không nguyên. Nếu user trình bày đủ lập luận này, kết quả có thể là **supported đối với task giải thích**, nhưng không được nói hệ thống đã chạy test hoặc xác minh kỹ năng toàn diện.

Chỉ có bảng input/expected: partial nếu R1 đã có nhưng R2/R3 thiếu. Chỉ “tôi biết unit test” hoặc URL chưa đọc: insufficient. Code và log cùng revision/input trái nhau: conflicting, cần làm rõ. Hai revision trước/sau sửa lỗi không tự là mâu thuẫn. [Toàn bộ contract và anchors](../../docs/domain/skill-catalog-and-rubric.md#5-worked-criterion-swe-tst-02-candidate-01).

### 4. Kết quả phải dẫn đến bước tiếp theo có ích

Thiếu dữ liệu → xin một đoạn minh chứng hoặc lời giải thích nhỏ, không mặc định bắt học lại. Có nhu cầu phát triển đã xác định → gợi ý thực hành phù hợp bối cảnh. Mâu thuẫn → yêu cầu đối chiếu version/điều kiện. Đủ căn cứ cho task hiện tại → để user chọn task khác/sâu hơn nếu phù hợp mục tiêu. Khi quay lại sau gián đoạn, review lại tính khả thi và context trước; không hạ mức vì vắng mặt.

Chấp nhận mapping chỉ xác nhận liên quan; hoàn thành action chỉ xác nhận một hoạt động được khai báo; đổi model chỉ là đổi phương pháp. Không điều nào tự chứng minh học được kỹ năng mới. Cần giữ lịch sử, criterion/evidence/context versions và giải thích cái gì thực sự thay đổi. Đây là nơi cá nhân hóa sâu hơn việc đổi prompt theo tên người dùng.

### 5. Rà soát và công bố nội dung

Mỗi criterion công bố cần đủ điều kiện bắt buộc/tùy chọn, loại evidence, giới hạn, anchors, ví dụ, provenance và review record. Chỉ SWE-TST-02 được soạn đủ theo mẫu ở lượt này; 23 task còn lại là ứng viên, chưa được publish. Không yêu cầu user phải hoàn tất mọi criterion; mục tiêu chọn subset phù hợp. Tiêu chí riêng giữ nhãn user-defined, không tự tương đương level chung.

Quy trình dự kiến: draft → review nội dung → publish; sửa tạo version mới, retire giữ khả năng đọc lịch sử. Người review/owner chưa được phân công. Dùng diễn đạt gốc của nhóm kèm link/attribution; public không đồng nghĩa được sao chép toàn bộ nguồn. Không tuyên bố có chuyên gia hay bộ ground truth khi chưa có.

## B. Những gì đã có và điều chưa được xác minh

Đã có [12 tình huống synthetic](../../docs/research/rubric-calibration-cases.md): đủ/thiếu/mâu thuẫn, tự khai, URL, đồ án nhóm, tutorial, đổi context, đổi model và criterion cá nhân. Chúng là ví dụ để thống nhất cách đọc, không phải kết quả chạy model hay accuracy. Bộ đánh giá độc lập và thực hiện annotation còn phải làm; không tái dùng nguyên ví dụ hiệu chỉnh để tuyên bố chất lượng trên held-out set.

Chưa chốt ngưỡng chất lượng, hiệu năng hoặc lượng dữ liệu (RP06); chưa chọn schema lưu trữ/API/provider (RP09–RP11); chưa có kiểm định rubric liên người chấm (RP14). Tài liệu đầy đủ phải nêu rõ các khoảng trống này thay vì lấp bằng kết quả giả định.

## C. Thứ tự pair review

1. D1–D3 có diễn đạt đúng **độ sâu task**, tránh hiểu thành cấp bậc nghề nghiệp không?
2. Bốn support states và R1–R3 của ví dụ có đủ rõ để hai người đọc lý giải được kết luận không?
3. Tám nhóm có hợp lý làm điểm khởi đầu, cùng cơ chế mở rộng/private criteria cho mục tiêu ngoài catalog không?
4. Sau khi duyệt cách làm, hoàn thiện condition/anchor cho các task còn lại và kiểm tra độ nhất quán; RP06 sẽ làm các NFR có điều kiện đo. Không đợi implementation mới viết requirement/design.
