package com.example.authentication_system.developer;

/** Thrown when a non-developer (or a pending/suspended one) tries to manage applications. Map it to HTTP 403. */
public class DeveloperRequiredException extends RuntimeException {

    /** @param status the caller's developer status, or null if they never enrolled */
    public DeveloperRequiredException(OwnerStatus status) {
        super(messageFor(status));
    }

    private static String messageFor(OwnerStatus status) {
        if (status == null) return "Developer access required. Enroll with POST /api/v1/me/developer.";
        return switch (status) {
            case PENDING -> "Your developer account is awaiting approval.";
            case SUSPENDED -> "Your developer account is suspended.";
            case APPROVED -> "Developer access required.";
        };
    }
}
