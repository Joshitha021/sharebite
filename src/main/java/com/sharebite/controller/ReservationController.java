package com.sharebite.controller;

import com.sharebite.dto.ReservationResponse;
import com.sharebite.security.UserPrincipal;
import com.sharebite.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/listings/{listingId}")
    public ResponseEntity<ReservationResponse> reserve(@AuthenticationPrincipal UserPrincipal principal,
                                                         @PathVariable Long listingId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserveListing(principal.getUserId(), listingId));
    }

    /** Donor enters the pickup code the receiver shows them (or scans their QR) to confirm handover. */
    @PostMapping("/{reservationId}/confirm-pickup")
    public ResponseEntity<ReservationResponse> confirmPickup(@AuthenticationPrincipal UserPrincipal principal,
                                                              @PathVariable Long reservationId,
                                                              @RequestBody Map<String, String> body) {
        String code = body.get("pickupCode");
        return ResponseEntity.ok(reservationService.confirmPickup(principal.getUserId(), reservationId, code));
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<ReservationResponse> cancel(@AuthenticationPrincipal UserPrincipal principal,
                                                        @PathVariable Long reservationId) {
        return ResponseEntity.ok(reservationService.cancelReservation(principal.getUserId(), reservationId));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<ReservationResponse>> myReservations(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reservationService.getMyReservations(principal.getUserId()));
    }

    @GetMapping("/for-my-listings")
    public ResponseEntity<List<ReservationResponse>> reservationsForMyListings(
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reservationService.getReservationsForMyListings(principal.getUserId()));
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> getById(@AuthenticationPrincipal UserPrincipal principal,
                                                        @PathVariable Long reservationId) {
        return ResponseEntity.ok(reservationService.getReservationById(principal.getUserId(), reservationId));
    }
}
