package com.sharebite.dto;

import com.sharebite.enums.ReservationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReservationResponse {
    private Long reservationId;
    private Long listingId;
    private String listingTitle;
    private Long receiverId;
    private String receiverName;
    private Long donorId;
    private String donorName;
    private ReservationStatus status;
    private String pickupCode;
    private String qrCodeBase64; // rendered QR image as base64 PNG
    private LocalDateTime reservedAt;
    private LocalDateTime pickedUpAt;
}
