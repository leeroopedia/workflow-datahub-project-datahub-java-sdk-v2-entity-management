package io.datahub.examples;

import com.linkedin.common.OwnershipType;
import datahub.client.v2.DataHubClientV2;
import datahub.client.v2.entity.Dataset;
import io.datahub.examples.entity.DatasetBuilder;
import io.datahub.examples.util.ClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates batch creation of datasets with rich metadata.
 *
 * <p>This example shows how to build multiple datasets representing
 * a typical data warehouse schema, each with appropriate metadata
 * for governance, discovery, and lineage.
 *
 * <p>Usage:
 * <pre>
 *   ./gradlew runMetadataEnrichment -Ddatahub.server=http://localhost:8080
 * </pre>
 */
public class MetadataEnrichmentExample {

    private static final Logger log = LoggerFactory.getLogger(MetadataEnrichmentExample.class);

    public static void main(String[] args) {
        log.info("=== DataHub Java SDK V2 - Metadata Enrichment Example ===");

        try (DataHubClientV2 client = ClientFactory.createFromEnvironment()) {

            List<Dataset> datasets = buildWarehouseDatasets();

            log.info("Upserting {} datasets...", datasets.size());
            for (Dataset dataset : datasets) {
                client.entities().upsert(dataset);
                log.info("  Upserted: {}", dataset.getUrn());
            }

            log.info("=== {} datasets enriched and persisted ===", datasets.size());

        } catch (Exception e) {
            log.error("Metadata enrichment failed: {}", e.getMessage(), e);
            System.exit(1);
        }
    }

    /**
     * Builds a set of related datasets representing a data warehouse.
     */
    private static List<Dataset> buildWarehouseDatasets() {

        // Raw layer: ingested from source systems
        Dataset rawCustomers = DatasetBuilder.create("snowflake", "raw.crm.customers")
            .withDescription("Raw customer records ingested from CRM system")
            .withOwner("urn:li:corpuser:ingestion-bot", OwnershipType.TECHNICAL_OWNER)
            .withTag("raw")
            .withTag("pii")
            .withCustomProperty("source_system", "salesforce")
            .withCustomProperty("refresh", "every_15_min")
            .withDomain("urn:li:domain:customer-data")
            .build();

        Dataset rawOrders = DatasetBuilder.create("snowflake", "raw.ecommerce.orders")
            .withDescription("Raw order transactions from e-commerce platform")
            .withOwner("urn:li:corpuser:ingestion-bot", OwnershipType.TECHNICAL_OWNER)
            .withTag("raw")
            .withTag("transactions")
            .withCustomProperty("source_system", "shopify")
            .withCustomProperty("refresh", "hourly")
            .withDomain("urn:li:domain:ecommerce")
            .build();

        // Curated layer: cleaned and transformed
        Dataset curatedCustomers = DatasetBuilder.create("snowflake", "curated.customers")
            .withDescription("Deduplicated and enriched customer profiles")
            .withOwner("urn:li:corpuser:alice", OwnershipType.DATA_STEWARD)
            .withOwner("urn:li:corpGroup:data-engineering", OwnershipType.TECHNICAL_OWNER)
            .withTag("curated")
            .withTag("pii")
            .withGlossaryTerm("urn:li:glossaryTerm:CustomerProfile")
            .withCustomProperty("quality_score", "98.5")
            .withCustomProperty("row_count", "2500000")
            .withDomain("urn:li:domain:customer-data")
            .build();

        // Analytics layer: aggregated for reporting
        Dataset analyticsRevenue = DatasetBuilder.create("snowflake", "analytics.daily_revenue")
            .withDescription("Daily revenue aggregations by product category and region")
            .withOwner("urn:li:corpuser:bob", OwnershipType.BUSINESS_OWNER)
            .withOwner("urn:li:corpuser:alice", OwnershipType.TECHNICAL_OWNER)
            .withTag("analytics")
            .withTag("revenue")
            .withTag("production")
            .withGlossaryTerm("urn:li:glossaryTerm:Revenue")
            .withGlossaryTerm("urn:li:glossaryTerm:DailyMetrics")
            .withCustomProperty("grain", "daily")
            .withCustomProperty("sla", "tier-1")
            .withCustomProperties(Map.of(
                "dashboard", "executive-kpis",
                "retention_days", "730"
            ))
            .withDomain("urn:li:domain:finance")
            .build();

        return Arrays.asList(rawCustomers, rawOrders, curatedCustomers, analyticsRevenue);
    }
}
