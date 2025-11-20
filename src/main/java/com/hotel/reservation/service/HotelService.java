package com.hotel.reservation.service;

import com.hotel.reservation.dto.HotelDTO;
import com.hotel.reservation.entity.Hotel;
import com.hotel.reservation.exception.ResourceNotFoundException;
import com.hotel.reservation.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HotelService {

    private final HotelRepository hotelRepository;

    @Transactional
    public HotelDTO createHotel(HotelDTO hotelDTO) {
        log.info("Creating new hotel: {}", hotelDTO.getName());

        Hotel hotel = Hotel.builder()
            .name(hotelDTO.getName())
            .address(hotelDTO.getAddress())
            .location(hotelDTO.getLocation())
            .description(hotelDTO.getDescription())
            .phoneNumber(hotelDTO.getPhoneNumber())
            .email(hotelDTO.getEmail())
            .starRating(hotelDTO.getStarRating())
            .build();

        Hotel savedHotel = hotelRepository.save(hotel);
        log.info("Hotel created successfully with ID: {}", savedHotel.getHotelId());

        return convertToDTO(savedHotel);
    }

    @Cacheable(value = "hotels", key = "#hotelId")
    @Transactional(readOnly = true)
    public HotelDTO getHotelById(Long hotelId) {
        log.info("Fetching hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        return convertToDTO(hotel);
    }

    @Transactional(readOnly = true)
    public List<HotelDTO> getAllHotels() {
        log.info("Fetching all hotels");

        return hotelRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HotelDTO> searchHotels(String keyword) {
        log.info("Searching hotels with keyword: {}", keyword);

        return hotelRepository.searchHotels(keyword).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<HotelDTO> getHotelsByLocation(String location) {
        log.info("Fetching hotels by location: {}", location);

        return hotelRepository.findByLocation(location).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @CacheEvict(value = "hotels", key = "#hotelId")
    @Transactional
    public HotelDTO updateHotel(Long hotelId, HotelDTO hotelDTO) {
        log.info("Updating hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        hotel.setName(hotelDTO.getName());
        hotel.setAddress(hotelDTO.getAddress());
        hotel.setLocation(hotelDTO.getLocation());
        hotel.setDescription(hotelDTO.getDescription());
        hotel.setPhoneNumber(hotelDTO.getPhoneNumber());
        hotel.setEmail(hotelDTO.getEmail());
        hotel.setStarRating(hotelDTO.getStarRating());

        Hotel updatedHotel = hotelRepository.save(hotel);
        log.info("Hotel updated successfully: {}", hotelId);

        return convertToDTO(updatedHotel);
    }

    @CacheEvict(value = "hotels", key = "#hotelId")
    @Transactional
    public void deleteHotel(Long hotelId) {
        log.info("Deleting hotel with ID: {}", hotelId);

        Hotel hotel = hotelRepository.findById(hotelId)
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        hotelRepository.delete(hotel);
        log.info("Hotel deleted successfully: {}", hotelId);
    }

    private HotelDTO convertToDTO(Hotel hotel) {
        return HotelDTO.builder()
            .hotelId(hotel.getHotelId())
            .name(hotel.getName())
            .address(hotel.getAddress())
            .location(hotel.getLocation())
            .description(hotel.getDescription())
            .phoneNumber(hotel.getPhoneNumber())
            .email(hotel.getEmail())
            .starRating(hotel.getStarRating())
            .build();
    }
}
