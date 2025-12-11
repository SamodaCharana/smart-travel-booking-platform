package com.usj.booking.dtos.response;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HotelResponse {
    private Long id;
    private String name;
    private String location;
    private String address;
    private Integer starRating;
    private Double pricePerNight;
    private Integer availableRooms;
    private Boolean active;
}
