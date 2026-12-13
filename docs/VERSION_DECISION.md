# Chọn bản ngày 13/12/2026

Đối chiếu danh sách phát hành Fabric bằng GET https://api.modrinth.com/v2/project/{slug}/version với slug fabric-api, sodium, iris, distanthorizons và complementary-reimagined. Các hàng là ứng viên theo game_versions và loaders, chưa chứng minh tương thích chéo.

| Java Edition | API | Sodium | Iris | DH |
|---|---|---|---|---|
|1.20.1|0.92.13|0.5.13|1.7.6|3.4.1|
|1.21.1|0.116.19|0.8.15|1.8.14-beta.1|3.4.1|
|1.21.11|0.141.7|0.8.15|1.10.8|3.4.1|
|26.1.2|0.155.5|0.9.4|1.11.4|3.4.1|

Chọn 1.21.1 để dùng typed payload, Java 21, pipeline FeatureRenderer nhận player trực tiếp và remap Yarn. 1.20.1 dùng networking cũ hơn, 1.21.11 cần render state khác, 26.1.2 không hợp mục tiêu JAR remap. Tránh Iris beta (metadata đòi Sodium SMxNOGZ6, không phải bản 0.8.15). Đọc fabric.mod.json trong file thực tải để chọn cặp ổn định và DH nhánh 2.x cho Iris đời này.

| Thành phần khóa | Bản | Đối chiếu |
|---|---|---|
|Minecraft|1.21.1|[Fabric Meta](https://meta.fabricmc.net/v2/versions/loader/1.21.1)|
|Temurin x64 Windows|21.0.13.1+2|[Adoptium](https://adoptium.net/temurin/releases/?version=21)|
|Gradle|8.14 all|[SHA](https://services.gradle.org/distributions/gradle-8.14-all.zip.sha256)|
|Loom / Loader / Yarn|1.10.5 / 0.20.1 / 1.21.1+build.3 v2|[Fabric Maven](https://maven.fabricmc.net/net/fabricmc/)|
|Fabric API|0.116.19+1.21.1|[Java ≥21, Loader ≥0.15.11](https://modrinth.com/mod/fabric-api/version/xAFIszFy)|
|Sodium|0.6.13|[Iris ≥1.8.7 nếu có](https://modrinth.com/mod/sodium/version/u1OEbNKx)|
|Iris|1.8.8|[Sodium 0.6.x, loại DH ≤2.1.99](https://modrinth.com/mod/iris/version/zsoi0dso)|
|Distant Horizons|2.4.5-b|[loại Iris ≤1.7.4](https://modrinth.com/mod/distanthorizons/version/bLPLghy9)|
|Complementary Reimagined|r5.10.1|[ZIP](https://modrinth.com/shader/complementary-reimagined/version/fokAwHpM) chứa shaders/program/dh_terrain.glsl và các pass DH. [Iris FAQ](https://www.irisshaders.dev/) yêu cầu shader hỗ trợ riêng.|

URL từng file, giấy phép, constraint, SHA-256 tính từ file sau khi kiểm SHA-512 Modrinth hoặc SHA-1 Maven trong [stack.lock.json](../config/stack.lock.json). Gradle lấy SHA do upstream công bố. Không kèm file bên thứ ba ngoài wrapper. Máy đo được i5-11400H, RAM 16 GiB, RTX 2050 4096 MiB, 1920×1080, TGP không báo. Tách kết quả resolve, build, launch và chơi trong PROGRESS và TEST_REPORT.

API gốc dùng [ServerPlayNetworking](https://maven.fabricmc.net/docs/fabric-api-0.116.19+1.21.1/net/fabricmc/fabric/api/networking/v1/ServerPlayNetworking.html), [WorldRenderEvents](https://maven.fabricmc.net/docs/fabric-api-0.116.19+1.21.1/net/fabricmc/fabric/api/client/rendering/v1/WorldRenderEvents.html), [ServerPlayerEntity](https://maven.fabricmc.net/docs/yarn-1.21.1+build.3/net/minecraft/server/network/ServerPlayerEntity.html).
