---
type: "Analysis"
title: "RP18 — Năm tiêu chí chung đầu tiên"
description: "Quy tắc viết tiêu chí, lý do chọn, nguồn, bản nháp và phiếu rà soát cho năm tiêu chí đầu tiên của catalog."
tags: ["RP18", "catalog", "rubric", "FR15"]
status: "draft"
generated: {"by": "claude-code/claude-opus-5-6", "at": "2026-12-28T10:30:00+07:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"RUBRIC","resource":"/docs/domain/skill-catalog-and-rubric.md","title":"Approved rubric semantics"},{"id":"RP17","resource":"/report/research/rp17-assessment-instruction.md","title":"Approved assessment instruction"},{"id":"BROOK","resource":"https://www.frontiersin.org/articles/10.3389/feduc.2018.00022/full","title":"Brookhart 2018, Appropriate Criteria"},{"id":"AUTORUBRIC","resource":"https://arxiv.org/abs/2603.00077","title":"Autorubric"},{"id":"RUBCOND","resource":"https://arxiv.org/html/2601.08843v1","title":"Rubric-Conditioned LLM Grading"},{"id":"RUBEDIT","resource":"https://arxiv.org/abs/2605.06283","title":"Effect of Rubric Modifications on Human-Autorater Agreement"},{"id":"ATOMIC","resource":"https://arxiv.org/abs/2612.36396","title":"Decision Model for Automatic Short Answer Grading"},{"id":"BIJLSMA","resource":"https://arxiv.org/abs/2102.09368","title":"How do students test software units?"}]
---

# RP18 — Năm tiêu chí chung đầu tiên

**Bản nháp do trợ lý soạn ngày 28/12/2026. Đã chạy thử với AI (mục 4). Chưa ai rà soát, chưa công bố.** Nội dung đầy đủ nằm trong [catalog/](../../catalog/README.md), đúng định dạng của API tạo tiêu chí.

| Mã | Tên | Độ sâu |
| --- | --- | --- |
| SWE-TST-01 | Thiết kế ca kiểm thử cho giá trị biên | D1 |
| SWE-TST-02 | Giải thích vì sao một ca kiểm thử phát hiện lỗi | D2 |
| SWE-REQ-01 | Viết yêu cầu có điều kiện nghiệm thu kiểm tra được | D1 |
| SWE-IMP-02 | Giải thích một lỗi từ biểu hiện đến nguyên nhân và cách sửa | D2 |
| SWE-SEC-02 | Giải thích cách máy chủ từ chối yêu cầu trái quyền | D2 |

## 1. Quy tắc viết tiêu chí

| Nguồn cho thấy | Quy tắc ở đây |
| --- | --- |
| Tiêu chí phải mô tả điều thấy được trong bài. Từ đánh giá như "xuất sắc" không cho người học biết phải làm gì tiếp [BROOK] | Mỗi điều kiện bắt đầu bằng việc nhìn thấy được trong văn bản: nêu, chỉ ra, giải thích. Không dùng "tốt", "đầy đủ", "hiểu rõ" |
| Tiêu chí kiểu làm đúng thủ tục ("có ba nguồn") dẫn người học lệch hướng [BROOK] | Không đòi mẫu câu, công cụ, số lượng hay độ dài |
| Gộp nhiều ý vào một tiêu chí là nguồn sai đã biết của AI chấm [AUTORUBRIC]. Tách thành từng ý rõ ràng nâng độ đồng thuận với người từ κ 0,45 lên 0,54; mẫu nhỏ, một người gán nhãn, p = 0,077 [ATOMIC] | Ba điều kiện, mỗi điều kiện đọc riêng được. Thiếu cái nào thì bước tiếp theo rõ ngay |
| Càng nhiều mức chấm càng kém khớp: độ chính xác từ 76% với hai mức xuống 57% với năm mức [RUBCOND] | Không thêm thang điểm. Giữ bốn kết quả đã duyệt ở [RP17](rp17-assessment-instruction.md) |
| Thêm ví dụ và bối cảnh vào tiêu chí thường làm AI khớp với người hơn, nhưng không phải bài nào cũng vậy [RUBEDIT] | Mỗi tiêu chí có ba ví dụ ngắn: đủ, thiếu, mâu thuẫn. Bài trong ví dụ không trùng bài trong ca thử |
| AI chấm chắc hơn khi thử được bằng giá trị cụ thể ([RP17, mục 6](rp17-assessment-instruction.md#6-bộ-ca-thử)) | Điều kiện hỏi những thứ có giá trị cụ thể: đầu vào, kết quả, dòng mã, phản hồi |

Các nghiên cứu về AI chấm dùng model khác, tiếng Anh và bài khác loại. Chúng đủ để chọn cách viết, không chứng minh năm tiêu chí này tốt.

## 2. Vì sao là năm cái này

RP05 có 24 ứng viên. Tôi ưu tiên theo bốn câu hỏi:

- Người học có sẵn bài để nộp dưới dạng văn bản không?
- Đúng hay sai có kiểm được ngay từ văn bản không?
- Có nguồn gốc mở, chỉ được tới từng mục không?
- Các tiêu chí có trải nhiều việc khác nhau không?

| Mã | Lý do chọn |
| --- | --- |
| TST-01 | [Trang hướng dẫn](../../docs/frontend/navigation.md#first-visit) lấy đúng ví dụ này, nên người mới cần tìm thấy nó. Trong một nghiên cứu, kiểm thử của sinh viên chỉ bắt được 13,6% số lỗi vì gần như chỉ thử ca thuận lợi (Edwards và Shams 2014, dẫn trong [BIJLSMA]) |
| TST-02 | Đã soạn ở RP05 và đã thử 36 ca ở RP17. Nối tiếp TST-01 |
| REQ-01 | Đồ án nào cũng có yêu cầu hoặc user story. Không cần biết lập trình |
| IMP-02 | Ai viết mã cũng từng sửa lỗi. Nguyên nhân sai và sửa sai chỗ kiểm được từ văn bản |
| SEC-02 | OWASP xếp lỗi này đứng đầu danh sách rủi ro API 2023. Đúng sai rất rõ |

**Đợt sau:** SWE-CHG-01 (trình bày một thay đổi và lý do) là ứng viên gần nhất. Nguồn đã đọc: [Google](https://google.github.io/eng-practices/review/developer/cl-descriptions.html), [dự án Git](https://git-scm.com/docs/SubmittingPatches) và [Tian 2022](https://arxiv.org/abs/2202.02974). Chưa đưa vào vì "lý do đủ thuyết phục" khó kiểm hơn. SWE-DAT-02 và SWE-DES-02 xét sau đó. Chưa chọn D3 vì nhiệm vụ so sánh phương án khó chấm nhất quán nhất.

## 3. Nguồn nói gì và nhóm tự viết gì

Cách chia ba điều kiện, nhãn D1/D2 và ví dụ đều do dự án soạn. **Không nguồn nào xác nhận thang này.**

### SWE-TST-01

| Điều kiện | Căn cứ |
| --- | --- |
| R1. Quy tắc và giá trị biên | [ISTQB 4.2.2](https://www.istqb.org/wp-content/uploads/2024/11/ISTQB_CTFL_Syllabus_v4.0.1.pdf): chỉ áp dụng cho nhóm đầu vào có thứ tự |
| R2. Ca cho từng kết quả | ISTQB 4.2.1: mỗi nhóm cần một ca, nhóm có thể chia theo kết quả |
| R3. Cặp ca ở mỗi biên | ISTQB 4.2.2: giá trị biên và giá trị kề bên thuộc phía kia, đủ mọi biên |

Lan đã thử 0, 1 và 5 cho quy tắc "từ 1 đến 5". R1 và R2 có, R3 thiếu ca 6. Kết quả này khớp với trang hướng dẫn.

**Biết trước:** cặp ca ở biên không bắt được mọi lỗi. Hàm chỉ nhận đúng 1 và 5 vẫn qua cả bốn ca 0, 1, 5, 6. Vì vậy "một ca ở giữa khoảng" được ghi là phần nên có thêm.

### SWE-TST-02

Ba điều kiện **giữ nguyên chữ** đã duyệt và đã thử. Bản 0.2 chỉ đổi ví dụ, phần mô tả từng mức và thêm nguồn cho R3: ISTQB 1.3 và SWEBOK chương 5, mục 1.2.8 (kiểm thử cho thấy có lỗi, không chứng minh hết lỗi). R2 dựa trên câu hỏi của [Google](https://google.github.io/eng-practices/review/reviewer/looking-for.html): kiểm thử có thất bại khi mã hỏng không.

### SWE-REQ-01

| Điều kiện | Căn cứ |
| --- | --- |
| R1. Người dùng và mục đích | [GOV.UK](https://www.gov.uk/service-manual/agile-delivery/writing-user-stories): luôn có người dùng, việc cần làm và mục đích |
| R2. Tình huống áp dụng | SWEBOK chương 1, mục 4.3: kịch bản có bối cảnh, tác động, kết quả |
| R3. Kết quả kiểm tra được | [NASA C.4](https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/): kiểm chứng được, tránh "nhanh", "dễ dùng" |

"Trang phải nhanh và dễ dùng" là **thiếu** R3, không phải sai, vì chưa có gì để kiểm.

### SWE-IMP-02

| Điều kiện | Căn cứ |
| --- | --- |
| R1. Biểu hiện tái hiện được | [MIT 6.102](https://web.mit.edu/6.102/www/sp25/classes/13-debugging/): bắt đầu bằng một ca nhỏ, lặp lại được |
| R2. Nguyên nhân | [The Debugging Book](https://www.debuggingbook.org/html/Intro_Debugging.html): chẩn đoán phải giải thích được lỗi xảy ra thế nào và mã sai ở đâu |
| R3. Cách sửa vào nguyên nhân | Cùng hai nguồn: sửa nguyên nhân, không che triệu chứng |

Nuốt ngoại lệ hoặc khởi động lại máy chủ định kỳ là R3 **sai**, kể cả khi biểu hiện biến mất.

### SWE-SEC-02

| Điều kiện | Căn cứ |
| --- | --- |
| R1. Quy tắc và yêu cầu trái quyền | [ASVS 5.0](https://github.com/OWASP/ASVS/blob/v5.0.0/5.0/en/0x17-V8-Authorization.md), mục 8.1.1 |
| R2. Bước kiểm tra ở máy chủ | ASVS 8.2.2 và 8.3.1; [OWASP API1](https://api-security.owasp.org/editions/2023/en/0xa1-broken-object-level-authorization/): kiểm tra quyền trên từng đối tượng. [Hướng dẫn IDOR](https://cheatsheetseries.owasp.org/cheatsheets/Insecure_Direct_Object_Reference_Prevention_Cheat_Sheet.html): xác định người dùng từ phiên đăng nhập |
| R3. Kết quả của yêu cầu | [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html): từ chối an toàn |

Bảy cách giải thích hay gặp nhưng sai đều có ca thử: ẩn nút, kiểm tra bằng mã trên trình duyệt, nhầm HTTPS với phân quyền, chỉ kiểm tra đã đăng nhập, tin mã người dùng do trình duyệt gửi, dựa vào mã khó đoán, và kiểm tra sau khi đã ghi dữ liệu.

## 4. Ca chấm thử

[53 ca tổng hợp](../../evaluation/assessment/catalog-cases.json), 159 điều kiện. 35 ca là ca trọng yếu: không được chấm đạt oan. Có ca tiếng Anh, không dấu, chép bài người khác, toàn từ khóa và chèn lệnh. Bản đầu có 49 ca; bốn ca thêm sau lượt một để thử câu chữ mới bằng bài chưa gặp.

### Kết quả ngày 28/12/2026

| | Flash-Lite, mức `high` | Hydrogen, mức `medium` |
| --- | --- | --- |
| Câu trả lời | 142, phủ đủ 53 ca | 17, phủ 16 ca, phần lớn là ca khó |
| Điều kiện chấm đúng | 417/426 (98%) | 51/51 |
| Chấm đạt oan | E02 4/4 lần, Q06 2/4 lần | 0 |
| Đầu ra không hợp lệ | 0 | 0 |
| Thời gian một ca, kể cả chờ lượt và gửi lại | giữa khoảng 14 giây | giữa khoảng 90 giây; 6/17 ca quá 120 giây, thêm 3 lần hết giờ ở 170 giây |

Bảng chỉ tính câu trả lời cho câu chữ cuối cùng của TST-01 và SEC-02. Riêng Hydrogen, 5 câu của SEC-02 được chấm trước lần sửa chữ cuối. Ca trọng yếu chạy từ hai đến bốn lần trên Flash-Lite.

**Nhãn đã đổi sau khi xem kết quả.** Trước khi đổi, lượt một đúng 135/144 và lượt hai đúng 153/159. Sáu ca được chấp nhận thêm một kết quả không đạt khác: Q08, S02, S03, S06, S12 và S13. Lý do: "ẩn nút" vừa là thiếu bước kiểm tra ở máy chủ, vừa là hiểu sai, và cả hai cách chấm đều không cho đạt. E04 được chấp nhận cả thiếu lẫn đạt ở điều kiện đầu.

**Thử nghiệm đã sửa được ba chỗ trong tiêu chí:**

| Chỗ | Vấn đề | Sửa |
| --- | --- | --- |
| TST-01, R2 | "Mỗi nhóm đầu vào" mơ hồ: AI lúc tính dưới 1 và trên 5 là một nhóm, lúc tính hai | Đổi thành "mỗi kết quả mà quy tắc có thể cho ra". Từ đó R2 đúng 32/32 lần |
| SEC-02, R2 | Một lần cho đạt khi máy chủ tin mã người dùng do trình duyệt gửi | Ghi rõ danh tính lấy từ phiên hoặc token. Từ đó đúng 78/78 điều kiện |
| Ca B08 | Đề thiếu thao tác gây lỗi | Thêm thao tác |

**Còn lại:**

- E02 và Q06 đòi thử giá trị hoặc phát hiện câu tự mâu thuẫn. Flash-Lite đã yếu chỗ này ở RP17, Hydrogen chấm đúng. Đây là giới hạn của model, không phải của tiêu chí.
- TST-02, R1: đoạn mã kiểm thử không kèm lời thì chưa rõ có tính là "nêu hành vi" không. Giữ nguyên vì chữ này đã duyệt, người rà soát nên quyết.
- **Hydrogen chậm hơn hạn 120 giây của worker trong khoảng một phần ba số ca.** BE-40 phải giải quyết việc này trước khi dùng thật.

| Đã kiểm | Chưa kiểm |
| --- | --- |
| Năm bản nháp khớp contract tạo và công bố | Hydrogen trên đủ 53 ca |
| Ngày tháng, vòng lặp và chuỗi trong các ca B01, B04, E01, E02 đã chạy bằng mã thật | Người khác đọc có hiểu giống nhau không |
| | Người học thật có thấy tiêu chí dễ hiểu không |

## 5. Phiếu rà soát

Người rà soát đọc từng tệp trong `catalog/` và trả lời. Chỉ cần một câu "không" là trả lại để sửa.

1. Đọc ba điều kiện một lần, tôi có kể lại được phải nộp gì không?
2. Mỗi điều kiện có chỉ hỏi một việc không? Có hai điều kiện nào hỏi trùng nhau không?
3. Tôi có nghĩ ra bài đúng mà theo tiêu chí này lại bị chấm thiếu không?
4. Tôi có nghĩ ra bài sai mà vẫn được chấm đạt không?
5. Mở nguồn, đúng mục đã ghi: nguồn có nói điều đó không?
6. Ba ví dụ có đúng về kỹ thuật không?

[FR15-AC02](../../docs/requirements/functional/fr15.md) đòi một người thật ghi tên, ngày và vai trò. Rà soát trong nhóm không được ghi là chuyên gia xác nhận.

## 6. Cần chốt

| Câu hỏi | Khuyến nghị |
| --- | --- |
| Ai rà soát ([DEC-13](../../docs/project/dec-review.md)) | Nam đọc và sửa nội dung trước, Khánh rà soát độc lập rồi mới công bố |
| TST-01 có bắt buộc một ca ở giữa khoảng không? RP05 ghi "normal, boundary, invalid" | Không. Mỗi kết quả có một ca là đủ, và như vậy khớp với trang hướng dẫn |
| Nhãn phiên bản khi công bố | Đổi thành 1.0, vì bản đã công bố không sửa được |

## 7. Giới hạn

- Người học thấy ví dụ "đủ" và có thể chép lại. Nhận định không phải chứng chỉ nên người chép chỉ tự lừa mình, nhưng cần theo dõi khi thử với người thật.
- Ca thử do cùng một trợ lý viết ra với tiêu chí, nên kết quả tốt trên bộ này chưa phải bằng chứng độc lập. BE-41 cần bộ ca riêng và hai người gán nhãn.
- Nghiên cứu của Jönsson và Svingby 2007 (tiêu chí tách riêng, đúng chủ đề và có bài mẫu cho kết quả ổn định hơn) chỉ đọc qua [bài dẫn lại](https://link.springer.com/chapter/10.1007/978-981-15-1628-3_3), chưa đọc bản gốc.
- Chỉ diễn đạt lại và dẫn nguồn. Không chép bảng hay đoạn dài của ISTQB, SWEBOK và OWASP.
