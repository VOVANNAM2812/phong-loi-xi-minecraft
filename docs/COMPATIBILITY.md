# Ma trận chạy thực tế · 13/12/2026

Máy Windows, i5-11400H, RAM 16 GB. OpenGL báo NVIDIA GeForce RTX 2050, driver 572.42. Minecraft Java 1.21.1, Fabric Loader 0.20.1, API 0.116.19, Loom dev (remap khi chạy). Mỗi lượt mở thế giới riêng, dùng script QA gửi packet. Cột kết quả chỉ nói về cảnh đã chạy.

| Lượt | Kết quả | Ảnh / log |
|---|---|---|
| Fabric, API, Phong Lôi Xí | Bung, giữ y, bắn, AoE, lao, blink và thu. Mặt sau đọc rõ từng lớp, mặt trước thấy ít sét hơn | [Nền](evidence/base/results.txt) |
| Thêm Sodium 0.6.13 | Có cánh, tia, trail. Client chạy hết 230 tick QA | [Sodium](evidence/sodium/results.txt) |
| Thêm Iris 1.8.8, shader chưa chọn | Có cánh. Có khoảng trống khi mesh đang cập nhật tại burst | [Iris](evidence/iris/scene-113.png) |
| Bật Complementary Reimagined r5.10.1 | Iris nhận MEDIUM, có bóng, màu trời, độ tương phản sét thay đổi. Thấy đường hầm ở góc nhìn thứ nhất | [Shader](evidence/shader/scene-190.png) |
| Thêm Distant Horizons 2.4.5-b | DH báo renderer setup complete. Ở 1080p, nhìn xuyên hầm từ phía đối diện. Không đo riêng độ trễ cập nhật LOD xa | [DH](evidence/full/scene-190.png) |

Ở lượt shader, Iris báo biến chưa nhận diện BIOME_PALE_GARDEN, BIOME_SULFUR_CAVES, BIOME_ICE_CAVES, endFlashIntensity và một mục block.10104. Lượt thử Overworld vẫn vào game. Không xác nhận hiệu ứng End, biome khác hay tương thích mọi shader. Có cảnh báo remap của Loom cho mixin bên thứ ba. Không sửa shader, không dùng postprocessor thay thế. Cấu hình Sodium giảm trì hoãn cập nhật chunk cho hai preset. Vẫn có thể thấy khoảng trống trong lúc client dựng lại section.

Preset lấy khóa từ sodium-options.json, iris.properties và DistantHorizons.toml do từng bản sinh ra trong run/qa-client/config. Option MEDIUM/HIGH đọc trực tiếp từ shaders/shaders.properties trong ZIP. Tắt cập nhật tự động riêng ở instance QA, giữ nguyên quyền chọn của người chơi. Các lượt đo đầu dùng model trước khi bổ sung nghiêng toàn thân.
