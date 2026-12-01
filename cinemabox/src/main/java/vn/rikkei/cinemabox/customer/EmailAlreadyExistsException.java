package vn.rikkei.cinemabox.customer;

/** Email đã tồn tại trong hệ thống. */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
