package io.datahub.examples.config;

/**
 * Configuration for connecting to a DataHub instance.
 *
 * <p>Resolves connection parameters from system properties, environment variables,
 * or provided defaults in the following precedence order:
 * <ol>
 *   <li>System property (e.g., {@code -Ddatahub.server=http://...})</li>
 *   <li>Environment variable (e.g., {@code DATAHUB_GMS_URL})</li>
 *   <li>Default value</li>
 * </ol>
 */
public class DataHubConnectionConfig {

    private static final String DEFAULT_SERVER = "http://localhost:8080";
    private static final int DEFAULT_TIMEOUT_MS = 10_000;
    private static final int DEFAULT_MAX_RETRIES = 3;

    private final String server;
    private final String token;
    private final int timeoutMs;
    private final int maxRetries;
    private final boolean disableSslVerification;

    private DataHubConnectionConfig(Builder builder) {
        this.server = builder.server;
        this.token = builder.token;
        this.timeoutMs = builder.timeoutMs;
        this.maxRetries = builder.maxRetries;
        this.disableSslVerification = builder.disableSslVerification;
    }

    /**
     * Creates a configuration from environment variables and system properties.
     */
    public static DataHubConnectionConfig fromEnvironment() {
        return new Builder()
            .server(resolveProperty("datahub.server", "DATAHUB_GMS_URL", DEFAULT_SERVER))
            .token(resolveProperty("datahub.token", "DATAHUB_GMS_TOKEN", ""))
            .timeoutMs(Integer.parseInt(
                resolveProperty("datahub.timeout_ms", "DATAHUB_TIMEOUT_MS",
                    String.valueOf(DEFAULT_TIMEOUT_MS))))
            .maxRetries(Integer.parseInt(
                resolveProperty("datahub.max_retries", "DATAHUB_MAX_RETRIES",
                    String.valueOf(DEFAULT_MAX_RETRIES))))
            .build();
    }

    public String getServer() { return server; }
    public String getToken() { return token; }
    public int getTimeoutMs() { return timeoutMs; }
    public int getMaxRetries() { return maxRetries; }
    public boolean isDisableSslVerification() { return disableSslVerification; }

    public boolean hasToken() {
        return token != null && !token.isEmpty();
    }

    @Override
    public String toString() {
        return String.format("DataHubConnectionConfig{server='%s', hasToken=%s, timeoutMs=%d, maxRetries=%d}",
            server, hasToken(), timeoutMs, maxRetries);
    }

    private static String resolveProperty(String sysProp, String envVar, String defaultValue) {
        String value = System.getProperty(sysProp);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        value = System.getenv(envVar);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        return defaultValue;
    }

    public static class Builder {
        private String server = DEFAULT_SERVER;
        private String token = "";
        private int timeoutMs = DEFAULT_TIMEOUT_MS;
        private int maxRetries = DEFAULT_MAX_RETRIES;
        private boolean disableSslVerification = false;

        public Builder server(String server) {
            this.server = server;
            return this;
        }

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder timeoutMs(int timeoutMs) {
            this.timeoutMs = timeoutMs;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        public Builder disableSslVerification(boolean disableSslVerification) {
            this.disableSslVerification = disableSslVerification;
            return this;
        }

        public DataHubConnectionConfig build() {
            if (server == null || server.isEmpty()) {
                throw new IllegalArgumentException("DataHub server URL is required");
            }
            return new DataHubConnectionConfig(this);
        }
    }
}
