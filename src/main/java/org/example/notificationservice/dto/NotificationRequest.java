package org.example.notificationservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.notificationservice.event.UserOperation;

public record NotificationRequest(
        @NotNull
        UserOperation operation,
        @NotBlank
        @Email
        String email
) {
}
