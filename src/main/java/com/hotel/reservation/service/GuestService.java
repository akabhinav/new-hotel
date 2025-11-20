package com.hotel.reservation.service;

import com.hotel.reservation.dto.GuestDTO;
import com.hotel.reservation.entity.Guest;
import com.hotel.reservation.exception.ResourceNotFoundException;
import com.hotel.reservation.repository.GuestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GuestService {

    private final GuestRepository guestRepository;

    @Transactional
    public GuestDTO createGuest(GuestDTO guestDTO) {
        log.info("Creating new guest: {} {}", guestDTO.getFirstName(), guestDTO.getLastName());

        Guest guest = Guest.builder()
            .firstName(guestDTO.getFirstName())
            .lastName(guestDTO.getLastName())
            .email(guestDTO.getEmail())
            .phoneNumber(guestDTO.getPhoneNumber())
            .address(guestDTO.getAddress())
            .country(guestDTO.getCountry())
            .build();

        Guest savedGuest = guestRepository.save(guest);
        log.info("Guest created successfully with ID: {}", savedGuest.getGuestId());

        return convertToDTO(savedGuest);
    }

    @Transactional(readOnly = true)
    public GuestDTO getGuestById(Long guestId) {
        log.info("Fetching guest with ID: {}", guestId);

        Guest guest = guestRepository.findById(guestId)
            .orElseThrow(() -> new ResourceNotFoundException("Guest", "id", guestId));

        return convertToDTO(guest);
    }

    @Transactional(readOnly = true)
    public GuestDTO getGuestByEmail(String email) {
        log.info("Fetching guest with email: {}", email);

        Guest guest = guestRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Guest", "email", email));

        return convertToDTO(guest);
    }

    @Transactional(readOnly = true)
    public List<GuestDTO> getAllGuests() {
        log.info("Fetching all guests");

        return guestRepository.findAll().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Transactional
    public GuestDTO updateGuest(Long guestId, GuestDTO guestDTO) {
        log.info("Updating guest with ID: {}", guestId);

        Guest guest = guestRepository.findById(guestId)
            .orElseThrow(() -> new ResourceNotFoundException("Guest", "id", guestId));

        guest.setFirstName(guestDTO.getFirstName());
        guest.setLastName(guestDTO.getLastName());
        guest.setEmail(guestDTO.getEmail());
        guest.setPhoneNumber(guestDTO.getPhoneNumber());
        guest.setAddress(guestDTO.getAddress());
        guest.setCountry(guestDTO.getCountry());

        Guest updatedGuest = guestRepository.save(guest);
        log.info("Guest updated successfully: {}", guestId);

        return convertToDTO(updatedGuest);
    }

    @Transactional
    public void deleteGuest(Long guestId) {
        log.info("Deleting guest with ID: {}", guestId);

        Guest guest = guestRepository.findById(guestId)
            .orElseThrow(() -> new ResourceNotFoundException("Guest", "id", guestId));

        guestRepository.delete(guest);
        log.info("Guest deleted successfully: {}", guestId);
    }

    private GuestDTO convertToDTO(Guest guest) {
        return GuestDTO.builder()
            .guestId(guest.getGuestId())
            .firstName(guest.getFirstName())
            .lastName(guest.getLastName())
            .email(guest.getEmail())
            .phoneNumber(guest.getPhoneNumber())
            .address(guest.getAddress())
            .country(guest.getCountry())
            .build();
    }
}
