---
type: "Research Instrument"
title: "Bản phác thảo elicitation và các khoảng trống cần làm rõ"
description: "Tài liệu làm việc để thảo luận phạm vi, ý nghĩa đánh giá và bằng chứng cần thu thập cho Option C."
tags: ["research", "requirements", "ideation"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-11-01T09:44:11Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"title":"Requirements baseline 1.0","id":"B1","resource":"/docs/requirements/baseline-v1.md"},{"id":"U20261101","resource":"/docs/references/elicitation-2026-11-01.md","title":"User direction and research, 2026-11-01"},{"id":"project-context","resource":"/docs/project/overview.md","title":"Current project brief"},{"id":"open-questions","resource":"/docs/project/open-questions.md","title":"Canonical question register"},{"id":"requirements-baseline","resource":"/docs/requirements/overview.md","title":"Candidate requirements and business rules"},{"id":"elicitation-draft","resource":"/report/requirement-elicitation.md","title":"Current Vietnamese elicitation draft"}]
---

# Bản phác thảo elicitation và các khoảng trống cần làm rõ

Sau yêu cầu finalize ngày 01/11/2026, xem [baseline 1.0](../../docs/requirements/baseline-v1.md) cho đặc tả hiện tại và [question register](../../docs/project/open-questions.md) cho nghĩa vụ thực hiện còn lại. Tài liệu này là lịch sử vòng ideation, không còn là danh sách toàn bộ quyết định sản phẩm đang để ngỏ.

Bổ sung 01/11/2026: giữ tài liệu này như bản câu hỏi của vòng đầu. Người dùng đã làm rõ nhóm chuẩn bị thực tập và hướng cá nhân hóa/phản tư; các câu hỏi tương ứng bên dưới không còn hoàn toàn chưa có định hướng. Xem [đề xuất hiện tại](phan-muc-va-duy-tri-su-dung.md), [D11](../../docs/decisions/d11.md) và [question register](../../docs/project/open-questions.md) để phân biệt điều đã chốt với điều còn mở. Rubric, tính đủ của dữ liệu và hiệu quả giữ chân vẫn cần kiểm chứng.

Ngày 18/10/2026. Đây là tài liệu ideation để thảo luận cùng nhóm, chưa phải kết quả phỏng vấn hay quyết định phạm vi. Các ví dụ dưới đây được dựng để kiểm tra cách hiểu sản phẩm. Yêu cầu chuẩn vẫn nằm trong [danh mục FR/NFR](../../docs/requirements/index.md); câu hỏi chính thức nằm trong [Q01–Q12](../../docs/project/open-questions.md). Tài liệu này không thay đổi trạng thái chấp thuận của các yêu cầu đó.

## 1. Nhận định từ tài liệu hiện tại

Hướng Option C đã được chọn. [Bản thảo elicitation](../requirement-elicitation.md) đã có bối cảnh, vấn đề, mục tiêu, proto-persona, UN01–UN05, hành trình, FR/NFR, ca sử dụng và kế hoạch nghiên cứu. [Bộ biểu mẫu](ke-hoach-va-bieu-mau.md) đã có phỏng vấn theo hành vi, kiểm thử thủ công, tổng hợp phát hiện và xác nhận yêu cầu.

Điểm còn thiếu chủ yếu là cơ sở để chốt các lựa chọn: ai cần sản phẩm trước; họ đang ra quyết định gì; dữ liệu nào thực sự có thể cung cấp; hệ thống có quyền kết luận đến đâu; và điều gì chứng minh một đề xuất có ích. Thêm nhiều tính năng chưa giải quyết được các khoảng trống này.

## 2. Những nội dung có thể bổ sung vào chương ngay

