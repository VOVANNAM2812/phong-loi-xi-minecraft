# Mốc 3 — cánh, hoạt ảnh, sét và âm thanh gốc

Trước khi tạo asset, mở ảnh thật trong references/frames/ được VISUAL_REFERENCE chỉ định.
Tập trung V04 front/back/detail + V02 high quality wings/trail/color card. Các ảnh phải
được đọc bằng công cụ thị giác. Không thêm kiếm/rồng từ cảnh không liên quan của V02.

Tạo model nguồn chỉnh sửa được và texture PNG gốc. Silhouette cánh lớn nhiều tầng lông
nhọn, gốc vàng/đồng, lông xanh đen/teal, viền cyan; mesh có độ dày hợp lý và root/elbow/tip
trái phải. Hạn chế lông tách thành entity; atlas/batching/LOD. Không làm cánh phẳng dạng
elytra mặc định. Tài nguyên nguồn phải xuất hiện trong repo, không chỉ mô tả bằng chữ.

Tạo animation deploy/retract, idle/hover, cruise, boost, banking/turn và cast, blend theo
state/speed với easing và secondary motion của lông. Clip không có đầy đủ deploy/retract,
nên bạn tự thiết kế. Giữ first-person chơi được, third-person front/back đẹp và không gãy
khớp khi đổi pose. Xem skin/giáp không bị thay hoặc hở lỗi.

Tạo lightning renderer: nhánh ngẫu nhiên có seed, white core/cyan rim, vàng ở gốc; short
life bursts và stable segments, đúng depth test. Trail có ribbon fade theo tuổi/tốc độ,
ring buffer và distance cap; blink có flash/ring/vệt đầu-cuối. AoE có telegraph, build-up,
burst và decay. Destruction có bụi, mảnh đá giả lập nhẹ, shockwave; không cần nhiều entity.

Tạo SFX gốc dạng OGG: wing deploy/retract, idle electrical hum, boost wind, blink crack,
projectile discharge/impact, AoE thunder và debris. Có sound events, attenuation, pitch
variation và voice limiter. Có thể tổng hợp procedural bằng script rồi xử lý sound design;
nghe thử và chỉnh để không còn tiếng beep sơ sài. Không lấy nhạc/thoại TikTok. Ghi cách tạo
và nguồn/license trong assets source manifest. Không tuyên bố soundtrack clip đã được phân tích.

Camera shake tùy intensity/tắt, impulse decay, không phá hướng ngắm. Emissive fallback khi
shader tắt; ghi rõ bloom/colored light tùy shader, không dùng fake screenshots. Chạy render
thực để sửa mesh/alpha/depth khi môi trường cho phép. Tiếp tục tích hợp shader/performance.
