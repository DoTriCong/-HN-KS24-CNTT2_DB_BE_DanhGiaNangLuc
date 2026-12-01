package vn.rikkei.cinemabox.booking;

/** Wrapper để đảm bảo transaction rollback khi thanh toán thất bại. */
public class PaymentFailedExceptionWrapper extends RuntimeException {

    public PaymentFailedExceptionWrapper(String message) {
        super(message);
    }
}
