package com.hotel.reservation.controller;

import com.hotel.reservation.dto.RoomTypeDTO;
import com.hotel.reservation.service.RoomTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/hotels/{hotelId}/room-types")
@RequiredArgsConstructor
@Tag(name = "Room Type Management", description = "APIs for managing room types")
public class RoomTypeController {

    private final RoomTypeService roomTypeService;

    @PostMapping
    @Operation(summary = "Create room type", description = "Admin only - Add a new room type to a hotel")
    public ResponseEntity<RoomTypeDTO> createRoomType(
            @PathVariable Long hotelId,
            @Valid @RequestBody RoomTypeDTO roomTypeDTO) {
        roomTypeDTO.setHotelId(hotelId);
        RoomTypeDTO createdRoomType = roomTypeService.createRoomType(roomTypeDTO);
        return new ResponseEntity<>(createdRoomType, HttpStatus.CREATED);
    }

    @GetMapping("/{roomTypeId}")
    @Operation(summary = "Get room type by ID", description = "Get detailed information about a room type")
    public ResponseEntity<RoomTypeDTO> getRoomTypeById(@PathVariable Long roomTypeId) {
        RoomTypeDTO roomType = roomTypeService.getRoomTypeById(roomTypeId);
        return ResponseEntity.ok(roomType);
    }

    @GetMapping
    @Operation(summary = "Get room types by hotel", description = "Get all room types for a specific hotel")
    public ResponseEntity<List<RoomTypeDTO>> getRoomTypesByHotelId(@PathVariable Long hotelId) {
        List<RoomTypeDTO> roomTypes = roomTypeService.getRoomTypesByHotelId(hotelId);
        return ResponseEntity.ok(roomTypes);
    }

    @PutMapping("/{roomTypeId}")
    @Operation(summary = "Update room type", description = "Admin only - Update room type information")
    public ResponseEntity<RoomTypeDTO> updateRoomType(
            @PathVariable Long roomTypeId,
            @Valid @RequestBody RoomTypeDTO roomTypeDTO) {
        RoomTypeDTO updatedRoomType = roomTypeService.updateRoomType(roomTypeId, roomTypeDTO);
        return ResponseEntity.ok(updatedRoomType);
    }

    @DeleteMapping("/{roomTypeId}")
    @Operation(summary = "Delete room type", description = "Admin only - Delete a room type")
    public ResponseEntity<Void> deleteRoomType(@PathVariable Long roomTypeId) {
        roomTypeService.deleteRoomType(roomTypeId);
        return ResponseEntity.noContent().build();
    }
}
