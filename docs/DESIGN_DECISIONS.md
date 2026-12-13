# Quyết định triển khai

- Gắn quyền mở khóa với người chơi, giữ ô áo. Ấn chế từ nguyên liệu vanilla. Creative dùng ngay. Mở cánh mới chủ động bay, H khóa vị trí, B là công tắc riêng mặc định tắt. Sét vẫn tác động địa hình.
- Server nhận bit phím, tự tính hướng từ góc nhìn, năng lượng, hồi chiêu, mục tiêu và thay đổi block. Chỉ thao tác trên vùng đã nạp. Không dùng LOD để tính va chạm. Chặn vật chứa, khối đặc biệt và dùng tag cho quản trị.
- Không thêm thư viện animation vì hai bên cánh đối xứng có thể nội suy trực tiếp trên khớp và phát chung vertex buffer. V04 cho vai, đường cong và độ xòe. V02 đã xoay 90° cho tương phản lông tối, vệt cyan và gốc đồng. Deploy tự thiết kế. SFX tổng hợp nhiễu, không lấy âm từ phim.
- Ưu tiên giảm tầm vẽ, bóng và số nhánh phụ khi thiếu bộ nhớ. Không giả định bloom hay đèn động khi chỉ dùng full-bright.

## Năng lượng và blink 0.2.0

- Thanh 2.400 điểm chia cho 20 điểm/giây được hai phút boost. Bay thường và hover không trừ. Giữ tỷ lệ năng lượng từ phiên bản cũ khi đọc NBT, dùng phần tử thứ năm ghi sức chứa. HUD vẽ theo tỷ lệ và hiển thị con số thật.
- Tính trước khả năng trả thêm 3 điểm, chỉ ghi nợ khi hàng đợi đào xóa thành công ít nhất một khối trong tick. Ghi nhận loại tác vụ của batch để tách hố do sét. Hủy phần đào còn chờ khi ngừng boost, tắt B, blink hoặc không đủ điểm. Không thay đổi ngân sách phá khối.
- Hồi blink độc lập với thời gian tồn tại hiệu ứng. Server chấp nhận lại sau 4 tick. Client dùng seed cho tia và giữ tâm vòng tại điểm đi và phía sau điểm đến theo trục dịch chuyển. Hai vòng dùng chung một sự kiện, giới hạn bởi bursts và range. Khi nhiều người dùng cùng lúc, sự kiện cũ nhất có thể bị thay sớm. Vệt nối tắt trong 7 tick và 17 tick cuối vòng mờ dần. Chỉ dựng ở client.
- Vòng dùng bốn dải lưới đồng tâm, hai chiều xoáy và bốn tốc độ góc. Lõi lùi vào, vành ngoài nhô ra, tia phân nhánh tính theo thời gian. Hai lượt vẽ dùng chung atlas và kiểm tra độ sâu. Giảm từ 48 xuống 24 và 12 đoạn theo khoảng cách, bỏ hạt xa từ 32 block. Giảm độ sáng khi máy quay lướt sát tâm.
