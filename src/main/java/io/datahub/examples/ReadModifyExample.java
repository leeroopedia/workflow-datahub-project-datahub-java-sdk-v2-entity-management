package io.datahub.examples;

import com.linkedin.common.OwnershipType;
import datahub.client.v2.DataHubClientV2;
import datahub.client.v2.entity.Dataset;
import io.datahub.examples.operations.EntityOperations;
import io.datahub.examples.util.ClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Demonstrates the read-modify-write pattern for updating existing entities.
 *
 * <p>This example covers Step 6 of the workflow:
 * <ol>
 *   <li>Fetch an existing entity from DataHub (read-only)</li>
 *   <li>Create a mutable copy</li>
 *   <li>Apply modifications (add tags, owners, properties)</li>
 *   <li>Upsert the modified entity (only patches are sent)</li>
 * </ol>
 *
 * <p>Usage:
 * <pre>
 *   # First create a dataset (e.g., via QuickStartExample), then modify it:
 *   ./gradlew runReadModify -Ddatahub.server=http://localhost:8080
 * </pre>
 */
public class ReadModifyExample {

    private static final Logger log = LoggerFactory.getLogger(ReadModifyExample.class);

    // The URN of the dataset created by QuickStartExample
    private static final String DATASET_URN =
        "urn:li:dataset:(urn:li:dataPlatform:snowflake,analytics.public.customers,PROD)";

    public static void main(String[] args) {
        log.info("=== DataHub Java SDK V2 - Read-Modify-Write Example ===");

        try (DataHubClientV2 client = ClientFactory.createFromEnvironment()) {

            EntityOperations ops = new EntityOperations(client);

            // ── Read: Fetch the existing entity ────────────────────────
            log.info("--- Fetching existing dataset ---");
            log.info("URN: {}", DATASET_URN);

            Dataset readOnly = ops.getDataset(DATASET_URN);
            log.info("Fetched dataset (read-only)");

            // Read-only entities prevent accidental modifications.
            // Attempting to call addTag() on readOnly would throw an exception.

            // ── Modify: Create mutable copy and apply changes ──────────
            log.info("--- Creating mutable copy and applying changes ---");

            Dataset mutable = readOnly.mutable();

            // Add governance metadata
            mutable.addTag("reviewed");
            mutable.addTag("tier-1");
            mutable.addOwner("urn:li:corpuser:reviewer", OwnershipType.DATA_STEWARD);
            mutable.addCustomProperty("review_date", "2025-01-15");
            mutable.addCustomProperty("compliance_status", "approved");

            // Add business context
            mutable.addTerm("urn:li:glossaryTerm:CustomerData");

            log.info("Applied modifications to mutable copy");

            // ── Write: Upsert only the changes ─────────────────────────
            log.info("--- Upserting modified entity ---");
            ops.upsert(mutable);

            // Only the changed aspects are sent as patch operations,
            // making this efficient even for entities with many aspects.

            log.info("=== Read-modify-write cycle complete ===");

        } catch (Exception e) {
            log.error("Read-modify example failed: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}
