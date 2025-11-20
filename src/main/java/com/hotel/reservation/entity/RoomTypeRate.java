package com.hotel.reservation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "room_type_rate",
    indexes = {
        @Index(name = "idx_rate_hotel_room_date", columnList = "hotel_id, room_type_id, date")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_hotel_room_rate_date", columnNames = {"hotel_id", "room_type_id", "date"})
    }
)
@IdClass(RoomTypeRate.RoomTypeRateId.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomTypeRate {

    @Id
    @Column(name = "hotel_id")
    private Long hotelId;

    @Id
    @Column(name = "room_type_id")
    private Long roomTypeId;

    @Id
    @Column(name = "date")
    private LocalDate date;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal rate;

    @Column(length = 50)
    private String currency;

    // Composite Primary Key Class
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomTypeRateId implements Serializable {
        private Long hotelId;
        private Long roomTypeId;
        private LocalDate date;
    }
}
