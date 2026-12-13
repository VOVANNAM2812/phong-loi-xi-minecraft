# Chạy lại kiểm thử trong checkout mới

Dùng JDK 21 và PowerShell tại gốc. Không sao chép profile hay save đang chơi vào thư mục thử.

```powershell
.\gradlew.bat clean build
.\gradlew.bat -Pqa test runServer
New-Item -ItemType Directory -Force run/qa-client/mods,run/qa-client/shaderpacks
New-Item -ItemType File -Force run/qa-client/plx-test-only
.\gradlew.bat -Pqa runClient
```

GameTest chạy tại run/qa-server. Không sửa eula.txt. Chạy server thông thường bằng `.\gradlew.bat runServer` trong run-server, chỉ khởi động đầy đủ khi chủ máy tự chấp nhận điều khoản.

Showcase chỉ chạy khi build với -Pqa và có file đánh dấu. Nếu muốn tránh âm thanh lúc kiểm tra, đặt soundCategory_master:0.0 và soundCategory_music:0.0 trong options.txt của thư mục QA trước lần chạy đầu, mỗi khóa một dòng. Đặt pauseOnLostFocus:false, tutorialStep:none, onboardAccessibility:false. Đóng màn hình chào nếu có. Mỗi lần thử tạo world mới, có khối đá nhân tạo và thao tác phá thật. Di chuyển thư mục screenshots của lần trước sang tên khác trước khi chụp tiếp.

Thêm dần đúng JAR Sodium, Iris và DH vào run/qa-client/mods. Loader, API và mod dự án đã có trong classpath Loom. Chép ZIP shader, config và tùy chỉnh shader theo hướng dẫn cài. Nếu DH mời cập nhật, giữ nguyên bản đã khóa. Để chạy tự động, có thể đặt enableAutoUpdater = false trong [client.advanced.autoUpdater] **riêng ở QA**.

- Benchmark dùng marker trống `run/qa-client/plx-benchmark`, lệnh `.\gradlew.bat -Pqa runClient`. Chạy sau màn thử ngắn. Warmup 120 giây dựng các làn đá, 60 giây mỗi cảnh idle, flight, tunnel, aoe và newChunks. Dòng PLX PERF dùng thời gian giữa hai WorldRenderEvents.START. 1% low = 1000 chia trung bình số ms của 1% khung chậm nhất. p95 và p99 theo ms. Heap lấy mẫu ở tick client, GC từ MXBean, TPS từ chênh lệch tick server. MSPT chỉ trung bình 100 tick cuối. Máy thử dùng -Xmx5120m, SerialGC, ActiveProcessorCount=3, giới hạn 60 FPS. Do có trần FPS và thế giới phẳng, không ngoại suy cho địa hình tự nhiên. Làn được chuyển bằng teleport thử nghiệm. Chặng cuối có thể vượt dãy đá. DH có thể đã tạo một phần dữ liệu trước lúc đi tới.
- Quay thử dùng marker `run/qa-client/plx-film` riêng, lệnh `.\gradlew.bat -Pqa -Pfilm runClient`. Ảnh do ScreenshotRecorder chụp mỗi tick, có thể trùng frame khi tụt FPS. Ghép tại 20 khung/giây, không nội suy, không âm thanh. Không dùng lượt này để đo hiệu năng.
- Bản phát hành luôn build lại **không có -Pqa**. `python tools/release.py` kiểm tra refmap cả hai phía, class intermediary, texture, 10 OGG, recipe, tên JAR, entrypoint và loại mã QA. Dùng trên checkout sạch ở commit nguồn trước commit bàn giao.
