package com.sharebite.dto;

import com.sharebite.enums.FoodType;
import com.sharebite.enums.ListingStatus;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FoodListingResponse {
    private Long listingId;
    private Long donorId;
    private String donorName;
    private Double donorTrustScore;
    private String title;
    private String description;
    private FoodType foodType;
    private String allergens;
    private Integer servings;
    private String pickupAddress;
    private Double latitude;
    private Double longitude;
    private String pickupInstructions;
    private LocalDateTime expiryTime;
    private ListingStatus status;
    private List<String> imageUrls;
    private Double distanceKm; // populated only for "nearby" queries
    private LocalDateTime createdAt;
}
