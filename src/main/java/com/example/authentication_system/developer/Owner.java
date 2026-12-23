package com.example.authentication_system.developer;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "developer")
@Getter
@Setter
@NoArgsConstructor
public class Owner {
    @Id
    private UUID subject;

    @Column(nullable = false, length = 150)
    private String organizationName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OwnerStatus status;

    @Column(nullable = false)
    private Instant termsAcceptedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Owner() {}

    public Owner(UUID subject, String organizationName, OwnerStatus status) {
        this.subject = subject;
        this.organizationName = organizationName;
        this.status = status;
        this.termsAcceptedAt = this.createdAt = Instant.now();
    }

    public void approve() { change(OwnerStatus.APPROVED); }

    public void suspend() { change(OwnerStatus.SUSPENDED); }

    private void change(OwnerStatus next) {
        this.status = next;
        Instant statusChangedAt = Instant.now();
    }

    public UUID getSubject() { return subject; }
    public String getOrganizationName() { return organizationName; }
    public OwnerStatus getStatus() { return status; }
    public Instant getTermsAcceptedAt() { return termsAcceptedAt; }
    public Instant getCreatedAt() { return createdAt; }
}