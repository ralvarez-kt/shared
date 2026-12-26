---
title: Extract optional Ktor ApiRunner helper to deduplicate 3 app copies
priority: p3
section: shared
topics:
    - kmp
    - ktor
related:
    - repuestos-edge-insiders#0vp34y
---
`ralvafi`, `ralvagym`, and `repuestos-edge-insiders` each carry their own `ApiRunner.kt` wrapping Ktor calls into `AppResult`/`ProblemParser` with cancellation rethrow and `Retry-After` handling. Consider an optional `shared-ktor` module/artifact so `shared` core stays Ktor-free.

Done (2026-12-26): Added optional `:shared-ktor` subproject (keeping root
`shared` Ktor-free) providing `dev.ralva.shared.ktor.ApiRunner` (`call` and
`callUnit` over Ktor `HttpResponse`, `CancellationException` rethrow,
`Retry-After` forwarding, `ProblemParser` mapping, and transport/serialization
error conversion) with Ktor `MockEngine` unit tests in `ApiRunnerTest.kt`.
Verified `./gradlew check --offline` (compile, ktlint, detekt, and tests all
green).
