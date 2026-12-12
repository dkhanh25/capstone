---
type: "Requirements Review"
title: "RP04 — Danh mục chức năng và điều kiện nghiệm thu"
description: "Đề xuất đủ FR01–FR16 theo actor/rule đã duyệt, với disposition và acceptance quan sát được."
tags: ["requirements", "RP04"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T17:00:18Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Approved RP03"}, {"id": "D20", "resource": "/docs/decisions/d20.md", "title": "RP04 scope proposal"}, {"id": "RP04R", "resource": "/docs/references/rp04-functional-evidence.md", "title": "Source basis and limits"}]
---

# RP04 — Danh mục chức năng và điều kiện nghiệm thu

**Trạng thái:** người dùng đã duyệt ngày 12/12/2026 theo [D21](../../docs/decisions/d21.md); không đồng nghĩa đã hiện thực/kiểm thử. Các lựa chọn dưới đây giữ lại lập luận khi đề xuất. Toàn bộ FR01–FR16 đã có disposition: **15 chức năng trong phạm vi đề xuất**, **1 mục không chọn**, **82 AC** và **3 scope-boundary checks** cho FR14. Hướng B và RP03 đã duyệt là nền tảng, RP04 đã được duyệt riêng qua D21; RP05 vẫn chờ review.

## 1. Các lựa chọn cần review trước

- Cho tạo nhiều mục tiêu SWE độc lập; mỗi lần phân tích/review/action chọn rõ goal. Không tối ưu lịch chéo mục tiêu hoặc cố định một role.
- Đưa FR11 vào dạng ghi reflection/ý kiến ngoài do owner nhập, rõ attribution; không tài khoản mentor, mời, gửi tin hay share.
- Đưa FR12 vào dạng tiêu chí SWE riêng: có điều kiện quan sát, owner/version rõ, không giả làm catalog chung hoặc level có nguồn.
- FR13 đề xuất checkpoint trong app và email opt-in. Thời gian/timezone user chọn; không mặc định weekly hay dùng bandit.
- Không chọn FR14 import tự động cho phạm vi sản phẩm đề xuất. FR04 vẫn nhập text/excerpt và URL tham chiếu; không hứa import ở sprint sau. Muốn thêm phải đổi scope và thiết kế đầy đủ.
- Giữ access/recovery/export/deletion, catalog publication và chu trình review/replan là chức năng hoàn chỉnh; mức implementation không giảm phạm vi tài liệu.

Những giới hạn này nhằm giữ đủ chu trình trong khi kiểm soát tự động hóa. Đây là đề xuất của nhóm để review, không phải kết luận được nguồn ngoài xác nhận.

## 2. Bảng disposition toàn bộ chức năng

| Mã | Chức năng | Disposition | Actor | AC |
| --- | --- | --- | --- | --- |
| [FR01](../../docs/requirements/functional/fr01.md) | Không gian cá nhân và vòng đời tài khoản | Giữ và sửa | A01 | 5 |
| [FR02](../../docs/requirements/functional/fr02.md) | Mục tiêu phát triển và bối cảnh cá nhân | Giữ và sửa | A01 | 7 |
| [FR03](../../docs/requirements/functional/fr03.md) | Tra cứu tiêu chí kỹ năng và căn cứ nguồn | Giữ và sửa | A01 | 5 |
| [FR04](../../docs/requirements/functional/fr04.md) | Quản lý minh chứng, nguồn và phiên bản | Giữ và sửa | A01 | 6 |
| [FR05](../../docs/requirements/functional/fr05.md) | Đối sánh minh chứng–tiêu chí có rà soát | Giữ và sửa | A01, A03 | 5 |
| [FR06](../../docs/requirements/functional/fr06.md) | Nhận định kỹ năng có giới hạn và căn cứ | Giữ và sửa | A01, A03 | 6 |
| [FR07](../../docs/requirements/functional/fr07.md) | Giải thích khoảng trống và lựa chọn ưu tiên | Giữ và sửa | A01 | 5 |
| [FR08](../../docs/requirements/functional/fr08.md) | Kế hoạch phát triển điều chỉnh theo bối cảnh | Giữ và sửa | A01, A03 | 6 |
| [FR09](../../docs/requirements/functional/fr09.md) | Review kết quả, lịch sử và nhận định lại | Giữ và sửa | A01, A03 | 6 |
| [FR10](../../docs/requirements/functional/fr10.md) | Phản hồi về mức hữu ích của gợi ý | Giữ và sửa | A01 | 4 |
| [FR11](../../docs/requirements/functional/fr11.md) | Tự phản ánh và ghi nhận ý kiến bên ngoài | Bổ sung có giới hạn | A01 | 4 |
| [FR12](../../docs/requirements/functional/fr12.md) | Tiêu chí phát triển cá nhân | Bổ sung có giới hạn | A01 | 5 |
| [FR13](../../docs/requirements/functional/fr13.md) | Nhắc review do người dùng kiểm soát | Giữ và sửa | A01, A04 | 6 |
| [FR14](../../docs/requirements/functional/fr14.md) | Import và đồng bộ minh chứng tự động | Không chọn | A01 | 0; 3 SC |
| [FR15](../../docs/requirements/functional/fr15.md) | Quản lý và công bố catalog tiêu chí | Giữ và sửa | A02 | 6 |
| [FR16](../../docs/requirements/functional/fr16.md) | Tiếp tục và quay lại sau gián đoạn | Giữ và sửa | A01 | 6 |

Không gộp mất ID hay dùng nhãn MVP/deferred cũ. Mỗi FR có phạm vi riêng: FR04 lưu input; FR05 lưu association/review; FR06 diễn giải; FR07 giải thích focus; FR08 quản lý action; FR09 nhận result/review/reassessment; FR10 usefulness; FR11 phản ánh/opinion; FR16 khôi phục và dẫn tiếp công việc. Các tính năng liên quan dùng cùng dữ liệu, không xây thành những sản phẩm riêng.

## 3. Cách đọc và căn cứ

Mỗi record có nhu cầu, actor, trigger/input/output, BR, UC sơ bộ và AC. Cách viết quan sát được, truy vết và tách “cần gì” khỏi “dùng công nghệ nào” tham khảo [NASA Appendix C](https://www.nasa.gov/reference/appendix-c-how-to-write-a-good-requirement/). Đây là hướng dẫn kỹ thuật, không phải chuẩn trường bắt buộc.

Quyền tham khảo [OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html); attribution/revision tham khảo [W3C PROV-O](https://www.w3.org/TR/prov-o/). Chu trình và các pattern có nguồn từ RP00–RP02. [Ledger RP04](../../docs/references/rp04-functional-evidence.md) chỉ rõ nguồn hỗ trợ điều gì; không dùng citation để hợp thức hóa quota, tính năng hoặc mức chính xác do mình tự đặt.

Các ID AC giữ mục đích liên tục nhưng nội dung đã sửa trong ngữ cảnh RP04. [Snapshot nguyên trạng](../../docs/requirements/history/functional-records-before-rp04.json) giữ các record trước sửa. Old AT/appendix không phải test coverage của AC hiện hành.

## 4. Đặc tả chức năng và acceptance đầy đủ

### FR01 — Không gian cá nhân và vòng đời tài khoản

**Disposition:** Giữ và sửa. Giữ đầy đủ access/recovery/export/deletion thay vì chỉ cô lập dữ liệu trong demo.

**Actor:** A01. **Nhu cầu:** UN02, UN05. **Rule:** BR06, BR15. **UC dự kiến:** UC00, UC09.

- **Trigger:** Thiết lập/truy cập tài khoản, khôi phục quyền truy cập hoặc yêu cầu export/xóa.
- **Input/tiền đề:** Danh tính và yêu cầu của chủ tài khoản đã xác thực.
- **Output:** Workspace/session riêng hoặc trạng thái export/xóa.

- **FR01-AC01:** Tạo tài khoản, đăng nhập/đăng xuất và lấy lại quyền truy cập theo luồng được hỗ trợ; truy cập thất bại không mở workspace riêng.
- **FR01-AC02:** Tài khoản khác không đọc/sửa được dữ liệu trực tiếp hoặc suy ra; quyền catalog không mở quyền hồ sơ riêng.
- **FR01-AC03:** Chủ dữ liệu yêu cầu export mục tiêu/context, evidence, quyết định, plan/result/review và feedback với nhãn nguồn/phiên bản; lỗi export không lộ dữ liệu người khác.
- **FR01-AC04:** Yêu cầu xóa được chủ tài khoản xác nhận ngăn truy cập riêng, xử lý mới và nhắc tương lai; trạng thái xóa hiển thị và dữ liệu suy ra tuân theo lifecycle.
- **FR01-AC05:** Lỗi xác thực/lifecycle không làm mất dữ liệu không liên quan; cửa sổ xóa, backup, provider và thời gian hoàn tất được đặc tả ở RP06.

### FR02 — Mục tiêu phát triển và bối cảnh cá nhân

**Disposition:** Giữ và sửa. Bỏ giới hạn một goal và một role; không thêm bộ tối ưu lịch đa mục tiêu.

**Actor:** A01. **Nhu cầu:** UN01, UN04, UN05. **Rule:** BR05, BR11, BR12, BR16. **UC dự kiến:** UC01, UC06.

- **Trigger:** Tạo/sửa/chọn/pause/resume/close mục tiêu hoặc đổi context.
- **Input/tiền đề:** Đầu ra SWE mong muốn, tiêu chí chung/cá nhân và context tùy chọn.
- **Output:** Goal/context revision, trọng tâm và trạng thái rõ.

- **FR02-AC01:** Tạo mục tiêu SWE có đầu ra mong muốn không rỗng, chọn tiêu chí đã publish hoặc tiêu chí cá nhân và lưu context; thiếu thông tin thời gian/deadline vẫn dùng được.
- **FR02-AC02:** Tạo được nhiều mục tiêu độc lập và chọn rõ mục tiêu cho mỗi analysis/review/action; output không tự trộn các mục tiêu.
- **FR02-AC03:** Sửa đầu ra, tiêu chí hoặc context giữ revision trước và chỉ rõ trường thay đổi; chỉ các kết quả/plan phụ thuộc bị ảnh hưởng mới cần review.
- **FR02-AC04:** Goal được pause/resume/close mà không xóa lịch sử; mục tiêu paused/closed không tự là đối tượng nhắc active.
- **FR02-AC05:** Goal chưa được catalog hỗ trợ vẫn lưu/lập kế hoạch thủ công với giới hạn rõ; không bịa tương đương tiêu chí hoặc kết luận kỹ năng.
- **FR02-AC06:** Đổi thời gian khả dụng cho phép giữ/sửa hoạt động liên quan mà không tự đổi nhận định năng lực; chỉnh sửa của user được giữ.
- **FR02-AC07:** Mở lại goal khôi phục tiêu chí/phiên bản và trạng thái đang làm, không buộc nhập lại hồ sơ.

### FR03 — Tra cứu tiêu chí kỹ năng và căn cứ nguồn

**Disposition:** Giữ và sửa. Bỏ danh mục cố định; giữ tiêu chí chung khác criterion cá nhân.

**Actor:** A01. **Nhu cầu:** UN01, UN03. **Rule:** BR05, BR10, BR13, BR16. **UC dự kiến:** UC01, UC04.

- **Trigger:** Tra cứu/chọn tiêu chí hoặc xem cơ sở nhận định.
- **Input/tiền đề:** Catalog publish hoặc criterion riêng được ghi nhãn.
- **Output:** Điều kiện quan sát, nguồn/version và giới hạn nhãn mức.

- **FR03-AC01:** Mỗi tiêu chí chung có ID ổn định, nhóm kỹ năng, điều kiện quan sát, nguồn, version và lý do tổng hợp của nhóm.
- **FR03-AC02:** Nhãn level/target nếu có phải rõ do nguồn hay nhóm tạo, có ý nghĩa theo task; không gán thành chuẩn tuyển dụng phổ quát.
- **FR03-AC03:** Chỉ chọn mới nội dung chung ở bản publish còn khả dụng; bản retired từng dùng vẫn nhận diện được trong lịch sử được phép.
- **FR03-AC04:** Phân biệt target đã chọn với chủ đề khám phá và giới hạn nguồn; thiếu công nghệ không nằm trong target không tự bị chấm thiếu.
- **FR03-AC05:** Tiêu chí riêng có nhãn cá nhân, không được hiển thị như catalog chung hoặc tương đương được nguồn công nhận.

### FR04 — Quản lý minh chứng, nguồn và phiên bản

**Disposition:** Giữ và sửa. Giữ nhập thủ công và reference URL; không fetch, upload nhị phân hoặc chạy code.

**Actor:** A01. **Nhu cầu:** UN02. **Rule:** BR01, BR03, BR06, BR12, BR15. **UC dự kiến:** UC02, UC09.

- **Trigger:** Nhập/mở/sửa/xóa/chọn evidence.
- **Input/tiền đề:** Tiêu đề, loại, text/excerpt; nguồn/đóng góp/ngày nếu có.
- **Output:** Evidence revision riêng có attribution và selection.

- **FR04-AC01:** Lưu evidence loại project/coursework/practice/note/task-response có tiêu đề, loại và text/excerpt không rỗng; context/đóng góp/ngày thiếu được ghi rõ.
- **FR04-AC02:** Input sai có lỗi theo trường và giữ phần đang nhập; giới hạn cấu hình hiển thị trước, không cắt ngầm nội dung.
- **FR04-AC03:** Mở lại đúng nội dung đã lưu; chỉnh sửa tạo revision nhận diện được và giữ attribution/đóng góp.
- **FR04-AC04:** User chọn rõ evidence revision dùng cho analysis và xem được danh sách; không tự đưa toàn bộ tài khoản vào hoặc gửi đi.
- **FR04-AC05:** Xóa evidence ngăn truy cập/chọn/tái sử dụng và làm cũ hoặc redact output phụ thuộc theo lifecycle.
- **FR04-AC06:** Link có nhãn tham chiếu, không coi là artifact đã đọc/xác minh; lưu URL không tự cấp quyền truy cập nguồn hoặc chạy code.

### FR05 — Đối sánh minh chứng–tiêu chí có rà soát

**Disposition:** Giữ và sửa. Giữ review và kiểm tra tham chiếu; quote khớp không tự bảo đảm ngữ nghĩa đúng.

**Actor:** A01, A03. **Nhu cầu:** UN02, UN03. **Rule:** BR02, BR03, BR04, BR12. **UC dự kiến:** UC03.

- **Trigger:** Yêu cầu analysis hoặc sửa một liên hệ.
- **Input/tiền đề:** Evidence/criterion revision đã chọn.
- **Output:** Đề xuất mapping và quyết định owner riêng biệt.

- **FR05-AC01:** Mỗi đề xuất có criterion/version, đoạn evidence khớp revision, giải thích và nguồn phương pháp; input không liên quan có thể không có mapping và nêu lý do.
- **FR05-AC02:** ID không tồn tại/không có quyền, output sai cấu trúc hoặc đoạn không nằm trong revision không thành mapping thành công hay căn cứ assessment.
- **FR05-AC03:** Owner xác nhận, sửa criterion/đoạn dẫn bằng tham chiếu hợp lệ hoặc từ chối; đề xuất gốc và quyết định được gán nguồn riêng.
- **FR05-AC04:** Đề xuất chưa review có nhãn tạm thời; assessment chỉ rõ liên hệ đã review và bỏ liên hệ bị từ chối; từ chối hết có thể dẫn tới chưa đủ căn cứ.
- **FR05-AC05:** Sửa/xóa trong lúc phân tích không tạo output hiện hành trên input cũ hoặc lộ nội dung đã xóa; lỗi giữ input và có đường retry kiểm soát.

### FR06 — Nhận định kỹ năng có giới hạn và căn cứ

**Disposition:** Giữ và sửa. Không điểm mastery toàn cục hay chứng nhận; rubric/level cụ thể chốt ở RP05.

**Actor:** A01, A03. **Nhu cầu:** UN03, UN05. **Rule:** BR01, BR02, BR03, BR06, BR07, BR08, BR10, BR12, BR13. **UC dự kiến:** UC03, UC06.

- **Trigger:** Yêu cầu nhận định hoặc đánh giá lại.
- **Input/tiền đề:** Goal/criterion/evidence và mapping đã review, phương pháp nhận diện được.
- **Output:** Assessment có support, căn cứ, uncertainty và currentness.

- **FR06-AC01:** Mỗi criterion hiển thị supported/partial/insufficient/conflicting, căn cứ có attribution, lý do và câu hỏi còn mở; link/tự khai không tự chứng minh hành vi đã thực hiện.
- **FR06-AC02:** Level tách riêng khỏi support, dựa trên rubric/phương pháp rõ và không xuất nếu chưa có rule bảo vệ được; nhãn cá nhân/nhóm không là chứng nhận industry.
- **FR06-AC03:** Evidence thiếu, không liên quan hoặc mâu thuẫn cho kết quả có giới hạn tương ứng, không quy thành zero ability hay bịa assessment thành công.
- **FR06-AC04:** Snapshot ghi goal/criterion/evidence/mapping revision, method/model và thời điểm; không nói dữ liệu không được chọn là không tồn tại.
- **FR06-AC05:** Thay đổi phụ thuộc thực sự làm output liên quan stale/historical; chạy lại chỉ đổi phương pháp được ghi là diễn giải lại, không tự là học tiến bộ.
- **FR06-AC06:** Owner phản đối kết luận và quay lại evidence/mapping review được; ghi phản đối nhưng đồng ý của owner không thành kiểm chứng độc lập.

### FR07 — Giải thích khoảng trống và lựa chọn ưu tiên

**Disposition:** Giữ và sửa. Thiếu evidence không bị coi là không có khả năng.

**Actor:** A01. **Nhu cầu:** UN03, UN04. **Rule:** BR02, BR08, BR11, BR12, BR16. **UC dự kiến:** UC04.

- **Trigger:** Xem phần chưa rõ và chọn ưu tiên tiếp.
- **Input/tiền đề:** Assessment/criterion trong phạm vi và ưu tiên owner.
- **Output:** Danh sách gap/uncertainty có lý do, focus/thứ tự cá nhân.

- **FR07-AC01:** Mỗi mục chưa rõ nêu điều kiện kỳ vọng, support và loại vấn đề: thiếu/một phần evidence, mâu thuẫn hoặc điều kiện quan sát chưa đáp ứng.
- **FR07-AC02:** Assessment cũ/thiếu có nhãn giới hạn; không âm thầm dùng kết luận cũ sinh khuyến nghị hiện hành có căn cứ.
- **FR07-AC03:** User chọn/sắp lại ưu tiên và xem lý do đề xuất; thứ tự cá nhân không sửa tiêu chí chung.
- **FR07-AC04:** Khi target đã chọn đều có support, chỉ mô tả kết quả trong phạm vi đó và cho khám phá/review, không tuyên bố sẵn sàng phổ quát.
- **FR07-AC05:** Nguồn/criterion bị xóa hoặc không khả dụng có giới hạn theo từng mục, không điểm số khó hiểu; vẫn có đường plan thủ công theo goal.

### FR08 — Kế hoạch phát triển điều chỉnh theo bối cảnh

**Disposition:** Giữ và sửa. Giữ cả đường thủ công; bỏ trần số action tùy ý và tối ưu lịch đời sống.

**Actor:** A01, A03. **Nhu cầu:** UN04, UN05. **Rule:** BR04, BR07, BR11, BR12, BR16. **UC dự kiến:** UC05, UC06.

- **Trigger:** Tạo/nhận/sửa/sắp/chia nhỏ/pause action.
- **Input/tiền đề:** Goal/focus, căn cứ/context và feedback trước nếu có.
- **Output:** Plan/action revision, lý do và điều kiện hoàn thành.

- **FR08-AC01:** Đề xuất action có goal/focus, lý do, việc làm, response/artifact kỳ vọng và điều kiện hoàn thành; làm rõ evidence là hành động hợp lệ.
- **FR08-AC02:** User tạo action thủ công và sửa/sắp lại/từ chối/chia nhỏ/pause action; không có AI vẫn lập kế hoạch được.
- **FR08-AC03:** Link học tập đề xuất truy về nguồn đã kiểm tra/publish; không có nguồn phù hợp thì nói rõ và cho làm thủ công, không bịa URL.
- **FR08-AC04:** Action có planned/in_progress/blocked/completed/skipped/paused; hoàn thành ghi result note hoặc evidence, mở lại giữ lịch sử result và không tự đổi kỹ năng.
- **FR08-AC05:** Đổi context/trở ngại/feedback có thể tạo đề xuất sửa có lý do và khác biệt; owner chấp nhận hoặc sửa trước khi thay việc hiện hành.
- **FR08-AC06:** Lỗi analysis giữ sửa tay và plan revision trước; dependency assessment cũ hiện rõ, không biến thành khuyến nghị mới ngầm.

### FR09 — Review kết quả, lịch sử và nhận định lại

**Disposition:** Giữ và sửa. Completion, evidence coverage, satisfaction và nhận định kỹ năng được tách riêng.

**Actor:** A01, A03. **Nhu cầu:** UN05. **Rule:** BR03, BR06, BR07, BR09, BR11, BR12, BR13. **UC dự kiến:** UC06.

- **Trigger:** Ghi result/review hoặc yêu cầu reassessment.
- **Input/tiền đề:** Hoạt động/result/reflection, context mới, evidence tùy chọn.
- **Output:** Review có attribution, lịch sử và so sánh có giới hạn.

- **FR09-AC01:** Review nhận result/reflection ngắn, trở ngại/not-started/paused và artifact tùy chọn, không bắt nộp project mới; lỗi giữ response đang nhập.
- **FR09-AC02:** Reassessment chọn rõ goal/criterion/evidence/mapping revision hiện tại và cho biết khác biệt input giải thích thay đổi support/level nào.
- **FR09-AC03:** Target/method tương đương so theo criterion; đổi catalog/criterion/method có cảnh báo không tương đương, không tính proficiency delta vô điều kiện.
- **FR09-AC04:** Completion, evidence coverage, usefulness và nhận định criterion hiển thị riêng; thời gian trôi và click nhắc không đổi năng lực.
- **FR09-AC05:** Quay lại review khôi phục draft/trạng thái đang làm; nguồn đã xóa chỉ còn marker được phép, không xuất lại excerpt.
- **FR09-AC06:** Owner truy từ plan revision tới result/context/review dẫn đến thay đổi, kể cả quyết định giữ nguyên plan.

### FR10 — Phản hồi về mức hữu ích của gợi ý

**Disposition:** Giữ và sửa. Giữ input nhẹ cho cá nhân hóa, không thêm training/recommender optimization.

**Actor:** A01. **Nhu cầu:** UN04, UN05. **Rule:** BR03, BR07, BR11. **UC dự kiến:** UC05, UC06.

- **Trigger:** Đánh giá usefulness của gợi ý hoặc action.
- **Input/tiền đề:** Giá trị feedback, lý do tùy chọn và nội dung/version liên quan.
- **Output:** Feedback riêng gắn đúng nguồn.

- **FR10-AC01:** Feedback useful/not-useful kèm lý do tùy chọn gắn suggestion/activity version; bỏ qua không chặn tác vụ cốt lõi.
- **FR10-AC02:** Owner sửa/xóa feedback; nguồn riêng bị xóa kéo theo xử lý nội dung feedback phụ thuộc phù hợp.
- **FR10-AC03:** Feedback khác xác nhận mapping/completion/assessment, không tự đổi level hay catalog.
- **FR10-AC04:** Lỗi lưu feedback giữ công việc gốc, retry không tạo bản trùng cùng submission; feedback có thể dùng cho đề xuất sửa plan có lý do và owner review.

### FR11 — Tự phản ánh và ghi nhận ý kiến bên ngoài

**Disposition:** Bổ sung có giới hạn. Đưa vào phạm vi theo cách nhập bởi owner; không mentor account, mời, share hay gửi tin.

**Actor:** A01. **Nhu cầu:** UN02, UN03, UN05. **Rule:** BR01, BR02, BR03, BR07. **UC dự kiến:** UC10, UC02, UC06.

- **Trigger:** Ghi/sửa/xóa reflection hoặc ý kiến đã nhận.
- **Input/tiền đề:** Nội dung, target, self/external và nguồn/ngày nếu biết.
- **Output:** Thông tin tự khai có attribution, tách artifact.

- **FR11-AC01:** Owner lưu reflection/opinion có target và nội dung, loại self/external rõ; source/ngày nếu có, phần thiếu không bịa.
- **FR11-AC02:** Ý kiến người ngoài do owner nhập có nhãn attribution do user báo, không phải tin đã xác minh từ chính người đó.
- **FR11-AC03:** Tự đánh giá/ý kiến không lẫn artifact độc lập, không âm thầm đè bằng chứng mâu thuẫn hoặc lập level cao hơn.
- **FR11-AC04:** Ghi/sửa opinion không tạo tài khoản, chia sẻ hay gửi tin bên ngoài; sửa/xóa giữ ownership và cập nhật dependency liên quan.

### FR12 — Tiêu chí phát triển cá nhân

**Disposition:** Bổ sung có giới hạn. Đưa vào phạm vi để cá nhân hóa; không sửa catalog, bịa framework equivalence hay level chuẩn.

**Actor:** A01. **Nhu cầu:** UN01, UN04. **Rule:** BR05, BR10, BR12, BR16. **UC dự kiến:** UC11, UC01, UC05.

- **Trigger:** Tạo/sửa/liên kết/archive/xóa tiêu chí riêng.
- **Input/tiền đề:** Tên, điều kiện quan sát SWE, goal và reference nếu có.
- **Output:** Criterion/version riêng có nhãn personal.

- **FR12-AC01:** Owner tạo criterion SWE riêng có tên, điều kiện quan sát và goal liên quan; identity/attribution tách shared IDs.
- **FR12-AC02:** Không có nguồn thì ghi user-defined, không gán tương đương framework đã kiểm chứng hay level có nguồn.
- **FR12-AC03:** Mapping/review có thể dùng criterion riêng với origin rõ; assessment chỉ theo điều kiện cá nhân đã nêu, không bịa level đã hiệu chỉnh.
- **FR12-AC04:** Sửa criterion giữ condition/version cũ, yêu cầu review mapping/nhận định/plan bị ảnh hưởng; không ghi đè tiêu chí chung.
- **FR12-AC05:** Archive/xóa ngăn chọn mới không phù hợp và xử lý công việc hiện hành phụ thuộc, lịch sử riêng theo lifecycle.

### FR13 — Nhắc review do người dùng kiểm soát

**Disposition:** Giữ và sửa. Đề xuất in-app + email; không weekly default hay ML chọn notification.

**Actor:** A01, A04. **Nhu cầu:** UN05. **Rule:** BR09, BR14, BR15. **UC dự kiến:** UC08a, UC06.

- **Trigger:** Bật/cấu hình/đến hạn/hoãn/pause/tắt nhắc review.
- **Input/tiền đề:** Goal/action, thời gian/timezone do owner chọn và lựa chọn nhận email.
- **Output:** Checkpoint trong app và email tùy chọn nối việc đang lưu.

- **FR13-AC01:** Checkpoint review của goal/action hiển thị trong app; email tắt tới khi owner bật rõ và xác nhận thời gian/timezone.
- **FR13-AC02:** Owner reschedule/snooze/pause/disable; các thay đổi cập nhật delivery chờ, không tích thành nợ task.
- **FR13-AC03:** Nhắc gắn goal/action và đường quay lại có kiểm tra quyền; email không chứa excerpt evidence hay chi tiết assessment.
- **FR13-AC04:** Trước dispatch kiểm tra preference, trạng thái owner/account và checkpoint; không gửi việc canceled/paused/deleted như nhắc active.
- **FR13-AC05:** Hiển thị pending/submitted/failed/unknown khi có; retry/dedup không tạo nhiều nhắc logic, delivery không rõ không bị gửi lại như checkpoint mới.
- **FR13-AC06:** Mở nhắc khôi phục việc đúng mà không completion hay đổi kỹ năng; tolerance thời gian, retries và capacity chốt ở RP06.

### FR14 — Import và đồng bộ minh chứng tự động

**Disposition:** Không chọn. Không chọn cho scope đề xuất; không hứa làm ở sprint sau. Chỉ mở lại bằng thay đổi scope rõ.

**Actor:** A01. **Nhu cầu:** UN02. **Rule:** BR03, BR06, BR12, BR15. **UC dự kiến:** UC08b.

- **Trigger:** Rà phạm vi import nguồn liên kết.
- **Input/tiền đề:** Nhu cầu tiện nhập và phụ thuộc quyền/đồng bộ/parser.
- **Output:** Quyết định không chọn cùng đường thay thế FR04.

- **FR14-SC01:** URL ở FR04 không tự fetch/sync.
- **FR14-SC02:** Scope không ngầm gồm quyền nguồn, background refresh, parser hoặc disconnect lifecycle.
- **FR14-SC03:** Thêm import phải revise scope và actor/UC/data/design/verification, không ghi là mặc định sprint sau.

### FR15 — Quản lý và công bố catalog tiêu chí

**Disposition:** Giữ và sửa. Giữ workflow vận hành, không bắt UI admin hay bộ tiêu chí cố định; không đọc hồ sơ user.

**Actor:** A02. **Nhu cầu:** UN01, UN03. **Rule:** BR04, BR05, BR10, BR13, BR15. **UC dự kiến:** UC07.

- **Trigger:** Operator soạn/review/publish/sửa/retire catalog.
- **Input/tiền đề:** ID, điều kiện, nguồn/rationale, version và review thực tế.
- **Output:** Bản publish hợp lệ hoặc lỗi sửa được.

- **FR15-AC01:** Criterion draft ghi identity, điều kiện quan sát, locator nguồn, phạm vi và cách nhóm gán level/target; giữ trạng thái review/reuse.
- **FR15-AC02:** Nội dung AI vẫn draft tới khi contributor có quyền ghi reviewer/ngày/vai trò thực tế; không gọi contributor review là chuyên gia ngoài.
- **FR15-AC03:** Publication từ chối ID trùng/sai, thiếu điều kiện/nguồn/rationale bắt buộc hoặc review, báo lỗi sửa được và không lộ bản hỏng cho user.
- **FR15-AC04:** Định nghĩa đổi tạo version khác; không âm thầm sửa goal/snapshot cũ, chọn bản mới chỉ rõ tác động so sánh/phụ thuộc.
- **FR15-AC05:** Retire ngăn chọn mới nhưng giữ tham chiếu lịch sử được phép; URL nguồn và publication state xem được.
- **FR15-AC06:** Quyền catalog không mở hồ sơ user; giao diện của workflow operator kiểm soát được chọn ở giai đoạn design.

### FR16 — Tiếp tục và quay lại sau gián đoạn

**Disposition:** Giữ và sửa. Không bắt vào hằng ngày, không hạ skill vì vắng và không giả định thấy việc làm bên ngoài.

**Actor:** A01. **Nhu cầu:** UN04, UN05. **Rule:** BR02, BR07, BR09, BR11, BR14, BR16. **UC dự kiến:** UC06.

- **Trigger:** Mở platform/review sau gián đoạn hoặc khi chưa có evidence mới.
- **Input/tiền đề:** Goal/action/review đã lưu và context mới tùy chọn.
- **Output:** Ngữ cảnh được khôi phục cùng đường continue/revise/pause.

- **FR16-AC01:** Với goal đang chọn, hiện focus, action chờ/bị chặn và review gần nhất; next step nối căn cứ đã lưu, có thể là câu hỏi làm rõ.
- **FR16-AC02:** Owner continue/trả lời ngắn/lưu draft/skip/blocked/revise/pause; nhận next step không tự là completion hoặc evidence kỹ năng.
- **FR16-AC03:** Task response mới giữ attribution tự khai/giải thích/artifact và chỉ trở thành evidence qua rule ownership/revision/review bình thường.
- **FR16-AC04:** Không có goal/evidence hoặc AI không khả dụng: hướng dẫn tạo/làm rõ goal hoặc mở việc thủ công/đã lưu/catalog starter với giới hạn, không bịa nhận định cá nhân.
- **FR16-AC05:** Sau gián đoạn khôi phục trạng thái, cho xác nhận/sửa context; evidence không đổi giữ nhận định/ngày cũ, nhắc lỡ không tạo nợ.
- **FR16-AC06:** Owner close goal đã xong/không còn phù hợp và giữ lịch sử được phép; dừng theo đuổi không tự bị gán giảm năng lực.

## 5. Truy vết và phần chưa đóng

[Ma trận hiện hành](../requirement-traceability.md) nối FR → UN/actor/BR → UC sơ bộ → AC → nhóm verification → artifact design cần hoàn thiện. [Functional verification plan](../../docs/research/functional-verification-plan.md) là kế hoạch kiểm tra, chưa là test đã chạy. UC chỉ là phân nhóm sơ bộ; mô tả luồng/diagram đầy đủ theo RP07–RP08.

RP05: tiêu chí/level/catalog và ví dụ hiệu chỉnh. RP06: điều kiện số về input, latency/cost, retry/delivery, retention/backup/provider và đo usability/chất lượng AI. Không nhập lại các số tùy ý cũ, cũng không xem các nghĩa vụ chất lượng đó đã hoàn tất. Giao diện access/operator, công nghệ provider/scheduling/lưu trữ thuộc design, không lẫn vào FR.

Các mảnh lịch sử còn ở baseline/appendix/NFR đang chờ đúng milestone, đã được ghi là không có quyền xác định scope mới. Khi scope RP04 được duyệt, mọi chức năng được chọn phải có requirement/design/diagram/verification coverage dù implementation có thể chưa hoàn tất.

## 6. Thứ tự pair review

Review trước **mục 1** và **bảng disposition**, đặc biệt nhiều goal, FR11, FR12, email và việc không chọn import. Sau đó đọc **FR05–FR09** để chốt chu trình AI–action–feedback, rồi **FR13/FR16** để chốt tiếp tục sử dụng. AC còn lại kiểm tra theo record; không cần quyết định stack hay chốt mọi NFR trong lượt này.
