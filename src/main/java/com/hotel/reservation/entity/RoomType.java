package com.hotel.reservation.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "room_type", indexes = {
    @Index(name = "idx_room_type_hotel", columnList = "hotel_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_type_id")
    private Long roomTypeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    @Column(nullable = false, length = 100)
    private String name; // e.g., "Standard Room", "King Suite", "Queen Room"

    @Column(length = 1000)
    private String description;

    @Column(name = "max_occupancy")
    private Integer maxOccupancy;

    @Column(name = "base_price", precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "bed_type", length = 50)
    private String bedType; // e.g., "King", "Queen", "Twin"

    @Column(name = "room_size")
    private Integer roomSize; // in square feet or meters

    @Column(name = "has_wifi")
    private Boolean hasWifi;

    @Column(name = "has_breakfast")
    private Boolean hasBreakfast;

    @Column(name = "is_smoking_allowed")
    private Boolean isSmokingAllowed;
}
