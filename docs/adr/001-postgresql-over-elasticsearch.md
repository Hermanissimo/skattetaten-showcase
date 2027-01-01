# ADR 001: PostgreSQL + JPA Specifications Over Elasticsearch

## Status
Accepted

## Context
Skatteetaten's production Tenor indexes synthetic test data in Elasticsearch and exposes Kibana Query Language (KQL). For a self-contained showcase deployed on a free-tier cloud budget, running an Elasticsearch cluster adds heavy memory overhead.

## Decision
Parse a safe, whitelisted KQL subset into a typed Java 21 AST (`KqlUttrykk`) and translate it into parameterized JPA `CriteriaBuilder` `Specification` queries against PostgreSQL 16.

## Consequences
* **Pros:** Zero extra infrastructure cost, strong relational foreign-key integrity (`personer` ↔ `arbeidsforhold` ↔ `organisasjoner`), and immunity to SQL injection.
* **Cons:** Full-text fuzzy scoring and arbitrary nested document aggregations are out of scope; easily added later behind `SoekTjeneste` if needed.
