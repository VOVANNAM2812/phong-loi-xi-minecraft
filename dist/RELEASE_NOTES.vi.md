# Phong Lôi Xí 0.2.1+1.21.1 · bản thử nghiệm

- Giữ Alt trái và nhấn phím dịch chuyển đã gán hoặc J để vừa boost vừa dịch chuyển. Vẫn giữ vận tốc sau khi nhảy. J có thể đổi riêng trong Điều khiển. Không đổi phím đã lưu. Server vẫn kiểm đường đi, năng lượng và hồi chiêu.
- Thanh năng lượng Survival 2.400 điểm, hồi 40 điểm/giây khi nghỉ ở 20 TPS. Giữ tỷ lệ thanh cũ khi cập nhật. Bay thường vẫn miễn phí. Boost tốn 20 điểm/giây, tối đa 80 khi liên tục phá được khối.
- Blink hồi sau 4 tick, vòng điện tồn tại 60 tick phía sau lưng và ở điểm xuất phát. Lõi trắng, tia xanh, vành vàng và đuôi xoáy chuyển động độc lập. Vòng bám điểm trong thế giới. Dùng cùng 0.2.1 ở hai phía vì gói năng lượng đã đổi sang số 16 bit.
- Camera lùi ở góc nhìn thứ ba, mở rộng góc nhìn cả ở ngôi thứ nhất khi tăng tốc hoặc dịch chuyển thành công. Nhấn K để chỉnh mức hiệu ứng độc lập với rung.
- Triển khai năng lực gắn với người chơi, Ấn Phong Lôi, Creative và Survival, điều khiển bay do server tính, đồng bộ pose_v3, camera có thanh chỉnh.
- Cánh tham số 3 tầng và lông phủ, thân nghiêng theo tốc độ, nghiêng khi rẽ, duỗi chân khi lao. Hiệu ứng sét phân nhánh, vệt, vòng dịch chuyển và 10 âm thanh tổng hợp.
- Đường hầm bán kính mặc định 4, phá khối có hạn mức, bỏ qua block entity và ưu tiên kiểm tra vùng đã tải. Có lựa chọn tắt phá khối trên server. Sét phá địa hình độc lập với công tắc B.
- Dùng đúng bản trên cả hai phía. Xem INSTALL.vi.md và stack.lock.json. Sao lưu trước khi thử. Không gộp ZIP shader và mod bên thứ ba.
- Đã thử client tích hợp có Sodium, Iris, Complementary và Distant Horizons. Hạn chế gồm giật khi phá nhiều khối, một số cảnh báo biến shader và độ trễ khi dựng lại chunk. Chưa xác nhận thời gian DH làm mới LOD xa, server chơi mạng hai người, mod claim cụ thể, Nether/End và vòng chơi Survival từ đầu. Đo ban đầu tiến hành trước thay đổi tư thế toàn thân.
- SOURCE.txt chỉ đến commit nguồn. Xem docs/TEST_REPORT.md tại repo để biết số đo và hình thật.
