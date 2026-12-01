package vn.rikkei.cinemabox.booking;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** DTO nhận từ client khi đặt vé. */
public record BookingRequest(
        @NotNull(message = "customerId bắt buộc")
        Long customerId,

        @NotNull(message = "showtimeId bắt buộc")
        Long showtimeId,

        @NotNull(message = "quantity bắt buộc")
        @Min(value = 1, message = "quantity từ 1 đến 8")
        @Max(value = 8, message = "quantity từ 1 đến 8")
        Integer quantity) {
}
