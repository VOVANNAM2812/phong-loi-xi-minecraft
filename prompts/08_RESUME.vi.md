# Prompt tiếp tục phiên

Tiếp tục dự án Phong Lôi Xí trong repo hiện tại. Đọc AGENTS.md, docs/PROGRESS.md, git status
và các commit gần nhất. Đọc VERSION_DECISION/stack.lock/TEST_REPORT nếu đã có. Xem phần
diff chưa commit trước khi sửa; không reset, clean, ghi đè hay xóa công việc đang tồn tại.

Không nghiên cứu lại toàn bộ nếu decision còn đúng và có bằng chứng. Xác minh nhanh
dependency/build state, xác định mốc chưa xong theo 00_MASTER_CODEX và ACCEPTANCE, rồi làm
tiếp đến sản phẩm. Tự quyết phần chưa rõ, không hỏi lại các yêu cầu đã giao trong repo.

Nếu nhận patch từ Arena, review diff và license, áp dụng trên nhánh tích hợp, giải quyết
xung đột giữ hành vi yêu cầu, chạy checks liên quan. Không coi lời Arena nói “đã test” là
bằng chứng khi thiếu log hoặc chưa chạy lại. Không thay model/effort hay quyền máy ngầm.

Cập nhật progress bằng commands/results/next step. Báo rõ blocker môi trường thật và hoàn
tất phần độc lập. Chỉ xác nhận mod hoàn chỉnh khi build và các kiểm thử tương ứng có thật.
