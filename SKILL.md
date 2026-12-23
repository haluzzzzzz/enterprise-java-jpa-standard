---
name: enterprise-java-jpa-standard
description: "Use for Java Spring Data JPA features, fixes, refactoring and reviews involving repositories, JPQL, aggregation, pagination or transactions. Skip unrelated Java and JDBC-only tasks."
---

# Spring Data JPA

- Inspect the target module, mappings, callers and tests. Preserve contracts and local conventions. Keep reviews read-only.
- Load only relevant guides: [design](references/design.md), [queries](references/queries.md), [aggregation](references/aggregation.md), [writes](references/writes.md).
- For new layered modules use Controller → Service → ServiceImpl → Repository. Name business actions in English. Use concise Chinese comments for non-obvious intent and boundaries.
- Reuse CRUD. Use explicit JPQL @Query with named parameters for fixed business queries. Explain exceptions. Aggregate in the database with typed projections.
- Enforce trusted scope in reads, counts and writes. Fail closed on empty access. Avoid per-row queries, redundant abstractions and unrelated changes.
- Verify with [counterexamples](references/verification.md). Fix regressions and rerun. Report evidence and gaps. Never claim untested behavior.
