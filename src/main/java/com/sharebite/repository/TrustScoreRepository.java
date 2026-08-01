package com.sharebite.repository;

import com.sharebite.entity.TrustScore;
import com.sharebite.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrustScoreRepository extends JpaRepository<TrustScore, Long> {
    Optional<TrustScore> findByUser(User user);
    Optional<TrustScore> findByUser_UserId(Long userId);
}
