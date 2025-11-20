package com.hotel.reservation.exception;

public class DuplicateReservationException extends RuntimeException {
    public DuplicateReservationException(String message) {
        super(message);
    }

    public DuplicateReservationException(String reservationId) {
        super(String.format("Reservation with ID '%s' already exists", reservationId));
    }
}
