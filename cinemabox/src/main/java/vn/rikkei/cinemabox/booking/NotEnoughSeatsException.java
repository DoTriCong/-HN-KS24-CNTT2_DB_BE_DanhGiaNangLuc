package vn.rikkei.cinemabox.booking;

/** Suất chiếu không còn đủ ghế. */
public class NotEnoughSeatsException extends RuntimeException {

    public NotEnoughSeatsException(String message) {
        super(message);
    }
}
