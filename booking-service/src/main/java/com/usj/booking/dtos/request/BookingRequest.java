package com.usj.booking.dtos.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Flight ID is required")
    private Long flightId;

    @NotNull(message = "Hotel ID is required")
    private Long hotelId;

    @NotNull(message = "Payment ID is required")
    private Long paymentId;

    @NotNull(message = "Travel date is required")
    private LocalDate travelDate;
}
