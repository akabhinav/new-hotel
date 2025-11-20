package com.hotel.reservation.service;

import com.hotel.reservation.entity.RoomTypeInventory;
import com.hotel.reservation.exception.ResourceNotFoundException;
import com.hotel.reservation.repository.RoomTypeInventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final RoomTypeInventoryRepository inventoryRepository;

    /**
     * Initialize inventory for a room type for a date range
     */
    @Transactional
    public void initializeInventory(Long hotelId, Long roomTypeId, LocalDate startDate,
                                    LocalDate endDate, int totalInventory) {
        log.info("Initializing inventory for hotel {}, room type {}, dates {} to {}, total: {}",
            hotelId, roomTypeId, startDate, endDate, totalInventory);

        LocalDate currentDate = startDate;
        int count = 0;

        while (!currentDate.isAfter(endDate)) {
            RoomTypeInventory inventory = inventoryRepository
                .findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, currentDate)
                .orElse(RoomTypeInventory.builder()
                    .hotelId(hotelId)
                    .roomTypeId(roomTypeId)
                    .date(currentDate)
                    .totalInventory(totalInventory)
                    .totalReserved(0)
                    .build());

            inventory.setTotalInventory(totalInventory);
            inventoryRepository.save(inventory);

            currentDate = currentDate.plusDays(1);
            count++;
        }

        log.info("Inventory initialized for {} days", count);
    }

    /**
     * Update total inventory for a specific date
     */
    @Transactional
    public RoomTypeInventory updateInventory(Long hotelId, Long roomTypeId, LocalDate date, int totalInventory) {
        log.info("Updating inventory for hotel {}, room type {}, date {}: {}",
            hotelId, roomTypeId, date, totalInventory);

        RoomTypeInventory inventory = inventoryRepository
            .findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, date)
            .orElseThrow(() -> new ResourceNotFoundException(
                String.format("Inventory not found for hotel %d, room type %d, date %s",
                    hotelId, roomTypeId, date)));

        if (totalInventory < inventory.getTotalReserved()) {
            throw new IllegalArgumentException(
                String.format("Cannot set total inventory (%d) less than total reserved (%d)",
                    totalInventory, inventory.getTotalReserved()));
        }

        inventory.setTotalInventory(totalInventory);
        RoomTypeInventory savedInventory = inventoryRepository.save(inventory);

        log.info("Inventory updated successfully");
        return savedInventory;
    }

    /**
     * Get inventory for a specific date
     */
    @Transactional(readOnly = true)
    public RoomTypeInventory getInventory(Long hotelId, Long roomTypeId, LocalDate date) {
        log.info("Fetching inventory for hotel {}, room type {}, date {}", hotelId, roomTypeId, date);

        return inventoryRepository.findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, date)
            .orElseThrow(() -> new ResourceNotFoundException(
                String.format("Inventory not found for hotel %d, room type %d, date %s",
                    hotelId, roomTypeId, date)));
    }

    /**
     * Get inventory for a date range
     */
    @Transactional(readOnly = true)
    public List<RoomTypeInventory> getInventoryForDateRange(Long hotelId, Long roomTypeId,
                                                            LocalDate startDate, LocalDate endDate) {
        log.info("Fetching inventory for hotel {}, room type {}, dates {} to {}",
            hotelId, roomTypeId, startDate, endDate);

        return inventoryRepository.findInventoryForDateRange(hotelId, roomTypeId, startDate, endDate);
    }

    /**
     * Delete inventory for a specific date
     */
    @Transactional
    public void deleteInventory(Long hotelId, Long roomTypeId, LocalDate date) {
        log.info("Deleting inventory for hotel {}, room type {}, date {}", hotelId, roomTypeId, date);

        RoomTypeInventory inventory = inventoryRepository
            .findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, date)
            .orElseThrow(() -> new ResourceNotFoundException(
                String.format("Inventory not found for hotel %d, room type %d, date %s",
                    hotelId, roomTypeId, date)));

        if (inventory.getTotalReserved() > 0) {
            throw new IllegalStateException(
                String.format("Cannot delete inventory with %d reserved rooms", inventory.getTotalReserved()));
        }

        inventoryRepository.delete(inventory);
        log.info("Inventory deleted successfully");
    }
}
