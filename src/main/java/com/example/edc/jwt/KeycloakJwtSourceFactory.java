package com.example.edc.jwt;

import org.eclipse.edc.connector.controlplane.asset.spi.domain.DataAddress;
import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSource;
import org.eclipse.edc.connector.dataplane.spi.pipeline.DataSourceFactory;
import org.eclipse.edc.connector.dataplane.spi.pipeline.PipelineService;
import org.eclipse.edc.connector.dataplane.spi.transfer.DataFlowRequest;
import org.eclipse.edc.spi.result.Result;

import static com.example.edc.jwt.KeycloakJwtConstants.KEYCLOAK_JWT_SOURCE_TYPE;

public class KeycloakJwtSourceFactory implements DataSourceFactory {

    private final KeycloakClient keycloakClient;
    private final KeycloakJwtSourceRequestParamsSupplier paramsSupplier;

    public KeycloakJwtSourceFactory(KeycloakClient keycloakClient,
                                    KeycloakJwtSourceRequestParamsSupplier paramsSupplier) {
        this.keycloakClient = keycloakClient;
        this.paramsSupplier = paramsSupplier;
    }

    @Override
    public boolean canHandle(DataFlowRequest request) {
        DataAddress sourceDataAddress = request.getSourceDataAddress();
        return sourceDataAddress != null
                && KEYCLOAK_JWT_SOURCE_TYPE.equals(sourceDataAddress.getType());
    }

    @Override
    public Result<DataSource> createSource(DataFlowRequest request) {
        DataAddress sourceDataAddress = request.getSourceDataAddress();

        if (sourceDataAddress == null) {
            return Result.failure("Source DataAddress is null.");
        }

        var params = paramsSupplier.from(sourceDataAddress);

        DataSource dataSource = new KeycloakJwtDataSource(
                "keycloak-jwt-source",
                keycloakClient,
                params
        );

        return Result.success(dataSource);
    }
}