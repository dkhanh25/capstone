# TRACEABILITY_AND_CONFLICTS — Ma trận truy vết nội bộ & Danh sách mâu thuẫn

> Kiểm tra **nội tại bên trong thư mục báo cáo (`report/`)** ở baseline `cba5e2d` (Pha 1). **Không** đối chiếu codebase ứng dụng.

---

## 1. Ma trận truy vết chức năng (`FR01–FR16`)

| Mã FR | AC | BR | UC | AD (mục 2.11) | SD phân tích (2.12) | SD thành phần (3.6) | ST (2.13) | DM (2.14) | Ch.3 (ERD/API/UI) | Ch.6 (Kiểm thử) | Ghi chú / Lỗ hổng |
| --- | :---: | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| FR01 | 5 | BR06, BR15 | UC00, UC09 | AD01, AD10, AD11 | SD01, SD10, SD11 | SD01, SD10, SD11 | ST09 | DM01, DM04 | Tài khoản/Export/Xóa | Bao phủ trong 82 AC | Đủ mạch |
| FR02 | 7 | BR05, BR11, BR12, BR16 | UC01, UC06 | AD02, AD07 | SD02, SD07 | SD02, SD07 | ST01 | DM01 | ERD-01, UI (D13/D14/D27/D29) | Bao phủ (FR02/08/09/16) | Cần xác minh nhắc `FR02` tường minh ở Mục 3.2 |
| FR03 | 5 | BR05, BR10, BR13, BR16 | UC01, UC04 | AD02, AD05 | SD02, SD05 | SD02, SD05 | ST06 | DM01 | ERD-01, API/UI | Bao phủ | Đủ mạch |
| FR04 | 6 | BR01, BR03, BR06, BR12, BR15 | UC02, UC09 | AD03, AD04, AD11 | SD03, SD04, SD11 | SD03, SD04, SD11 | ST05, ST09 | DM02, DM04 | ERD-01/02, UI (D15/D16/D30) | Bao phủ | Đủ mạch |
| FR05 | 5 | BR02, BR03, BR04, BR12 | UC03 | AD04 | SD04 | SD04, SD04b, SD04c | ST03, ST04, ST05 | DM02 | ERD-02, UI (D17/D32) | Bao phủ | Đủ mạch |
| FR06 | 6 | BR01–03, BR06–08, BR10, BR12–13 | UC03, UC06 | AD05, AD07 | SD05, SD07 | SD04b/c, SD05, SD07 | ST03, ST04, ST05 | DM02 | ERD-02, API assessment, UI R3 | Bao phủ | Chú ý `FR06` dòng 700 còn trỏ mã `RP05` |
| FR07 | 5 | BR02, BR08, BR11, BR12, BR16 | UC04 | AD05 | SD05 | SD05 | ST05 | DM03 | API priority-plan, UI (D08/D33/M08) | Bao phủ | Đủ mạch |
| FR08 | 6 | BR04, BR07, BR11, BR12, BR16 | UC05, UC06 | AD06, AD07 | SD06, SD07 | SD06, SD07 | ST02, ST03 | DM03 | ERD-03, API priority-plan, UI draft | Bao phủ | Đủ mạch |
| FR09 | 6 | BR03, BR06, BR07, BR09, BR11–13 | UC06 | AD07 | SD07 | SD07 | ST02, ST03, ST05 | DM03 | ERD-03, UI (D18/D19/D34/D35) | Bao phủ | Đủ mạch |
| FR10 | 4 | BR03, BR07, BR11 | UC05, UC06 | AD06, AD07 | SD06, SD07 | SD06, SD07 | *(không gán trực tiếp)* | DM03 | ERD-03, UI (D18/D19) | Bao phủ | `ST` trống (tùy chọn vì feedback là bản ghi bất biến/không vòng đời phức tạp — nên ghi chú rõ) |
| FR11 | 4 | BR01, BR02, BR03, BR07 | UC02, UC06, UC10 | AD03, AD07 | SD03, SD07 | SD03, SD10? (cần rà ở Ch.2/3) | ST09 | DM02 | UI (D23/D31) | Bao phủ | Cần rà đối chiếu `UC10`/`SD03`/`SD10` ở Pha 2 Chương 2–3 |
| FR12 | 5 | BR05, BR10, BR12, BR16 | UC01, UC05, UC11 | AD02, AD06 | SD02, SD06 | SD02, SD06, SD11b? (cần rà) | ST09 | DM01 | UI (D36) | Bao phủ | Cần rà vai trò `SD11b` ở Pha 2 Chương 3 |
| FR13 | 6 | BR09, BR14, BR15 | UC06, UC08a | AD07, AD09 | SD07, SD09 | SD07, SD09 | ST07, ST08 | DM04 | ERD-03, UI (D25/D26) | Bao phủ | Dòng 825 còn trỏ mã `RP06` |
| FR14 | 0 (+3 SC) | BR03, BR06, BR12, BR15 | UC08 *(loại trừ)* | — | — | — | — | — | — | 3 SC kiểm tra ranh giới | **Ngoài phạm vi** (chủ đích) — rà cách giải thích `UC08` vs `UC08a` |
| FR15 | 6 | BR04, BR05, BR10, BR13, BR15 | UC07 | AD08 | SD08 | SD08 | ST06 | DM01 | ERD-01, UI (D20–D22) | Bao phủ | Đủ mạch |
| FR16 | 6 | BR02, BR07, BR09, BR11, BR14, BR16 | UC06 | AD07 | SD07 | SD07 | ST01, ST02, ST07 | DM03 | UI `Hôm nay` | Bao phủ | Đủ mạch |

