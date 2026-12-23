package com.example.authentication_system.developer;

public enum OwnerStatus {
    /** Enrolled, waiting for a platform admin. Cannot register or change apps. */
    PENDING,
    /** May register and manage applications. */
    APPROVED,
    /** Blocked. Their applications are disabled. */
    SUSPENDED
}
