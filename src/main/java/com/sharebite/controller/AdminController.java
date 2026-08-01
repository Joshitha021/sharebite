package com.sharebite.controller;

import com.sharebite.dto.FoodListingResponse;
import com.sharebite.entity.Report;
import com.sharebite.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** All endpoints here are restricted to ROLE_ADMIN via SecurityConfig (/api/admin/**). */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(adminService.getPlatformStats());
    }

    @GetMapping("/listings")
    public ResponseEntity<List<FoodListingResponse>> allListings() {
        return ResponseEntity.ok(adminService.getAllListings());
    }

    @DeleteMapping("/listings/{id}")
    public ResponseEntity<Void> removeListing(@PathVariable Long id) {
        adminService.removeListing(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{id}/deactivate")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        adminService.deactivateUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{id}/reactivate")
    public ResponseEntity<Void> reactivateUser(@PathVariable Long id) {
        adminService.reactivateUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports")
    public ResponseEntity<List<Report>> openReports() {
        return ResponseEntity.ok(adminService.getOpenReports());
    }

    @PatchMapping("/reports/{id}")
    public ResponseEntity<Void> resolveReport(@PathVariable Long id, @RequestBody Map<String, String> body) {
        adminService.resolveReport(id, body.get("status"));
        return ResponseEntity.noContent().build();
    }
}
