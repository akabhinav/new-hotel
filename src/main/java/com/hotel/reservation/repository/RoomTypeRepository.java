package com.hotel.reservation.repository;

import com.hotel.reservation.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {

    List<RoomType> findByHotel_HotelId(Long hotelId);

    List<RoomType> findByHotel_HotelIdAndMaxOccupancyGreaterThanEqual(Long hotelId, Integer occupancy);
}
