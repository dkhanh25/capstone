---
type: "Product Feasibility Review"
title: "RP02 — Giải pháp liên quan, hành vi cụ thể và khả năng thực hiện"
description: "Đối chiếu nguồn chính thức, walkthrough đề xuất, bao phủ nghiệp vụ và đánh giá độ phức tạp để pair review."
tags: ["report", "requirements", "RP02", "feasibility"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T16:13:29Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "mixed"
sources: [{"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/B approved and full design documentation required"}, {"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved; proceed to RP02"}, {"id": "RP02R", "resource": "/docs/references/rp02-related-solutions-evidence.md", "title": "Current capabilities and limits of comparison"}]
---

# RP02 — Giải pháp liên quan, hành vi cụ thể và khả năng thực hiện

**Trạng thái:** RP02 và hướng B được người dùng duyệt ngày 09/12/2026 theo [D18](../../docs/decisions/d18.md). Requirement/design/diagram phải đầy đủ cho phạm vi team chốt; implementation có trạng thái riêng. Nhận định phức tạp vẫn là định tính, chưa có benchmark hay cam kết lịch hoàn thành.

## 1. Những giải pháp nào thực sự liên quan?

Kiểm tra tài liệu chính thức ngày 09/12/2026; chưa đăng nhập chạy thử hay đo chất lượng. Bảng ghi điều nguồn xác nhận và câu hỏi cần đánh giá, không chấm sản phẩm khác là “không có” khi chưa thấy trong tài liệu.

| Nhóm giải pháp | Khả năng đã có căn cứ | Điều cần kiểm tra bằng cùng tác vụ |
| --- | --- | --- |
| roadmap.sh | Có [AI tạo lộ trình theo thông tin cung cấp](https://roadmap.sh/ai) và [ý tưởng project để thực hành](https://roadmap.sh/projects) | Với minh chứng và bối cảnh thay đổi, làm rõ công sức nối kết quả thực hiện với lần điều chỉnh kế hoạch |
| Exercism | Có [phân tích lời giải theo iteration](https://exercism.org/docs/using/feedback/automated) và [vòng mentoring–sửa lời giải](https://exercism.org/docs/using/feedback/guide-to-being-mentored) | Khi việc học nằm ngoài bài tập của nền tảng, cần xác định cách ghi nhận và review; chưa kết luận họ thiếu khả năng này |
| Trợ lý tổng quát có ngữ cảnh | [ChatGPT Projects](https://help.openai.com/en/articles/10169521-projects-in-chatgpt) dùng chats/files làm context; [Dot](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot) hỗ trợ công việc liên tục/chủ động | Một trợ lý được cấu hình tốt có thể làm được bao nhiêu phần của cùng workflow? Người dùng phải thiết lập, kiểm tra và sửa bao nhiêu? |
| Duolingo, tham khảo pattern | Có pattern [giảm rào cản tiếp tục](https://blog.duolingo.com/improving-the-streak/) và nghiên cứu [nhắc việc thích ứng](https://doi.org/10.1145/3394486.3403351) | Chỉ so cơ chế tiếp tục, không coi là đối thủ cùng miền SWE; không chuyển số liệu engagement thành dự báo kỹ năng |

**Hệ quả:** AI, roadmap, memory, feedback và reminder đều không tự là khác biệt. Hướng giá trị cần thử là một quy trình có đầu vào/đầu ra nhất quán, người dùng kiểm tra được căn cứ và tiếp tục được công việc qua các lần sửa. Đây là giả thuyết của đề tài, chưa phải khoảng trống thị trường đã chứng minh.

## 2. Cùng một tình huống thì sản phẩm phải làm gì?

Fixture đề xuất: người dùng muốn cải thiện **kiểm thử phần mềm**, có ghi chú kinh nghiệm và một đoạn mô tả/test đã làm; họ khai báo thời gian hiện có. Đây là dữ liệu minh họa để kiểm tra workflow, không giới hạn domain hay xác lập barem. Đánh giá theo hành vi cụ thể được định hướng bởi [CheckList](https://aclanthology.org/2020.acl-main.442/); quá trình review nối tiếp có pattern tương ứng ở [Exercism](https://exercism.org/docs/using/feedback/guide-to-being-mentored).

| Bước / trigger | Đầu ra quan sát được cần đặc tả | Ca thiếu/lỗi quan trọng |
| --- | --- | --- |
| Ghi mục tiêu và bối cảnh | User kiểm tra/sửa được mục tiêu, trọng tâm kỹ năng và thông tin thời gian | Mục tiêu quá rộng: yêu cầu làm rõ; ngoài catalog: nói giới hạn, không bịa tiêu chí |
| Thêm kinh nghiệm/minh chứng | Một bản ghi có nguồn, đóng góp và phiên bản; tự khai khác artifact | Không có dữ liệu: có đường bắt đầu; không tự nhận đã chứng minh kỹ năng |
| Yêu cầu phân tích | Đề xuất liên hệ tiêu chí–đoạn căn cứ, lý do và phần chưa rõ; cho chấp nhận/sửa/từ chối | Lỗi AI tách với chưa đủ căn cứ; không ghi kết luận không hợp lệ |
| Chọn hành động | Việc cần làm, lý do, căn cứ, đầu ra kỳ vọng và dấu hiệu hoàn thành; user chỉnh được | Có thể chọn làm rõ kinh nghiệm thay vì mặc định giao học thêm |
| Ghi kết quả và phản hồi | Kết quả gắn hoạt động, phần tự khai/artifact rõ; đề xuất giữ/đổi bước có lý do | Tick hoàn thành không tự nâng năng lực; phản hồi “không phù hợp” không bị bỏ qua |
| Thời gian giảm hoặc quay lại | Mở đúng việc đang lưu, xác nhận bối cảnh mới, cho thu nhỏ/đổi/hoãn/tạm dừng | Không có tín hiệu mới: giữ nhận định trước và ngày của nó; không tạo nợ nhiệm vụ |
| Sửa/xóa minh chứng khi đang xử lý | Kết quả gắn đúng đầu vào; dữ liệu cũ không trở thành kết quả hiện hành | Output trả muộn không ghi đè; xóa nguồn không làm xuất hiện lại nội dung |

Đây là **hợp đồng hành vi đề xuất**, chưa phải UC/AC cuối cùng hoặc test đã chạy. Với mọi giải pháp so sánh, dùng cùng mục tiêu, dữ liệu, thay đổi bối cảnh và tiêu chí đầu ra. Nếu không thể chạy một bước, ghi “chưa kiểm tra/không so trực tiếp”, không tự chấm thất bại.

## 3. Cụ thể hóa cá nhân hóa và đầu ra

Thay vì chỉ hiện một đoạn chat, bản kế hoạch cần cho user xem và sửa các phần sau: **mục tiêu hiện tại; trọng tâm/tiêu chí; căn cứ được dùng; điều chưa biết; hành động; lý do chọn; đầu ra kỳ vọng; kết quả thực hiện; phản hồi; thay đổi so với lần trước**. Hệ thống phải lưu được mối liên hệ giữa chúng. Cấu trúc này là thiết kế của nhóm; pattern feedback theo iteration ở Exercism và bối cảnh liên tục của trợ lý là cơ sở so sánh, không phải chứng nhận cho schema của mình.

Ba phép kiểm tra cá nhân hóa ban đầu:

- Giữ mục tiêu/minh chứng, giảm thời gian khả dụng: hành động được thu nhỏ/đổi hoặc giải thích vì sao giữ nguyên; user quyết định.
- Giữ bối cảnh, thêm kết quả có căn cứ: phần nhận định/kế hoạch liên quan được đề xuất xem lại; chỉ rõ dữ liệu mới dẫn tới thay đổi nào.
- Không thêm kết quả, chỉ quay lại app: có thể khôi phục ngữ cảnh và sửa kế hoạch, nhưng không được báo kỹ năng đã tăng.

Trợ lý tổng quát có thể được hướng dẫn làm tương tự. Cần kiểm tra xem sản phẩm có giảm công sức tổ chức, sửa và tìm lại căn cứ hay không; không lấy “LLM trả được JSON” làm bằng chứng khác biệt.

## 4. Có bao phủ toàn bộ nghiệp vụ đã nêu không?

Tách **chu trình đã duyệt** với **mọi biến thể từng brainstorm**. Bảng sau chỉ là inventory review, không duyệt lại FR hay hồi sinh mọi constraint của baseline cũ.

| Nhóm nghiệp vụ / FR liên quan | Cách đưa vào đặc tả sản phẩm hoàn chỉnh | Điều còn cần quyết định |
| --- | --- | --- |
| Không gian riêng, mục tiêu, tiêu chí — FR01–FR03 | Quản lý dữ liệu cá nhân, mục tiêu sửa được và tiêu chí có nguồn | Actor/quyền, thay mục tiêu, số mục tiêu đồng thời |
| Minh chứng — FR04 | Lưu/sửa/xóa, nguồn/đóng góp/revision | Loại input, giới hạn và cách bắt đầu khi chưa có evidence |
| Mapping/nhận định/gap — FR05–FR07 | Đối sánh có căn cứ, rà soát và giải thích phần chưa rõ | Rubric, mức, xử lý mâu thuẫn và gán nhãn đánh giá |
| Kế hoạch, kết quả, phản hồi — FR08–FR10 | Action sửa được, review, mức hữu ích, lịch sử thay đổi | Lifecycle, cách cá nhân hóa, ý nghĩa hoàn thành |
| Tiếp tục và nhắc review — FR13, FR16 | Tự nguyện quay lại, giữ ngữ cảnh; nhắc có kiểm soát | Kênh/cadence/snooze; không mặc định lịch hằng ngày |
| Catalog — FR15 | Có quá trình cập nhật tiêu chí/nguồn và version | Ai duy trì, cách review nội dung, phạm vi dữ liệu ban đầu |
| Tự đánh giá/ý kiến ngoài, tiêu chí cá nhân — FR11–FR12 | Có thể ghi như thông tin có attribution nếu chọn | Chỉ nhập ý kiến hay có mentor account? Custom criterion tác động so sánh ra sao? |
| Import — FR14 | Phương án tiện nhập dữ liệu cần so với nhập thủ công | Connector, quyền, đồng bộ/sửa/xóa/dedup; chưa tự đưa vào scope |

**Kết luận bao phủ:** có đường đặc tả cho chu trình đã duyệt. Chưa thể khẳng định “đáp ứng mọi use case” khi actor, catalog và AC còn chưa chốt. RP03–RP08 phải giải quyết các cột còn mở; các feature lựa chọn cần disposition rõ ở RP04. Phạm vi sản phẩm không bị thu nhỏ theo thứ tự sprint.

Các nghĩa vụ chất lượng cũng phải được tính vào công sức, không chỉ feature: **NFR01/NFR07** về quyền và vòng đời dữ liệu; **NFR02/NFR04/NFR08** về truy vết, độ mới và hợp đồng nghiệp vụ; **NFR03/NFR06** về lỗi, độ trễ/tải/chi phí; **NFR05/NFR09** về khả dụng và chất lượng ngữ nghĩa AI. Đây là các nhóm cần refine ở RP06, chưa tái duyệt ngưỡng số hoặc cửa sổ retention trong bản cũ. Đặc tả và kiểm chứng chúng là điều kiện để kết luận khả thi, không phải phần việc được bỏ qua vì chưa có benchmark.

## 5. Độ phức tạp nằm ở đâu?

Đây là **đánh giá kỹ thuật định tính của trợ lý**, không phải số liệu từ các nguồn so sánh hoặc estimate đã được nhóm xác nhận. Trung bình: nghiệp vụ hữu hạn, phần lớn kiểm tra theo trạng thái. Cao: thêm nhiều ràng buộc phiên bản hoặc cần đánh giá ngữ nghĩa. Rất cao: phải duy trì hệ sinh thái dữ liệu/tích hợp lớn hay chứng minh hiệu quả dài hạn.

| Hạng mục | Mức sơ bộ | Vì sao / cách kiểm soát cần nghiên cứu |
| --- | --- | --- |
| Workspace, mục tiêu, evidence, hoạt động | Trung bình | Quyền sở hữu và lifecycle; không chỉ form CRUD nhưng trạng thái kiểm thử được |
| Review/history và dữ liệu thay đổi | Cao | Phụ thuộc giữa mục tiêu, evidence, nhận định và plan; cần quy tắc current/stale/history/xóa |
| Catalog/rubric | Cao; toàn SWE ở độ sâu đồng đều là rất cao | Nguồn có chất lượng, nhãn mức, ví dụ và review nội dung; LLM không thay được công việc này |
| Inference/feedback có căn cứ | Cao | Quote đúng chưa bảo đảm ngữ nghĩa đúng; cần dữ liệu gán nhãn, sửa tay, abstention và test lỗi |
| Cá nhân hóa plan/re-entry | Cao nhưng giới hạn được | Dùng thông tin user cung cấp, lựa chọn hữu hạn và giải thích; không giải bài toán tối ưu lịch đời sống |
| Nhắc review | Trung bình với một cơ chế rõ; cao nếu nhiều kênh/thích ứng ML | Quyền bật/tắt, timezone, pause/dedup và trạng thái gửi; chưa cần bandit để có workflow |
| Import repository/tệp đa định dạng, chạy code | Cao–rất cao | Quyền, đồng bộ, parser, sandbox, kết quả thực thi; cần quyết định riêng, không nhập ngầm vào “phân tích evidence” |
| Đo usefulness so với đo tăng năng lực dài hạn | Cao so với rất cao | Test hành vi và review gợi ý không chứng minh học tốt hơn; nghiên cứu dài hạn cần người tham gia/thời gian |

Nguồn như [Exercism](https://exercism.org/docs/using/feedback/automated) và [nghiên cứu notification Duolingo](https://doi.org/10.1145/3394486.3403351) cho thấy từng năng lực bổ sung có workflow/evaluation riêng; chúng không chứng minh estimate của nhóm. CheckList gợi ý kiểm tra các hành vi/lỗi cụ thể thay vì dựa vào một chỉ số tổng, nhưng không cung cấp ngưỡng đạt cho dự án.

## 6. Với mức đó, nên thực hiện được những gì?

**Hướng B đã được duyệt:** giữ đầy đủ chu trình, giới hạn độ rộng dữ liệu và mức tự động hóa theo các quyết định scope tiếp theo. Hồ sơ requirement/design/diagram vẫn phải đủ cho mọi chức năng team chốt. Đây là giới hạn vận hành/nội dung cần chốt, không đổi sản phẩm thành một báo cáo demo.

| Hướng | Kết quả có thể theo đuổi | Giới hạn và ảnh hưởng |
| --- | --- | --- |
| A. Workspace CRUD + gợi ý chat | Dễ có sản phẩm chạy sớm | Chưa đủ để thể hiện chu trình đã duyệt nếu thiếu trace/review/replan; chỉ dùng làm bước xây dựng |
| B. Chu trình đầy đủ, tự động hóa có giới hạn — đề xuất | Catalog có nguồn/version; evidence thủ công; inference có rà soát; action/result/feedback/replan/history; re-entry và nhắc có kiểm soát | Phức tạp trung bình–cao; cần đánh giá dữ liệu/model sớm. Catalog đủ để kiểm tra nhiều tình huống nhưng không hứa mọi kỹ năng đều được hỗ trợ |
| C. Chu trình đầy đủ + tự động thu thập/chạy code/mentor network/thích ứng notification | Nhiều tiện ích hơn | Thêm các hệ thống khó độc lập; chưa đủ bằng chứng nhân lực/dữ liệu/thời gian để coi là mặc định |

Hướng B vẫn giữ khoảng đào sâu inference: chuẩn bị input theo phiên bản, chọn ngữ cảnh, kiểm tra căn cứ, xử lý kết quả cũ, đo chất lượng/latency/usage và thử tái sử dụng input. Đây là các câu hỏi thiết kế/thử nghiệm, chưa duyệt Feature Store, vector database, worker hay service riêng. Không cần huấn luyện/phát hành mô hình để có chiều sâu kỹ thuật.

Nếu sau này chọn FR14/custom criteria/mentor account, cần bổ sung đầy đủ UC và thiết kế; không gắn nhãn “sprint sau” để giấu scope. Nếu giữ input thủ công, UX nhập và giá trị nhận lại phải được thử vì đây là rủi ro sử dụng thực tế.

## 7. Điều kiện để nói khả thi và cách kiểm chứng

1. **Đặc tả được:** các bước mục 2 có actor/input/output/alternative/exception và FR/NFR nhất quán sau RP03–RP08.
2. **Có nội dung dùng được:** thử hiệu chỉnh một mẫu criterion cùng ca đủ/thiếu/mâu thuẫn, xác định công sức mở rộng catalog và nguồn/reviewer thực tế ở RP05.
3. **Có cách kiểm tra AI:** protocol nhãn và lỗi ở RP14; sau khi đủ thiết kế, thử inference trên dữ liệu được phép. Không khẳng định đạt chất lượng khi chưa đo.
4. **Giữ chu trình khi lỗi:** manual edit và kết quả đã lưu vẫn hữu ích; chỉ thay đổi trạng thái/hồ sơ theo input hợp lệ, không để output LLM tự quyết quyền hoặc skill progress.
5. **Có baseline công bằng:** cùng hồ sơ và tác vụ, trợ lý cấu hình tốt; ghi setup, sửa tay, truy vết, tính khả thi của bước tiếp theo, lỗi và trường hợp không có kết quả. Định hướng bởi [CheckList](https://aclanthology.org/2020.acl-main.442/) và khả năng context của [Projects](https://help.openai.com/en/articles/10169521-projects-in-chatgpt), không phải test đã chạy.

Thiếu lịch học phần, thời gian thực tế của hai thành viên, dataset và kết quả thử model thì chưa có cơ sở đưa số tuần hoặc ngân sách cam kết. Tính làm được của phần mềm và tính hiệu quả giáo dục là hai kết luận khác nhau.

## 8. Mục tiêu thực dụng để mang sang FR/NFR

- **Truy vết:** mỗi đề xuất quan trọng nối được mục tiêu/tiêu chí, evidence revision và lý do; sửa/xóa có hành vi xác định.
- **Cá nhân hóa:** thử thay bối cảnh hoặc thêm kết quả, quan sát sự điều chỉnh phù hợp và user sửa được; không lấy độ dài văn bản làm thước đo.
- **Tiếp tục:** khôi phục đúng việc sau gián đoạn; không có dữ liệu mới thì không báo tăng năng lực.
- **Chất lượng và chi phí:** chất lượng mapping/feedback, lỗi ngữ nghĩa, độ trễ/usage và công sức review được đo riêng, có mẫu số/điều kiện.

Đây là hướng metric, chưa phải NFR cuối. Các pattern tham khảo và tài liệu hiện hành nằm trong [ledger RP02](../../docs/references/rp02-related-solutions-evidence.md); lý thuyết nằm ở RP00/RP01. Không tự gán phần trăm đạt hoặc mục tiêu tuyển dụng.

**Review đã hoàn tất:** người dùng chọn hướng B và yêu cầu hồ sơ đầy đủ như mạch báo cáo mẫu. [RP03](rp03-actors-domain-rules.md) là lượt tiếp theo. Biến thể FR11–FR14, catalog và các ngưỡng vẫn chốt đúng milestone, không mặc định tất cả từng brainstorm đều được duyệt.
