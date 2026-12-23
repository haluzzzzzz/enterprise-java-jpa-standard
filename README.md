# Enterprise Java JPA Standard

[中文说明](README.zh-CN.md) · [MIT](LICENSE) · [Changes](CHANGELOG.md)

A Codex skill for writing and reviewing Spring Data JPA code. It keeps the core instructions short and loads Chinese design notes only when needed. Java examples use English names and Chinese comments.

## Install

Copy this directory to `~/.agents/skills/enterprise-java-jpa-standard` or your project's `.agents/skills/enterprise-java-jpa-standard`. Keep SKILL.md at its root. Back up any older copy first. Start a new session and try:

> $enterprise-java-jpa-standard Review my paginated order summary. Check scope, duplicate joins and group counts. Do not edit files.

## Explore

- [Controller](examples/metrics/sample/controller/MetricController.java) → [contract](examples/metrics/sample/service/MetricService.java) → [service](examples/metrics/sample/service/impl/MetricServiceImpl.java) → [repository](examples/metrics/sample/repository/ReadingRepository.java)
- [Query decisions](references/queries.md) and [grouped totals](references/aggregation.md)
- [Behavior evaluation](tests/scenarios.md) for independent comparisons

## Verify

From the repository root with JDK 17, Python 3.10+ and Maven:

```sh
python3 scripts/check.py
python3 tests/architecture.py
mvn -B -f tests/region/pom.xml dependency:build-classpath -Dmdep.outputFile=deps.txt
python3 scripts/verify.py "$(cat tests/region/deps.txt)" --h2
```

Use `java scripts/ArchitectureCheck.java path/to/src/main/java` for a separate source tree. The parser flags controller fields typed as repositories, field injection and calls on repo/repository-suffixed receivers inside explicit loops. These naming heuristics can miss aliases, streams and indirect calls.

The region test replays Hibernate-generated SQL in SQLite. The optional H2 test uses a Spring Data repository proxy. Neither establishes production database compatibility or measures changes in model performance.
