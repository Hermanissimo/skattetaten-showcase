# ADR 003: WireMock for Cross-Domain Value-Chain Testing

## Status
Accepted

## Context
Testing a 3-hop microservice flow (`Folkeregister` → `Enhetsregister` → `Skatteberegning`) by deploying 3 extra Spring Boot services in CI slows builds and increases flakiness.

## Decision
Isolate downstream HTTP contracts in `verdikjede-tester` using 3 independent `WireMockExtension` servers alongside a real PostgreSQL Testcontainer, while providing a `demo-nedstroems` profile for live browser demos.

## Consequences
* **Pros:** Fast, deterministic E2E tests covering happy paths, `INAKTIV` short-circuits, `503` outages, and `X-Correlation-ID` propagation.
* **Cons:** Requires keeping WireMock stubs aligned with downstream API contracts.
