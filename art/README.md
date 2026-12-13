# Nguồn tài nguyên (MIT)

- [Plumage.java](../src/client/java/vn/plx/Plumage.java) là model tham số dùng trực tiếp. Chỉnh chiều dài, góc xòe, độ cong và số đốt tại render, plume và point. Mỗi nửa cánh có 6 lông gốc, 10 lông khuỷu, 14 lông dài và 14 lông phủ ở gần. Trục X đi từ vai ra mút, Y hướng xuống. UV chia atlas thành 4 dải ngang 256 × 64. [Effects.java](../src/client/java/vn/plx/Effects.java) tạo nhánh, vệt và vòng trong lúc vẽ.
- Chạy `java art/Atlas.java` từ gốc bằng JDK 21 để tạo wing.png, veins.png và item/seal.png. PNG nguồn nằm trong [textures](../src/main/resources/assets/phongloixi/textures). Chỉnh trực tiếp hoặc thay hàm tạo. Tạo lại sẽ thay đổi bản sửa tay.
- Chạy `python art/sounds.py` với NumPy 2.5.4 và SoundFile 0.14.0. Nguồn nhiễu có seed, lọc theo phổ, nhiều lớp xung rời và đuôi suy giảm. Mười file Vorbis mono 44100 Hz nằm trong [sounds](../src/main/resources/assets/phongloixi/sounds) và đăng ký trong [sounds.json](../src/main/resources/assets/phongloixi/sounds.json). Mã hóa lại có thể khác serial OGG, bản build dùng byte đã commit.
- Không dùng khung hình, nhân vật, logo, thoại, nhạc hoặc bản ghi từ phim. Không phân tích soundtrack.
