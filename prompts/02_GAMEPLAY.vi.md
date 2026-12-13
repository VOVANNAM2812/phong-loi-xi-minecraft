# Mốc 2 — gameplay, server và phá núi

Triển khai F01–F12 theo REQUIREMENTS và ARCHITECTURE trên version đã khóa. Không dùng
cheat flight client-only thay thế cơ chế Survival server-authoritative. Làm vertical slice
nhỏ chạy được rồi mở rộng: mở khóa → toggle → deploy → flight/hover → boost → tunnel.

Tạo player ability state persistent, energy/cooldown, keybindings remap và HUD. Có API
đồng bộ cho người chơi mới bắt đầu tracking và reconnect. Xử lý death/dimension/vehicle
và ngắt skill. Creative lấy vật phẩm ngay; Survival recipe/advancement/loot thật đạt được.
Thêm lệnh admin hợp lý và tài liệu lệnh đúng implementation, không ghi command chưa đăng ký.

Flight có acceleration, deceleration, hover và turn; server xử lý movement validation
đúng môi trường mod, không hướng dẫn người dùng tắt kiểm tra toàn server vô cớ. Blink phải
kiểm tra ray/swept collision, world bounds và điểm đứng trống; không teleport vào bedrock.
Projectile/AoE có hit thực, resource costs, cooldown, damage và server block changes.

Destructive boost là yêu cầu chính: mode HUD rõ; swept capsule dọc quãng bay, bán kính
4–6 block thử nghiệm; chỉ loaded chunks; blacklist; bounded scan/mutation queues; global
and per-player budgets; dedup block; cancel khi player rời/dimension đổi. Nếu chưa dọn xong
thì hạn chế movement ở phần đã mở. Không chỉnh world trên worker thread. Không dùng TNT
entity spam. Dùng particles cho debris, loot policy rõ và tránh item explosion.

Viết tests có giá trị cho cooldown/energy, packet/range validation, sweep cover ở tốc độ
cao, blacklist, queue cap và backpressure. Test tích hợp world tách biệt để chứng minh
đường hầm thay đổi block thật. Không chạy skill vào save người dùng đang chơi.

Đầu ra: gameplay hoàn chỉnh, configs/tags/recipes/lang, dedicated server không load client
classes, test log và checkpoint. Tiếp tục art/VFX để đạt diện mạo tham chiếu.
