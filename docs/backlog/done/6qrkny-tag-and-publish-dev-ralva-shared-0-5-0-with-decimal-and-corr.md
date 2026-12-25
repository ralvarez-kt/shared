---
title: Tag and publish dev.ralva:shared 0.5.0 with Decimal and correlation_id
priority: p2
section: shared
topics:
    - release
    - kmp
related:
    - repuestos-edge-insiders#0vp34y
---
Commit `b55bcb1` is local and unpushed. It adds KMP-safe exact `Decimal` (for `NUMERIC(20,8)` rates/costs), shared `HttpStatus` and `ProblemFields` constants in `ProtocolDefaults.kt`, and `correlation_id` parsing in `ProblemParser`.

1. Bump `version` in `build.gradle.kts` (`0.4.0` -> `0.5.0`).
2. Update `CHANGELOG.md` and run `./gradlew ktlintFormat check`.
3. Owner approves push, tag `v0.5.0`, and GitHub Packages publish.
