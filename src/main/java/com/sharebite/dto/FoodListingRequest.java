package com.sharebite.dto;

import com.sharebite.enums.FoodType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FoodListingRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 150)
    private String title;

    private String description;

    @NotNull(message = "Food type is required")
    private FoodType foodType;

    private String allergens; // comma-separated e.g. "nuts,dairy"

    @NotNull
    @Min(value = 1, message = "Servings must be at least 1")
    private Integer servings;

    @NotBlank(message = "Pickup address is required")
    private String pickupAddress;

    @NotNull
    private Double latitude;

    @NotNull
    private Double longitude;

    private String pickupInstructions;

    @NotNull(message = "Expiry time is required")
    @Future(message = "Expiry time must be in the future")
    private LocalDateTime expiryTime;

    // URLs of already-uploaded images (upload endpoint returns these first)
    private List<String> imageUrls;
}
