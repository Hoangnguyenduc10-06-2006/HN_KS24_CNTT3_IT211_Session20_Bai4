1. Thành phần hệ thống
   Bảng AuthSession: Lưu trạng thái phiên làm việc. Khi người dùng gọi API /logout, hệ thống dùng Stream API cập nhật thuộc tính is_revoked = true cho toàn bộ phiên của tài khoản đó trong database.

JwtAuthenticationFilter: Bộ lọc chặn ở cửa ngõ, kiểm tra mọi request gửi đến các API cần bảo vệ (/api/elearning/study/).

2. Luồng xử lý tại Filter
   Khi nhận được request chứa Access Token, Filter thực hiện 3 bước:

Xác thực mã JWT: Kiểm tra tính toàn vẹn của chữ ký (Signature) và thời gian hết hạn (Expiration).

Quét dữ liệu bằng Stream API: Nếu token hợp lệ về mặt mật mã, Filter truy vấn database để kiểm tra trạng thái hủy phiên của tài khoản:

Java
boolean isRevokedInDb = authSessionRepository.findAll().stream()
.filter(session -> session.getStudent().getEmail().equals(userEmail) && session.isRevoked())
.anyMatch(session -> true);
3. **Xử lý chặn / thông qua:**
    * **Nếu `isRevokedInDb == true` (Đã logout):** Filter bẻ gãy luồng xử lý, phản hồi trực tiếp mã lỗi `401 Unauthorized` về Client và không cho phép request đi vào tầng Controller.
    * **Nếu `isRevokedInDb == false` (Hợp lệ):** Ghi nhận thông tin vào SecurityContextHolder và cho p