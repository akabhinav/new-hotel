package com.hotel.reservation.controller;

import com.hotel.reservation.dto.HotelDTO;
import com.hotel.reservation.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/hotels")
@RequiredArgsConstructor
@Tag(name = "Hotel Management", description = "APIs for managing hotels")
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    @Operation(summary = "Create a new hotel", description = "Admin only - Create a new hotel")
    public ResponseEntity<HotelDTO> createHotel(@Valid @RequestBody HotelDTO hotelDTO) {
        HotelDTO createdHotel = hotelService.createHotel(hotelDTO);
        return new ResponseEntity<>(createdHotel, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Get detailed information about a hotel")
    public ResponseEntity<HotelDTO> getHotelById(@PathVariable("id") Long hotelId) {
        HotelDTO hotel = hotelService.getHotelById(hotelId);
        return ResponseEntity.ok(hotel);
    }

    @GetMapping
    @Operation(summary = "Get all hotels", description = "Get a list of all hotels")
    public ResponseEntity<List<HotelDTO>> getAllHotels() {
        List<HotelDTO> hotels = hotelService.getAllHotels();
        return ResponseEntity.ok(hotels);
    }

    @GetMapping("/search")
    @Operation(summary = "Search hotels", description = "Search hotels by keyword")
    public ResponseEntity<List<HotelDTO>> searchHotels(@RequestParam String keyword) {
        List<HotelDTO> hotels = hotelService.searchHotels(keyword);
        return ResponseEntity.ok(hotels);
    }

    @GetMapping("/location/{location}")
    @Operation(summary = "Get hotels by location", description = "Get hotels in a specific location")
    public ResponseEntity<List<HotelDTO>> getHotelsByLocation(@PathVariable String location) {
        List<HotelDTO> hotels = hotelService.getHotelsByLocation(location);
        return ResponseEntity.ok(hotels);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update hotel", description = "Admin only - Update hotel information")
    public ResponseEntity<HotelDTO> updateHotel(
            @PathVariable("id") Long hotelId,
            @Valid @RequestBody HotelDTO hotelDTO) {
        HotelDTO updatedHotel = hotelService.updateHotel(hotelId, hotelDTO);
        return ResponseEntity.ok(updatedHotel);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete hotel", description = "Admin only - Delete a hotel")
    public ResponseEntity<Void> deleteHotel(@PathVariable("id") Long hotelId) {
        hotelService.deleteHotel(hotelId);
        return ResponseEntity.noContent().build();
    }
}
