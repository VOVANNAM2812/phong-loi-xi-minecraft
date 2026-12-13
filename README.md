# Phong Lôi Xí — Minecraft Java mod agent kit

Repo công khai: https://github.com/VOVANNAM2812/phong-loi-xi-minecraft

Bộ yêu cầu, prompt và hình tham chiếu để Codex hoặc agent có công cụ lập trình tạo mod cánh
Phong Lôi Xí từ đầu. **Hiện trạng: đã chuẩn bị bộ giao việc; chưa có mã mod hay file JAR.**

Stack bắt buộc: **Fabric + Sodium + Iris + Distant Horizons**. Agent tự chọn phiên bản
Minecraft và bộ thư viện tương thích sau khi nghiên cứu. Không nhắm bản Java “1.20.11”.

![Hình tham chiếu chính](references/contact-sheets/essential.jpg)

## Bắt đầu với Codex

1. Clone repo, mở thư mục này bằng Codex Desktop/CLI hoặc chọn repo trong Codex Cloud.
2. Dán toàn bộ [prompt tổng](prompts/00_MASTER_CODEX.vi.md). Agent đọc AGENTS.md tự động
   khi môi trường hỗ trợ; vẫn yêu cầu đọc ảnh bằng công cụ xem ảnh, không chỉ đọc tên file.
3. Agent triển khai theo [các giai đoạn](prompts/README.md), tự xử lý lựa chọn còn thiếu.
4. Dùng [prompt tiếp tục](prompts/08_RESUME.vi.md) nếu đổi phiên/hết hạn mức.

**Prompt khởi động ngắn:**

```text
Hãy đọc AGENTS.md, README.md và prompts/00_MASTER_CODEX.vi.md trong repo này.
Mở ảnh references/contact-sheets/essential.jpg cùng các ảnh được docs/VISUAL_REFERENCE.vi.md
chỉ định. Thực thi toàn bộ yêu cầu từ nghiên cứu tới mod build được và gói bàn giao;
không chỉ lập kế hoạch. Tự chọn chi tiết chưa rõ, không hỏi lại về thiết kế.
Bắt đầu bằng nghiên cứu tương thích và tạo docs/VERSION_DECISION.md, sau đó viết code.
```

## Dùng với Arena AI

Dán [prompt Arena](prompts/07_ARENA.vi.md), kèm URL repo và tải lên essential.jpg cùng
các ảnh chính nếu phiên Arena không tự đọc được ảnh GitHub. Dùng Arena để phản biện phương
án, nhận xét hình ảnh hoặc tạo patch. Khả năng đọc repo, chạy lệnh, lưu file và build phụ
thuộc chế độ Arena thực tế; không coi phản hồi chat là một bản mod đã được kiểm thử.
Codex giữ vai trò tích hợp và build. Hai agent làm trên nhánh riêng, tránh ghi đè cùng file.

## Tài liệu

| Nội dung | File |
|---|---|
| Yêu cầu và lựa chọn mặc định | [REQUIREMENTS.vi.md](docs/REQUIREMENTS.vi.md) |
| Hình, mốc thời gian, phân biệt cảnh liên quan | [VISUAL_REFERENCE.vi.md](docs/VISUAL_REFERENCE.vi.md) |
| Thiết kế gameplay/render/phá núi | [ARCHITECTURE.vi.md](docs/ARCHITECTURE.vi.md) |
| Nghiên cứu internet và kiểm tra phiên bản | [RESEARCH_SOURCES.md](docs/RESEARCH_SOURCES.md) |
| Điều kiện nghiệm thu | [ACCEPTANCE.vi.md](docs/ACCEPTANCE.vi.md) |
| Model Codex và cách dùng Plus | [CODEX_SETUP.vi.md](docs/CODEX_SETUP.vi.md) |
| Mục lục ảnh và nguồn | [references/README.md](references/README.md) |
| Trạng thái thật | [PROGRESS.md](docs/PROGRESS.md) |

Nguồn hình: năm video người dùng cung cấp. V02 có raster cao nhất (1080×1920, 60 FPS),
xoay 90° ngược chiều kim đồng hồ thành 1920×1080; tên “4k” không chứng minh nội dung 4K.
V04 rõ hình dáng và chuyển động cánh hơn, nên dùng bổ sung. Các đoạn trận pháp, rồng và
kiếm của V02 không phải yêu cầu thêm boss/chiêu mới. Không có phân tích soundtrack trong kit.

## Sản phẩm agent cần tạo

Mã nguồn Java/Gradle; model và texture gốc chỉnh sửa được; âm thanh OGG gốc; JAR phát hành;
manifest mod/shader có phiên bản + hash; cấu hình đẹp phù hợp RTX 2050 và cấu hình cinematic;
hướng dẫn tiếng Việt; bằng chứng kiểm tra. Xem docs/ACCEPTANCE.vi.md.

Phần code và tài liệu tự tạo theo [MIT](LICENSE); ảnh trích dẫn giữ quyền của chủ sở hữu gốc,
không được bao gồm trong giấy phép MIT hay tài nguyên chạy của mod. Xem [NOTICE](NOTICE.md).
