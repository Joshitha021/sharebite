package com.sharebite.dto;

import com.sharebite.enums.NotificationType;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class NotificationDTO {
    private Long notificationId;
    private NotificationType type;
    private String title;
    private String body;
    private Long referenceId;
    private Boolean isRead;
    private LocalDateTime createdAt;
}
