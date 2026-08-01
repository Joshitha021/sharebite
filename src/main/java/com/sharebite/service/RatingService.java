package com.sharebite.service;

import com.sharebite.dto.RatingRequest;

public interface RatingService {
    void submitRating(Long raterId, RatingRequest request);
    Double getAverageRating(Long userId);
}
