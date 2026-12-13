# Progress / handoff

## Completed: reference and prompt kit

- Owner requirements captured; unspecified design choices have defaults.
- Metadata compared for all five owner-supplied videos; V02 highest raster/frame rate.
- Visual references reviewed; highest raster clip rotated correctly for extraction.
- Curated keyframes, sequence sheets, manifests and Vietnamese prompts prepared.
- Research starting sources and model recommendations checked 2026-12-13.

## 13/12/2026 · G0 nghiên cứu
git status -sb, git remote -v, git ls-remote --heads origin xác nhận main 8e416e2. git switch -c implementation/phong-loi-xi. Đọc 41 dòng metadata, mở essential, 10 ảnh chính và 3 sequence. python run/research.py và python run/lock.py (script tạm, GET mô tả trong VERSION_DECISION) lấy metadata và kiểm hash file. java -version qua Temurin 21.0.13.1 độc lập. nvidia-smi báo 4 GiB, RAM khả dụng lúc kiểm tra dưới 1 GiB. Tiếp theo build nền, chưa chạy game.

## Build nền (sau 4dbef5e)
Gradle 8.14 wrapper --gradle-version 8.14 --distribution-type all --gradle-distribution-sha256-sum lấy từ services.gradle.org. .\gradlew.bat clean build exit 0 sau 4m37, remapJar chạy, test NO-SOURCE. Loom cảnh báo package-info trùng giữa 2 module tag upstream. Chưa playtest. Tiếp theo gameplay.


## Mốc 02 sau bfaed81 và tích hợp PR #1
git fetch origin, git diff origin/main...c25034a và git restore --source=c25034a --worktree với ARENA_REVIEW, queue/test, check_kit và test_domain. Chọn lọc trên nhánh triển khai, giữ lịch sử PR riêng. Đã nối queue vào adapter server, tách scan, lần thử ghi, giới hạn tổng và luân phiên người chơi. Python kit 52/52. .\gradlew.bat compileJava exit 0. .\gradlew.bat -Pqa test runServer hai lần lỗi rồi exit 0, 6 unit + 1 GameTest. Xem TEST_REPORT. Còn client/render, tích hợp, phát hành.

## Mốc 03 sau c851e63
java art/Atlas.java, python art/sounds.py, .\gradlew.bat build đều exit 0. Giảm gain 0.84 xuống 0.71 do peak giải mã >1, kiểm lại cả 10 file. .\gradlew.bat downloadAssets và .\gradlew.bat -Pqa runClient. Lần đầu Loom dùng run thay vì thư mục QA, không tạo world vì thiếu cờ. Sửa loom.runs.runDir rồi chạy lần lượt Fabric, Sodium, Iris chưa chọn shader với marker plx-test-only. Ba lần exit 0, ảnh và log trong docs/evidence. Tiếp tục shader, DH và đo.

## Mốc 04 sau a0c5fd6
.\gradlew.bat -Pqa runClient shader Medium exit 0. DH lần đầu dừng ở thông báo cập nhật, đóng client, tắt cập nhật riêng thư mục QA. Lượt đủ stack exit 0 sau 8m13, renderer DH khởi tạo, đo 120 + 5×60 giây, có cảnh báo uniform Iris và giật khi đào. Preset dựa file thật. Báo cáo và log trong TEST_REPORT và evidence/full. Phần tiếp theo bổ sung tư thế toàn thân và mở rộng test Survival.

## Mốc 05 · tư thế, QA Survival
Pose v2 gửi hướng, độ nghiêng và góc lăn. Tách resource mixin client để Loom chọn đúng client refmap. .\gradlew.bat -Pqa test runServer gặp lỗi compile vì decoder Flash đọc nhầm Posture, sửa và chạy lại. Sau đó test Survival báo locked player passed. javap TestContext$2 cho thấy mock trả isCreative luôn true. Dùng ServerPlayerEntity và EmbeddedChannel trong QA để chuyển mode thật. Chạy lại 8 unit + 2 GameTest đạt, exit 0. .\gradlew.bat -Pqa -Pfilm runClient ở 1280×720, High và DH 128 thành công. Đã xem ảnh nghiêng và lao. Chỉnh hệ số rẽ từ 3 lên 4,5 để thấy rõ hơn, thử lại ban ngày. Tiếp theo kiểm JAR và clean clone.

