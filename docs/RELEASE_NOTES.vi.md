# Phong Lôi Xí 0.1.0+1.21.1 · bản thử nghiệm

- Triển khai năng lực gắn với người chơi, Ấn Phong Lôi, Creative và Survival, điều khiển bay do server tính, đồng bộ pose_v2, camera có thanh chỉnh.
- Cánh tham số 3 tầng và lông phủ, thân nghiêng theo tốc độ, nghiêng khi rẽ, duỗi chân khi lao. Hiệu ứng sét phân nhánh, vệt, vòng dịch chuyển và 10 âm thanh tổng hợp.
- Đường hầm bán kính mặc định 4, phá khối có hạn mức, bỏ qua block entity và ưu tiên kiểm tra vùng đã tải. Có lựa chọn tắt phá khối trên server. Sét phá địa hình độc lập với công tắc B.
- Dùng đúng bản trên cả hai phía. Xem INSTALL.vi.md và stack.lock.json. Sao lưu trước khi thử. Không gộp ZIP shader và mod bên thứ ba.
- Đã thử client tích hợp có Sodium, Iris, Complementary và Distant Horizons. Hạn chế gồm giật khi phá nhiều khối, một số cảnh báo biến shader và độ trễ khi dựng lại chunk. Chưa xác nhận thời gian DH làm mới LOD xa, server chơi mạng hai người, mod claim cụ thể, Nether/End và vòng chơi Survival từ đầu. Đo ban đầu tiến hành trước thay đổi tư thế toàn thân.
- SOURCE.txt chỉ đến commit nguồn. Xem docs/TEST_REPORT.md tại repo để biết số đo và hình thật.
