# ADR-001: Use a modular monolith

## Decision

Build the application as a modular monolith with clean architectural boundaries.

## Rationale

The application is a portfolio project with a focused product scope. A modular monolith is simpler to run and test than distributed services while preserving a straightforward future extraction path for independently evolving concerns such as AI integration.
