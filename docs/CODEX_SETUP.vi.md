# Model và mức suy luận cho ChatGPT Plus

Đối chiếu tài liệu OpenAI ngày 13/12/2026. Tên model và quyền truy cập có thể thay đổi;
ưu tiên model thực sự xuất hiện trong bộ chọn của tài khoản.

**Khuyến nghị cho dự án này: GPT-6.3 Astra + High, tốc độ Standard**, nếu có trong picker.
Đây là lựa chọn đề xuất cho công việc nhiều bước có Java, đồ họa, mạng và hiệu năng.
Không phải cam kết model sẽ làm xong trong một phiên hoặc không có bug.

- **High** cho nghiên cứu phiên bản, kiến trúc, flight/destruction và tích hợp shader.
- **Extra High** tạm thời cho lỗi render/network khó sau khi đã có repro và log.
- **Medium** cho recipe, dịch thuật, chỉnh cấu hình/tài liệu và thay đổi nhỏ đã có spec.
- Khi muốn giữ hạn mức, dùng **GPT-6.2 Sol + Medium/High** cho các phần đã tách rõ và dùng
  Astra để thiết kế/tích hợp/review. Không chọn Luna làm agent duy nhất cho toàn bộ mod này.
- Giữ **Standard** speed. Tài liệu hiện ghi Fast của Astra/Sol mới dùng 2× allowance;
  reasoning effort và speed là hai điều khiển khác nhau. High tăng thời gian/token,
  không đồng nghĩa Fast hay Ultra. Không tự bật Ultra/Max cho cả dự án.

Plus bao gồm Codex nhưng có hạn mức dùng; phiên dài có thể hết allowance. Đọc PROGRESS.md
và dùng prompt resume thay vì cho agent lặp lại nghiên cứu. Đăng nhập bằng tài khoản
ChatGPT Plus để dùng allowance của gói; API key có billing riêng. Không cần mua API chỉ
để chạy Codex bằng tài khoản Plus.

Codex Desktop: chọn model trong control bên dưới ô nhập; nếu có Power slider thì mở
Advanced để chọn model và effort. CLI dùng `/model` để chọn model/effort được hỗ trợ.
Ví dụ khởi chạy (chỉ nếu model được cấp cho tài khoản):

```powershell
codex -m gpt-6.3-astra
```

Đề xuất dùng local Codex để kiểm thử game trên GPU của máy. Cloud phù hợp nghiên cứu,
code, CI và build; không mặc định có Minecraft login hay GPU/GUI để xác nhận hình ảnh.
Arena AI là nguồn phản biện/patch nếu có công cụ phù hợp, không mặc định dùng được gói Plus
hay tài khoản Codex. Không nhập token GitHub hay dữ liệu bí mật vào prompt Arena.

Nguồn:

- https://learn.chatgpt.com/docs/models — model recommendations và effort; High/Extra High cho việc khó.
- https://learn.chatgpt.com/docs/pricing — Plus, model options, shared allowance, speed multipliers, separate API billing.
- https://help.openai.com/en/articles/11369540-using-codex-with-your-chatgpt-plan — đăng nhập Plus và các client Codex.
