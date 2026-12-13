# Nghiệm thu — bằng chứng thật theo từng cổng

Ban đầu tất cả kiểm tra mod dưới đây là **NOT RUN**. Kit chỉ đã kiểm tra ảnh, file tài liệu,
liên kết nội bộ và cấu trúc giao việc. Agent triển khai cập nhật test report bằng kết quả thật.

## G0: Nghiên cứu và môi trường

- VERSION_DECISION có nguồn, ngày, so sánh và tuple phiên bản cụ thể; stack.lock khớp file thật.
- Kiểm tra Java/Gradle đúng phiên bản; build wrapper từ nguồn chính thức, không link giả.
- Game instance/world test tách biệt save và modpack đang chơi.

## G1: Build và server

- `gradlew.bat clean build` trên Windows hoặc `./gradlew clean build` trên môi trường phù hợp.
- Lệnh cụ thể, exit code, log; JAR remapped có fabric.mod.json, classes và tài nguyên.
- Kiểm tra dedicated server khởi động không lỗi client class, server dừng bình thường.
- Test ý nghĩa cho cooldown/energy/packet validation, swept collision và destruction budget.
  Kiểm tra block blacklist, queue dedup, tick time budget và state persistence. Không viết
  test chỉ khẳng định cùng literal đã gán trong implementation.

## G2: Gameplay tích hợp

| Kịch bản | Tiêu chí |
|---|---|
| Creative mới | Lấy item được, bật cánh và dùng mọi skill ngay |
| Survival mới | Recipe/loot có đường đạt được; mở khóa và cooldown hoạt động |
| Flight + hover | Điều khiển đủ hướng, đứng yên, không bị server kéo ngược liên tục |
| Boost | Gia tốc, bank, trail, âm thanh, energy; không xuyên chunk chưa nạp |
| Blink | Range và cooldown đúng, không kẹt trong đá/bedrock hoặc ra ngoài world border |
| Projectile + AoE | Hit/damage thực sự, block thay đổi đúng, không damage lặp vô hạn |
| Phá núi | Tạo đường hầm rộng trong terrain thật, không chỉ particle; queue chậm thì giảm tốc |
| Cạnh đặc biệt | Bedrock, block entity có đồ, nước/lava, Nether/End, portal, chết, relog |
| Tắt năng lực | Retract mượt, không giữ flight flag hoặc miễn fall damage ngoài ý muốn |
| Hai client | Cánh/skill/terrain đồng bộ, người chưa unlock không tự dùng qua packet |

## G3: Render/shader

Ma trận thực thi, không đánh dấu PASS chỉ vì đã biên dịch:

| Cấu hình | Bằng chứng |
|---|---|
| Fabric + API + mod | Cánh và sét render được không shader |
| + Sodium | Không hỏng renderer/particles/culling |
| + Iris, shader tắt | Không lỗi state và render phase |
| + shader chính | Emissive, transparency, depth, fog, bloom/giới hạn được ghi rõ |
| + DH | Terrain LOD, chuyển near/far, daylight/night/storm và sau phá núi |
| Shader phụ nếu công bố | Kiểm tra riêng exact tuple, không suy từ shader chính |

Chụp ảnh thật: cánh trước/sau, ban ngày/đêm, deploy/retract, hover, boost, blink, projectile,
AoE, núi trước/sau. So với keyframe bằng contact sheet. Video demo 30–60 s nếu có công cụ.
Kiểm tra first person, third-person back/front, FOV, giáp, shader reload, dimension reload.
Không gọi ảnh dựng/ảnh AI/ảnh TikTok là ảnh Minecraft playtest.

## G4: Hiệu năng và bàn giao

- Warmup 2 phút, đo ít nhất 60 s ở idle, bay, boost xuyên địa hình đã nạp, AoE và tạo chunk.
  Ghi hardware thật, resolution, preset, seed/world, mod versions; tách warmed LOD và mới tạo.
- Báo average FPS, 1% low/frame-time p95/p99, heap/GC, VRAM nếu đo được, server MSPT/TPS.
  Nếu chạy cloud không GPU thì ghi NOT RUN render benchmark, không thay bằng số ước đoán.
- VFX cap, destruction queue bounded và không tăng memory liên tục khi spam kỹ năng.
- Gói phát hành `dist/`: JAR + SHA256SUMS, config/preset thật, install guide, manifest,
  model/texture/audio sources hoặc link source commit, licenses và release notes.
- Hướng dẫn VI có Java version, Fabric install, thư mục mods/config/shaderpacks, file nào
  chỉ client, file nào server, phím, recipe, lệnh thật, rollback cấu hình và crash log.
- Không bundle game JAR, shader/mod bên thứ ba hoặc ảnh reference trái giấy phép. Nếu cần
  tải ngoài, có URL chính thức và hashes; script không sửa profile cá nhân ngầm.
- Chạy lại từ clean clone + wrapper để xác nhận build. Danh sách known limitations trung thực.

Nếu môi trường thiếu GUI/game login hoặc quyền mạng, vẫn hoàn tất source/assets/build khả
thi, nêu chính xác phần chưa kiểm chứng và cung cấp checklist/lệnh chạy. Không xác nhận đã
“hoàn thành tất cả” khi điều kiện quan trọng còn NOT RUN. Không tự sửa EULA cho người dùng.
