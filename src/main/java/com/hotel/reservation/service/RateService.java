package com.hotel.reservation.service;

import com.hotel.reservation.entity.RoomTypeRate;
import com.hotel.reservation.exception.ResourceNotFoundException;
import com.hotel.reservation.repository.RoomTypeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RateService {

    private final RoomTypeRateRepository rateRepository;

    @Transactional
    public RoomTypeRate setRate(Long hotelId, Long roomTypeId, LocalDate date, BigDecimal rate, String currency) {
        log.info("Setting rate for hotel {}, room type {}, date {}: {} {}",
            hotelId, roomTypeId, date, rate, currency);

        RoomTypeRate roomTypeRate = rateRepository.findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, date)
            .orElse(RoomTypeRate.builder()
                .hotelId(hotelId)
                .roomTypeId(roomTypeId)
                .date(date)
                .currency(currency != null ? currency : "USD")
                .build());

        roomTypeRate.setRate(rate);
        RoomTypeRate savedRate = rateRepository.save(roomTypeRate);

        log.info("Rate set successfully");
        return savedRate;
    }

    @Transactional
    public void setRatesForDateRange(Long hotelId, Long roomTypeId, LocalDate startDate,
                                     LocalDate endDate, BigDecimal rate, String currency) {
        log.info("Setting rates for hotel {}, room type {}, dates {} to {}: {} {}",
            hotelId, roomTypeId, startDate, endDate, rate, currency);

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            setRate(hotelId, roomTypeId, currentDate, rate, currency);
            currentDate = currentDate.plusDays(1);
        }

        log.info("Rates set for {} days", endDate.toEpochDay() - startDate.toEpochDay() + 1);
    }

    @Transactional(readOnly = true)
    public RoomTypeRate getRate(Long hotelId, Long roomTypeId, LocalDate date) {
        log.info("Fetching rate for hotel {}, room type {}, date {}", hotelId, roomTypeId, date);

        return rateRepository.findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, date)
            .orElseThrow(() -> new ResourceNotFoundException(
                String.format("Rate not found for hotel %d, room type %d, date %s", hotelId, roomTypeId, date)));
    }

    @Transactional(readOnly = true)
    public List<RoomTypeRate> getRatesForDateRange(Long hotelId, Long roomTypeId,
                                                   LocalDate startDate, LocalDate endDate) {
        log.info("Fetching rates for hotel {}, room type {}, dates {} to {}",
            hotelId, roomTypeId, startDate, endDate);

        return rateRepository.findRatesForDateRange(hotelId, roomTypeId, startDate, endDate);
    }

    @Transactional
    public void deleteRate(Long hotelId, Long roomTypeId, LocalDate date) {
        log.info("Deleting rate for hotel {}, room type {}, date {}", hotelId, roomTypeId, date);

        RoomTypeRate rate = rateRepository.findByHotelIdAndRoomTypeIdAndDate(hotelId, roomTypeId, date)
            .orElseThrow(() -> new ResourceNotFoundException(
                String.format("Rate not found for hotel %d, room type %d, date %s", hotelId, roomTypeId, date)));

        rateRepository.delete(rate);
        log.info("Rate deleted successfully");
    }
}
