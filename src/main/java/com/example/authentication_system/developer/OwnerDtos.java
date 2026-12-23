package com.example.authentication_system.developer;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public final class OwnerDtos {
    private OwnerDtos() {}


    public record Enroll(
            @NotBlank @Size(max = 150) String organizationName,
            @AssertTrue(message = "You must accept the developer terms.") boolean acceptTerms) {}

    public record View(UUID subject, String organizationName, OwnerStatus status,
                       Instant termsAcceptedAt, Instant createdAt) {}
}
