package io.datahub.examples;

import com.linkedin.common.OwnershipType;
import datahub.client.v2.DataHubClientV2;
import datahub.client.v2.entity.Dataset;
import io.datahub.examples.config.DataHubConnectionConfig;
import io.datahub.examples.util.ClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Full entity CRUD lifecycle demonstrating all six workflow steps.
 *
 * <p>This example walks through:
 * <ol>
 *   <li>Client initialization with explicit configuration</li>
 *   <li>Building a dataset with the fluent builder</li>
 *   <li>Adding rich metadata (tags, owners, terms, custom properties)</li>
 *   <li>Upserting the entity to DataHub</li>
 *   <li>Reading it back and making modifications</li>
 *   <li>Upserting the modified version</li>
 * </ol>
 *
 * <p>Usage:
 * <pre>
 *   ./gradlew runEntityCrud -Ddatahub.server=http://localhost:8080
 * </pre>
 */
public class EntityCrudExample {

    private static final Logger log = LoggerFactory.getLogger(EntityCrudExample.class);

    public static void main(String[] args) {
        log.info("=== DataHub Java SDK V2 - Full Entity CRUD Example ===");

        // ── Step 2: Initialize Client ──────────────────────────────────
        DataHubConnectionConfig config = DataHubConnectionConfig.fromEnvironment();
        log.info("Using configuration: {}", config);

        try (DataHubClientV2 client = ClientFactory.createFromConfig(config)) {

            // Test connectivity
            client.testConnection();
            log.info("Connection verified");

            // ── Step 3: Build Entity ───────────────────────────────────
            log.info("--- Step 3: Building dataset entity ---");

            Dataset dataset = Dataset.builder()
                .platform("bigquery")
                .name("project.warehouse.orders")
                .env("PROD")
                .description("E-commerce order transactions")
                .customProperties(Map.of(
                    "created_by", "data-platform-team",
                    "source_system", "shopify",
                    "refresh_frequency", "hourly"
                ))
                .build();

            log.info("Built dataset with URN: {}", dataset.getUrn());

            // ── Step 4: Add Metadata ───────────────────────────────────
            log.info("--- Step 4: Adding metadata ---");

            // Tags classify data for discovery and governance
            dataset.addTag("transactions");
            dataset.addTag("revenue");
            dataset.addTag("pii");

            // Owners define accountability
            dataset.addOwner("urn:li:corpuser:alice", OwnershipType.TECHNICAL_OWNER);
            dataset.addOwner("urn:li:corpuser:bob", OwnershipType.BUSINESS_OWNER);
            dataset.addOwner("urn:li:corpGroup:data-engineering", OwnershipType.DATA_STEWARD);

            // Glossary terms link to business vocabulary
            dataset.addTerm("urn:li:glossaryTerm:OrderData");
            dataset.addTerm("urn:li:glossaryTerm:Revenue");

            // Domain assignment for organizational grouping
            dataset.setDomain("urn:li:domain:ecommerce");

            log.info("Metadata added: 3 tags, 3 owners, 2 terms, 1 domain");

            // ── Step 5: Upsert Entity ──────────────────────────────────
            log.info("--- Step 5: Upserting entity ---");
            client.entities().upsert(dataset);
            log.info("Entity persisted to DataHub");

            // ── Step 6: Read and Modify ────────────────────────────────
            log.info("--- Step 6: Reading and modifying entity ---");

            // Fetch the entity back (read-only)
            Dataset fetched = client.entities().get(
                dataset.getUrn().toString(), Dataset.class);
            log.info("Fetched dataset: {}", fetched.getUrn());

            // Create a mutable copy for modifications
            Dataset mutable = fetched.mutable();

            // Add a new tag
            mutable.addTag("verified");

            // Add another custom property
            mutable.addCustomProperty("last_verified", "2025-01-15");

            // Add a new owner
            mutable.addOwner("urn:li:corpuser:charlie", OwnershipType.DATA_STEWARD);

            // Upsert the modified entity (only changes are sent as patches)
            client.entities().upsert(mutable);
            log.info("Modified entity persisted with patch updates");

            log.info("=== Entity CRUD lifecycle complete ===");

        } catch (Exception e) {
            log.error("Entity CRUD example failed: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}
