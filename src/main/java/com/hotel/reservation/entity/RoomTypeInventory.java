package com.hotel.reservation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "room_type_inventory",
    indexes = {
        @Index(name = "idx_inventory_hotel_room_date", columnList = "hotel_id, room_type_id, date")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_hotel_room_date", columnNames = {"hotel_id", "room_type_id", "date"})
    }
)
@IdClass(RoomTypeInventory.RoomTypeInventoryId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomTypeInventory {

    @Id
    @Column(name = "hotel_id")
    private Long hotelId;

    @Id
    @Column(name = "room_type_id")
    private Long roomTypeId;

    @Id
    @Column(name = "date")
    private LocalDate date;

    @Column(name = "total_inventory", nullable = false)
    private Integer totalInventory;

    @Column(name = "total_reserved", nullable = false)
    @Builder.Default
    private Integer totalReserved = 0;

    @Version
    @Column(name = "version")
    private Long version; // For optimistic locking

    /**
     * Check if rooms can be reserved (with 10% overbooking allowed)
     */
    public boolean canReserve(int roomsToReserve) {
        int maxAllowed = (int) Math.floor(totalInventory * 1.1); // 10% overbooking
        return (totalReserved + roomsToReserve) <= maxAllowed;
    }

    /**
     * Check if rooms can be reserved (without overbooking)
     */
    public boolean canReserveStrict(int roomsToReserve) {
        return (totalReserved + roomsToReserve) <= totalInventory;
    }

    /**
     * Get available rooms count
     */
    public int getAvailableRooms() {
        return Math.max(0, totalInventory - totalReserved);
    }

    // Composite Primary Key Class
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomTypeInventoryId implements Serializable {
        private Long hotelId;
        private Long roomTypeId;
        private LocalDate date;
    }
}
