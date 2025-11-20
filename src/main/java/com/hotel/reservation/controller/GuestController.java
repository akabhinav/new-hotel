package com.hotel.reservation.controller;

import com.hotel.reservation.dto.GuestDTO;
import com.hotel.reservation.service.GuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/guests")
@RequiredArgsConstructor
@Tag(name = "Guest Management", description = "APIs for managing guests")
public class GuestController {

    private final GuestService guestService;

    @PostMapping
    @Operation(summary = "Create a new guest", description = "Register a new guest")
    public ResponseEntity<GuestDTO> createGuest(@Valid @RequestBody GuestDTO guestDTO) {
        GuestDTO createdGuest = guestService.createGuest(guestDTO);
        return new ResponseEntity<>(createdGuest, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get guest by ID", description = "Get detailed information about a guest")
    public ResponseEntity<GuestDTO> getGuestById(@PathVariable("id") Long guestId) {
        GuestDTO guest = guestService.getGuestById(guestId);
        return ResponseEntity.ok(guest);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get guest by email", description = "Find a guest by their email address")
    public ResponseEntity<GuestDTO> getGuestByEmail(@PathVariable String email) {
        GuestDTO guest = guestService.getGuestByEmail(email);
        return ResponseEntity.ok(guest);
    }

    @GetMapping
    @Operation(summary = "Get all guests", description = "Admin only - Get a list of all guests")
    public ResponseEntity<List<GuestDTO>> getAllGuests() {
        List<GuestDTO> guests = guestService.getAllGuests();
        return ResponseEntity.ok(guests);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update guest", description = "Update guest information")
    public ResponseEntity<GuestDTO> updateGuest(
            @PathVariable("id") Long guestId,
            @Valid @RequestBody GuestDTO guestDTO) {
        GuestDTO updatedGuest = guestService.updateGuest(guestId, guestDTO);
        return ResponseEntity.ok(updatedGuest);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete guest", description = "Admin only - Delete a guest")
    public ResponseEntity<Void> deleteGuest(@PathVariable("id") Long guestId) {
        guestService.deleteGuest(guestId);
        return ResponseEntity.noContent().build();
    }
}
