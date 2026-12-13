# Cài Phong Lôi Xí 0.2.1 cho Minecraft Java 1.21.1

**Hãy thử ở thế giới mới.** Phóng sét và Thiên lôi có thể xóa khối dù chế độ phá núi đang tắt. Khối bị xóa không rơi vật phẩm. Sao lưu cả world trước khi thử ở nơi có công trình. Tắt mod không phục hồi địa hình.

## Cài trên Windows

1. Dùng [Java 21 x64](https://adoptium.net/temurin/releases/?version=21). Tạo instance riêng cho **Minecraft Java 1.21.1** và [Fabric Loader 0.20.1](https://fabricmc.net/use/installer/). Chọn thư mục game riêng, không trộn với pack đang chơi. Bắt đầu với `-Xmx5G` trên máy RAM 16 GB. Không đặt nhiều cờ Xmx cùng lúc.
2. Đóng game. Trong thư mục instance, đặt **phongloixi-0.2.1+1.21.1.jar** và [Fabric API 0.116.19](https://modrinth.com/mod/fabric-api/version/xAFIszFy) vào `mods/`. Kiểm tra PowerShell bằng `Get-FileHash -Algorithm SHA256 .\phongloixi-0.2.1+1.21.1.jar` rồi đối chiếu SHA256SUMS.txt.
3. Trên máy chơi, thêm [Sodium 0.6.13](https://modrinth.com/mod/sodium/version/u1OEbNKx), [Iris 1.8.8](https://modrinth.com/mod/iris/version/zsoi0dso) và [Distant Horizons 2.4.5-b](https://modrinth.com/mod/distanthorizons/version/bLPLghy9) vào `mods/`. Để nguyên [ComplementaryReimagined_r5.10.1.zip](https://modrinth.com/shader/complementary-reimagined/version/fokAwHpM) trong `shaderpacks/`. Không giải nén shader. Từ chối cập nhật riêng lẻ khi thử bộ đã khóa. Tên tệp, link từng bản, hash và giấy phép có trong `stack.lock.json` của gói. Không cài Indium, OptiFine hoặc một bản Sodium khác cùng lúc.
4. Chọn một thư mục trong `presets/`. Sao lưu `config/`, `options.txt` và `shaderpacks/`. Chép nội dung hai thư mục config và shaderpacks của preset vào vị trí tương ứng. Với instance đã có config riêng, chỉ áp dụng các khóa cần thiết sau khi sao lưu. **Không chép đè options.txt** bằng options-fragment.txt. Đặt Render Distance và Simulation Distance theo hai số trong fragment qua Video Settings.
5. Mở Video Settings → Shader Packs, chọn Complementary Reimagined và Apply. Kiểm tra DH đã bật và đúng khoảng cách. Nếu chưa thấy LOD, chờ tạo hoặc bay quanh vùng để nạp chunk. Ảnh xa không cho phép đi vào chunk chưa sẵn sàng.
6. Dedicated server chỉ cần game, Java, Loader, Fabric API và JAR Phong Lôi Xí cùng phiên bản. Chép `config/phongloixi-server.properties` nếu muốn tùy chỉnh. Mỗi người chơi cần mod. Chủ server tự đọc và quyết định chấp nhận [Minecraft EULA](https://www.minecraft.net/eula) trước khi vận hành. Chưa nghiệm thu kết nối hai người thật.

Khi nâng từ 0.1.0 hoặc 0.2.0, đóng game, thay JAR cũ bằng 0.2.1 ở cả client và server. Không để hai bản cùng trong mods. Năng lượng đã lưu được đổi theo tỷ lệ. Ví dụ 50/100 trở thành 1.200/2.400.

## Chọn cấu hình

| Preset | Render / Simulation | DH | Shader | Cánh và vệt |
|---|---|---|---|---|
| Beautiful Play | 8 / 6 | 64 | Medium | tầm 80 block, 3 tia, 9 mẫu |
| Cinematic | 12 / 8 | 128 | High | tầm 96 block, 5 tia, 13 mẫu |

Ưu tiên Beautiful Play trên RTX 2050. Khi giật, giảm shadow distance và chất lượng shader trước, đặt DH 32–48 chunk, giảm tầm vanilla, giảm branches và trail trong phongloixi-client.properties rồi khởi động lại. Có thể tắt shader để kiểm tra nền. Màu sáng trên cánh vẫn còn. Bloom, bóng và ánh sáng màu tùy shader.

## Mở khóa

Trong Survival, lấy cột thu lôi để hiện công thức trong sách. Chế ở bàn 3×3, sau đó cầm **Ấn Phong Lôi** và nhấn chuột phải một lần. Mất một Ấn, không chiếm giáp ngực. Advancement khi nhận Ấn.

| Trái | Giữa | Phải |
|---|---|---|
| Lông gà | Mảnh thạch anh tím | Lông gà |
| Phôi đồng | Cột thu lôi | Phôi đồng |
| Trống | Kim cương | Trống |

Creative dùng V ngay. Có thể tìm Ấn ở tab Chiến đấu hoặc dùng `/give @s phongloixi:seal`. Người có quyền cấp 2 dùng `/phongloixi unlock` và `/phongloixi lock` cho chính mình. Lệnh lock gỡ quyền Survival. Creative vẫn có quyền mặc định.

## Điều khiển

**Vừa boost vừa dịch chuyển** — bật cánh, tắt khóa hover nếu đang bật, giữ **Alt trái** rồi nhấn phím dịch chuyển hoặc **J**. Giữ nguyên Alt để bay tiếp. Mỗi lần nhấn thêm 18 điểm ngoài phí boost và cần đợi 4 tick. Phím J mặc định chỉ kích hoạt khi giữ phím tăng tốc. Nếu một ứng dụng khác chiếm tổ hợp phím của bạn, có thể gán “Dịch chuyển phụ” sang nút chuột bên.

Các phím bên dưới là mặc định khi tạo mới. Đổi trong Options → Controls → Key Binds → Phong Lôi Xí. Nếu C, B hoặc R trùng với mod khác, đổi phím đang xung đột.

| Phím | Tác dụng |
|---|---|
| V | Bung hoặc thu cánh. Thu giữa trời có thể chịu sát thương rơi. |
| WASD, Space, Shift | Bay theo hướng nhìn, lùi, ngang, lên và xuống. Thả phím để giảm tốc đến đứng yên. |
| H | Khóa vị trí, nhấn lại để bay. Thân thẳng khi hover, nghiêng dần khi bay, nghiêng theo cua và duỗi chân khi lao. |
| Alt trái | Giữ để tăng tốc. Không bấm hướng thì lao theo hướng nhìn. Tốn 1 năng lượng mỗi tick, tối đa 120 giây liên tục từ thanh đầy. |
| B | Bật hoặc tắt PHÁ NÚI trên HUD. Chỉ đào khi tăng tốc, mặc định tắt. Tick thực sự đào được khối tốn thêm 3 điểm. Khi chỉ bay trong không khí vẫn tốn 1 điểm. |
| Alt trái + J | Dịch chuyển khi đang tăng tốc, giữ đà bay. |
| R | Blink đến 20 block, dừng trước va chạm và chất lỏng. Tốn 18, hồi 0,2 giây (4 tick). Nhấn R lại để dịch chuyển tiếp. Vòng sét lưu tại điểm xuất phát và phía sau lưng ở điểm đến khoảng 3 giây. |
| G | Phóng sét tối đa 64 block, bán kính 3, sát thương cơ bản 10. Tốn 10, hồi 0,6 giây. |
| C | Giữ 1,5 giây. Ngắm điểm cách tối đa 32 block, phá bán kính 8, sát thương 16 trong 9 block. Tốn 40, hồi 6 giây. Nhả sớm để hủy. |
| K | Chỉnh riêng **Rung camera** và **Lùi camera và góc rộng** từ 0 đến 100%. |
| F5 | Đổi góc nhìn để xem tư thế và cánh. |

Khi tăng tốc, camera lùi dần và giữ góc rộng. Khi dịch chuyển, góc nhìn mở nhanh rồi tự thu về. Ở góc nhìn thứ ba, camera chỉ lùi trong khoảng trống phía sau. Góc nhìn thứ nhất giữ vị trí mắt. Để tắt hiệu ứng, nhấn **K** và giảm thanh thứ hai về 0% hoặc đặt `zoom=0` trong `config/phongloixi-client.properties` khi game đang đóng. Mặc định là 100% ngay cả khi file cũ chưa có khóa này.

Tối đa 2.400 năng lượng, hồi 2 mỗi tick khi không giữ tăng tốc hay nạp Thiên lôi. Nếu mỗi tick đều đào được khối, thanh đầy đủ cho 30 giây phá núi liên tục. Thời gian tính ở 20 TPS. Creative miễn phí theo creativeFree và vẫn có hồi chiêu. Bay thường không tiêu năng lượng. Khi tắt, chết, lên xe hoặc qua chiều khác, bật lại bằng V.

## Bảo vệ thế giới và xử lý lỗi

- Server có thể đặt `terrain=false` để chặn cả đào hầm và phá khối bằng sét, `pvp=false` để chặn sét lên người chơi. `whitelist=true` chỉ cho phép tag `phongloixi:breakable`. Dùng datapack để bổ sung `phongloixi:protected` hoặc thay danh sách cho phép. Luôn bỏ qua chất lỏng, block entity, khối không thể phá và khối kháng nổ cao. Không giả định mọi mod claim đều hỗ trợ Fabric BEFORE. Hãy kiểm thử quyền ở world riêng.
- `radius=4` (4–6), `edits=192` (16–256), `micros=2500` (250–5000) là giới hạn mỗi người mỗi tick. Đào chậm tại vùng đông khối là có chủ đích. Tránh tăng mọi giới hạn cùng lúc. Khởi động lại sau khi sửa cấu hình.
- Nếu lỗi, kiểm tra đúng thư mục instance, phiên bản Java, JAR trùng và hash. Xem `logs/latest.log`, `crash-reports/` và tên mod đầu tiên trong chuỗi nguyên nhân. Ẩn tài khoản, token và đường dẫn riêng khi gửi log. Thử Fabric + API + mod ở world mới, sau đó lần lượt thêm Sodium, Iris, shader và DH.
- Để quay lại, đóng game, trả lại các file đã sao lưu và bản sao world trước thử nghiệm. Không mở world chính để thử gỡ mod.
