package com.sharebite.service.impl;

import com.sharebite.dto.FoodListingRequest;
import com.sharebite.dto.FoodListingResponse;
import com.sharebite.entity.FoodImage;
import com.sharebite.entity.FoodListing;
import com.sharebite.entity.TrustScore;
import com.sharebite.entity.User;
import com.sharebite.enums.FoodType;
import com.sharebite.enums.ListingStatus;
import com.sharebite.exception.BadRequestException;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.FoodListingRepository;
import com.sharebite.repository.TrustScoreRepository;
import com.sharebite.repository.UserRepository;
import com.sharebite.service.FoodListingService;
import com.sharebite.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FoodListingServiceImpl implements FoodListingService {

    private final FoodListingRepository listingRepository;
    private final UserRepository userRepository;
    private final TrustScoreRepository trustScoreRepository;

    @Override
    @Transactional
    public FoodListingResponse createListing(Long donorId, FoodListingRequest request) {
        User donor = userRepository.findById(donorId)
                .orElseThrow(() -> new ResourceNotFoundException("Donor not found"));

        FoodListing listing = FoodListing.builder()
                .donor(donor)
                .title(request.getTitle())
                .description(request.getDescription())
                .foodType(request.getFoodType())
                .allergens(request.getAllergens())
                .servings(request.getServings())
                .pickupAddress(request.getPickupAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .pickupInstructions(request.getPickupInstructions())
                .expiryTime(request.getExpiryTime())
                .status(ListingStatus.AVAILABLE)
                .build();

        if (request.getImageUrls() != null) {
            List<FoodImage> images = request.getImageUrls().stream()
                    .map(url -> FoodImage.builder()
                            .listing(listing)
                            .imageUrl(url)
                            .build())
                    .collect(Collectors.toList());

            listing.setImages(images);
        }

        FoodListing savedListing = listingRepository.save(listing);
        return toResponse(savedListing, null);
    }

    @Override
    @Transactional
    public FoodListingResponse updateListing(Long donorId, Long listingId, FoodListingRequest request) {
        FoodListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (!listing.getDonor().getUserId().equals(donorId)) {
            throw new BadRequestException("You can only edit your own listings");
        }

        if (listing.getStatus() == ListingStatus.RESERVED ||
                listing.getStatus() == ListingStatus.PICKED_UP) {
            throw new BadRequestException("Cannot edit a listing that has already been reserved or picked up");
        }

        listing.setTitle(request.getTitle());
        listing.setDescription(request.getDescription());
        listing.setFoodType(request.getFoodType());
        listing.setAllergens(request.getAllergens());
        listing.setServings(request.getServings());
        listing.setPickupAddress(request.getPickupAddress());
        listing.setLatitude(request.getLatitude());
        listing.setLongitude(request.getLongitude());
        listing.setPickupInstructions(request.getPickupInstructions());
        listing.setExpiryTime(request.getExpiryTime());

        FoodListing savedListing = listingRepository.save(listing);
        return toResponse(savedListing, null);
    }

    @Override
    @Transactional
    public void deleteListing(Long donorId, Long listingId) {
        FoodListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));

        if (!listing.getDonor().getUserId().equals(donorId)) {
            throw new BadRequestException("You can only delete your own listings");
        }

        if (listing.getStatus() == ListingStatus.RESERVED) {
            throw new BadRequestException("Cannot delete a listing that is currently reserved. Cancel the reservation first.");
        }

        listing.setStatus(ListingStatus.CANCELLED);
        listingRepository.save(listing);
    }

    @Override
    public FoodListingResponse getListingById(Long listingId) {
        FoodListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        return toResponse(listing, null);
    }

    @Override
    public List<FoodListingResponse> getNearbyListings(Double lat, Double lng, Double radiusKm,
                                                       String foodType, Double maxDistanceOverride) {

        double radius = radiusKm != null ? radiusKm : 5.0;

        List<FoodListing> listings = listingRepository.findNearbyAvailable(lat, lng, radius);

        return listings.stream()
                .filter(l -> foodType == null ||
                        l.getFoodType() == FoodType.valueOf(foodType.toUpperCase()))
                .map(l -> toResponse(l,
                        GeoUtils.distanceKm(lat, lng, l.getLatitude(), l.getLongitude())))
                .sorted((a, b) -> Double.compare(a.getDistanceKm(), b.getDistanceKm()))
                .collect(Collectors.toList());
    }

    @Override
    public List<FoodListingResponse> getMyListings(Long donorId) {
        return listingRepository.findByDonor_UserIdOrderByCreatedAtDesc(donorId)
                .stream()
                .map(l -> toResponse(l, null))
                .collect(Collectors.toList());
    }

    private FoodListingResponse toResponse(FoodListing listing, Double distanceKm) {

        Double trustScore = trustScoreRepository.findByUser_UserId(listing.getDonor().getUserId())
                .map(TrustScore::getScore)
                .map(s -> s.doubleValue())
                .orElse(100.0);

        return FoodListingResponse.builder()
                .listingId(listing.getListingId())
                .donorId(listing.getDonor().getUserId())
                .donorName(listing.getDonor().getFullName())
                .donorTrustScore(trustScore)
                .title(listing.getTitle())
                .description(listing.getDescription())
                .foodType(listing.getFoodType())
                .allergens(listing.getAllergens())
                .servings(listing.getServings())
                .pickupAddress(listing.getPickupAddress())
                .latitude(listing.getLatitude())
                .longitude(listing.getLongitude())
                .pickupInstructions(listing.getPickupInstructions())
                .expiryTime(listing.getExpiryTime())
                .status(listing.getStatus())
                .imageUrls(listing.getImages().stream()
                        .map(FoodImage::getImageUrl)
                        .collect(Collectors.toList()))
                .distanceKm(distanceKm)
                .createdAt(listing.getCreatedAt())
                .build();
    }
}