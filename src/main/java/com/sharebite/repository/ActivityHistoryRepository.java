package com.sharebite.repository;

import com.sharebite.entity.ActivityHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityHistoryRepository extends JpaRepository<ActivityHistory, Long> {
    List<ActivityHistory> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
}
