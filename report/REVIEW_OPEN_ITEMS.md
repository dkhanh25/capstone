# REVIEW_OPEN_ITEMS — Các mục `[CẦN XÁC NHẬN]` / `[ĐỀ XUẤT]`

> Danh sách các vấn đề **chưa tự ý sửa/xóa** để tác giả kiểm duyệt trước khi nộp. Sắp xếp theo mức ưu tiên.

---

## 1. Phải làm trước khi nộp

| Mã | File / Dòng / Trang PDF | Nhóm | Mức độ | Công sức | Trích nguyên văn | Vấn đề & Đề xuất |
| --- | --- | --- | --- | :---: | --- | --- |
| O01 | `main.tex:628` (PDF ~p.25) | E | Quan trọng | Nhỏ | `...và thời gian hoàn tất được đặc tả ở RP06.` | Mã theo dõi nội bộ `RP06` không có ý nghĩa với hội đồng. **Đề xuất:** đổi thành `Mục~\ref{sec:quality-requirements}` (hoặc `Mục~\ref{nfr:nfr07}`). |
| O02 | `main.tex:700` (PDF p.28) | E | Quan trọng | Nhỏ | `...rubric/level cụ thể chốt ở RP05.` | Mã nội bộ `RP05`. **Đề xuất:** đổi thành `Mục~\ref{sec:catalog-rubric}`. |
| O03 | `main.tex:825` (PDF ~p.32) | E | Quan trọng | Nhỏ | `...tolerance thời gian, retries và capacity chốt ở RP06.` | Mã nội bộ `RP06` + từ tiếng Anh `tolerance`/`retries`/`capacity`. **Đề xuất:** đổi thành `Mục~\ref{sec:quality-requirements}` (và Việt hóa tự nhiên nếu tác giả đồng ý). |
| O04 | `main.tex:1018` (PDF p.42) | E | Quan trọng | Nhỏ | `...đặc tả RP05...` | Mã nội bộ `RP05`. **Đề xuất:** đổi thành `Mục~\ref{sec:catalog-rubric}`. |
| O05 | `main.tex:2207` (PDF p.142) | E | Quan trọng | Nhỏ | `Prototype Eterate tiếp tục được rà theo RP12.` | Mã nội bộ `RP12`. **Đề xuất:** đổi thành `Mục~\ref{sec:eterate-ui}` (hoặc bỏ ghi chú quá trình làm việc nội bộ). |
| O06 | `main.tex:2320` (PDF p.152) | E | Quan trọng | Nhỏ | `RP03--RP08 sẽ làm rõ hành vi và acceptance trước khi lựa chọn kiến trúc...` | Vừa chứa 2 mã nội bộ `RP03`, `RP08`, vừa dùng thì tương lai dù Chương 2 đã hoàn tất đặc tả. **Đề xuất:** viết lại ở thì quá khứ/hiện tại trỏ `Chương~\ref{sec:requirements}`. |
| O07 | `main.tex:2341` (PDF p.153) | E | Quan trọng | Nhỏ | `...sau đánh giá RP14 trên cùng bộ ca và rubric.` | Mã nội bộ `RP14`. **Đề xuất:** đổi thành `theo kế hoạch đánh giá ở Chương~\ref{sec:evaluation}`. |
| O08 | `main.tex:2377` (PDF p.156) | E | Quan trọng | Nhỏ | `Kế hoạch RP14 bao phủ 82 AC chức năng và 42 AC chất lượng. ... Ngưỡng RP06 được giữ làm mốc.` | Chứa 2 mã nội bộ `RP14` và `RP06`. **Đề xuất:** đổi thành `Kế hoạch kiểm thử bao phủ...` và `Các ngưỡng ở Mục~\ref{sec:quality-requirements} được giữ làm mốc.` |
| O09 | `main.tex:267` (PDF p.4), `main.tex:2368` (PDF ~p.155), `main.tex:2462–2488` | E | Nghiêm trọng | Vừa | `Ch.5`: *"Tại lần cập nhật nguồn này, nhóm đang chuẩn bị hiện thực."* vs `Ch.8` / `Tóm tắt` | Cần tác giả thống nhất một thông điệp trạng thái duy nhất (hiện đang ghi chuẩn bị hiện thực, và cụm `"Tại lần cập nhật nguồn này"` nghe giống ghi chú biên tập nội bộ hơn là văn phong luận văn) trước khi nộp. |

---

## 2. Nên làm

| Mã | File / Dòng / Trang PDF | Nhóm | Mức độ | Công sức | Trích nguyên văn | Vấn đề & Đề xuất |
| --- | --- | --- | --- | :---: | --- | --- |
| O10 | `main.tex:1448–1760` (PDF p.62+) | B / C | Quan trọng | Vừa | Caption `AD04` p02: `AD04 – Mapping minh chứng và Review đề xuất` vs hình: `AD04 — Đối sánh minh chứng và rà soát đề xuất` | Sẽ rà đầy đủ ở Pha 2 Chương 2; cần tác giả chốt chọn cách gọi trong caption khớp tuyệt đối với tiêu đề bên trong hình vector. |
| O11 | `main.tex:2467–2480` (Ch.8) | E | Vừa | Nhỏ | Bảng `tab:eterate-next-phase` (mốc `15/11/2026–09/01/2027`) | Kiểm tra lại mốc sprint 3 (`13/12–26/12/2026`) và sprint 4 (`27/12/2026–09/01/2027`) có khớp với lịch nộp 21/12/2026 và bảo vệ 05/01/2027 không. |

