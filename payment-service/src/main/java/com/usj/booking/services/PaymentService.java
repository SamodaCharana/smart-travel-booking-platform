package com.usj.booking.services;

import com.usj.booking.dtos.request.BookingConfirmationRequest;
import com.usj.booking.dtos.request.PaymentRequest;
import com.usj.booking.dtos.response.PaymentResponse;
import com.usj.booking.entities.PaymentEntity;
import com.usj.booking.exceptions.ResourceNotFoundException;
import com.usj.booking.repositories.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final WebClient bookingWebClient;

    public PaymentResponse processPayment(PaymentRequest request) {
        PaymentEntity payment = new PaymentEntity();
        payment.setBookingId(request.getBookingId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus("PROCESSING");
        payment.setTransactionId(UUID.randomUUID().toString());

        PaymentEntity savedPayment = paymentRepository.save(payment);

        // Simulate payment processing
        try {
            Thread.sleep(1000);
            savedPayment.setStatus("COMPLETED");
            paymentRepository.save(savedPayment);

            // Notify Booking Service via WebClient
            confirmBooking(savedPayment.getBookingId(), savedPayment.getId());

        } catch (Exception e) {
            savedPayment.setStatus("FAILED");
            paymentRepository.save(savedPayment);
            log.error("Payment processing failed", e);
        }

        return mapToResponse(savedPayment);
    }

    private void confirmBooking(Long bookingId, Long paymentId) {
        try {
            BookingConfirmationRequest confirmRequest = new BookingConfirmationRequest(
                    bookingId, paymentId, "CONFIRMED"
            );

            bookingWebClient.put()
                    .uri("/api/bookings/{id}/confirm", bookingId)
                    .bodyValue(confirmRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Booking {} confirmed successfully", bookingId);
        } catch (Exception e) {
            log.error("Failed to confirm booking {}", bookingId, e);
        }
    }

    public PaymentResponse getPaymentById(Long id) {
        PaymentEntity payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(PaymentEntity payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getCreatedAt()
        );
    }
}