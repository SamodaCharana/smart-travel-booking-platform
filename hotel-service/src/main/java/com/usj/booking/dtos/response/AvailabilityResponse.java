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
    private Long hotelId;
    private Integer availableRooms;
    private Double pricePerNight;
}
