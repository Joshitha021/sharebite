package com.sharebite.service.impl;

import com.sharebite.dto.ReservationResponse;
import com.sharebite.entity.*;
import com.sharebite.enums.ListingStatus;
import com.sharebite.enums.NotificationType;
import com.sharebite.enums.ReservationStatus;
import com.sharebite.exception.BadRequestException;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.*;
import com.sharebite.service.NotificationService;
import com.sharebite.service.ReservationService;
import com.sharebite.util.QrCodeUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final FoodListingRepository listingRepository;
    private final UserRepository userRepository;
    private final TrustScoreRepository trustScoreRepository;
    private final NotificationService notificationService;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public ReservationResponse reserveListing(Long receiverId, Long listingId) {
        FoodListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (listing.getDonor().getUserId().equals(receiverId)) {
            throw new BadRequestException("You cannot reserve your own listing");
        }
        if (listing.getStatus() != ListingStatus.AVAILABLE) {
            throw new BadRequestException("This listing is no longer available");
        }
        if (listing.getExpiryTime().isBefore(LocalDateTime.now())) {
            listing.setStatus(ListingStatus.EXPIRED);
            listingRepository.save(listing);
            throw new BadRequestException("This listing has already expired");
        }

        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Prevent double-booking: DB unique constraint on listing_id backs this up too
        String pickupCode = generatePickupCode();
        String qrPayload = "SHAREBITE-RESERVATION:" + listingId + ":" + receiverId + ":" + pickupCode;

        Reservation reservation = Reservation.builder()
                .listing(listing)
                .receiver(receiver)
                .status(ReservationStatus.CONFIRMED)
                .pickupCode(pickupCode)
                .qrCodeData(qrPayload)
                .build();

        reservation = reservationRepository.save(reservation);

        listing.setStatus(ListingStatus.RESERVED);
        listingRepository.save(listing);

        notificationService.send(listing.getDonor().getUserId(), NotificationType.RESERVATION,
                "Your food listing was reserved",
                receiver.getFullName() + " reserved \"" + listing.getTitle() + "\". Share your pickup code with them.",
                listing.getListingId());

        return toResponse(reservation, true);
    }

    @Override
    @Transactional
    public ReservationResponse confirmPickup(Long donorId, Long reservationId, String enteredCode) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        FoodListing listing = reservation.getListing();
        if (!listing.getDonor().getUserId().equals(donorId)) {
            throw new BadRequestException("Only the donor can confirm pickup for this listing");
        }
        if (reservation.getStatus() != ReservationStatus.CONFIRMED) {
            throw new BadRequestException("This reservation is not awaiting pickup");
        }
        if (!reservation.getPickupCode().equals(enteredCode)) {
            throw new BadRequestException("Incorrect pickup code");
        }

        reservation.setStatus(ReservationStatus.PICKED_UP);
        reservation.setPickedUpAt(LocalDateTime.now());
        reservationRepository.save(reservation);

        listing.setStatus(ListingStatus.PICKED_UP);
        listingRepository.save(listing);

        // Update trust scores / donation counters for both sides
        incrementDonationCount(listing.getDonor().getUserId());
        incrementReceiptCount(reservation.getReceiver().getUserId());

        notificationService.send(reservation.getReceiver().getUserId(), NotificationType.PICKUP,
                "Pickup confirmed!",
                "Your pickup for \"" + listing.getTitle() + "\" is confirmed. Please rate your experience.",
                listing.getListingId());

        return toResponse(reservation, false);
    }

    @Override
    @Transactional
    public ReservationResponse cancelReservation(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        FoodListing listing = reservation.getListing();
        boolean isDonor = listing.getDonor().getUserId().equals(userId);
        boolean isReceiver = reservation.getReceiver().getUserId().equals(userId);
        if (!isDonor && !isReceiver) {
            throw new BadRequestException("You are not part of this reservation");
        }
        if (reservation.getStatus() == ReservationStatus.PICKED_UP) {
            throw new BadRequestException("Cannot cancel a reservation that has already been picked up");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        // Reopen the listing for others, unless it already expired
        if (listing.getExpiryTime().isAfter(LocalDateTime.now())) {
            listing.setStatus(ListingStatus.AVAILABLE);
        } else {
            listing.setStatus(ListingStatus.EXPIRED);
        }
        listingRepository.save(listing);

        // Penalize no-shows lightly if the receiver cancels very late / donor reports it separately via /report
        if (isReceiver) {
            notificationService.send(listing.getDonor().getUserId(), NotificationType.RESERVATION,
                    "Reservation cancelled",
                    "The reservation for \"" + listing.getTitle() + "\" was cancelled. It's available again.",
                    listing.getListingId());
        } else {
            notificationService.send(reservation.getReceiver().getUserId(), NotificationType.RESERVATION,
                    "Reservation cancelled by donor",
                    "The donor cancelled your reservation for \"" + listing.getTitle() + "\".",
                    listing.getListingId());
        }

        return toResponse(reservation, false);
    }

    @Override
    public List<ReservationResponse> getMyReservations(Long receiverId) {
        return reservationRepository.findByReceiver_UserIdOrderByReservedAtDesc(receiverId).stream()
                .map(r -> toResponse(r, r.getStatus() == ReservationStatus.CONFIRMED))
                .collect(Collectors.toList());
    }

    @Override
    public List<ReservationResponse> getReservationsForMyListings(Long donorId) {
        return reservationRepository.findByListing_Donor_UserIdOrderByReservedAtDesc(donorId).stream()
                .map(r -> toResponse(r, false)) // donor sees the code the receiver has, not a QR to scan themselves
                .collect(Collectors.toList());
    }

    @Override
    public ReservationResponse getReservationById(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));
        boolean isDonor = reservation.getListing().getDonor().getUserId().equals(userId);
        boolean isReceiver = reservation.getReceiver().getUserId().equals(userId);
        if (!isDonor && !isReceiver) {
            throw new BadRequestException("You are not part of this reservation");
        }
        return toResponse(reservation, isReceiver);
    }

    private String generatePickupCode() {
        int code = 100000 + RANDOM.nextInt(900000); // 6-digit code
        return String.valueOf(code);
    }

    private void incrementDonationCount(Long donorId) {
        TrustScore ts = trustScoreRepository.findByUser_UserId(donorId)
                .orElseGet(() -> TrustScore.builder()
                        .user(userRepository.getReferenceById(donorId)).build());
        ts.setTotalDonations(ts.getTotalDonations() + 1);
        ts.setScore(ts.getScore().add(BigDecimal.valueOf(1.0)).min(BigDecimal.valueOf(100)));
        trustScoreRepository.save(ts);
    }

    private void incrementReceiptCount(Long receiverId) {
        TrustScore ts = trustScoreRepository.findByUser_UserId(receiverId)
                .orElseGet(() -> TrustScore.builder()
                        .user(userRepository.getReferenceById(receiverId)).build());
        ts.setTotalReceipts(ts.getTotalReceipts() + 1);
        trustScoreRepository.save(ts);
    }

    /** includeQr: whether to render the QR image (only useful for the receiver showing it at pickup) */
    private ReservationResponse toResponse(Reservation r, boolean includeQr) {
        return ReservationResponse.builder()
                .reservationId(r.getReservationId())
                .listingId(r.getListing().getListingId())
                .listingTitle(r.getListing().getTitle())
                .receiverId(r.getReceiver().getUserId())
                .receiverName(r.getReceiver().getFullName())
                .donorId(r.getListing().getDonor().getUserId())
                .donorName(r.getListing().getDonor().getFullName())
                .status(r.getStatus())
                .pickupCode(r.getPickupCode())
                .qrCodeBase64(includeQr && r.getQrCodeData() != null
                        ? QrCodeUtil.generateBase64Qr(r.getQrCodeData(), 250)
                        : null)
                .reservedAt(r.getReservedAt())
                .pickedUpAt(r.getPickedUpAt())
                .build();
    }
}
