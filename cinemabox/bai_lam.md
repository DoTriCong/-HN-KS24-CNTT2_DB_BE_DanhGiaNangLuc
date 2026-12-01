# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1 (không dùng AI)

Tự đánh dấu phần đã xong trước mốc 1 (chỉ để GV tham khảo, không thay cho kết quả chấm):

- [x] I1  - [ x] I2  - [x] I3 -  Endpoint GET /api/bookings/{id}
- [x] F1  - [ x] F2  - [x] F3  -  API khách hàng (tạo, xem, danh sách, validate, lỗi)

Ghi chú (nếu có):

## Pha 2 (được dùng AI)

### Cách bạn chống bán vượt số ghế khi nhiều người đặt cùng lúc

Sử dụng PESSIMISTIC_WRITE lock trên showtime khi đọc dữ liệu để đặt vé. Cách này đảm bảo chỉ một transaction có thể đọc và modify available_seats của cùng một suất chiếu tại một thời điểm, tránh race condition. Đã kiểm chứng bằng cách thêm CHECK constraint (available_seats >= 0) vào database schema để đảm bảo ngay cả khi logic có lỗi thì database cũng ngăn chặn giá trị âm.

### Cách bạn hoàn tác khi thanh toán lỗi

Sử dụng Spring @Transactional để wrap toàn bộ logic đặt vé. Khi PaymentGateway.charge() ném PaymentFailedException, tôi wrap nó thành PaymentFailedExceptionWrapper (RuntimeException) để kích hoạt rollback tự động của Spring Transaction. Nhờ đó, booking không được lưu và available_seats không bị trừ. Đã kiểm chứng bằng test BookingTest.paymentFailureRollback().

### Test bạn đã viết (tên lớp, tên test, mỗi test kiểm tra điều gì)

Lớp BookingTest:
- paymentFailureRollback: Kiểm tra khi thanh toán bị từ chối thì không có booking CONFIRMED được tạo và available_seats không thay đổi.
- bookingSuccessWithGoldDiscount: Kiểm tra đặt vé thành công với khách GOLD được giảm 15%.
- bookingNotEnoughSeats: Kiểm tra trả 409 khi suất chiếu không còn đủ ghế.
- bookingCustomerNotFound: Kiểm tra trả 404 khi khách hàng không tồn tại.
- bookingShowtimeNotFound: Kiểm tra trả 404 khi suất chiếu không tồn tại.
- bookingValidationQuantityInvalid: Kiểm tra validation trả 400 khi quantity ngoài khoảng 1-8.
- bookingValidationMissingField: Kiểm tra validation trả 400 khi thiếu trường bắt buộc.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Cách xử lý concurrency khi nhiều người đặt vé cùng lúc? | AI gợi ý dùng PESSIMISTIC_WRITE lock hoặc optimistic locking với version. | Giữ PESSIMISTIC_WRITE vì đơn giản hơn và phù hợp với bài toán đặt vé (thời gian lock ngắn). |
| 2 | Cách rollback transaction khi thanh toán thất bại? | AI gợi ý dùng @Transactional và ném RuntimeException. | Giữ, nhưng wrap PaymentFailedException thành wrapper để đảm bảo rollback. |
| 3 | Cách validate pagination parameters? | AI gợi ý dùng @Min, @Max annotations với @Validated. | Giữ vì đây là cách chuẩn của Spring Validation. |
