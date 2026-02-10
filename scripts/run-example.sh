#!/usr/bin/env bash
#
# Run DataHub Java SDK V2 examples.
#
# Usage:
#   ./scripts/run-example.sh quickstart
#   ./scripts/run-example.sh crud --server http://datahub:8080 --token YOUR_TOKEN
#   ./scripts/run-example.sh enrich
#   ./scripts/run-example.sh read-modify
#
set -euo pipefail

EXAMPLE="${1:-quickstart}"
shift || true

# Parse optional flags
SERVER=""
TOKEN=""
while [[ $# -gt 0 ]]; do
    case "$1" in
        --server) SERVER="$2"; shift 2 ;;
        --token)  TOKEN="$2";  shift 2 ;;
        *)        echo "Unknown option: $1"; exit 1 ;;
    esac
done

# Build system property arguments
SYS_PROPS=""
if [[ -n "$SERVER" ]]; then
    SYS_PROPS="$SYS_PROPS -Ddatahub.server=$SERVER"
fi
if [[ -n "$TOKEN" ]]; then
    SYS_PROPS="$SYS_PROPS -Ddatahub.token=$TOKEN"
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

case "$EXAMPLE" in
    quickstart)
        echo "Running Quick Start example..."
        "$PROJECT_DIR/gradlew" -p "$PROJECT_DIR" runQuickStart $SYS_PROPS
        ;;
    crud)
        echo "Running Entity CRUD example..."
        "$PROJECT_DIR/gradlew" -p "$PROJECT_DIR" runEntityCrud $SYS_PROPS
        ;;
    enrich)
        echo "Running Metadata Enrichment example..."
        "$PROJECT_DIR/gradlew" -p "$PROJECT_DIR" runMetadataEnrichment $SYS_PROPS
        ;;
    read-modify)
        echo "Running Read-Modify-Write example..."
        "$PROJECT_DIR/gradlew" -p "$PROJECT_DIR" runReadModify $SYS_PROPS
        ;;
    *)
        echo "Unknown example: $EXAMPLE"
        echo "Available: quickstart, crud, enrich, read-modify"
        exit 1
        ;;
esac
