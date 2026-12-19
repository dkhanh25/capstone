---
type: "Use Case Review"
title: "RP07 — Sơ đồ và đặc tả ca sử dụng"
description: "Mười hai nhóm UC, actor/boundary, luồng chính/thay thế/lỗi và truy vết đến AC."
tags: ["requirements", "RP07"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T08:33:30+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D25", "resource": "/docs/decisions/d25.md", "title": "RP06 approved baseline"}, {"id": "FR", "resource": "/docs/requirements/functional/index.md", "title": "Approved functional contracts"}, {"id": "NFR", "resource": "/docs/requirements/quality/index.md", "title": "Approved quality baseline"}, {"id": "SOURCE", "resource": "/docs/references/rp07-use-case-evidence.md", "title": "Inspected modeling sources"}]
---

# RP07 — Sơ đồ và đặc tả ca sử dụng

**Trạng thái:** RP06 được duyệt làm baseline theo D25. RP07 được duyệt theo [D27](../../docs/decisions/d27.md); RP08 được mở lại theo [D28](../../docs/decisions/d28.md), các [mô hình phân tích](rp08-diagram-review.md) chờ review từng hình; không thay 82 FR AC hoặc 42 NFR AC đã duyệt. Nếu implementation không đạt baseline, lưu kết quả, lý do và phạm vi thay đổi; người dùng đã cho phép cân nhắc giảm điều kiện sau này, không phải tự hạ ngay bây giờ.

## A. Các điểm cần review trước

Giữ **12 nhóm UC trong phạm vi**; UC08b/import tự động vẫn loại trừ. Mỗi nhóm có mục tiêu, actor, trigger, tiền/hậu điều kiện, luồng thành công, nhánh thay thế và exception. Một nhóm có thể chứa thao tác độc lập: mapping không bắt buộc chạy lại trước mọi assessment; export không bắt buộc đi kèm xóa account. Mã M/A/E giữ các variant truy vết được mà không bắt user làm một chuỗi dài.

Đã chuyển bốn sơ đồ sang ảnh PNG/SVG được main.tex sử dụng: **UCD00 tổng quan**, **UCD01 hồ sơ/đầu vào**, **UCD02 phát triển/review**, **UCD03 catalog/nhắc review**. Tất cả dùng chung một ranh giới sản phẩm, actor ở ngoài. A01 dùng hồ sơ mình; A02 chỉ quyền catalog; A03 là model hỗ trợ có điều kiện; A04 là email delivery đã opt-in. Scheduler nằm trong hệ thống; không thêm mentor hoặc connector.

Sơ đồ biểu diễn sự tham gia, không biểu diễn thứ tự màn hình hay luồng dữ liệu. Không vẽ include/extend hình thức: một bước được dẫn sang UC khác chưa tự là include, và một lựa chọn chưa tự là extend nếu chưa xác định hành vi mở rộng/extension point. Cơ sở mô hình tham khảo [UseCase của Eclipse UML2](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/UseCase.html) và [hướng dẫn Visual Paradigm](https://www.visual-paradigm.com/guide/uml-unified-modeling-language/what-is-use-case-diagram/); nguồn không xác nhận nghiệp vụ dự án. [Hồ sơ đọc nguồn](../../docs/references/rp07-use-case-evidence.md) ghi cả hạn chế truy cập OMG/IBM.

Điểm quan trọng nhất là các nhánh **không có evidence/ngoài catalog**, **insufficient/conflicting hợp lệ**, **AI lỗi**, **input đổi giữa run**, **quay lại không upload mới** và **xóa nội dung có kết quả suy ra** đều có kết thúc rõ. Chúng không bị ép đi qua happy path.

## B. Quy tắc đọc luồng

M là luồng chính của thao tác đã chọn; A là nhánh thay thế có điều kiện/rẽ tại bước cụ thể; E là lỗi và cách phục hồi/kết thúc. Mọi protected step kiểm tra owner/quyền hiện hành. Commit lỗi giữ trạng thái đã lưu và draft được phép, không báo success giả. AI retry theo deadline/cost baseline, không vòng lặp vô hạn. Input đổi/xóa không được promote output cũ thành current. Hậu điều kiện tối thiểu của mọi UC: không mở quyền trái phép, không làm hỏng dữ liệu không liên quan, không tăng/giảm skill từ tương tác đơn thuần. [Hợp đồng dùng chung G01–G06](../../docs/domain/use-case-contracts.md#cross-cutting-flow-rules).

## C. Đặc tả đầy đủ

### UC00 — Truy cập và khôi phục tài khoản

- **Mục tiêu/trigger:** Truy cập và khôi phục tài khoản khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Người dùng chưa có session hợp lệ hoặc chủ động yêu cầu truy cập/khôi phục. Không yêu cầu đã đăng nhập cho chính luồng này.
- **Hậu điều kiện:** Thành công: thiết lập session đúng tài khoản; chưa thành công: không mở dữ liệu riêng tư. Sign-out thu hồi quyền session theo cơ chế sẽ thiết kế.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR01; NFR01/03/05/08.

**Luồng chính**

- **UC00-M01:** Người dùng chọn đăng ký hoặc đăng nhập; hệ thống nêu các thông tin cần cung cấp, không yêu cầu evidence kỹ thuật. [FR01-AC01]
- **UC00-M02:** Người dùng cung cấp thông tin theo cơ chế access đã hỗ trợ; hệ thống kiểm tra dữ liệu và quyền truy cập. [FR01-AC01]
- **UC00-M03:** Hệ thống thiết lập session gắn đúng owner, mở workspace của owner và chỉ các quyền được cấp. [FR01-AC02]
- **UC00-M04:** Người dùng có thể sign-out; hệ thống kết thúc session, lần truy cập protected tiếp theo cần xác thực lại. [FR01-AC01]

**Luồng thay thế**

- **UC00-A01:** M01: Chưa có tài khoản thì đi nhánh đăng ký theo cơ chế được chọn; hoàn tất xác minh nếu cơ chế yêu cầu rồi trở lại M03. Không tự chốt email/password hoặc SSO. [FR01-AC01]
- **UC00-A02:** M01: Chọn khôi phục quyền truy cập; nhận chỉ dẫn theo cơ chế recovery, chứng minh quyền kiểm soát, rồi đăng nhập lại qua M02. Yêu cầu recovery đơn thuần không mở hồ sơ. [FR01-AC01]

**Ngoại lệ**

- **UC00-E01:** M02: Sai thông tin, challenge/link hết hạn hoặc không đủ quyền: báo kết quả phục hồi được mà không mở dữ liệu hay tiết lộ nội dung owner khác; cho sửa/retry M02. [FR01-AC02]
- **UC00-E02:** M03: Tạo/session thất bại: không báo thành công và không làm hỏng dữ liệu khác; trở lại trạng thái chưa đăng nhập, có thể thử lại. [FR01-AC05]

### UC01 — Xác định mục tiêu và chọn tiêu chí

- **Mục tiêu/trigger:** Xác định mục tiêu và chọn tiêu chí khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Session owner hợp lệ. Có thể bắt đầu khi chưa có goal/evidence; không yêu cầu availability/deadline đã biết.
- **Hậu điều kiện:** Goal/context revision và tập criterion version được chọn đã lưu, hoặc draft còn chỉnh được; không tự tạo assessment.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR02/03/12; NFR01/02/04/05.

**Luồng chính**

- **UC01-M01:** Owner chọn tạo goal mới hoặc đúng goal đang chỉnh; các goal độc lập, không tự trộn context/output. [FR02-AC02]
- **UC01-M02:** Owner nêu intended SWE outcome và context; xem criterion công bố với ID/version, observable condition, nguồn, adaptation và ý nghĩa task-depth địa phương. [FR02-AC01 FR03-AC01 FR03-AC02]
- **UC01-M03:** Owner chọn criterion làm target và phân biệt mục khám phá tùy chọn; hệ thống hiển thị phần bao phủ/thiếu nguồn, không gán fail cho công nghệ chưa chọn. [FR03-AC04]
- **UC01-M04:** Owner xác nhận lưu; hệ thống lưu goal/context/selection với owner và version, trả trạng thái đã lưu cùng dữ liệu đã chọn. [FR02-AC01]

**Luồng thay thế**

- **UC01-A01:** M04: Khi sửa goal đã có, hiển thị field thay đổi và hệ quả phụ thuộc; owner xác nhận tạo revision mới, không ghi đè lịch sử. Kết thúc với revision mới. [FR02-AC03]
- **UC01-A02:** M02–M03: Goal chưa rõ/ngoài catalog vẫn lưu với cảnh báo coverage, cho làm thủ công; không bịa criterion tương đương. Kết thúc với goal có giới hạn. [FR02-AC05]
- **UC01-A03:** M03: Owner cần tiêu chí riêng thì thực hiện UC11 rồi quay lại M03; item vẫn mang nhãn personal/user-defined, không biến thành catalog chung. [FR03-AC05]

**Ngoại lệ**

- **UC01-E01:** M02/M04: Outcome rỗng hoặc lưu lỗi: chỉ field cần sửa, giữ draft, không thay current revision; quay lại M02. [FR02-AC01]
- **UC01-E02:** M03/M04: Criterion bị retire/mất quyền trước khi lưu lựa chọn mới: không nhận lựa chọn sai; giữ goal/draft và yêu cầu chọn bản publish còn khả dụng. Historical selection cũ vẫn định danh được. [FR03-AC03]

### UC02 — Quản lý minh chứng được cung cấp

- **Mục tiêu/trigger:** Quản lý minh chứng được cung cấp khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Owner có session; evidence có thể tồn tại độc lập trước khi chọn vào một goal. Không cần connector hoặc quyền remote.
- **Hậu điều kiện:** Evidence revision với attribution được lưu/mở đúng nội dung; selection cho phân tích rõ; xóa được chuyển sang UC09.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR04/11; NFR01/02/04/05/07.

**Luồng chính**

- **UC02-M01:** Owner chọn thêm evidence và loại phù hợp: project, coursework, practice, note hoặc task response. [FR04-AC01]
- **UC02-M02:** Owner nhập title, text/excerpt không rỗng và thông tin source/contribution/date nếu có; thiếu thông tin giữ unknown. URL chỉ được ghi là reference, không fetch/execute. [FR04-AC01 FR04-AC06]
- **UC02-M03:** Hệ thống kiểm tra rồi lưu revision thuộc owner; mở lại tái hiện đúng nội dung đã cung cấp và attribution. [FR04-AC03]
- **UC02-M04:** Owner chọn rõ evidence revision sẽ dùng cho goal/analysis và xem danh sách trước khi chuyển UC03; evidence khác không tự được đưa vào. [FR04-AC04]

**Luồng thay thế**

- **UC02-A01:** M03: Sửa evidence tạo revision mới, giữ attribution và lịch sử được phép; đánh dấu kết quả phụ thuộc cần xem lại rồi trở lại M04. [FR04-AC03]
- **UC02-A02:** M02: Reflection/ý kiến ngoài cần phân loại thì thực hiện UC10; chỉ trở thành input đánh giá qua các quy tắc evidence/mapping, không tự là artifact độc lập. Trở lại M04. [FR11-AC03]
- **UC02-A03:** M03: Chọn xóa evidence thì thực hiện UC09-A02; kết thúc với nội dung không còn chọn được. [FR04-AC05]

**Ngoại lệ**

- **UC02-E01:** M02–M03: Rỗng, quá giới hạn cấu hình hoặc link sai định dạng: báo field và limit trước submit, giữ text chỉnh được, không truncate; quay lại M02. [FR04-AC02]
- **UC02-E02:** M04: Revision đã đổi/xóa hoặc không thuộc owner: không gửi selection cũ; yêu cầu chọn lại phần còn được phép, không tiết lộ nội dung đã xóa. [FR04-AC04]

### UC03 — Rà soát đối sánh và nhận định minh chứng

- **Mục tiêu/trigger:** Rà soát đối sánh và nhận định minh chứng khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01; A03 hỗ trợ khi gọi model.
- **Tiền điều kiện:** Owner chọn một goal/context, criterion versions và tập evidence revisions được phép; tập này có thể rỗng để làm rõ giới hạn. Gọi model chỉ khi cấu hình/data boundary/admission hợp lệ; mapping và assessment là hai thao tác tường minh trong nhóm này.
- **Hậu điều kiện:** Proposal và quyết định owner có attribution riêng; assessment hợp lệ được lưu snapshot với support/currentness. Lỗi xử lý không được giả làm insufficient.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR05/06; NFR01/02/03/04/06/09.

**Luồng chính**

- **UC03-M01:** Owner kiểm tra goal/criteria/evidence selection và chủ động yêu cầu đối sánh; hệ thống ghim version, kiểm tra quyền/giới hạn và báo trạng thái xử lý. [FR04-AC04]
- **UC03-M02:** Hệ thống gửi chỉ input đã chọn cho A03 trong ranh giới công bố, nhận đề xuất rồi kiểm tra ID, exact segment và cấu trúc. [FR05-AC02]
- **UC03-M03:** Hệ thống trình bày proposal theo criterion/version, evidence passage/revision, lý do và method origin; không liên quan có thể không có association với giải thích rõ. [FR05-AC01]
- **UC03-M04:** Owner confirm, sửa criterion/passage hợp lệ hoặc reject association; hệ thống lưu quyết định riêng với proposal gốc. [FR05-AC03]
- **UC03-M05:** Owner chủ động yêu cầu nhận định theo selection hiện hành; hệ thống nêu mapping nào đã review/provisional, loại rejected và đối chiếu required conditions. Hiển thị support, căn cứ, điều chưa biết và task depth tách biệt, không tự cấp level thiếu quy tắc. [FR05-AC04 FR06-AC01 FR06-AC02]
- **UC03-M06:** Hệ thống kiểm tra lại dependency/quyền rồi lưu snapshot gồm goal/criteria/evidence/mapping revisions, method/model và thời điểm; chỉ input hợp lệ mới thành current. [FR06-AC04]

**Luồng thay thế**

- **UC03-A01:** M04–M05: Owner chưa review hết vẫn có thể xem nhận định có nhãn provisional và mapping origin rõ; không biến proposal thành owner-confirmed. Kết thúc với kết quả có giới hạn. [FR05-AC04]
- **UC03-A02:** M01/M03–M05: Không có evidence liên quan, reject tất cả hoặc dữ liệu thiếu/mâu thuẫn (có thể bỏ qua gọi model nếu chỉ cần báo thiếu input): trả support thích hợp và unresolved question; không kết luận zero ability, không coi unselected evidence là absent. Kết thúc hợp lệ có giới hạn. [FR06-AC03 FR05-AC04]
- **UC03-A03:** M05–M06: Owner phản biện conclusion; lưu dispute không coi đồng ý/phản biện là xác minh kỹ năng, chuyển lại M04 hoặc UC02 để bổ sung. [FR06-AC06]

**Ngoại lệ**

- **UC03-E01:** M01–M02: Provider lỗi/timeout/admission bị từ chối hoặc owner hủy: báo failed/timed-out/cancelled/rejected đúng; giữ input và kết quả trước, cho controlled retry M01 trong envelope mới hợp lệ. Không giả insufficient. [FR05-AC05]
- **UC03-E02:** M02: Unknown/inaccessible ID, passage không có trong revision hoặc malformed output: không đưa item sai vào mapping/assessment thành công; nêu phần sai và cho retry M01. [FR05-AC02]
- **UC03-E03:** M01–M06: Input bị sửa/xóa hoặc method/context phụ thuộc đổi trong lúc chạy: không promote output muộn thành current, redaction khi cần; owner chọn lại input hoặc dùng lịch sử được phép. [FR05-AC05 FR06-AC05]

### UC04 — Giải thích khoảng trống và chọn ưu tiên

- **Mục tiêu/trigger:** Giải thích khoảng trống và chọn ưu tiên khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Owner mở đúng goal; có thể có assessment current, stale hoặc chưa có. Không bắt buộc gọi AI mới để xem kết quả đã lưu.
- **Hậu điều kiện:** Priority cá nhân và lý do lựa chọn được lưu; catalog không đổi; không tự sinh kết luận kỹ năng vượt phạm vi.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR03/07; NFR01/02/04/05/09.

**Luồng chính**

- **UC04-M01:** Owner mở gap/focus của goal; hệ thống kiểm tra snapshot và currentness. [FR07-AC02]
- **UC04-M02:** Hệ thống nêu từng expected condition, observed support và loại vấn đề: thiếu/partial evidence, conflict hay điều kiện chưa đáp ứng quan sát được. [FR07-AC01]
- **UC04-M03:** Owner xem lý do gợi ý, chọn hoặc đổi thứ tự priority; selection này ảnh hưởng plan cá nhân, không viết lại shared criterion. [FR07-AC03]
- **UC04-M04:** Hệ thống lưu focus/priority có basis và cho chuyển UC05 theo lựa chọn owner. [FR07-AC03]

**Luồng thay thế**

- **UC04-A01:** M02: Các target đều có support: chỉ mô tả kết quả trong scope, cho khám phá/review; không universal readiness. Trở lại M03 hoặc kết thúc không thêm priority. [FR07-AC04]
- **UC04-A02:** M01–M02: Source/criterion không còn khả dụng: chỉ rõ item bị ảnh hưởng và giới hạn; có thể chuyển plan thủ công UC05, không bịa score. [FR07-AC05]

**Ngoại lệ**

- **UC04-E01:** M03–M04: Lưu priority lỗi: giữ lựa chọn chỉnh được và current focus cũ, retry M04; không đổi catalog. [FR07-AC03]
- **UC04-E02:** M01: Snapshot thiếu/stale: nêu giới hạn, chọn reassessment UC03 hoặc plan thủ công UC05; không trình recommendation như được đánh giá current. Kết thúc nhánh. [FR07-AC02]

### UC05 — Lập hành động và phản hồi tính hữu ích

- **Mục tiêu/trigger:** Lập hành động và phản hồi tính hữu ích khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01; A03 khi đề xuất AI.
- **Tiền điều kiện:** Owner có goal/focus hoặc mục tiêu thủ công có giới hạn; AI là lựa chọn, không điều kiện để lập plan.
- **Hậu điều kiện:** Plan/action version chỉ thay current khi owner lưu/chấp nhận; feedback riêng, không tự đổi skill hoặc catalog.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR08/10/12; NFR01/02/03/04/05/06/09.

**Luồng chính**

- **UC05-M01:** Owner chọn goal, priority hoặc personal criterion cùng context/obstacle đã cung cấp; chọn tạo thủ công hay xin gợi ý. [FR08-AC02]
- **UC05-M02:** Với nhánh gợi ý, hệ thống kiểm tra basis/currentness, lấy proposal trong ranh giới inference; source link phải trace được, không có nguồn phù hợp thì nói rõ. [FR08-AC03]
- **UC05-M03:** Hệ thống hiển thị goal/focus, lý do, task, expected output và completion condition; xin làm rõ là action hợp lệ khi thiếu dữ liệu. [FR08-AC01]
- **UC05-M04:** Owner chỉnh hoặc chấp nhận nội dung rồi lưu; hệ thống giữ version cũ và owner edits, liên kết basis/review dẫn tới plan mới. [FR08-AC05]

**Luồng thay thế**

- **UC05-A01:** M01/M04: Owner tạo tay, sửa, reorder, reject, split hoặc pause action; trạng thái/phiên bản được lưu theo ý định, không cần response AI. Kết thúc có plan hoặc giữ plan cũ. [FR08-AC02]
- **UC05-A02:** Sau M04: Owner start/block/skip/pause/complete/reopen action; trạng thái thuộc planned/in_progress/blocked/completed/skipped/paused. Complete cần result note hoặc evidence reference; reopen giữ result history, không tự nâng skill. Kết thúc trạng thái đã chọn. [FR08-AC04]
- **UC05-A03:** M01–M04: Context/obstacle/feedback thay đổi: trình phần sẽ đổi và lý do; owner giữ nguyên hoặc chấp nhận/sửa revision trước khi thay current. [FR08-AC05]
- **UC05-A04:** Sau M03/M04: Owner gửi useful/not-useful và reason tùy chọn cho đúng suggestion/activity version; có thể bỏ qua, sửa hoặc gỡ. Feedback không là mapping confirmation/completion/skill label; thay đổi cần plan proposal mới do owner quyết. [FR10-AC01 FR10-AC02 FR10-AC03]

**Ngoại lệ**

- **UC05-E01:** M01/M04: Input lưu không hợp lệ hoặc commit lỗi: giữ edit và plan trước, cho sửa/retry M04. [FR08-AC06]
- **UC05-E02:** M02: AI lỗi hoặc basis stale: không ghi đè owner edit/plan và không tạo recommendation current giả; báo giới hạn, chuyển nhánh thủ công A01 hoặc retry kiểm soát. [FR08-AC06]
- **UC05-E03:** A04: Feedback submit lỗi: giữ underlying work và draft feedback, retry không lặp cùng submission; feedback có thể hỗ trợ revision proposal sau khi lưu thành công. [FR10-AC04]

### UC06 — Review kết quả và tiếp tục sau gián đoạn

- **Mục tiêu/trigger:** Review kết quả và tiếp tục sau gián đoạn khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01; A03 chỉ khi owner chọn AI/reassessment.
- **Tiền điều kiện:** Owner quay lại goal đã lưu hoặc bắt đầu khi chưa có goal/evidence. Không yêu cầu upload mới, không điều kiện đã dùng trong tuần trước.
- **Hậu điều kiện:** Review/draft/context/plan/lifecycle được lưu đúng lựa chọn; nhận định chỉ đổi qua reassessment hợp lệ, không từ tương tác/vắng mặt.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR02/06/08/09/10/11/13/16; NFR01/02/03/04/05/07/09.

**Luồng chính**

- **UC06-M01:** Owner chọn goal đang theo đuổi hoặc authorized return path; hệ thống xác định đúng owner/goal. [FR16-AC01]
- **UC06-M02:** Hệ thống khôi phục selected criterion versions, focus, pending/blocked action, review/draft gần nhất và next step có basis; giữ ngày/căn cứ cũ nếu evidence không đổi, nguồn xóa chỉ có marker. [FR02-AC07 FR09-AC05 FR16-AC01 FR16-AC05]
- **UC06-M03:** Owner chọn tiếp tục, trả lời ngắn, lưu draft, skip, blocked hoặc pause và ghi result/reflection/obstacle; artifact là tùy chọn, chưa làm vẫn được review. [FR09-AC01 FR16-AC02]
- **UC06-M04:** Hệ thống lưu riêng completion, evidence coverage, usefulness và criterion interpretation; không dùng reminder click, thời gian hoặc acceptance next step làm skill evidence. [FR09-AC04]
- **UC06-M05:** Owner giữ plan hoặc xem proposal đổi theo result/context/review, rồi xác nhận/sửa; hệ thống lưu lý do thay đổi hoặc giữ nguyên và liên kết review. [FR09-AC06]

**Luồng thay thế**

- **UC06-A01:** M03: Có task response mới thì lưu với self-report/explanation/artifact attribution; chuyển UC02/UC03 nếu owner muốn dùng làm evidence, không bypass revision/review. Trở lại M05. [FR16-AC03]
- **UC06-A02:** M02–M05: Sau gián đoạn owner xác nhận/sửa availability/context; hệ thống giữ/sửa action theo lựa chọn, không đổi support không liên quan hoặc tạo nợ reminder. Trở lại M05. [FR02-AC06 FR16-AC05]
- **UC06-A03:** M03/M05: Owner pause/resume/close goal, giữ lịch sử; paused/closed không là active reminder target. Đóng goal không đồng nghĩa mất năng lực; reopen phục hồi working state có kiểm tra currentness. Kết thúc lifecycle đã chọn. [FR02-AC04 FR16-AC06]
- **UC06-A04:** M05: Owner chọn reassessment, xác nhận current goal/criterion/evidence/mapping revisions rồi thực hiện UC03; khi về hiển thị input differences giải thích support change, không đổi goal ngầm. [FR09-AC02]
- **UC06-A05:** Sau A04 hoặc M02: So sánh trước/sau ở criterion có target/method tương đương; nếu catalog/method/context đổi thì nêu non-equivalence và reinterpretation, không proficiency delta vô điều kiện. Kết thúc với comparison có giới hạn. [FR09-AC03 FR06-AC05]
- **UC06-A06:** M01/M02: Chưa có goal/evidence hoặc AI không khả dụng: hướng UC01/làm rõ hoặc mở starter/manual action từ nguồn catalog được phép, không fabricate assessment cá nhân. Kết thúc/tiếp tục thủ công. [FR16-AC04]

**Ngoại lệ**

- **UC06-E01:** M03/M05: Lưu review/draft/plan lỗi: giữ câu trả lời chỉnh được và trạng thái đã commit trước đó; retry bước lưu, không bắt upload lại. [FR09-AC01]
- **UC06-E02:** M02–M05: Nguồn đã xóa hoặc currentness đổi: chỉ marker/nội dung còn được phép, yêu cầu chọn input hiện hành khi reassess; không khôi phục excerpt để làm comparison. [FR09-AC05]

### UC07 — Rà soát và công bố catalog

- **Mục tiêu/trigger:** Rà soát và công bố catalog khi actor yêu cầu thao tác tương ứng.
- **Actor:** A02.
- **Tiền điều kiện:** Operator có quyền catalog. Người review nội dung có identity/role thực tế; quyền catalog không cho xem dữ liệu riêng của người học.
- **Hậu điều kiện:** Draft/published/retired version và review record rõ; lịch sử owner không bị viết lại theo catalog mới.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR15; NFR01/02/04/08/09.

**Luồng chính**

- **UC07-M01:** Operator chọn tạo criterion draft hoặc mở draft/version đang xử lý. [FR15-AC01]
- **UC07-M02:** Operator nhập ID, observable/required conditions, source locator, scope, adaptation rationale, rubric anchors, examples và reuse/review status. [FR15-AC01]
- **UC07-M03:** Contributor có quyền ghi review identity/date/role và kết quả rà soát thực tế; AI-authored content vẫn draft trước bước này, không tự gọi review nội bộ là expert validation. [FR15-AC02]
- **UC07-M04:** Operator yêu cầu publish; hệ thống kiểm tra identity, điều kiện, source/rationale và review record trước khi công bố version nhất quán. [FR15-AC03]
- **UC07-M05:** Hệ thống cho learner tra cứu bản publish và source/status, giữ bản đã dùng trong lịch sử theo quyền; không tự migrate goal. [FR15-AC04]

**Luồng thay thế**

- **UC07-A01:** M01/M04: Sửa định nghĩa tạo version khác biệt; operator công bố theo M02–M04, existing goal/snapshot giữ bản đã ghim. Owner chọn migration trong UC01 với dependency/comparison effects rõ. [FR15-AC04]
- **UC07-A02:** M01/M05: Operator retire version; chặn selection mới nhưng giữ reference lịch sử được phép và source/status inspectable. Kết thúc retired. [FR15-AC05]

**Ngoại lệ**

- **UC07-E01:** M01–M05: Không có quyền hoặc cố dùng catalog role mở hồ sơ owner: từ chối, không lộ dữ liệu, kết thúc; không ngầm tạo admin browsing. [FR15-AC06]
- **UC07-E02:** M04: Trùng/invalid ID, thiếu condition/source/rationale/review: không publish một phần hỏng, trả lỗi cụ thể, giữ draft để sửa M02. [FR15-AC03]

### UC08a — Điều khiển và gửi nhắc review

- **Mục tiêu/trigger:** Điều khiển và gửi nhắc review khi actor yêu cầu thao tác tương ứng hoặc đến hạn checkpoint hiện hành.
- **Actor:** A01; A04 hỗ trợ email đã opt-in.
- **Tiền điều kiện:** Có goal/action còn được phép; trigger cấu hình do owner hoặc đến due time theo lịch hiện hành. Scheduler nằm trong hệ thống, không phải actor người dùng mới.
- **Hậu điều kiện:** Preference/checkpoint/delivery state được cập nhật; owner quay lại đúng việc, không tự complete hay đổi skill.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR13; NFR01/03/04/05/06/07.

**Luồng chính**

- **UC08a-M01:** Owner đặt checkpoint trong app cho goal/action; email mặc định off, owner chỉ bật khi xác nhận thời gian/timezone và kênh đã hỗ trợ. [FR13-AC01]
- **UC08a-M02:** Hệ thống lưu preference/checkpoint và hiển thị trạng thái, thời gian đã hiểu để owner kiểm tra. [FR13-AC01]
- **UC08a-M03:** Khi đến hạn, hệ thống kiểm tra lại preference, owner/account, goal/action và checkpoint hiện hành; in-app đúng ở lần đọc kế tiếp, chỉ email đủ điều kiện mới handoff. [FR13-AC04]
- **UC08a-M04:** A04 nhận phần delivery cần thiết và authorized return path, không evidence excerpt hoặc assessment body; thời gian handoff theo NFR03, không hứa inbox. [FR13-AC03]
- **UC08a-M05:** Hệ thống ghi pending/submitted/failed/unknown khi áp dụng, tránh lặp cùng logical reminder và cho owner xem trạng thái. [FR13-AC05]

**Luồng thay thế**

- **UC08a-A01:** M01–M03: Owner reschedule/snooze/pause/disable; cập nhật pending work theo preference mới, chặn dispatch cũ nếu chưa handoff, không backlog nợ task. Kết thúc với lịch mới/tắt. [FR13-AC02]
- **UC08a-A02:** M04–M05: Owner mở reminder: kiểm tra access rồi chuyển UC06 đúng goal/action, không complete hoặc đổi skill. Nếu signed-out, dùng UC00 rồi kiểm tra lại return target. [FR13-AC06]

**Ngoại lệ**

- **UC08a-E01:** M03: Goal/action paused/deleted/closed, owner mất quyền hoặc email đã off: suppress work cũ và chỉ giữ status/metadata được phép; kết thúc không gửi. [FR13-AC04]
- **UC08a-E02:** M04–M05: Provider từ chối/timeout/không rõ đã nhận: lưu failed/unknown, retry/dedup có kiểm soát không tự resend thành checkpoint mới; không xóa plan và không hứa thu hồi email đã handoff. [FR13-AC05]

### UC09 — Xuất hoặc xóa dữ liệu riêng tư

- **Mục tiêu/trigger:** Xuất hoặc xóa dữ liệu riêng tư khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Owner được xác thực và chỉ thao tác tài nguyên của mình; bước xác nhận phá hủy tách khỏi mở màn hình. Không có private export cho operator.
- **Hậu điều kiện:** Export thuộc owner có trạng thái/expiry rõ; hoặc xóa đã dừng exposure/work và cleanup theo lifecycle, lịch sử không hồi sinh nội dung.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR01/04; NFR01/02/03/04/06/07.

**Luồng chính**

- **UC09-M01:** Owner chọn export và phạm vi hồ sơ mình; hệ thống kiểm tra quyền, nêu dữ liệu được giữ và giới hạn provider/redaction nếu có. [FR01-AC03]
- **UC09-M02:** Hệ thống ghim snapshot được phép, tạo export gồm goal/context, evidence, quyết định, plan/result/review và feedback với source/version labels. [FR01-AC03]
- **UC09-M03:** Hệ thống báo complete và cung cấp download được bảo vệ/expiry theo NFR07; chỉ owner có quyền tải trong hạn. [FR01-AC03]

**Luồng thay thế**

- **UC09-A01:** M01: Owner chọn xóa account, xem ảnh hưởng và xác nhận rõ; hệ thống ack trạng thái xử lý, vô hiệu private access, phân tích mới và nhắc tương lai, purge/redact theo NFR07. Hủy trước xác nhận không thay dữ liệu. Kết thúc processing/deleted, không quay lại export của account đã xóa. [FR01-AC04]
- **UC09-A02:** M01 hoặc từ UC02: Owner chọn/xác nhận xóa evidence; ngăn active read/selection/reuse và output phụ thuộc, gồm narrative nhiều nguồn; chỉ giữ marker lịch sử không chứa nội dung. Kết thúc với evidence bị gỡ. [FR04-AC05]

**Ngoại lệ**

- **UC09-E01:** M01–M03/A01–A02: Validation/lifecycle failure: báo failed/processing cụ thể, giữ phần dữ liệu không liên quan và cho retry thao tác hợp lệ; không rollback access-stop đã ack thành nội dung xuất hiện lại. [FR01-AC05]
- **UC09-E02:** M02–M03: Snapshot thay đổi/xóa trong lúc export hoặc artifact hết hạn: hủy/redact phần không còn phép, không phát file cũ bị xóa; owner có thể yêu cầu export mới nếu còn quyền. [FR01-AC03]

### UC10 — Ghi reflection và ý kiến được thuật lại

- **Mục tiêu/trigger:** Ghi reflection và ý kiến được thuật lại khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Owner chọn goal/criterion/action hoặc review làm target; người được nhắc tới không cần và không được tự tạo tài khoản/share permission.
- **Hậu điều kiện:** Statement thuộc owner có origin/reported attribution rõ; ảnh hưởng tới diễn giải chỉ qua dependency và review bình thường.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR11; NFR01/02/04/07/09.

**Luồng chính**

- **UC10-M01:** Owner chọn target liên quan và loại self-reflection hoặc external opinion. [FR11-AC01]
- **UC10-M02:** Owner nhập statement, source/date nếu biết; hệ thống giữ phần thiếu là unknown. [FR11-AC01]
- **UC10-M03:** Hệ thống hiển thị external opinion là attribution do user thuật lại, không phải lời đã xác minh nhận trực tiếp từ người ngoài. [FR11-AC02]
- **UC10-M04:** Owner lưu; hệ thống giữ riêng opinion/self-report với observed artifact, không tự ghi đè conflict hoặc tăng level. [FR11-AC03]

**Luồng thay thế**

- **UC10-A01:** M04: Owner sửa/xóa statement, hệ thống giữ ownership, tạo revision/redact theo lifecycle và cập nhật dependency. Không gửi message/invite hoặc cấp quyền ngoài. Kết thúc thay đổi đã lưu. [FR11-AC04]

**Ngoại lệ**

- **UC10-E01:** M02/M04: Target sai quyền, statement rỗng hoặc commit lỗi: chỉ báo lỗi phù hợp, giữ draft được phép và trạng thái cũ; quay lại M02, không biến opinion thành xác minh. [FR11-AC01]

### UC11 — Định nghĩa tiêu chí cá nhân

- **Mục tiêu/trigger:** Định nghĩa tiêu chí cá nhân khi actor yêu cầu thao tác tương ứng.
- **Actor:** A01.
- **Tiền điều kiện:** Owner có hoặc đang tạo goal SWE; không yêu cầu criterion cá nhân có level chuẩn hoặc nguồn public.
- **Hậu điều kiện:** Personal identity/version và điều kiện rõ được lưu/chọn; không đổi shared catalog, không phát sinh equivalence được công nhận.
- **Bảo đảm tối thiểu:** G01–G03/G05–G06, thêm G04 nếu có inference; thất bại không đồng nghĩa không đủ năng lực.
- **Truy vết:** FR12; NFR01/02/04/07/09.

**Luồng chính**

- **UC11-M01:** Owner chọn goal và yêu cầu thêm personal criterion. [FR12-AC01]
- **UC11-M02:** Owner nêu name và observable condition; hệ thống cấp identity riêng theo owner/version, không dùng shared ID. [FR12-AC01]
- **UC11-M03:** Hệ thống hiển thị nguồn được khai hoặc nhãn user-defined nếu không có; không tự cấp calibrated level hoặc tương đương criterion chung. [FR12-AC02]
- **UC11-M04:** Owner lưu và chọn vào goal; association/review dùng đúng điều kiện đã khai cùng origin visible, không bịa mức. [FR12-AC03]

**Luồng thay thế**

- **UC11-A01:** M04: Sửa condition tạo version mới, giữ version cũ và làm cũ mapping/assessment/plan thực sự phụ thuộc; shared criterion không đổi. Kết thúc revision mới. [FR12-AC04]
- **UC11-A02:** M04: Archive/delete item chặn selection mới không phù hợp, xử lý current dependencies và historical/private content theo lifecycle; xóa không để body cũ lộ lại qua review. Kết thúc trạng thái đã chọn. [FR12-AC05]

**Ngoại lệ**

- **UC11-E01:** M02/M04: Condition không quan sát được, target sai quyền hoặc lưu lỗi: yêu cầu làm rõ/sửa, giữ draft; không tự đánh giá criterion mơ hồ. Trở lại M02. [FR12-AC01]

## D. Các điểm chưa được gọi là hoàn tất

RP07 chưa chọn cơ chế xác thực, format API, schema lưu trữ, queue, provider hoặc wireframe. Activity/sequence/state/domain diagrams là RP08; bốn use-case diagram không thay thế chúng. Các bước giao dịch/đồng thời trong mô tả là hành vi cần đáp ứng, chưa phải một kiến trúc đã chọn. Các đường ngoại lệ cần test cases ở RP14; hiện chưa chạy application/model hoặc validate layout PDF.

Review ưu tiên UC03, UC05, UC06 vì chứa vòng giá trị chính; sau đó UC09 về lifecycle và UC07/UC08a về quyền/catalog/delivery. Các UC còn lại hoàn thiện đầu vào và lifecycle tương ứng. Sau khi chốt, chuyển RP08 để thể hiện rõ nhánh/guard bằng activity, tương tác bằng sequence và state/domain liên quan. Cần upload bốn PNG theo images/use-cases/ lên Prism; người dùng kiểm tra layout khi compile trên Prism.
