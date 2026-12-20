# WORKFLOW_STATE — Trạng thái quy trình tự sửa – tự review

- **Nhánh Git:** `docs/auto-review-fix` (khởi tạo từ `origin/main` = `cba5e2d`)
- **Baseline PDF commit:** `3bba6c0` (`166` trang PDF, `11,807,400` bytes, `0` lỗi, `0` warning, `0` `Overfull \hbox`, `3` `Underfull \hbox`)
- **Final PDF:** `166` trang PDF (`154` trang nội dung), `11,808,078` bytes, **`0` lỗi, `0` warning, `0` `Overfull \hbox`, `0` `??`, `0` tràn lề phải, `0` đè chữ, `0` giãn chữ quá xa, `71/71` trích dẫn khớp 1–1**.
- **Ràng buộc phạm vi:** Chỉ đọc/sửa bên trong `report/` (KHÔNG đụng codebase ứng dụng).

## Tiến độ các pha

- [x] **Pha 0:** Khởi tạo nhánh `docs/auto-review-fix`, baseline PDF & bản đồ `report/` (`3bba6c0`)
- [x] **Pha 1:** Tạo `GLOSSARY_LOCK.md`, `TRACEABILITY_AND_CONFLICTS.md`, `EDIT_CHANGELOG.md`, `REVIEW_OPEN_ITEMS.md` (`cf254a6`)
- [x] **Pha 2 — Phần mở đầu** (`main.tex` L1–L317, PDF p.1–12) — `E001–E007` (`99fcfc0`)
- [x] **Pha 2 — Chương 1: Giới thiệu** (`main.tex` L318–L378, PDF p.13–16) — `E008–E016`, `E021`
- [x] **Pha 2 — Chương 2: Phân tích hệ thống** (`main.tex` L379–L2003, PDF p.17–126) — `E017–E020`, `E022` (123 dòng + 65/65 hình xem bằng mắt qua 11 contact sheet)
- [x] **Pha 2 — Chương 3: Thiết kế hệ thống** (`main.tex` L2004–L2309, PDF p.127–151) — `E023` (35 dòng + toàn bộ ERD/API/Figma/SD01–SD11b xem bằng mắt)
- [x] **Pha 2 — Chương 4: Lựa chọn công nghệ** (`main.tex` L2310–L2359, PDF p.152–154) — `E024` (8 dòng + TikZ `Hình 93` xem bằng mắt)
- [x] **Pha 2 — Chương 5: Hiện thực hệ thống** (`main.tex` L2360–L2373, PDF p.155) — Giữ nguyên nội dung hiện thực (ghi nhận `O09`)
- [x] **Pha 2 — Chương 6: Kế hoạch kiểm thử và đánh giá** (`main.tex` L2374–L2418, PDF p.156–158) — `E025` (7 dòng + TikZ `Hình 94` xem bằng mắt)
- [x] **Pha 2 — Chương 7: Triển khai và vận hành** (`main.tex` L2419–L2459, PDF p.159–160) — `E026` (3 dòng + TikZ `Hình 95` xem bằng mắt & sửa ngắt chữ `Back-ground worker`)
- [x] **Pha 2 — Chương 8: Kết luận và hướng phát triển** (`main.tex` L2460–L2488, PDF p.161) — `E027` (1 dòng; ghi nhận `O11` mốc sprint)
- [x] **Pha 2 — Tài liệu tham khảo** (`main.tex` L2489–L2707, PDF p.162–166) — 71/71 khớp 1–1 (ghi nhận `O19–O21`)
- [x] **Pha 3:** Tự phản biện chéo & hội tụ — kiểm định toàn cục sạch lỗi, sửa tức thì lỗi lặp `(hợp đồng API)`, kiểm tra trực quan `p.4, p.14, p.15, p.72, p.128, p.159, p.166`
- [x] **Pha 4:** Hoàn tất bàn giao đầy đủ 5 tệp + báo cáo tổng kết 5 phần
