package com.sharebite.entity;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_badges")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@IdClass(UserBadge.UserBadgeId.class)
public class UserBadge {

    @Id
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Id
    @ManyToOne
    @JoinColumn(name = "badge_id")
    private Badge badge;

    @Column(name = "earned_at")
    @Builder.Default
    private LocalDateTime earnedAt = LocalDateTime.now();

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class UserBadgeId implements Serializable {
        private Long user;
        private Long badge;
    }
}
