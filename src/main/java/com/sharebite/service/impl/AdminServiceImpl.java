package com.sharebite.service.impl;

import com.sharebite.dto.FoodListingResponse;
import com.sharebite.entity.FoodListing;
import com.sharebite.entity.Report;
import com.sharebite.entity.User;
import com.sharebite.enums.ListingStatus;
import com.sharebite.exception.BadRequestException;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.*;
import com.sharebite.service.AdminService;
import com.sharebite.service.FoodListingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final FoodListingRepository listingRepository;
    private final ReservationRepository reservationRepository;
    private final ReportRepository reportRepository;
    private final FoodListingService foodListingService;

    @Override
    public Map<String, Object> getPlatformStats() {
        Map<String, Object> stats = new HashMap<>();
        long totalUsers = userRepository.count();
        long totalListings = listingRepository.count();
        long totalReservations = reservationRepository.count();
        long pickedUp = listingRepository.findByStatus(ListingStatus.PICKED_UP).size();
        long available = listingRepository.findByStatus(ListingStatus.AVAILABLE).size();
        long openReports = reportRepository.findByStatusOrderByCreatedAtDesc(Report.ReportStatus.OPEN).size();

        stats.put("totalUsers", totalUsers);
        stats.put("totalListings", totalListings);
        stats.put("totalReservations", totalReservations);
        stats.put("mealsSuccessfullyShared", pickedUp);
        stats.put("currentlyAvailableListings", available);
        stats.put("openReports", openReports);
        stats.put("estimatedTotalCo2SavedKg", pickedUp * 2.5);
        stats.put("estimatedTotalWaterSavedLiters", pickedUp * 1000.0);
        return stats;
    }

    @Override
    public List<FoodListingResponse> getAllListings() {
        return listingRepository.findAll().stream()
                .map(l -> foodListingService.getListingById(l.getListingId()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void removeListing(Long listingId) {
        FoodListing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResourceNotFoundException("Listing not found"));
        listing.setStatus(ListingStatus.CANCELLED);
        listingRepository.save(listing);
    }

    @Override
    @Transactional
    public void deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(false);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void reactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(true);
        userRepository.save(user);
    }

    @Override
    public List<Report> getOpenReports() {
        return reportRepository.findByStatusOrderByCreatedAtDesc(Report.ReportStatus.OPEN);
    }

    @Override
    @Transactional
    public void resolveReport(Long reportId, String resolutionStatus) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found"));
        try {
            report.setStatus(Report.ReportStatus.valueOf(resolutionStatus.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid status. Use REVIEWED, RESOLVED, or DISMISSED");
        }
        reportRepository.save(report);
    }
}
