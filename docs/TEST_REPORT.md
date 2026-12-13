# Kiểm thử ngày 13/12/2026

## 0.2.1 · boost kết hợp dịch chuyển

[Video thử 2,8 giây](evidence/combo/demo.mp4) · [Log client, GameTest và build](evidence/combo/log.txt)

- `.\gradlew.bat -Pqa test runServer` đạt 11 unit và 2 GameTest. Một bài kiểm tra gửi trạng thái giữ boost với hai lần bấm blink. Trong Survival, test trực tiếp chuyển động của Flight sau 10 tick boost. Vận tốc sau blink còn trên 2,4 block/tick, quãng đường tăng 20 block cộng bước bay, mất 19 năng lượng. Cả hai cờ FAST và BLINKED cùng bật.
- `.\gradlew.bat -Pqa -Pfilm runClient` với Sodium, Iris, Complementary Medium và DH, thế giới thử mới. Mô phỏng giữ phím tăng tốc qua KeyBinding và nhấn Z ở tick 57, J ở tick 65. Mã Wings gửi điều khiển như lúc chơi. Tick 59 và 67 đều có fast=true và blink=true, tốc độ 2,483 và 2,499 block/tick, góc nghiêng 82,39° và 84,98°. Tọa độ Z tiếp tục tăng sau mỗi lần nhảy. Có mẫu lặp vì tốc độ cập nhật pose và khung hình khác nhau. Không thử phím vật lý qua lớp phủ hệ điều hành hoặc server hai máy.
- `.\gradlew.bat clean build` thành công, 11 unit đạt, remapJar. Không đưa trình điều khiển QA vào bản phát hành.

Bản 0.2.1 từ 561d642 có SHA-256 `ed6da19bd3bad6c51e8bab7b8eef158bbf8d9701a9bb639b1c9a5e1a17a5387d`, khớp JAR đã chép vào bản cài riêng trên Legacy Launcher. Chưa khởi chạy lại bản cài này. Đã sao lưu 0.2.0 bên ngoài mods.

## 0.2.0 · dịch chuyển, camera và năng lượng

[Video 10,15 giây](evidence/blink/demo.mp4) · [Vòng điện](evidence/blink/front.png) · [Khi rời tâm](evidence/blink/side.png) · [Trích log client](evidence/blink/client.txt) · [JUnit, GameTest và remap](evidence/blink/tests.txt)

Chạy `.\gradlew.bat -Pqa -Pfilm runClient` exit 0, tạo world thử mới, chuyển Survival, dùng Ấn và gửi điều khiển qua mạng tích hợp. RTX 2050, 960×540, Minecraft 1.21.1, Sodium 0.6.13, Iris 1.8.8, Complementary Reimagined r5.10.1 Medium, DH 2.4.5-b đặt 64 chunk. 203 ảnh ghép tại 20 ảnh/giây, không âm thanh. Có khung trùng và nhảy tick khi dựng địa hình, không dùng để đo FPS. Iris còn báo cảnh báo uniform endFlash.

| Góc nhìn | Thao tác và tick client | Khoảng cách đến mắt (block) | Góc dọc |
|---|---|---:|---:|
| Thứ ba | Bình thường 45 | 4,00 | 70° |
| Thứ ba | Dịch chuyển 51 | 6,60 | 88° |
| Thứ ba | Hết xung 67 | 4,00 | 70° |
| Thứ ba | Boost 162 | 5,82 | 82,60° |
| Thứ ba | Sau boost 180 | 4,00 | 70° |
| Thứ nhất | Dịch chuyển 195 | 0,00 | 88° |
| Thứ nhất | Boost 220 | 0,00 | 82,60° |
| Thứ nhất | Sau boost 240 | 0,00 | 70° |

- Lần đầu đi từ Z 0,5 đến 20,5, thanh giảm 2.400 → 2.382. Tuổi vòng từ 1 ở tick 48 đến 59 ở tick 106, biến mất tại 107. Ở tick 129 thấy ba sự kiện đồng thời, tuổi 11, 7 và 1. Vòng đứng tại chỗ khi người chơi bay lệch. Tại góc nhìn thẳng từ sau, vòng che một phần nhân vật. Hiệu ứng được dựng mới theo ảnh tham chiếu.
- Khi boost qua đá, pose có lúc cập nhật theo cụm. Không suy phí mỗi tick từ việc trừ hai mẫu client. Kiểm thử logic độc lập xác nhận 2.400 tick boost hoặc 600 tick nếu có phụ phí mỗi tick, thanh cũ 50/100 thành 1.200/2.400, blink hồi đúng 4 tick. Thời lượng 120 và 30 giây tính tại 20 TPS, chưa quay liên tục đủ hai phút.
- `.\gradlew.bat -Pqa test runServer` đạt 10 unit và 2 GameTest, bao gồm lưu NBT, gói pose_v3, chặn xung trong hồi chiêu, đào đá, không tính phụ phí khi hết ngân sách hay chỉ có hố sét. `.\gradlew.bat clean build` đạt 10 unit và remapJar. `python tools/check_kit.py` đạt 52/52.
- Chưa thử hai client, thao tác thanh trượt bằng tay, mọi địa hình chắn camera hoặc mở world thật bằng JAR qua launcher. Những phép đo cũ phía dưới thuộc 0.1.0.

Đã **đóng gói** từ 82bce12 bằng `python tools/release.py`. Xác minh 89 entry, refmap hai phía, texture vortex trùng nguồn và không có các lớp QA. Đối chiếu 21 checksum giữa dist và git index. SHA-256 JAR `73a0a553e963cda52f5182d9224092498be201fd626b15640613ba89687682f5` khớp bản cài trong thư mục riêng của Legacy Launcher, chỉ có một JAR Phong Lôi Xí. Lưu 0.1.0 bên ngoài mods. Cấu hình DH ở bản cài là 256 chunk, cao hơn mức 64 của lượt thử. Chưa đo hiệu năng ở mức này.

---

## 0.1.0 · đối chiếu PR #1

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
