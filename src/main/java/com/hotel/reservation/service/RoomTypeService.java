package com.hotel.reservation.service;

import com.hotel.reservation.dto.RoomTypeDTO;
import com.hotel.reservation.entity.Hotel;
import com.hotel.reservation.entity.RoomType;
import com.hotel.reservation.exception.ResourceNotFoundException;
import com.hotel.reservation.repository.HotelRepository;
import com.hotel.reservation.repository.RoomTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomTypeService {

    private final RoomTypeRepository roomTypeRepository;
    private final HotelRepository hotelRepository;

    @Transactional
    public RoomTypeDTO createRoomType(RoomTypeDTO roomTypeDTO) {
        log.info("Creating new room type for hotel ID: {}", roomTypeDTO.getHotelId());

        Hotel hotel = hotelRepository.findById(roomTypeDTO.getHotelId())
            .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", roomTypeDTO.getHotelId()));

        RoomType roomType = RoomType.builder()
            .hotel(hotel)
            .name(roomTypeDTO.getName())
            .description(roomTypeDTO.getDescription())
            .maxOccupancy(roomTypeDTO.getMaxOccupancy())
            .basePrice(roomTypeDTO.getBasePrice())
            .bedType(roomTypeDTO.getBedType())
            .roomSize(roomTypeDTO.getRoomSize())
            .hasWifi(roomTypeDTO.getHasWifi())
            .hasBreakfast(roomTypeDTO.getHasBreakfast())
            .isSmokingAllowed(roomTypeDTO.getIsSmokingAllowed())
            .build();

        RoomType savedRoomType = roomTypeRepository.save(roomType);
        log.info("Room type created successfully with ID: {}", savedRoomType.getRoomTypeId());

        return convertToDTO(savedRoomType);
    }

    @Transactional(readOnly = true)
    public RoomTypeDTO getRoomTypeById(Long roomTypeId) {
        log.info("Fetching room type with ID: {}", roomTypeId);

        RoomType roomType = roomTypeRepository.findById(roomTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("RoomType", "id", roomTypeId));

        return convertToDTO(roomType);
    }

    @Transactional(readOnly = true)
    public List<RoomTypeDTO> getRoomTypesByHotelId(Long hotelId) {
        log.info("Fetching room types for hotel ID: {}", hotelId);

        return roomTypeRepository.findByHotel_HotelId(hotelId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public RoomTypeDTO updateRoomType(Long roomTypeId, RoomTypeDTO roomTypeDTO) {
        log.info("Updating room type with ID: {}", roomTypeId);

        RoomType roomType = roomTypeRepository.findById(roomTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("RoomType", "id", roomTypeId));

        roomType.setName(roomTypeDTO.getName());
        roomType.setDescription(roomTypeDTO.getDescription());
        roomType.setMaxOccupancy(roomTypeDTO.getMaxOccupancy());
        roomType.setBasePrice(roomTypeDTO.getBasePrice());
        roomType.setBedType(roomTypeDTO.getBedType());
        roomType.setRoomSize(roomTypeDTO.getRoomSize());
        roomType.setHasWifi(roomTypeDTO.getHasWifi());
        roomType.setHasBreakfast(roomTypeDTO.getHasBreakfast());
        roomType.setIsSmokingAllowed(roomTypeDTO.getIsSmokingAllowed());

        RoomType updatedRoomType = roomTypeRepository.save(roomType);
        log.info("Room type updated successfully: {}", roomTypeId);

        return convertToDTO(updatedRoomType);
    }

    @Transactional
    public void deleteRoomType(Long roomTypeId) {
        log.info("Deleting room type with ID: {}", roomTypeId);

        RoomType roomType = roomTypeRepository.findById(roomTypeId)
            .orElseThrow(() -> new ResourceNotFoundException("RoomType", "id", roomTypeId));

        roomTypeRepository.delete(roomType);
        log.info("Room type deleted successfully: {}", roomTypeId);
    }

    private RoomTypeDTO convertToDTO(RoomType roomType) {
        return RoomTypeDTO.builder()
            .roomTypeId(roomType.getRoomTypeId())
            .hotelId(roomType.getHotel().getHotelId())
            .name(roomType.getName())
            .description(roomType.getDescription())
            .maxOccupancy(roomType.getMaxOccupancy())
            .basePrice(roomType.getBasePrice())
            .bedType(roomType.getBedType())
            .roomSize(roomType.getRoomSize())
            .hasWifi(roomType.getHasWifi())
            .hasBreakfast(roomType.getHasBreakfast())
            .isSmokingAllowed(roomType.getIsSmokingAllowed())
            .build();
    }
}
