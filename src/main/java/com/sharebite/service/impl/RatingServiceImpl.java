package com.sharebite.service.impl;

import com.sharebite.dto.RatingRequest;
import com.sharebite.entity.Rating;
import com.sharebite.entity.Reservation;
import com.sharebite.entity.User;
import com.sharebite.enums.NotificationType;
import com.sharebite.enums.ReservationStatus;
import com.sharebite.exception.BadRequestException;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.RatingRepository;
import com.sharebite.repository.ReservationRepository;
import com.sharebite.repository.UserRepository;
import com.sharebite.service.NotificationService;
import com.sharebite.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public void submitRating(Long raterId, RatingRequest request) {

        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found"));

        if (reservation.getStatus() != ReservationStatus.PICKED_UP) {
            throw new BadRequestException(
                    "You can only rate after the pickup is completed"
            );
        }

        Long donorId = reservation.getListing().getDonor().getUserId();
        Long receiverId = reservation.getReceiver().getUserId();

        if (!raterId.equals(donorId) && !raterId.equals(receiverId)) {
            throw new BadRequestException(
                    "You are not part of this reservation"
            );
        }

        if (ratingRepository.existsByReservation_ReservationIdAndRater_UserId(
                request.getReservationId(),
                raterId)) {

            throw new BadRequestException(
                    "You have already rated this pickup"
            );
        }

        Long rateeId = raterId.equals(donorId)
                ? receiverId
                : donorId;

        User rater = userRepository.findById(raterId)
                .orElseThrow(() -> new ResourceNotFoundException("Rater not found"));

        User ratee = userRepository.findById(rateeId)
                .orElseThrow(() -> new ResourceNotFoundException("Ratee not found"));

        Rating rating = Rating.builder()
                .reservation(reservation)
                .rater(rater)
                .ratee(ratee)
                .stars(request.getStars())
                .comment(request.getComment())
                .build();

        ratingRepository.save(rating);

        notificationService.send(
                rateeId,
                NotificationType.RATING,
                "You received a new rating",
                rater.getFullName() + " rated you "
                        + request.getStars() + " star(s)",
                reservation.getReservationId()
        );
    }

    @Override
    public Double getAverageRating(Long userId) {

        List<Rating> ratings = ratingRepository.findByRatee_UserId(userId);

        if (ratings.isEmpty()) {
            return null;
        }

        double avg = ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);

        return Math.round(avg * 10.0) / 10.0;
    }

    @Override
    public List<Long> getRatedReservationIds(Long raterId) {

        return ratingRepository.findByRater_UserId(raterId)
                .stream()
                .map(rating -> rating.getReservation().getReservationId())
                .collect(Collectors.toList());
    }
}