| Nội dung nên làm rõ | Phác thảo có thể viết hiện tại | Phần phải chờ bằng chứng |
| --- | --- | --- |
| Tình huống kích hoạt | Sinh viên chuẩn bị ứng tuyển hoặc nhận phản hồi sau dự án và cần chọn việc phát triển tiếp theo; đây là các tình huống giả định để kiểm tra | Tình huống nào phổ biến, gây khó và đủ quan trọng với nhóm mục tiêu |
| Quy trình hiện tại | Đặt câu hỏi về cách đọc JD/roadmap, hỏi người có kinh nghiệm, xem lại dự án và chọn hoạt động; chưa mô tả đây là hành vi đã quan sát | Các bước thực tế, công cụ, công sức và kết quả của từng người |
| Kết quả người dùng cần | Một quyết định có căn cứ: ưu tiên tiêu chí nào, vì sao và cần tạo minh chứng gì | Người dùng có hiểu và thay đổi quyết định nhờ kết quả này không |
| Ý nghĩa của đánh giá | Phân biệt công nghệ được nhắc đến, đóng góp được mô tả, sản phẩm quan sát được và nhận định theo rubric | Rubric, mức đích và cách xử lý bất đồng được người rà soát đồng ý |
| Cách xử lý thiếu thông tin | Thiếu minh chứng dẫn tới câu hỏi bổ sung hoặc hoạt động làm rõ; chưa tự suy ra thiếu năng lực | Người dùng sẵn sàng bổ sung gì, câu hỏi nào có giá trị |
| Cá nhân hóa | Thảo luận mục tiêu, khoảng cách, thời gian, điều kiện thực hiện và ưu tiên cá nhân | Biến nào thực sự làm thay đổi lựa chọn hoạt động và khả thi để thu thập |
| Phạm vi và phương án loại bỏ | Trình bày một luồng hoàn chỉnh, kèm lý do tạm hoãn import, nhắc lịch, nhiều role và tính năng mở rộng | Quyết định nhóm về phần bắt buộc và khả năng thực hiện |
| Phương pháp elicitation | Phân tích tài liệu đã có; phỏng vấn và walkthrough ở thì dự kiến | Ghi chép thật, phát hiện, bằng chứng ngược và yêu cầu được sửa sau nghiên cứu |

Các dòng này là gợi ý bổ sung chiều sâu cho các mục 2, 4–5, 7 và 11–12 hiện có, không cần tạo một chương lặp lại toàn bộ danh mục tính năng.

## 3. Khoảng trống cần lấp và cách lấp

Ưu tiên dưới đây là thứ tự thảo luận đề xuất, chưa phải cam kết của nhóm.

| Ưu tiên / câu hỏi gốc | Khoảng trống quyết định | Bằng chứng hoặc đầu ra cần có | Ảnh hưởng |
| --- | --- | --- | --- |
| Trước tiên — Q02 | Người dùng đầu tiên là người chuẩn bị thực tập hay người đã có trải nghiệm cần phát triển lên mức tiếp theo? Role và mức đích cụ thể là gì? | Một mô tả tuyển người nghiên cứu, tình huống sử dụng chính và xác nhận phạm vi của nhóm | FR02–FR03; toàn bộ dữ liệu đánh giá |
| Trước tiên — Q07 | Giá trị cốt lõi là hiểu minh chứng, chọn việc tiếp theo hay theo dõi quá trình? | Một tình huống đầu-cuối được nhóm chọn và kiểm tra với người dùng | Thứ tự ưu tiên MVP; UC01–UC06 |
| Trước tiên — Q03/Q06 | Ai xác định tiêu chí role và giữ cho chúng đáng tin? | Mẫu tiêu chí có nguồn, phiên bản, điều kiện sử dụng, hành vi quan sát và người/quy trình rà soát thực tế | FR03, FR15 |
| Trước tiên — Q04/Q06 | “Được hỗ trợ bởi minh chứng” khác “đạt mức đích” thế nào? | Rubric mẫu, ví dụ tích cực/không đủ/mâu thuẫn và cách giải quyết bất đồng | FR05–FR07; NFR02 |
| Tiếp theo — Q05 | Người dùng có gì ngoài tự mô tả? Phần việc cá nhân trong đồ án nhóm có rõ không? | Walkthrough với một dự án thật được phép sử dụng; ghi những trường nhập khó và tài sản không thể chia sẻ | FR04–FR06, FR11 |
| Tiếp theo — Q04 | Sinh viên chấp nhận mapping thì điều gì được xác nhận? | Quy tắc phân biệt xác nhận ý nghĩa mô tả với xác nhận năng lực; tình huống sửa/từ chối và dấu vết nguồn | FR05–FR06; tránh biến đồng ý thành chứng nhận |
| Tiếp theo — Q08 | Kế hoạch được cá nhân hóa bằng những ràng buộc nào và lấy hoạt động từ đâu? | Ví dụ cùng một gap nhưng khác quỹ thời gian/điều kiện; hoạt động có đầu ra, nguồn nếu có và tiêu chí hoàn thành | FR08 |
| Tiếp theo — Q10 | Xóa minh chứng ảnh hưởng thế nào tới lịch sử đánh giá và dữ liệu đã gửi xử lý? | Quyết định vòng đời cho dữ liệu gốc, trích đoạn, kết quả suy ra và snapshot; làm rõ phần xóa và phần còn giữ | FR04, FR09; NFR01/02/04/07 |
| Trước nghiệm thu — Q11/Q12 | Chứng minh hữu ích, đúng căn cứ và tiến bộ bằng cách nào? | Điều kiện đo, baseline, người rà soát, dữ liệu kiểm chứng tách biệt và ngưỡng thống nhất sau pilot | Kế hoạch đánh giá; NFR05–NFR06 |
| Theo mốc đồ án — Q01/Q09 | Có bao nhiêu thời gian, ngân sách và nguồn lực để hoàn thành? | Mốc học kỳ, đầu ra bắt buộc, quỹ thời gian nhóm, ngân sách vận hành | Phạm vi, kiến trúc và khả năng theo dõi dài hạn |

