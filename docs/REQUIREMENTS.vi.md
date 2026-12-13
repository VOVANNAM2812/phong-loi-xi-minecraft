# Yêu cầu đã chốt

Chủ sở hữu muốn agent tự tìm kiếm internet và làm mod từ đầu đến sản phẩm thực tế. Không
hỏi lại về các quyết định thiết kế còn thiếu. Tự chọn, ghi lý do và tiếp tục triển khai.
Kit này phục vụ việc giao cho Codex/Arena; việc chuẩn bị kit không có nghĩa mod đã tồn tại.

## Ràng buộc

- Minecraft **Java**, Fabric; hỗ trợ chơi cùng Sodium, Iris và Distant Horizons.
- Tự chọn phiên bản Minecraft phù hợp nhất theo bộ phát hành hiện tại, API, hiệu năng và
  khả năng kiểm thử. So sánh ít nhất 1.20.1, 1.21.1 và một bản Fabric đang được hỗ trợ mới
  hơn nếu có đầy đủ stack. Không tự động chọn bản mới nhất hay hứa hỗ trợ nhiều phiên bản.
- Máy người dùng: RAM hệ thống 16 GB, Intel i5 dòng H, NVIDIA RTX 2050. Chưa biết mã CPU,
  VRAM, công suất GPU, độ phân giải hay màn hình. Nếu chạy tại máy này, kiểm tra thông số
  mà không thu thập serial/tài khoản. Nếu cloud thì ghi rõ không phải benchmark máy người dùng.
- Đồ họa đẹp nhất thực tế có thể dùng: silhouette cánh rõ, nhiều lớp lông, sét phân nhánh,
  phát sáng và vệt bay; cung cấp preset chơi đẹp và preset quay phim, không bật vô hạn mọi thứ.
- Model, texture, SFX, cấu hình và UI cần hoàn chỉnh, không để placeholder trong bản bàn giao.
- Nội dung giao diện và hướng dẫn có tiếng Việt; cung cấp en_us để fallback.

## Gameplay bắt buộc

| ID | Chức năng | Hành vi cần có |
|---|---|---|
| F01 | Năng lực bật/tắt | Trạng thái riêng của người chơi, bung/thu cánh có chuyển tiếp |
| F02 | Bay tự do | Điều khiển tiến/lùi/ngang/lên/xuống, đổi hướng mượt, dùng trong Survival sau mở khóa |
| F03 | Hover | Dừng và giữ độ cao trên không, không trôi liên tục |
| F04 | Tăng tốc/lướt | Gia tốc và giảm tốc mượt, nghiêng cánh, vệt sáng, âm gió và tia sét |
| F05 | Dịch chuyển ngắn | Blink theo hướng nhìn, điểm đến được kiểm tra, có hiệu ứng đầu/cuối |
| F06 | Phóng sét | Ngắm bắn, đánh trúng entity/địa hình, gây sát thương và phá block |
| F07 | Sét diện rộng | Nạp và bùng nổ có vùng báo hiệu, nhiều nhánh sét, sóng xung kích, phá địa hình |
| F08 | Phá núi khi lao | Destructive boost tạo đường hầm lớn theo quãng đường bay thật, có bụi và mảnh vỡ |
| F09 | Survival | Cơ chế thu thập/mở khóa/chế tạo thực sự đạt được, recipe + advancement + hướng dẫn |
| F10 | Creative | Item trên Creative tab và lệnh quản trị để dùng ngay, bỏ chi phí theo cấu hình |
| F11 | Hiệu ứng | Thunder SFX, bung/thu cánh, trail, sét quanh lông, rung camera có thanh chỉnh |
| F12 | Đồng bộ | Lưu năng lực khi thoát/vào, xử lý chết/đổi chiều; người chơi khác thấy đúng trạng thái |

## Mặc định do người soạn chọn cho phần chưa rõ

Đây là đề xuất triển khai, không phải hành vi đã thấy hết trong video. Agent có thể điều
chỉnh số liệu sau playtest và ghi vào docs/DESIGN_DECISIONS.md.

- Singleplayer là ưu tiên; kiến trúc hỗ trợ dedicated server và hai client. Server/client
  đều cài mod để có gameplay và cánh đồng bộ. Sodium/Iris là dependency phía client.
- Năng lực gắn với người chơi sau khi dùng vật phẩm “Ấn Phong Lôi”; không chiếm ô giáp ngực.
  Vật phẩm mở khóa có recipe từ vật liệu vanilla thu thập được, thêm chiến lợi phẩm do
  agent thiết kế nếu cần; không phụ thuộc một mob tùy chọn không có trong modpack.
- Năng lượng “Phong Lôi” tái tạo; boost/blink/sét tiêu hao và có cooldown. Creative bỏ
  chi phí. Survival cho bay liên tục ở tốc độ thường; hết năng lượng thì hạ cánh/glide.
- Phím đề xuất: V bật/tắt, H hover, giữ Left Alt boost, R blink, G phóng sét, giữ C sét AoE,
  B bật/tắt destructive boost. Tất cả remap được, tránh chiếm chuột trái/phải cơ bản.
- F08 chỉ phá núi khi **boost + chế độ phá địa hình đang bật**, có chỉ báo HUD; bật sẵn
  trong world demo. Bay chậm/hover không tự xóa nền nhà. Chủ server có cấu hình cho phép.
  Sét phóng và AoE vẫn có phá block theo yêu cầu, giới hạn bởi vật liệu và bán kính.
- Đề xuất ban đầu: thường 12–18 block/s, boost 40–60 block/s, blink 16–24 block; đường
  hầm bán kính 4–6 block, AoE 8–12 block. Các số này là đầu vào thử nghiệm, không bảo đảm FPS.
- Không phá bedrock, barrier, portal frame, command blocks hoặc block entity có đồ theo
  mặc định. Cấu hình blacklist/whitelist rõ ràng; obey quyền server và protection API khi có.
- Có damage sét; lửa là tùy chọn, mặc định tắt để không làm nhiễu hiệu ứng. PvP do server chọn.
- Cánh thích ứng skin/giáp, không thay model nhân vật thành nhân vật phim. Không thêm rồng,
  trận pháp kiếm, nhân vật hoặc boss chỉ vì chúng có trong cảnh phụ.

## Bàn giao bắt buộc

1. Repo có source hoàn chỉnh, Gradle Wrapper, lock/version manifest và build tái lập được.
2. Model nguồn chỉnh sửa được (ví dụ Blockbench JSON) và texture PNG nguồn/atlas.
3. SFX OGG gốc, sound events và tài liệu cách tạo/giấy phép; không cắt nhạc từ TikTok.
4. File JAR remap chạy được, version, SHA-256 và release notes.
5. Cấu hình mod + Sodium/Iris/DH + shader được chọn, chỉ dùng key tồn tại ở bản đã pin.
6. Hướng dẫn cài, phím, Survival, Creative, cách giảm tải và xử lý lỗi bằng tiếng Việt.
7. Test report có lệnh/log, ảnh/video in-game thật và giới hạn còn tồn tại.
