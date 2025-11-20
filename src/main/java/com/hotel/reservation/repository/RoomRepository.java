package com.hotel.reservation.repository;

import com.hotel.reservation.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotel_HotelId(Long hotelId);

    List<Room> findByHotel_HotelIdAndRoomType_RoomTypeId(Long hotelId, Long roomTypeId);

    List<Room> findByHotel_HotelIdAndIsAvailableTrue(Long hotelId);

    Optional<Room> findByHotel_HotelIdAndRoomNumber(Long hotelId, String roomNumber);

    @Query("SELECT COUNT(r) FROM Room r WHERE r.hotel.hotelId = :hotelId " +
           "AND r.roomType.roomTypeId = :roomTypeId AND r.isAvailable = true")
    long countAvailableRoomsByType(Long hotelId, Long roomTypeId);
}
