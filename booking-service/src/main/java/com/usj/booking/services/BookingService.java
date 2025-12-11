package com.usj.booking.services;


import com.usj.booking.client.FlightClient;
import com.usj.booking.client.HotelClient;
import com.usj.booking.dtos.request.BookingConfirmationRequest;
import com.usj.booking.dtos.request.BookingRequest;
import com.usj.booking.dtos.request.NotificationRequest;
import com.usj.booking.dtos.request.PaymentRequest;
import com.usj.booking.dtos.response.AvailabilityResponse;
import com.usj.booking.dtos.response.BookingResponse;
import com.usj.booking.dtos.response.ValidationResponse;
import com.usj.booking.entities.BookingEntity;
import com.usj.booking.exceptions.BookingException;
import com.usj.booking.exceptions.ResourceNotFoundException;
import com.usj.booking.repositories.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    private final BookingRepository bookingRepository;
    private final FlightClient flightClient;
    private final HotelClient hotelClient;
    private final WebClient userWebClient;
    private final WebClient notificationWebClient;
    private final WebClient paymentWebClient;


    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Starting booking process for user: {}", request.getUserId());

        // Step 1: Validate user via WebClient
        ValidationResponse userValidation = validateUser(request.getUserId());
        if (!userValidation.getValid()) {
            throw new BookingException("User validation failed: " + userValidation.getMessage());
        }
        log.info("User validation successful");

        // Step 2: Check flight availability via Feign Client
        AvailabilityResponse flightAvailability = flightClient.checkAvailability(request.getFlightId());
        if (!flightAvailability.getAvailable()) {
            throw new BookingException("Flight not available: " + flightAvailability.getMessage());
        }
        log.info("Flight available: {}", request.getFlightId());

        // Step 3: Check hotel availability via Feign Client
        AvailabilityResponse hotelAvailability = hotelClient.checkAvailability(request.getHotelId());
        if (!hotelAvailability.getAvailable()) {
            throw new BookingException("Hotel not available: " + hotelAvailability.getMessage());
        }
        log.info("Hotel available: {}", request.getHotelId());

        // Step 4: Calculate total cost
        Double totalCost = flightAvailability.getPrice() + hotelAvailability.getPricePerNight();
        log.info("Total cost calculated: {}", totalCost);

        // Step 5: Store booking as PENDING
        BookingEntity booking = new BookingEntity();
        booking.setUserId(request.getUserId());
        booking.setFlightId(request.getFlightId());
        booking.setHotelId(request.getHotelId());
        booking.setPaymentId(request.getPaymentId());
        booking.setTravelDate(request.getTravelDate());
        booking.setTotalCost(totalCost);
        booking.setStatus("PENDING");

        BookingEntity savedBooking = bookingRepository.save(booking);
        log.info("Booking created with ID: {}", savedBooking.getId());

        // Step 6: Reserve flight and hotel
        try {
            flightClient.reserveSeat(request.getFlightId());
            hotelClient.reserveRoom(request.getHotelId());
            log.info("Flight and hotel reserved successfully");
        } catch (Exception e) {
            log.error("Failed to reserve resources", e);
            throw new BookingException("Failed to reserve resources: " + e.getMessage());
        }

        // Step 7: Initiate payment via WebClient
        PaymentRequest paymentRequest = new PaymentRequest(
                savedBooking.getId(),
                totalCost,
                "CREDIT_CARD"
        );

        try {
            paymentWebClient.post()
                    .uri("/api/payments/process")
                    .bodyValue(paymentRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Payment initiated for booking: {}", savedBooking.getId());
        } catch (Exception e) {
            log.error("Payment initiation failed", e);
            throw new BookingException("Payment initiation failed: " + e.getMessage());
        }

        // Step 8: Send notification via WebClient
        sendNotification(request.getUserId(), savedBooking.getId(),
                "BOOKING_CREATED",
                "Your booking has been created successfully. Booking ID: " + savedBooking.getId());

        return mapToResponse(savedBooking);
    }

    private ValidationResponse validateUser(Long userId) {
        try {
            return userWebClient.get()
                    .uri("/api/users/validate/{id}", userId)
                    .retrieve()
                    .bodyToMono(ValidationResponse.class)
                    .block();
        } catch (Exception e) {
            log.error("User validation failed for user: {}", userId, e);
            throw new BookingException("User validation failed: " + e.getMessage());
        }
    }

    private void sendNotification(Long userId, Long bookingId, String type, String message) {
        try {
            NotificationRequest notificationRequest = new NotificationRequest(
                    userId, bookingId, type, message
            );

            notificationWebClient.post()
                    .uri("/api/notifications/send")
                    .bodyValue(notificationRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Notification sent to user: {}", userId);
        } catch (Exception e) {
            log.error("Failed to send notification", e);
            // Don't fail the booking if notification fails
        }
    }

    @Transactional
    public BookingResponse confirmBooking(Long bookingId, BookingConfirmationRequest request) {
        BookingEntity booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        booking.setStatus(request.getStatus());
        booking.setPaymentId(request.getPaymentId());

        BookingEntity updatedBooking = bookingRepository.save(booking);
        log.info("Booking {} confirmed with status: {}", bookingId, request.getStatus());

        // Send confirmation notification
        sendNotification(booking.getUserId(), bookingId,
                "BOOKING_CONFIRMED",
                "Your booking has been confirmed! Booking ID: " + bookingId);

        return mapToResponse(updatedBooking);
    }

    public BookingResponse getBookingById(Long id) {
        BookingEntity booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
        return mapToResponse(booking);
    }

    public List<BookingResponse> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BookingResponse mapToResponse(BookingEntity booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getUserId(),
                booking.getFlightId(),
                booking.getHotelId(),
                booking.getPaymentId(),
                booking.getTravelDate(),
                booking.getTotalCost(),
                booking.getStatus(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}
