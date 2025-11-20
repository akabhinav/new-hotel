package com.hotel.reservation.exception;

public class InsufficientInventoryException extends RuntimeException {
    public InsufficientInventoryException(String message) {
        super(message);
    }

    public InsufficientInventoryException(Long hotelId, Long roomTypeId, int requested, int available) {
        super(String.format("Insufficient inventory for hotel %d, room type %d. Requested: %d, Available: %d",
            hotelId, roomTypeId, requested, available));
    }
}
