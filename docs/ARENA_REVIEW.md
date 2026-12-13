# Review độc lập của Arena — 2026-12-13

> **Lưu trữ lịch sử:** Review mô tả trạng thái tại commit 21a82d6; sau đó đã thêm
> một primitive Java độc lập, chưa tích hợp Fabric. Xem PROGRESS.md và TEST_REPORT.md
> để biết trạng thái hiện tại. Các ước lượng thị giác và nhận định tương thích là đề xuất,
> không phải phép đo hay kết quả xác minh stack.

> **Trạng thái đã xác minh:** repo hiện chỉ là **kit** (tài liệu, prompt, ảnh tham chiếu,
> script trích ảnh). Chưa có mã Java, Gradle project, `fabric.mod.json`, model/texture/audio,
> `docs/VERSION_DECISION.md` hay `config/stack.lock.json`. Tài liệu này là review của kit và
> đề xuất kiến trúc/vertical slice — **không phải review implementation**, vì chưa có code để review.
> Mọi nhận xét thị giác dưới đây dựa trên ảnh đã mở thật bằng công cụ xem ảnh:
> `references/contact-sheets/essential.jpg`, `wing-poses.jpg`, `burst-sequence.jpg` và các
> keyframe full-size `V04_00000ms_front_hover`, `V04_02000ms_back_spread`,
> `V04_04000ms_wing_detail`, `V02_07000ms_wings_ring`, `V02_08000ms_cyan_speed`,
> `V04_19000ms_blink_ring`.

## 1. Phân biệt yêu cầu/đề xuất với code thật

| Loại | Nội dung |
|---|---|
| Yêu cầu đã chốt (REQUIREMENTS F01–F12) | Cánh lông có animation, flight/hover/boost/blink/sét/AoE, Survival unlock + Creative, phá núi thật, thunder/trail/camera shake, đồng bộ server |
| Đề xuất chưa kiểm chứng | Mọi con số: tốc độ 12–18/40–60 block/s, blink 16–24, bán kính hầm 4–6, AoE 8–12, budget 128–256 block/tick, preset RTX 2050, Xmx 6 GB. Kit đã ghi rõ đây là "đề xuất cần đo" — giữ nguyên trạng thái đó |
| Code thật đã implement | **Không có.** `find` toàn repo không thấy file `.java`, `*.gradle`, `gradlew`, `fabric.mod.json`. PROGRESS.md tự xác nhận "Not started: actual Minecraft mod" |

Kit làm tốt việc tự khai báo trạng thái (AGENTS.md dòng 3, PROGRESS.md, KIT_VALIDATION.md).
Rủi ro chính không nằm ở kit mà ở bước triển khai: agent tiếp theo dễ "đọc lướt" các con số
đề xuất và biến chúng thành hằng số cứng mà không đo. Review này giữ nguyên phân loại trên.

## 2. Mười vấn đề tác động cao cần xử lý khi triển khai

Vì chưa có code, các mục dưới là **rủi ro trong chính brief** (kèm vị trí tài liệu), không phải
bug đã tồn tại trong code. Không bịa tên class/lệnh.

1. **Version tuple chưa khóa (G0 blocker).** Chưa có `docs/VERSION_DECISION.md` và
   `config/stack.lock.json`. RESEARCH_SOURCES.md đã cảnh báo đúng: "minimum versions alone DO NOT
   prove a compatible tuple". Rủi ro thực tế: chọn từng mod theo "latest" riêng lẻ → Iris/Sodium
   lệch nhau, DH đòi Iris ≥ 1.7 + shader hỗ trợ DH. Yêu cầu: một tuple duy nhất, artifact + SHA-256
   đầy đủ, và trạng thái tách riêng declared/resolved/built/launched/playtested (ACCEPTANCE G0).
2. **Dedicated-server isolation chưa có cấu trúc ép buộc.** ARCHITECTURE yêu cầu tách
   common/server với client, nhưng chưa có layout project (split source set, entrypoint riêng trong
   `fabric.mod.json`) để biến yêu cầu thành rào chắn kỹ thuật. Lỗi kinh điển: code common tham chiếu
   class client (keybind, render hook) → dedicated server crash `NoClassDefFoundError`. Nên khóa ngay
   từ skeleton: source set `client` riêng, entrypoint client chỉ cho render/input, và gate G1 phải
   boot dedicated server thật.
