package com.example.edc.jwt;

import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSource;
import org.eclipse.edc.spi.result.Result;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

public class KeycloakJwtDataSource implements DataSource {

    private final String name;
    private final KeycloakClient keycloakClient;
    private final KeycloakClient.KeycloakRequestParams requestParams;

    public KeycloakJwtDataSource(String name,
                                 KeycloakClient keycloakClient,
                                 KeycloakClient.KeycloakRequestParams requestParams) {
        this.name = name;
        this.keycloakClient = keycloakClient;
        this.requestParams = requestParams;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Result<StreamResult> openPartStream() {
        try {
            String jwt = keycloakClient.fetchToken(requestParams);
            byte[] bytes = jwt.getBytes(StandardCharsets.UTF_8);

            var streamResult = new StreamResult(
                    new ByteArrayInputStream(bytes),
                    bytes.length,
                    "application/jwt"
            );

            return Result.success(streamResult);
        } catch (Exception e) {
            return Result.failure("Failed to fetch JWT from Keycloak: " + e.getMessage());
        }
    }
}