package com.sharebite.dto;

import com.sharebite.enums.UserType;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest {

    @NotBlank(message = "Full name is required")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String phone;

    private UserType userType;

    @NotEmpty(message = "At least one role is required (DONOR / RECEIVER)")
    private java.util.List<String> roles; // e.g. ["DONOR"], ["RECEIVER"], or both

    private Double latitude;
    private Double longitude;
    private String address;
}