3. **Packet schema/versioning còn thiếu chi tiết.** ARCHITECTURE nói "Packet có schema và version"
   nhưng chưa định nghĩa: kênh payload, byte version + hành vi khi lệch (disconnect kèm message, không
   im lặng desync), giới hạn kích thước/tần suất. Rate limit được nhắc nhưng không có tham số cụ thể
   (token bucket theo tick). Không có các chi tiết này, packet giả/spam là lỗ hổng đầu tiên.
4. **Flight validation vs. kiểm tra movement của vanilla.** Server phải validate movement, nhưng kit
   chưa nói cơ chế reconcile cho tốc độ boost 40–60 block/s (≈3 block/tick). Vanilla có thể kéo ngược
   (rubber-band) hoặc kick "moved too quickly". Cần thiết kế tường minh: server mô phỏng envelope tốc
   độ của mod, reset `fallDistance` khi deploy/retract đúng ý đồ (ACCEPTANCE G2 đã yêu cầu kiểm tra
   "không giữ flight flag hoặc miễn fall damage ngoài ý muốn" — cơ chế chưa được chỉ định).
5. **Toán budget phá núi cần kiểm lại ở biên trên.** ARCHITECTURE gợi ý 128–256 block/tick. Ước lượng
   capsule: bán kính 5, 3 block/tick → π·25·3 ≈ 235 block/tick; bán kính 6 → ≈ 339 block/tick, vượt
   dải gợi ý. Nghĩa là ở cấu hình boost + hầm rộng nhất, đường "queue chậm → giảm tốc" sẽ kích hoạt
   liên tục. Ngoài ra scan (đọc block state) và mutation là hai ngân sách khác nhau — kit chỉ cho một
   con số. Cần tách budget scan/mutation/network và đo MSPT thật trước khi chốt.
6. **Đồng bộ DH LOD sau khi phá địa hình.** ARCHITECTURE mục 6 yêu cầu kiểm tra DH cập nhật sau phá
   núi, chỉ dùng hook công khai. Nếu không có hook công khai phù hợp, LOD có thể hiển thị núi chưa bị
   phá trong khi terrain thật đã có hầm (hoặc ngược lại). Cần quyết định fallback rõ ràng từ đầu
   (chấp nhận stale LOD trong N giây / ép re-upload section) và ghi vào known limitations, thay vì
   để thành bất ngờ khi playtest.
7. **Render depth/alpha và Iris: cần chốt cách gắn renderer.** Kit yêu cầu giữ depth test, xử lý
   transparency/sorting, không phá Iris — đúng nhưng chưa chọn kiến trúc. Khuyến nghị: gắn cánh như
   feature renderer của player (kế thừa pose/visibility, Iris xử lý như entity geometry) thay vì
   overlay `WorldRenderEvents` tách rời; ribbon sét/trail additive phải nằm đúng render phase để
   không sort sai với nước/terrain trong suốt. First-person: cánh không được che màn hình.
8. **Preset RTX 2050 là đoán, chưa đo — VRAM là rủi ro đầu tiên.** Bảng preset trong ARCHITECTURE
   tự ghi "đề xuất cần đo". Laptop RTX 2050 thường 4 GB VRAM; DH 64–96 chunks + shader medium/high
   ở 1080p có thể vượt VRAM trước khi FPS thành vấn đề. Thứ tự đo nên là: VRAM lúc khởi động có DH →
   frame time → mới nói FPS. Không công bố FPS nào cho đến khi chạy đúng máy đích.
9. **Overdraw từ trail/sét additive.** Keyframe `V02_08000ms_cyan_speed` cho thấy vệt cyan phủ gần
   kín khung hình. Nếu implement bằng quad additive lớn, overdraw sẽ giết FPS trên RTX 2050. Kit nhắc
   batching/cap nhưng chưa đặt ngân sách overdraw cụ thể (chiều rộng ribbon theo world-space, số ribbon
   đồng thời tối đa, fade theo khoảng cách). Xem mục 3 để biết hình đúng: vệt là **đường mảnh**, không
   phải tấm phủ.
