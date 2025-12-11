package com.usj.booking.client;

import com.usj.booking.dtos.response.AvailabilityResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "hotel-service", url = "${services.hotel.url}")
public interface HotelClient {
    @GetMapping("/api/hotels/{id}/availability")
    AvailabilityResponse checkAvailability(@PathVariable Long id);

    @PostMapping("/api/hotels/{id}/reserve")
    String reserveRoom(@PathVariable Long id);
}
