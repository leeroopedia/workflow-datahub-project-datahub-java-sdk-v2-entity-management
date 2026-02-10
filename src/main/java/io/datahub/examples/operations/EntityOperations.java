package io.datahub.examples.operations;

import datahub.client.v2.DataHubClientV2;
import datahub.client.v2.entity.Dataset;
import datahub.client.v2.entity.Entity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entity operations wrapping the SDK's EntityClient.
 *
 * <p>Demonstrates Steps 5 and 6 of the workflow: Upsert Entity and Read/Modify.
 * Provides convenience methods for persisting entities and performing
 * read-modify-write cycles.
 */
public class EntityOperations {

    private static final Logger log = LoggerFactory.getLogger(EntityOperations.class);

    private final DataHubClientV2 client;

    public EntityOperations(DataHubClientV2 client) {
        this.client = client;
    }

    /**
     * Persists an entity to DataHub (create or update).
     *
     * <p>Step 5: The upsert operation sends only changed aspects to the server.
     * For new entities, all builder-specified aspects are emitted as full upserts.
     * For modified entities (via add/remove methods), changes are sent as patches.
     *
     * @param entity the entity to upsert
     * @param <T>    the entity type
     */
    public <T extends Entity> void upsert(T entity) {
        log.info("Upserting entity: {}", entity.getUrn());
        client.entities().upsert(entity);
        log.info("Entity upserted successfully: {}", entity.getUrn());
    }

    /**
     * Fetches a Dataset from DataHub by its URN.
     *
     * <p>Step 6 (part 1): The returned entity is read-only. Aspects not included
     * in the default set are loaded lazily on first access.
     *
     * @param urn the dataset URN
     * @return the fetched Dataset (read-only)
     */
    public Dataset getDataset(String urn) {
        log.info("Fetching dataset: {}", urn);
        Dataset dataset = client.entities().get(urn, Dataset.class);
        log.info("Dataset fetched: {} (read-only)", urn);
        return dataset;
    }

    /**
     * Fetches a Dataset and returns a mutable copy for modification.
     *
     * <p>Step 6 (part 2): The mutable copy shares the aspect cache with the
     * original but tracks mutations independently. After modifying, call
     * {@link #upsert(Entity)} to persist changes.
     *
     * @param urn the dataset URN
     * @return a mutable copy of the fetched Dataset
     */
    public Dataset getDatasetForModification(String urn) {
        Dataset readOnly = getDataset(urn);
        Dataset mutable = readOnly.mutable();
        log.info("Created mutable copy of dataset: {}", urn);
        return mutable;
    }

    /**
     * Tests the connection to DataHub.
     *
     * @return true if the connection is healthy
     */
    public boolean testConnection() {
        try {
            client.testConnection();
            log.info("DataHub connection test passed");
            return true;
        } catch (Exception e) {
            log.error("DataHub connection test failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Returns the underlying DataHubClientV2 instance.
     */
    public DataHubClientV2 getClient() {
        return client;
    }
}
