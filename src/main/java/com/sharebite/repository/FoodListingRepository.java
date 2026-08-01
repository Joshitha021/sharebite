package com.sharebite.repository;

import com.sharebite.entity.FoodListing;
import com.sharebite.enums.ListingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface FoodListingRepository extends JpaRepository<FoodListing, Long> {

    List<FoodListing> findByStatus(ListingStatus status);

    List<FoodListing> findByDonor_UserIdOrderByCreatedAtDesc(Long donorId);

    // Haversine formula computed in-query; returns listings within radiusKm, sorted nearest-first.
    // 6371 = earth radius in km
    @Query(value =
        "SELECT *, ( 6371 * acos( cos( radians(:lat) ) * cos( radians(latitude) ) " +
        "* cos( radians(longitude) - radians(:lng) ) + sin( radians(:lat) ) " +
        "* sin( radians(latitude) ) ) ) AS distance " +
        "FROM food_listings " +
        "WHERE status = 'AVAILABLE' AND expiry_time > NOW() " +
        "HAVING distance < :radiusKm " +
        "ORDER BY distance ASC",
        nativeQuery = true)
    List<FoodListing> findNearbyAvailable(@Param("lat") Double lat,
                                           @Param("lng") Double lng,
                                           @Param("radiusKm") Double radiusKm);

    List<FoodListing> findByStatusAndExpiryTimeBefore(ListingStatus status, LocalDateTime time);
}
