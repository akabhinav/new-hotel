package com.hotel.reservation.service;

import com.hotel.reservation.dto.AvailabilityCheckRequest;
import com.hotel.reservation.dto.AvailabilityCheckResponse;
import com.hotel.reservation.dto.ReservationRequest;
import com.hotel.reservation.dto.ReservationResponse;
import com.hotel.reservation.entity.*;
import com.hotel.reservation.exception.DuplicateReservationException;
import com.hotel.reservation.exception.InsufficientInventoryException;
import com.hotel.reservation.exception.InvalidReservationException;
import com.hotel.reservation.exception.ResourceNotFoundException;
import com.hotel.reservation.repository.*;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final HotelRepository hotelRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final GuestRepository guestRepository;
    private final RoomTypeInventoryRepository inventoryRepository;
    private final RoomTypeRateRepository rateRepository;

    /**
     * Check availability for a room type with optimistic locking
     */
    @Transactional(readOnly = true)
    public AvailabilityCheckResponse checkAvailability(AvailabilityCheckRequest request) {
        log.info("Checking availability for hotel {}, room type {}, dates {} to {}",
            request.getHotelId(), request.getRoomTypeId(), request.getStartDate(), request.getEndDate());

        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate()) ||
            request.getEndDate().isEqual(request.getStartDate())) {
            throw new InvalidReservationException("End date must be after start date");
        }

        // Get inventory for date range
        List<RoomTypeInventory> inventoryList = inventoryRepository.findInventoryForDateRange(
            request.getHotelId(),
            request.getRoomTypeId(),
            request.getStartDate(),
            request.getEndDate().minusDays(1) // Exclude checkout date
        );

        // Check if all dates have inventory data
        long daysBetween = request.getEndDate().toEpochDay() - request.getStartDate().toEpochDay();
        if (inventoryList.size() != daysBetween) {
            throw new ResourceNotFoundException(
                "Inventory data not found for all dates in the range");
        }

        // Check if rooms are available for all dates (with 10% overbooking)
        boolean available = inventoryList.stream()
            .allMatch(inv -> inv.canReserve(request.getRoomCount()));

        int minAvailable = inventoryList.stream()
            .mapToInt(RoomTypeInventory::getAvailableRooms)
            .min()
            .orElse(0);

        // Calculate total price
        BigDecimal totalPrice = calculateTotalPrice(
            request.getHotelId(),
            request.getRoomTypeId(),
            request.getStartDate(),
            request.getEndDate(),
            request.getRoomCount()
        );

        return AvailabilityCheckResponse.builder()
            .available(available)
            .hotelId(request.getHotelId())
            .roomTypeId(request.getRoomTypeId())
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .requestedRoomCount(request.getRoomCount())
            .availableRoomCount(minAvailable)
            .totalPrice(totalPrice)
            .message(available ? "Rooms are available" : "Insufficient inventory")
            .build();
    }

    /**
     * Create a reservation with optimistic locking and retry mechanism
     * Uses reservation ID as idempotency key
     */
    @Retryable(
        retryFor = {OptimisticLockException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 100, multiplier = 2)
    )
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationResponse createReservation(ReservationRequest request) {
        log.info("Creating reservation {} for hotel {}, room type {}",
            request.getReservationId(), request.getHotelId(), request.getRoomTypeId());

        // Check for duplicate reservation using idempotency key
        if (reservationRepository.existsByReservationId(request.getReservationId())) {
            log.warn("Duplicate reservation attempt: {}", request.getReservationId());
            throw new DuplicateReservationException(request.getReservationId());
        }

        // Validate dates
        if (request.getEndDate().isBefore(request.getStartDate()) ||
            request.getEndDate().isEqual(request.getStartDate())) {
            throw new InvalidReservationException("End date must be after start date");
        }

        // Load entities
        Hotel hotel = hotelRepository.findById(request.getHotelId())
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", request.getHotelId()));

        RoomType roomType = roomTypeRepository.findById(request.getRoomTypeId())
            .orElseThrow(() -> new ResourceNotFoundException("RoomType", "id", request.getRoomTypeId()));

        Guest guest = guestRepository.findById(request.getGuestId())
            .orElseThrow(() -> new ResourceNotFoundException("Guest", "id", request.getGuestId()));

        // Check and update inventory (with optimistic locking)
        List<RoomTypeInventory> inventoryList = inventoryRepository.findInventoryForDateRange(
            request.getHotelId(),
            request.getRoomTypeId(),
            request.getStartDate(),
            request.getEndDate().minusDays(1) // Exclude checkout date
        );

        // Validate inventory availability for all dates
        for (RoomTypeInventory inventory : inventoryList) {
            if (!inventory.canReserve(request.getRoomCount())) {
                log.warn("Insufficient inventory for date {}: requested {}, available {}",
                    inventory.getDate(), request.getRoomCount(), inventory.getAvailableRooms());
                throw new InsufficientInventoryException(
                    request.getHotelId(),
                    request.getRoomTypeId(),
                    request.getRoomCount(),
                    inventory.getAvailableRooms()
                );
            }
        }

        // Update inventory (optimistic locking will prevent double booking)
        for (RoomTypeInventory inventory : inventoryList) {
            inventory.setTotalReserved(inventory.getTotalReserved() + request.getRoomCount());
            inventoryRepository.save(inventory);
        }

        // Calculate total price
        BigDecimal totalPrice = calculateTotalPrice(
            request.getHotelId(),
            request.getRoomTypeId(),
            request.getStartDate(),
            request.getEndDate(),
            request.getRoomCount()
        );

        // Create reservation
        Reservation reservation = Reservation.builder()
            .reservationId(request.getReservationId())
            .hotel(hotel)
            .roomType(roomType)
            .guest(guest)
            .startDate(request.getStartDate())
            .endDate(request.getEndDate())
            .roomCount(request.getRoomCount())
            .totalPrice(totalPrice)
            .status(Reservation.ReservationStatus.PENDING)
            .specialRequests(request.getSpecialRequests())
            .build();

        Reservation savedReservation = reservationRepository.save(reservation);
        log.info("Reservation created successfully: {}", savedReservation.getReservationId());

        return convertToResponse(savedReservation);
    }

    /**
     * Get reservation by ID
     */
    @Transactional(readOnly = true)
    public ReservationResponse getReservationById(String reservationId) {
        log.info("Fetching reservation: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        return convertToResponse(reservation);
    }

    /**
     * Get all reservations for a guest
     */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsByGuestId(Long guestId) {
        log.info("Fetching reservations for guest: {}", guestId);

        return reservationRepository.findByGuest_GuestIdOrderByCreatedAtDesc(guestId).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Cancel a reservation and release inventory
     */
    @Transactional
    public ReservationResponse cancelReservation(String reservationId) {
        log.info("Cancelling reservation: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        if (reservation.getStatus() == Reservation.ReservationStatus.CANCELLED) {
            throw new InvalidReservationException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == Reservation.ReservationStatus.REFUNDED) {
            throw new InvalidReservationException("Reservation has been refunded and cannot be cancelled");
        }

        // Release inventory
        List<RoomTypeInventory> inventoryList = inventoryRepository.findInventoryForDateRange(
            reservation.getHotel().getHotelId(),
            reservation.getRoomType().getRoomTypeId(),
            reservation.getStartDate(),
            reservation.getEndDate().minusDays(1)
        );

        for (RoomTypeInventory inventory : inventoryList) {
            inventory.setTotalReserved(Math.max(0, inventory.getTotalReserved() - reservation.getRoomCount()));
            inventoryRepository.save(inventory);
        }

        // Update reservation status
        reservation.setStatus(Reservation.ReservationStatus.CANCELLED);
        Reservation updatedReservation = reservationRepository.save(reservation);

        log.info("Reservation cancelled successfully: {}", reservationId);

        return convertToResponse(updatedReservation);
    }

    /**
     * Update reservation status (e.g., after payment)
     */
    @Transactional
    public ReservationResponse updateReservationStatus(String reservationId, Reservation.ReservationStatus status) {
        log.info("Updating reservation {} to status: {}", reservationId, status);

        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ResourceNotFoundException("Reservation", "id", reservationId));

        reservation.setStatus(status);
        Reservation updatedReservation = reservationRepository.save(reservation);

        log.info("Reservation status updated successfully: {}", reservationId);

        return convertToResponse(updatedReservation);
    }

    /**
     * Calculate total price for a reservation
     */
    private BigDecimal calculateTotalPrice(Long hotelId, Long roomTypeId,
                                          LocalDate startDate, LocalDate endDate, int roomCount) {
        List<RoomTypeRate> rates = rateRepository.findRatesForDateRange(
            hotelId, roomTypeId, startDate, endDate.minusDays(1));

        if (rates.isEmpty()) {
            // Fallback to base price if no rates found
            RoomType roomType = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("RoomType", "id", roomTypeId));

            long nights = endDate.toEpochDay() - startDate.toEpochDay();
            return roomType.getBasePrice()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(BigDecimal.valueOf(roomCount));
        }

        return rates.stream()
            .map(RoomTypeRate::getRate)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .multiply(BigDecimal.valueOf(roomCount));
    }

    /**
     * Convert Reservation entity to Response DTO
     */
    private ReservationResponse convertToResponse(Reservation reservation) {
        return ReservationResponse.builder()
            .reservationId(reservation.getReservationId())
            .hotelId(reservation.getHotel().getHotelId())
            .hotelName(reservation.getHotel().getName())
            .roomTypeId(reservation.getRoomType().getRoomTypeId())
            .roomTypeName(reservation.getRoomType().getName())
            .guestId(reservation.getGuest().getGuestId())
            .guestName(reservation.getGuest().getFirstName() + " " + reservation.getGuest().getLastName())
            .startDate(reservation.getStartDate())
            .endDate(reservation.getEndDate())
            .roomCount(reservation.getRoomCount())
            .totalPrice(reservation.getTotalPrice())
            .status(reservation.getStatus())
            .specialRequests(reservation.getSpecialRequests())
            .createdAt(reservation.getCreatedAt())
            .updatedAt(reservation.getUpdatedAt())
            .build();
    }
}
