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

## Kiểm tra riêng blink 0.2.0

Tạo file trống run/qa-client/plx-blink bên cạnh plx-test-only. Dùng .\gradlew.bat -Pqa -Pfilm runClient, không cần marker plx-film. Kịch bản tạo map mới, chuyển sang Survival, dùng Ấn, mở cánh và gửi lệnh dịch chuyển đơn, bay lệch khỏi vòng, dịch chuyển liên tiếp và tăng tốc qua đá. Ghi log PLX BLINK từ tick client 43 đến 185. age là số tick client của mỗi vòng còn sống, z và energy lấy theo gói pose_v3 gần nhất. Nhịp client nhận phản hồi có thể khác nhịp server xử lý phím. Dùng test cooldownAndPersistence để kiểm đúng mốc 4 tick của server.

PLX CAMERA lấy một mẫu cho mỗi tick có khung hình từ 40 đến 242. Đo khoảng cách giữa camera và vị trí mắt nội suy tại cùng tickDelta, góc dọc bằng 2 × atan(1/m11) theo ma trận chiếu. Chuyển ngôi thứ nhất tại tick 186, blink 191, boost 213–227. Khi chụp nhiều ảnh liên tiếp có thể thiếu mẫu ở các tick không render.

## 0.2.1 · kiểm tra Alt và dịch chuyển cùng lúc

Tạo thêm marker trống `run/qa-client/plx-combo` bên cạnh plx-test-only và plx-blink, lưu riêng thư mục screenshots cũ. Chạy `.\gradlew.bat -Pqa -Pfilm runClient`. Kịch bản dùng cùng phần mở khóa nhưng không tạo tường. Gán tạm Z cho blink trong bộ nhớ của client thử, giữ boost từ tick 45 đến 74, nhấn Z ở tick 57 và J ở tick 65, khôi phục phím ở tick 84. Kiểm PLX COMBO có hai lần vị trí nhảy xa, fast và blink cùng bật, vận tốc vẫn trên 2,4. Marker chỉ dùng cho client QA.