Có một căng thẳng cần giải quyết rõ: giữ lịch sử để truy vết và xóa dữ liệu cá nhân có thể xung đột. Không thể mặc định vừa giữ toàn bộ snapshot vừa xóa hoàn toàn mọi nội dung nguồn. Đây là câu hỏi đã thuộc Q10, cần quyết định trước khi chốt hợp đồng lưu trữ.

## 4. Thí nghiệm tư duy: cùng đi qua một dự án

**Ví dụ dựng để thảo luận, không phải dữ liệu người tham gia hoặc tiêu chí chuẩn đã duyệt.** Tạm dùng mục tiêu Backend ở mức đầu vào để có đối tượng cụ thể; Q02 vẫn mở.

Sinh viên ghi: “Nhóm em làm hệ thống bán hàng bằng Spring Boot và PostgreSQL. Em phụ trách API đơn hàng.”

1. **Thu nhận minh chứng — FR04:** hệ thống có mô tả công nghệ và phần việc tự khai. Cần hỏi tiếp một quyết định hoặc vấn đề mà sinh viên trực tiếp giải quyết, đầu ra liên quan và kết quả quan sát được. Link dự án chưa chứng minh ai đã làm phần nào.
2. **Đối sánh — FR05:** có thể đề xuất tiêu chí liên quan đến API và lưu trữ dữ liệu, kèm đoạn hỗ trợ. Chưa đủ dữ liệu để suy ra xử lý giao dịch, tối ưu hiệu năng hoặc mức thành thạo framework.
3. **Đánh giá — FR06:** nhãn nguồn là tự mô tả; độ đủ của minh chứng được xét riêng. Việc người dùng chấp nhận mapping chỉ thể hiện họ đồng ý về liên hệ đó, chưa phải chuyên gia xác nhận đạt chuẩn.
4. **Khoảng cách — FR07:** nếu tiêu chí mẫu cần xử lý hai yêu cầu mua món hàng cuối cùng, hệ thống nêu chưa đủ cơ sở kết luận, thay vì khẳng định sinh viên không biết xử lý đồng thời.
5. **Hành động — FR08:** nếu sinh viên đã có phần triển khai phù hợp, bước tiếp theo có thể là bổ sung giải thích và kiểm thử. Nếu chưa làm được, có thể chọn hoạt động học và thực hành. Hai loại khoảng trống này dẫn đến hai hành động khác nhau.
6. **Đánh giá lại — FR09:** sinh viên bổ sung thiết kế, phần đóng góp và kết quả kiểm thử. Lần đánh giá mới ghi nhận phần nào có cơ sở mới theo cùng tiêu chí; không tự tăng điểm chỉ vì hoạt động được đánh dấu hoàn thành.

Qua ví dụ này, cần hỏi: đầu ra nào đủ hữu ích để sinh viên quay lại; bao nhiêu thông tin là quá nhiều để nhập; và ai đủ khả năng đánh giá nhận định ở bước 3–4? Nếu ba câu này chưa rõ, giao diện hay mô hình AI tốt hơn cũng chưa giải quyết được vấn đề sản phẩm.

