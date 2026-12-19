---
title: Extract shared primitives from ralvafi and publish dev.ralva:shared 0.1.0
priority: p2
section: shared
topics:
    - kotlin
    - kmp
    - shared
    - publishing
---
Moved the pure KMP `commonMain` primitives and JVM tests out of ralvafi's `android/shared` module into `ralvarez-kt/shared` and published `dev.ralva:shared:0.1.0`.

Done 2026-12-19:
- Published `dev.ralva:shared:0.1.0` (`shared` and `shared-jvm`) to GitHub Packages; tag `v0.1.0`.
- ralvafi consumes it via `libs.ralva.shared` with a composite `includeBuild` for local dev; `android/shared` removed.
- Added rsk project skills/pins, Taskfile, mise pins, Gradle dependency locking, Renovate, osv-scanner + Trivy scans, and CI/CD publish on `v*` tags.
