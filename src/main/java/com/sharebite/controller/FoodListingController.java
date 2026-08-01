package com.sharebite.controller;

import com.sharebite.dto.FoodListingRequest;
import com.sharebite.dto.FoodListingResponse;
import com.sharebite.security.UserPrincipal;
import com.sharebite.service.FoodListingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
@RequiredArgsConstructor
public class FoodListingController {

    private final FoodListingService foodListingService;

    @PostMapping
    public ResponseEntity<FoodListingResponse> create(@AuthenticationPrincipal UserPrincipal principal,
                                                        @Valid @RequestBody FoodListingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(foodListingService.createListing(principal.getUserId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FoodListingResponse> update(@AuthenticationPrincipal UserPrincipal principal,
                                                       @PathVariable("id") Long listingId,
                                                       @Valid @RequestBody FoodListingRequest request) {
        return ResponseEntity.ok(foodListingService.updateListing(principal.getUserId(), listingId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal UserPrincipal principal,
                                        @PathVariable("id") Long listingId) {
        foodListingService.deleteListing(principal.getUserId(), listingId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FoodListingResponse> getById(@PathVariable("id") Long listingId) {
        return ResponseEntity.ok(foodListingService.getListingById(listingId));
    }

    /**
     * Nearby, available listings sorted by distance.
     * Example: GET /api/listings/nearby?lat=12.97&lng=77.59&radiusKm=5&foodType=VEG
     */
    @GetMapping("/nearby")
    public ResponseEntity<List<FoodListingResponse>> getNearby(
            @RequestParam Double lat,
            @RequestParam Double lng,
            @RequestParam(required = false) Double radiusKm,
            @RequestParam(required = false) String foodType) {
        return ResponseEntity.ok(foodListingService.getNearbyListings(lat, lng, radiusKm, foodType, null));
    }

    @GetMapping("/mine")
    public ResponseEntity<List<FoodListingResponse>> getMine(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(foodListingService.getMyListings(principal.getUserId()));
    }
}
