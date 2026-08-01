package com.sharebite.controller;

import com.sharebite.dto.ReportRequest;
import com.sharebite.security.UserPrincipal;
import com.sharebite.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<Void> file(@AuthenticationPrincipal UserPrincipal principal,
                                      @Valid @RequestBody ReportRequest request) {
        reportService.fileReport(principal.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
