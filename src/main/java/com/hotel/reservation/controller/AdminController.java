package com.hotel.reservation.controller;

import com.hotel.reservation.entity.RoomTypeInventory;
import com.hotel.reservation.entity.RoomTypeRate;
import com.hotel.reservation.service.InventoryService;
import com.hotel.reservation.service.RateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Management", description = "Admin APIs for managing inventory and rates")
public class AdminController {

    private final InventoryService inventoryService;
    private final RateService rateService;

    // ========== Inventory Management ==========

    @PostMapping("/hotels/{hotelId}/room-types/{roomTypeId}/inventory/init")
    @Operation(summary = "Initialize inventory", description = "Initialize inventory for a date range")
    public ResponseEntity<String> initializeInventory(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam int totalInventory) {
        inventoryService.initializeInventory(hotelId, roomTypeId, startDate, endDate, totalInventory);
        return ResponseEntity.ok("Inventory initialized successfully");
    }

    @PutMapping("/hotels/{hotelId}/room-types/{roomTypeId}/inventory")
    @Operation(summary = "Update inventory", description = "Update inventory for a specific date")
    public ResponseEntity<RoomTypeInventory> updateInventory(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam int totalInventory) {
        RoomTypeInventory inventory = inventoryService.updateInventory(hotelId, roomTypeId, date, totalInventory);
        return ResponseEntity.ok(inventory);
    }

    @GetMapping("/hotels/{hotelId}/room-types/{roomTypeId}/inventory")
    @Operation(summary = "Get inventory", description = "Get inventory for a date or date range")
    public ResponseEntity<List<RoomTypeInventory>> getInventory(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        if (endDate == null) {
            RoomTypeInventory inventory = inventoryService.getInventory(hotelId, roomTypeId, startDate);
            return ResponseEntity.ok(List.of(inventory));
        } else {
            List<RoomTypeInventory> inventoryList = inventoryService.getInventoryForDateRange(
                hotelId, roomTypeId, startDate, endDate);
            return ResponseEntity.ok(inventoryList);
        }
    }

    @DeleteMapping("/hotels/{hotelId}/room-types/{roomTypeId}/inventory")
    @Operation(summary = "Delete inventory", description = "Delete inventory for a specific date")
    public ResponseEntity<Void> deleteInventory(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        inventoryService.deleteInventory(hotelId, roomTypeId, date);
        return ResponseEntity.noContent().build();
    }

    // ========== Rate Management ==========

    @PostMapping("/hotels/{hotelId}/room-types/{roomTypeId}/rates")
    @Operation(summary = "Set room rate", description = "Set rate for a specific date")
    public ResponseEntity<RoomTypeRate> setRate(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam BigDecimal rate,
            @RequestParam(defaultValue = "USD") String currency) {
        RoomTypeRate roomTypeRate = rateService.setRate(hotelId, roomTypeId, date, rate, currency);
        return ResponseEntity.ok(roomTypeRate);
    }

    @PostMapping("/hotels/{hotelId}/room-types/{roomTypeId}/rates/bulk")
    @Operation(summary = "Set rates for date range", description = "Set the same rate for multiple dates")
    public ResponseEntity<String> setRatesForDateRange(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam BigDecimal rate,
            @RequestParam(defaultValue = "USD") String currency) {
        rateService.setRatesForDateRange(hotelId, roomTypeId, startDate, endDate, rate, currency);
        return ResponseEntity.ok("Rates set successfully for date range");
    }

    @GetMapping("/hotels/{hotelId}/room-types/{roomTypeId}/rates")
    @Operation(summary = "Get room rates", description = "Get rates for a date range")
    public ResponseEntity<List<RoomTypeRate>> getRates(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<RoomTypeRate> rates = rateService.getRatesForDateRange(hotelId, roomTypeId, startDate, endDate);
        return ResponseEntity.ok(rates);
    }

    @DeleteMapping("/hotels/{hotelId}/room-types/{roomTypeId}/rates")
    @Operation(summary = "Delete rate", description = "Delete rate for a specific date")
    public ResponseEntity<Void> deleteRate(
            @PathVariable Long hotelId,
            @PathVariable Long roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        rateService.deleteRate(hotelId, roomTypeId, date);
        return ResponseEntity.noContent().build();
    }
}
