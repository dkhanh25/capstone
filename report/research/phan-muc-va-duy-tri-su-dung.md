---
type: "Research Proposal"
title: "Phân mức kỹ năng và cơ chế duy trì quá trình phát triển"
description: "Đề xuất dựa trên định hướng ngày 01/11/2026 và nghiên cứu nguồn, có giới hạn đánh giá và kế hoạch kiểm chứng."
tags: ["research", "requirements"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"title":"Requirements baseline 1.0","id":"B1","resource":"/docs/requirements/baseline-v1.md"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and bounded research sources"},{"id":"D11","resource":"/docs/decisions/d11.md","title":"Confirmed segment and reflection direction"}]
---

# Phân mức kỹ năng và cơ chế duy trì quá trình phát triển

Cập nhật sau yêu cầu finalize cùng ngày: tài liệu này giữ rationale và phương án nghiên cứu ban đầu. Hợp đồng hiện tại là [baseline 1.0](../../docs/requirements/baseline-v1.md), đã chốt role, rubric, kênh/lịch nhắc và ngưỡng chất lượng để thiết kế. Các chỗ còn viết “chưa chốt” bên dưới phản ánh giai đoạn đề xuất, không thay thế baseline; hiệu quả thực nghiệm vẫn chưa xác lập.

Định hướng do người dùng cung cấp ngày 01/11/2026 được lưu tại [D11](../../docs/decisions/d11.md). Cơ chế, phân mức và lịch review trong tài liệu này là đề xuất, chưa được kiểm chứng với sinh viên. Nguồn bên ngoài, vị trí nội dung và giới hạn được lưu tại [bản ghi nghiên cứu](../../docs/references/elicitation-2026-11-01.md).

## 1. Người dùng và giá trị sản phẩm

Tập trung vào sinh viên CS/IT chuẩn bị thực tập SWE. Nhóm này được kỳ vọng đã có đồ án, coursework, luyện lập trình hoặc ghi chép kỹ thuật; mức độ sẵn có, chất lượng và công sức cung cấp vẫn cần khảo sát. Không bắt buộc có kinh nghiệm doanh nghiệp.

Giá trị mong muốn: giúp sinh viên đối chiếu mục tiêu với điều đã thể hiện, chọn một hành động tiếp theo và nhìn lại thay đổi qua thời gian. Kết quả là một hồ sơ có căn cứ và một hướng phát triển có thể điều chỉnh. Hệ thống không cấp chứng nhận đạt chuẩn tuyển dụng.

Khuyến nghị làm mẫu đầu tiên với Backend để giới hạn dữ liệu và kiểm thử một luồng hoàn chỉnh. Đây là lựa chọn làm việc của bản đề xuất, chưa phải xác nhận Backend là role duy nhất. Các nhánh queue, caching và mở rộng lưu trữ là lựa chọn theo mục tiêu, không mặc định là điều kiện cho mọi cơ hội thực tập.

## 2. Phân mức có nguồn nhưng không tuyên bố chuẩn chung

Có các framework phân mức nghề nghiệp, nhưng không cần giả định một barem duy nhất cho mọi công ty. SFIA phân mức theo trách nhiệm và các thuộc tính như tự chủ, độ phức tạp; việc thêm một công nghệ không tự quyết định level nghề nghiệp. [R05](https://sfia-online.org/en/about-sfia/how-sfia-works)

Đề xuất tách **chủ đề** khỏi **độ sâu thực hiện trong một nhiệm vụ**. Các mức dưới đây là rubric nội bộ để thử nghiệm, không phải nhãn do nguồn công bố, không tương đương SFIA hay seniority:

| Mức làm việc đề xuất | Hành vi có thể quan sát | Minh chứng thích hợp |
| --- | --- | --- |
| L1 — Thực hiện có hướng dẫn | Chạy được ví dụ và mô tả phần đã thay đổi | Bản chạy, thay đổi so với hướng dẫn và lời giải thích |
| L2 — Tự triển khai trong phạm vi nhỏ | Tự làm một feature có yêu cầu rõ, kiểm tra đường đi chính và lỗi | Phần việc cá nhân, API/test hoặc demo và quyết định thiết kế |
| L3 — Giải thích và xử lý biến thể | Giải thích cơ chế liên quan, tìm lỗi và điều chỉnh khi yêu cầu đổi | Phân tích lỗi, kiểm thử bổ sung và giải thích đánh đổi |
| L4 — Lựa chọn và đánh giá trong ràng buộc | So sánh phương án, đo kết quả và nêu giới hạn | Thí nghiệm có điều kiện đo, kết quả và lý do chọn |

Không bắt buộc mọi kỹ năng của một người cùng mức. Đánh giá ở một tình huống nhỏ không tự suy rộng sang toàn bộ Backend. “Beginner” có thể là nhãn hiển thị sau pilot; tạm dùng hành vi cụ thể để tránh nhầm ý nghĩa.

Ví dụ authentication: guide của Spring cung cấp nhiệm vụ khởi đầu; tài liệu kiến trúc Spring Security hỗ trợ câu hỏi về filter chain; Full Stack Open có bài token và kiểm thử backend. Đây là căn cứ kỹ thuật cho nhiệm vụ, không tự chứng minh ranh giới L1–L4. [R06](https://spring.io/guides/gs/securing-web/), [R07](https://docs.spring.io/spring-security/reference/servlet/architecture.html), [R10](https://fullstackopen.com/en/part4/token_authentication/)

Caching và messaging cũng có bài nhập môn nhỏ trong Spring. Vì vậy “có Redis/RabbitMQ” không được mặc định cao hơn “biết authentication”; độ khó phụ thuộc yêu cầu và cách xử lý, không chỉ tên topic. [R08](https://spring.io/guides/gs/caching/), [R09](https://spring.io/guides/gs/messaging-rabbitmq/)

Mỗi nhận định cần tách ba trường: **mức hành vi đang được xem xét**, **mức đủ của minh chứng** và **nguồn minh chứng**. Ví dụ “L2 ở nhiệm vụ authentication; mới có tự mô tả; chưa đủ dữ liệu kiểm tra” hữu ích hơn “Backend 70%”. Tài liệu technical cá nhân có thể hỗ trợ hiểu biết; bài LeetCode có thể hỗ trợ cách giải bài và phân tích thuật toán, chưa chứng minh vận hành API.

## 3. Quy trình xây dựng dữ liệu

1. Khởi đầu bằng một tập nhỏ tiêu chí có thể đi qua bằng dự án của sinh viên: API, xác thực/phân quyền, lưu trữ và kiểm thử. Đây là mẫu đề xuất để pilot, không phải danh mục tuyển dụng đã xác nhận.
2. Dùng community roadmap/blog có tác giả, ngày và lập luận để phát hiện chủ đề; đối chiếu hành vi kỹ thuật bằng tài liệu chính thức hoặc course công khai. Roadmap không phải đáp án chuẩn về level. [R11](https://roadmap.sh/backend)
3. Với từng tiêu chí, lưu nguồn, ngày truy cập, phiên bản, nhiệm vụ quan sát, mức đề xuất, lý do gán mức, phạm vi và ví dụ chưa đủ cơ sở. Nếu nguồn không ghi level, đánh dấu nhãn do nhóm tổng hợp.
4. LLM hỗ trợ trích xuất và đề xuất mapping/nhãn; nhóm rà soát trước khi công bố catalog. Định nghĩa nhiệm vụ và rubric cần được rà soát chuyên môn khi có người phù hợp, không giả định đã tuyển được reviewer.
5. Thử trên các trường hợp tự mô tả, làm theo tutorial, tự triển khai, giải thích tốt nhưng thiếu artifact, và nguồn mâu thuẫn. Giữ riêng ví dụ phát triển và kiểm chứng.

Công khai trên mạng chưa đồng nghĩa có quyền sao chép toàn bộ. Trước mắt lưu link và tóm tắt do nhóm viết, kiểm tra quyền sử dụng trước khi nhập nội dung. Không cần xây crawler diện rộng trong MVP.

## 4. Khi không có input mới

Phải phân biệt: **không upload mới**, **không quay lại**, **chưa thực hiện hoạt động**, và **không tiến bộ**. Các trạng thái này không đồng nghĩa.

| Tình trạng | Đầu ra hệ thống vẫn có thể cung cấp | Điều không được tự suy ra |
| --- | --- | --- |
| Có hồ sơ cũ, chưa có artifact mới | Xem lại nhận định, giải thích một khoảng trống, chọn một nhiệm vụ nhỏ dựa trên hồ sơ hiện có | Năng lực đã tăng hoặc giảm |
| Đã học/làm bên ngoài, chưa cập nhật | Một câu hỏi hoặc form ngắn gắn với hoạt động: đã làm gì, kết quả nào, có link/ghi chú gì? | Người dùng không làm việc chỉ vì chưa nhập |
| Chưa bắt đầu hoặc bị vướng | Chọn lý do, chia nhỏ hoạt động, đổi kế hoạch hoặc tạm dừng | Bắt buộc tăng số lần nhắc |
| Không tương tác | Duy trì kết quả cũ có ngày đánh giá; nhắc theo cấu hình đã chọn và giới hạn gửi | Tự tạo dữ liệu tiến bộ hay diễn giải im lặng là yếu năng lực |
| Chưa có hồ sơ cá nhân | Mẫu minh họa, chọn mục tiêu và một bài khởi đầu có nguồn | Phân tích cá nhân hóa như thể đã biết sinh viên |

Trả lời một câu hỏi, sửa mapping hoặc nộp kết quả bài nhỏ cũng là input. Hệ thống có thể chủ động tạo cơ hội cập nhật, không cần buộc người dùng viết nhật ký dài. Nếu hoàn toàn không có tín hiệu mới, nhận định năng lực phải giữ nguyên căn cứ cũ; hệ thống vẫn phục vụ tra cứu và hỗ trợ bước tiếp theo.

## 5. Vòng sử dụng đề xuất cho MVP

`Một minh chứng ban đầu → nhận định có giải thích → chọn một bước nhỏ → phản hồi/kết quả → xem điều thay đổi → chọn bước tiếp theo`

Giá trị ngay lần đầu: từ một dự án hoặc coursework, trả về những liên hệ năng lực có căn cứ, phần chưa rõ và một hoạt động người dùng có thể chọn. Không đòi hồ sơ hoàn chỉnh trước khi tạo giá trị. Cá nhân hóa mặc định dùng mục tiêu và minh chứng; quỹ thời gian/deadline chỉ bổ sung khi người dùng thấy cần.

Ví dụ dựng: sau minh chứng “đã làm login”, hệ thống hỏi “Nếu token hết hạn, API của bạn phản hồi thế nào?”. Người dùng có thể trả lời ngắn, xem gợi ý, thử một test, báo đang vướng hoặc bỏ qua. Kết quả trả lời được lưu với nhãn nguồn, chưa tự thành bằng chứng thực thi. Nếu người dùng thêm test và kết quả, hệ thống mới có cơ sở đánh giá thêm phần đó.

Đề xuất các cơ chế:

- **Một hành động tiếp theo rõ ràng:** gắn với mục tiêu và minh chứng đang có; cho chọn câu hỏi, bổ sung artifact hoặc thực hành nhỏ. Bài nhỏ phải có điều kiện hoàn thành, căn cứ nội dung và đầu ra kỳ vọng.
- **Cập nhật ngắn:** hỏi về hoạt động cụ thể thay vì form trống; giữ nháp và cho hoàn tất sau. Có lựa chọn chưa làm, bị vướng, đổi mục tiêu.
- **Review theo nhịp người dùng:** đề xuất hàng tuần để pilot, có thể đổi, hoãn hoặc tắt. Mỗi nhắc gắn với một hoạt động; mở app hoặc click nhắc không tự hoàn thành hoạt động. Kênh gửi và giới hạn tần suất cần quyết định trước triển khai.
- **Phản hồi sau hành động:** hiển thị phần hiểu biết/minh chứng nào thay đổi và phần còn chưa rõ; tách tiến độ hoạt động, độ phủ minh chứng và nhận định năng lực.
- **Quay lại sau gián đoạn:** giữ thành quả cũ, hỏi tiếp tục/chia nhỏ/đổi mục tiêu/tạm dừng; không bắt nhập lại lịch sử hay trừ điểm năng lực do vắng mặt.

SDT cung cấp cơ sở cho lựa chọn chủ động và phản hồi về khả năng thực hiện. Đây là định hướng thiết kế, chưa chứng minh cơ chế của ứng dụng hiệu quả. [R01](https://selfdeterminationtheory.org/the-theory/)

Duolingo báo cáo thử nghiệm giảm ngưỡng hành động để duy trì streak cho kết quả giữ chân tốt hơn. Bài học chuyển sang đây là thử giảm công sức cập nhật; không sao chép tỷ lệ tác động hay mặc định một ngày phải có một tiến bộ kỹ thuật. [R03](https://blog.duolingo.com/improving-the-streak/)

Tạm hoãn streak theo ngày, bảng xếp hạng, mạng xã hội và tự động import. Có thể thử mốc cá nhân theo chu kỳ review sau khi luồng cốt lõi có giá trị. Accountability với bạn/mentor chỉ nghiên cứu sau; mô hình human support không phải bằng chứng rằng bot có tác dụng tương đương. [R04](https://www.jmir.org/2011/1/E30/)

## 6. Góc nhìn business và cách đo

Đề xuất mục tiêu sản phẩm là **tỷ lệ người đã bắt đầu quay lại thực hiện một bước phát triển có ý nghĩa**, theo nhịp đã chọn. DAU, số lần mở app hay số tin nhắn chỉ là chỉ số hỗ trợ. Công việc phát triển SWE có thể diễn ra ngoài nền tảng trong nhiều ngày; kỳ thi, đổi mục tiêu và đã có thực tập có thể tạo các lý do rời ứng dụng khác nhau.

Tách cohort mới, đã kích hoạt, có mục tiêu hoạt động, tạm dừng và đã đạt mục đích sử dụng. “Đã có thực tập” chỉ ghi khi người dùng tự báo; chưa có cơ sở quy kết ứng dụng tạo ra kết quả này. Với mô hình sinh viên dùng theo mùa ứng tuyển, cần kiểm tra willingness to pay và nguồn thu trước khi kết luận subscription là phù hợp.

Định nghĩa để pilot, chưa có ngưỡng nghiệm thu:

| Chỉ số | Sự kiện và mẫu số cần công bố |
| --- | --- |
| Activation | Số người mới đã xem ít nhất một nhận định có căn cứ và chọn một hành động / số người mới bắt đầu onboarding; khai báo cửa sổ đo |
| Quay lại có hành động | Số người đã kích hoạt quay lại sửa/bổ sung minh chứng, trả lời câu hỏi gắn tiêu chí hoặc ghi kết quả hoạt động trong tuần 2 / toàn bộ cohort đã kích hoạt đủ thời gian quan sát |
| Chu trình có minh chứng mới | Người tạo được chu trình hành động → artifact mới → xem lại nhận định trong 4 tuần / cohort đã kích hoạt đủ 4 tuần; báo riêng self-report và artifact |
| Tái tham gia | Người quay lại có hành động sau một chu kỳ review bị bỏ / số người đủ điều kiện đã bỏ chu kỳ; báo riêng đã nhắc và chưa nhắc |
| Giá trị và chất lượng | Khả năng giải thích lại kết quả, hoạt động phù hợp, nhận định thiếu căn cứ và chất lượng artifact theo rubric riêng |
| Chi phí và tác dụng phụ | Chi phí AI/người kích hoạt và/người có chu trình; tắt nhắc, phản hồi phiền, bỏ dở onboarding |

Theo Yardley và cộng sự, mức tương tác đủ để đạt mục tiêu có ý nghĩa hơn tối đa hóa sử dụng. Nguồn thuộc bối cảnh digital behavior change; nghiên cứu tại đây vẫn phải xác lập định nghĩa hành động có ích cho sinh viên. [R02](https://pubmed.ncbi.nlm.nih.gov/27745683/)

So sánh pilot: luồng đánh giá/kế hoạch cơ bản với luồng có hành động nhỏ, cập nhật ngắn và review có kiểm soát. Thống nhất thời gian theo dõi, cách phân nhóm và log trước khi chạy. Mẫu nhỏ dùng kiểm thử định tính và thống kê mô tả, không kết luận nhân quả hay mức tăng retention đáng tin nếu thiếu thiết kế và cỡ mẫu. Sau đó mới tách thử reminder hoặc cadence; thay tất cả cùng lúc không chỉ ra cơ chế nào gây tác động.

## 7. Đồng bộ yêu cầu và phần còn mở

[FR03](../../docs/requirements/functional/fr03.md), [FR06](../../docs/requirements/functional/fr06.md), [FR08](../../docs/requirements/functional/fr08.md), [FR09](../../docs/requirements/functional/fr09.md) được làm rõ; [FR13](../../docs/requirements/functional/fr13.md) được đề xuất đưa vào MVP và [FR16](../../docs/requirements/functional/fr16.md) bổ sung luồng tiếp tục khi chưa có artifact mới. Các yêu cầu chi tiết vẫn proposed. Xem [ma trận truy vết](../requirement-traceability.md).

Còn mở: tập role và rubric cụ thể; reviewer thực tế; dữ liệu sinh viên đủ dùng hay không; kênh/tần suất nhắc và ngân sách; thời gian follow-up; mức sẵn sàng trả tiền; chính sách xóa/lịch sử. Nghiên cứu trên mạng giúp chọn phương án thử trước, không thay thế nghiên cứu người dùng hoặc xác nhận yêu cầu.
