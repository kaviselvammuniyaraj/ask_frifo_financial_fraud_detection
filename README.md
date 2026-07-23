# ask_frifo_financial_fraud_detection

A Spring Boot 3.x multi-module financial fraud detection pipeline composed of three services:

- transaction-ingestion-service
- fraud-detection-engine
- account-ledger-service

## Architecture

The platform ingests transaction events, evaluates fraud risk, and persists approved transactions to a ledger using Kafka, PostgreSQL, MongoDB, and Redis.

## Quick start

1. Start infrastructure:
   ```bash
   docker compose up -d
   ```
2. Build the project:
   ```bash
   mvn clean verify
   ```

## Modules

- transaction-ingestion-service: REST API for ingesting transactions and publishing to Kafka.
- fraud-detection-engine: Consumes raw transactions and routes them to approved or fraud topics.
- account-ledger-service: Consumes approved transactions and writes ledger entries to MongoDB.
