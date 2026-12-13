# Kiểm thử ngày 13/12/2026

## Đối chiếu PR #1

git fetch origin, git ls-remote origin refs/pull/1/head, git diff --stat origin/main...c25034a và review 7 file. main = 8e416e2, head PR = c25034a9a82e932025b15ce0eb2bfd7a0cd48470. Hai commit 21a82d6 và c25034a cung cấp review, script kiểm kit và queue Java tách biệt. Các bản ghi của Arena phản ánh trạng thái cũ. Không lấy kết luận build từ PR.

- python tools/check_kit.py → 52 đạt, 0 lỗi (ảnh/hash, JSON, link).
- javac --release 17 -d run/domain src/main/java/vn/phongloixi/core/DestructionQueue.java src/test/java/vn/phongloixi/core/DestructionQueueTest.java rồi java -cp run/domain vn.phongloixi.core.DestructionQueueTest → PASS, chạy bằng Temurin 21 trên Windows.
- .\gradlew.bat -Pqa test runServer lần đầu 4/5, dedupAndBackpressure lỗi Not bootstrapped. Tag dùng Identifier trực tiếp để tránh tạo Item lúc nạp lớp. Tích hợp queue FIFO vào Quarry, dùng ngân sách theo số lần thử kể cả khi setBlockState trả false. Chạy lại 6/6 JUnit đạt, gồm cả test độc lập Arena, lưu và khôi phục năng lượng, giới hạn input, cooldown, capsule, áp lực queue.

GameTest đầu tiên thất bại tại incomplete tunnel khi đòi mọi ô là không khí trong kịch bản có nước chảy. Đổi tiêu chí sang kiểm hình va chạm rỗng trên 42 vị trí đã đặt đá, vẫn kiểm nguồn nước, bedrock và rương. Chạy lại .\gradlew.bat -Pqa test runServer exit 0, All 1 required tests passed, lưu và tắt server. Kiểm blink bị chặn và budget 0 ns cùng budget 1 lần ghi. Dùng mock player trên Fabric GameTest server, chưa phải dedicated thông thường hay test điều khiển bay.
