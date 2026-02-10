package io.datahub.examples.entity;

import com.linkedin.common.OwnershipType;
import datahub.client.v2.entity.Dataset;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Helper for constructing Dataset entities with common metadata patterns.
 *
 * <p>Demonstrates Steps 3 and 4 of the workflow: Build Entity and Add Metadata.
 * Wraps the SDK's fluent builder to provide pre-configured dataset templates
 * for common use cases.
 *
 * <p>Example:
 * <pre>{@code
 * Dataset dataset = DatasetBuilder.create("snowflake", "analytics.customers")
 *     .withDescription("Customer master data")
 *     .withOwner("urn:li:corpuser:jdoe", OwnershipType.DATA_STEWARD)
 *     .withTag("pii")
 *     .withCustomProperty("team", "data-engineering")
 *     .build();
 * }</pre>
 */
public class DatasetBuilder {

    private static final Logger log = LoggerFactory.getLogger(DatasetBuilder.class);

    private final String platform;
    private final String name;
    private String env = "PROD";
    private String platformInstance;
    private String description;
    private final Map<String, String> customProperties = new LinkedHashMap<>();
    private final Map<String, OwnershipType> owners = new LinkedHashMap<>();
    private final java.util.List<String> tags = new java.util.ArrayList<>();
    private final java.util.List<String> glossaryTerms = new java.util.ArrayList<>();
    private String domain;

    private DatasetBuilder(String platform, String name) {
        this.platform = platform;
        this.name = name;
    }

    /**
     * Creates a new DatasetBuilder for the given platform and name.
     *
     * @param platform the data platform (e.g., "snowflake", "bigquery", "mysql")
     * @param name     the fully-qualified dataset name (e.g., "db.schema.table")
     * @return a new DatasetBuilder instance
     */
    public static DatasetBuilder create(String platform, String name) {
        return new DatasetBuilder(platform, name);
    }

    public DatasetBuilder withEnv(String env) {
        this.env = env;
        return this;
    }

    public DatasetBuilder withPlatformInstance(String platformInstance) {
        this.platformInstance = platformInstance;
        return this;
    }

    public DatasetBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public DatasetBuilder withCustomProperty(String key, String value) {
        this.customProperties.put(key, value);
        return this;
    }

    public DatasetBuilder withCustomProperties(Map<String, String> properties) {
        this.customProperties.putAll(properties);
        return this;
    }

    public DatasetBuilder withOwner(String ownerUrn, OwnershipType type) {
        this.owners.put(ownerUrn, type);
        return this;
    }

    public DatasetBuilder withTag(String tag) {
        this.tags.add(tag);
        return this;
    }

    public DatasetBuilder withGlossaryTerm(String termUrn) {
        this.glossaryTerms.add(termUrn);
        return this;
    }

    public DatasetBuilder withDomain(String domainUrn) {
        this.domain = domainUrn;
        return this;
    }

    /**
     * Builds the Dataset entity with all configured metadata.
     *
     * @return a fully configured Dataset ready for upsert
     */
    public Dataset build() {
        log.info("Building dataset: platform={}, name={}, env={}", platform, name, env);

        // Step 3: Build the entity using the SDK's fluent builder
        Dataset.Builder sdkBuilder = Dataset.builder()
            .platform(platform)
            .name(name)
            .env(env);

        if (platformInstance != null) {
            sdkBuilder.platformInstance(platformInstance);
        }
        if (description != null) {
            sdkBuilder.description(description);
        }
        if (!customProperties.isEmpty()) {
            sdkBuilder.customProperties(customProperties);
        }

        Dataset dataset = sdkBuilder.build();

        // Step 4: Add metadata using chainable methods
        for (String tag : tags) {
            dataset.addTag(tag);
            log.debug("Added tag: {}", tag);
        }

        for (Map.Entry<String, OwnershipType> entry : owners.entrySet()) {
            dataset.addOwner(entry.getKey(), entry.getValue());
            log.debug("Added owner: {} ({})", entry.getKey(), entry.getValue());
        }

        for (String term : glossaryTerms) {
            dataset.addTerm(term);
            log.debug("Added glossary term: {}", term);
        }

        if (domain != null) {
            dataset.setDomain(domain);
            log.debug("Set domain: {}", domain);
        }

        log.info("Dataset built successfully with {} tags, {} owners, {} terms",
            tags.size(), owners.size(), glossaryTerms.size());

        return dataset;
    }
}
