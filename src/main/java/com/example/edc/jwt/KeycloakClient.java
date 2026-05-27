package com.example.edc.jwt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.spi.http.EdcHttpClient;
import okhttp3.FormBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

import java.io.IOException;
import java.util.Objects;

import static com.example.edc.jwt.KeycloakJwtConstants.CLIENT_ID;
import static com.example.edc.jwt.KeycloakJwtConstants.CLIENT_SECRET;
import static com.example.edc.jwt.KeycloakJwtConstants.DEFAULT_GRANT_TYPE;
import static com.example.edc.jwt.KeycloakJwtConstants.GRANT_TYPE;
import static com.example.edc.jwt.KeycloakJwtConstants.SCOPE;
import static com.example.edc.jwt.KeycloakJwtConstants.TOKEN_URL;

public class KeycloakClient {

    private final EdcHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public KeycloakClient(EdcHttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public String fetchToken(KeycloakRequestParams params) {
        Objects.requireNonNull(params, "params");
        Objects.requireNonNull(params.tokenUrl(), TOKEN_URL + " must not be null");
        Objects.requireNonNull(params.clientId(), CLIENT_ID + " must not be null");
        Objects.requireNonNull(params.clientSecret(), CLIENT_SECRET + " must not be null");

        var grantType = params.grantType() == null || params.grantType().isBlank()
                ? DEFAULT_GRANT_TYPE
                : params.grantType();

        RequestBody formBody = buildFormBody(params, grantType);

        Request request = new Request.Builder()
                .url(params.tokenUrl())
                .post(formBody)
                .build();

        try (Response response = httpClient.execute(request)) {
            if (!response.isSuccessful()) {
                throw new IllegalStateException("Keycloak token endpoint call failed. HTTP " + response.code());
            }

            var responseBody = response.body();
            if (responseBody == null) {
                throw new IllegalStateException("Keycloak token endpoint returned empty body.");
            }

            String json = responseBody.string();
            JsonNode root = objectMapper.readTree(json);
            JsonNode accessTokenNode = root.get("access_token");

            if (accessTokenNode == null || accessTokenNode.isNull() || accessTokenNode.asText().isBlank()) {
                throw new IllegalStateException("Keycloak token endpoint response did not contain access_token.");
            }

            return accessTokenNode.asText();
        } catch (IOException e) {
            throw new IllegalStateException("Error while calling Keycloak token endpoint.", e);
        }
    }

    private RequestBody buildFormBody(KeycloakRequestParams params, String grantType) {
        var builder = new FormBody.Builder()
                .add(GRANT_TYPE, grantType)
                .add(CLIENT_ID, params.clientId())
                .add(CLIENT_SECRET, params.clientSecret());

        if (params.scope() != null && !params.scope().isBlank()) {
            builder.add(SCOPE, params.scope());
        }

        return builder.build();
    }

    public record KeycloakRequestParams(
            String tokenUrl,
            String clientId,
            String clientSecret,
            String scope,
            String grantType
    ) {
    }
}