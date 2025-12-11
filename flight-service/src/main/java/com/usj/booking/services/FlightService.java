package com.usj.booking.services;


import com.usj.booking.dtos.request.FlightRequest;
import com.usj.booking.dtos.response.AvailabilityResponse;
import com.usj.booking.dtos.response.FlightResponse;
import com.usj.booking.entities.FlightEntity;
import com.usj.booking.exceptions.ResourceNotFoundException;
import com.usj.booking.repositories.FlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FlightService {
    private final FlightRepository flightRepository;

    public FlightResponse createFlight(FlightRequest request) {
        FlightEntity flight = new FlightEntity();
        flight.setFlightNumber(request.getFlightNumber());
        flight.setAirline(request.getAirline());
        flight.setOrigin(request.getOrigin());
        flight.setDestination(request.getDestination());
        flight.setDepartureTime(request.getDepartureTime());
        flight.setArrivalTime(request.getArrivalTime());
        flight.setPrice(request.getPrice());
        flight.setAvailableSeats(request.getAvailableSeats());

        FlightEntity savedFlight = flightRepository.save(flight);
        return mapToResponse(savedFlight);
    }

    public FlightResponse getFlightById(Long id) {
        FlightEntity flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));
        return mapToResponse(flight);
    }

    public AvailabilityResponse checkAvailability(Long id) {
        FlightEntity flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));

        if (!flight.getActive()) {
            return new AvailabilityResponse(false, "Flight is inactive", id, 0, 0.0);
        }

        if (flight.getAvailableSeats() <= 0) {
            return new AvailabilityResponse(false, "No seats available", id, 0, flight.getPrice());
        }

        return new AvailabilityResponse(true, "Flight available", id, flight.getAvailableSeats(), flight.getPrice());
    }

    @Transactional
    public void reserveSeat(Long id) {
        FlightEntity flight = flightRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Flight not found with id: " + id));

        if (flight.getAvailableSeats() <= 0) {
            throw new IllegalStateException("No seats available");
        }

        flight.setAvailableSeats(flight.getAvailableSeats() - 1);
        flightRepository.save(flight);
    }

    public List<FlightResponse> getAllFlights() {
        return flightRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private FlightResponse mapToResponse(FlightEntity flight) {
        return new FlightResponse(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getAirline(),
                flight.getOrigin(),
                flight.getDestination(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getPrice(),
                flight.getAvailableSeats(),
                flight.getActive()
        );
    }
}