## Mốc 05b · xác minh hình và kiểm thử cuối
Sau khi mở ảnh thật thấy góc lăn sai trục, sửa thứ tự xoay. .\gradlew.bat -Pqa -Pfilm runClient exit 0, góc cua rõ, lean về 0. ffmpeg -framerate 20 -i take-%04d.png -an -c:v libx264 -threads 3 -crf 17 -pix_fmt yuv420p -movflags +faststart demo.mp4, giải mã lại đủ 655 frame. .\gradlew.bat -Pqa test runServer exit 0 (8+2 gồm codec), .\gradlew.bat clean build exit 0. .\gradlew.bat runServer dừng ở EULA, chưa chạy dedicated chơi mạng, không sửa eula.txt. Tiếp theo đóng gói từ clone sạch.

## Mốc 06 · bàn giao nguồn f943447
git clone --single-branch --branch implementation/phong-loi-xi https://github.com/VOVANNAM2812/phong-loi-xi-minecraft.git vào thư mục tạm trống. git status -sb sạch. .\gradlew.bat clean build exit 0 sau 1m16 (dùng cache Gradle máy). python tools/release.py exit 0, 84 entry, hai refmap, 10 âm thanh, đúng JAR remap. Get-FileHash hai bản trùng 8efd5b4d995560ad503bff684d3a72c248fb2f158daec33f918041f5e5625b1e. Đóng gói dist từ clone. python tools/check_kit.py đạt 52/52.
Còn kiểm thử dedicated sau khi chủ server chấp nhận EULA, hai client thật và các ca PARTIAL trong TEST_REPORT. Không sửa main, PR #1 hoặc profile Minecraft. Các mốc đã push trên implementation/phong-loi-xi gồm 4dbef5e, bfaed81, c851e63, a0c5fd6 và f943447. Commit kế tiếp thêm dist và bằng chứng đối chiếu.

## 0.2.0 · năng lượng và dịch chuyển
Từ 1d218d9, tăng trần lên 2.400, giữ tỷ lệ bản cũ, đổi pose_v3 sang unsigned short và HUD theo tỷ lệ. Chỉ cộng phí đào cho tick tunnel có mutation thành công, không tính crater sét. Blink 4 tick, vòng xung điện theo trục dịch chuyển tồn tại 60 tick. .\gradlew.bat -Pqa test runServer exit 0, 10 unit và 2 GameTest đạt. Tiếp tục đo vòng, đối chiếu hiển thị và phí đào trong client Survival thử độc lập.

## 0.2.0 · đối chiếu vòng điện

Đã thử bản nét điện và hai cách vẽ atlas bằng .\gradlew.bat -Pqa -Pfilm runClient ở 960×540 với Complementary Medium. Cả hai lần thử atlas đều exit 0. Lớp phát sáng đơn bị mây che và cháy trắng trên nền trời. Lớp trong suốt có chiều sâu hiện rõ lõi và tia nhưng thiếu sáng. Chỉnh đường cong cường độ và màu, tạo lại bằng java -Xmx256m art/Vortex.java. Tiếp tục đối chiếu khi ghép hai lượt vẽ, thử bay lệch khỏi tâm và kiểm thử phí đào khi có cả hố sét.

## 0.2.0 · camera

Hai lượt vẽ giữ vành điện nổi khi bật mây. Đã thử .\gradlew.bat -Pqa -Pfilm runClient và xem ảnh nhân vật bay lệch khỏi vòng. .\gradlew.bat -Pqa test runServer exit 0 với kiểm thử phá đá khi ngân sách bằng 0, đào thật và đào không khí khi có hố sét. Bổ sung cờ BLINKED trong pose_v3 cho nhân vật vừa dịch chuyển, mở góc nhìn và tăng chiều dài camera trước hàm clipToSpace. Tiếp theo đo ma trận chiếu, khoảng cách, thời gian hồi về ở hai góc nhìn và đóng gói.

