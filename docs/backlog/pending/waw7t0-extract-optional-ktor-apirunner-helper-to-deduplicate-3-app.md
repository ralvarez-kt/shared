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
