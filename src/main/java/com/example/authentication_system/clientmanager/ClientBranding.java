package com.example.authentication_system.clientmanager;

/** The only client details shown on Argus's hosted pages. Plain getters so Thymeleaf can read it. */
public final class ClientBranding {

    private final String name;
    private final String logoUrl;

    public ClientBranding(String name, String logoUrl) {
        this.name = name;
        this.logoUrl = logoUrl;
    }

    public String getName() { return name; }

    /** https URL or null (validated at registration). */
    public String getLogoUrl() { return logoUrl; }
}
