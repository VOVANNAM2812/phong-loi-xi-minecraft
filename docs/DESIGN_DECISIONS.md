# Quyết định triển khai

- Gắn quyền mở khóa với người chơi, giữ ô áo. Ấn chế từ nguyên liệu vanilla. Creative dùng ngay. Mở cánh mới chủ động bay, H khóa vị trí, B là công tắc riêng mặc định tắt. Sét vẫn tác động địa hình.
- Server nhận bit phím, tự tính hướng từ góc nhìn, năng lượng, hồi chiêu, mục tiêu và thay đổi block. Chỉ thao tác trên vùng đã nạp. Không dùng LOD để tính va chạm. Chặn vật chứa, khối đặc biệt và dùng tag cho quản trị.
- Không thêm thư viện animation vì hai bên cánh đối xứng có thể nội suy trực tiếp trên khớp và phát chung vertex buffer. V04 cho vai, đường cong và độ xòe. V02 đã xoay 90° cho tương phản lông tối, vệt cyan và gốc đồng. Deploy tự thiết kế. SFX tổng hợp nhiễu, không lấy âm từ phim.
- Ưu tiên giảm tầm vẽ, bóng và số nhánh phụ khi thiếu bộ nhớ. Không giả định bloom hay đèn động khi chỉ dùng full-bright.
