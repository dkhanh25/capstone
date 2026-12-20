---
type: "Diagram Review"
title: "RP08 — Review bản compile: activity, sequence, state và domain"
description: "Complete LaTeX output and platform-compiled RP08 review under D30."
tags: ["RP08", "analysis-models"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-13T10:37:05+00:00"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "proposed"
sources: [{"id": "D28", "resource": "/docs/decisions/d28.md", "title": "User resumes full RP08 analysis and per-diagram review"}, {"id": "RP07", "resource": "/report/research/rp07-use-cases.md", "title": "Approved use-case flows"}, {"id": "MODEL", "resource": "/report/diagrams/rp08/manifest.json", "title": "Editable analysis model"}]
---

# RP08 — Review bản compile: activity, sequence, state và domain

**Cập nhật D31:** [Bộ sequence thành phần](../images/component-sequences/index.md) đã sẵn sàng để pair review ở Chương 3. Phần bên dưới lưu các sơ đồ và truy vết ở mức phân tích.

**Trạng thái: đã chuẩn bị đủ 35 mô hình cho bản LaTeX hoàn chỉnh; chờ review sau khi compile theo D30.** RP00–RP07 vẫn là baseline đã duyệt; D28 mở lại RP08. Sau khi người dùng xem AD, nhóm chuyển sang [RP09](rp09-architecture.md). SD01–SD11 được giữ làm tài liệu phân tích và chờ thiết kế lại theo [D31](../../docs/decisions/d31.md). [D29](../../docs/decisions/d29.md) tách bốn lựa chọn mới Q1–Q4 để không gộp approval ngầm vào diagram.

## Cách review riêng cho RP08

Theo [D30](../../docs/decisions/d30.md), đầu ra đầy đủ đã đưa vào main.tex để bạn compile trên platform, rồi review **toàn bộ format, cấu trúc, cách trình bày, độ rõ và tính khả thi**. Không cần vòng duyệt từng hình hoặc Q1–Q4 trước khi đưa vào báo cáo. Các RP sau giữ cách pair review thông thường. D29 là lựa chọn được assistant dùng cho bản báo cáo theo phạm vi được giao; chưa có kết quả human review/PDF hoặc runtime validation.

1. Zip thư mục `exports/prism-report/` đã chuẩn bị, hoặc dùng main.tex và đúng các ảnh được liệt kê trong `report/PRISM-README.md`. Chọn main.tex làm root document.
2. Đọc Chương 2 theo activity → sequence → state → domain. Kiểm tra tiêu đề, tên lane, chữ, hướng luồng, caption và phần nối Cxx giữa các trang.
3. Kiểm tra các trường hợp điển hình, thiếu input, lỗi, đổi phiên bản, xóa và quay lại không có input mới. [Coverage](rp08-coverage.md) vẫn nối 108 bước UC, 82 FR AC và 42 NFR AC.
4. Ghi góp ý bằng mã diagram, số phần/trang và tên action/transition; không cần approve riêng từng card bên dưới. Sau phản hồi, thay đổi được đồng bộ lại hình, báo cáo và các view liên quan.

## Quy chuẩn và các lựa chọn được dùng

11 activity dùng [quy chuẩn swimlane dọc](../../docs/governance/activity-diagram-standard.md): tên đầy đủ, luồng chính từ trên xuống, mũi tên vuông góc, quyết định có guard và trách nhiệm nằm ở tiêu đề lane. Bản liên tục giữ toàn bộ luồng; các phần trong báo cáo lặp tiêu đề/lane và chỉ ngắt ở khoảng trống. Cxx là cùng đường điều khiển qua trang, không thêm nghiệp vụ. Kết thúc ở mỗi nhánh là bullseye, không phải vòng tròn Cxx.

11 system sequence giữ một lifeline nền tảng; 9 state tách vòng đời thực thi, quyết định và tính hiện hành; 4 domain view thể hiện quan hệ/bội số nghiệp vụ. Không chọn component/database/provider bằng các hình phân tích. Q1–Q4 trong D29 đã được dùng cho bản report theo D30: resume/reopen hành động, suppressed trước bàn giao, timeout như failure reason và tham chiếu phạm vi/phiên bản bất biến. User review tiếp theo tập trung bản compile và mức độ doable, không phải một gate advance approval mới.

Mỗi hình vẫn có liên kết bên dưới để tra cứu riêng khi cần. `Review: pending` là chưa ghi nhận phản hồi thật; không phải yêu cầu bạn phải duyệt từng mục trước khi xem báo cáo.

## Từng hình

### AD01 — Truy cập và khôi phục tài khoản

**Review: pending.** [PNG](../images/rp08/ad01-activity.png) · [SVG](../images/rp08/ad01-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Access/recovery chỉ mở session sau kiểm tra; lỗi không mở hồ sơ riêng.

**Coverage:** UC00; FR01; quality drivers NFR01, NFR03, NFR05. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Review nhánh recovery, cancel và retry; cơ chế credential/SSO chưa được chọn.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Chọn đăng ký, đăng nhập hoặc khôi phục
- `N2`: Cung cấp/xác minh thông tin theo cơ chế access
- `N3`: Thực hiện bằng chứng recovery; không mở dữ liệu chỉ vì yêu cầu
- `N4`: Kiểm tra hợp lệ, quyền và tình trạng tài khoản
- `N5`: Mở session/workspace đúng owner
- `N6`: Sign-out khi owner chọn; thu hồi session
- `N7`: Báo lỗi an toàn, giữ draft được phép; không mở dữ liệu

### AD02 — Thiết lập mục tiêu và lựa chọn tiêu chí

**Review: pending.** [PNG](../images/rp08/ad02-activity.png) · [SVG](../images/rp08/ad02-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Nhiều goal độc lập; version/owner rõ; ngoài catalog vẫn lập kế hoạch thủ công.

**Coverage:** UC01, UC11; FR02, FR03, FR12; quality drivers NFR01, NFR02, NFR04, NFR05. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra personal không thành shared, retire chặn lựa chọn mới, context-only change không tự đổi skill.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Chọn đúng goal hoặc tạo goal mới; nhập outcome/context
- `N2`: Xem source, condition, version, task depth và coverage
- `N3`: Chọn bản shared đang publish; giữ retired reference cho lịch sử
- `N4`: Tạo/sửa personal criterion: name + condition; gắn owner/version
- `N5`: Gắn nhãn user-defined/source; không bịa equivalence/level
- `N6`: Lưu goal chưa rõ/ngoài coverage với giới hạn; có thể làm thủ công
- `N7`: Kiểm tra outcome/condition/quyền và version mới được chọn
- `N8`: Tạo revision, chỉ rõ thay đổi; đánh dấu dependency bị ảnh hưởng
- `N9`: Archive personal criterion: không dùng cho selection mới không phù hợp, giữ lịch sử/nội dung còn được phép; không tự xóa body.
- `N10`: Giữ draft, báo lỗi/limit; không đổi current revision

### AD03 — Quản lý minh chứng, tự phản ánh và ý kiến bên ngoài

**Review: pending.** [PNG](../images/rp08/ad03-activity.png) · [SVG](../images/rp08/ad03-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Minh chứng nhập tay có revision; opinion do user thuật lại không trở thành xác minh ngoài.

**Coverage:** UC02, UC10; FR04, FR11; quality drivers NFR01, NFR02, NFR04, NFR05, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra link không fetch, unknown contribution không bịa và xóa làm mất quyền reuse.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Thêm/mở/sửa evidence, note hoặc task response
- `N2`: Nhập title, text/excerpt; source/contribution/date có thể unknown
- `N3`: Chọn target; nhập self/external statement và attribution được thuật lại
- `N4`: Kiểm tra field/limit/quyền; URL chỉ reference, không fetch/execute
- `N5`: Giữ draft + lỗi field; owner sửa hoặc hủy
- `N6`: Lưu revision/origin; opinion tách artifact, không override conflict
- `N7`: Owner chọn rõ revision dùng cho goal/analysis; kiểm tra lại selection
- `N8`: Nếu owner chọn xóa: AD11; nếu phân tích: AD04. Không gửi dữ liệu khác

### AD04 — Đối sánh minh chứng và rà soát đề xuất

**Review: pending.** [PNG](../images/rp08/ad04-activity.png) · [SVG](../images/rp08/ad04-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Proposal/decision tách biệt, output sai hoặc muộn không được dùng như mapping current.

**Coverage:** UC03; FR04, FR05; quality drivers NFR01, NFR02, NFR03, NFR04, NFR06, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Phân biệt admission failure, model failure, invalid references, canceled/deleted và no association hợp lệ.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Owner yêu cầu mapping cho goal/criterion/evidence selection
- `N2`: Kiểm tra quyền, disclosure, bounds; ghim input + method
- `N3`: Báo rejected; giữ input, không phát paid run
- `N4`: Báo pending ≤2s; gửi chỉ selected input
- `N5`: Trả output hoặc lỗi trong envelope run
- `N6`: Kiểm tra schema/ID/exact segment; kiểm tra lại quyền + revision
- `N7`: Báo lỗi xử lý; không biến thành insufficient; controlled retry run mới
- `N8`: Bỏ body đã mất quyền/xóa; không promote output muộn; giữ metadata được phép
- `N9`: Hiển thị proposal có source/method hoặc no association có lý do
- `N10`: Confirm/correct bằng refs hợp lệ hoặc reject; có thể chưa review
- `N11`: Lưu decision revision riêng; rejected không được làm basis; có thể sang AD05

### AD05 — Đánh giá theo tiêu chí và lựa chọn ưu tiên

**Review: pending.** [PNG](../images/rp08/ad05-activity.png) · [SVG](../images/rp08/ad05-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Required conditions quyết định support trong scope; gap có thể là thiếu evidence, không phải thiếu năng lực.

**Coverage:** UC03, UC04; FR03, FR06, FR07; quality drivers NFR01, NFR02, NFR03, NFR04, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra provisional mapping, reject-all, valid insufficient, stale snapshot và no universal readiness.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Owner yêu cầu assessment hoặc mở assessment đã lưu
- `N2`: Ghim scope; phân biệt reviewed/provisional, loại rejected; diễn giải condition
- `N3`: Báo lỗi/không current; giữ input. Lỗi khác thiếu evidence
- `N4`: Lưu snapshot: support, basis, unresolved question, method/time; không bịa calibrated level
- `N5`: Kiểm tra currentness, source/criterion và disclosure giới hạn
- `N6`: Nêu missing/stale/unavailable; chọn reassess AD04/AD05 hoặc plan thủ công AD06
- `N7`: Hiển thị expected condition + support/missing/conflict; nếu đủ tất cả chỉ kết luận trong scope
- `N8`: Owner chọn/reorder ưu tiên hoặc dispute về evidence/mapping; không sửa catalog
- `N9`: Lưu focus có basis hoặc dispute riêng; sang AD06 nếu owner chọn

### AD06 — Lập kế hoạch, quản lý hành động và ghi phản hồi

**Review: pending.** [PNG](../images/rp08/ad06-activity.png) · [SVG](../images/rp08/ad06-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Manual/AI đều giữ owner control; action có output/completion condition; feedback không là skill evidence.

**Coverage:** UC05; FR08, FR10, FR12; quality drivers NFR01, NFR02, NFR03, NFR04, NFR05, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra accept/edit trước thay current, nguồn không bịa, complete có result và retry feedback không duplicate.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Chọn goal/focus/context; tạo mới hoặc sửa plan/action
- `N2`: Tạo/sửa/reorder/split/pause thủ công
- `N3`: Yêu cầu AI với basis current; kiểm tra nguồn và giới hạn
- `N4`: Giữ owner edit/plan cũ; báo lỗi/stale, chuyển thủ công hoặc kết thúc
- `N5`: Hiển thị reason, task, expected output, completion condition và diff revision
- `N6`: Owner giữ nguyên, chấp nhận hoặc sửa trước khi lưu
- `N7`: Giữ draft/plan cũ, lỗi field và retry có kiểm soát
- `N8`: Lưu version/basis; complete cần result note/ref; reopen giữ result history
- `N9`: Feedback tùy chọn: useful/not-useful; sửa/gỡ; retry không duplicate; không đổi skill

### AD07 — Rà soát quá trình và tiếp tục mục tiêu

**Review: pending.** [PNG](../images/rp08/ad07-activity.png) · [SVG](../images/rp08/ad07-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Quay lại không cần upload mới; time/context changes không tự tạo skill gain/loss.

**Coverage:** UC06; FR02, FR06, FR08, FR09, FR10, FR11, FR13, FR16; quality drivers NFR01, NFR02, NFR03, NFR04, NFR05, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra goal state, result không bắt đầu, provenance task response, compare non-equivalent và keep-plan.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Mở goal hoặc authorized return path
- `N2`: Hướng tạo goal/làm rõ; starter/manual action có nguồn; không fabricate assessment
- `N3`: Khôi phục focus, versions, draft, action, review; marker thay body đã xóa
- `N4`: Owner xác nhận/sửa context; trả lời ngắn, draft, skip/blocked/paused hoặc chưa bắt đầu
- `N5`: Task response mới đi qua evidence revision/review AD03; không tự là verified artifact
- `N6`: Lưu riêng completion/coverage/usefulness/interpretation; lưu lỗi giữ draft
- `N7`: Giữ plan hoặc xem diff rồi accept/edit revision; giữ review basis
- `N8`: Chọn input hiện hành để reassess AD04/AD05; compare có nhãn non-equivalence
- `N9`: Pause/resume/close/reopen goal; giữ lịch sử; không active reminder cho paused/closed

### AD08 — Soạn, công bố và ngừng sử dụng phiên bản tiêu chí

**Review: pending.** [PNG](../images/rp08/ad08-activity.png) · [SVG](../images/rp08/ad08-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Publish cần review record thật; đổi định nghĩa tạo version mới; không cấp private access cho operator.

**Coverage:** UC07; FR15; quality drivers NFR01, NFR02, NFR04, NFR08, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Review actor authorization, missing fields, failed publish và bản cũ không bị rewrite.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Kiểm tra A02 catalog permission; không quyền private learner
- `N2`: Mở/tạo draft; đổi published definition tạo draft version khác
- `N3`: Soạn conditions, sources/locator, adaptation, anchors/examples và reuse status
- `N4`: Contributor ghi review identity/date/role thật; AI content vẫn draft trước review
- `N5`: Yêu cầu publish; kiểm tra ID/required fields/source/rationale/review
- `N6`: Giữ draft + lỗi cụ thể; không public bản hỏng
- `N7`: Công bố version; goal/snapshot cũ giữ refs, migration do owner chọn
- `N8`: Nếu operator retire: chặn selection mới, giữ source/status/history được phép

### AD09 — Thiết lập và gửi lời nhắc rà soát

**Review: pending.** [PNG](../images/rp08/ad09-activity.png) · [SVG](../images/rp08/ad09-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Email opt-in riêng; recheck trước handoff; unknown delivery không tự resend.

**Coverage:** UC08a; FR13; quality drivers NFR01, NFR03, NFR04, NFR05, NFR06, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra due/timezone, opt-out race, paused target, handoff không đồng nghĩa inbox và reminder click không complete.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Owner đặt checkpoint/timezone; email off đến khi opt-in
- `N2`: Lưu/hiển thị preference; reschedule/snooze/pause/disable cập nhật pending
- `N3`: Khi due: kiểm tra owner/account, target active, lịch và consent hiện hành
- `N4`: Suppress work cũ; không tạo catch-up task debt
- `N5`: Checkpoint đúng ở lần đọc tiếp; email opt-in mới handoff ≤5 phút với return path
- `N6`: Ghi submitted; không claim inbox delivered
- `N7`: Ghi failed/unknown; dedup/reconcile, không retry mù hoặc hứa recall
- `N8`: Nếu owner mở link: xác thực lại và về đúng việc AD07; không complete/đổi skill

### AD10 — Xuất và tải dữ liệu cá nhân

**Review: pending.** [PNG](../images/rp08/ad10-activity.png) · [SVG](../images/rp08/ad10-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Export có snapshot/expiry; xóa trong lúc tạo/tải phải ngăn file lộ lại nội dung.

**Coverage:** UC09; FR01; quality drivers NFR01, NFR02, NFR03, NFR04, NFR06, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Review expiry 24h, quyền ở download và khác biệt lỗi snapshot với export thành công.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Owner yêu cầu export phạm vi hồ sơ mình
- `N2`: Kiểm tra quyền; pin snapshot được phép + source/version labels
- `N3`: Tạo machine-readable export + summary; mục tiêu WL ≤120s
- `N4`: Hủy/redact export bị ảnh hưởng; báo lỗi/trạng thái, giữ dữ liệu không liên quan
- `N5`: Sẵn sàng; owner-protected download, expiry ≤24h
- `N6`: Kiểm tra lại owner + expiry + deletion marker ở lần tải
- `N7`: Trả export được phép
- `N8`: Từ chối file cũ; cho yêu cầu mới nếu còn quyền

### AD11 — Xóa dữ liệu và kiểm soát khôi phục

**Review: pending.** [PNG](../images/rp08/ad11-activity.png) · [SVG](../images/rp08/ad11-activity.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Ack xóa chặn access trước purge; backup replay marker trước mở lại dịch vụ.

**Coverage:** UC09; FR01, FR04; quality drivers NFR01, NFR02, NFR03, NFR04, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Review account/evidence scope, mixed narratives, late run, export và provider retention không hứa xóa toàn cầu.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `N1`: Owner chọn evidence/account và xem ảnh hưởng
- `N2`: Ack access-stop; lưu marker; chặn affected read/reuse/download; account xóa dừng owner work
- `N3`: Redact source/derived/mixed narratives và export bị ảnh hưởng; không đọc lại từ run muộn
- `N4`: Hiển thị processing/failure; cleanup retry, vẫn chặn access; không rollback ack
- `N5`: Active content purge ≤24h; backup ≤7 ngày; marker còn qua mọi backup chịu ảnh hưởng
- `N6`: Giữ dịch vụ chưa mở; replay deletion marker + kiểm tra owner/currentness
- `N7`: Mở lại sau check; đo WL: RPO ≤24h/RTO ≤4h
- `N8`: Không mở dữ liệu khôi phục sai; báo incident/vi phạm target

### SD01 — Access, recovery và sign-out

**Review: pending.** [PNG](../images/rp08/sd01-sequence.png) · [SVG](../images/rp08/sd01-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Sự kiện actor và ranh giới truy cập, không chốt công nghệ xác thực.

**Coverage:** UC00; FR01; quality drivers NFR01, NFR03, NFR05. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không gọi recovery là đã login; sign-out có điều kiện, quyền không sống lại từ link cũ.

### SD02 — Goal revision và lựa chọn criterion

**Review: pending.** [PNG](../images/rp08/sd02-sequence.png) · [SVG](../images/rp08/sd02-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Owner-selected goal/criterion versions, personal identity và dependency effects.

**Coverage:** UC01, UC11; FR02, FR03, FR12; quality drivers NFR01, NFR02, NFR04, NFR05. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Criterion retired không được chọn mới, ngoài catalog không tạo equivalence.

### SD03 — Nhập, sửa và chọn evidence/opinion

**Review: pending.** [PNG](../images/rp08/sd03-sequence.png) · [SVG](../images/rp08/sd03-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Nhập tay và provenance của dữ liệu trước inference.

**Coverage:** UC02, UC10; FR04, FR11; quality drivers NFR01, NFR02, NFR04, NFR05, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không fetch link, không xác minh tác giả ngoài vì owner nhập lời thuật lại.

### SD04 — Mapping có rà soát và chặn output muộn

**Review: pending.** [PNG](../images/rp08/sd04-sequence.png) · [SVG](../images/rp08/sd04-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Input pinning, model boundary, reference validity và quyết định owner tách nhau.

**Coverage:** UC03; FR04, FR05; quality drivers NFR01, NFR02, NFR03, NFR04, NFR06, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Reply model không tự thành current; actor decision không chứng minh skill.

### SD05 — Assessment, gap/focus và dispute

**Review: pending.** [PNG](../images/rp08/sd05-sequence.png) · [SVG](../images/rp08/sd05-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Snapshot support/currentness độc lập và next-focus có basis.

**Coverage:** UC03, UC04; FR03, FR06, FR07; quality drivers NFR01, NFR02, NFR03, NFR04, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không dữ liệu không là lỗi model; stale/retired không tạo recommendation current giả.

### SD06 — Plan revision và feedback độc lập

**Review: pending.** [PNG](../images/rp08/sd06-sequence.png) · [SVG](../images/rp08/sd06-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Gợi ý không tự thay owner work; manual path không phụ thuộc provider.

**Coverage:** UC05; FR08, FR10, FR12; quality drivers NFR01, NFR02, NFR03, NFR04, NFR05, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Kiểm tra no fabricated URL, owner decision, result condition và feedback không tự đổi skill.

### SD07 — Quay lại, review và reassessment có lựa chọn

**Review: pending.** [PNG](../images/rp08/sd07-sequence.png) · [SVG](../images/rp08/sd07-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Continuity không cần upload mới; việc review và skill interpretation khác nhau.

**Coverage:** UC06; FR02, FR06, FR08, FR09, FR10, FR11, FR13, FR16; quality drivers NFR01, NFR02, NFR03, NFR04, NFR05, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Goal rỗng/AI outage, lost draft, deleted-source marker và method-only comparison.

### SD08 — Catalog publication có review thật

**Review: pending.** [PNG](../images/rp08/sd08-sequence.png) · [SVG](../images/rp08/sd08-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** A02 được vận hành catalog, không được xem private profiles.

**Coverage:** UC07; FR15; quality drivers NFR01, NFR02, NFR04, NFR08, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Failed publish không public partial version; revision mới không sửa goal/snapshot cũ.

### SD09 — Checkpoint, dispatch và unknown delivery

**Review: pending.** [PNG](../images/rp08/sd09-sequence.png) · [SVG](../images/rp08/sd09-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Dispatch là hành vi nội bộ có guard; A04 không nhận evidence/assessment.

**Coverage:** UC08a; FR13; quality drivers NFR01, NFR03, NFR04, NFR05, NFR06, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Opt-out trước handoff suppress; handoff rồi không hứa recall; unknown không retry mù.

### SD10 — Export và authorization tại download

**Review: pending.** [PNG](../images/rp08/sd10-sequence.png) · [SVG](../images/rp08/sd10-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Export snapshot đúng owner; quyền/retention kiểm tra lại ở download.

**Coverage:** UC09; FR01; quality drivers NFR01, NFR02, NFR03, NFR04, NFR06, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Snapshot bị xóa trong lúc tạo không được thành link tải source cũ.

### SD11 — Xóa acknowledged và restore không hồi sinh

**Review: pending.** [PNG](../images/rp08/sd11-sequence.png) · [SVG](../images/rp08/sd11-sequence.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Stop access tách cleanup; restoration phải replay deletion ledger trước reopen.

**Coverage:** UC09; FR01, FR04; quality drivers NFR01, NFR02, NFR03, NFR04, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không rollback access-stop sau ack; provider retention không bị bịa thành xóa tức thì.

### ST01 — Goal: active, paused, closed

**Review: pending.** [PNG](../images/rp08/st01-state.png) · [SVG](../images/rp08/st01-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Goal lifecycle do owner quyết định, độc lập năng lực và thời gian vắng mặt.

**Coverage:** UC01, UC06; FR02, FR16; quality drivers NFR02, NFR04, NFR05. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Closed không là final bất biến vì owner có thể reopen; paused/closed không được dispatch active reminder.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: Context/revision đổi không tự đổi lifecycle/support. Mỗi lần chuyển giữ lịch sử và kiểm tra dependency.

### ST02 — Action: lifecycle và result history

**Review: pending.** [PNG](../images/rp08/st02-state.png) · [SVG](../images/rp08/st02-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Composite Open gom bốn trạng thái chưa kết thúc; complete có note/ref, reopen giữ result cũ.

**Coverage:** UC05, UC06; FR08, FR09, FR16; quality drivers NFR02, NFR04, NFR05. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Open chỉ là nhóm UML, không phải trạng thái UI thứ bảy. Cho complete trực tiếp khi công việc đã làm ngoài platform.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: complete từ bất kỳ substate Open cần result note hoặc evidence ref. Reopen tạo thay đổi có history; không tự nâng skill. Resume paused phục hồi trạng thái trước khi owner xác nhận.

### ST03 — Inference run và terminal outcomes

**Review: pending.** [PNG](../images/rp08/st03-state.png) · [SVG](../images/rp08/st03-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Pending được bounded; terminal không quay lại pending trong cùng run identity.

**Coverage:** UC03, UC05, UC06; FR05, FR06, FR08, FR09; quality drivers NFR01, NFR02, NFR03, NFR04, NFR06. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Timeout là failed(reason=timed_out); succeeded vẫn có thể tạo output non-current nếu còn phép.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: Admission rejected: chưa tạo run. Pending gồm chờ/attempt/retry trong cùng deadline ≤120s; ack ≤2s. Retry sau terminal tạo run mới. Late output không làm terminal đổi trạng thái/currentness.

### ST04 — Latest owner decision trên mapping proposal

**Review: pending.** [PNG](../images/rp08/st04-state.png) · [SVG](../images/rp08/st04-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** State ở đây là latest decision view, không sửa origin của proposal hoặc xóa decision revisions trước.

**Coverage:** UC03; FR05, FR06; quality drivers NFR01, NFR02, NFR04, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Unreviewed vẫn provisional; rejected không support assessment; correction phải có refs hợp lệ.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: Q là choice khi owner review/review lại; guards mutually exclusive. Mỗi thay đổi ghi decision revision mới, giữ proposal + lịch sử. Evidence/criterion đổi làm dependency stale, không tự rewrite decision thành skill proof. Mở/hủy UI hoặc invalid submission giữ latest decision; Q chỉ sau valid submit.

### ST05 — Currentness của snapshot, riêng với support

**Review: pending.** [PNG](../images/rp08/st05-state.png) · [SVG](../images/rp08/st05-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Đây là currentness, không phải mức thành thạo hoặc confidence.

**Coverage:** UC03, UC04, UC06, UC09; FR04, FR05, FR06, FR07, FR09; quality drivers NFR02, NFR04, NFR07, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không stale→current bằng timer; reassessment tạo snapshot mới, redaction không được đảo ngược.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: support ∈ supported/partial/insufficient/conflicting độc lập currentness. Dispute không tự xác minh skill. Inactivity/availability-only không tự làm skill snapshot stale. New reassessment tạo object khác; body xóa không hồi sinh.

### ST06 — Catalog version: review, publish, retire

**Review: pending.** [PNG](../images/rp08/st06-state.png) · [SVG](../images/rp08/st06-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Published version immutable; content review là điều kiện publish, không đồng nghĩa expert validation.

**Coverage:** UC07; FR03, FR15; quality drivers NFR01, NFR02, NFR04, NFR08. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không có published(v)→draft(v); requested revision tạo object version khác.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: Review identity/date/role + required sources/conditions phải có trước publish. Edit published/retired tạo draft version khác, không chuyển object cũ về draft. Retired giữ historical refs; không new selection.

### ST07 — Reminder preference và eligibility

**Review: pending.** [PNG](../images/rp08/st07-state.png) · [SVG](../images/rp08/st07-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Preference lifecycle khác target lifecycle và khác email opt-in.

**Coverage:** UC08a, UC06; FR13, FR16; quality drivers NFR01, NFR03, NFR04. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Email default off; paused/closed/deleted target luôn qua dispatch guard, không auto re-enable do login.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: emailOptIn=false ban đầu, là chiều riêng. Snooze/reschedule tạo due/schedule revision. Dispatch chỉ khi preference enabled, target/owner còn phép, due hiện hành và email opt-in (nếu outbound). Goal pause không ghi đè preference owner.

### ST08 — Logical reminder delivery và ambiguous outcome

**Review: pending.** [PNG](../images/rp08/st08-state.png) · [SVG](../images/rp08/st08-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Trạng thái aggregate của một logical occurrence, giữ attempt history.

**Coverage:** UC08a; FR13; quality drivers NFR01, NFR03, NFR04, NFR06, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Unknown không auto resend; submitted không là inbox delivery; opt-out sau handoff không recall.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: suppressed là nhãn phân tích cho work không đủ điều kiện trước handoff, cần review tên UI ở RP12. Retry chỉ khi biết chưa nhận và còn eligible/bounds; không tạo logical checkpoint trùng. Attempt history không bị ghi đè.

### ST09 — Local content deletion và retained markers

**Review: pending.** [PNG](../images/rp08/st09-state.png) · [SVG](../images/rp08/st09-state.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Ngừng exposure trước cleanup và restore luôn áp lại marker.

**Coverage:** UC09, UC02, UC10, UC11; FR01, FR04, FR11, FR12; quality drivers NFR01, NFR02, NFR03, NFR04, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Local purge không được gọi là provider erasure; lỗi cleanup không quay lại available.

Nhãn trên hình được rút ngắn; ý nghĩa đầy đủ cần giữ khi review:

- `K`: Ảnh mô tả content đã lưu tại app: provider retention riêng. Xóa account bao gồm owner work/reminder; xóa evidence chỉ chặn phần phụ thuộc. Restore từ mọi giai đoạn sau ack phải replay marker trước mở service. Không có transition back to available.

### DM01 — Owner, goals và criterion versions

**Review: pending.** [PNG](../images/rp08/dm01-domain.png) · [SVG](../images/rp08/dm01-domain.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Một owner có nhiều goal độc lập; selection ghim version shared hoặc personal.

**Coverage:** UC01, UC07, UC11; FR01, FR02, FR03, FR12, FR15; quality drivers NFR01, NFR02, NFR04, NFR08. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Multiplicity theo retained identities; shared publish cần nguồn/review, personal không tự thành equivalent.

Kiểm tra từng đầu association theo bội số, owner consistency và trường hợp draft/retired/redacted. Các thuộc tính là mô tả nghiệp vụ, chưa phải lựa chọn kiểu dữ liệu vật lý.

### DM02 — Evidence, mapping decisions và assessment lineage

**Review: pending.** [PNG](../images/rp08/dm02-domain.png) · [SVG](../images/rp08/dm02-domain.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Scope per operation bất biến; assessment scope ghim proposal/decision revisions từ run trước.

**Coverage:** UC02, UC03, UC10; FR04, FR05, FR06, FR11; quality drivers NFR01, NFR02, NFR03, NFR04, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Không đưa output mới ngược vào scope input cũ; content redacted vẫn có marker/ref được phép.

Kiểm tra từng đầu association theo bội số, owner consistency và trường hợp draft/retired/redacted. Các thuộc tính là mô tả nghiệp vụ, chưa phải lựa chọn kiểu dữ liệu vật lý.

### DM03 — Plan, action, result, review và usefulness

**Review: pending.** [PNG](../images/rp08/dm03-domain.png) · [SVG](../images/rp08/dm03-domain.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Plan/action revisions giữ owner edits; completion, review và feedback khác nhau.

**Coverage:** UC04, UC05, UC06; FR07, FR08, FR09, FR10, FR16; quality drivers NFR01, NFR02, NFR04, NFR09. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Manual action không cần gap/AI. Feedback trỏ đúng owned version và không tự đổi assessment.

Kiểm tra từng đầu association theo bội số, owner consistency và trường hợp draft/retired/redacted. Các thuộc tính là mô tả nghiệp vụ, chưa phải lựa chọn kiểu dữ liệu vật lý.

### DM04 — Reminder, export và deletion/recovery references

**Review: pending.** [PNG](../images/rp08/dm04-domain.png) · [SVG](../images/rp08/dm04-domain.svg) · [source manifest](../diagrams/rp08/manifest.json).

**Mục đích:** Logical occurrence khác physical attempt; deletion markers chi phối active/derived/export và restore.

**Coverage:** UC08a, UC09; FR01, FR04, FR13; quality drivers NFR01, NFR02, NFR03, NFR04, NFR07. Mapping tới bước/AC xem [coverage](rp08-coverage.md).

**Điểm cần kiểm tra:** Association không có nghĩa marker đã có trong backup lúc chụp; restore phải dùng ledger hiện hành.

Kiểm tra từng đầu association theo bội số, owner consistency và trường hợp draft/retired/redacted. Các thuộc tính là mô tả nghiệp vụ, chưa phải lựa chọn kiểu dữ liệu vật lý.

## Tiêu chí hoàn tất review RP08

Kiểm tra chuẩn bị đã thực hiện ngày 13/12/2026: render và mở ảnh review; parse XML và decode 72 cặp SVG/PNG (35 bản gốc và 37 panel activity), kiểm tra primitive chỉ đen/trắng; đối chiếu endpoint/guard, reachability activity, initial transition state, ref interaction, multiplicity và mapping phần tử; kiểm tra đường dẫn ảnh/citation/label/environment trong main.tex và local Markdown links. Script `report/diagrams/rp08/check.mjs` đã pass: 108 UC steps, 82 FR AC, 42 NFR AC; toàn bộ 124 dòng AC và canonical FR/NFR không đổi so với commit baseline. Bibliography có 45 mục được cite, gồm chín nguồn ký pháp RP08 (thêm ActivityPartition cho swimlane).

Đây là kiểm tra nguồn và ảnh do assistant thực hiện, không phải human approval, UML certification, application/model test hoặc kiểm tra PDF sau compile. Cỡ chữ/dàn trang trên Prism vẫn cần bạn xem; các hình nhiều nhánh nên mở SVG gốc khi pair review.

Bản compile có đầy đủ activity/sequence/state/domain, bố cục rõ và các phần nối đúng; những góp ý về tính khả thi, luồng lỗi và mối liên hệ giữa các view được giải quyết; không mất coverage hay đổi AC/target ngầm. Người dùng review bản compile; assistant không ghi nhận approval hoặc kết quả đo khi chưa có phản hồi. Sau review RP08, RP09 trở lại cách pair review như trước.
