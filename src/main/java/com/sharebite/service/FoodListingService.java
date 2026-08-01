package com.sharebite.service;

import com.sharebite.dto.FoodListingRequest;
import com.sharebite.dto.FoodListingResponse;

import java.util.List;

public interface FoodListingService {
    FoodListingResponse createListing(Long donorId, FoodListingRequest request);
    FoodListingResponse updateListing(Long donorId, Long listingId, FoodListingRequest request);
    void deleteListing(Long donorId, Long listingId);
    FoodListingResponse getListingById(Long listingId);
    List<FoodListingResponse> getNearbyListings(Double lat, Double lng, Double radiusKm,
                                                 String foodType, Double maxDistanceOverride);
    List<FoodListingResponse> getMyListings(Long donorId);
}
