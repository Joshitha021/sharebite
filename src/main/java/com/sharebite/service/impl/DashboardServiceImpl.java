package com.sharebite.service.impl;

import com.sharebite.dto.DashboardResponse;
import com.sharebite.dto.FoodListingResponse;
import com.sharebite.dto.ReservationResponse;
import com.sharebite.entity.Badge;
import com.sharebite.entity.TrustScore;
import com.sharebite.entity.User;
import com.sharebite.entity.UserBadge;
import com.sharebite.enums.ListingStatus;
import com.sharebite.enums.ReservationStatus;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.*;
import com.sharebite.service.DashboardService;
import com.sharebite.service.FoodListingService;
import com.sharebite.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    // Rough, commonly-cited per-meal environmental impact estimates (for demo purposes)
    private static final double CO2_KG_PER_MEAL = 2.5;
    private static final double WATER_LITERS_PER_MEAL = 1000.0;

    private final UserRepository userRepository;
    private final TrustScoreRepository trustScoreRepository;
    private final FoodListingService foodListingService;
    private final ReservationService reservationService;

    @Override
    public DashboardResponse getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        TrustScore trustScore = trustScoreRepository.findByUser_UserId(userId)
                .orElse(TrustScore.builder().build());

        List<FoodListingResponse> myListings = foodListingService.getMyListings(userId);
        List<FoodListingResponse> activeListings = myListings.stream()
                .filter(l -> l.getStatus() == ListingStatus.AVAILABLE || l.getStatus() == ListingStatus.RESERVED)
                .collect(Collectors.toList());

        List<ReservationResponse> myReservations = reservationService.getMyReservations(userId);
        List<ReservationResponse> activeReservations = myReservations.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED || r.getStatus() == ReservationStatus.PENDING)
                .collect(Collectors.toList());

        int mealsShared = trustScore.getTotalDonations() != null ? trustScore.getTotalDonations() : 0;
        int mealsReceived = trustScore.getTotalReceipts() != null ? trustScore.getTotalReceipts() : 0;

        return DashboardResponse.builder()
                .userId(user.getUserId())
                .fullName(user.getFullName())
                .trustScore(trustScore.getScore() != null ? trustScore.getScore().doubleValue() : 100.0)
                .mealsShared(mealsShared)
                .mealsReceived(mealsReceived)
                .activeListings(activeListings.size())
                .activeReservations(activeReservations.size())
                .estimatedCo2SavedKg(mealsShared * CO2_KG_PER_MEAL)
                .estimatedWaterSavedLiters(mealsShared * WATER_LITERS_PER_MEAL)
                .myActiveListings(activeListings)
                .myActiveReservations(activeReservations)
                .badges(List.of()) // populated once badge-award logic/cron is wired up
                .build();
    }
}
