package com.sharebite.repository;

import com.sharebite.entity.Rating;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    List<Rating> findByRatee_UserId(Long userId);

    List<Rating> findByRater_UserId(Long userId);

    boolean existsByReservation_ReservationIdAndRater_UserId(
            Long reservationId,
            Long raterId
    );
}