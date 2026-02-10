package io.datahub.examples.util;

import datahub.client.v2.DataHubClientV2;
import io.datahub.examples.config.DataHubConnectionConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Factory for creating configured DataHubClientV2 instances.
 *
 * <p>Demonstrates Step 2 of the workflow: Initialize Client.
 * Uses the builder pattern to configure server URL, authentication,
 * timeouts, and retry behavior.
 */
public final class ClientFactory {

    private static final Logger log = LoggerFactory.getLogger(ClientFactory.class);

    private ClientFactory() {
        // Utility class
    }

    /**
     * Creates a DataHubClientV2 from environment variables and system properties.
     *
     * <p>Connection parameters are resolved in order:
     * <ol>
     *   <li>System properties: {@code -Ddatahub.server}, {@code -Ddatahub.token}</li>
     *   <li>Environment variables: {@code DATAHUB_GMS_URL}, {@code DATAHUB_GMS_TOKEN}</li>
     *   <li>Defaults: {@code http://localhost:8080}, no token</li>
     * </ol>
     *
     * @return a configured and connected DataHubClientV2 instance
     */
    public static DataHubClientV2 createFromEnvironment() {
        DataHubConnectionConfig config = DataHubConnectionConfig.fromEnvironment();
        return createFromConfig(config);
    }

    /**
     * Creates a DataHubClientV2 from an explicit configuration object.
     *
     * @param config the connection configuration
     * @return a configured DataHubClientV2 instance
     */
    public static DataHubClientV2 createFromConfig(DataHubConnectionConfig config) {
        log.info("Connecting to DataHub at {}", config.getServer());

        DataHubClientV2.Builder builder = DataHubClientV2.builder()
            .server(config.getServer())
            .timeoutMs(config.getTimeoutMs())
            .maxRetries(config.getMaxRetries())
            .disableSslVerification(config.isDisableSslVerification());

        if (config.hasToken()) {
            builder.token(config.getToken());
            log.info("Using token-based authentication");
        } else {
            log.info("No authentication token provided (suitable for local development)");
        }

        DataHubClientV2 client = builder.build();
        log.info("DataHub client initialized successfully");
        return client;
    }

    /**
     * Creates a DataHubClientV2 with explicit server and token parameters.
     *
     * @param server the DataHub GMS server URL
     * @param token  the authentication token (may be null or empty)
     * @return a configured DataHubClientV2 instance
     */
    public static DataHubClientV2 create(String server, String token) {
        DataHubConnectionConfig.Builder configBuilder = new DataHubConnectionConfig.Builder()
            .server(server);
        if (token != null && !token.isEmpty()) {
            configBuilder.token(token);
        }
        return createFromConfig(configBuilder.build());
    }
}
