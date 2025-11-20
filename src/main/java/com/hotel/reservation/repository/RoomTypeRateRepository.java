package com.hotel.reservation.repository;

import com.hotel.reservation.entity.RoomTypeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomTypeRateRepository extends
    JpaRepository<RoomTypeRate, RoomTypeRate.RoomTypeRateId> {

    @Query("SELECT r FROM RoomTypeRate r WHERE r.hotelId = :hotelId " +
           "AND r.roomTypeId = :roomTypeId AND r.date BETWEEN :startDate AND :endDate " +
           "ORDER BY r.date")
    List<RoomTypeRate> findRatesForDateRange(
        Long hotelId, Long roomTypeId, LocalDate startDate, LocalDate endDate);

    Optional<RoomTypeRate> findByHotelIdAndRoomTypeIdAndDate(
        Long hotelId, Long roomTypeId, LocalDate date);

    List<RoomTypeRate> findByHotelIdAndRoomTypeId(Long hotelId, Long roomTypeId);
}
