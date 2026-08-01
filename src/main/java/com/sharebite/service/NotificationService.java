package com.sharebite.service;

import com.sharebite.dto.NotificationDTO;
import com.sharebite.enums.NotificationType;

import java.util.List;

public interface NotificationService {
    void send(Long userId, NotificationType type, String title, String body, Long referenceId);
    List<NotificationDTO> getMyNotifications(Long userId);
    List<NotificationDTO> getUnreadNotifications(Long userId);
    void markAsRead(Long userId, Long notificationId);
    void markAllAsRead(Long userId);
}
