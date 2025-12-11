package com.usj.booking.dtos.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmationRequest {
    private Long bookingId;
    private Long paymentId;
    private String status;
}
