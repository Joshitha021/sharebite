package com.sharebite.config;

import com.sharebite.entity.FoodListing;
import com.sharebite.entity.Reservation;
import com.sharebite.enums.ListingStatus;
import com.sharebite.enums.NotificationType;
import com.sharebite.enums.ReservationStatus;
import com.sharebite.repository.FoodListingRepository;
import com.sharebite.repository.ReservationRepository;
import com.sharebite.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Background job that keeps listing/reservation state consistent with real time:
 * - Marks AVAILABLE listings past their expiry_time as EXPIRED
 * - Marks their still-PENDING/CONFIRMED reservations as EXPIRED too
 * - Sends an expiry-reminder notification 30 min before expiry (best-effort, runs every 5 min)
 */
@Component
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class ListingExpiryScheduler {

    private final FoodListingRepository listingRepository;
    private final ReservationRepository reservationRepository;
    private final NotificationService notificationService;

    // Runs every 60 seconds
    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void expireOverdueListings() {
        List<FoodListing> overdue = listingRepository.findByStatusAndExpiryTimeBefore(
                ListingStatus.AVAILABLE, LocalDateTime.now());

        for (FoodListing listing : overdue) {
            listing.setStatus(ListingStatus.EXPIRED);
            listingRepository.save(listing);
            log.info("Listing {} auto-expired", listing.getListingId());
        }

        // Also expire RESERVED listings whose reservation never got picked up in time
        List<FoodListing> reservedOverdue = listingRepository.findByStatusAndExpiryTimeBefore(
                ListingStatus.RESERVED, LocalDateTime.now());

        for (FoodListing listing : reservedOverdue) {
            listing.setStatus(ListingStatus.EXPIRED);
            listingRepository.save(listing);

            reservationRepository.findByListing_ListingIdAndStatus(listing.getListingId(), ReservationStatus.CONFIRMED)
                    .ifPresent(reservation -> {
                        reservation.setStatus(ReservationStatus.EXPIRED);
                        reservationRepository.save(reservation);
                        notificationService.send(reservation.getReceiver().getUserId(), NotificationType.EXPIRY_REMINDER,
                                "Reservation expired",
                                "Your reservation for \"" + listing.getTitle() + "\" expired before pickup.",
                                listing.getListingId());
                    });
        }
    }

    // Runs every 5 minutes - "expiring soon" reminder to the donor and any active reserver
    @Scheduled(fixedRate = 5 * 60_000)
    public void sendExpiryReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime soonWindowEnd = now.plusMinutes(30);

        List<FoodListing> expiringSoon = listingRepository.findByStatus(ListingStatus.AVAILABLE);
        for (FoodListing listing : expiringSoon) {
            if (listing.getExpiryTime().isAfter(now) && listing.getExpiryTime().isBefore(soonWindowEnd)) {
                notificationService.send(listing.getDonor().getUserId(), NotificationType.EXPIRY_REMINDER,
                        "Your listing expires soon",
                        "\"" + listing.getTitle() + "\" expires in under 30 minutes with no reservation yet.",
                        listing.getListingId());
            }
        }
    }
}
