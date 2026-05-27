package com.example.edc.jwt;

public final class KeycloakJwtConstants {

    private KeycloakJwtConstants() {
    }

    public static final String KEYCLOAK_JWT_SOURCE_TYPE = "KeycloakJwtSource";

    public static final String TOKEN_URL = "tokenUrl";
    public static final String CLIENT_ID = "clientId";
    public static final String CLIENT_SECRET = "clientSecret";
    public static final String SCOPE = "scope";
    public static final String GRANT_TYPE = "grantType";

    public static final String DEFAULT_GRANT_TYPE = "client_credentials";
}