10. **Đường mở khóa Survival còn trống.** F09 yêu cầu recipe/advancement/loot thật, nhưng nguyên liệu
    vẫn để agent tự chọn. Rủi ro: recipe khó kiếm hoặc advancement không bắn đúng sự kiện (craft thay
    vì use), khiến edge case relog/chết khó test. Khuyến nghị: chỉ dùng vật liệu vanilla thu thập được
    không cần mob tùy chọn, advancement bắn khi **dùng** item, và viết test cho relog sau khi unlock.

## 3. Chỉnh hình theo reference (từ ảnh đã xem)

### Silhouette và lông

- **V04 0s (`front_hover`)**: cánh rộng khoảng 2.5–3× bề rộng vai, dựng hình chữ V nông (dihedral
  ~10–15°), lông chính (primary) dài và **tách khe ở đầu mút** — khe hở giữa các lông mút đọc tốt hơn
  quạt liền ở khoảng cách xa. Hover (`V04 12s`) dựng V cao hơn (~20–30°), thân thẳng đứng.
- **V04 4s (`wing_detail`)**: cánh không mượt — ít nhất **hai hàng lông chồng** (coverts + primaries),
  có mảng đồng/amber xen kẽ teal, và nhánh sét trắng chạy **dọc theo trục lông**, không ngẫu nhiên
  trên mặt cánh. Đây là chi tiết phân biệt cánh lông với cánh màng: sét phải bám theo hướng lông.
- **V04 2s (`back_spread`)**: nhìn từ sau, lõi vàng-trắng rực ở hai bả vai, lông ngoài tối xanh-teal.
  → Gradient màu: vàng tập trung ở gốc (~40% span đầu), 60% ngoài là teal/cyan tối. Đừng rải vàng đều
  khắp cánh; vàng đều sẽ mất điểm nhấn gốc cánh.
- **V04 14s (`forward_flight`)**: khi lao, cánh quét ngược (~30–40° sweep), mảng đồng/amber chiếm ưu
  thế ở cánh gần camera. Boost pose ≠ cruise pose thu nhỏ — phải có sweep riêng.

### Cân bằng cyan/gold

- Cyan là màu chủ đạo của chuyển động (`V02 8s`, `V04 18s`): vệt sáng cyan mạnh, đường vàng-trắng mảnh
  ở rìa dưới. Gold là màu của **gốc và lõi** (`V04 2s`, `V02 7s` vòng năng lượng: lõi trắng, viền vàng,
  trong cyan). Tỉ lệ gợi ý: cyan ~60%, trắng ~25%, vàng ~15% trên diện tích phát sáng; vàng tăng tỉ lệ
  chỉ trong khoảnh khắc deploy/cast.
- Bảng màu kit (`#102A39/#164653`, `#1EC7D7`, `#E7FFFF`, `#DDA044/#FFE5A1`) khớp với ảnh đã xem —
  giữ nguyên, nhưng ghi rõ đây là màu chọn bằng thị giác, chưa đo colorimeter (kit đã tự ghi).

### Animation và timing (từ sequence sheet đã xem)

- **Burst V04 4.5–6.5s (bước 0.25s)**: 4.5s vệt sét mảnh trắng dài ngang trời; 4.75s nhân vật nhỏ với
  vệt sau lưng; 5.0–5.25s vệt hội tụ thành dải sáng ngang; 5.5–6.0s vệt tắt gần hết (chỉ còn trời);
  6.25–6.5s nhân vật nhỏ bay xa trên mặt nước. → Vòng đời vệt sáng: **~0.5–0.75s rực, tắt trong
  ~0.5s**. Trail trong game nên có lifetime 0.3–0.6s, fade-out nhanh — không để vệt tồn tại hàng giây.
- **V04 18s (`lightning_trail`)**: vệt là nhiều đường mảnh song song phía sau, không phải một tấm.
  Trail renderer: ribbon mỏng, số lượng ít (3–6 đường), alpha fade theo tuổi.
- **V04 19s (`blink_ring`)** và **V02 7s (`wings_ring`)**: vòng sét **không đều** — méo, có nhánh filament
  nhỏ, lõi trắng + viền vàng + trong cyan. Vòng blink nên méo và có nhánh, không phải torus hoàn hảo;
  vòng AoE telegraph có thể đều hơn nhưng vẫn nên có nhánh ở burst.
- Deploy/retract: clip không có đủ chuyển tiếp thu→bung (kit đã ghi rõ). Tự thiết kế: deploy ~0.6–0.8s
  với easing-out, lông có trễ phụ (secondary motion) từ gốc ra mút; retract nhanh hơn deploy.

