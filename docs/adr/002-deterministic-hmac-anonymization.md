# ADR 002: Deterministic HMAC-SHA256 Pseudonymization

## Status
Accepted

## Context
An anonymization service for test data must hide real PII while keeping cross-table and cross-service joins intact.

## Decision
Use keyed `HMAC-SHA256` (`DeterministiskAnonymiserer`) with a `noekkelVersjon` prefix to derive deterministic seeds for synthetic `+80` *fødselsnummer*, *organisasjonsnummer*, and synthetic Norwegian names/addresses.

## Consequences
* **Pros:** Identical input IDs always map to identical synthetic IDs, preserving referential integrity across services without storing a lookup table of real PII.
* **Cons:** Rotating `noekkelVersjon` changes future mappings, which is expected when refreshing test populations.
