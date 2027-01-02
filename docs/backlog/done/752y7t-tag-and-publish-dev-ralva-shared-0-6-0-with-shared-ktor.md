---
title: Tag and publish dev.ralva:shared 0.6.0 with shared-ktor
priority: p2
section: shared
topics:
    - release
    - ktor
related:
    - ralvafi#7tga9e
    - ralvagym#h0g2sd
---
After the `v0.5.0` tag (2026-12-25), `main` contains the unpublished `:shared-ktor` module (`ApiRunner` with `execute` and 412 handling, tests, commits `70d8a4a`, `49dad7a`, `ca5103b`) plus post-release fixes (ProblemJson serialization, loud keystore decrypt failure, androidMain lint). `ralvafi` already imports `dev.ralva:shared.ktor.ApiRunner`, so its clean builds only pass through the sibling composite checkout.

Release `0.6.0`: bump `version` in `build.gradle.kts`, add the `0.6.0` CHANGELOG section (shared-ktor + fixes), run `task check`, then owner approves push, tag `v0.6.0`, and GitHub Packages publish. Close when `dev.ralva:shared-ktor:0.6.0` resolves from GitHub Packages and the consumer bumps track it.

Progress 2026-12-31: release prep done — `version` bumped to `0.6.0` in `build.gradle.kts` and the `## [0.6.0] - 2026-12-31` CHANGELOG section added (`:shared-ktor` `ApiRunner`/`execute`/412 plus the post-0.5.0 fixes). Remaining: run `task check`, owner approves push, tag `v0.6.0`, GitHub Packages publish, and consumer bumps. Do not close yet.

## Done (2027-01-01)
- Tagged and pushed signed `v0.6.0` on `0dbb28a`; CI run `53229971092` passed (`check` + `publish` green).
- Both `ralvafi` (`7dad6134`) and `repuestos-edge-insiders` (`26649bda`/`bc5f3391`) bumped `ralvaShared = "0.6.0"` and adopted `dev.ralva:shared-ktor:0.6.0`.
