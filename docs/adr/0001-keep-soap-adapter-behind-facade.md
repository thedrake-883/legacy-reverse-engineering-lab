# ADR 0001: Keep the Legacy SOAP Adapter Behind a Facade

## Status
Accepted

## Context
Downstream consumers depend on an internal REST endpoint that currently delegates to an undocumented legacy SOAP/XML integration. The legacy client mixes XML parsing, transport concerns, and business-specific edge cases (null handling, date formats, fault codes). Directly exposing or rewriting this integration across the codebase would spread coupling and increase the risk of unintended breaking changes.

## Decision
We will isolate the legacy SOAP client behind a dedicated **Facade / Adapter interface** (`LegacyGatewayFacade`). The REST layer will interact strictly with clean internal domain DTOs, while all XML serialization, SOAP fault translation, and legacy quirks remain encapsulated behind the facade boundary.

## Alternatives Considered
* **Direct rewrite of SOAP calls into a new client:** Rejected until undocumented edge cases and fault contracts are fully verified via characterization tests.
* **Calling the legacy SOAP client directly from controllers:** Rejected because it leaks transport/protocol details into the API layer and makes testing and future replacement harder.

## Consequences
* **Positive:** Decouples internal REST endpoints from legacy protocol details; creates a single seam for adding characterization tests, logging, and future migrations; simplifies rollback via a single implementation swap.
* **Negative / Trade-offs:** Introduces a small mapping/indirection layer (DTO ↔ XML) and requires maintaining the adapter until the legacy upstream is decommissioned.
