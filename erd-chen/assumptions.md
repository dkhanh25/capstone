# Giả định mô hình hóa (`assumptions.md`)

1. **Nguồn Input sử dụng:**
   - Trong yêu cầu người dùng còn nguyên placeholder `[DÁN MÔ TẢ NGHIỆP VỤ HOẶC SCHEMA...]`. Dựa trên ngữ cảnh liền kề ngay trước đó (*"Đọc qua ERD hiện tại trong report giúp tôi. Bạn có dựng được ERD theo phong cách Chen's Notation không?"*), Input được trích **chính xác 100%** từ 3 hình ERD hiện có của dự án:
     - `report/images/rp10/erd-01.png` (`ERD 01 — Mục tiêu, minh chứng và tiêu chí`)
     - `report/images/rp10/erd-02.png` (`ERD 02 — Lượt suy luận và căn cứ đánh giá`)
     - `report/images/rp10/erd-03.png` (`ERD 03 — Kế hoạch, rà soát và vòng đời`)
   - **Không thêm bất kỳ entity hay attribute nào ngoài 3 hình trên.** (Ví dụ: không tự thêm `ASSESSMENT_DISPUTE`, `JOB` hay `PRIORITY_SELECTION` vào bộ Chen này để bảo đảm nghiêm ngặt quy tắc *NEVER thêm entity/attribute ngoài Input*.)

2. **Chuẩn hóa từ lược đồ quan hệ sang Chen's Notation:**
   - Các cột khóa ngoại (`FK ownerId`, `FK goalId`, `FK evidenceId`, `FK criterionId`, `FK runId`, `FK proposalId`, `FK assessmentId`, `FK actionId`, `FK reminderId`, `FK deliveryId`, `FK goalRevisionId`, `FK evidenceRevisionId`, `FK criterionVersionId`, `FK planRevisionId`, `FK actionRevisionId`) **không vẽ thành oval** trên Chen's ERD vì trong mô hình khái niệm Chen, liên kết khóa ngoại được biểu diễn trực tiếp bằng **hình thoi quan hệ** kèm cardinality và participation.
   - Các bảng nối thuần `M:N` (`GOAL_CRITERION`, `RUN_EVIDENCE`, `RUN_CRITERION`, `PLAN_ACTION`) được chuyển thành **hình thoi quan hệ `M:N`** thay vì vẽ hộp entity trung gian.

3. **Xác định Weak Entity, Identifying Relationship & Partial Key `[assumption]`:**
   - Dựa trên phụ thuộc tồn tại/định danh trong 3 hình Input:
     - `ERD 01`: `GOAL_REVISION` (partial key `revisionNo`), `CRITERION_VERSION` (partial key `versionNo`), `EVIDENCE_REVISION` (partial key `revisionNo`), `EVIDENCE_SPAN` (partial key `id`).
     - `ERD 02`: `MAPPING_DECISION` (partial key `decisionNo`), `ASSESSMENT_SOURCE` (không có cột `id` riêng trong Input → dùng `sourceReferences` làm partial key gạch chân nét đứt).
     - `ERD 03`: `DELETION_MARKER` (không có cột `id` riêng trong Input → dùng `targetIdentity` làm partial key gạch chân nét đứt), `ACTION_REVISION` (partial key `revisionNo`), `DELIVERY_ATTEMPT` (partial key `id`).
   - Tại `ERD 02`, các thực thể tham chiếu từ `ERD 01` (`GOAL_REVISION`, `EVIDENCE_REVISION`, `CRITERION_VERSION`) được vẽ dạng **hình chữ nhật đơn** với thuộc tính khóa `id` gạch chân nét liền (theo đúng Input `erd-02.png` nơi chúng đóng vai trò điểm neo tham chiếu `PK id`).

4. **Quan hệ phụ của `MAPPING_PROPOSAL` trong `erd-02.png`:**
   - Trong ảnh `erd-02.png`, hộp `MAPPING_PROPOSAL` liệt kê dòng `FK runId, criterionVersionId`, nhưng **không có đường nối trực quan** tới `CRITERION_VERSION` (chỉ có 8 đường nối được vẽ trên ảnh). Để bám sát Input và tránh đường nối cắt chéo dày đặc, bản vẽ giữ đúng 8 quan hệ trực quan trong `erd-02.png` và ghi nhận chú thích giả định này.

5. **Tách thuộc tính gộp trên 1 dòng trong Input:**
   - Ở các hình Input có vài dòng ghi hai tên trên cùng một dòng (ví dụ `versionNo, status`; `state, deadlineAt`; `support, currentness`; `scheduleVersion, dueAt`; `dueAt, channel, state`; `state, expiresAt`; `decisionNo, choice`). Khi chuyển sang Chen's Notation, mỗi thuộc tính nguyên tử được vẽ thành **một oval riêng** — **không đổi tên, không thêm, không bớt thuộc tính**.
