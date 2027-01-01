# ADR 004: Thin Stateless MCP Layer & Azure Scale-to-Zero

## Status
Accepted

## Context
Exposing Mini-Tenor to developer tools via MCP should not duplicate business logic or require sticky sessions on Azure Container Apps (`minReplicas: 0`, `maxReplicas: 2`).

## Decision
Use Spring AI `STATELESS` Streamable HTTP on `/mcp` inside `mini-tenor-api` (non-mutating tools only) and a thin `stdio` wrapper in `mini-tenor-mcp`.

## Consequences
* **Pros:** Zero extra cloud container cost, horizontal scaling without sticky sessions, and 100% reuse of REST service logic.
* **Cons:** Production deployments should front `/mcp` with OAuth/Maskinporten authentication.
