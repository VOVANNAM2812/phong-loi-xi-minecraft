# Mốc 4 — shader, DH và đồ họa đẹp trên RTX 2050

Tích hợp đúng tuple đã khóa, không nâng “latest” riêng lẻ. Kiểm tra lần lượt mod/Fabric,
Sodium, Iris shader off, shader chính, rồi DH. Tạo cấu hình test tách biệt, không sửa profile
Minecraft cá nhân. Lưu logs và kết luận cho mỗi bước trong docs/COMPATIBILITY.md.

Kiểm tra transparency/depth, shadows/fog, emissive/bloom, cánh sau vật cản, lightning và
trail ở xa/gần, shader reload, ngày/đêm/bão, third-person trước/sau và first-person. Không
đưa custom postprocessor phá pipeline Iris. Nếu có shader limitations, giải thích và làm
fallback. Đo DH cập nhật khi block bị phá và tránh rebuild toàn LOD quá nhiều.

Xác minh hardware khi được chạy trên máy chủ dự án; nếu cloud, ghi hardware thực khác máy
đích. RAM16GB không cấp hết cho JVM. Bắt đầu Xmx6GB, render8–12/simulation6–8/DH64–96,
1080p và shader medium/high để đo. Đó là điểm khởi đầu, không là config bảo đảm FPS.
Chọn shader theo hình đẹp và số đo; cân nhắc Complementary hoặc Bliss release có DH support.

Đo warmup/idle/flight/boost-tunnel/AoE/chunk-generation; ghi FPS/frame times/1% low, heap/GC,
VRAM và server MSPT/TPS nếu công cụ có. Không điền số giả nếu không đo được. Tối ưu overdraw,
particle counts, lightning batch, mesh LOD, culling, trail length, networking, chunk pressure,
destruction queue. Giữ cánh/core sét đẹp, giảm hạt phụ trước. Không vô hiệu hóa phá núi để
tuyên bố tối ưu thành công; giữ chức năng và điều chỉnh bán kính/tốc độ/budget có tài liệu.

Tạo preset Beautiful Play đẹp và dùng được; Cinematic cao hơn cho quay clip; tùy chọn giảm
tải. File config phải được đúng mod version sinh hoặc xác minh schema, không bịa key.
Manifest exact shader ZIP/hashes, download URL/license; không redistribute ZIP nếu không
được phép. Ghi phép đo và giới hạn thật, tiếp tục test/fix.
