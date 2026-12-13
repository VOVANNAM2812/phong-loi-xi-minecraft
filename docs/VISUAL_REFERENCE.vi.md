# Bản đồ hình tham chiếu

Đã xem khung hình overview của cả năm video và contact sheet theo giây của V02/V04.
Các nhận xét sau mô tả hình ảnh; **chưa nghe/phân tích soundtrack**. Không suy ra code,
cơ chế game hay thông số vật lý từ kỹ xảo phim.

## Chọn nguồn theo mục đích

| Nguồn | Thông số file | Ưu tiên và giới hạn |
|---|---|---|
| V02 | 1080×1920, 60 FPS, ~40.28 s | Raster cao nhất, bitrate tổng ~17.9 Mb/s. Nội dung nằm ngang bị xoay; ảnh trích xoay CCW 90°, thành 1920×1080. Không phải 4K thật. Cảnh cánh chỉ chiếm một phần clip. |
| V04 | 768×576, 30 FPS, ~23.57 s | Nguồn bổ sung tốt nhất cho silhouette cánh, hover, đổi hướng và lao nhanh. Ảnh không xoay. |
| V01 | 768×576, 30 FPS, ~24.03 s | Chi tiết lông phát sáng, vệt cyan, vòng sét và động tác bay. Có watermark/khung sẵn trong video. |
| V03 | 576×1022, 30 FPS, ~46.37 s | Có viền đen/chữ; vùng cảnh chính khoảng y=359..695, chỉ 576×336. Chỉ bổ sung bối cảnh, không lấy làm chuẩn độ nét. |
| V05 | 576×1024, 30 FPS, 18.90 s | Montage ba ô; ô trên và dưới là ảnh gần như tĩnh. Chỉ dùng bảng màu/bố cục, không suy animation từ các ô tĩnh. |

Chất lượng xếp theo raster và hình thực tế đã xem, không theo chữ “4k” trong tên file.
Thông số bitrate là kích thước container/thời lượng, không phải bitrate video được đo riêng.
Thời lượng OpenCV tính theo số frame/FPS có thể khác vài chục ms với container/audio.
SHA-256 video nằm ở references/sources.json; repo chỉ chứa ảnh trích và metadata, không chứa MP4.
Chưa xác minh file nào khớp chính xác từng URL TikTok, nên không tự gán tác giả cho một file.

## Ảnh cần mở đầu tiên

Mở contact sheet `references/contact-sheets/essential.jpg`, sau đó mở ảnh gốc được nêu dưới.
Full-size keyframe không nội suy tăng độ phân giải, lưu JPEG chất lượng 95. Các timestamp
là điểm seek yêu cầu; manifest ghi thêm frame index/thời gian đọc được, sai số khoảng một frame.

| Nhóm | File trong references/frames/ | Quan sát và ứng dụng |
|---|---|---|
| Hình dáng toàn bộ | V04_00000ms_front_hover.jpg | Hai cánh rất rộng so với thân người, chia nhiều tầng lông nhọn; hover thẳng người. Dùng làm silhouette chính. |
| Mặt sau | V04_02000ms_back_spread.jpg | Cánh gắn sau vai, gốc rực vàng trắng, lông ngoài tối xanh. Dùng khớp vai và mesh phía sau. |
| Chi tiết gần | V04_04000ms_wing_detail.jpg | Nhánh sét chạy qua lớp lông cyan/đồng; cần giữ thân và mép lông đọc được. |
| Kết cấu ánh sáng gần | V01_09000ms_back_lightning.jpg | Ánh cyan nổi trên nền tối, sét vàng trắng ở gốc. |
| Lướt góc rộng | V02_07000ms_wings_ring.jpg | Cánh cong về phía sau, vòng năng lượng tròn và vệt sét; tham chiếu pha boost/blink. |
| Tốc độ | V02_08000ms_cyan_speed.jpg | Dòng sáng cyan rất mạnh chạy dọc hướng bay; dùng cho trail ngắn có fade. |
| Dáng bay nhanh | V01_12000ms_bank_flight.jpg | Thân nghiêng, cánh thay pose, sét theo chuyển động. |
| Vòng sét | V04_19000ms_blink_ring.jpg | Vòng sáng trắng xanh có nhánh sét bao quanh; dùng thiết kế đầu/cuối blink, không chứng minh teleport trong clip. |
| Đứng nổi/di chuyển | V04_12000ms_hover_pose.jpg | Dáng thân thẳng và cánh mở; tham chiếu hover/cast. |
| Bảng màu rõ | V02_37000ms_wing_color_card.jpg | Cánh xanh đen, gốc vàng/đồng và nền sét cyan. Có tính chất ảnh cuối clip; không dùng suy chuyển động. |

## Phân tích để tạo tài nguyên gốc

- Silhouette: cánh lớn, hình quạt có đoạn cong, nhiều lớp lông dài, không phải cánh màng.
  Gốc có cấu trúc điêu khắc ánh vàng dạng chim/thú; cách điệu thành thiết kế gốc của mod.
- Màu chính tham khảo: nền lông #102A39 / #164653, ánh teal #1EC7D7, core sét #E7FFFF,
  điểm vàng #DDA044 / #FFE5A1. Đây là màu chọn bằng thị giác, chưa đo colorimeter/pixel.
- Chuyển động: ở V04 0–4 s cánh mở và nhân vật nổi; 5–9 s lao thành đường sáng; 12–18 s
  thay dáng/đổi hướng; 19–20 s vòng sét. Xem sequence sheet thay vì đoán từ một ảnh.
- Burst: tia phân nhánh, hạt sáng nhỏ và một vòng không khí; tránh phủ kín màn hình mọi lúc.
- Background núi/biển tạo cảm giác tốc độ. Không cần sao chép bối cảnh phim để đạt hiệu ứng.

**Chưa thấy đầy đủ hoạt ảnh từ cánh thu hoàn toàn đến bung hoàn toàn**: agent tự thiết kế
chuyển tiếp deploy/retract theo yêu cầu người dùng. Hover/bay thấy trong phim không xác
nhận flight controls; short blink, projectile sét, AoE và đường hầm núi là yêu cầu gameplay
người dùng bổ sung. Không tuyên bố đã quan sát tất cả các chức năng này trong clip.

**Loại khỏi phạm vi:** V02 khoảng 10–27 s chủ yếu là trận pháp/kiếm; 28–36 s là giao tranh
rồng/rắn. Không dùng các cảnh đó làm thiết kế cánh. Không thêm boss, pet hay hàng trăm kiếm.

## Sequence sheets

- `wing-poses.jpg`: V04 0, 1, 2, 3, 4, 7, 12, 14, 15, 16, 18, 19 s.
- `burst-sequence.jpg`: V04 4.5–6.5 s, bước 0.25 s; tham chiếu chuyển động và timing.
- `high-quality-flight.jpg`: V02 6.0–9.0 s, bước 0.5 s; ưu tiên nội dung có cánh/trail.

Sequence là các mẫu rời, không phải bản phân tích animation theo từng frame hoàn chỉnh.
Không có ảnh “mặt cắt model” hay texture đã bóc tách; agent phải thiết kế model gốc.
