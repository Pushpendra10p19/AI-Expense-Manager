# Architecture

## Style

The system is a modular monolith with a clean layered structure:

```text
presentation → application → domain ← infrastructure
```

The `domain` layer contains the core model, value objects, policies, exceptions, and repository interfaces. The `infrastructure` layer supplies JDBC, MySQL, Gemini, configuration, logging, and security implementations. No business logic is created in Milestone 1.

## Deferred Phase 2 modules

- Receipt management
- Recurring transactions
