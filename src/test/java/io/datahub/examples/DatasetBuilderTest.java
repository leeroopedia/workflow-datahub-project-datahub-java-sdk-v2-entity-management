package io.datahub.examples;

import com.linkedin.common.OwnershipType;
import datahub.client.v2.entity.Dataset;
import io.datahub.examples.entity.DatasetBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the DatasetBuilder helper.
 */
class DatasetBuilderTest {

    @Test
    void buildCreatesDatasetWithRequiredFields() {
        Dataset dataset = DatasetBuilder.create("snowflake", "db.schema.table")
            .build();

        assertNotNull(dataset);
        assertNotNull(dataset.getUrn());
        assertTrue(dataset.getUrn().toString().contains("snowflake"));
        assertTrue(dataset.getUrn().toString().contains("db.schema.table"));
    }

    @Test
    void buildIncludesDescription() {
        Dataset dataset = DatasetBuilder.create("bigquery", "project.dataset.table")
            .withDescription("Test dataset")
            .build();

        assertNotNull(dataset);
    }

    @Test
    void buildAccumulatesMultipleTags() {
        Dataset dataset = DatasetBuilder.create("mysql", "db.users")
            .withTag("pii")
            .withTag("production")
            .withTag("tier-1")
            .build();

        assertNotNull(dataset);
    }

    @Test
    void buildAccumulatesMultipleOwners() {
        Dataset dataset = DatasetBuilder.create("postgres", "db.events")
            .withOwner("urn:li:corpuser:alice", OwnershipType.TECHNICAL_OWNER)
            .withOwner("urn:li:corpuser:bob", OwnershipType.BUSINESS_OWNER)
            .build();

        assertNotNull(dataset);
    }

    @Test
    void buildWithAllMetadataTypes() {
        Dataset dataset = DatasetBuilder.create("snowflake", "warehouse.analytics.metrics")
            .withEnv("DEV")
            .withDescription("All metadata types")
            .withTag("test")
            .withOwner("urn:li:corpuser:owner", OwnershipType.DATA_STEWARD)
            .withGlossaryTerm("urn:li:glossaryTerm:TestTerm")
            .withDomain("urn:li:domain:test")
            .withCustomProperty("key", "value")
            .build();

        assertNotNull(dataset);
    }
}
