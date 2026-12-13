# Mốc 1 — nghiên cứu hiện tại và khởi tạo dự án

Tiếp tục nhiệm vụ trong AGENTS.md. Không hỏi chủ dự án chọn phiên bản. Duyệt internet từ
docs/RESEARCH_SOURCES.md để so sánh 1.20.1, 1.21.1 và một ứng viên Fabric mới hơn có đủ stack.
Đọc release files và dependencies chính thức, không suy từ bài hướng dẫn cũ hoặc “latest”.

Tạo docs/VERSION_DECISION.md có bảng cho game/Java/Gradle/Loom/mappings/Loader/Fabric API/
Sodium/Iris/DH/shader, nguồn và ngày truy cập. Giải thích tại sao tuple được chọn tốt hơn
các ứng viên, cân nhắc API, renderer, stability và hardware i5H/16GB/RTX2050. Đánh dấu rõ
“upstream declares support” khác “đã test chạy”. Không hứa mọi shader đều tương thích.

Kiểm tra giấy phép và download URL/hash. Tạo config/stack.lock.json exact versions,
artifact IDs, URLs, SHA-256 và dependency constraints; không để dấu ba chấm hay URL bịa.
Chọn animation library chỉ khi có lợi rõ và tương thích. Tạo docs/DESIGN_DECISIONS.md
cho các mặc định đã tự chọn từ REQUIREMENTS; không bỏ các tính năng chủ dự án yêu cầu.

Khởi tạo source Fabric bằng template/Wrapper chính thức phù hợp bản đã chọn; cấu hình
package, mod id `phongloixi`, client/common split, resource namespace, en_us/vi_vn và
Gradle task runClient/runServer phù hợp. Kiểm tra build nền trước khi thêm renderer phức tạp.
Không commit game JAR, thư mục run, tokens, cache hay dependency binary trái giấy phép.

Đầu ra: VERSION_DECISION, stack.lock, design decisions, skeleton build được, log lệnh thật
và checkpoint PROGRESS. Sau đó tự chuyển sang gameplay, không kết thúc ở nghiên cứu.
