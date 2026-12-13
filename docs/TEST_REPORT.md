# Kiểm thử ngày 13/12/2026

## Đối chiếu PR #1

git fetch origin, git ls-remote origin refs/pull/1/head, git diff --stat origin/main...c25034a và review 7 file. main = 8e416e2, head PR = c25034a9a82e932025b15ce0eb2bfd7a0cd48470. Hai commit 21a82d6 và c25034a cung cấp review, script kiểm kit và queue Java tách biệt. Các bản ghi của Arena phản ánh trạng thái cũ. Không lấy kết luận build từ PR.

- python tools/check_kit.py → 52 đạt, 0 lỗi (ảnh/hash, JSON, link).
- javac --release 17 -d run/domain src/main/java/vn/phongloixi/core/DestructionQueue.java src/test/java/vn/phongloixi/core/DestructionQueueTest.java rồi java -cp run/domain vn.phongloixi.core.DestructionQueueTest → PASS, chạy bằng Temurin 21 trên Windows.
- .\gradlew.bat -Pqa test runServer lần đầu 4/5, dedupAndBackpressure lỗi Not bootstrapped. Tag dùng Identifier trực tiếp để tránh tạo Item lúc nạp lớp. Tích hợp queue FIFO vào Quarry, dùng ngân sách theo số lần thử kể cả khi setBlockState trả false. Chạy lại 6/6 JUnit đạt, gồm cả test độc lập Arena, lưu và khôi phục năng lượng, giới hạn input, cooldown, capsule, áp lực queue.

GameTest đầu tiên thất bại tại incomplete tunnel khi đòi mọi ô là không khí trong kịch bản có nước chảy. Đổi tiêu chí sang kiểm hình va chạm rỗng trên 42 vị trí đã đặt đá, vẫn kiểm nguồn nước, bedrock và rương. Chạy lại .\gradlew.bat -Pqa test runServer exit 0, All 1 required tests passed, lưu và tắt server. Kiểm blink bị chặn và budget 0 ns cùng budget 1 lần ghi. Dùng mock player trên Fabric GameTest server, chưa phải dedicated thông thường hay test điều khiển bay.

## Client phát triển
Ba lượt .\gradlew.bat -Pqa runClient với file trống run/qa-client/plx-test-only. Mỗi lượt Showcase tạo world mới seed 44117 flat, dựng vật cản đá bằng code phía server và gửi Net.Intent từ client. Ảnh gốc Minecraft 854×480 tại evidence/base, sodium và iris. Tắt tiếng trong client QA. Chưa nghe đánh giá mix. Đo peak sau giải mã từng OGG từ 0,725 đến 0,882. Test trực tiếp packet, chưa mô phỏng bàn phím vật lý.

Base giữ y từ tick 30 đến 171, boost từ z=0,5 đến 68,625, blink về 48,625. Thu cánh tick 217 thấy trạng thái tắt. Sodium chạy trên RTX 2050, aim thay đổi trong lúc thử khiến người chơi xuống y=-63, nên cố định yaw/pitch trong các lượt sau. Iris tắt shader hiện khoảng trời trống ở vài section ngay lúc AoE trong scene-113, cần kiểm tra cập nhật mesh. Chi tiết từng cấu hình ở COMPATIBILITY.md.

## Benchmark G4 trước khi đổi tư thế

Chạy .\gradlew.bat -Pqa runClient với marker plx-benchmark, [cách đo](QA.vi.md), [dữ liệu console](evidence/full/results.txt) và [GPU toàn máy](evidence/full/gpu.csv) lấy qua nvidia-smi --query-gpu=timestamp,memory.used,utilization.gpu --format=csv,noheader,nounits cách khoảng 4 giây. Profile Medium, 8/6 chunk, DH 64, RTX 2050, 1920×1080, trần 60 FPS. 120,04 giây warmup. Mỗi hàng đo ít nhất 60 giây, server tích hợp khoảng 20 TPS.

| Cảnh | FPS | 1% thấp | p95 / p99 ms | MSPT 100 tick cuối | Heap đỉnh MiB | GC ms |
|---|---:|---:|---:|---:|---:|---:|
| Đứng yên | 59,37 | 53,06 | 18,02 / 18,48 | 2,40 | 1403 | 38 |
| Bay vòng | 59,26 | 42,76 | 18,04 / 18,70 | 2,26 | 1421 | 191 |
| Lao qua đá | 57,77 | 15,31 | 18,34 / 26,48 | 4,20 | 1463 | 1724 |
| Nạp và đánh AoE | 59,27 | 47,02 | 18,01 / 18,50 | 2,52 | 1209 | 109 |
| Lao vào vùng xa | 58,58 | 24,39 | 18,09 / 22,30 | 4,25 | 1413 | 917 |

VRAM mẫu cao nhất toàn GPU 939 MiB. Lao qua đá và đến vùng xa có giật. Benchmark này dùng gameplay/render ở a0c5fd6 cộng harness đo và preset mới, trước pose_v2 và trước thay đổi giới hạn âm thanh. Không dùng để đảm bảo FPS bản phát hành. Chưa phân tách hoàn toàn chunk mới với LOD đã tạo sẵn.

