package com.sharebite.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MessageDTO {
    private Long messageId;
    private Long reservationId;
    private Long senderId;
    private String senderName;

    @NotBlank(message = "Message content cannot be empty")
    private String content;

    private Boolean isRead;
    private LocalDateTime sentAt;
}
