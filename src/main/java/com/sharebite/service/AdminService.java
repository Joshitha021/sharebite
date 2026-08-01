package com.sharebite.service;

import com.sharebite.dto.FoodListingResponse;
import com.sharebite.entity.Report;

import java.util.List;
import java.util.Map;

public interface AdminService {
    Map<String, Object> getPlatformStats();
    List<FoodListingResponse> getAllListings();
    void removeListing(Long listingId);
    void deactivateUser(Long userId);
    void reactivateUser(Long userId);
    List<Report> getOpenReports();
    void resolveReport(Long reportId, String resolutionStatus);
}
