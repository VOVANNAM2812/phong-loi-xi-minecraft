# Mốc 5 — kiểm thử có bằng chứng và sửa lỗi

Thực thi docs/ACCEPTANCE.vi.md. Tạo docs/TEST_REPORT.md với từng gate PASS/FAIL/NOT RUN,
command, hardware, versions, logs và evidence path. Không coi compile là chứng minh gameplay,
không coi upstream metadata là test shader thành công. Tạo clean test worlds riêng.

Kiểm tra full vòng Survival/Creative, flight/hover/boost, blink collision, projectile/AoE,
tunnel thật và giới hạn queue; relog/death/dimension, bedrock/chest/water, loaded/unloaded
chunk, dedicated server và hai client khi có môi trường. Đo spam skill làm queue/particles/
packets hữu hạn. Xác minh người khác thấy cánh và terrain; chặn packet giả/rate abuse.

Chụp ảnh/video Minecraft thật ở các pose và kỹ năng, so với keyframe, sửa silhouette,
palette, density/timing. Ảnh AI/ảnh trích phim không được gắn nhãn in-game evidence. Kiểm tra
không shader, Sodium, Iris và exact DH+shader. Nếu không có GUI/login thì phần visual là
NOT RUN; hoàn thiện build/tests khả thi và cung cấp bước kiểm thử sau, không bịa kết quả.

Mỗi lỗi cần repro → nguyên nhân → patch nhỏ → test liên quan → recheck smoke build. Thêm
regression test khi có ý nghĩa. Tìm lỗi crash/render state/client class/queue stall trước
tinh chỉnh mỹ thuật nhỏ. Không che stack trace, bỏ test fail hay giảm yêu cầu âm thầm.

Kết thúc khi các kiểm tra khả thi đạt, tài liệu phân biệt rõ phần môi trường chặn, source
không còn placeholders trên đường dùng chính. Chuyển sang đóng gói phát hành.
