package com.hotel.reservation.repository;

import com.hotel.reservation.entity.RoomTypeInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomTypeInventoryRepository extends
    JpaRepository<RoomTypeInventory, RoomTypeInventory.RoomTypeInventoryId> {

    @Query("SELECT i FROM RoomTypeInventory i WHERE i.hotelId = :hotelId " +
           "AND i.roomTypeId = :roomTypeId AND i.date BETWEEN :startDate AND :endDate " +
           "ORDER BY i.date")
    List<RoomTypeInventory> findInventoryForDateRange(
        Long hotelId, Long roomTypeId, LocalDate startDate, LocalDate endDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM RoomTypeInventory i WHERE i.hotelId = :hotelId " +
           "AND i.roomTypeId = :roomTypeId AND i.date BETWEEN :startDate AND :endDate " +
           "ORDER BY i.date")
    List<RoomTypeInventory> findInventoryForDateRangeWithLock(
        Long hotelId, Long roomTypeId, LocalDate startDate, LocalDate endDate);

    Optional<RoomTypeInventory> findByHotelIdAndRoomTypeIdAndDate(
        Long hotelId, Long roomTypeId, LocalDate date);

    @Modifying
    @Query("UPDATE RoomTypeInventory i SET i.totalReserved = i.totalReserved + :count " +
           "WHERE i.hotelId = :hotelId AND i.roomTypeId = :roomTypeId " +
           "AND i.date BETWEEN :startDate AND :endDate")
    int incrementReservedCount(Long hotelId, Long roomTypeId, LocalDate startDate,
                               LocalDate endDate, int count);

    @Modifying
    @Query("UPDATE RoomTypeInventory i SET i.totalReserved = i.totalReserved - :count " +
           "WHERE i.hotelId = :hotelId AND i.roomTypeId = :roomTypeId " +
           "AND i.date BETWEEN :startDate AND :endDate AND i.totalReserved >= :count")
    int decrementReservedCount(Long hotelId, Long roomTypeId, LocalDate startDate,
                               LocalDate endDate, int count);

    List<RoomTypeInventory> findByHotelIdAndRoomTypeId(Long hotelId, Long roomTypeId);
}
