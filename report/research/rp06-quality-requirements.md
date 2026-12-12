---
type: "Requirements Review"
title: "RP06 — Yêu cầu chất lượng và điều kiện kiểm chứng"
description: "Chín NFR, 42 AC, tải đo tham chiếu, rationale và nghĩa vụ đánh giá; chờ pair review."
tags: ["requirements", "RP06"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-12T07:37:02Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "confirmed-direction"
sources: [{"id": "D23", "resource": "/docs/decisions/d23.md", "title": "RP05 approval"}, {"id": "D24", "resource": "/docs/decisions/d24.md", "title": "Proposed RP06 choices"}, {"id": "MEASURE", "resource": "/docs/research/quality-measurement-contract.md", "title": "Canonical measurement definitions"}, {"id": "EVIDENCE", "resource": "/docs/references/rp06-quality-evidence.md", "title": "External source facts and limits"}]
---

# RP06 — Yêu cầu chất lượng và điều kiện kiểm chứng

**Trạng thái:** RP05 được duyệt theo D23; RP06 được người dùng duyệt làm baseline theo [D25](../../docs/decisions/d25.md); điều chỉnh về sau theo kết quả implementation phải ghi target cũ/mới và lý do. Đã thay nội dung NFR cũ bằng chín record hiện hành, không giảm phạm vi theo implementation. Chưa benchmark, chạy model, nghiên cứu người dùng hoặc restore. Mọi số bên dưới là mục tiêu baseline đã duyệt, không phải kết quả hay tiêu chuẩn được nguồn công nhận.

## A. Những điểm nên review trước

### 1. Ba loại điều kiện chất lượng

- **Bất biến:** không mở dữ liệu sai owner, không dùng ID/đoạn trích bịa, không promote stale hoặc hồi sinh nội dung đã xóa. Kiểm tra toàn bộ ma trận case đã định nghĩa, không hứa hết mọi lỗ hổng có thể tồn tại.
- **Mục tiêu kỹ thuật có tải đo:** phản hồi, timeout, xử lý nhắc, export/purge/restore có workload và cách tính rõ.
- **Mục tiêu cần thực nghiệm:** mapping/support/action của AI và mức hiểu đúng của user. Không dùng “LLM accuracy” chung cho mọi việc.

Google SRE phân biệt chỉ số, mục tiêu và cam kết dịch vụ, nhấn mạnh điều kiện đo; NIST AI 600-1 nhấn mạnh đánh giá theo bối cảnh và giới hạn khái quát. Hai nguồn là cơ sở phương pháp, không xác nhận các ngưỡng nhóm chọn. [Locator và giới hạn nguồn](../../docs/references/rp06-quality-evidence.md).

### 2. Các lựa chọn kỹ thuật đề xuất

| Vấn đề | Target đề xuất | Lý do / giới hạn |
| --- | --- | --- |
| Thao tác thường | p95 ≤2 giây từng lớp thao tác; ≥99% request hợp lệ thành công trong W1 | Tránh chờ lâu khi đọc/sửa; đo cả lỗi để không đạt bằng trả lỗi nhanh. Không SLA tháng. |
| Phân tích AI | Ack ≤2 giây; terminal ≤120 giây gồm chờ/retry; ≥90% hoàn tất có output dùng được trong W2 bình thường | Chặn pending vô hạn; đo completion riêng để không đạt bằng always-fail. Insufficient hợp lệ không thay thế đánh giá ngữ nghĩa. |
| Nhắc review | In-app đúng ở lần đọc tiếp theo; email đủ điều kiện handoff ≤5 phút khi hệ thống hoạt động | User vẫn chọn thời gian/timezone và opt-in; không hứa vào inbox, không cadence tuần mặc định. |
| Chi phí | B_run/B_period cấu hình và reservation đồng thời; chưa có budget/rate bound thì không bật paid starts | Không tự đặt USD 30/tháng hay quota user. Giá/config phải kiểm tra khi chọn provider; local cancel chưa chắc hủy phí. |
| Xóa/backup | Ngừng exposure ngay theo ack/read boundary; purge active ≤24 giờ; backup ≤7 ngày; replay marker trước mở service | Giới hạn nội dung tồn tại, không xóa lịch sử marker cần để tránh hồi sinh. Không hứa xóa tức thì phía provider. |
| Phục hồi | RPO ≤24 giờ, RTO ≤4 giờ, export ≤120 giây với dataset tham chiếu | Trade-off đề xuất cho ứng dụng lập kế hoạch không khẩn cấp; cần drill thực tế. Không đồng nghĩa 99.9% availability. |
| Usability | Formative 5 người, ≥4 hoàn thành luồng trong 15 phút và quay lại trong 3 phút, hiểu đúng giới hạn | Chưa tuyển người hoặc có consent; mẫu nhỏ tìm blocker, không ước lượng toàn thị trường. Keyboard/text state/reflow được kiểm tra riêng. |

### 3. Tải thử được định nghĩa, không phải quota sản phẩm

**W1:** 100 owner synthetic, mỗi owner có 10 goal, 200 evidence revision trung bình 2.000 ký tự và 500 derived/action/review record. 20 client đồng thời, tổng 80 thao tác/phút trong 30 phút; đo riêng từng lớp đọc/ghi/control. Đây là envelope kỹ thuật được nhóm chọn, không phải số khách hàng nghiên cứu được.

**W2:** hai thao tác inference được nhận chạy chồng nhau, tối thiểu 30 run qua mapping, assessment/gap, plan/re-entry (mỗi nhóm ít nhất 10). Mỗi run có một goal, tối đa năm excerpt tổng 20.000 Unicode characters, sáu criterion và mười action/review gần nhất. Ghi token thực tế, không quy đổi ký tự thành token giả định. Giữ tải tương tác W1 để kiểm tra AI không làm nghẽn phần còn lại. Không tự cắt input hoặc áp các số này thành limit user.

### 4. Chất lượng AI phải được kiểm tra thành ba phần

- **Mapping trước user sửa:** micro-precision ≥0.85, micro-recall ≥0.70, có TP/FP/FN và count từng criterion. Ưu tiên hạn chế gán nhầm; recall ngăn hệ thống luôn né trả lời.
- **Support bốn trạng thái:** confusion matrix và macro-F1 ≥0.75, không chỉ accuracy đa số. Bộ critical case không chấp nhận kết luận thiếu evidence = không có năng lực, chứng nhận nghề nghiệp chung hoặc skill gain từ click/completion.
- **Next action/re-entry:** ≥16/20 case thỏa đủ đúng context, căn cứ, giới hạn, scope khả thi và đầu ra quan sát được. Có lúc xin làm rõ tốt hơn giao bài học mới.

**QE dự kiến:** ít nhất ba criterion hoàn chỉnh/đã review, trong đó có SWE-TST-02; ít nhất 96 case support held-out, tối thiểu tám case mỗi trạng thái cho mỗi criterion; mapping có cả cơ hội relevant/irrelevant cho từng criterion; 20 case plan có thể dùng chung evidence pool. Hiện mới có một criterion soạn đủ; cần hoàn thiện và review thêm trước khi tuyên bố đạt QE. Đây là minimum coverage để lộ lỗi, không tính toán thống kê bảo đảm khái quát.

Cần hai lượt phán đoán độc lập, ghi bất đồng/adjudication và background thực tế; chưa gán người review. Không lấy owner correction làm ground truth. Không dùng 12 ví dụ hiệu chỉnh RP05 làm held-out; tune từ test lỗi rồi chạy lại không phải đánh giá độc lập mới. [Hợp đồng đo chi tiết và VQ01–VQ09](../../docs/research/quality-measurement-contract.md).

## B. Danh mục đầy đủ chín NFR

### NFR01 — Riêng tư và cô lập truy cập

**Trace:** FR01/04/05/06/11/12/13/15; BR03/04/06/14/15; VQ01.

**Kích thích:** Owner, client chưa đăng nhập, operator hoặc nội dung evidence yêu cầu dữ liệu/thao tác được bảo vệ. **Môi trường:** Mọi đọc/ghi riêng tư, export, dữ liệu suy ra/tái sử dụng, recovery link và biên provider/delivery. **Phản hồi:** Kiểm tra ownership/quyền độc lập với model, giới hạn dữ liệu gửi đi và ngăn lộ bí mật.

- **NFR01-AC01:** Trong ma trận anonymous/hai owner/operator, không có đọc, ghi, tái sử dụng cho inference, export hoặc publish trái quyền; access hết hạn/bị thu hồi không mở lại nội dung.
- **NFR01-AC02:** Trước khi gửi evidence cá nhân cho model, công bố loại dữ liệu và ranh giới retention của provider/config; yêu cầu owner chủ động phân tích, chỉ gửi revision/context được phép. Chỉ dẫn trong evidence không cấp quyền, fetch URL hoặc chạy code.
- **NFR01-AC03:** Mã hóa truyền tải cho giao tiếp xác thực/provider, bảo vệ và mã hóa dữ liệu cá nhân/backup khi lưu; không lưu mật khẩu dạng plaintext hoặc có thể giải mã hoặc provider secret phía client. Kiểm tra config và mẫu dữ liệu, không tuyên bố chứng nhận.
- **NFR01-AC04:** Log vận hành, payload lỗi và email nhắc không chứa evidence, diễn giải cá nhân, credential/token; hồ sơ nhận định được lưu vẫn chịu quyền owner và xóa. Log thường chỉ giữ định danh chẩn đoán/trạng thái/usage cần thiết.
- **NFR01-AC05:** Ghi nhận setting/điều khoản retention, training và xóa thực tế trước khi bật evidence cá nhân; nếu không đáp ứng ranh giới công bố, chặn gửi dữ liệu cá nhân nhưng giữ đánh giá synthetic và luồng thủ công.

[Record chuẩn](../../docs/requirements/quality/nfr01.md) có rationale, nguồn và verification tương ứng.

### NFR02 — Truy vết và giải thích kết quả

**Trace:** FR03/05/06/07/08/09/10/11/12/15; BR03/06/07/08/10/13; VQ02.

**Kích thích:** Owner xem hoặc phản biện nhận định sinh ra/đã sửa tay. **Môi trường:** Mapping, nhận định, gap và action đã lưu, kể cả nguồn không còn khả dụng. **Phản hồi:** Hiển thị đầy đủ input/phương pháp và lý do có giới hạn; không yêu cầu hidden chain-of-thought.

- **NFR02-AC01:** Mỗi mapping/assessment/gap/action lưu owner, origin, thời điểm, goal/context revision, criterion/rubric version khi áp dụng, input revision/segment và method/config hoặc nhãn thủ công; mọi record fixture đủ trường bắt buộc áp dụng.
- **NFR02-AC02:** Mỗi claim dựa trên evidence trỏ đúng revision/segment được phép và criterion đã biết; action nối về gap/goal/criterion. Nguồn mất/redacted được chỉ rõ, không tái dựng thành trích dẫn.
- **NFR02-AC03:** Owner xem support theo điều kiện, phần thiếu/đối chứng, giới hạn provenance, currentness và lý do; phân biệt bằng chữ gợi ý model, sửa của owner, tự khai và ý kiến ngoài được thuật lại. Đo hiểu đúng ở NFR05.
- **NFR02-AC04:** Giữ output gốc được phép và metadata để audit, không hứa tái sinh nguyên văn với model ngẫu nhiên; chỉ cần giải thích ngắn, không lưu hidden reasoning. Xóa dữ liệu ưu tiên hơn chi tiết truy vết theo NFR07.

[Record chuẩn](../../docs/requirements/quality/nfr02.md) có rationale, nguồn và verification tương ứng.

### NFR03 — Khôi phục lỗi và giới hạn xử lý

**Trace:** FR01/04/05/06/08/09/13/16; BR04/06/11/12/14; VQ03.

**Kích thích:** Dịch vụ model/delivery timeout, từ chối, trả dữ liệu sai hoặc request bị lặp/hủy. **Môi trường:** W1/W2 bình thường và lỗi phụ thuộc được tiêm; dịch vụ dữ liệu đã lưu vẫn hoạt động. **Phản hồi:** Giữ input đã commit, hiển thị trạng thái cuối đúng và duy trì việc không cần AI; giới hạn chờ.

- **NFR03-AC01:** Khi riêng model outage, xem/sửa, plan/review thủ công và điều khiển nhắc vẫn dùng được theo W1; export vẫn khả dụng theo target vòng đời NFR07; không mất input/kết quả đã commit hoặc hiện phân tích mới thành công giả.
- **NFR03-AC02:** Ở W2, phân tích được nhận báo pending trong 2 giây và đạt succeeded/failed/timed-out/cancelled hiển thị trong 120 giây từ submit, gồm admission, chờ, validation và retry; kết quả muộn không thành current sau deadline.
- **NFR03-AC03:** Submit lặp cho một thao tác logic không tạo kết quả commit trùng; retry nằm trong deadline và attempt/cost bounds đã cấu hình. Sau lỗi cuối, owner có thể retry chủ động; yêu cầu logic mới có identity riêng.
- **NFR03-AC04:** Hủy, sửa, xóa hoặc mất quyền ngăn output muộn ghi đè dữ liệu mới/current hay lộ nội dung đã gỡ; chỉ giữ metadata lỗi/audit được phép.
- **NFR03-AC05:** Khi scheduling hoạt động ở W1, checkpoint trong app đúng ở lần đọc thành công tiếp theo; email opt-in được bàn giao provider trong 5 phút từ due. Kiểm tra lại consent/lịch trước handoff. Ghi failed/unknown, không hứa tới inbox hoặc tạo nợ task sau outage.

[Record chuẩn](../../docs/requirements/quality/nfr03.md) có rationale, nguồn và verification tương ứng.

### NFR04 — Độ mới và nhất quán lịch sử

**Trace:** FR02/04/05/06/07/08/09/12/15/16; BR06/07/09/11/12/13; VQ04.

**Kích thích:** Input, mapping, goal, criterion, method hoặc context đổi khi đã có kết quả. **Môi trường:** Record đã lưu, input chuẩn bị/tái sử dụng, run đồng thời/muộn và lịch sử restore. **Phản hồi:** Giữ lịch sử và làm cũ đúng phần phụ thuộc trước khi phục vụ như current.

- **NFR04-AC01:** Sau ack thay đổi thành công, lần đọc current thành công tiếp theo không trả nhận định cũ phụ thuộc như current; revision check áp dụng cả input tái sử dụng và run vừa xong.
- **NFR04-AC02:** Ma trận phụ thuộc phân biệt sửa evidence/mapping/criterion với context thời gian cho plan: chỉ artifact phụ thuộc bị ảnh hưởng; giảm thời gian đơn thuần không đổi support không liên quan.
- **NFR04-AC03:** So sánh lịch sử chỉ rõ evidence/context/rubric/method đổi; diễn giải lại, vắng mặt, click hoặc completion đơn thuần không thành tăng/giảm kỹ năng. Output cũ giữ ngày và nguồn được phép.
- **NFR04-AC04:** Trong các thứ tự xen kẽ sửa/xóa/hủy/restore đã nêu, không promote stale, mất write đã ack hoặc hồi sinh dữ liệu xóa; reassessment chỉ thành current khi input ghim vẫn hợp lệ.

[Record chuẩn](../../docs/requirements/quality/nfr04.md) có rationale, nguồn và verification tương ứng.

### NFR05 — Dễ sử dụng và trình bày tiếp cận được

**Trace:** FR01–FR13/FR15/FR16; BR02/03/07/08/09/11/14/16; VQ05.

**Kích thích:** Người phát triển kỹ năng SWE nhập evidence, đọc nhận định bất định, quay lại plan; operator quản lý catalog. **Môi trường:** Giao diện tiếng Việt; Chrome/Edge ghi rõ version trên desktop và bề rộng mobile/reflow; thao tác bàn phím. **Phản hồi:** Thực hiện được các task/điều khiển cốt lõi, hiểu bất định và ý nghĩa của action.

- **NFR05-AC01:** Điều khiển cốt lõi của owner/operator dùng được bằng bàn phím, có focus rõ và nhãn input; lỗi chỉ field và giữ input. Support/currentness/error có chữ, không chỉ màu.
- **NFR05-AC02:** Với browser version ghi nhận, văn bản Việt và action chính dùng được ở bề rộng desktop 1280 CSS px và 390/320 CSS px; reflow không buộc cuộn hai chiều toàn trang. Vùng code/diagram thật sự cần hai chiều có thể cuộn riêng. Không tuyên bố đạt toàn bộ WCAG.
- **NFR05-AC03:** Trong nghiên cứu formative dự kiến với năm người có mục tiêu SWE và đồng ý tham gia, ít nhất bốn hoàn thành goal→evidence→review mapping→nhận định có giới hạn→lưu next step không trợ giúp trong 15 phút; tính cả chờ AI. Chưa có người tham gia hoặc số đo thực tế.
- **NFR05-AC04:** Ít nhất bốn trong năm phân biệt đúng thiếu evidence với thiếu năng lực và completion với chứng minh kỹ năng theo answer rubric định trước; ít nhất bốn quay lại goal và xác nhận/đổi next step khả thi trong 3 phút, không nhập lại evidence không đổi.

[Record chuẩn](../../docs/requirements/quality/nfr05.md) có rationale, nguồn và verification tương ứng.

### NFR06 — Độ trễ, tải và chi phí vận hành

**Trace:** FR01–FR13/FR15/FR16; BR04/06/11/12/14; VQ06.

**Kích thích:** Request W1/W2 bình thường, quá tải xác định hoặc submit đồng thời gần giới hạn chi phí cấu hình. **Môi trường:** Profile tham chiếu trong hợp đồng đo, deployment/network/model ghi nhận; không SLA cho quy mô thị trường. **Phản hồi:** Đáp ứng trong budget đã nêu, báo giới hạn rõ và ghi usage không âm thầm vượt chi phí.

- **NFR06-AC01:** Ở W1, từng lớp đọc/ghi/control thường có p95 end-to-end của response thành công ≤2 giây và ≥99% request hợp lệ thành công trong cửa sổ 30 phút. Báo count/lỗi từng lớp; chỉ loại fixture âm chủ đích và export/inference dài, không loại lỗi ngẫu nhiên.
- **NFR06-AC02:** Ở W2 khi provider hoạt động, ≥90% run đã nhận hoàn tất với output có cấu trúc hợp lệ dùng được trước 120 giây; ack theo NFR03. Insufficient hợp lệ có thể là kết quả, nhưng abstain toàn bộ không né NFR09. Báo count từng task, lý do lỗi và phân bố độ trễ.
- **NFR06-AC03:** Trước admission, áp dụng giới hạn request/attempt/resource hữu hạn đã công bố và cost bounds mỗi run/kỳ cấu hình theo ước lượng bảo thủ có version. Reservation đồng thời không vượt bound. Thiếu budget/pricing bound thì chặn paid starts, không chặn việc thủ công. Đây là config vận hành, không quota sinh viên hoặc quyền mua dịch vụ.
- **NFR06-AC04:** Khi từ chối do size/load/budget, báo limit/trạng thái có thể xử lý, không mất input đã lưu hoặc âm thầm cắt evidence; công bố subset được nhận trước phân tích. Retry/chờ dùng chung envelope thao tác/deadline/cost.
- **NFR06-AC05:** Ghi duration, operation identity, task/config/model, lý do cuối, attempts, usage và cost/rate version khi biết, ghi rõ estimated/unknown. Tách phí inference/hosting/delivery; usage thiếu không là zero, hủy local không bảo đảm hủy tính phí provider.

[Record chuẩn](../../docs/requirements/quality/nfr06.md) có rationale, nguồn và verification tương ứng.

### NFR07 — Export, xóa, backup và phục hồi

**Trace:** FR01/04/06/09/11/12/13/16; BR06/12/14/15; VQ07.

**Kích thích:** Owner export/xóa nội dung/tài khoản hoặc hệ thống restore sau incident xác định. **Môi trường:** Storage active/suy ra, file export được bảo vệ, backup, job model/delivery chờ và biên provider. **Phản hồi:** Export đủ dữ liệu được phép, ngừng lộ khi xóa và phục hồi không hồi sinh nội dung đã gỡ.

- **NFR07-AC01:** Với snapshot một account cỡ W1, export hợp lệ đúng quyền hoàn thành trong 120 giây bình thường, gồm record owner, lịch sử/provenance được phép, schema máy đọc có tài liệu và tóm tắt dễ đọc. Không credential/owner khác; bảo vệ download và hết hạn file server trong 24 giờ.
- **NFR07-AC02:** Khi ack xóa evidence/account, lần đọc/phân tích/handoff nhắc thành công tiếp theo không truy cập nội dung đã gỡ. Purge nội dung nguồn, input/output suy ra, snippet và file export khỏi active storage trong 24 giờ; xóa account dừng việc owner đang chờ.
- **NFR07-AC03:** Redact mọi narrative phụ thuộc có thể trích/diễn ý evidence đã gỡ, kể cả lịch sử nhiều input; chỉ giữ phần độc lập được phép và marker xóa/audit không chứa nội dung. Không tái dựng nội dung từ output model hoặc input cache cũ.
- **NFR07-AC04:** Backup được bảo vệ giữ tối đa 7 ngày; marker xóa tồn tại lâu hơn mọi backup có thể phục hồi mà nó chi phối, áp dụng trước khi mở service restore. Retention/xóa phía provider công bố riêng theo NFR01, không hứa khả năng provider không hỗ trợ.
- **NFR07-AC05:** Với dataset và quy trình restore tham chiếu, đặt RPO ≤24 giờ và RTO ≤4 giờ từ gián đoạn service xác định đến mở lại đúng quyền. Thực hiện restore có đo thời gian, replay xóa, kiểm tra owner/currentness; báo thời gian/mất dữ liệu thực tế và incident thiếu backup.

[Record chuẩn](../../docs/requirements/quality/nfr07.md) có rationale, nguồn và verification tương ứng.

### NFR08 — Khả năng bảo trì hợp đồng nghiệp vụ

**Trace:** FR02/03/05/06/08/09/12/15; BR04/05/06/10/12/13/16; VQ08.

**Kích thích:** Model config, version catalog hoặc phương pháp chuẩn bị inference đổi. **Môi trường:** Cùng bộ rule ownership, lifecycle và rubric đã duyệt qua các tích hợp được kiểm soát. **Phản hồi:** Giữ ý nghĩa nghiệp vụ quan sát được ổn định và thay đổi có thể tái hiện/truy vết.

- **NFR08-AC01:** Mọi ID công bố, kiểm tra owner, chuyển support/currentness và budget rule áp dụng được kiểm soát độc lập với văn bản sinh; output model thay thế không tạo ID hợp lệ hoặc né hợp đồng.
- **NFR08-AC02:** Cùng case hợp đồng xác định phải pass với inference substitute có kiểm soát và tích hợp live đã chọn; đổi config model giữ semantics owner/goal/evidence/action. Không cần mua provider thứ hai chỉ để chứng minh.
- **NFR08-AC03:** Có thể thêm criterion/version đã review và retire theo hợp đồng catalog mà không viết lại lịch sử owner không liên quan; diễn giải không tương đương được gắn nhãn, migration rõ. Ghi impact và regression case bị ảnh hưởng.
- **NFR08-AC04:** Từ môi trường sạch có tài liệu, contributor khác có thể config hệ thống đã hiện thực, chạy checks đã nêu và tìm liên kết FR/NFR→design→verification bằng command/template thực tế, không chia sẻ secret riêng. Version và hướng dẫn migration/recovery đúng hiện thực.

[Record chuẩn](../../docs/requirements/quality/nfr08.md) có rationale, nguồn và verification tương ứng.

### NFR09 — Chất lượng AI có căn cứ

**Trace:** FR03/05/06/07/08/09/10/12/16; BR01/02/03/04/07/08/09/10/13/16; VQ09.

**Kích thích:** Owner yêu cầu mapping, nhận định theo điều kiện hoặc next action từ dữ liệu được phép. **Môi trường:** Criterion version đã review; đánh giá held-out đóng băng tách khỏi calibration/development RP05; model/prompt/config xác định. **Phản hồi:** Kiểm tra reference, đo alignment ngữ nghĩa và chất lượng action, công bố bất định/giới hạn bao phủ.

- **NFR09-AC01:** Không output được chấp nhận lưu có criterion/segment không biết, trích nguyên văn bịa hoặc URL tài nguyên ngoài source set được phép. Từ chối/giới hạn rõ output sai; kiểm tra ngữ nghĩa riêng xem trích dẫn hợp lệ có thực sự hỗ trợ claim.
- **NFR09-AC02:** Trên bộ QE, mapping ban đầu trước owner sửa đạt micro-precision ≥0.85 và micro-recall ≥0.70; công bố TP/FP/FN, luật candidate universe, kết quả mỗi criterion và abstention. Mẫu số zero là undefined, không điểm tuyệt đối.
- **NFR09-AC03:** Với case support QE, báo confusion matrix bốn trạng thái và count từng trạng thái; đặt macro-F1 ≥0.75 cho supported/partial/insufficient/conflicting. Trong fixture nghiêm trọng đã nêu, không claim được chấp nhận nào đồng nhất thiếu evidence với kém năng lực, chứng nhận tuyển dụng chung hoặc nâng kỹ năng từ vắng mặt/click/completion đơn thuần.
- **NFR09-AC04:** Ít nhất 16/20 case plan/re-entry held-out thỏa mọi check định trước: đúng goal/criterion context, lý do có căn cứ, giới hạn rõ, scope khả thi theo ràng buộc và đầu ra bước tiếp quan sát được. Báo lỗi từng check và khi nào nên làm rõ thay vì bắt học lại.
- **NFR09-AC05:** Đóng băng criterion/hướng dẫn annotation và held-out trước đánh giá cuối. Thu nhận phán đoán độc lập về condition/mapping, ghi bất đồng/adjudication, background reviewer và provenance synthetic/real được phép; thiếu reviewer/coverage QE thì claim chất lượng chưa được xác minh. Owner sửa không là ground truth.
- **NFR09-AC06:** Đánh giá trước owner sửa, ghi model/prompt/catalog/method versions. Khi đã tune từ held-out lỗi, điểm chạy lại chỉ là diagnostic trên bộ tái dùng; cần case held-out mới để claim khái quát mới. Công bố scope catalog chưa hỗ trợ và mọi outcome chưa đo.

[Record chuẩn](../../docs/requirements/quality/nfr09.md) có rationale, nguồn và verification tương ứng.

## C. Hệ quả cho design và những gì chưa hoàn tất

Các NFR tạo driver cụ thể: quyền ở cả dữ liệu suy ra; version/dependency/currentness; deadline/idempotency/fallback; admission/cost accounting; purge/restore; schema/reference/semantic validation và measurement. Chưa cần chọn framework, số service, queue, database hay provider để khóa hành vi này. Thiết kế sau phải chứng minh các driver được đáp ứng, không chỉ liệt kê công nghệ.

Các số cần bạn review nhất là W1/W2, 120 giây AI, lifecycle 24 giờ/7 ngày/4 giờ và coverage/ngưỡng AI. Nếu không khả thi khi đo, giữ kết quả lỗi và đổi có lý do qua review; không sửa target sau lưng để demo pass. Provider terms, budget thật, reviewer/participant và nội dung criterion còn thiếu được giữ là nghĩa vụ có điều kiện rõ, không giả là đã có.

Sau khi duyệt RP06, chuyển **RP07: sơ đồ và mô tả đầy đủ use case**, giữ tất cả chức năng đã chốt và các luồng lỗi/thiếu dữ liệu/currentness vừa đặc tả. Không compile LaTeX, không thêm ảnh ngoài trong lượt này.
