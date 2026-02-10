# DataHub Java SDK V2 - Entity Management

> Type-safe metadata entity management using the DataHub Java SDK V2 with fluent builders, patch-based updates, and lazy loading.

## Overview

### What is this?

A collection of working Java examples that demonstrate how to programmatically create, read, update, and manage metadata entities in [DataHub](https://datahubproject.io/) using the modern Java SDK V2. The SDK provides compile-time type safety through fluent builder patterns, efficient patch-based updates via JSON Patch (RFC 6902), and lazy loading with aspect caching.

### Why use this?

Managing metadata at scale requires automation. Instead of manually tagging datasets and assigning ownership through the DataHub UI, the Java SDK V2 lets you integrate metadata management directly into your Java applications, CI/CD pipelines, and data platform tooling. The SDK handles the complexity of URN construction, aspect serialization, and efficient patch operations so you can focus on your metadata strategy.

### When to use this?

Use the Java SDK V2 when you need to:

- Emit metadata from Java-based data pipelines or orchestrators
- Build custom integrations that programmatically manage DataHub entities
- Automate governance workflows (tagging, ownership assignment, domain classification)
- Synchronize metadata between DataHub and other systems

**Example use cases:**

- CI/CD pipeline that registers new datasets when schema migrations run
- Data quality framework that tags datasets based on validation results
- Governance automation that assigns owners based on team routing rules
- Platform service that syncs business glossary terms from an external catalog

---

## Quick Start

### Prerequisites

- Java 11 or later
- A running DataHub instance (local or remote)
- Gradle 8.x (wrapper included)

### Installation

```bash
git clone https://github.com/leeroopedia/workflow-datahub-project-datahub-java-sdk-v2-entity-management.git
cd workflow-datahub-project-datahub-java-sdk-v2-entity-management
```

### Basic Usage

```bash
# Run the quick start example against a local DataHub instance
./gradlew runQuickStart

# Run against a remote instance with authentication
./gradlew runQuickStart -Ddatahub.server=https://datahub.example.com -Ddatahub.token=YOUR_TOKEN

# Or use environment variables
export DATAHUB_GMS_URL=https://datahub.example.com
export DATAHUB_GMS_TOKEN=YOUR_TOKEN
./gradlew runQuickStart
```

---

## Project Structure

```
workflow-datahub-project-datahub-java-sdk-v2-entity-management/
├── README.md
├── build.gradle                          # Gradle build with SDK dependency
├── settings.gradle
├── gradlew / gradlew.bat                 # Gradle wrapper
├── config/
│   └── application.yaml                  # Connection and example configuration
├── src/
│   ├── main/
│   │   ├── java/io/datahub/examples/
│   │   │   ├── QuickStartExample.java    # Minimal working example
│   │   │   ├── EntityCrudExample.java    # Full CRUD lifecycle
│   │   │   ├── MetadataEnrichmentExample.java  # Batch dataset creation
│   │   │   ├── ReadModifyExample.java    # Read-modify-write pattern
│   │   │   ├── config/
│   │   │   │   └── DataHubConnectionConfig.java  # Configuration resolution
│   │   │   ├── entity/
│   │   │   │   └── DatasetBuilder.java   # Dataset construction helper
│   │   │   ├── operations/
│   │   │   │   └── EntityOperations.java # CRUD operation wrappers
│   │   │   └── util/
│   │   │       └── ClientFactory.java    # Client initialization
│   │   └── resources/
│   │       └── logback.xml               # Logging configuration
│   └── test/
│       └── java/io/datahub/examples/
│           ├── DataHubConnectionConfigTest.java
│           └── DatasetBuilderTest.java
├── scripts/
│   └── run-example.sh                    # Shell runner for examples
└── .gitignore
```

**Why this structure?** The project follows standard Gradle/Java conventions with source code organized by responsibility:

- **`config/`** — Externalized configuration (connection settings, defaults)
- **`entity/`** — Entity construction helpers wrapping the SDK builder API
- **`operations/`** — CRUD operation wrappers for common patterns
- **`util/`** — Infrastructure utilities (client factory)
- **Root examples** — Standalone entry points that compose the above layers

---

## Configuration

Connection parameters are resolved from three sources (highest precedence first):

| Source | Server URL | Auth Token |
|--------|-----------|------------|
| System property | `-Ddatahub.server=...` | `-Ddatahub.token=...` |
| Environment variable | `DATAHUB_GMS_URL` | `DATAHUB_GMS_TOKEN` |
| Default | `http://localhost:8080` | *(none)* |

### Key Parameters

| Parameter | Description | Default |
|-----------|-------------|---------|
| `datahub.server` | DataHub GMS REST endpoint URL | `http://localhost:8080` |
| `datahub.token` | Personal Access Token for authentication | *(empty)* |
| `datahub.timeout_ms` | HTTP request timeout in milliseconds | `10000` |
| `datahub.max_retries` | Maximum retries on transient failures | `3` |

---

## Detailed Usage

### Workflow Steps

The SDK V2 workflow follows six steps, each demonstrated in the examples:

#### Step 1: Add SDK Dependency

Add to your `build.gradle`:

```groovy
dependencies {
    implementation 'io.acryl:datahub-client:0.14.1'
}
```

Or Maven `pom.xml`:

```xml
<dependency>
    <groupId>io.acryl</groupId>
    <artifactId>datahub-client</artifactId>
    <version>0.14.1</version>
</dependency>
```

#### Step 2: Initialize Client

```java
DataHubClientV2 client = DataHubClientV2.builder()
    .server("http://localhost:8080")
    .token("your-personal-access-token")   // optional for local dev
    .timeoutMs(10_000)
    .maxRetries(3)
    .build();
```

The client is thread-safe and should be reused. Close it when done:

```java
try (DataHubClientV2 client = DataHubClientV2.builder()...build()) {
    // use client
}
```

#### Step 3: Build Entity

```java
Dataset dataset = Dataset.builder()
    .platform("snowflake")
    .name("analytics.public.customers")
    .env("PROD")                           // default is "PROD"
    .description("Customer master data")
    .customProperties(Map.of("team", "data-eng"))
    .build();
```

The builder constructs the entity URN automatically:
`urn:li:dataset:(urn:li:dataPlatform:snowflake,analytics.public.customers,PROD)`

#### Step 4: Add Metadata

```java
// Tags for classification
dataset.addTag("pii");
dataset.addTag("production");

// Owners for accountability
dataset.addOwner("urn:li:corpuser:alice", OwnershipType.TECHNICAL_OWNER);
dataset.addOwner("urn:li:corpGroup:data-eng", OwnershipType.DATA_STEWARD);

// Glossary terms for business vocabulary
dataset.addTerm("urn:li:glossaryTerm:CustomerData");

// Domain for organizational grouping
dataset.setDomain("urn:li:domain:ecommerce");

// Custom properties for arbitrary key-value metadata
dataset.addCustomProperty("sla", "tier-1");
```

Mutations accumulate locally until you call upsert.

#### Step 5: Upsert Entity

```java
client.entities().upsert(dataset);
```

For new entities, all aspects are emitted as full upserts. For modified entities, only changes are sent as efficient JSON Patch operations.

#### Step 6: Read and Modify

```java
// Fetch (returns read-only entity)
Dataset fetched = client.entities().get(urn, Dataset.class);

// Create mutable copy
Dataset mutable = fetched.mutable();

// Apply changes
mutable.addTag("verified");
mutable.addOwner("urn:li:corpuser:reviewer", OwnershipType.DATA_STEWARD);

// Persist changes (patches only)
client.entities().upsert(mutable);
```

### Running the Examples

| Command | Description |
|---------|-------------|
| `./gradlew runQuickStart` | Minimal example: create one dataset with metadata |
| `./gradlew runEntityCrud` | Full CRUD lifecycle with all six steps |
| `./gradlew runMetadataEnrichment` | Batch creation of a multi-layer data warehouse |
| `./gradlew runReadModify` | Read-modify-write pattern for existing entities |

Pass connection parameters to any example:

```bash
./gradlew runEntityCrud \
    -Ddatahub.server=https://datahub.example.com \
    -Ddatahub.token=YOUR_TOKEN
```

Or use the shell script:

```bash
./scripts/run-example.sh crud --server https://datahub.example.com --token YOUR_TOKEN
```

---

## Development

### Building

```bash
./gradlew build
```

### Running Tests

```bash
./gradlew test
```

### Adding to Your Project

To use these patterns in your own project, add the DataHub client dependency to your build file (Step 1) and adapt the example code to your use case. The `ClientFactory`, `DatasetBuilder`, and `EntityOperations` classes can be copied directly into your project.

---

## References

- [DataHub Java SDK V2 Guide](https://docs.datahub.com/docs/metadata-integration/java/as-a-library-v2) — Official documentation
- [DataHub GitHub Repository](https://github.com/datahub-project/datahub) — Source code
- [DataHub SDK V2 Source](https://github.com/datahub-project/datahub/tree/master/metadata-integration/java/datahub-client/src/main/java/datahub/client/v2) — SDK implementation
- [DataHub Demo](https://demo.datahub.com/) — Live demo environment

---

## License

This project is provided as example code for educational purposes. The DataHub Java SDK (`io.acryl:datahub-client`) is licensed under the [Apache License 2.0](https://github.com/datahub-project/datahub/blob/master/LICENSE).
