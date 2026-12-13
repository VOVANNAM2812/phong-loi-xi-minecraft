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
