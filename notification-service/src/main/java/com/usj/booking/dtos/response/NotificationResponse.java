package com.usj.booking.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private Long id;
    private Long userId;
    private Long bookingId;
    private String type;
    private String message;
    private Boolean sent;
    private LocalDateTime createdAt;
}