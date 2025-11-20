package com.hotel.reservation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomTypeDTO {
    private Long roomTypeId;

    @NotNull(message = "Hotel ID is required")
    private Long hotelId;

    @NotBlank(message = "Room type name is required")
    private String name;

    private String description;
    private Integer maxOccupancy;
    private BigDecimal basePrice;
    private String bedType;
    private Integer roomSize;
    private Boolean hasWifi;
    private Boolean hasBreakfast;
    private Boolean isSmokingAllowed;
}
