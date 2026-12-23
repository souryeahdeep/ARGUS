package com.example.authentication_system.developer;

import java.util.UUID;

/** Published when a developer is approved or suspended. Other modules react (e.g. disable the developer's apps). */
public record DeveloperStatusChangedEvent(UUID subject, OwnerStatus newStatus) {}
