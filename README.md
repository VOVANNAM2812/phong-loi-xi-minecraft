# Phong Lôi Xí · Fabric 1.21.1

Mod cánh lông và sét cho Minecraft Java. Mở Ấn trong Survival hoặc dùng ngay ở Creative. Cánh và người chơi cùng đổi tư thế khi hover, tăng tốc và rẽ. Có blink, phóng sét, Thiên lôi và đào đường hầm khi lao.

**Thử trong world mới.** Sét có thể phá địa hình. B chỉ bật hoặc tắt phá núi khi boost. Cấu hình server có thể vô hiệu hóa phá khối.

- [Bản cài và checksum](dist/) · [Hướng dẫn tiếng Việt](docs/INSTALL.vi.md) · [Cấu hình](config/presets/)
- [Kiểm thử và benchmark](docs/TEST_REPORT.md) · [Tương thích](docs/COMPATIBILITY.md) · [Cách chạy QA](docs/QA.vi.md)
- [Phiên bản và nguồn](docs/VERSION_DECISION.md) · [Khóa phụ thuộc](config/stack.lock.json) · [Mã tạo tài nguyên](art/README.md)
- [Yêu cầu](docs/REQUIREMENTS.vi.md) · [Bản đồ ảnh](docs/VISUAL_REFERENCE.vi.md) · [Tiến độ](docs/PROGRESS.md)

## Bản 0.2.1

Giữ **Alt trái**, nhấn **J** hoặc phím dịch chuyển của bạn để nhảy mà vẫn giữ đà boost. Phím dịch chuyển mặc định là **R**. Vòng điện xoáy giữ nguyên vị trí trong khoảng 3 giây. Có thể dùng lại sau 0,2 giây ở 20 TPS. Thanh 2.400 điểm đủ cho 2 phút boost thông thường hoặc 30 giây nếu phá được khối ở mọi tick. Bay thường và hover miễn phí. Camera lùi và góc nhìn mở rộng khi boost hoặc blink. Nhấn **K** để chỉnh cường độ.

[Xem cảnh dịch chuyển trong game](docs/evidence/blink/demo.mp4) · [Ảnh nhìn từ sau lưng](docs/evidence/blink/front.png)

![Vòng điện khi bay lệch khỏi tâm](docs/evidence/blink/side.png)

[Đối chiếu tư thế](docs/POSE_REVIEW.vi.md) · [Xem video thử 32,75 giây](docs/evidence/flight/demo.mp4)

![Nghiêng thân khi lao](docs/evidence/flight/take-0343.png)

![Đường hầm trong Minecraft khi bật shader và DH](docs/evidence/flight/scene-190.png)

## Build

Dùng JDK 21, chạy `.\gradlew.bat clean build` trên Windows hoặc `./gradlew clean build` trên Linux. JAR remap trong build/libs. Source server ở src/main, client ở src/client. src/qa chỉ dùng với -Pqa. Không đưa bản QA vào mods. Xem [tiêu chí nghiệm thu](docs/ACCEPTANCE.vi.md) để phân biệt phần đã đo và phần còn thiếu.

Bản thử nghiệm. Đã chạy GameTest và client một người. Chưa xác nhận dedicated thông thường, hai client đồng thời hoặc tương thích với mọi mod bảo vệ đất.

## Giấy phép

[MIT](LICENSE) cho phần tự tạo. [NOTICE](NOTICE.md) giải thích quyền đối với ảnh trong references, phụ thuộc và bằng chứng. Không kèm Minecraft, mod bên thứ ba hay shader ZIP.
