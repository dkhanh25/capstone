---
type: "Requirements Review"
title: "RP03 — Stakeholder, actor, quyền và quy tắc nghiệp vụ"
description: "Bản pair review xác định ai làm gì, dữ liệu mang ý nghĩa gì và điều gì phải nhất quán trước FR/NFR."
tags: ["report", "requirements", "RP03"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-12-09T16:55:09Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "reviewed"
x-evidence-state: "mixed"
sources: [{"id": "D19", "resource": "/docs/decisions/d19.md", "title": "Explicit RP03 approval"}, {"id": "D18", "resource": "/docs/decisions/d18.md", "title": "RP02/hướng B duyệt; hồ sơ phải đầy đủ"}, {"id": "DOMAIN", "resource": "/docs/domain/behavior-contracts.md", "title": "Canonical actor, term and business-rule proposal"}, {"id": "RP03R", "resource": "/docs/references/rp03-domain-and-authorization-evidence.md", "title": "External foundations and limits"}]
---

# RP03 — Stakeholder, actor, quyền và quy tắc nghiệp vụ

**Trạng thái:** RP03 được người dùng duyệt ngày 09/12/2026 theo [D19](../../docs/decisions/d19.md). Actor/quyền, thuật ngữ, rule và lifecycle khái niệm là cơ sở cho RP04. Những lựa chọn còn mở vẫn giữ đúng milestone; chưa có implementation hoặc kết quả kiểm chứng thực nghiệm.

## 1. Ai liên quan, ai trực tiếp tương tác?

| Nhóm | Mối quan tâm | Vai trò hệ thống đã duyệt ở RP03 |
| --- | --- | --- |
| Người phát triển kỹ năng SWE | Mục tiêu, việc vừa sức, căn cứ, kết quả và quyền kiểm soát | A01 — Người dùng, actor chính |
| Người duy trì tiêu chí/nguồn | Chất lượng nội dung, nhãn mức, cập nhật catalog | A02 — Vận hành catalog, không đồng nghĩa admin toàn quyền |
| Nhóm phát triển/vận hành | Chất lượng phần mềm, lỗi và khả năng kiểm chứng | Stakeholder, không mặc định quyền đọc hồ sơ riêng |
| Giảng viên/người đánh giá | Tính đầy đủ và căn cứ học thuật | Stakeholder, không tự thêm tài khoản mentor/giảng viên |
| Dịch vụ mô hình | Nhận input được ứng dụng chuẩn bị, trả gợi ý | A03 — Hệ thống hỗ trợ bên ngoài, không quyết định năng lực |
| Dịch vụ gửi nhắc | Chuyển thông báo theo lựa chọn user | A04 — Có điều kiện nếu kênh chọn cần dịch vụ ngoài |

Actor là vai trò tương tác với hệ thống; một người có thể mang nhiều vai trò. Tham khảo [Eclipse UML2 Actor](https://download.eclipse.org/modeling/mdt/uml2/javadoc/5.5.0/org/eclipse/uml2/uml/Actor.html). Danh sách là lựa chọn nghiệp vụ đề xuất. Scheduler trong hệ thống không tự là actor; mentor/connector và truy cập ẩn danh cần quyết định ở RP04.

## 2. Quyền quan trọng cần chốt

| Thao tác | A01 người dùng | A02 catalog | Model / gửi nhắc |
| --- | --- | --- | --- |
| Hồ sơ, evidence, plan, result | Chỉ dữ liệu của mình | Không có quyền do vai trò catalog | Model chỉ nhận input của lần xử lý được phép; dịch vụ gửi không nhận evidence/assessment |
| Chấp nhận/sửa/từ chối gợi ý | Chủ hồ sơ quyết định | Không sửa thay user | Chỉ đề xuất/trạng thái dịch vụ |
| Catalog | Xem/chọn nội dung đã publish | Soạn, rà soát, publish/retire theo workflow | Không tự publish/sửa catalog |
| Nhắc review | Bật/tắt/hoãn/tạm dừng của mình | Không tự bật cho user | Chỉ thực hiện phần ứng dụng giao |
| Export/xóa tài khoản | Yêu cầu của chủ dữ liệu | Không export hàng loạt hồ sơ riêng | Không có quyền vòng đời tài khoản |

Nguyên tắc tối thiểu quyền và kiểm tra mỗi yêu cầu dựa trên [OWASP Authorization](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html). Ma trận cụ thể do nhóm đề xuất, chưa chọn RBAC/ABAC. Giới hạn của ứng dụng không tự chứng minh provider không lưu dữ liệu; cần kiểm tra khi chọn dịch vụ.

## 3. Những thuật ngữ không dùng lẫn nhau

| Thuật ngữ | Ý nghĩa làm việc |
| --- | --- |
| Goal / context | Kết quả phát triển muốn hướng tới / thời gian, ưu tiên, trở ngại user khai báo và sửa được |
| Competency / criterion | Nhóm kỹ năng / điều kiện quan sát cụ thể; không tự là chuẩn pass nghề nghiệp |
| Catalog version | Bộ tiêu chí có nguồn và cách tổng hợp/gán mức; thay đổi có phiên bản |
| Evidence revision | Kinh nghiệm/đoạn trích/artifact với nguồn, đóng góp, phiên bản; link chưa có nghĩa đã đọc nội dung |
| Mapping | Liên hệ tiêu chí–đoạn căn cứ; chấp nhận mapping không có nghĩa đã chứng minh mastery |
| Assessment / gap | Diễn giải có giới hạn theo input/phương pháp / phần thiếu hoặc chưa rõ so với mục tiêu |
| Action / result | Việc sẽ làm có đầu ra kỳ vọng / kết quả user khai hoặc cung cấp sau khi làm |
| Review / usefulness feedback | Xem result/context để quyết định bước tiếp / đánh giá gợi ý có hữu ích không |
| Support / currentness | Dữ liệu hỗ trợ đến đâu / kết quả còn phù hợp input hiện tại không; hai chiều riêng |

[W3C PROV-O](https://www.w3.org/TR/prov-o/), mục 3.1, cung cấp cơ sở tách dữ liệu, hoạt động tạo ra nó và attribution. Không mặc định cần RDF, ontology hay knowledge graph. Mã T01–T14 và định nghĩa tiếng Anh ở [domain contract](../../docs/domain/behavior-contracts.md).

## 4. Quy tắc nghiệp vụ đã duyệt ở RP03

Giữ BR01–BR10 để không đứt truy vết nhưng bỏ giới hạn scope cũ; thêm BR11–BR16. Các quy tắc RP03 đã được duyệt; AC chi tiết tiếp tục được đặc tả ở RP04–RP06.

| Nhóm | Điều phải bảo đảm | Mã |
| --- | --- | --- |
| Căn cứ | Tên công nghệ không chứng minh năng lực; thiếu dữ liệu là chưa biết; AI, tự khai, correction và artifact có attribution riêng | BR01–BR03 |
| Ranh giới quyết định | LLM không tự đổi quyền/catalog/lifecycle; mục tiêu cá nhân không sửa chuẩn chung | BR04–BR05 |
| Lịch sử và progress | Ghim input/phương pháp; hoàn thành việc, độ phủ evidence và nhận định kỹ năng khác nhau; không chứng nhận tuyển dụng | BR06–BR08 |
| Giới hạn suy luận | Login/vắng mặt không đổi năng lực; nhãn mức do nguồn hay nhóm phải rõ | BR09–BR10 |
| Cá nhân hóa | User sửa context/plan và thấy lý do thay đổi; đánh dấu cũ phần phụ thuộc bị ảnh hưởng; output muộn không ghi đè | BR11–BR12 |
| Catalog/so sánh | Dùng bản publish; đổi tiêu chí/phương pháp là diễn giải lại, không tự là tiến bộ | BR13 |
| Nhắc và quyền | Theo lựa chọn chủ hồ sơ, không tạo nợ task; quyền catalog không mở hồ sơ riêng | BR14–BR15 |
| Ngoài dữ liệu hỗ trợ | Báo giới hạn; có thể lập plan thủ công nhưng không bịa tiêu chí/nhận định có nguồn | BR16 |

[Ledger RP03](../../docs/references/rp03-domain-and-authorization-evidence.md) ghi căn cứ và giới hạn. Các rule học tập không được OWASP/PROV chứng minh hiệu quả chỉ vì có citation.

## 5. Khi dữ liệu hoặc hoàn cảnh đổi

| Sự kiện | Hành vi cần đặc tả | Điều tránh suy diễn |
| --- | --- | --- |
| Thời gian khả dụng giảm | Sửa/thu nhỏ/đổi/hoãn plan theo user | Không tự làm cũ mọi nhận định kỹ năng |
| Sửa goal/evidence/mapping | Xác định output/plan chịu ảnh hưởng, hiển thị độ mới | Không mặc định thay đổi là học tốt hơn |
| Xóa evidence | Ngừng dùng nội dung, xử lý output phụ thuộc và lịch sử theo rule | Không phục hồi trích đoạn chỉ để giữ snapshot |
| Hoàn thành action | Ghi result/review, có thể có evidence mới | Không nâng level từ nút hoàn thành |
| Đổi catalog/phương pháp | Ghim phiên bản, nêu giới hạn so sánh | Không coi chênh lệch phương pháp là skill gain |
| AI lỗi/timeout hoặc chưa đủ dữ liệu | Tách lỗi xử lý với kết quả hợp lệ “chưa đủ”; giữ input và đường thủ công | Không bịa output |
| Quay lại sau gián đoạn | Mở context đã lưu, xác nhận thay đổi, chọn bước khả thi | Không suy ra không học bên ngoài |

Lifecycle đề xuất: goal active/paused/closed; action planned/in_progress/blocked/completed/skipped/paused; run pending/succeeded/failed/canceled; assessment có support và currentness riêng. Transition, số goal, retention và cadence chốt thành FR/NFR/UC sau; không nhập lại con số cũ.

## 6. Diagram và cam kết hoàn thiện hồ sơ

Lượt này thêm sơ đồ ngữ cảnh actor–hệ thống bằng TikZ trong main.tex, chưa phải UC đầy đủ hay kiến trúc. Không có ảnh ngoài cần upload. [Sổ độ đầy đủ](../../docs/project/report-completeness.md) theo dõi UC, activity, sequence, domain/class, state, architecture, ERD/data dictionary, inference, API, UI và test/deployment design.

Mỗi chức năng team chốt phải nối requirement → hành vi/diagram phù hợp → design → cách kiểm chứng. Tài liệu và implementation có trạng thái riêng. Không cần mọi diagram cho mọi CRUD; phải đủ cho hành vi quan trọng và mạch nghiệp vụ/thiết kế theo mẫu.

## 7. Review hoàn tất — bước tiếp theo RP04

Người dùng duyệt toàn bộ RP03 theo D19. RP04 sẽ disposition toàn bộ FR01–FR16 và viết điều kiện nghiệm thu bằng actor/rule/term đã chốt. Mentor/connector, kênh nhắc, số mục tiêu, catalog, transition chi tiết và ngưỡng chất lượng vẫn là các quyết định còn mở như đã nêu; không tự duyệt lại constraint lịch sử.
