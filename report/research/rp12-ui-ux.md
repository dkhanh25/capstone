---
type: "Analysis"
title: "RP12 — Thiết kế giao diện và luồng tương tác"
description: "Đề xuất thư viện UI, luồng theo UC, trạng thái và prototype để pair review."
tags: ["RP12", "UI", "UX"]
status: "draft"
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id":"RP07","resource":"/report/research/rp07-use-cases.md","title":"Use cases"},{"id":"D33","resource":"/docs/decisions/d33.md","title":"HTTP and data baseline"},{"id":"D34","resource":"/docs/decisions/d34.md","title":"Inference and personalization baseline"},{"id":"SHADCN","resource":"https://ui.shadcn.com/docs/components","title":"shadcn/ui components"},{"id":"WCAG","resource":"https://www.w3.org/TR/WCAG22/","title":"WCAG 2.2"}]
---

# RP12 — Thiết kế giao diện và luồng tương tác

**Eterate** là giao diện RP12 đang được rà soát theo các UC và hợp đồng đã duyệt. [Canvas Eterate](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-181). Xem bảng đối chiếu ở mục 5.

## 1. Chọn thư viện trước khi dựng giao diện

So sánh dựa trên bộ control cần thiết, khả năng đổi bố cục, đường từ kit miễn phí sang code và công việc cần viết thêm. Đây là đánh giá thiết kế để review trước khi chọn stack ở RP13.