## 0.2.0 · kết quả kiểm thử

.\gradlew.bat -Pqa -Pfilm runClient exit 0. Đo khoảng cách từ 4 lên 6,6 và góc dọc 70° lên 88° khi blink, 5,82 và 82,6° khi boost. Xác nhận trả về 4 và 70°, giữ mắt tại chỗ ở ngôi thứ nhất. Thấy 3 vòng cùng tồn tại. Ghép 203 ảnh bằng ffmpeg -framerate 20 -i take-%04d.png -an -c:v libx264 -threads 3 -crf 16 -pix_fmt yuv420p -movflags +faststart demo.mp4, giải mã lại đủ 203 khung. .\gradlew.bat -Pqa test runServer đạt 10 + 2. .\gradlew.bat clean build exit 0, 10 test, JAR remap 1.847.049 byte. python tools/check_kit.py đạt 52/52. Tiếp theo đóng gói, kiểm hash và cập nhật bản cài riêng.

## 0.2.0 · bàn giao nguồn 82bce12

git push origin implementation/phong-loi-xi thành công. python tools/release.py xác minh 89 entry, hai refmap, atlas, 10 OGG và loại lớp QA. Kiểm SHA-256 của 21 tệp dist trên đĩa và git index. JAR 73a0a553e963cda52f5182d9224092498be201fd626b15640613ba89687682f5 khớp bản cài riêng trên Legacy Launcher. Đã cất 0.1.0 trong backup-mods, giữ nguyên shader, cấu hình và save. Chưa chạy lại Legacy với JAR mới, chưa kiểm hai client và các giới hạn trong TEST_REPORT.md. Khi thử bản này qua mạng cần cập nhật cả hai phía.

## 0.2.1 · giữ đà khi boost và dịch chuyển

Từ 4fba7c0, kiểm tra đường nhận phím và Flight.active. Bản cũ xóa vận tốc và yêu cầu xác nhận teleport trước khi tính bước tăng tốc. javap -c -p ServerPlayNetworkHandler cho thấy xác nhận có thể đưa người chơi về tọa độ trước bước bay. Khi đang boost, server đặt vị trí sau kiểm tra đường đi và gửi vị trí cuối qua pose_v3 của bộ điều khiển bay. Giữ phím chính và thêm J cho tổ hợp với boost. .\gradlew.bat -Pqa test runServer đạt 11 unit và 2 GameTest, gồm cả vận tốc sau blink, bước bay 20 block cộng chuyển động và phí 19. Tiếp theo thử đầu vào Z và J trong client QA.

.\gradlew.bat -Pqa -Pfilm runClient exit 0. Ở tick 59 và 67 trò chơi nhận FAST và BLINKED cùng lúc, tốc độ 2,483 và 2,499. ffmpeg -framerate 20 -i take-%04d.png -an -c:v libx264 -threads 3 -crf 16 -pix_fmt yuv420p -movflags +faststart demo.mp4, giải mã đủ 56 khung. .\gradlew.bat clean build exit 0 với 11 unit. Tiếp theo đóng gói bản phát hành, đối chiếu hash và thay JAR của bản cài riêng khi game đã đóng.

## 0.2.1 · bàn giao nguồn 561d642

git push origin implementation/phong-loi-xi thành công cho mã nguồn. python tools/check_kit.py đạt 52/52. python tools/release.py xác minh 89 entry, hai refmap và 10 OGG. Kiểm 21 checksum trong dist và git index. Đã lưu JAR 0.2.0 trong backup-mods, chỉ có một JAR Phong Lôi Xí trong mods. Get-FileHash của bản 0.2.1 trùng dist. Không đổi profile, tùy chọn phím hay save. Còn kiểm phím vật lý với lớp phủ và hai client thật.
