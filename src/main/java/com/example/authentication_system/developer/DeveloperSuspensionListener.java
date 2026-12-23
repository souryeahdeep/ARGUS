package com.example.authentication_system.clientmanager;

import com.example.authentication_system.developer.OwnerStatus;
import com.example.authentication_system.developer.DeveloperStatusChangedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.server.authorization.client.JdbcRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.stereotype.Component;

/**
 * When a developer is suspended, disable every application they own and revoke those apps' stored authorizations.
 * Runs inside the suspending transaction (plain @EventListener), so it commits or rolls back together with it.
 * Approving the developer again does NOT re-enable the apps: that is a deliberate, separate decision.
 */
@Component
class DeveloperSuspensionListener {

    private final ClientMetadataRepository metadata;
    private final JdbcRegisteredClientRepository registered;
    private final JdbcTemplate jdbc;

    DeveloperSuspensionListener(ClientMetadataRepository metadata, JdbcRegisteredClientRepository registered,
                                JdbcTemplate jdbc) {
        this.metadata = metadata;
        this.registered = registered;
        this.jdbc = jdbc;
    }

    @EventListener
    void onDeveloperStatusChanged(DeveloperStatusChangedEvent event) {
        if (event.newStatus() != OwnerStatus.SUSPENDED) return;
        for (ClientMetadata client : metadata.findByOwnerId(event.subject().toString())) {
            if (client.getStatus() != ClientStatus.ACTIVE) continue;
            client.disable("Developer account suspended");
            metadata.save(client);
            RegisteredClient rc = registered.findByClientId(client.getClientId());
            if (rc != null) {
                jdbc.update("delete from oauth2_authorization where registered_client_id = ?", rc.getId());
            }
        }
    }
}
