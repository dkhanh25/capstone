---
type: "Source Extract"
title: "Bản trích xuất văn bản nguồn"
description: "Bản trích xuất văn bản nguồn."
tags: ["sources"]
status: "draft"
generated: {"by": "codex/gpt-6", "at": "2026-10-18T12:46:17Z"}
x-language: "vi"
x-owners: ["unassigned"]
x-review-state: "pending"
x-evidence-state: "historical"
resource: "/report/sources/originals/[HK261-262] Kick-off meeting.docx"
---

# Bản trích xuất văn bản nguồn

Nguồn: `[HK261-262] Kick-off meeting.docx`. Nhãn P là vị trí đoạn trong XML, không phải số trang. Bảng được ghi riêng; bố cục, hình, bình luận và lịch sử chỉnh sửa chưa được khôi phục.

P0001: Kick-off Meeting

P0002: Đồ án Chuyên ngành & Đồ án Tốt nghiệp

P0003: Đề tài dự kiến

P0004: Tiếng Việt

P0005: Khung hệ thống hỗ trợ tư duy phản tỉnh cá nhân dựa trên phân tích ngữ nghĩa và kiến trúc hướng sự kiện.

P0006: Tiếng Anh

P0007: Semantic-driven Personal Retrospective Platform using Event-Driven Architecture

P0009: 1. Giới thiệu nhóm

P0010: Trần Võ Đại Khánh

P0011: Fresher Software Engineer tại NAB Innovation Centre Vietnam

P0012: Tham gia phát triển phần mềm trong lĩnh vực Banking

P0013: Quan tâm đến Software Engineering, Backend Architecture, SDLC và Cloud

P0015: Phạm Hoàng Nam

P0016: Backend Engineer Intern tại FPT Software

P0017: Chủ yếu làm việc với Backend Development và System Design

P0019: Kinh nghiệm

P0020: Hai thành viên đã cùng thực hiện nhiều bài tập lớn và đồ án.

P0021: Gần đây nhất:

P0022: Đồ án Tổng hợp

P0023: Đồ án Đa ngành

P0024: đều đạt kết quả từ 9.0 trở lên.

P0025: Nhóm đã có quy trình làm việc tương đối ổn định và mong muốn xây dựng một sản phẩm có chất lượng ở mức production-ready.

P0027: 2. Background

P0028: Trong quá trình học tập và làm việc, nhóm nhận thấy việc nhìn lại các quyết định (Retrospective) là một hoạt động cực kỳ quan trọng.

P0029: Tuy nhiên hiện nay:

P0030: mọi người chủ yếu ghi chép bằng Notion

P0031: Journal

P0032: Evernote

P0033: Obsidian

P0034: hoặc đơn giản là không ghi chép.

P0035: Các dữ liệu này đều là unstructured text.

P0036: Sau vài tháng, gần như không thể:

P0037: tìm lại nguyên nhân thất bại

P0038: nhận ra mình đang lặp lại sai lầm nào

P0039: phát hiện các pattern trong tư duy

P0040: Việc retrospective hiện tại phụ thuộc gần như hoàn toàn vào trí nhớ.

P0042: 3. Problem Statement

P0043: Nhóm mong muốn giải quyết ba vấn đề chính.

P0044: Problem 1

P0045: Retrospective diễn ra rất cảm tính.

P0046: Mỗi lần ghi chép một kiểu.

P0047: Không có cấu trúc.

P0049: Problem 2

P0050: Không thể tìm ra các pattern.

P0051: Ví dụ:

P0052: luôn đánh giá thấp thời gian

P0053: luôn overcommit

P0054: luôn bỏ qua constraint

P0055: Mặc dù đã xảy ra rất nhiều lần.

P0057: Problem 3

P0058: Các ứng dụng hiện tại chỉ lưu dữ liệu.

P0059: Chúng không thực sự hỗ trợ người dùng tự nhìn lại bản thân.

P0061: 4. Motivation

P0062: Mục tiêu của nhóm không phải là xây dựng thêm một ứng dụng Note.

