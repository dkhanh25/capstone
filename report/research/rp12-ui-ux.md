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

**Mạch** là tên để review cho không gian phát triển kỹ năng. Mỗi mục tiêu mở vào một bàn làm việc với căn cứ theo trình tự và một bước tiếp theo có thể sửa. Người dùng có thể bắt đầu hoặc tiếp tục khi chỉ có ít thời gian. [Mở prototype trên điện thoại](https://chatgpt.com/space/page_fd1c1ba6f51c8191a76ff897a2b8a938). [Nguồn prototype](../prototypes/rp12/index.html).

## 1. Chọn thư viện trước khi dựng giao diện

So sánh dựa trên bộ control cần thiết, khả năng đổi bố cục, đường từ kit miễn phí sang code và công việc cần viết thêm. Đây là đánh giá thiết kế để review trước khi chọn stack ở RP13.

| Phương án | Component phù hợp | Figma và đường sang implementation | Đánh đổi với RP12 |
| --- | --- | --- | --- |
| **shadcn/ui** | Button, Tabs, Sheet, AlertDialog, Form Field, Textarea, Accordion, Table, Badge, Skeleton, Empty | Tài liệu liệt kê các kit của cộng đồng, gồm shadcncraft Free Starter Kit với Figma variables. Dùng cùng tên component và ánh xạ token CSS khi bàn giao. [Components](https://ui.shadcn.com/docs/components), [Figma resources](https://ui.shadcn.com/docs/figma) | Ưu tiên. Dễ ghép layout theo luồng minh chứng, có control chuẩn làm điểm xuất phát. Team quản lý mã component đã thêm, theme và hành vi ghép. |
| **Material UI** | Form, Dialog, Drawer, Tabs, Table, phản hồi trạng thái | MUI có kit chính thức với bản Community miễn phí. Bảng của MUI ghi giới hạn tùy biến và variables ở bản Community. [MUI for Figma](https://mui.com/material-ui/design-resources/material-ui-for-figma/) | Phương án thay thế nếu cần thư viện React cài sẵn và ưu tiên kit chính thức. Bố cục “Mạch” vẫn cần ghép và tùy chỉnh theme. |
| **Ant Design** | Form, Table, Select, Drawer và component cho quản trị dữ liệu | Tài liệu dự án liệt kê Figma Open Source Library của cộng đồng. Cần kiểm tra phiên bản và variant thực tế theo màn hình. [Components](https://ant.design/components/overview/), [Design resources](https://github.com/ant-design/ant-design/blob/master/docs/resources.en-US.md) | Phù hợp nếu bảng vận hành trở thành phần lớn giao diện. Bộ màn hình owner hiện ưu tiên đọc căn cứ và sửa từng bước. |
| **Mantine** | Nhiều control và hooks, AppShell, Drawer, form controls | Tài liệu xác nhận độ phủ component. Chưa xác minh kit miễn phí tương ứng đủ các variant của RP12. [Mantine](https://mantine.dev/) | Tốc độ ghép UI tốt. Handoff Figma cần thêm đối chiếu theo component. |

**Hướng chọn:** shadcn/ui với kit miễn phí làm chuẩn đối chiếu cấu trúc và token. Ghép bàn làm việc và dòng căn cứ bằng CSS Grid, Card, Separator và Accordion. Tận dụng Table cho catalog vận hành và export history, Sheet cho chi tiết trên màn hẹp, AlertDialog cho hệ quả xóa, Form Field cho lỗi nhập và Alert cho trạng thái cần hành động. Bản HTML hiện dùng control HTML gốc để kiểm tra ý tưởng và luồng. Các instance từ kit Figma và mã component thư viện là đầu ra của bước chuyển thiết kế sang bề mặt tương ứng.

## 2. Bố cục và theme

- **Mục tiêu luôn định vị được.** Tiêu đề lớn, bối cảnh ngắn và thời gian sẵn có ở đầu trang. Điều hướng mục tiêu gồm Tiếp tục, Minh chứng, Nhận định, Kế hoạch và Rà soát.
- **Dòng căn cứ bên trái, một bước khả thi bên phải.** Dòng căn cứ nối phiên bản minh chứng với điều kiện rubric. Nhận định mở từng điều kiện và nguồn dùng. Vùng bước tiếp theo chứa lý do, đầu ra và nút xem hoặc sửa. Luồng ưu tiên một hành động rõ khi quay lại.
- **Mobile đọc theo thứ tự nội dung.** Grid chuyển sang một cột, điều hướng xuống dòng. Dialog ngắn dùng cho xác nhận và chỉnh nhanh. Form dài có trang riêng ở bản triển khai. Thử 320 và 390 CSS px, nút chính cao tối thiểu 44 px trong prototype.
- **Theme dễ tái tạo.** Nền giấy `#F4F1E9`, card `#FFFDF6`, chữ `#17342D`, xanh chủ đạo `#174A3A`, xanh nhạt `#E3F0DB` và nền lưu ý `#F9E7BD`. Dùng token theo vai trò giao diện, radius 8/12 px, cỡ chữ nội dung 16 px và system sans hỗ trợ tiếng Việt. Focus rõ, hỗ trợ keyboard, label form và trạng thái có chữ. [WCAG 2.2](https://www.w3.org/TR/WCAG22/).

## 3. Màn hình, quyền và thao tác

| Màn hình hoặc bề mặt | UC | Dữ liệu và quyết định của người dùng | Component tương ứng |
| --- | --- | --- | --- |
| Truy cập và khôi phục | UC00 | Phiên, đăng nhập và khôi phục. Hiển thị phản hồi khôi phục chung. Prototype minh họa dialog recovery. | Form Field, Input, Alert |
| Mục tiêu và tiếp tục | UC01, UC06 | Chọn/ngưng/tiếp tục mục tiêu, sửa bối cảnh và thời gian, khôi phục bước đang làm. Khi chưa có mục tiêu, đường vào là tạo mục tiêu và chọn tiêu chí. | Tabs, Button, Card, Dialog, Empty |
| Minh chứng | UC02, UC10 | Chọn loại nguồn, ghi nội dung và đóng góp, lưu revision, xem phạm vi trước phân tích. Reflection và lời thuật lại giữ nhãn riêng. | Field, Select, Textarea, Checkbox, Dialog |
| Phân tích và căn cứ | UC03, UC04 | Đọc trạng thái run. Xác nhận, sửa hoặc từ chối đối sánh. Đọc support, currentness và căn cứ theo điều kiện. Chọn ưu tiên thủ công khi phù hợp. | Alert, Accordion, Badge, Sheet |
| Kế hoạch và kết quả | UC05 | Sửa hoặc bỏ gợi ý, lưu bước đã chọn, ghi kết quả hoặc tham chiếu khi đánh dấu hoàn thành, phản hồi về gợi ý. | Field, Card, Button, Alert |
| Rà soát và lịch | UC06, UC08a | Ghi trở ngại, xem phiên bản trước, chỉnh lịch hoặc tạm dừng nhắc. Email tắt mặc định. | Date Picker, Checkbox, Dialog, Timeline bằng Card |
| Catalog và tiêu chí cá nhân | UC07, UC11 | Owner đọc nguồn/điều kiện và định nghĩa tiêu chí riêng. Màn operator tách quyền cho draft, review, publish và retire. Prototype có dialog review. | Table, Sheet, Badge, Dialog |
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

**Kiểm tra đã thực hiện.** Trên prototype, kiểm tra theo chuỗi gửi phân tích → timeout → thử lại → xem kết quả minh họa → xác nhận → lưu bước → ghi rà soát. Kiểm tra bề rộng 390 và 320 px ở màn Tiếp tục, không ghi nhận tràn ngang toàn trang. Các hành vi dùng dữ liệu mẫu trong phiên mở. Các luồng quản trị, tài khoản và vòng đời dữ liệu được mô tả ở mức thiết kế và chỉ có một phần tương tác minh họa.

**Kiểm chứng theo NFR05 khi hiện thực.** Test keyboard, focus, form error, reflow trên các màn quan trọng và trạng thái thay đổi khi polling. Trong bài formative đã định, kiểm tra người dùng hoàn thành vòng chính và phân biệt chất lượng căn cứ với năng lực. Bài quay lại dùng mục tiêu đã lưu, thay ràng buộc thời gian và xác nhận bước trong 3 phút. Các ngưỡng và điều kiện lấy theo RP06.

**Bản thiết kế Figma.** File có 14 frame desktop, 4 frame mobile và hai điểm vào prototype. Các nút và nhãn trạng thái dùng component nội bộ, màu lấy từ variables. Bộ component được ánh xạ sang shadcn/ui theo bảng trên. File hiện không có shadcncraft trong các thư viện kết nối, nên các component nội bộ không phải instance của kit đó. Luồng Figma mô phỏng điều hướng giữa các trạng thái mẫu. Form nhập liệu và các tình huống thay đổi dữ liệu có thể bấm thử trong bản HTML. [Desktop](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=5-29) · [Mobile](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Untitled?node-id=5-619).