### Giảm overdraw

- Vệt/trail dùng ribbon world-space mỏng, **không** quad phủ màn hình; giới hạn số ribbon đồng thời
  (gợi ý ≤ 32 cho trail, ≤ 8 cho burst) và fade theo khoảng cách camera.
- Sét phân nhánh: batch thành một draw call theo event, seed ổn định trong event (kit đã yêu cầu),
  jitter ít theo khung — vừa đúng hình (sét trong clip có hướng, không nhiễu loạn toàn màn hình).
- Giảm hạt phụ trước khi giảm mesh cánh/core sét (kit đã nêu nguyên tắc này — giữ).

## 4. Vertical slice đề xuất (thứ tự làm, mỗi bước chạy được)

1. **G0 — Version tuple**: `docs/VERSION_DECISION.md` + `config/stack.lock.json`, so sánh
   1.20.1 / 1.21.1 / bản mới hơn có đủ stack; chốt **một** tuple có artifact + hash.
2. **Skeleton**: Gradle project thật, split `client` source set, entrypoint tách client/server,
   smoke build + dedicated server boot không lỗi client class (G1).
3. **Slice 1 — mở khóa → bung cánh → bay → hover**: item "Ấn Phong Lôi" (recipe vanilla + advancement
   khi dùng), state machine LOCKED→DEPLOYING→ACTIVE→RETRACTING, flight/hover server-authoritative,
   cánh render được **không shader** (feature renderer, depth test, emissive fallback).
4. **Slice 2 — boost + phá núi có ngân sách**: swept capsule, tách budget scan/mutation, blacklist,
   backpressure giảm tốc, kiểm tra DH LOD sau phá (mục 6 ở trên).
5. **Slice 3 — blink/sét/AoE**: packet intent + server validate (range/cooldown/energy/rate limit),
   vòng blink méo có nhánh, sét projectile có hit thật.
6. **Slice 4 — VFX/SFX**: trail ribbon mỏng, thunder OGG gốc, camera shake có thanh chỉnh, HUD.
7. **G3/G4 — ma trận shader/DH + đo thật trên máy đích**: từng lớp một, ghi VRAM/frame time/MSPT,
   không công bố FPS nếu chưa đo.

Không làm trong slice: rồng, trận pháp kiếm, boss/pet từ cảnh phụ V02 (kit đã loại khỏi phạm vi).

## 5. Patch này chứa gì và đã kiểm tra gì

- `docs/ARENA_REVIEW.md` (file này): review độc lập + đề xuất trên.
- `tools/check_kit.py`: script kiểm tra kit chỉ dùng thư viện chuẩn Python (không cần OpenCV/Pillow),
  kiểm tra manifest JSON, SHA-256 + kích thước JPEG của 41 frame, đối chiếu extraction-plan ↔
  frames.json, contact sheet và 27 link Markdown tương đối.
- **Kết quả chạy thật** (2026-12-13, Python 3.11.2): `python3 tools/check_kit.py` → **52 passed,
  0 failed, exit 0**. Khớp với báo cáo KIT_VALIDATION.md (41 ảnh, 27 link) — xác minh lại độc lập,
  không sao chép kết luận.
- **Chưa kiểm tra** (ngoài phạm vi môi trường này): build Java/Gradle, chạy game, shader/DH,
  benchmark — tất cả vẫn NOT RUN theo ACCEPTANCE. Không có kết luận nào về FPS hay tương thích stack.

## 6. Handoff cho Codex

- **Patch**: review này + `tools/check_kit.py` + mục PROGRESS.md mới. Không sửa code gameplay vì chưa có code.
- **Lý do**: kit tốt nhưng các con số đều là đề xuất; rủi ro lớn nhất là agent biến đề xuất thành hằng
  số cứng và chọn version tuple theo "latest" từng mod. Cần G0 trước mọi code.
- **Giả định**: agent triển khai có internet tới Modrinth/Fabric để khóa artifact; máy đích có GPU để
  đo G3/G4; nếu không, mọi kết quả render/benchmark ghi NOT RUN.
- **Phần chưa test**: toàn bộ G0–G4. Việc đầu tiên của Codex là VERSION_DECISION + stack.lock, không
  phải viết gameplay.
