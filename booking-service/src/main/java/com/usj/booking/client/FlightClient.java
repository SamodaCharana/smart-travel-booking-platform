package com.usj.booking.client;

import com.usj.booking.dtos.response.AvailabilityResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "flight-service", url = "${services.flight.url}")
public interface FlightClient {
    @GetMapping("/api/flights/{id}/availability")
    AvailabilityResponse checkAvailability(@PathVariable Long id);

    @PostMapping("/api/flights/{id}/reserve")
    String reserveSeat(@PathVariable Long id);
}
