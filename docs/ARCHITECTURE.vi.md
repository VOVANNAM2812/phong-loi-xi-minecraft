# Định hướng kỹ thuật để agent kiểm chứng

Đây là thiết kế khởi đầu. Agent phải đối chiếu API với phiên bản đã chọn, không sao chép
tên class/hook giả vào code. Không ghim Minecraft trước khi hoàn tất nghiên cứu stack.

## Gameplay và mạng

Tách common/server (năng lực, năng lượng, cooldown, unlock, movement, damage, block changes)
với client (input, animation, renderer, particles, âm thanh, HUD, camera shake). Đảm bảo
dedicated server khởi động được mà không resolve class client. Packet có schema và version.
Client gửi ý định dùng kỹ năng; server kiểm tra quyền, cooldown, range, energy, dimension,
trạng thái chết/ngồi xe và rate limit. Không tin client gửi danh sách block/vị trí hit.

State machine: LOCKED → INACTIVE → DEPLOYING → ACTIVE (FLIGHT/HOVER/BOOST) → RETRACTING;
blink và cast có trạng thái ngắn hạn. Hủy đúng khi chết, đổi dimension, disconnect hoặc
hết điều kiện. Nội suy animation theo tick, không buộc logic vào FPS.

Lưu năng lực và cấu hình người chơi bền vững bằng API phù hợp bản đã chọn. Đồng bộ chỉ
đến client theo dõi player; giới hạn packet, dùng seed/ability id để tái tạo VFX thay vì
gửi mọi hạt. Server quyết định hit và phá block; client prediction có reconciliation.

## Phá núi phải hoạt động thật và có ngân sách

Ở 60 block/s và bán kính 5 block, số block tiếp xúc có thể lên hàng nghìn mỗi giây.
Không gọi một loạt explosion vô hạn, không tạo hàng nghìn falling-block entity/item drop.

1. Tạo swept capsule/cylinder từ vị trí hợp lệ cũ tới vị trí dự kiến mới, tránh chỉ kiểm
   tra hai đầu khiến bỏ sót block khi bay nhanh. Culling bằng AABB, lọc vật liệu, deduplicate.
2. Hàng đợi block có trần tổng, giới hạn theo tick/toàn server/người chơi và giới hạn thời
   gian xử lý. Gợi ý khởi đầu 128–256 block/tick; đo lại bằng profiler. Giới hạn scan nữa,
   không chỉ mutation. Khối lượng vượt ngân sách phải giảm tốc hoặc chờ mở đường.
3. Mọi mutation và damage trên server thread. Chỉ tính toán dữ liệu bất biến ở background
   nếu API cho phép. Không truy cập live world không an toàn từ worker.
4. Không cho player xuyên khối chưa xóa. Nếu queue bị chậm, clamp movement ở khoảng trống
   đã kiểm tra; không đặt player mắc trong đá. Block không phá được làm dừng/đổi hướng hợp lý.
5. Không force-load vô hạn; dừng hoặc giảm tốc ở chunk chưa nạp, world border và build limit.
   Distant Horizons chỉ vẽ LOD, không biến núi xa thành terrain va chạm đã nạp.
6. Gộp dirty section/update và mạng theo khả năng API. Kiểm tra DH cập nhật sau phá địa hình;
   chỉ dùng hook công khai được tài liệu hóa nếu cần, không rebuild toàn thế giới mỗi tick.
7. Dùng debris particles/instanced geometry có giới hạn; loot mặc định rút gọn cho phá núi,
   có cấu hình rõ, không tạo item storm. Tôn trọng block entity/claim bảo vệ.
8. Sét projectile và AoE chia sẻ dịch vụ destruction; tính mỗi hit một lần, chống damage
   lặp vô hạn và kiểm tra line-of-sight nếu thiết kế yêu cầu.

## Cánh và render

Ưu tiên mesh cánh lông nhiều tầng, gốc kim loại ánh vàng, lông xanh đen/teal, cạnh phát
sáng cyan, nhánh sét trắng vàng chạy dọc gốc. Không thay bằng hai tấm elytra phẳng.
Khung xương có root/shoulder/elbow/tip trái và phải; các nhóm lông chuyển động có trễ.
Lập pose deploy, idle, hover, cruise, boost, turn, cast, retract và blend mượt.

Tách lớp mesh opaque/cutout, emissive và ribbon lightning/trail trong render phase phù
hợp bản đã chọn. Giữ depth test để sét/cánh không xuyên núi; xử lý transparency/sorting,
fog, shadow, third-person front/back và first-person che màn hình. Khôi phục render state.
Không phụ thuộc shader replacement toàn màn hình làm hỏng Iris. Full-bright chỉ là emissive;
bloom và chiếu sáng màu phụ thuộc shader. Nếu shader không cho custom entity phát sáng như
ý muốn, có fallback bằng geometry/texture sáng và tài liệu hạn chế, không hứa chiếu sáng thật.

Sét: polyline có nhánh, core trắng + viền cyan/vàng mảnh, seed ổn định trong một event,
ít jitter theo khung; dùng vertex strips/batching thay hàng trăm entity. Trail dùng ring
buffer, thời gian sống và độ dày theo tốc độ. Camera shake decays, có intensity và tắt.
SFX có distance attenuation, giới hạn voice, pitch variation; thunder không chồng quá nhiều.

Render LOD độc lập với DH: gần đầy lông/sét, trung giảm nhánh, xa silhouette đơn giản.
Culling theo khoảng cách/frustum và particle cap toàn client. Texture atlas 256–512 là
điểm bắt đầu, tăng khi bằng chứng hình cho thấy cần; không dùng 4K cho từng lông cánh.

## Preset cho máy người dùng

Đây là **đề xuất cần đo**, không phải cấu hình đã chạy hay benchmark RTX 2050:

| Mục | Beautiful Play (mặc định) | Cinematic (tùy chọn) |
|---|---|---|
| Độ phân giải thử | 1920×1080; giảm render scale nếu cần | 1920×1080 trở lên khi GPU cho phép |
| Vanilla render / simulation | 8–12 / 6–8 chunks | 12–16 / 6–8 chunks |
| DH distance | 64–96 chunks, CPU thấp | 128–192 khi đã tạo LOD và còn RAM |
| Shader | DH-compatible, medium/high tùy đo | preset cao hơn, tự đo VRAM |
| RAM JVM | khởi đầu Xmx 6 GB | chỉ tăng sau đo; chừa RAM cho Windows |
| VFX | ưu tiên cánh/sét chính, giảm hạt phụ trước | nhiều nhánh/trail dài hơn, vẫn cap |
| Mục tiêu tham khảo | 45–60 FPS nếu đạt; công bố số thật | chất lượng ảnh, không hứa FPS |

Xác minh VRAM thực tế. Không quy tất cả RTX 2050 cùng hiệu năng. Tránh shader path tracing
nặng làm mặc định, texture quá lớn hay JVM 12–16 GB trên máy RAM 16 GB. Đo frame time,
1% low, heap/GC, VRAM và server MSPT; phân biệt chunk generation stutter với render VFX.
Không tạo file config bằng key phỏng đoán: lấy file do đúng bản mod sinh ra và sửa key thật.
