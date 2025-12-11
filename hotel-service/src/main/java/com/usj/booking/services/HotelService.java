package com.usj.booking.services;


import com.usj.booking.dtos.request.HotelRequest;
import com.usj.booking.dtos.response.AvailabilityResponse;
import com.usj.booking.dtos.response.HotelResponse;
import com.usj.booking.entities.HotelEntity;
import com.usj.booking.exceptions.ResourceNotFoundException;
import com.usj.booking.repositories.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {
    private final HotelRepository hotelRepository;

    public HotelResponse createHotel(HotelRequest request) {
        HotelEntity hotel = new HotelEntity();
        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setAddress(request.getAddress());
        hotel.setStarRating(request.getStarRating());
        hotel.setPricePerNight(request.getPricePerNight());
        hotel.setAvailableRooms(request.getAvailableRooms());

        HotelEntity savedHotel = hotelRepository.save(hotel);
        return mapToResponse(savedHotel);
    }

    public HotelResponse getHotelById(Long id) {
        HotelEntity hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
        return mapToResponse(hotel);
    }

    public AvailabilityResponse checkAvailability(Long id) {
        HotelEntity hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));

        if (!hotel.getActive()) {
            return new AvailabilityResponse(false, "Hotel is inactive", id, 0, 0.0);
        }

        if (hotel.getAvailableRooms() <= 0) {
            return new AvailabilityResponse(false, "No rooms available", id, 0, hotel.getPricePerNight());
        }

        return new AvailabilityResponse(true, "Hotel available", id, hotel.getAvailableRooms(), hotel.getPricePerNight());
    }

    @Transactional
    public void reserveRoom(Long id) {
        HotelEntity hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));

        if (hotel.getAvailableRooms() <= 0) {
            throw new IllegalStateException("No rooms available");
        }

        hotel.setAvailableRooms(hotel.getAvailableRooms() - 1);
        hotelRepository.save(hotel);
    }

    public List<HotelResponse> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private HotelResponse mapToResponse(HotelEntity hotel) {
        return new HotelResponse(
                hotel.getId(),
                hotel.getName(),
                hotel.getLocation(),
                hotel.getAddress(),
                hotel.getStarRating(),
                hotel.getPricePerNight(),
                hotel.getAvailableRooms(),
                hotel.getActive()
        );
    }
}
