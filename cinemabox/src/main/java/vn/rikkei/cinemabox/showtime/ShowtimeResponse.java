package vn.rikkei.cinemabox.showtime;

import java.time.LocalDateTime;

/** DTO trả ra ngoài cho suất chiếu. */
public record ShowtimeResponse(
        Long id,
        Long movieId,
        Long roomId,
        LocalDateTime startTime,
        Long price,
        Integer availableSeats) {

    public static ShowtimeResponse from(Showtime s) {
        return new ShowtimeResponse(
                s.getId(),
                s.getMovie() != null ? s.getMovie().getId() : null,
                s.getRoom() != null ? s.getRoom().getId() : null,
                s.getStartTime(),
                s.getPrice(),
                s.getAvailableSeats()
        );
    }
}