P0063: Điều nhóm muốn xây dựng là một Personal Knowledge System có khả năng:

P0064: lưu trữ

P0065: phân tích

P0066: tổng hợp

P0067: phản hồi

P0068: để hỗ trợ quá trình self-reflection của người dùng.

P0069: AI chỉ đóng vai trò hỗ trợ việc phân tích dữ liệu.

P0070: Giá trị chính của đề tài nằm ở việc thiết kế và xây dựng toàn bộ hệ thống phần mềm.

P0072: 5. Proposed Solution

P0073: Nhóm đề xuất xây dựng một nền tảng gồm ba thành phần chính.

P0074: Structured Retrospective

P0075: Thay vì ghi tự do.

P0076: Người dùng sẽ được hướng dẫn theo một template.

P0077: Ví dụ

P0078: Context

P0079: Goal

P0080: Constraints

P0081: Decision

P0082: Expected Outcome

P0083: Actual Outcome

P0084: Lessons Learned

P0085: Nhờ vậy dữ liệu trở thành computable data thay vì text thuần.

P0087: Semantic Analysis

P0088: Sau khi dữ liệu được lưu.

P0089: Hệ thống sẽ:

P0090: sinh vector embedding

P0091: gom cụm các retrospective tương tự

P0092: phát hiện các pattern thất bại

P0093: hỗ trợ semantic search

P0094: Ví dụ:

P0095: "Sếp giao nhiều việc"

P0096: và

P0097: "Ôm quá nhiều task"

P0098: có thể được nhận diện là cùng một pattern.

P0100: Continuous Review

P0101: Hệ thống chủ động nhắc người dùng review lại sau:

P0102: 1 tuần

P0103: 1 tháng

P0104: 3 tháng

P0105: để đánh giá:

P0106: quyết định đó đúng hay sai

P0107: có bài học nào mới không

P0108: suy nghĩ của mình đã thay đổi chưa

P0110: 6. High-level Architecture (Sơ bộ)

P0111: Hiện tại nhóm đang hình dung hệ thống gồm các module sau.

P0112: Frontend

P0114: ↓

P0116: REST API

P0118: ↓

P0120: Core Business Service

P0122: ↓

P0124: PostgreSQL

P0126: ↓

P0128: Event Bus

P0130: ↓

P0132: Analytics Worker

P0134: ↓

P0136: Dashboard

P0138: Các thành phần mở rộng:

P0139: Semantic Analysis Engine

P0140: Vector Database

P0141: Scheduler Service

P0142: Notification Service

P0143: Kiến trúc hiện tại mới là định hướng ban đầu và rất mong nhận được góp ý từ thầy.

P0145: 7. Scope

P0146: In Scope

P0147: Authentication

P0148: Retrospective Management

P0149: Structured Template

P0150: Reminder & Review Cycle

P0151: Semantic Analysis

P0152: Dashboard

P0153: Basic Analytics

P0154: Cloud Deployment

P0155: CI/CD

P0156: Docker

P0158: Out of Scope

P0159: Chatbot

P0160: AI Coach

P0161: Large Language Model Training

P0162: Social Network

P0163: Team Collaboration

P0164: Enterprise Knowledge Management

P0165: Nhóm mong muốn tập trung vào một hệ thống dành cho cá nhân, tránh mở rộng quá sớm.

P0167: 8. Tentative Features

P0168: Core Features

P0169: Đăng nhập

P0170: Quản lý Retrospective

P0171: Dynamic Template

P0172: Reminder

P0173: Review Workflow

P0174: Dashboard

P0176: Intelligent Features

P0177: Semantic Search

P0178: Pattern Detection

P0179: Failure Clustering

P0180: Trend Analytics

P0182: Engineering Features

P0183: Modular Architecture

P0184: Event-driven Processing

P0185: CQRS cho Dashboard

P0186: Docker

P0187: CI/CD

P0188: Cloud Deployment

P0190: 9. Những điểm nhóm còn băn khoăn

P0191: Đây cũng là những nội dung nhóm mong muốn được thầy góp ý.

