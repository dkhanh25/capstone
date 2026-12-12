---
type: "Report Section Review"
title: "RP01 — Bối cảnh và phát biểu vấn đề"
description: "Bản thảo lập luận bối cảnh đến bài toán, giải thích nguồn dễ đọc và giới hạn chứng cứ."
tags: ["report", "requirements", "RP01"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T15:11:19Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "mixed"
sources: [{"id": "D17", "resource": "/docs/decisions/d17.md", "title": "RP01 approved and RP02 feasibility requested"}, {"id": "D16", "resource": "/docs/decisions/d16.md", "title": "RP00 accepted, proceed to RP01"}, {"id": "RP01R", "resource": "/docs/references/rp01-context-and-continuity-evidence.md", "title": "Reviewed theoretical and pattern sources"}]
---

# RP01 — Bối cảnh và phát biểu vấn đề

**Trạng thái:** RP01 được người dùng duyệt ngày 09/12/2026 theo [D17](../../docs/decisions/d17.md). Phần A là lời văn đã duyệt cho mục 1.1 và 1.3 trong report; việc duyệt không xác nhận hiệu quả thực nghiệm hay mọi yêu cầu chi tiết.

## A. Nội dung đề xuất cho báo cáo

### Bối cảnh

Phát triển kỹ năng Software Engineering được đề tài tiếp cận như một quá trình có mục tiêu, hoạt động thực hiện và phản hồi để điều chỉnh. Trong tổng quan về tự điều chỉnh việc học, Panadero trình bày mô hình chu kỳ của Zimmerman với ba giai đoạn: chuẩn bị và lập kế hoạch, thực hiện và tự theo dõi, sau đó phản tư. Đây là cơ sở để xem xét cả quá trình phát triển thay vì chỉ một lần đưa ra nhận định hoặc khuyến nghị. [Panadero, 2017](https://doi.org/10.3389/fpsyg.2017.00422).

Việc đặt mục tiêu cần được nghiên cứu cùng cách chuyển mục tiêu thành hành động và theo dõi kết quả. Harkin và cộng sự tổng hợp bằng chứng về can thiệp theo dõi tiến độ; Gollwitzer nghiên cứu cách gắn hành động dự định với tình huống thực hiện. Đối với đề tài, các công trình này tạo cơ sở xem xét bước tiếp theo cụ thể và cơ chế review kết quả. Chúng không xác nhận hiệu quả của một nền tảng phát triển kỹ năng SWE, cũng không quy định lịch sử dụng chung cho mọi người. [Harkin et al., 2016 — bản truy cập mở](https://eprints.whiterose.ac.uk/id/eprint/87431/), [Gollwitzer, 1999 — bản tác giả](https://bpb-us-e1.wpmucdn.com/wp.nyu.edu/dist/c/6235/files/2019/02/gollwitzer-1999-implementation-intentions.pdf).

### Phát biểu vấn đề

Từ cơ sở trên, đề tài đặt ra giả thuyết rằng người phát triển kỹ năng SWE cần một cách kết nối mục tiêu, kinh nghiệm và minh chứng hiện có với hoạt động khả thi, phản hồi và thay đổi kế hoạch. Khi thời gian, ưu tiên hoặc trở ngại thay đổi, kế hoạch cần có thể được xem lại mà vẫn giữ được căn cứ của các quyết định trước. Đây là vấn đề thiết kế được nhóm lựa chọn; mức độ phổ biến của khó khăn và tính phù hợp của giải pháp còn cần được xác lập qua khai thác yêu cầu. Các nguồn về tự điều chỉnh việc học và theo dõi tiến độ cung cấp nền tảng lý luận, không thay thế chứng cứ từ người dùng của dự án. [Panadero, 2017](https://doi.org/10.3389/fpsyg.2017.00422), [Harkin et al., 2016](https://eprints.whiterose.ac.uk/id/eprint/87431/).

Câu hỏi trung tâm là: **Làm thế nào để một nền tảng hỗ trợ người dùng biến mục tiêu phát triển kỹ năng Software Engineering thành hành động phù hợp bối cảnh, nhận phản hồi dựa trên kết quả và tiếp tục điều chỉnh kế hoạch theo thời gian, kể cả sau gián đoạn?** Đề tài hướng đến duy trì liên kết có thể xem lại giữa mục tiêu, căn cứ, hành động và phản hồi. Việc sử dụng thường xuyên, hoàn thành hoạt động và bằng chứng về kỹ năng được xem là các kết quả khác nhau; chưa khẳng định cải thiện kết quả này sẽ tự dẫn đến cải thiện các kết quả còn lại.

## B. Mình đã kiểm tra các reference như thế nào?

| Nguồn | Hiểu đơn giản | Có thể dùng cho phần nào? | Không đủ để khẳng định |
| --- | --- | --- | --- |
| Panadero (2017), mục mô hình chu kỳ Zimmerman | Lên kế hoạch, làm, rồi nhìn lại là các phần liên quan trong quá trình học | Cấu trúc hành trình và lý do có review | Người dùng SWE cần đúng các màn hình/tính năng mình đề xuất |
| Harkin et al. (2016), abstract trên kho đại học | Theo dõi tiến độ là một hướng có bằng chứng nghiên cứu | Lý do xem xét ghi nhận và review kết quả | Nhắc lịch sẽ giữ được người dùng hoặc làm tăng kỹ năng |
| Gollwitzer (1999), abstract và phần mở đầu | Ý định nên được nối với hành động và tình huống cụ thể | Cách nghiên cứu một bước tiếp theo có thể thực hiện | Một task nhỏ hay lịch cố định sẽ phù hợp tất cả |

Nguồn thứ nhất là bài tổng quan mô hình; nguồn thứ hai là meta-analysis; nguồn thứ ba là bài nghiên cứu lý thuyết và bằng chứng về implementation intentions. Không nguồn nào là nghiên cứu trực tiếp về sản phẩm mình. Có thể đọc các bản mở từ link ở phần A; abstract/từng đoạn chỉ là phạm vi đã kiểm tra, chưa gọi là thẩm định toàn bộ phương pháp các công trình.

## C. Mục duy trì sử dụng đã được bổ sung căn cứ

Phần 8 trong [RP00](rp00-product-charter.md) đã có đối chiếu Duolingo: giảm rào cản để tiếp tục, cho phép khoảng nghỉ và điều chỉnh nhắc việc. Điểm tương đồng là hỗ trợ tiếp tục theo đuổi mục tiêu. Hướng của mình là giữ lịch sử và điều chỉnh hoạt động theo bối cảnh, không tự nhập streak hay thuật toán tối ưu notification. Đây là một cách áp dụng cần thử nghiệm; không phải tuyên bố Duolingo thiếu linh hoạt hay sản phẩm mình tốt hơn.

[Ledger chi tiết](../../docs/references/rp01-context-and-continuity-evidence.md) lưu nguồn gốc, locator và giới hạn. So sánh đầy đủ các giải pháp liên quan vẫn thuộc RP02.

## D. Review đã hoàn tất và bước tiếp theo

Người dùng chấp thuận bối cảnh và phát biểu vấn đề, đồng thời yêu cầu cụ thể hóa khả năng develop, độ phức tạp và bao phủ use case. Lời văn đã được giữ trong main.tex. [RP02](rp02-related-solutions-feasibility.md) là bản review tiếp theo; nó chưa được duyệt bởi việc chấp thuận RP01.
