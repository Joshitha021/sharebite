package com.sharebite.service.impl;

import com.sharebite.dto.ReportRequest;
import com.sharebite.entity.FoodListing;
import com.sharebite.entity.Report;
import com.sharebite.entity.User;
import com.sharebite.exception.ResourceNotFoundException;
import com.sharebite.repository.FoodListingRepository;
import com.sharebite.repository.ReportRepository;
import com.sharebite.repository.UserRepository;
import com.sharebite.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final FoodListingRepository listingRepository;

    @Override
    @Transactional
    public void fileReport(Long reporterId, ReportRequest request) {
        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User reportedUser = request.getReportedUserId() != null
                ? userRepository.findById(request.getReportedUserId()).orElse(null)
                : null;

        FoodListing listing = request.getListingId() != null
                ? listingRepository.findById(request.getListingId()).orElse(null)
                : null;

        Report report = Report.builder()
                .reporter(reporter)
                .reportedUser(reportedUser)
                .listing(listing)
                .reason(request.getReason())
                .build();

        reportRepository.save(report);
    }
}
