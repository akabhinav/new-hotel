package com.hotel.reservation.repository;

import com.hotel.reservation.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {

    List<Reservation> findByGuest_GuestId(Long guestId);

    List<Reservation> findByGuest_GuestIdOrderByCreatedAtDesc(Long guestId);

    List<Reservation> findByHotel_HotelIdAndStatus(Long hotelId, Reservation.ReservationStatus status);

    @Query("SELECT r FROM Reservation r WHERE r.hotel.hotelId = :hotelId " +
           "AND r.startDate <= :endDate AND r.endDate >= :startDate " +
           "AND r.status IN ('PENDING', 'PAID', 'CONFIRMED')")
    List<Reservation> findActiveReservationsForDateRange(Long hotelId, LocalDate startDate, LocalDate endDate);

    boolean existsByReservationId(String reservationId);
}
