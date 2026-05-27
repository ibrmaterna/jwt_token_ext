package com.example.edc.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.eclipse.edc.connector.dataplane.spi.pipeline.PipelineService;
import org.eclipse.edc.runtime.metamodel.annotation.Extension;
import org.eclipse.edc.runtime.metamodel.annotation.Inject;
import org.eclipse.edc.spi.http.EdcHttpClient;
import org.eclipse.edc.spi.monitor.Monitor;
import org.eclipse.edc.spi.system.ServiceExtension;
import org.eclipse.edc.spi.system.ServiceExtensionContext;

@Extension("Keycloak JWT Source Extension")
public class KeycloakJwtSourceExtension implements ServiceExtension {

    @Inject
    private Monitor monitor;

    @Inject
    private PipelineService pipelineService;

    @Inject
    private EdcHttpClient httpClient;

    @Inject
    private ObjectMapper objectMapper;

    @Override
    public String name() {
        return "Keycloak JWT Source Extension";
    }

    @Override
    public void initialize(ServiceExtensionContext context) {
        monitor.info("Initializing Keycloak JWT Source Extension");

        var keycloakClient = new KeycloakClient(httpClient, objectMapper);
        var paramsSupplier = new KeycloakJwtSourceRequestParamsSupplier();
        var sourceFactory = new KeycloakJwtSourceFactory(keycloakClient, paramsSupplier);

        pipelineService.registerFactory(sourceFactory);

        monitor.info("Registered Keycloak JWT Source Factory");
    }
}