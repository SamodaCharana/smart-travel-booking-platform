package com.usj.booking.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {
    private Boolean available;
    private String message;
    private Long id;
    private Integer availableCount;
    private Double price;
    private Double pricePerNight;
}