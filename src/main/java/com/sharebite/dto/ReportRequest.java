package com.sharebite.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportRequest {

    private Long reportedUserId;
    private Long listingId;

    @NotBlank(message = "Reason is required")
    private String reason;
}