| Phương án | Component phù hợp | Figma và đường sang implementation | Đánh đổi với RP12 |
| --- | --- | --- | --- |
| **shadcn/ui** | Button, Tabs, Sheet, AlertDialog, Form Field, Textarea, Accordion, Table, Badge, Skeleton, Empty | Tài liệu liệt kê các kit của cộng đồng, gồm shadcncraft Free Starter Kit với Figma variables. Dùng cùng tên component và ánh xạ token CSS khi bàn giao. [Components](https://ui.shadcn.com/docs/components), [Figma resources](https://ui.shadcn.com/docs/figma) | Ưu tiên. Dễ ghép layout theo luồng minh chứng, có control chuẩn làm điểm xuất phát. Team quản lý mã component đã thêm, theme và hành vi ghép. |
| **Material UI** | Form, Dialog, Drawer, Tabs, Table, phản hồi trạng thái | MUI có kit chính thức với bản Community miễn phí. Bảng của MUI ghi giới hạn tùy biến và variables ở bản Community. [MUI for Figma](https://mui.com/material-ui/design-resources/material-ui-for-figma/) | Phương án thay thế nếu cần thư viện React cài sẵn và ưu tiên kit chính thức. Bố cục tùy chỉnh vẫn cần ghép và tùy chỉnh theme. |
| **Ant Design** | Form, Table, Select, Drawer và component cho quản trị dữ liệu | Tài liệu dự án liệt kê Figma Open Source Library của cộng đồng. Cần kiểm tra phiên bản và variant thực tế theo màn hình. [Components](https://ant.design/components/overview/), [Design resources](https://github.com/ant-design/ant-design/blob/master/docs/resources.en-US.md) | Phù hợp nếu bảng vận hành trở thành phần lớn giao diện. Bộ màn hình owner hiện ưu tiên đọc căn cứ và sửa từng bước. |
| **Mantine** | Nhiều control và hooks, AppShell, Drawer, form controls | Tài liệu xác nhận độ phủ component. Chưa xác minh kit miễn phí tương ứng đủ các variant của RP12. [Mantine](https://mantine.dev/) | Tốc độ ghép UI tốt. Handoff Figma cần thêm đối chiếu theo component. |

**Hướng chọn:** shadcn/ui với kit miễn phí làm chuẩn đối chiếu cấu trúc và token. Ghép bàn làm việc và dòng căn cứ bằng CSS Grid, Card, Separator và Accordion. Tận dụng Table cho catalog vận hành và export history, Sheet cho chi tiết trên màn hẹp, AlertDialog cho hệ quả xóa, Form Field cho lỗi nhập và Alert cho trạng thái cần hành động. Bảng này lưu kết quả nghiên cứu thư viện cho handoff. Coverage giao diện được xác minh trên canvas Eterate.

## 2. Bố cục Eterate

Canvas chia các luồng desktop và mobile theo nhóm màn hình. Trên desktop, Nhận định đặt minh chứng và các điều kiện rubric cạnh nhau. Kế hoạch đặt danh sách bước cạnh chi tiết bước đang chọn. Đây là hai bề mặt chính của UC04. Màu, cấu trúc component và nội dung hiện hành lấy từ canvas Eterate.
## 3. Màn hình, quyền và thao tác

| Màn hình hoặc bề mặt | UC | Dữ liệu và quyết định của người dùng | Component tương ứng |
| --- | --- | --- | --- |
| Truy cập và khôi phục | UC00 | Phiên, đăng nhập và khôi phục. Hiển thị phản hồi khôi phục chung.  | Form Field, Input, Alert |
| Mục tiêu và tiếp tục | UC01, UC06 | Chọn/ngưng/tiếp tục mục tiêu, sửa bối cảnh và thời gian, khôi phục bước đang làm. Khi chưa có mục tiêu, đường vào là tạo mục tiêu và chọn tiêu chí. | Tabs, Button, Card, Dialog, Empty |
| Minh chứng | UC02, UC10 | Chọn loại nguồn, ghi nội dung và đóng góp, lưu revision, xem phạm vi trước phân tích. Reflection và lời thuật lại giữ nhãn riêng. | Field, Select, Textarea, Checkbox, Dialog |
| Phân tích và căn cứ | UC03, UC04 | Đọc trạng thái run. Xác nhận, sửa hoặc từ chối đối sánh. Đọc support, currentness và căn cứ theo điều kiện. Chọn ưu tiên thủ công khi phù hợp. | Alert, Accordion, Badge, Sheet |
| Kế hoạch và kết quả | UC05 | Sửa hoặc bỏ gợi ý, lưu bước đã chọn, ghi kết quả hoặc tham chiếu khi đánh dấu hoàn thành, phản hồi về gợi ý. | Field, Card, Button, Alert |
| Rà soát và lịch | UC06, UC08a | Ghi trở ngại, xem phiên bản trước, chỉnh lịch hoặc tạm dừng nhắc. Email tắt mặc định. | Date Picker, Checkbox, Dialog, Timeline bằng Card |
| Catalog và tiêu chí cá nhân | UC07, UC11 | Owner đọc nguồn/điều kiện và định nghĩa tiêu chí riêng. Màn operator tách quyền cho draft, review, publish và retire.  | Table, Sheet, Badge, Dialog |
| Dữ liệu riêng | UC09 | Yêu cầu export, kiểm tra hạn tải, xem trước ảnh hưởng, xác nhận xóa và xem trạng thái được phép. | Table, Alert, AlertDialog |

## 4. Trạng thái và phản hồi

| Trạng thái | UI cần làm |
| --- | --- |
| Chưa có minh chứng hoặc thiếu điều kiện | Chỉ rõ cần thêm gì và giữ đường lập kế hoạch thủ công. Thiếu căn cứ được mô tả theo tiêu chí đang xem. |
| Đã tiếp nhận / đang chạy | Dùng trạng thái từ API sau `202`, cho rời màn hình, đọc lại theo mã khi quay lại. Hiện hành động hủy khi còn hiệu lực. |
| Timeout / lỗi dịch vụ | Báo lượt chưa hoàn tất và giữ bản đã lưu. Có thử lại hoặc làm thủ công. Khi cần báo lỗi, hiển thị correlation ID có thể sao chép từ lỗi HTTP. |
| Provisional / đã rà soát | Hiện trạng thái bằng chữ cạnh đề xuất. Xác nhận mapping xác định căn cứ dùng được trong phạm vi đề xuất. Support và độ mới hiển thị riêng. |
| Cũ / bị xóa / mất quyền | Bản cũ còn quyền có nhãn và phiên bản. Nội dung bị gỡ chỉ để trạng thái hoặc giới hạn được phép. Xung đột `412` giữ nội dung đang sửa để đối chiếu. |
| Email tắt / bàn giao chưa rõ | Mốc trong app vẫn hiện theo lịch. Trạng thái email phân biệt đang chờ, đã bàn giao và chưa rõ. |

**Kiểm chứng theo NFR05 khi hiện thực.** Test keyboard, focus, form error, reflow trên các màn quan trọng và trạng thái thay đổi khi polling. Trong bài formative đã định, kiểm tra người dùng hoàn thành vòng chính và phân biệt chất lượng căn cứ với năng lực. Bài quay lại dùng mục tiêu đã lưu, thay ràng buộc thời gian và xác nhận bước trong 3 phút. Các ngưỡng và điều kiện lấy theo RP06.

## 5. Đối chiếu canvas Eterate, 19/12/2026

**Cập nhật 20/12/2026.** Đọc lại metadata trực tiếp từ đúng trang Eterate. Bảng bên dưới giữ lịch sử quan sát ngày 19/12. Các mục có bằng chứng mới được cập nhật ở đây.

| Phạm vi | Bằng chứng mới | Còn cần xác minh |
| --- | --- | --- |
| UC04 | D08.09 có đề xuất R3 và sửa lý do; D08.15 có xác nhận lưu ưu tiên; D08.17 và M08.17 hiển thị R3, lý do đã lưu và bước 15 phút. D08.18/D08.20 có lưu lỗi và nhận định thay đổi. D08.43–D08.46 đặt riêng ba tình huống. D33 thêm thứ tự ưu tiên và sửa bước. | Bấm end-to-end, kiểm hủy và không lưu ngầm, xử lý hai tab và thao tác mobile. |
| UC03 | D17 có các nhóm sửa/xác nhận đối sánh, timeout và thiếu căn cứ. D32.16 có form lý do trên R3; D32.17 có trạng thái đã ghi. | Kiểm đường quay về đúng nguồn hoặc đối sánh và giữ nguyên snapshot. Phân biệt thao tác lưu thật với trạng thái mô phỏng. |
| UC00–UC02, UC05–UC11 | Canvas có các nhóm D/M13–23 và D/M25–36 đặt tên theo UC. D14 có chọn tiêu chí/phiên bản, D21 có xác nhận bật email và kết quả bàn giao, D22 có phạm vi export, hết hạn và xử lý xóa. | Đối chiếu từng nhánh, link prototype và nội dung trường nhập. Tên frame chỉ định vị, chưa đủ để duyệt acceptance hoặc usability. |

Hai điểm UX nên kiểm tra khi walkthrough là phân biệt nút ghi ưu tiên với nút lưu bước, và làm rõ điểm đến sau khi ghi phản biện. Kiểm tra trên mobile xem người dùng đọc được R3 và lý do trước khi cuộn đến nút lưu. [Danh sách frame xuất cho Chương 3](../images/eterate/index.md).

HEAD lúc bắt đầu là `f63d05c`. Đối chiếu [ca sử dụng](rp07-use-cases.md), [API RP10](rp10-data-api.md) và [inference RP11](rp11-inference.md) với trang [Eterate · Desktop & Mobile](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-181). **Đã có** áp dụng cho phần đã thấy. **Cần sửa** áp dụng cho gap quan sát trên frame cụ thể. **Chưa xác minh** áp dụng cho các nhánh hoặc đường bấm chưa kiểm tra được. Tên section và tên frame chỉ dùng để định vị. Connector chạm giới hạn Starter. Trình duyệt đọc được các frame bên dưới nhưng chưa xác minh wiring của prototype.

| UC | Frame hoặc vị trí trên Eterate | Nhánh chính và lỗi cần rà | Trạng thái |
| --- | --- | --- | --- |
| UC04 | [D08.01 · Giới hạn · R3](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-275), [D03.06 · Chỉnh bước](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-233) | D08.01 có evidence v8, R1–R3, hỗ trợ một phần và lưu ý thiếu giải thích. D03.01 có bước đang thực hiện 15 phút, lý do R3 và “Xem căn cứ”. D03.06 có form chỉnh bước với Hủy/Lưu. | **Đã có** căn cứ R3 và chỉnh bước đang có. **Cần sửa** điểm vào chọn/đổi ưu tiên cạnh R3: D08.01 hiện có “Xem kế hoạch” và “Rà soát liên kết”. **Chưa xác minh** xác nhận lý do, draft mới từ priority, ba loại gap, lỗi lưu và stale trên các đường khác. |
| UC00 | D/M · 12 Truy cập | Khôi phục sai/hết hạn và thử lại. | **Chưa xác minh** |
| UC01 | D/M · 09 Mục tiêu | Chọn criterion/version và vai trò chính/khám phá. | **Chưa xác minh** |
| UC02 | D/M · 05 Minh chứng, 06 Phiên bản, 07 Đối chiếu | D08.01 hiện v8 đã chọn. Cần kiểm tra toàn bộ revision được gửi và việc loại nguồn ngoài phạm vi. | **Đã có** nhãn v8 ở D08.01. **Chưa xác minh** phạm vi submit. |
| UC03 | D/M · 07 Đối chiếu, 08 Nhận định | Tách đề xuất, quyết định mapping và submit assessment. Kiểm tra phiên bản, timeout, thiếu căn cứ và đường thủ công. | **Đã có** trình bày căn cứ theo điều kiện ở D08.01. **Chưa xác minh** toàn bộ trình tự và các lỗi. |
| UC05 | D03.01, [D03.06 · Chỉnh bước](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-233), D · 04 Thực hành | Tạo bước thủ công hoặc dùng gợi ý, chỉnh/bỏ, usefulness riêng với completion. | **Đã có** thao tác Thêm bước, Chỉnh bước và Ghi kết quả trên D03.01. **Chưa xác minh** đường bấm, bỏ gợi ý và usefulness. |
| UC06 | D/M · 01 Hôm nay, 03 Kế hoạch, 10 Lịch sử | Khôi phục goal/bản nháp, chưa làm/bị chặn/bỏ qua, giữ hoặc sửa có lý do. | **Chưa xác minh** |
| UC07 | D08.06 · Bộ tiêu chí, D08.07 · Vận hành bộ tiêu chí, D08.08 · Đã rà soát bản nháp | Draft, review, publish hoặc chặn, retire và dùng phiên bản lịch sử. | **Chưa xác minh** đường bấm và nhánh chặn/retire. |
| UC08a | D03.01 có điểm vào Lịch rà soát | Email tắt mặc định, giờ/múi giờ/kênh, bàn giao và link mở đúng goal. | **Đã có** điểm vào từ Kế hoạch. **Chưa xác minh** hành vi và trạng thái. |
| UC09 | D/M · 11 Tài khoản | Xác nhận phạm vi xóa, xử lý/kết thúc, export đang chuẩn bị/tải được/hết hạn. | **Chưa xác minh** |
| UC10 | D/M · 05 Minh chứng | Nguồn, nhãn lời thuật lại chưa xác minh và lưu revision. | **Chưa xác minh** |
| UC11 | D08.06 và D/M · 09 Mục tiêu | Điều kiện quan sát, phiên bản riêng và chọn vào goal. | **Chưa xác minh** |

### Batch UC04 để review

1. Giữ căn cứ đang có ở D08.01. Thêm “Chọn làm ưu tiên” ngay cạnh R3 và hiển thị “Đổi ưu tiên” khi đã có lựa chọn. Dialog giữ mã điều kiện, phiên bản đánh giá và revision minh chứng, với lý do sửa được. Hủy giữ ưu tiên cũ.
2. Xác nhận lưu qua hợp đồng `POST /goals/{id}/priorities` của RP10. Sau khi lưu, hiển thị lựa chọn và link mở bản nháp Kế hoạch. Nhánh `assessment_changed` giữ lý do đang sửa, cho tải nhận định mới hoặc chuyển sang lập bước thủ công. Nếu lưu thất bại, giữ ưu tiên hiện hành và cho thử lại.
3. Bản nháp giữ đúng R3 và lý do đã chọn. Ví dụ 15 phút: viết một ca kiểm thử biên trên với đầu vào 6, nêu assertion kỳ vọng từ chối và giải thích vì sao ca đầu vào 0 chưa kiểm tra điều này. Hiện riêng “Lưu bước” và “Hủy bản nháp”. Chỉ thao tác Lưu bước mới đổi kế hoạch. Hủy bản nháp giữ ưu tiên đã xác nhận và kế hoạch trước đó.

| Loại khoảng trống | Cách thể hiện và bước gợi ý |
| --- | --- |
| Thiếu minh chứng | Nêu đoạn hoặc giải thích còn thiếu. R3 hiện tại thuộc loại này. Gợi ý bổ sung phạm vi assertion và ca biên trên. |
| Minh chứng mâu thuẫn | Hiện hai đoạn áp dụng cùng phạm vi/phiên bản và gợi ý đối chiếu, xác nhận lại nguồn. |
| Có căn cứ cho thấy điều kiện chưa đạt | Chỉ rõ kỳ vọng và kết quả quan sát không khớp. Ví dụ log cho thấy ca đầu vào 6 được chấp nhận. Gợi ý sửa điều kiện biên và ghi kết quả kiểm tra lại. |

**Điểm đối chiếu API.** [Hợp đồng UC04](../../contracts/uc04/README.md) dùng `gapId` do backend cấp để trỏ đúng R3 trong một nhận định. Bản nháp nhận `priorityId`, căn cứ, lý do đã lưu và phiên bản kế hoạch làm mốc. Lưu bước dùng `priorityId` để backend kiểm tra và giữ căn cứ. Trạng thái review prototype vẫn theo bằng chứng trên canvas.

### Hình cho Chương 3

Hai frame hiện có để xuất trực tiếp từ Eterate là [D08.01](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-275) cho nhận định theo căn cứ và [D03.06](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=13-233) cho chỉnh bước hiện có. Chúng minh họa hai bề mặt độc lập. Hình chọn ưu tiên, xác nhận lý do và bản nháp gắn R3 sẽ được bổ sung sau khi dựng và kiểm tra. Lượt này chưa sửa frame và chưa xuất ảnh.

## 6. Walkthrough từ góc nhìn người dùng mới

Rà coverage trước khi chỉnh microcopy. Lượt này xác nhận thêm nhóm frame D09 có danh sách, thêm, chỉnh, lưu và tạm dừng mục tiêu trên cây layer Eterate. Chọn criterion/version và vai trò chính/khám phá vẫn **chưa xác minh**. Connector tiếp tục bị giới hạn Starter và thao tác chọn frame qua trình duyệt hết thời gian. Bảng mục 5 là đối chiếu 12 UC theo phạm vi có thể quan sát. Tên layer chưa xác nhận điều khiển hay điểm đến. Tiêu chí duyệt từng luồng là người dùng tìm được điểm vào từ màn hình quen thuộc, hiểu việc sắp làm, thực hiện quyết định và nhìn thấy kết quả hoặc biết cách phục hồi. [Nielsen Norman Group](https://www.nngroup.com/articles/ten-usability-heuristics/).

| Màn hình đã đọc | Góc nhìn người dùng mới | Đề xuất sau khi chốt coverage |
| --- | --- | --- |
| D08.01, Nhận định R3 | Hai cột giúp đọc minh chứng cạnh lý do. Câu “Chưa thể kết luận về năng lực của bạn” đặt giới hạn rõ. “Rà soát liên kết” chưa nói đối tượng liên kết và “Xem kế hoạch” chưa giúp chọn việc cần ưu tiên ngay. | Dùng “Kiểm tra minh chứng gắn với tiêu chí” nếu đó là điểm vào review mapping. Đặt “Chọn làm ưu tiên” cạnh điều kiện và cho biết tác động ở bước xác nhận. |
| D08.01, nhãn và nguồn | “Đã chọn” và v8 hữu ích. Badge “Hỗ trợ một phần” cần đủ ngữ cảnh để hiểu đánh giá tài liệu đang có. Mã SWE-TST-02 và R3 hỗ trợ tham chiếu, nhưng người mới cần tên điều kiện đi kèm. | Giữ mã cùng tên đọc được và nhãn ngắn như “Minh chứng hỗ trợ một phần”. Với mỗi gap nêu điều đã thấy, còn thiếu gì và hành động phù hợp. |
| D03.01, Kế hoạch | “Ghi kết quả”, “Chỉnh bước”, thời lượng và “Xem căn cứ” là các tín hiệu cụ thể. Bước đang làm dễ phân biệt với các bước đã ghi kết quả trên frame. | Giữ các nhãn này. Bước mới từ UC04 cần trạng thái “Bản nháp” và nút lưu riêng trước khi xuất hiện trong kế hoạch. |
| D03.06, Chỉnh bước | “Việc cần làm” và “Kết quả mong đợi” phân biệt được hoạt động với đầu ra. Người dùng mới có thể cần một ví dụ ngắn về đầu ra có thể quan sát. | Ví dụ ngay dưới trường kết quả. Nếu lỗi, chỉ rõ trường cần sửa, giữ dữ liệu và đưa focus về lỗi. [WCAG 2.2, mục 3.3](https://www.w3.org/TR/WCAG22/#input-assistance). |

**Đề xuất cụ thể hóa NFR05, chờ review.** Thử với người dùng lần đầu bằng một tình huống và mục tiêu, không chỉ đường bấm trước. Ghi lần bấm đầu, nhãn người dùng hiểu sai và điểm phải nhờ trợ giúp. Giữ các mốc đã duyệt: 4/5 hoàn thành luồng chính trong 15 phút không trợ giúp, 4/5 hiểu đúng ý nghĩa của thiếu minh chứng và completion, và 4/5 quay lại xác nhận hoặc đổi bước trong 3 phút. Đây là kiểm tra bổ sung về khả năng tự tìm đường, chưa có kết quả người dùng.