## Tư thế và Survival

- Tách bộ giải mã Flash khỏi pose_v2 sau lỗi biên dịch. Test đầu dùng createMockCreativeServerPlayerInWorld báo locked player passed vì TestContext$2 ghi đè isCreative trả true cả sau đổi mode. Test mới dùng ServerPlayerEntity và EmbeddedChannel. Chạy .\gradlew.bat -Pqa test runServer đạt 8 unit + 2 GameTest. [Trích log](evidence/server.txt). Đã thử Creative → Survival bị khóa → dùng Ấn → mất item → ghi NBT, gỡ attachment, đọc lại → sát thương projectile, cooldown và sát thương AoE trên entity. Gọi logic cast trực tiếp trong bài server. Chưa đi kiếm nguyên liệu và chế thủ công từ đầu.
- Cinematic 1280×720, High, DH 128, 12/8 chunk. [Log tư thế](evidence/cinematic/results.txt) ghi nhận thân nghiêng 34° khi bay ngang, 85° lúc lao, roll −13,41° khi rẽ, lean 4,46° rồi 0° khi dừng. [Bay](evidence/cinematic/take-0278.png), [lao](evidence/cinematic/take-0343.png), [rẽ](evidence/cinematic/take-0401.png), [dừng](evidence/cinematic/take-0470.png). Góc lăn trên là trước điều chỉnh hệ số rẽ. Cảnh tối và bão có ít tương phản ở thân. Khi ghi nhiều PNG tốc độ khung hình giảm, không dùng lượt quay để benchmark.

## Bản tư thế cuối · mốc 05

Ở lượt đầu thân đã nghiêng nhưng khi lao trục lăn xoay theo trục đứng nên thấy cánh vẫn ngang lúc rẽ. Đổi thứ tự transform để xoay quanh hướng tiến trước khi gập thân. Chạy lại .\gradlew.bat -Pqa -Pfilm runClient với Beautiful Play, DH 64, 960×540 exit 0. [Video 32,75 giây](evidence/flight/demo.mp4) ghép từ 655 lần chụp framebuffer theo tick, 20 fps, không âm thanh. Có thể lặp khung hoặc nhảy khi ghi hình. [Log](evidence/flight/results.txt) và ảnh gốc cho thấy [bay 34°](evidence/flight/take-0278.png), [lao 85°](evidence/flight/take-0343.png), [nghiêng khi rẽ khoảng 19°](evidence/flight/take-0401.png), sau đó [đứng thẳng](evidence/flight/take-0470.png). So V04, silhouette giữ cánh chữ V nông và gốc vàng, lông đầu tách khe. Vệt mảnh và ít phủ màn hình hơn V02. Ảnh thử ở môi trường phẳng, không mô phỏng bối cảnh phim.

| Cổng | Mức kiểm tra |
|---|---|
| G0 | PASS khóa artifact và đối chiếu game, loader, Maven, SHA, phần cứng |
| G1 | PASS build và test server GameTest. [Dedicated](evidence/dedicated.txt) BLOCKED tại EULA, không tự chấp nhận, không tính exit 0 là vào server |
| G2 | PARTIAL. Có test Ấn, NBT, bay, blink, sét, hầm, hàng đợi, pose codec. Chưa xác nhận client thứ hai, kết nối lại, đổi dimension, respawn, cổng dịch chuyển, lava, claim ngoài, PvP, crafting thủ công và hành vi khi mạng trễ |
| G3 | PARTIAL. Đã chạy cả 5 cấu hình, trước/sau, góc nhìn thứ nhất, ngày và cảnh chuyển tối, yêu cầu thời tiết bão trong QA. Chưa kiểm đầy đủ giáp, shader reload, camera slider thủ công, cập nhật LOD ở xa và âm thanh nghe thực tế |
| G4 | PARTIAL. Có phép đo thế giới phẳng trước pose_v2. Chưa đo lại 7 phút ở bản cuối hoặc trong world tự nhiên. |

Đã chạy lại .\gradlew.bat -Pqa test runServer sau bổ sung kiểm vòng mã hóa/giải mã Net.Pose với hướng, nghiêng thân và lăn. 8 unit + 2 GameTest đạt. Đây là test packet, không đại diện kết nối giữa hai máy.

## Build cuối và phát hành

Từ clone GitHub sạch tại f94344735f1a482b21d57351525596c27ec54f13, dùng Gradle cache sẵn trên máy, .\gradlew.bat clean build exit 0 trong 1 phút 16 giây, [8 unit test và remapJar](evidence/clone-build.txt). python tools/release.py xác nhận 84 entry, class intermediary, 2 refmap, tài nguyên, không có lớp Showcase hay GameTest. JAR và bản build ở workspace trùng SHA-256 `8efd5b4d995560ad503bff684d3a72c248fb2f158daec33f918041f5e5625b1e`. Client quay bằng source set QA của Loom. Chưa thử file phát hành trên launcher thông thường. [Bảng đối chiếu hình](POSE_REVIEW.vi.md) · [Danh sách checksum](../dist/SHA256SUMS.txt).
