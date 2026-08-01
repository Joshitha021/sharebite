package com.sharebite.dto;

import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DashboardResponse {
    private Long userId;
    private String fullName;
    private Double trustScore;
    private Integer mealsShared;      // as donor
    private Integer mealsReceived;    // as receiver
    private Integer activeListings;
    private Integer activeReservations;
    private Double estimatedCo2SavedKg;  // simple environmental impact estimate
    private Double estimatedWaterSavedLiters;
    private List<FoodListingResponse> myActiveListings;
    private List<ReservationResponse> myActiveReservations;
    private List<String> badges;
}
