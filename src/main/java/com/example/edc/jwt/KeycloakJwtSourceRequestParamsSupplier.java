package com.example.edc.jwt;

import org.eclipse.edc.connector.controlplane.asset.spi.domain.DataAddress;

import static com.example.edc.jwt.KeycloakJwtConstants.CLIENT_ID;
import static com.example.edc.jwt.KeycloakJwtConstants.CLIENT_SECRET;
import static com.example.edc.jwt.KeycloakJwtConstants.GRANT_TYPE;
import static com.example.edc.jwt.KeycloakJwtConstants.SCOPE;
import static com.example.edc.jwt.KeycloakJwtConstants.TOKEN_URL;

public class KeycloakJwtSourceRequestParamsSupplier {

    public KeycloakClient.KeycloakRequestParams from(DataAddress dataAddress) {
        return new KeycloakClient.KeycloakRequestParams(
                dataAddress.getStringProperty(TOKEN_URL),
                dataAddress.getStringProperty(CLIENT_ID),
                dataAddress.getStringProperty(CLIENT_SECRET),
                dataAddress.getStringProperty(SCOPE),
                dataAddress.getStringProperty(GRANT_TYPE)
        );
    }
}