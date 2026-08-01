package com.sharebite.repository;

import com.sharebite.entity.FoodImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FoodImageRepository extends JpaRepository<FoodImage, Long> {
    List<FoodImage> findByListing_ListingId(Long listingId);
}
