package com.hotel.reservation.controller;

import com.hotel.reservation.dto.AvailabilityCheckRequest;
import com.hotel.reservation.dto.AvailabilityCheckResponse;
import com.hotel.reservation.dto.ReservationRequest;
import com.hotel.reservation.dto.ReservationResponse;
import com.hotel.reservation.entity.Reservation;
import com.hotel.reservation.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservation Management", description = "APIs for managing reservations")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/check-availability")
    @Operation(summary = "Check room availability", description = "Check if rooms are available for a date range")
    public ResponseEntity<AvailabilityCheckResponse> checkAvailability(
            @Valid @RequestBody AvailabilityCheckRequest request) {
        AvailabilityCheckResponse response = reservationService.checkAvailability(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @Operation(summary = "Create a reservation", description = "Make a new room reservation")
    public ResponseEntity<ReservationResponse> createReservation(
            @Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.createReservation(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get reservation by ID", description = "Get detailed information about a reservation")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable("id") String reservationId) {
        ReservationResponse response = reservationService.getReservationById(reservationId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/guest/{guestId}")
    @Operation(summary = "Get reservations by guest", description = "Get all reservations for a specific guest")
    public ResponseEntity<List<ReservationResponse>> getReservationsByGuestId(
            @PathVariable Long guestId) {
        List<ReservationResponse> responses = reservationService.getReservationsByGuestId(guestId);
        return ResponseEntity.ok(responses);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Cancel reservation", description = "Cancel a reservation")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable("id") String reservationId) {
        ReservationResponse response = reservationService.cancelReservation(reservationId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update reservation status", description = "Admin only - Update reservation status")
    public ResponseEntity<ReservationResponse> updateReservationStatus(
            @PathVariable("id") String reservationId,
            @RequestParam Reservation.ReservationStatus status) {
        ReservationResponse response = reservationService.updateReservationStatus(reservationId, status);
        return ResponseEntity.ok(response);
    }
}
