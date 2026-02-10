package io.datahub.examples;

import io.datahub.examples.config.DataHubConnectionConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for DataHubConnectionConfig builder and resolution logic.
 */
class DataHubConnectionConfigTest {

    @Test
    void builderCreatesConfigWithDefaults() {
        DataHubConnectionConfig config = new DataHubConnectionConfig.Builder()
            .server("http://localhost:8080")
            .build();

        assertEquals("http://localhost:8080", config.getServer());
        assertFalse(config.hasToken());
        assertEquals(10_000, config.getTimeoutMs());
        assertEquals(3, config.getMaxRetries());
        assertFalse(config.isDisableSslVerification());
    }

    @Test
    void builderAcceptsAllParameters() {
        DataHubConnectionConfig config = new DataHubConnectionConfig.Builder()
            .server("https://datahub.example.com")
            .token("my-secret-token")
            .timeoutMs(30_000)
            .maxRetries(5)
            .disableSslVerification(true)
            .build();

        assertEquals("https://datahub.example.com", config.getServer());
        assertTrue(config.hasToken());
        assertEquals("my-secret-token", config.getToken());
        assertEquals(30_000, config.getTimeoutMs());
        assertEquals(5, config.getMaxRetries());
        assertTrue(config.isDisableSslVerification());
    }

    @Test
    void builderRejectsNullServer() {
        assertThrows(IllegalArgumentException.class, () ->
            new DataHubConnectionConfig.Builder()
                .server(null)
                .build()
        );
    }

    @Test
    void builderRejectsEmptyServer() {
        assertThrows(IllegalArgumentException.class, () ->
            new DataHubConnectionConfig.Builder()
                .server("")
                .build()
        );
    }

    @Test
    void hasTokenReturnsFalseForEmptyToken() {
        DataHubConnectionConfig config = new DataHubConnectionConfig.Builder()
            .server("http://localhost:8080")
            .token("")
            .build();

        assertFalse(config.hasToken());
    }

    @Test
    void toStringDoesNotLeakToken() {
        DataHubConnectionConfig config = new DataHubConnectionConfig.Builder()
            .server("http://localhost:8080")
            .token("secret-value")
            .build();

        String str = config.toString();
        assertFalse(str.contains("secret-value"));
        assertTrue(str.contains("hasToken=true"));
    }
}
