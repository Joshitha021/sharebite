package com.sharebite.controller;

import com.sharebite.dto.RatingRequest;
import com.sharebite.security.UserPrincipal;
import com.sharebite.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<Void> submit(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody RatingRequest request) {

        ratingService.submitRating(principal.getUserId(), request);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/mine/reservations")
    public ResponseEntity<List<Long>> getMyRatedReservations(
            @AuthenticationPrincipal UserPrincipal principal) {

        return ResponseEntity.ok(
                ratingService.getRatedReservationIds(principal.getUserId())
        );
    }

    @GetMapping("/users/{userId}/average")
    public ResponseEntity<Double> getAverage(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                ratingService.getAverageRating(userId)
        );
    }
}