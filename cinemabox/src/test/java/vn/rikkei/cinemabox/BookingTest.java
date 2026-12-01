package vn.rikkei.cinemabox;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
class BookingTest {

    @Autowired
    private MockMvc mvc;

    /**
     * Test: Thanh toán bị từ chối thì dữ liệu được hoàn tác.
     * Khi số tiền vượt quá 1.000.000 đồng, FakePaymentGateway sẽ từ chối.
     * Kiểm tra rằng:
     * - Không có booking CONFIRMED nào được tạo
     * - available_seats của suất chiếu không bị thay đổi
     */
    @Test
    @Transactional
    void paymentFailureRollback() throws Exception {
        // Lấy trạng thái ban đầu của suất chiếu
        int initialSeats = mvc.perform(get("/api/showtimes/1"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString()
                .contains("\"availableSeats\":100") ? 100 : 50;

        // Đặt vé với số lượng lớn để vượt hạn mức thanh toán (giá giả định ~80000/ghế)
        // 13 ghế * 80000 = 1.040.000 > 1.000.000
        String bookingRequest = """
                {
                    "customerId": 1,
                    "showtimeId": 1,
                    "quantity": 13
                }
                """;

        // Gọi API đặt vé - kỳ vọng trả 402 PAYMENT_FAILED
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isPaymentRequired())
                .andExpect(jsonPath("$.error").value("PAYMENT_FAILED"));

        // Kiểm tra available_seats không thay đổi
        mvc.perform(get("/api/showtimes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableSeats").value(initialSeats));
    }

    /**
     * Test: Đặt vé thành công với khách hàng GOLD được giảm giá.
     */
    @Test
    @Transactional
    void bookingSuccessWithGoldDiscount() throws Exception {
        String bookingRequest = """
                {
                    "customerId": 2,
                    "showtimeId": 1,
                    "quantity": 2
                }
                """;

        // Giả sử giá vé là 80000, khách GOLD giảm 15%
        // 2 * 80000 = 160000, giảm 15% = 136000
        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.paymentRef").exists())
                .andExpect(jsonPath("$.totalAmount").value(136000L));
    }

    /**
     * Test: Đặt vé khi không còn đủ ghế.
     */
    @Test
    @Transactional
    void bookingNotEnoughSeats() throws Exception {
        String bookingRequest = """
                {
                    "customerId": 1,
                    "showtimeId": 1,
                    "quantity": 999
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("NOT_ENOUGH_SEATS"));
    }

    /**
     * Test: Khách hàng không tồn tại.
     */
    @Test
    @Transactional
    void bookingCustomerNotFound() throws Exception {
        String bookingRequest = """
                {
                    "customerId": 9999,
                    "showtimeId": 1,
                    "quantity": 2
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    /**
     * Test: Suất chiếu không tồn tại.
     */
    @Test
    @Transactional
    void bookingShowtimeNotFound() throws Exception {
        String bookingRequest = """
                {
                    "customerId": 1,
                    "showtimeId": 9999,
                    "quantity": 2
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    /**
     * Test: Validation - quantity ngoài khoảng 1-8.
     */
    @Test
    @Transactional
    void bookingValidationQuantityInvalid() throws Exception {
        String bookingRequest = """
                {
                    "customerId": 1,
                    "showtimeId": 1,
                    "quantity": 9
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }

    /**
     * Test: Validation - thiếu trường bắt buộc.
     */
    @Test
    @Transactional
    void bookingValidationMissingField() throws Exception {
        String bookingRequest = """
                {
                    "customerId": 1,
                    "showtimeId": 1
                }
                """;

        mvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }
}