**Tổng AC chức năng:** `82` (`5+7+5+6+5+6+5+6+6+4+4+5+6+0+6+6 = 82`). Khớp hoàn toàn với con số nêu trong báo cáo.

---

## 2. Ma trận truy vết phi chức năng (`NFR01–NFR09`)

| Mã NFR | AC | Nhóm VQ | Đề cập ở Ch.3 (nhóm/tường minh) | Đề cập ở Ch.6 | Ghi chú |
| --- | :---: | --- | --- | --- | --- |
| NFR01 (Riêng tư & cô lập) | 5 | VQ01 | Có (Ch.3.1, 3.2) | Có | Đủ mạch |
| NFR02 (Truy vết & giải thích) | 4 | VQ02 | Nhắc qua `NFR01/02/04/07` | Có | Nên rà nêu chi tiết `PROV-O` / locator |
| NFR03 (Khôi phục lỗi & giới hạn) | 5 | VQ03 | Có (`NFR03/06`) | Có | Đủ mạch |
| NFR04 (Độ mới & nhất quán) | 4 | VQ04 | Nhắc qua `NFR01/02/04/07` | Có | Đủ mạch |
| NFR05 (Dễ sử dụng & tiếp cận) | 4 | VQ05 | Có (`WCAG 2.2`, Ch.3.5) | Có (Mục 6.5) | Đủ mạch |
| NFR06 (Độ trễ, tải & chi phí) | 5 | VQ06 | Có (`NFR03/06`) | Có | Đủ mạch |
| NFR07 (Export, xóa, backup, restore) | 5 | VQ07 | Nhắc qua `NFR01/02/04/07`, Ch.7 | Có | Đủ mạch |
| NFR08 (Bảo trì hợp đồng) | 4 | VQ08 | Có (`NFR08/09`) | Có | Đủ mạch |
| NFR09 (Chất lượng AI có căn cứ) | 6 | VQ01, VQ09 | Có (`NFR08/09`) | Có (Mục 6.3, 6.4) | Chú ý `VQ01` xuất hiện cùng `VQ09` — cần rà ở Pha 2 Ch.2 |

**Tổng AC phi chức năng:** `42` (`5+4+5+4+4+5+5+4+6 = 42`). Khớp hoàn toàn với con số nêu trong báo cáo.

---

## 3. Kiểm tra đánh số đặc biệt (`UC08a`, `SD04b`, `SD04c`, `SD11b`, `FR14`)

- **`UC08a` vs `UC08`**: `UC08` gắn với `FR14` (import/đồng bộ tự động — ngoài phạm vi), còn `UC08a` là điều khiển và gửi nhắc rà soát (`FR13`). Cần kiểm tra xem báo cáo đã giải thích rõ lý do đánh hậu tố `a` ngay lần đầu nhắc `UC08a` chưa (đưa vào kiểm tra sâu Pha 2 Chương 2).
- **`SD04b`, `SD04c`**: Chỉ có ở Mục 3.6 (`Sequence diagram ở mức thành phần`), không có ở Mục 2.12 (`Sequence diagram ở mức phân tích`). Mục 3.6 đã giải thích (`SD04b` = vòng đời xử lý job dùng chung; `SD04c` = UI đọc/hủy theo mã lượt).
- **`SD11b`**: Có mặt ở Mục 3.6 (`\caption{SD11b...}`), không có ở Mục 2.12 — cần rà ở Pha 2 Chương 3 xem đã giải thích rõ mục đích và truy vết tới `UC`/`FR` nào chưa.

