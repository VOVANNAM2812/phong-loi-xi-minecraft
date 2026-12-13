# Progress / handoff

## Completed: reference and prompt kit

- Owner requirements captured; unspecified design choices have defaults.
- Metadata compared for all five owner-supplied videos; V02 highest raster/frame rate.
- Visual references reviewed; highest raster clip rotated correctly for extraction.
- Curated keyframes, sequence sheets, manifests and Vietnamese prompts prepared.
- Research starting sources and model recommendations checked 2026-12-13.

## Not started: actual Minecraft mod

No Java implementation, runtime model, texture, sound, playable JAR, shader presets or
Minecraft playtests exist yet. Proposed performance numbers are not benchmarks.
No soundtrack analysis was performed. Reference images are not redistributable runtime assets.

## Next action for implementing agent

Read prompts/00_MASTER_CODEX.vi.md. Research and write docs/VERSION_DECISION.md and
config/stack.lock.json, create a real Fabric project, build an initial skeleton, then
implement gameplay and original assets. Continue through all acceptance gates without
asking the owner to make design choices already delegated to the agent.

Append each milestone's command, result, commit and next action below. Keep blockers
separate from completed results and preserve NOT RUN test statuses until actually run.

## 13/12/2026 · G0 nghiên cứu
git status -sb, git remote -v, git ls-remote --heads origin xác nhận main 8e416e2. git switch -c implementation/phong-loi-xi. Đọc 41 dòng metadata, mở essential, 10 ảnh chính và 3 sequence. python run/research.py và python run/lock.py (script tạm, GET mô tả trong VERSION_DECISION) lấy metadata và kiểm hash file. java -version qua Temurin 21.0.13.1 độc lập. nvidia-smi báo 4 GiB, RAM khả dụng lúc kiểm tra dưới 1 GiB. Tiếp theo build nền, chưa chạy game.

## Build nền (sau 4dbef5e)
Gradle 8.14 wrapper --gradle-version 8.14 --distribution-type all --gradle-distribution-sha256-sum lấy từ services.gradle.org. .\gradlew.bat clean build exit 0 sau 4m37, remapJar chạy, test NO-SOURCE. Loom cảnh báo package-info trùng giữa 2 module tag upstream. Chưa playtest. Tiếp theo gameplay.
