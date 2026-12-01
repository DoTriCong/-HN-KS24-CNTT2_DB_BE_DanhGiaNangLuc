package vn.rikkei.cinemabox.booking;

/** Vé không ở trạng thái hợp lệ để thực hiện thao tác. */
public class InvalidBookingStateException extends RuntimeException {

    public InvalidBookingStateException(String message) {
        super(message);
    }
}
