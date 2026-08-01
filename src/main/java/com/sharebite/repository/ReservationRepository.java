package com.sharebite.repository;

import com.sharebite.entity.Reservation;
import com.sharebite.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByReceiver_UserIdOrderByReservedAtDesc(Long receiverId);

    List<Reservation> findByListing_ListingIdAndStatusIn(Long listingId, List<ReservationStatus> statuses);

    Optional<Reservation> findByListing_ListingIdAndStatus(Long listingId, ReservationStatus status);

    List<Reservation> findByListing_Donor_UserIdOrderByReservedAtDesc(Long donorId);
}
