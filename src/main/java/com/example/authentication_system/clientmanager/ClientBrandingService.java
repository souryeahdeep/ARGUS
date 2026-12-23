package com.example.authentication_system.clientmanager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Lets other modules read a client's public display info without touching its persistence classes. */
@Service
public class ClientBrandingService {

    private final ClientMetadataRepository metadata;

    public ClientBrandingService(ClientMetadataRepository metadata) { this.metadata = metadata; }

    /** Empty for unknown or disabled clients, so nothing is shown for them. */
    @Transactional(readOnly = true)
    public Optional<ClientBranding> find(String clientId) {
        return metadata.findById(clientId)
                .filter(m -> m.getStatus() == ClientStatus.ACTIVE)
                .map(m -> new ClientBranding(m.getName(), m.getLogoUrl()));
    }
}
