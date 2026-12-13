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

## 2026-12-13 — Arena independent review (branch arena/4b63b3c2-phong-loi-xi-minecraft)

- Reviewed kit only: no Java/Gradle/fabric.mod.json/VERSION_DECISION/stack.lock exist yet;
  this is not an implementation review. See docs/ARENA_REVIEW.md for the top-10 risks,
  reference-grounded visual tuning and the proposed vertical slice.
- Added tools/check_kit.py (stdlib-only): JSON manifests, SHA-256 + JPEG dimensions of all
  41 frames, extraction-plan <-> frames.json cross-check, contact sheets, 27 relative
  Markdown links. Command: `python3 tools/check_kit.py` -> 52 passed, 0 failed, exit 0.
- Visual notes grounded in images actually opened: essential.jpg, wing-poses.jpg,
  burst-sequence.jpg, V04_00000ms_front_hover, V04_02000ms_back_spread,
  V04_04000ms_wing_detail, V02_07000ms_wings_ring, V02_08000ms_cyan_speed,
  V04_19000ms_blink_ring.
- NOT RUN unchanged: G0-G4 (no version decision, no build, no game, no shader/DH, no benchmark).
- Next action for implementing agent: G0 version decision + config/stack.lock.json first,
  then skeleton with client/server split, then vertical slice per ARENA_REVIEW.md section 4.
