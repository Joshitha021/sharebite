package com.sharebite.service;

import com.sharebite.dto.RatingRequest;

import java.util.List;

public interface RatingService {

    void submitRating(Long raterId, RatingRequest request);

    Double getAverageRating(Long userId);

    List<Long> getRatedReservationIds(Long raterId);
}