## 5. Các phương án đáng đem ra ideation

### 5.1. Lối vào sản phẩm

- **Đi từ mục tiêu:** phù hợp người đã biết role muốn theo; cần bộ tiêu chí đủ rõ trước khi nhập minh chứng.
- **Đi từ dự án:** bắt đầu bằng việc đã làm và tìm hiểu nó thể hiện gì; vẫn cần chọn role/mức trước khi đưa ra gap theo mục tiêu. Đây là phương án tương tác cần nghiên cứu, chưa thay UC03 hiện tại.
- **Đi từ cơ hội ứng tuyển/JD:** gần một quyết định có hạn chót, nhưng làm tăng nhu cầu đọc JD và xử lý chất lượng nguồn. Nên thử thủ công trước khi đề xuất thêm chức năng.

Đề xuất mang ra thảo luận: chọn một lối vào chính cho prototype; giữ các lối còn lại như phương án so sánh. Nghiên cứu trường hợp sinh viên chưa có minh chứng cũng cần thiết: có thể chưa phù hợp nhóm đầu tiên, hoặc cần hoạt động khởi đầu riêng.

### 5.2. Ý nghĩa “cá nhân hóa”

Tối thiểu có thể xét role/mức đích, minh chứng hiện có và khoảng trống được giải thích. Các ràng buộc thời gian, deadline, môi trường thực hành và sở thích hoạt động là ứng viên cần kiểm tra. Một phép thử hữu ích: giữ nguyên role và gap, thay quỹ thời gian hoặc điều kiện làm dự án; yêu cầu nhóm giải thích vì sao kế hoạch nên đổi. Nếu chỉ thay tên người dùng trong cùng một roadmap, giá trị cá nhân hóa chưa rõ.

### 5.3. Phạm vi của nhận định

Đề xuất khởi đầu bằng khả năng hỗ trợ ra quyết định có căn cứ và thể hiện mức đủ của minh chứng. Tuyên bố “đạt trình độ junior” cần cơ sở rộng hơn: rubric theo role, nhiều tình huống, người rà soát và giới hạn áp dụng. Không nên dùng một điểm tổng duy nhất trước khi xác định nó đo điều gì.

## 6. Vòng làm rõ đầu tiên

Ba câu hỏi nên trả lời trước:

1. Hãy chọn một người cụ thể mà nhóm muốn giúp trước: họ đang ở giai đoạn nào và gần đây phải đưa ra quyết định nghề nghiệp/học tập gì? Có thể dùng trải nghiệm của nhóm làm điểm xuất phát, ghi rõ đó là tự thuật ban đầu.
2. Nếu chỉ giữ một kết quả có giá trị sau buổi sử dụng đầu tiên, nhóm chọn hiểu mình đã thể hiện điều gì, chọn việc nên làm tiếp hay theo dõi tiến bộ? Lý do từ tình huống nào?
3. Với một đồ án hoặc trải nghiệm gần đây có thể mô tả an toàn, nhóm có thể cung cấp phần việc cá nhân, một quyết định, một đầu ra và một kết quả quan sát nào?

Từ câu trả lời, đi tiếp theo thứ tự: dựng một tình huống → làm mẫu tiêu chí và rubric → đối chiếu thủ công → xác định dữ liệu tối thiểu → kiểm tra với người dùng → sửa điều kiện nghiệm thu của FR liên quan. Backend, tập tiêu chí nhỏ và nhập mô tả thủ công hiện là gợi ý làm việc, chưa được chuyển thành quyết định đã duyệt.

## 7. Khi nào đưa nội dung vào baseline

Ghi riêng điều nhóm quyết định, điều người dùng thực tế cho thấy và điều vẫn là giả thuyết. Khi có thay đổi hành vi, cập nhật FR/NFR gốc, overview, ca sử dụng, ma trận truy vết và bản thảo báo cáo; không chỉ sửa tài liệu này. Tạo quyết định có ngày/phạm vi khi nhóm thực sự đồng ý. Phát hiện nghiên cứu chỉ được ghi sau khi có nguồn ẩn danh theo bộ biểu mẫu.

Buổi ideation có thể cho ra phạm vi và giả thuyết rõ hơn; bằng chứng nhu cầu, độ đúng của rubric và hiệu quả vẫn cần nghiên cứu tương ứng.
