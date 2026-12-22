# Các API chưa viết contract và những điểm cần chốt

Cập nhật 22/12/2026. **Khánh đọc file này sau khi clone và nhắc Nam chốt giúp nhé.** Khi một mục đã chốt: ghi quyết định, viết contract, rồi xóa mục đó khỏi đây.

Căn cứ là phần chữ trên các màn desktop của [Figma Eterate](https://www.figma.com/design/aB2HXvPpQ1vvqmj67JH8pi/Eterate), FR, RP10, bảng trạng thái và sequence. Chưa kiểm tra màn mobile và đường bấm prototype. Độ khớp là ước lượng, và chỉ viết contract khi đạt từ 75%. Các contract đã viết nằm ở [README.md](README.md).

## Cần chốt trước

- [ ] **1. Đăng nhập và phiên** (Nam + Khánh). Chặn 5 API auth và security scheme của mọi contract. Đề xuất: email + mật khẩu, phiên là token ngẫu nhiên trong cookie `HttpOnly`, có chống CSRF.
- [ ] **2. Mapping gắn vào đâu** (Nam + Khánh). UI gắn đoạn trích vào từng điều kiện R1/R2/R3, RP10 gắn vào cả tiêu chí. Đề xuất: gắn theo điều kiện.
- [ ] **3. Một lượt nhận định có nhiều tiêu chí thì trả gì** (Nam + Khánh). Chặn màn Nhận định, thuộc lát cắt đầu tiên. Đề xuất: một nhận định chứa danh sách tiêu chí, mỗi tiêu chí có mức hỗ trợ riêng.
- [ ] **4. Lưu bước là thêm hay thay** (Khánh). D08.19 và D33.08 ghi "Đã thay/cập nhật bước 03", contract UC04 thì thêm bước mới. Đề xuất: giữ contract, sửa UI.
- [ ] **5. Loại minh chứng** (Khánh). UI có "Đoạn mã" và "Tài liệu", FR04 không có hai loại này. Đề xuất: UI dùng danh sách của FR04, hoặc cùng bổ sung loại mới.

## 17 API chưa viết

### Auth: 5 API

`POST /accounts`, `POST /sessions`, `DELETE /sessions/current`, `POST /recoveries`, `POST /recoveries/{id}/confirm`. Độ khớp 40–70%.

- **Vì sao chưa viết:** chưa chốt cơ chế đăng nhập, cách giữ phiên, CSRF và giá trị `WWW-Authenticate`.
- **UI khác docs:** UI đăng nhập bằng email và mã 6 số (D12.01). Form đăng ký chỉ có tên và email, không có chỗ đặt mã (D12.02). Docs cố ý chưa chọn cơ chế nào.
- **Cần làm:** chốt mục 1. Mã 6 số chỉ có một triệu khả năng nên không nên dùng làm mật khẩu. Cần chọn thêm nhà cung cấp email để gửi thư khôi phục.

### Quyết định mapping: 1 API

`POST /mapping-proposals/{id}/decisions`. Độ khớp 55%.

- **Vì sao chưa viết:** chưa rõ đề xuất gắn với điều kiện hay tiêu chí, và chưa có API đọc đề xuất nên UI không có ID để gửi.
- **UI khác docs:** D17.02 cho chọn R1/R3, D32.02 đề xuất cho riêng R1. RP10 chỉ lưu `criterionVersionId`.
- **Cần làm:** chốt mục 2, thêm API đọc đề xuất, viết contract cho lượt chạy `taskKind: mapping`.

### Danh sách nhận định: 1 API

`GET /goals/{id}/assessments`. Độ khớp 65%.

- **Vì sao chưa viết:** RP10 mô tả mỗi nhận định thuộc một tiêu chí, còn contract `assessment` trả một nhận định chung cho nhiều tiêu chí.
- **UI khác docs:** D08.01–03 và D32.15 cần kết quả, lý do, trích dẫn từng điều kiện và phương pháp. RP10 chưa mô tả các trường này.
- **Cần làm:** chốt mục 3. Nên làm sớm nhất vì lát cắt đầu tiên cần đọc R1–R3. Chốt luôn `observed_unmet`: contract UC04 có loại này nhưng RP11 không tạo ra được.

### Tạo action: 1 API

`POST /goals/{id}/actions`. Độ khớp 40%.

- **Vì sao chưa viết:** trùng với `POST /goals/{id}/plan-revisions`, vốn đã cho thêm bước thủ công bằng `priorityId: null`.
- **UI khác docs:** nút "Thêm bước" (D03.05) chỉ cần một API. Form này có việc cần làm và kết quả mong đợi, nhưng contract UC04 bắt buộc thêm điều kiện hoàn thành (`completionCondition`).
- **Cần làm:** đề xuất bỏ API này và bổ sung ô còn thiếu trên UI.

### Ghi kết quả không kèm hoàn thành: 1 API

`POST /actions/{id}/results`. Độ khớp 60%.

- **Vì sao chưa viết:** UI không có thao tác này. Nút "Hoàn thành" đã gửi kết quả qua `transitions`, còn "Lưu nháp" là bản nháp chứ chưa phải kết quả.
- **Cần làm:** quyết định bỏ, hay giữ cho trường hợp ghi kết quả khi chưa xong.

### Phản hồi gợi ý: 1 API

`POST /suggestions/{id}/feedback`. Độ khớp 55%.

- **Vì sao chưa viết:** chưa có API đọc gợi ý nên chưa có ID, và chưa có contract cho lượt chạy tạo gợi ý kế hoạch.
- **UI khác docs:** UI cho sửa lý do và gỡ phản hồi (D34.12–23), FR10-AC02 cũng yêu cầu, nhưng RP10 chỉ có `POST`.
- **Cần làm:** viết contract tạo và đọc gợi ý, rồi thêm sửa/gỡ phản hồi.

### Review, lịch sử, resume: 3 API

`POST /goals/{id}/reviews` (60%), `GET /goals/{id}/history` (45%), `GET /goals/{id}/resume` (50%).

- **Vì sao chưa viết:** resume cần bản nháp nhưng chưa có API lưu nháp. Lịch sử gộp nhiều loại sự kiện mà docs chưa mô tả cấu trúc.
- **UI khác docs:** D19 có "Chưa làm / Bị chặn / Bỏ qua", trở ngại và lý do cho bước tiếp theo. RP10 chỉ có `resultIds`, `obstacles` và `nextChoice`, chưa liệt kê đủ giá trị.
- **Cần làm:** chốt cách lưu nháp, danh sách giá trị của `nextChoice` và các loại sự kiện trong lịch sử. Chốt "Bỏ qua" ở D19 là đổi trạng thái bước hay chỉ ghi vào review.

### Checkpoint trong ứng dụng: 1 API

`GET /checkpoints`. Độ khớp 60%.

- **Vì sao chưa viết:** docs chưa nói checkpoint biến mất khi nào, có gồm lịch sắp tới không và lấy trong khoảng thời gian nào.
- **UI khác docs:** UI dùng dữ liệu này cho chuông thông báo (D01.06) và lịch tuần. Nhãn "Rà soát bước 03" gắn với một bước, còn RP10 chỉ gắn với mục tiêu.
- **Cần làm:** chốt khoảng thời gian, điều kiện biến mất và có lưu bước hay không.

### Xóa dữ liệu: 3 API

`POST /deletion-previews` (60%), `POST /deletion-requests` (65%), `GET /deletion-requests/{id}` (50%).

- **Vì sao chưa viết:** chưa chốt phạm vi được xóa và cách xem trạng thái sau khi xóa tài khoản, vì lúc đó phiên đã bị thu hồi.
- **UI khác docs:** UI có xóa cả mục tiêu (D22.11, D25.01) và tiêu chí cá nhân (D30.07). FR01/FR04 chỉ nói rõ tài khoản và minh chứng. D25.07 có nút "Kiểm tra trạng thái" sau khi đã khóa truy cập.
- **Cần làm:** chốt bốn phạm vi xóa. Chọn cách xem trạng thái sau khi khóa: mã biên nhận riêng, hoặc bỏ nút đó.

## UI có nhưng chưa có endpoint

| Màn hình | Cần endpoint | Ghi chú |
| --- | --- | --- |
| D17, D32.02 | Đọc đề xuất mapping | Cần trước API quyết định mapping |
| D18.07, D35.07 | Đọc gợi ý bước | Cần trước API phản hồi |
| D14.05 | Danh sách tiêu chí cá nhân | Hiện chỉ đọc được phiên bản khi đã biết ID |
| D30.05–06 | Lưu trữ tiêu chí cá nhân | FR12-AC05 yêu cầu |
| D20.01, D26.02 | Đọc bản nháp và lịch sử công bố của catalog | Thiếu thì operator tải lại trang sẽ mất bản nháp đang mở |
| D11.02, D13.07 | Xem và sửa tên hiển thị | Docs chưa nhắc tới hồ sơ |
| D04.02, D24 | Lưu và đọc bản nháp kết quả | FR16-AC02 yêu cầu |
| D33.01–05 | Sắp xếp thứ tự ưu tiên | FR07-AC03 yêu cầu; contract UC04 chỉ giữ một ưu tiên hiện tại |
| D34.02–06 | Tách bước, đổi thứ tự bước | FR08-AC02 yêu cầu |
| D34.12–23 | Sửa và gỡ phản hồi | FR10-AC02 yêu cầu |
| D35.04–05 | So sánh hai lần nhận định | Có thể làm ở UI sau khi có danh sách nhận định |
| D01.05 | Tìm kiếm trong mục tiêu | Docs không có; có thể lọc ở UI |

## Chỗ đã viết contract nhưng UI còn khác

Khi khác nhau, contract theo docs. Cần Khánh xác nhận hoặc sửa UI.

| Contract | UI | Contract đang viết |
| --- | --- | --- |
| [uc05-actions](uc05-actions/README.md) | Mở lại bước thì về "Đang làm" (D34.08) | Về `planned` theo ST02 |
| [uc05-actions](uc05-actions/README.md) | Bỏ qua được bước đang làm (D19.04) | Chỉ bỏ qua từ `planned` theo ST02 |
| [uc02-evidence](uc02-evidence/README.md) | Sửa được loại nguồn (D06.01) | Loại nguồn cố định sau khi tạo |
| [uc02-evidence](uc02-evidence/README.md) | Có nhãn và bộ lọc "Đang dùng" (D05.02) | Chưa có trường này vì chưa rõ định nghĩa |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Chặn điều kiện chưa rõ (D15.02) | Chỉ chặn điều kiện trống |
| [uc11-personal-criteria](uc11-personal-criteria/README.md) | Hiện mã `API-02` | Không trả mã |
| [uc08a-reminders](uc08a-reminders/README.md) | Lời nhắc gắn với bước 03 (D21.01) | Chỉ gắn với mục tiêu |
| [uc07-catalog](uc07-catalog/README.md) | Nhập tên người rà soát (D20.03) | Lấy từ tài khoản đang đăng nhập |

## Giả định nhỏ, chỉ cần xác nhận

- [ ] Thiếu `If-Match` trả `400 invalid_request`.
- [ ] Danh sách nhận `limit` 1–100, mặc định 20.
- [ ] Nội dung minh chứng tối đa 20.000 ký tự.
- [ ] Lỗi `422` có thêm `errors` để UI biết trường nào sai.
- [ ] Xuất dữ liệu được theo một mục tiêu, không chỉ cả tài khoản.
- [ ] Hoàn thành được bước đang `planned` nếu đã làm ở ngoài.
- [ ] Tạo phiên bản mới của tiêu chí cá nhân chưa làm nhận định cũ; chỉ khi mục tiêu chọn phiên bản đó. FR12-AC04 có thể hiểu khác.