P0192: Về bài toán

P0193: Bài toán này có đủ tính nghiên cứu cho đồ án tốt nghiệp không?

P0194: Mức độ mới của đề tài đã phù hợp chưa?

P0196: Về phạm vi

P0197: Scope hiện tại có quá lớn không?

P0198: Nên bỏ bớt phần nào?

P0199: Có nên giữ Event-driven Architecture và CQRS ngay từ đầu không?

P0201: Về AI

P0202: AI nên dừng ở mức Semantic Search hay nên mở rộng thêm?

P0203: Có nên sử dụng mô hình local hay API ngoài?

P0205: Về kỹ thuật

P0206: Kiến trúc hiện tại đã phù hợp với quy mô đồ án chưa?

P0207: Có hướng triển khai nào phù hợp hơn với mục tiêu Software Engineering?

P0209: Về đánh giá

P0210: Thầy mong muốn đồ án nhấn mạnh vào nghiên cứu hay xây dựng sản phẩm?

P0211: Hội đồng thường đánh giá cao những khía cạnh nào?

P0213: 10. Kế hoạch thực hiện dự kiến

P0214: Giai đoạn 1 – Đồ án Chuyên ngành

P0215: Mục tiêu

P0216: Hoàn thiện nền tảng phần mềm.

P0217: Bao gồm:

P0218: System Design

P0219: Database Design

P0220: Authentication

P0221: Core API

P0222: Frontend

P0223: Scheduler

P0224: Workflow

P0225: Basic Dashboard

P0226: Output:

P0227: Một hệ thống hoàn chỉnh có thể sử dụng được.

P0229: Giai đoạn 2 – Đồ án Tốt nghiệp

P0230: Mục tiêu

P0231: Nâng cấp hệ thống theo hướng Software Engineering.

P0232: Bao gồm:

P0233: Semantic Analysis

P0234: Vector Database

P0235: Event-driven Architecture

P0236: CQRS

P0237: Docker

P0238: CI/CD

P0239: Cloud Deployment

P0240: Performance Optimization

P0241: Output:

P0242: Một hệ thống có kiến trúc hoàn chỉnh, thể hiện được các khía cạnh của Software Engineering hiện đại.

P0244: Kỳ vọng sau buổi họp

P0245: Nhóm mong muốn thống nhất với thầy về:

P0246: Phạm vi phù hợp của đề tài.

P0247: Định hướng kỹ thuật tổng thể.

P0248: Mức độ ứng dụng AI trong hệ thống.

P0249: Kế hoạch thực hiện trong hai học kỳ.

P0250: Hình thức làm việc và các mốc báo cáo định kỳ.

P0252: Một góp ý cuối cùng

P0253: Sau khi đọc toàn bộ ý tưởng của bạn, mình có một đề xuất nhỏ nhưng khá quan trọng: đừng trình bày quá nhiều về Event-driven, CQRS, Vector Database, Kafka, Docker... ngay trong buổi kick-off. Hãy xem chúng là các phương án kỹ thuật dự kiến, không phải quyết định đã chốt.

P0254: Thầy hướng dẫn thường sẽ quan tâm trước hết đến bài toán, giá trị học thuật, phạm vi, và tính khả thi. Nếu buổi đầu đi quá sâu vào công nghệ, cuộc thảo luận rất dễ chuyển sang "dùng Kafka có cần thiết không?" thay vì "đề tài này có đáng làm không?". Vì vậy, tài liệu trên cố tình đặt trọng tâm vào Problem → Motivation → Solution → Scope, còn phần kiến trúc chỉ giữ ở mức định hướng để tạo không gian cho thầy góp ý và cùng nhóm định hình đề tài.

P0255: *TẬP TRUNG RETRO CÁI GÌ

P0256: 1. Cải tiến quá trình học tập

P0257: input: roadmap chuẩn (ex: lộ trình đại học, …),  kết quả từng kì (review sau khi có input từng kì) 

P0258: output: định hướng dựa trên kết quả (AI)
