---
type: "Report Draft"
title: "Tìm hiểu yêu cầu của nền tảng hỗ trợ phát triển năng lực Software Engineering cá nhân hóa"
description: "Tìm hiểu yêu cầu của nền tảng hỗ trợ phát triển năng lực Software Engineering cá nhân hóa."
tags: ["requirement-elicitation.md"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:08:31Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "mixed"
sources: [{"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 functional scope proposal"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "Complete documentation independent of implementation"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 accepted and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "RP00 audience, goal and personalization direction"}, {"id": "D14", "resource": "/docs/decisions/d14.md", "title": "Complete report and incremental execution, 2026-12-06"}, {"title": "Requirements baseline 1.0", "resource": "/docs/requirements/baseline-v1.md", "id": "B1"}, {"id": "U20261101", "resource": "/docs/references/elicitation-2026-11-01.md", "title": "User direction and research, 2026-11-01"}, {"id": "S01", "resource": "/report/sources/kick-off-extracted.md", "title": "Historical kick-off proposal"}, {"id": "S02", "resource": "/report/sources/ideation-extracted.md", "title": "Ideation proposal and annotations"}, {"id": "S04", "resource": "/report/sources/chat-evidence.md", "title": "Agenda kick-off project chat excerpts"}, {"id": "S05", "resource": "/report/sources/chat-evidence.md", "title": "Topic-selection project chat excerpts"}, {"id": "requirements-baseline", "resource": "/docs/requirements/overview.md", "title": "Canonical English requirement baseline"}]
x-baseline-version: "1.0"
---

# Tìm hiểu yêu cầu của nền tảng hỗ trợ phát triển năng lực Software Engineering cá nhân hóa

> Nguồn report hiện hành là main.tex và [RP04](research/rp04-functional-requirements.md). Bản elicitation này là lịch sử; không dùng các scope/AC/số liệu cũ để thay scope RP04 đã duyệt; rubric hiện hành đang review ở RP05.

> [D18](../docs/decisions/d18.md) duyệt RP02/hướng B và yêu cầu hồ sơ đầy đủ, độc lập implementation. [RP03](research/rp03-actors-domain-rules.md) và [domain contract](../docs/domain/behavior-contracts.md) là đề xuất hiện hành về actor/quyền/BR; ma trận lịch sử dưới đây chưa đồng bộ chi tiết FR/UC.

> Định hướng hiện hành: [D16](../docs/decisions/d16.md), RP00 đã duyệt với phạm vi kỹ năng Software Engineering. Nội dung lịch sử dưới đây cần đồng bộ khi refine FR/UC; lời văn [RP01](research/rp01-context-problem.md) đang chờ review.

> Bản thảo lịch sử, không phải nguồn báo cáo hiện hành. Soạn toàn bộ báo cáo tại [main.tex](main.tex) theo [execution plan](execution-plan.md) và [D14](../docs/decisions/d14.md); các phạm vi/chỉ tiêu cũ dưới đây cần rà lại trước khi tái sử dụng.

Định nghĩa yêu cầu chuẩn được duy trì bằng tiếng Anh trong [danh mục yêu cầu](../docs/requirements/index.md). Tài liệu này là bản trình bày tiếng Việt; khi thay đổi một FR/NFR, cập nhật tệp chuẩn và các bảng liên quan cùng lúc, giữ nguyên mã truy vết.

Tổng hợp ban đầu: 18/10/2026; cập nhật định hướng và nghiên cứu nguồn: 01/11/2026. Trạng thái: **bản thảo dựa trên tài liệu, trao đổi và nguồn bên ngoài; chưa có kết quả nghiên cứu người dùng được xác minh**.

Làm rõ ngày 01/11/2026: tập trung sinh viên chuẩn bị thực tập SWE, cá nhân hóa từ mục tiêu/minh chứng và phản tư có giới hạn [D11](../docs/decisions/d11.md). Theo yêu cầu hoàn thiện FR/NFR ngay, [baseline 1.0](../docs/requirements/baseline-v1.md) chốt Backend làm role MVP, rubric theo nhiệm vụ, input thủ công và các ngưỡng nghiệm thu. [D12](../docs/decisions/d12.md) phân biệt lựa chọn làm việc do trợ lý tổng hợp với human sign-off, dữ liệu nghiên cứu và kết quả triển khai. Bản đề xuất nghiên cứu trước đó được giữ làm lịch sử/rationale; dùng các mục 7–12 cho đặc tả hiện tại.

Mục tiêu của chương này là xác định vấn đề, đối tượng sử dụng, phạm vi và yêu cầu ban đầu cho hướng Option C mà nhóm đã lựa chọn. Nội dung phân biệt quyết định đã được người dùng xác nhận với giả thuyết sản phẩm và yêu cầu đề xuất. Các mã S01–S07, E01–E04 được giải thích trong [bản đồ nguồn](../docs/references/source-map.md); bằng chứng quyết định nằm trong [trích đoạn trò chuyện](sources/chat-evidence.md).

## 1. Bối cảnh và quá trình hình thành đề tài

Nhóm định hướng thực hiện một hệ thống phần mềm hoàn chỉnh trong khuôn khổ Đồ án Chuyên ngành và Đồ án Tốt nghiệp. Hai thành viên được nêu trong tài liệu kick-off là Trần Võ Đại Khánh và Phạm Hoàng Nam. Theo các trao đổi ban đầu, nhóm có nền tảng phát triển phần mềm và kinh nghiệm làm việc chung; mong muốn tập trung vào phân tích, thiết kế, xây dựng và đánh giá hệ thống, đồng thời tích hợp AI như một thành phần hỗ trợ. Thông tin cơ quan công tác trong tài liệu gốc phản ánh thời điểm soạn tài liệu, không được xem là xác nhận hiện trạng. [S01; S05]

Ý tưởng ban đầu kết hợp ghi nhận quyết định và ghi nhận thất bại thành một nền tảng phản tỉnh cá nhân. Người dùng dự kiến lưu bối cảnh, mục tiêu, ràng buộc, quyết định, kết quả kỳ vọng, kết quả thực tế và bài học; hệ thống hỗ trợ xem xét lại theo thời gian. Tuy nhiên, ngày 07/08/2026, người dùng thuật lại góp ý của giảng viên rằng phạm vi phản tỉnh chung còn rộng và cần tập trung vào cải tiến một quá trình cụ thể. [S01; S04, lượt `64d5fe1e-a70d-4401-85ab-d6e990b7c7af`]

Nhóm sau đó cân nhắc hai hướng: hỗ trợ lập kế hoạch học tập dựa trên chương trình đào tạo và hỗ trợ phát triển năng lực Software Engineering dựa trên mục tiêu nghề nghiệp cùng minh chứng cá nhân. Ngày 25/08/2026, người dùng xác nhận nhóm đã chọn hướng thứ hai, tức **Option C**, sau khi trao đổi với giảng viên. Vì vậy, lựa chọn A/C không còn là câu hỏi chính của giai đoạn hiện tại; nhiệm vụ tiếp theo là kiểm chứng nhu cầu và cụ thể hóa phạm vi của Option C. Tên đề tài chính thức và tình trạng đăng ký với trường vẫn cần đối chiếu văn bản đăng ký. [S02; S04, lượt `de7d5c55-8459-4784-9b3e-b4723e1f537f`]

## 2. Động cơ và phát biểu vấn đề

### 2.1. Động cơ

Một sinh viên có thể đặt mục tiêu trở thành Backend Engineer nhưng chưa diễn giải được mục tiêu đó thành những năng lực cần phát triển, mức độ cần đạt và loại minh chứng phù hợp. Trong đề xuất ban đầu, dữ liệu phản ánh quá trình phát triển cá nhân có thể phân tán ở bài tập, dự án, thực tập, chứng chỉ, kho mã nguồn, CV và các ghi chép tự đánh giá. Việc có nhiều hoạt động học tập chưa tự động tạo thành một hồ sơ năng lực có cấu trúc. Đây là nhận định định hướng nghiên cứu của nhóm, chưa phải kết luận từ một mẫu khảo sát. [S02, §§16–20]

Đề tài mong muốn kết nối mục tiêu nghề nghiệp với dữ liệu thực tế của từng người: yêu cầu của vai trò mục tiêu, minh chứng hiện có, những tiêu chí còn thiếu hoặc chưa đủ cơ sở đánh giá, hoạt động phát triển tiếp theo và sự thay đổi sau khi bổ sung minh chứng. Giá trị cần kiểm chứng nằm ở chất lượng hỗ trợ ra quyết định và khả năng theo dõi quá trình phát triển, thay vì chỉ tạo thêm một danh sách khóa học. [S02, §§20–25]

### 2.2. Phát biểu vấn đề

**Sinh viên định hướng nghề nghiệp Software Engineering cần một cách có cấu trúc để hiểu năng lực cần thiết cho vai trò mục tiêu, đối chiếu kinh nghiệm và minh chứng cá nhân với các năng lực đó, xác định khoảng cách còn tồn tại và điều chỉnh kế hoạch phát triển theo kết quả thực tế.** Nhóm đặt giả thuyết rằng việc thiếu sự kết nối giữa các bước này khiến sinh viên khó trả lời mình đang ở đâu, cần ưu tiên điều gì và đã tiến bộ như thế nào. Mức độ phổ biến và ảnh hưởng của vấn đề sẽ được xác định qua nghiên cứu người dùng. [S02, §19]

Phạm vi đánh giá cần phân biệt **chưa có đủ minh chứng** với **không có năng lực**. Tương tự, việc một công nghệ xuất hiện trong mô tả dự án chưa chứng minh người dùng có thể vận dụng công nghệ đó ở một mức độ nhất định. Hệ thống cần trình bày căn cứ và giới hạn của kết quả để tránh tạo cảm giác chắc chắn vượt quá dữ liệu. Đây là nguyên tắc thiết kế đề xuất trong lần tổng hợp này.

## 3. Mục tiêu và kết quả mong đợi

Hệ thống hướng đến hỗ trợ sinh viên thực hiện một chu trình liên tục: xác định mục tiêu nghề nghiệp, tìm hiểu năng lực đích, bổ sung minh chứng, xem đánh giá và khoảng cách, lựa chọn hoạt động phát triển, ghi nhận kết quả và đánh giá lại. [S02, §§21–22; S04, bản overview mới nhất]

Các kết quả sản phẩm dự kiến gồm:

1. Hồ sơ cá nhân liên kết mục tiêu với minh chứng có nguồn gốc và bối cảnh.
2. Bản đối chiếu giữa yêu cầu vai trò và dữ liệu hiện có, giải thích rõ căn cứ và phần chưa chắc chắn.
3. Kế hoạch phát triển có thể điều chỉnh, gắn hoạt động với khoảng cách cần cải thiện và loại minh chứng kỳ vọng.
4. Lịch sử kết quả và các lần đánh giá lại để người dùng quan sát thay đổi.
5. Một hệ thống có thể triển khai, kiểm thử và đánh giá theo các tiêu chí đã thống nhất.

AI dự kiến hỗ trợ trích xuất thông tin, phân loại, đối sánh ngữ nghĩa và diễn giải từ minh chứng. Khung năng lực, yêu cầu mục tiêu và quy tắc đánh giá phải được xác định có căn cứ. Việc huấn luyện mô hình nền tảng không nằm trong phạm vi MVP đề xuất. Chưa chốt nhà cung cấp AI hoặc công nghệ triển khai. [S02, §§23–24,29,40]

## 4. Các bên liên quan và chân dung người dùng ban đầu

| Bên liên quan | Mối quan tâm | Vai trò trong phạm vi hiện tại |
| --- | --- | --- |
| Sinh viên CS/IT định hướng Software Engineering | Hiểu yêu cầu vai trò, đánh giá có căn cứ, lựa chọn hoạt động và theo dõi tiến độ | Người dùng chính dự kiến |
| Nhóm phát triển | Phạm vi khả thi, dữ liệu đủ tin cậy, thiết kế rõ ràng, kết quả đánh giá có thể bảo vệ | Phân tích, xây dựng, vận hành và nghiên cứu |
| Giảng viên hướng dẫn | Mức độ phù hợp học thuật, phạm vi, phương pháp và đóng góp của đề tài | Góp ý và đánh giá; không mặc định là người dùng hệ thống |
| Người rà soát chuyên môn | Sự phù hợp của tiêu chí và nhận định trên minh chứng | Vai trò nghiên cứu đề xuất, chưa có danh sách cam kết |
| Người duy trì dữ liệu năng lực | Nguồn, phiên bản và chất lượng bộ tiêu chí | Vai trò vận hành đề xuất; MVP có thể dùng quy trình nhập dữ liệu có kiểm soát |

Chân dung sơ bộ ban đầu là sinh viên năm ba hướng Backend trong 6–12 tháng [S02, §16]. Theo làm rõ ngày 01/11/2026, đối tượng nghiên cứu ưu tiên hiện là sinh viên CS/IT chuẩn bị thực tập SWE, có thể cung cấp dự án, coursework, luyện lập trình hoặc ghi chép kỹ thuật. Không bắt buộc đã thực tập, năm học cụ thể hay thời hạn cố định. Mức đủ của input vẫn cần kiểm tra; đây chưa phải persona được tổng hợp từ nghiên cứu người dùng. [D11](../docs/decisions/d11.md)

## 5. Nhu cầu, hành trình và giả thuyết nghiên cứu

### 5.1. Nhu cầu

| Mã | Nhu cầu dự kiến | Câu hỏi người dùng cần được hỗ trợ |
| --- | --- | --- |
| UN01 | Hiểu vai trò mục tiêu | Vai trò này cần những năng lực gì và theo nguồn nào? |
| UN02 | Tập hợp minh chứng | Những việc tôi đã làm thể hiện điều gì? |
| UN03 | Nhận biết khoảng cách có căn cứ | Tôi còn thiếu tiêu chí nào hoặc chưa đủ minh chứng ở đâu? |
| UN04 | Chọn hành động tiếp theo | Tôi nên làm gì trước và kỳ vọng tạo ra minh chứng nào? |
| UN05 | Theo dõi sự thay đổi | Kết quả mới đã thay đổi đánh giá của tôi như thế nào? |

### 5.2. Hành trình dự kiến

| Bước | Hoạt động của sinh viên | Khó khăn giả định | Hỗ trợ dự kiến |
| --- | --- | --- | --- |
| Chọn mục tiêu | Xác định vai trò và thời hạn | Tên vai trò còn trừu tượng | Vai trò gắn với bộ tiêu chí có nguồn |
| Hiểu năng lực đích | Xem yêu cầu và tiêu chí | Khó chọn nguồn đáng tin và phạm vi phù hợp | Mô tả, phiên bản và căn cứ lựa chọn |
| Bổ sung minh chứng | Ghi dự án, phần việc, kết quả, phản hồi | Thông tin phân tán; nhập liệu dài | Biểu mẫu ngắn, bổ sung dần |
| Đối chiếu và xem khoảng cách | Kiểm tra gợi ý đối sánh và giải thích | Không hiểu hoặc không đồng ý với nhận định | Trích đoạn minh chứng, mức hỗ trợ và cơ chế sửa |
| Lập kế hoạch | Chọn hoạt động ưu tiên | Lộ trình chung có thể không phù hợp cá nhân | Hoạt động gắn khoảng cách và ràng buộc |
| Thực hiện và đánh giá lại | Thêm kết quả/minh chứng mới | Khó nhận ra tiến bộ | Lịch sử, so sánh và điều chỉnh kế hoạch |

### 5.3. Giả thuyết cần kiểm chứng

H01: sinh viên gặp khó khi chuyển tên vai trò thành năng lực cụ thể. H02: minh chứng cá nhân phân tán và khó tổng hợp. H03: sinh viên chưa tự tin khi tự đánh giá và xác định khoảng cách. H04: kế hoạch gắn với khoảng cách cá nhân hữu ích hơn danh sách học chung. H05: đánh giá lại và phản hồi giúp duy trì quá trình phát triển. Các giả thuyết này tương ứng nhóm C1–C5 của tài liệu ideation, chưa phải phát hiện thực nghiệm. [S02, §18]

Lần tổng hợp này bổ sung ba câu hỏi nghiên cứu: người dùng có cung cấp được đủ minh chứng với công sức hợp lý không; lời giải thích của hệ thống có dễ hiểu và có thể sửa không; hoạt động được chọn có dẫn đến minh chứng mới tốt hơn không. Cần thu thập cả trường hợp phủ định các giả thuyết, không chỉ ví dụ thuận lợi.

## 6. Phân tích nguồn tham khảo và giải pháp liên quan

Các mô tả dưới đây được kiểm tra từ nguồn chính thức ngày 18/10/2026. Đây là khảo sát ban đầu, chưa phải đánh giá thực hành đầy đủ hoặc kết luận rằng thị trường không có giải pháp tương tự.

| Nguồn/giải pháp | Nội dung đã kiểm tra | Cách sử dụng trong đề tài và giới hạn |
| --- | --- | --- |
| SFIA 9 Software engineering competencies | Góc nhìn tập hợp các năng lực liên quan Software Engineering; hướng dẫn xem xét theo bối cảnh cụ thể | Tham khảo thuật ngữ và định nghĩa; cần chọn tập con, mức đích và kiểm tra điều kiện sử dụng. [E01](https://sfia-online.org/en/sfia-9/sfia-views/software-engineering-competencies) |
| O*NET Software Developers | Thông tin nghề nghiệp với tác vụ, kiến thức và kỹ năng | Bổ sung bối cảnh nghề nghiệp; không tự động tương đương yêu cầu tuyển dụng Backend fresher tại Việt Nam. [E02](https://www.onetonline.org/link/details/15-1252.00) |
| roadmap.sh Backend | Lộ trình chủ đề Backend | Tham khảo cách tổ chức nội dung và đối chiếu với luồng dựa trên minh chứng cá nhân; chưa kết luận thiếu tính năng cá nhân hóa. [E03](https://roadmap.sh/backend) |
| GitHub Skills/GitHub Learn | Địa chỉ Skills hiện chuyển sang Learn; nội dung truy xuất còn hạn chế | Ứng viên tham khảo hoạt động thực hành; cần khảo sát bài cụ thể trước khi so sánh tính năng. [E04](https://learn.github.com/) |

Hướng khác biệt mà nhóm cần kiểm chứng là chu trình có truy vết giữa **minh chứng cá nhân → tiêu chí vai trò → khoảng cách → hoạt động → minh chứng mới**, cùng khả năng giải thích và sửa kết quả. Để đưa ra kết luận về cải tiến so với sản phẩm hiện có, cần chọn cùng một tác vụ, dùng cùng hồ sơ mẫu và so sánh kết quả thực tế. Không dùng các nhận xét cũ như “chỉ có tài liệu” hoặc “không có AI” nếu chưa kiểm tra tính năng hiện tại.

## 7. Phạm vi yêu cầu phiên bản 1.0

Theo yêu cầu hoàn thiện FR/NFR ngày 01/11/2026, nhóm có một bản đặc tả làm việc để chuyển sang thiết kế giải pháp. [Baseline 1.0](../docs/requirements/baseline-v1.md) chốt Backend cho sinh viên chuẩn bị thực tập, một mục tiêu đang hoạt động, nhập liệu thủ công và chu trình minh chứng → nhận định có căn cứ → khoảng trống → hành động → review. Các lựa chọn chi tiết do trợ lý tổng hợp từ định hướng người dùng; chưa có biên bản human sign-off cho từng điều kiện, nghiên cứu người dùng hoàn tất hay kết quả triển khai.

Phân biệt trạng thái đặc tả đã hoàn thiện để thiết kế với trạng thái yêu cầu được con người chấp thuận và được nghiệm thu. Metadata `x-specification-state: baselined` mô tả trạng thái thứ nhất; trạng thái approval vẫn proposed cho đến khi có bằng chứng xác nhận thực tế. Điều này không để ngỏ các hợp đồng hành vi phía dưới.

MVP gồm **13 FR và 9 NFR**; ba FR được ghi rõ để sau. Link do người dùng cung cấp chỉ làm tham chiếu, cần mô tả/đoạn trích để phân tích. Không có import tự động, binary upload, OCR, chạy mã người dùng, mạng xã hội/mentor, multi-role, marketplace hay cam kết đạt chuẩn tuyển dụng.

## 8. Yêu cầu chức năng

Bảng này trình bày tiếng Việt của định nghĩa chuẩn tiếng Anh. Mỗi tệp FR có trigger/phạm vi, điều kiện `FRxx-ACyy`, tình huống lỗi và cách kiểm chứng; không dùng bản dịch để tạo một đặc tả riêng.

| Mã | Chức năng và kết quả | Phạm vi 1.0 |
| --- | --- | --- |
| [FR01](../docs/requirements/functional/fr01.md) Không gian cá nhân và vòng đời tài khoản | Đăng nhập/đăng xuất/khôi phục; dữ liệu theo chủ sở hữu; export và xóa tài khoản có xác nhận. | MVP |
| [FR02](../docs/requirements/functional/fr02.md) Mục tiêu nghề nghiệp | Một mục tiêu Backend thực tập đang hoạt động, ghim phiên bản; thời hạn/quỹ thời gian tùy chọn. | MVP |
| [FR03](../docs/requirements/functional/fr03.md) Tiêu chí vai trò | Hiển thị BE01–BE08, điều kiện quan sát, nguồn và nhãn mức do nhóm tổng hợp. | MVP |
| [FR04](../docs/requirements/functional/fr04.md) Quản lý minh chứng | Nhập văn bản/đoạn trích và link tham chiếu, có phiên bản; không tự truy cập link hoặc chạy mã. | MVP |
| [FR05](../docs/requirements/functional/fr05.md) Đối sánh có thể rà soát | Gợi ý có mã tiêu chí hợp lệ và đoạn minh chứng; xác nhận/sửa/từ chối có dấu vết nguồn. | MVP |
| [FR06](../docs/requirements/functional/fr06.md) Nhận định có giới hạn | Tách mức nhiệm vụ, độ đủ và nguồn minh chứng; không coi thiếu dữ liệu là không có năng lực. | MVP |
| [FR07](../docs/requirements/functional/fr07.md) Giải thích khoảng trống | Đối chiếu đúng mục tiêu/phiên bản, phân biệt cần bổ sung minh chứng với hành vi chưa đáp ứng; cho chọn ưu tiên. | MVP |
| [FR08](../docs/requirements/functional/fr08.md) Kế hoạch có thể chỉnh sửa | Mỗi đề xuất gắn tiêu chí, lý do, đầu ra và điều kiện hoàn thành; tối đa năm hoạt động đang làm. | MVP |
| [FR09](../docs/requirements/functional/fr09.md) Review và đánh giá lại | Cập nhật ngắn, ghi nhận bị vướng/chưa làm, so sánh có chỉ rõ thay đổi đầu vào và giới hạn. | MVP |
| [FR10](../docs/requirements/functional/fr10.md) Phản hồi mức hữu ích | Phản hồi tùy chọn theo kết quả/phiên bản; không dùng làm bằng chứng tăng năng lực. | MVP |
| [FR11](../docs/requirements/functional/fr11.md) Tự đánh giá và ý kiến bên thứ ba | Để sau: module thang tự đánh giá/ý kiến có cấu trúc; tự thuật văn bản vẫn được nhập qua FR04. | Để sau |
| [FR12](../docs/requirements/functional/fr12.md) Năng lực tự định nghĩa | Để sau: tiêu chí riêng tách namespace, không sửa chuẩn chung. | Để sau |
| [FR13](../docs/requirements/functional/fr13.md) Nhắc review có kiểm soát | Bật tự nguyện; một checkpoint mỗi bảy ngày, thông tin trong app và email trung tính, hoãn/tắt và không dồn nhắc cũ. | MVP |
| [FR14](../docs/requirements/functional/fr14.md) Import minh chứng liên kết | Để sau: connector, OAuth, tự đọc repo/nền tảng hoặc đồng bộ lịch sử. | Để sau |
| [FR15](../docs/requirements/functional/fr15.md) Công bố catalog | Nguồn, quyền sử dụng, lý do nhãn, người rà soát thực tế; kiểm tra trước công bố và ghim phiên bản. | MVP |
| [FR16](../docs/requirements/functional/fr16.md) Tiếp tục và quay lại | Một bước nhỏ từ dữ liệu cũ; có thể trả lời/lưu nháp/bỏ qua/báo vướng mà chưa cần upload mới. | MVP |

Giới hạn nhập liệu được chọn cho pilot: 100 minh chứng đang lưu/tài khoản; mỗi mục tối đa 10.000 ký tự và năm link; mỗi lần phân tích tối đa năm mục/50.000 ký tự do người dùng chọn. Giới hạn này là yêu cầu thiết kế, không phải kết quả benchmark hoặc giới hạn suy ra từ nghiên cứu.

## 9. Yêu cầu phi chức năng

Các ngưỡng dưới đây được đặt làm mục tiêu nghiệm thu của v1.0, chưa được đo. Điều kiện tải, mẫu số, deadline, quota và cách đánh giá đầy đủ nằm trong tệp NFR chuẩn; thay ngưỡng cần phiên bản/rationale mới, không tự nới sau khi test thất bại.

| Mã | Mục tiêu | Điều kiện chính |
| --- | --- | --- |
| [NFR01](../docs/requirements/quality/nfr01.md) | Quyền riêng tư và cách ly | Không truy cập chéo; chia sẻ AI đúng dữ liệu đã chọn; thông tin cá nhân không nằm trong log/email thường. |
| [NFR02](../docs/requirements/quality/nfr02.md) | Truy vết và khả năng hiểu | Đủ nguồn, đầu vào, phiên bản, căn cứ, trạng thái và bất định cho mọi kết quả được lưu. |
| [NFR03](../docs/requirements/quality/nfr03.md) | Phục hồi khi AI lỗi | Giữ dữ liệu; phản hồi trạng thái ≤2 giây, kết thúc thành công/lỗi ≤90 giây; tối đa hai lần gọi nhà cung cấp. |
| [NFR04](../docs/requirements/quality/nfr04.md) | Tính hiện hành | Đánh dấu kết quả phụ thuộc đã cũ trước lần đọc thành công tiếp theo; không ghi đè đầu vào mới. |
| [NFR05](../docs/requirements/quality/nfr05.md) | Khả dụng | Kiểm tra tiếng Việt/keyboard/viewport; ít nhất 4/5 hoàn tất luồng đầu ≤15 phút và hiểu giới hạn; check-in ≤3 phút. |
| [NFR06](../docs/requirements/quality/nfr06.md) | Độ trễ và chi phí | p95 thao tác thường ≤2 giây với 10 phiên; một tác vụ AI đang chạy/tài khoản, 20 lượt/24h; trần dự phòng 0,25 USD/lượt và 30 USD/tháng cho pilot. |
| [NFR07](../docs/requirements/quality/nfr07.md) | Vòng đời và khôi phục | Ẩn ngay khi xóa; purge nội dung active ≤24h; backup ≤30 ngày; RPO ≤24h, RTO ≤4h; export có hạn sử dụng. |
| [NFR08](../docs/requirements/quality/nfr08.md) | Khả năng bảo trì | Quy tắc miền/quyền/phiên bản độc lập với văn bản sinh; kiểm tra thay bộ phân tích và cập nhật catalog. |
| [NFR09](../docs/requirements/quality/nfr09.md) | Chất lượng đầu ra AI | Đối sánh trước sửa trên ≥40 đơn vị held-out: micro-precision ≥0,80, recall ≥0,70; ít nhất 16/20 ca gap/hành động đạt rubric; loại tham chiếu bịa. |

Trần chi phí chỉ phục vụ lựa chọn giải pháp và bảo vệ pilot, không phải chấp thuận mua dịch vụ. Nhà cung cấp phải đáp ứng hợp đồng giới hạn/retention trước khi dùng dữ liệu sinh viên thật. Nếu chưa đáp ứng, chỉ dùng dữ liệu giả lập. Thuê hạ tầng/email và các lựa chọn công nghệ chưa được quyết định trong chương này.

## 10. Tác nhân và ca sử dụng

Sinh viên là tác nhân chính. Người vận hành dự án duy trì catalog qua quy trình có kiểm soát; vai trò này không mặc định có quyền đọc minh chứng cá nhân. Dịch vụ phân tích, lập lịch/email là hệ thống hỗ trợ khi hiện thực. Giảng viên/người đánh giá nghiên cứu là bên liên quan, không mặc định có tài khoản.

| Ca sử dụng | Mục tiêu | Yêu cầu |
| --- | --- | --- |
| UC01 | Đăng nhập và lưu mục tiêu theo catalog công bố | FR01–FR03 |
| UC02 | Thêm/sửa/xóa minh chứng có nguồn và phiên bản | FR04 |
| UC03 | Phân tích, rà soát liên hệ và lưu nhận định có giới hạn | FR05–FR06 |
| UC04 | Xem căn cứ khoảng trống, chọn ưu tiên | FR03, FR06–FR07 |
| UC05 | Lập/chỉnh kế hoạch và phản hồi hữu ích | FR08, FR10 |
| UC06 | Review ngắn, tiếp tục/quay lại và đánh giá lại khi có căn cứ | FR09–FR10, FR16 |
| UC07 | Kiểm tra và công bố catalog | FR15 |
| UC08a | Bật/chỉnh/hoãn/tắt nhắc review | FR13 |
| UC09 | Export và xác nhận xóa tài khoản/dữ liệu | FR01, FR04, NFR07 |

UC08b import và các mở rộng FR11/FR12 nằm ngoài MVP. [Nguồn sơ đồ PlantUML](../docs/diagrams/use-cases.puml) hiện mô tả phạm vi nguyên mẫu 1.1. Bảng trên lưu các ca sử dụng của 1.0.

UC03 bắt đầu từ mục tiêu, tiêu chí và minh chứng đã lưu. Hệ thống kiểm tra phạm vi dữ liệu rồi đề xuất mapping có đoạn dẫn; sinh viên xác nhận/sửa/từ chối. Kết quả chưa rà soát vẫn provisional; snapshot nhận định sử dụng các liên hệ đã rà soát và chưa bị từ chối. Không liên hệ nào được giữ vẫn có thể tạo kết quả insufficient. Khi AI lỗi, dữ liệu được giữ; khi minh chứng đổi trong lúc xử lý, kết quả cũ không thay phiên bản mới.

UC05 cần một khoảng trống/bất định hiện hành hoặc một hoạt động thủ công được gắn tiêu chí rõ ràng. Hoạt động có lý do, đầu ra kỳ vọng và điều kiện hoàn thành. Sinh viên có thể đổi thứ tự, chia nhỏ, báo vướng hoặc tạm dừng. Khi dữ liệu nguồn đã cũ, giao diện nêu giới hạn và cho đánh giá lại; không dùng kết quả cũ như kết quả hiện tại.

UC06 không buộc có artifact mới. Có thể trả lời một câu hỏi gắn dự án cũ, ghi kết quả, báo chưa làm, sửa kế hoạch hoặc quay lại nháp. So sánh snapshot chỉ thể hiện tiến bộ khi có căn cứ tương ứng; thay rubric/phương pháp là diễn giải lại. Xóa dữ liệu ưu tiên hơn giữ lịch sử nguyên vẹn: các narrative chứa hoặc suy ra từ dữ liệu đã xóa phải được che/xóa theo NFR07.

## 11. Rubric và phương pháp khai thác yêu cầu

[Rubric Backend 1.0](../docs/domain/backend-rubric-v1.md) quy định BE01 API, BE02 validation/lỗi, BE03 authentication, BE04 authorization, BE05 relational data, BE06 transaction/consistency, BE07 integration testing và BE08 giải thích/debugging. Mỗi nhóm có ba điều kiện quan sát ở mục tiêu L2. L1 thực hiện có hướng dẫn; L2 tự triển khai phạm vi nhỏ; L3 giải thích/thích nghi/debug; L4 lựa chọn và đánh giá trong ràng buộc. Đây là nhãn theo nhiệm vụ do dự án định nghĩa, không phải seniority hay chuẩn chung của doanh nghiệp.

Mức nhiệm vụ và độ đủ minh chứng được tách riêng. Độ đủ gồm supported, partial, insufficient và conflicting; nguồn tự khai, artifact/đoạn trích do người dùng gửi, câu trả lời và quan sát độc lập nếu thực sự có được phân biệt. Nội dung do người dùng cung cấp chưa được mặc định xác minh tính thật/tác giả. Supported chỉ là có cơ sở trong nội dung đã gửi cho điều kiện cụ thể.

Căn cứ hiện tại gồm phân tích tài liệu/trao đổi, định hướng người dùng và nghiên cứu nguồn chính thức/community có giới hạn được lưu trong [bản ghi ngày 01/11/2026](../docs/references/elicitation-2026-11-01.md) cùng [nguồn bổ sung](../docs/references/finalization-2026-11-01.md). Cách chọn ngưỡng kỹ thuật là giả định thiết kế minh bạch; không ghi là kết quả phỏng vấn. Catalog thực tế phải có kiểm tra quyền sử dụng, người rà soát và ngày công bố trước khi mở cho người dùng.

[Bộ nghiên cứu](research/ke-hoach-va-bieu-mau.md) dùng cho phỏng vấn, quan sát và tổng hợp bằng chứng ngược. Nghiên cứu người dùng vẫn cần thực hiện để kiểm tra dữ liệu sẵn có, công sức nhập, hiểu kết quả và giá trị hành động. Không liên hệ người tham gia hay tạo kết quả giả trong nhiệm vụ hoàn thiện đặc tả.

## 12. Nghiệm thu và bước chuyển sang thiết kế

[Danh mục nghiệm thu](../docs/research/acceptance-v1.md) có 16 nhóm kịch bản và truy vết toàn bộ điều kiện của từng FR/NFR. Các nhóm bao gồm happy path, dữ liệu rỗng/không liên quan, giới hạn nhập, sửa/xóa trong lúc AI chạy, tham chiếu bịa, không có input mới, provider lỗi, quota, nhắc lịch, phiên bản và restore. Đây là kế hoạch kiểm chứng, chưa có ca nào được đánh dấu pass từ việc viết tài liệu.

NFR09 yêu cầu ít nhất 40 đơn vị minh chứng held-out, có cơ hội dương/âm cho từng năng lực; hai contributor gán nhãn độc lập rồi giải quyết bất đồng. Công bố dữ liệu giả lập hay dữ liệu sinh viên được đồng ý/ẩn danh, phiên bản model/prompt/rubric và TP/FP/FN. Không dùng user corrections để nâng điểm machine mapping. NFR05 yêu cầu năm người thuộc nhóm mục tiêu tham gia usability sau khi có đồng ý thực tế; dry-run kỹ thuật không thay cho nghiên cứu đó.

Đánh giá quay lại sử dụng, minh chứng mới, thay đổi năng lực và willingness to pay là nghiên cứu bổ sung, chưa có kết quả hay cam kết nhân quả. Các câu hỏi còn lại được chuyển thành nghĩa vụ thực hiện tại [question register](../docs/project/open-questions.md); chúng không để trống phạm vi/hành vi trong baseline. Có thể chuyển sang so sánh technical approach, mô hình hóa luồng và lựa chọn kiến trúc dựa trên các hợp đồng này. LaTeX vẫn là skeleton; chưa coi bản Markdown là báo cáo nộp đã hoàn tất.
