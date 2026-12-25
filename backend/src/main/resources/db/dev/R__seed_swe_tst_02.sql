insert into criterion (id, code, created_at)
values ('019b0000-0000-7000-8000-000000000001', 'SWE-TST-02', '2026-12-12T00:00:00Z')
on conflict do nothing;

insert into criterion_version (id, criterion_id, version_no, version_label, status, title, domain, task_depth,
                               goal_context, optional_enrichments, accepted_evidence, inference_limits,
                               support_anchors, examples, prerequisites, adaptation_rationale,
                               published_at, created_at, updated_at, version)
values ('019b0000-0000-7000-8000-000000000002', '019b0000-0000-7000-8000-000000000001', 1, '0.1', 'published',
        'Giải thích vì sao một ca kiểm thử phát hiện lỗi', 'Kiểm thử', 'D2',
        'Hành vi phần mềm do người học chọn và đoạn kiểm thử đã nộp.',
        '["Kết quả chạy trước và sau khi sửa", "Ví dụ tái hiện lỗi đã rút gọn", "So sánh với một cách kiểm thử khác"]',
        'Đoạn kiểm thử có chú thích, bảng ca kiểm thử ngắn hoặc lời giải thích kỹ thuật.',
        'Lời giải thích không chứng minh ca kiểm thử đã chạy.',
        '{"supported": "Có căn cứ cho R1–R3.", "partial": "Có ít nhất một điều kiện, còn thiếu điều kiện khác.", "insufficient": "Không có căn cứ dùng được cho R1–R3.", "conflicting": "Hai nguồn áp dụng mâu thuẫn trên một điều kiện."}',
        '[{"kind": "sufficient", "text": "Số lần thử hợp lệ từ 1 đến 5. Ca gửi 0 yêu cầu bị từ chối, nên phát hiện được lỗi viết nhầm điều kiện thành nhỏ hơn 0. Ca này chưa kiểm tra biên trên."}, {"kind": "missing", "text": "Chỉ nêu kết quả là chưa đủ."}]',
        '[]',
        'R1–R3 và mức D2 do dự án biên soạn, không lấy từ nguồn. Dữ liệu dev, nội dung chưa được rà soát.',
        '2026-12-12T00:00:00Z', '2026-12-12T00:00:00Z', '2026-12-12T00:00:00Z', 0)
on conflict do nothing;

insert into criterion_condition (criterion_version_id, position, ref, title, text)
values ('019b0000-0000-7000-8000-000000000002', 0, 'R1', 'Hành vi mong đợi',
        'Nêu hành vi, đầu vào và kết quả mong đợi, chỉ rõ assertion đã nộp.'),
       ('019b0000-0000-7000-8000-000000000002', 1, 'R2', 'Lỗi có thể phát hiện',
        'Nêu một lỗi cụ thể và assertion phân biệt được lỗi đó.'),
       ('019b0000-0000-7000-8000-000000000002', 2, 'R3', 'Giới hạn của ca kiểm thử',
        'Giải thích điều assertion quan sát được và điều chưa kiểm tra.')
on conflict do nothing;

insert into criterion_source (criterion_version_id, position, title, url, version, accessed_on, locator, claim,
                              reuse_status)
values ('019b0000-0000-7000-8000-000000000002', 0, 'Google Engineering Practices: What to look for in a code review',
        'https://google.github.io/eng-practices/review/reviewer/looking-for.html', null, '2026-12-12',
        'Mục Tests', 'source_backed', 'Diễn đạt lại, có ghi nguồn'),
       ('019b0000-0000-7000-8000-000000000002', 1, 'pytest: parametrize',
        'https://docs.pytest.org/en/stable/how-to/parametrize.html', null, '2026-12-12',
        'Ví dụ đầu vào và kết quả mong đợi', 'source_backed', 'Diễn đạt lại, có ghi nguồn')
on conflict do nothing;
