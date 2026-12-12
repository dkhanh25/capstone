---
type: "Product Charter Review"
title: "RP00 — Cá nhân hóa quá trình phát triển kỹ năng Software Engineering"
description: "Bản định hình sản phẩm để cùng review: bài toán, giá trị, hành trình, tình huống và điều kiện chốt."
tags: ["report", "requirements", "RP00"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-06T09:48:10Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "mixed"
sources: [{"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 review and source-only reporting workflow"}, {"id": "D15", "resource": "/docs/decisions/d15.md", "title": "User direction for RP00"}, {"id": "RP00R", "resource": "/docs/references/rp00-personalization-evidence.md", "title": "External evidence, claim locators and limitations"}]
---

# RP00 — Cá nhân hóa quá trình phát triển kỹ năng Software Engineering

**Trạng thái:** RP00 được người dùng duyệt ngày 06/12/2026 với chỉnh sửa bỏ ví dụ nghề nghiệp/kỹ năng khỏi framing. [D16](../../docs/decisions/d16.md) ghi phạm vi duyệt. Phần bổ sung source/pattern là phân tích của trợ lý, chưa phải kết quả kiểm chứng sản phẩm.

## A. Charter sản phẩm

### 1. Người dùng và bài toán

Người dùng là người đang chủ động phát triển kỹ năng Software Engineering, có thể là sinh viên hoặc người đã đi làm. Mục tiêu có thể là chuẩn bị cho một vai trò, củng cố một nhóm kỹ năng hoặc giải quyết điểm yếu cụ thể.

Giả thuyết bài toán: giữa mong muốn phát triển và việc thực hiện, người dùng cần kết nối kinh nghiệm đã có, điều chưa rõ, việc nên làm tiếp và phản hồi sau khi làm. Kế hoạch còn phải phù hợp với quỹ thời gian thay đổi. Chưa có nghiên cứu người dùng tại dự án để xác nhận mức phổ biến của khó khăn này. Cơ sở để nghiên cứu chu trình đến từ các mô hình tự điều chỉnh việc học; chúng liên kết lập kế hoạch, thực hiện và phản tư. [Panadero, 2017](https://doi.org/10.3389/fpsyg.2017.00422).

### 2. Giá trị và kết quả hệ thống

Đề xuất xây dựng một nơi duy trì **kế hoạch phát triển có căn cứ, được điều chỉnh từ việc người dùng thực sự làm và phản hồi của họ**. Mỗi thời điểm, người dùng cần thấy: mình đang tập trung điều gì; căn cứ hiện có và phần chưa rõ; bước tiếp theo có thể thực hiện; kết quả nào cần mang về để review.

Đầu vào gồm mục tiêu, minh chứng/kinh nghiệm, kết quả hoạt động và bối cảnh do người dùng cung cấp. Bối cảnh đề xuất gồm thời gian khả dụng, ưu tiên và trở ngại; phải sửa được, không được hệ thống đoán rồi coi là sự thật. Đầu ra là nhận định có giới hạn, hành động có điều kiện hoàn thành và lịch sử thay đổi kế hoạch. Nghiên cứu về theo dõi tiến độ tạo cơ sở xem xét việc ghi nhận/review kết quả, nhưng không chứng minh nền tảng này làm tăng năng lực. [Harkin et al., 2016](https://doi.org/10.1037/bul0000025).

### 3. Hành trình cốt lõi

`Mục tiêu và bối cảnh → kinh nghiệm/minh chứng → làm rõ điều cần phát triển → chọn bước vừa sức → thực hiện → phản hồi/kết quả → review → giữ, chia nhỏ, đổi hoặc tạm dừng kế hoạch`

Người dùng có thể quay lại từ bất kỳ bước đang lưu nào. Đề xuất bước tiếp theo nêu việc làm, lý do, đầu ra và dấu hiệu hoàn thành; thời điểm/bối cảnh thực hiện là thông tin có thể bổ sung. Cách diễn đạt hành động cụ thể tham khảo nghiên cứu implementation intentions; kích thước nhiệm vụ và cách chia nhỏ vẫn là thiết kế cần thử. [Gollwitzer, 1999](https://doi.org/10.1037/0003-066X.54.7.493).

### 4. Phạm vi đề xuất

| Đưa vào quá trình đặc tả | Giới hạn cần giữ |
| --- | --- |
| Mục tiêu SWE theo vai trò hoặc kỹ năng, có bối cảnh cá nhân sửa được | Giới hạn ở kỹ năng Software Engineering; phạm vi catalog ban đầu còn cần chốt |
| Tập trung minh chứng, kinh nghiệm, hoạt động, phản hồi và kế hoạch trong cùng hành trình | Không trở thành hệ thống ghi nhớ mọi mặt đời sống |
| Giải thích nhận định, cho sửa/từ chối; kết nối nhận định với bước tiếp theo | Không cấp chứng nhận năng lực hoặc bảo đảm tuyển dụng |
| Review kết quả, điều chỉnh kế hoạch, tiếp tục sau gián đoạn | Không coi lượt truy cập, check-in hay task tick là bằng chứng tăng năng lực |
| Lựa chọn nhắc review gắn với kế hoạch, do user kiểm soát | Chưa chốt kênh/cadence, không tự đặt lịch hằng tuần cho mọi người |
| Tích hợp inference từ mô hình có sẵn và kiểm chứng chất lượng | Chưa chọn stack; không huấn luyện hoặc phát hành model registry |

Phạm vi này áp dụng chu trình từ nguồn P17/H16; các tính năng và giới hạn trong bảng là đề xuất của dự án, không phải kết luận do các tác giả đó công nhận. Khả năng import, mục tiêu đồng thời và custom criteria sẽ được quyết định ở RP04.

### 5. Mục tiêu kiểm chứng

1. **Cá nhân hóa có tác động quan sát được:** cùng mục tiêu/minh chứng nhưng khác quỹ thời gian hoặc trở ngại phải dẫn tới bước phù hợp khác nhau, hoặc giải thích hợp lý vì sao giữ nguyên. Chưa đặt ngưỡng trước khi có protocol/dữ liệu.
2. **Khép kín phản hồi:** từ một hoạt động, truy được lý do chọn, kết quả, phản hồi và thay đổi kế hoạch; người dùng sửa được diễn giải sai. Kiểm tra chức năng tách riêng với chất lượng gợi ý.
3. **Tiếp tục có ý nghĩa:** trong tình huống quay lại sau gián đoạn, người dùng khôi phục được ngữ cảnh và chọn một bước khả thi. Nghiên cứu tiếp theo đo việc thực hiện/review, công sức sử dụng và lý do dừng; không suy ra tiến bộ từ retention.

Các mục tiêu trên là phép kiểm tra thiết kế do nhóm đề xuất, được định hướng bởi P17/H16/G99. Sự khả thi của kế hoạch do người dùng đánh giá và thử thực hiện; hệ thống không bảo đảm họ sẽ hành động.

## B. Định hướng tạo giá trị đã duyệt để đặc tả tiếp

### 6. Khác biệt nào đáng theo đuổi?

ChatGPT Projects đã hỗ trợ ngữ cảnh theo project; Dot hỗ trợ ngữ cảnh và công việc liên tục/chủ động. Vì vậy, lưu lịch sử và nhắc việc là nền so sánh phải xét. Chưa có cơ sở nói các trợ lý này không thể thực hiện quy trình đề xuất. [OpenAI Projects](https://help.openai.com/en/articles/10169521-projects-in-chatgpt), [OpenAI Dot](https://help.openai.com/en/articles/20001530-getting-started-with-your-dot).

Ba cơ chế dưới đây là **giả thuyết tạo giá trị**, cần kiểm chứng về sự tiện dụng và chất lượng:

| Cơ chế đề xuất | Hành vi sản phẩm cần thể hiện | Phép kiểm tra và FR cần refine |
| --- | --- | --- |
| Bước tiếp theo theo bối cảnh | Giải thích vì sao chọn việc này; khi thời gian giảm hoặc task bị chặn, đề xuất chia nhỏ/đổi cách làm và cho user quyết định | Đổi một biến bối cảnh trên cùng hồ sơ; so tính khả thi và mức sửa tay. FR02, FR08, FR16 |
| Phản hồi nối với việc đã làm | Nhận kết quả, hỏi đúng phần còn thiếu, phản hồi theo tiêu chí rồi đề xuất điều chỉnh; giữ riêng self-report và artifact | Kiểm tra chuỗi task → result → feedback → revision; không chấm bài chỉ từ lời kể. FR04–FR09 |
| Quay lại không phải lập kế hoạch từ đầu | Hiện mục tiêu đang theo, bước dang dở, review gần nhất; xác nhận điều gì thay đổi rồi giữ/thu nhỏ/đổi/tạm dừng | Tình huống gián đoạn: có/không có kết quả mới, goal không còn phù hợp, không có AI. FR09, FR13, FR16 |

Căn cứ thiết kế là P17/H16/G99; không nguồn nào chứng minh cả ba cơ chế sẽ vượt một trợ lý tổng quát. Baseline đánh giá phải là một trợ lý có cùng context và hướng dẫn hợp lý, ghi cả công sức thiết lập. Nếu không giảm công sức hoặc tăng ích lợi có thể quan sát, nhóm cần điều chỉnh lập luận giá trị.

### 7. Hai tình huống kiểm tra hành trình

**Tình huống A — thực hiện và nhận phản hồi:** người dùng chọn một kỹ năng SWE cần phát triển, cung cấp việc đã làm và điều chưa rõ. Hệ thống đề xuất một hoạt động có đầu ra quan sát được, nhận kết quả rồi hỗ trợ review. Chưa có artifact mới vẫn có thể làm rõ kinh nghiệm, phản hồi trở ngại hoặc sửa kế hoạch.

**Tình huống B — tiếp tục khi hoàn cảnh thay đổi:** người dùng quay lại sau một quãng bận rộn, quỹ thời gian ít hơn trước. Hệ thống giữ lịch sử, cho xem lại mục tiêu/bước đang làm, xác nhận điều thay đổi rồi hỗ trợ giữ, thu nhỏ, đổi hoặc tạm dừng kế hoạch. Không tạo thêm “nợ” nhiệm vụ hoặc suy ra giảm năng lực từ sự vắng mặt.

Hai tình huống vận dụng chu trình P17 và hành động cụ thể G99. Tính hữu ích vẫn phải kiểm chứng, không được các nguồn lý thuyết công nhận trước.

### 8. Duy trì sử dụng: business concern chuyển thành hành vi có thể thiết kế

Giả thuyết business là user quay lại khi còn việc có ích, dễ bắt đầu và phù hợp đời sống của họ. H16 hỗ trợ nghiên cứu việc theo dõi kết quả; G99 hỗ trợ xem xét lời nhắc gắn với một hành động cụ thể. Chưa nguồn nào chứng minh reminder làm tăng retention của nền tảng này.

| Tình huống | Đề xuất phản hồi | Điều không được suy luận |
| --- | --- | --- |
| Không có input mới | Mở việc đang lưu hoặc hỏi một câu làm rõ có ích | Không tự sinh tiến bộ/nhận định mới |
| Có làm bên ngoài nhưng chưa vào app | Cho ghi nhận kết quả ngắn và thêm artifact khi cần | Inactivity không đồng nghĩa không học |
| Bận hoặc task quá lớn | Xem lại khả năng thực hiện, cho chia nhỏ/hoãn/đổi việc | Không suy ra thiếu động lực hay giảm năng lực |
| Chưa quay lại | Nếu đã bật nhắc, gửi nội dung gắn mục tiêu/bước hiện tại và đường tiếp tục | Không có tương tác thì không biết bối cảnh mới |
| Đã đạt mục tiêu hoặc đổi ưu tiên | Cho kết thúc/tạm dừng/đổi mục tiêu, giữ lịch sử | Churn không mặc nhiên là thất bại sản phẩm |

Nhắc nhở là tùy chọn; tần suất, kênh và giới hạn sẽ đặc tả sau. Không dùng streak hay số ngày vắng làm chỉ số năng lực. Giá trị của lịch sử vẫn tồn tại khi user nghỉ; hệ thống chỉ bị giới hạn khả năng đưa nhận định mới.

**Đối chiếu pattern đã kiểm tra:**

| Pattern và nguồn | Tương đồng | Cách áp dụng và giới hạn |
| --- | --- | --- |
| Tách mức tối thiểu giữ streak khỏi mục tiêu ngày — [Duolingo](https://blog.duolingo.com/improving-the-streak/) | Giảm rào cản tiếp tục | Xem xét bước có ích nhỏ hơn mục tiêu lớn; không mặc định vào app mỗi ngày |
| Streak Freeze — [Duolingo về flexibility](https://blog.duolingo.com/how-duolingo-streak-builds-habit/) | Cho phép khoảng nghỉ | Giữ lịch sử, sửa hoặc tạm dừng kế hoạch; không đồng nhất pause với đóng băng bộ đếm ngày |
| Lựa chọn nội dung nhắc việc — [Yancey & Settles, KDD 2020](https://doi.org/10.1145/3394486.3403351) | Nhắc việc có thể cá nhân hóa và đánh giá | Chưa chọn bandit hoặc xây mô hình notification; kênh/cadence còn cần đặc tả |

Duolingo cũng có cơ chế linh hoạt; không khẳng định đối thủ thiếu tính năng này. So sánh giới hạn trong pattern được nguồn mô tả, không phải đánh giá toàn bộ sản phẩm hiện hành. Hướng áp dụng của đề tài là nối hoạt động SWE, minh chứng và điều chỉnh kế hoạch theo bối cảnh. Retention và chất lượng phát triển phải đo riêng; không chuyển kết quả Duolingo thành dự báo cho dự án.

### 9. Trạng thái chốt và bước tiếp theo

RP00 đã được duyệt ở mức charter, phạm vi và định hướng cơ chế. FR/NFR, catalog, cấu trúc dữ liệu, kênh/cadence và tiêu chí đánh giá còn thuộc milestone sau; không tự coi mọi record cũ là đã duyệt.

Nội dung đã chốt được đưa vào main.tex; [RP01](rp01-context-problem.md) là bản thảo kế tiếp để pair review. Mỗi mục có lập luận chuyên môn tiếp tục cần một đến hai nguồn phù hợp. Nội dung diễn giải reference và đối chiếu pattern có [ledger riêng](../../docs/references/rp01-context-and-continuity-evidence.md); không dùng decision/plan nội bộ làm bibliography học thuật.
