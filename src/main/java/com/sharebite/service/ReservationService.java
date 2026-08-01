package com.sharebite.service;

import com.sharebite.dto.ReservationResponse;

import java.util.List;

public interface ReservationService {
    ReservationResponse reserveListing(Long receiverId, Long listingId);
    ReservationResponse confirmPickup(Long donorId, Long reservationId, String enteredCode);
    ReservationResponse cancelReservation(Long userId, Long reservationId);
    List<ReservationResponse> getMyReservations(Long receiverId);
    List<ReservationResponse> getReservationsForMyListings(Long donorId);
    ReservationResponse getReservationById(Long userId, Long reservationId);
}
