# Checklist ký hiệu Chen's Notation (ERD)

## Nguồn tham chiếu đã xác minh
1. **Peter Pin-Shan Chen (1976).** *The Entity-Relationship Model—Toward a Unified View of Data.* *ACM Transactions on Database Systems (TODS)*, Vol. 1, No. 1, pp. 9–36. DOI: `https://doi.org/10.1145/320434.320440`.
2. **Ramez Elmasri & Shamkant B. Navathe.** *Fundamentals of Database Systems* (chuẩn giáo trình CSDL đại học mở rộng ký hiệu Chen cho weak entity, identifying relationship, partial key và total participation bằng đường kép). *(Số ấn bản và số trang cụ thể: `[uncertain]` vì không mở toàn văn sách in trong phiên này.)*

## Bảng checklist ký hiệu bắt buộc

| Khái niệm | Ký hiệu chuẩn Chen's Notation | Áp dụng trong bản vẽ `erd-chen/` |
| --- | --- | --- |
| **Entity (thực thể mạnh)** | Hình chữ nhật viền đơn | Có (`ACCOUNT`, `GOAL`, `CRITERION`, `EVIDENCE`, ...) |
| **Weak entity (thực thể yếu)** | Hình chữ nhật viền kép | Có (`GOAL_REVISION`, `CRITERION_VERSION`, `EVIDENCE_REVISION`, `EVIDENCE_SPAN`, `MAPPING_DECISION`, `ASSESSMENT_SOURCE`, `DELETION_MARKER`, `ACTION_REVISION`, `DELIVERY_ATTEMPT`) |
| **Relationship (quan hệ)** | Hình thoi viền đơn | Có (`OWNS_GOAL`, `GOAL_CRITERION`, `RUN_EVIDENCE`, ...) |
| **Identifying relationship (quan hệ định danh)** | Hình thoi viền kép (nối weak entity với owner entity) | Có (`HAS_GOAL_REV`, `HAS_VERSION`, `HAS_EV_REV`, `HAS_SPAN`, `HAS_DECISION`, `CITES_SOURCE`, `CREATES_MARKER`, `HAS_ACT_REV`, `ATTEMPTS`) |
| **Attribute (thuộc tính)** | Hình bầu dục (oval) nối với entity bằng đường thẳng đơn | Có |
| **Key attribute (thuộc tính khóa chính)** | Tên trong oval được **gạch chân nét liền** | Có (`id` trên các thực thể mạnh) |
| **Partial key của weak entity (khóa riêng phần / discriminator)** | Tên trong oval được **gạch chân nét đứt** | Có (`revisionNo`, `versionNo`, `decisionNo`, `id`, `sourceReferences`, `targetIdentity`) |
| **Multivalued attribute (thuộc tính đa trị)** | Oval viền kép | Không xuất hiện trong Input hiện tại |
| **Derived attribute (thuộc tính dẫn xuất)** | Oval viền nét đứt | Không xuất hiện trong Input hiện tại |
| **Composite attribute (thuộc tính phức hợp)** | Oval cha nối các oval con | Không xuất hiện trong Input hiện tại |
| **Cardinality (lực lượng quan hệ)** | Ghi `1`, `N`, `M` trên đường nối giữa entity và relationship | Có (`1:N`, `M:N`) |
| **Participation (ràng buộc tham gia)** | **Total = đường kép**; **Partial = đường đơn** | Có |
| **ISA / specialization** | Hình tam giác nối thực thể cha với các thực thể con | Không xuất hiện trong Input hiện tại |
| **Cấm lẫn chuẩn khác** | **KHÔNG** dùng crow's foot (`\|<`, `o<`), **KHÔNG** dùng lớp/mũi tên UML (`PK`/`FK` box, `0..*`, `1..*`) | Tuân thủ tuyệt đối |

## Ghi chú kiểm chứng nguồn
- Các ký hiệu **weak entity (chữ nhật kép)**, **identifying relationship (thoi kép)**, **total participation (đường kép)** và **partial key (gạch chân nét đứt)** được xác minh nhất quán theo giáo trình *Fundamentals of Database Systems* (Elmasri & Navathe) dựa trên mô hình ER gốc của Chen (1976).
- Chi tiết kiểu bố cục tên quan hệ (động từ viết hoa/gạch dưới) là quy ước đặt tên kỹ thuật nhằm giữ nhất quán với Input của dự án `[uncertain: không bắt buộc trong bài gốc 1976]`.