---

## 4. Danh sách mâu thuẫn & điểm cần đối chiếu xuyên chương (Baseline Pha 1)

| Mã | Loại | Vị trí liên quan | Mô tả tóm tắt | Trạng thái |
| --- | --- | --- | --- | --- |
| C01 | Thuật ngữ / viết hoa hàng loạt | Toàn bộ `main.tex` (~152 dòng) | Commit `cba5e2d` thay thế hàng loạt gây viết hoa bất thường giữa câu: `Review` (54), `Inference` (31), `Mapping` (21), `Actor` (20), `Traceability` (11), `Evidence` (8), `Re-entry` (5), `Background` (2). | `[AUTO-FIX]` ở Pha 2 theo từng chương |
| C02 | Mã theo dõi nội bộ `RPxx` trong văn bản | L628 (`RP06`), L700 (`RP05`), L825 (`RP06`), L1018 (`RP05`), L2207 (`RP12`), L2320 (`RP03`, `RP08`), L2341 (`RP14`), L2377 (`RP14`, `RP06`) | 10 vị trí gọi mã làm việc nội bộ (`RP03`–`RP14`) mà người đọc hội đồng không có tài liệu giải thích. | `[CẦN XÁC NHẬN]` trong `REVIEW_OPEN_ITEMS.md` |
| C03 | Không đồng bộ tiêu đề hình vs `\caption` | `AD04` p02 (PDF p.72) & cần rà toàn bộ `AD01–AD11`, `SD`, `ST`, `DM`, `ERD`, `API` | Trong hình `AD04` ghi `"Đối sánh minh chứng và rà soát đề xuất"`, dưới `\caption` ghi `"Mapping minh chứng và Review đề xuất"`. | Kiểm tra trực quan toàn bộ hình ở Pha 2 |
| C04 | Chưa đồng bộ đại từ / trạng thái ở Chương 4 | L2320 (`Ch.4.1`) | Câu `"RP03--RP08 sẽ làm rõ hành vi và acceptance trước khi lựa chọn kiến trúc"` dùng thì tương lai dù Chương 2 đã hoàn tất đặc tả ở cùng báo cáo. | `[CẦN XÁC NHẬN]` trong `REVIEW_OPEN_ITEMS.md` |
| C05 | Chưa đồng bộ đường dẫn & trạng thái `Ch.5` / `Tóm tắt` / `Ch.8` | `Tóm tắt` (PDF p.4), `Ch.5` (L2368), `Ch.8` (L2462–2488) | Tóm tắt nói thiết kế & kế hoạch kiểm thử hoàn tất và hiện thực là trọng tâm tiếp theo; Ch.5 ghi *"Tại lần cập nhật nguồn này, nhóm đang chuẩn bị hiện thực"*; cần kiểm tra xem Ch.8 và `tab:eterate-next-phase` có nhất quán mốc thời gian (15/11/2026–09/01/2027) và trạng thái nộp 21/12/2026 không. | `[CẦN XÁC NHẬN]` trong `REVIEW_OPEN_ITEMS.md` |
| C06 | Thiếu khoảng trắng `~` trước `\citep{}` | L1449 (`AD` intro), L1764 (`SD` intro) | `Visual Paradigm\citep{...}`, `kiến trúc\citep{...}`. | `[AUTO-FIX]` ở Pha 2 Chương 2 |
| C07 | Lỗi z-order đường swimlane trên ảnh vector AD | `AD01 p01` (PDF p.62), `AD04 p02` (PDF p.72) và cần rà các AD khác | Đường dọc chia swimlane cắt nhẹ qua dòng chú thích đáy `Cxx: cùng đường chuyển tiếp...`. | Kiểm tra ở Pha 2 Chương 2; nếu là nguồn `.mjs`/`.py` trong `report/diagrams/` sẽ ghi rõ phương án |
| C08 | Bố cục thưa ở cuối Chương 1 | PDF p.16 (`1.6 Bố cục báo cáo`) | Trang chỉ chiếm ~14.7% chiều cao vì `\clearpage` trước Chương 2. | Ghi nhận (tự nhiên do ngắt chương); cân nhắc trình bày thêm hoặc giữ nguyên |