---

## 3. Làm nếu còn thời gian

| Mã | File / Dòng / Trang PDF | Nhóm | Mức độ | Công sức | Trích nguyên văn | Vấn đề & Đề xuất |
| --- | --- | --- | --- | :---: | --- | --- |
| O12 | `report/images/rp08/ad01-activity-p01.pdf` (và các AD khác) | C | Nhẹ | Vừa | Đường dọc swimlane cắt nhẹ chữ `phần` / `đường` ở dòng chú thích đáy `Cxx:...` | Có thể thêm nền trắng (`rect fill="#fff"`) dưới dòng chú thích đáy trong `report/diagrams/rp08/activity.mjs` và xuất lại PDF vector nếu muốn hình hoàn hảo tuyệt đối. |
| O13 | `main.tex:375` (PDF p.16) | C | Nhẹ | Nhỏ | Trang PDF 16 chỉ chứa `1.6 Bố cục báo cáo` (~14.7% chiều cao trang) | Do `\clearpage` trước Chương 2. Có thể giữ nguyên (bình thường theo mẫu ngắt chương) hoặc gộp nhẹ khoảng cách ở Chương 1 nếu muốn Chương 1 gói gọn đúng 3 trang. |
| O14 | `main.tex:1619–1628` (PDF p.82, `Hình 26: AD06 p5/5`) | C | Vừa | Nhỏ | `AD06` phần 5/5 chỉ có 1 vòng nối `C26 → ●` | Lãng phí trọn 1 trang A4 chỉ cho 1 ký hiệu kết thúc. **Đề xuất:** gộp ký hiệu kết thúc vào `ad06-activity-p04` và xuất lại bộ `AD06` thành 4 phần. |
| O15 | `SD04–SD07, SD09, SD11` (PDF p.103–110), `ST02` (p.113), `DM02–DM03` (p.123–124) | C | Vừa | Vừa | Các ảnh tĩnh PNG dọc/rộng bị thu nhỏ khi đặt vừa trang A4 đứng khiến chữ khá nhỏ khi in | **Đề xuất:** chuyển sang trang ngang (`landscape` từ `pdflscape`) hoặc tách 2 phần/xuất vector PDF để đọc rõ khi in nộp hội đồng. |
| O16 | `ST03` (PDF p.114) vs `NFR03-AC02` | B / F | Nhẹ | Nhỏ | Sơ đồ `ST03` ghi `canceled` (1 chữ `l`) trong khi văn bản AC ghi `cancelled` (2 chữ `l`) | **Đề xuất:** thống nhất 1 chính tả (`cancelled` hoặc `canceled`) giữa nguồn DOT/PNG và văn bản đặc tả. |
| O17 | `main.tex:1081–1340` (`UC08a`) | E / F | Vừa | Nhỏ | `UC08a` nhảy từ `UC07` sang `UC08a` (không có mục `UC08` vì `FR14` bị loại trừ) | **Đề xuất:** thêm 1 câu chú thích ngắn ngay đầu mục `UC08a` hoặc bảng tổng hợp UC giải thích `UC08` đã dành cho `FR14` (ngoài phạm vi) nên nhắc rà soát được đánh mã `UC08a`. |
| O18 | `main.tex:2203–2209` vs `L2305` (PDF p.151) | E / F | Vừa | Nhỏ | `SD11b -- Khôi phục trước khi mở ứng dụng (UC09, NFR07)` xuất hiện ở cuối Mục 3.6 nhưng chưa có câu giới thiệu trong phần mở đầu `L2203–2209` | **Đề xuất:** bổ sung 1–2 câu giải thích mục đích `SD11b` (tách riêng nhánh khôi phục dữ liệu sau backup & áp lại dấu xóa trước khi mở ứng dụng) và liên kết tới Chương 7. |
| O19 | `main.tex:2496,2536,2554,2581,2584,2587` (Tài liệu tham khảo) | D | Vừa | Nhỏ | Thiếu tên tắt (initials) tác giả theo chuẩn APA ở các mục `Brooker. (2019)`, `Nielsen. (2001)`, `Nielsen. (n.d.)`, `Fielding et al. (2022)`, `Jones et al. (2016)`, `Nottingham et al. (2023)` | Không tự bịa thông tin tác giả. **Đề xuất:** bổ sung initials chính xác từ nguồn gốc (ví dụ `Brooker, M.`, `Nielsen, J.`, `Fielding, R., et al.`) khi rà cuối. |
| O20 | `main.tex:2493–2695` (Tài liệu tham khảo `n.d.`) | D | Nhẹ | Vừa | Phần lớn tài liệu web `n.d.` chưa ghi ngày truy cập (trừ `Autio, C., et al.` ghi `12/12/2026`) | **Đề xuất:** bổ sung ngày truy cập thực tế (nếu quy định học phần yêu cầu theo APA 7). |
| O21 | `main.tex:2553,2625` (Tài liệu tham khảo) | D | Nhẹ | Nhỏ | Trích dẫn `PostgreSQL 19 Documentation` — kiểm tra lại phiên bản tài liệu chính thức thực sự đã tham khảo (hoặc dùng đường dẫn `/current/` như các mục `pg_dump`/`SELECT` liền kề). | Xác minh thủ công trên nguồn gốc (không tự đổi phiên bản URL). |
