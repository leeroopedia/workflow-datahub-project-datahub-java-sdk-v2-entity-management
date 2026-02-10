package io.datahub.examples;

import com.linkedin.common.OwnershipType;
import datahub.client.v2.DataHubClientV2;
import datahub.client.v2.entity.Dataset;
import io.datahub.examples.util.ClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Quick Start: Create and push a dataset to DataHub in under 20 lines.
 *
 * <p>This example demonstrates the minimum viable workflow:
 * <ol>
 *   <li>Initialize the client</li>
 *   <li>Build a dataset with metadata</li>
 *   <li>Upsert to DataHub</li>
 * </ol>
 *
 * <p>Usage:
 * <pre>
 *   # With defaults (localhost:8080, no auth)
 *   ./gradlew runQuickStart
 *
 *   # With custom server and token
 *   ./gradlew runQuickStart -Ddatahub.server=https://datahub.example.com -Ddatahub.token=YOUR_TOKEN
 *
 *   # Via environment variables
 *   DATAHUB_GMS_URL=https://datahub.example.com DATAHUB_GMS_TOKEN=tok ./gradlew runQuickStart
 * </pre>
 */
public class QuickStartExample {

    private static final Logger log = LoggerFactory.getLogger(QuickStartExample.class);

    public static void main(String[] args) {
        log.info("=== DataHub Java SDK V2 - Quick Start ===");

        // Step 2: Initialize the client
        try (DataHubClientV2 client = ClientFactory.createFromEnvironment()) {

            // Step 3: Build a dataset entity
            Dataset dataset = Dataset.builder()
                .platform("snowflake")
                .name("analytics.public.customers")
                .env("PROD")
                .description("Customer master data from the analytics warehouse")
                .build();

            // Step 4: Add metadata
            dataset.addTag("pii");
            dataset.addTag("production");
            dataset.addOwner("urn:li:corpuser:jdoe", OwnershipType.DATA_STEWARD);
            dataset.addCustomProperty("team", "data-engineering");
            dataset.addCustomProperty("sla", "tier-1");

            // Step 5: Upsert to DataHub
            client.entities().upsert(dataset);

            log.info("Dataset created: {}", dataset.getUrn());
            log.info("Quick start complete!");

        } catch (Exception e) {
            log.error("Quick start failed: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}
