package com.hotel.reservation.repository;

import com.hotel.reservation.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

    Optional<Hotel> findByName(String name);

    List<Hotel> findByLocation(String location);

    @Query("SELECT h FROM Hotel h WHERE LOWER(h.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(h.location) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Hotel> searchHotels(String keyword);

    List<Hotel> findByStarRatingGreaterThanEqual(Integer starRating);
}
