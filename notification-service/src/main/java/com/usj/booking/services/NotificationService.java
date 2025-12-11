package com.usj.booking.services;


import com.usj.booking.dtos.request.NotificationRequest;
import com.usj.booking.dtos.response.NotificationResponse;
import com.usj.booking.entities.NotificationEntity;
import com.usj.booking.repositories.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;

    public NotificationResponse sendNotification(NotificationRequest request) {
        NotificationEntity notification = new NotificationEntity();
        notification.setUserId(request.getUserId());
        notification.setBookingId(request.getBookingId());
        notification.setType(request.getType());
        notification.setMessage(request.getMessage());
        notification.setSent(true);

        NotificationEntity savedNotification = notificationRepository.save(notification);

        // Simulate sending email/SMS
        log.info("Sending {} notification to user {}: {}",
                request.getType(), request.getUserId(), request.getMessage());

        return mapToResponse(savedNotification);
    }

    public List<NotificationResponse> getUserNotifications(Long userId) {
        return notificationRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private NotificationResponse mapToResponse(NotificationEntity notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getBookingId(),
                notification.getType(),
                notification.getMessage(),
                notification.getSent(),
                notification.getCreatedAt()
        );
    }
}
