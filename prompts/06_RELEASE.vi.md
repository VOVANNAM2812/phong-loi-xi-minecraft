# Mốc 6 — bàn giao dùng được

Build từ clean checkout bằng wrapper và đúng Java toolchain. Lấy remapped distributable
JAR, không lấy sources/dev JAR hoặc rename ZIP. Kiểm tra nội dung classes, fabric.mod.json,
assets, sounds/recipes/lang và entrypoints. Ghi version, source commit và SHA-256.

Tạo dist/ chứa JAR, SHA256SUMS.txt, release notes, exact dependency/shader manifest, preset
files, và hướng dẫn cài tiếng Việt. Asset source phải có model chỉnh sửa được, texture,
SFX sources/generation scripts và license manifest. Source có build scripts/Gradle Wrapper.
Thêm CI build khi phù hợp; đừng coi headless CI là render playtest.

Hướng dẫn VI: Java nào, Fabric nào, link file chính thức theo manifest; cài mods/config/
shaderpacks ở instance tách biệt; file nào client-only, file nào server; bật shader/DH;
phím và remap; lấy item Creative và mở khóa Survival; energy/cooldown; phá núi và block
policy; Beautiful Play/Cinematic; giảm tải; vị trí log/crash report; hạn chế đã biết.

Không bundle game JAR, reference stills, phim, nhạc hay third-party mod/shader ZIP sai
license. Nếu cần downloader thì verify hashes và cài vào instance người dùng chọn. Không
động vào save cá nhân. Gói release chỉ upload khi có quyền ghi repo; không giả link.

Cập nhật README từ “kit” thành trạng thái implementation thực, giữ phân biệt test nào đã
chạy/chưa chạy. Final ngắn có đường dẫn file JAR/hash/config/guide/evidence, kết quả test
và blocker còn lại. Không bảo tất cả hoàn tất nếu build hoặc gameplay còn lỗi đã biết.
