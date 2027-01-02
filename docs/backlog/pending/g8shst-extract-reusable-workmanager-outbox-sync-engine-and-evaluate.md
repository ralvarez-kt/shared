---
title: Extract reusable WorkManager outbox sync engine and evaluate shared Coil 3 + ThumbHash media cache module
priority: p2
section: shared
topics:
    - outbox
    - sync
    - media
related:
    - shared#8djgbn
---
Pair with `8djgbn` so `ralvafi`, `repuestos-edge-insiders`, and `ralvagym` share one outbox sync worker/engine, and prepare a Coil 3 + Ktor two-tier cache helper once a second consumer joins `ralvamedia`.

## Progress (2027-01-02)
- Extracted reusable KMP-safe outbox worker primitives into `src/commonMain/kotlin/dev/ralva/shared/OutboxSyncWork.kt`:
  - `OutboxWorkOutcome` (`SUCCESS`, `RETRY`), `OutboxWorkConflictPolicy` (`KEEP`, `REPLACE`, `APPEND_OR_REPLACE`), `OutboxWorkConfig` (validated non-blank name, positive backoff, default `OutboxSyncDefaults.INITIAL_BACKOFF_SECONDS = 30L`, optional unmetered network), `OutboxWorkScheduler`, `OutboxWorkHandler`, `OutboxSyncReport.toOutboxWorkOutcome()`, `OutboxSyncer.asWorkHandler()`, and `OutboxWorkBridge`.
- Extracted Android WorkManager adapter into `src/androidMain/kotlin/dev/ralva/shared/OutboxWorkManager.kt` (`androidx.work:work-runtime-ktx:2.10.5`, matching all 3 apps):
  - `OutboxWorkOutcome.toWorkResult()`, `OutboxWorkConflictPolicy.toExistingWorkPolicy()`, `OutboxSyncWorker`, and `WorkManagerOutboxScheduler`.
- Added JVM unit tests in `src/jvmTest/kotlin/dev/ralva/shared/OutboxSyncWorkTest.kt` covering config defaults/validation, report mapping, `OutboxSyncer.asWorkHandler()`, bridge lifecycle, `CancellationException` propagation, and handler capture safety.
- Not yet tested on Android host: `androidx.work:work-testing` is not cached offline and `:shared` has no `androidHostTest` source set yet. Note `AGENTS.md` still lists WorkManager under app-only infrastructure; align it alongside `8djgbn` if optional Android artifacts are standardized.

## Coil 3 + ThumbHash Evaluation (2027-01-02)
- Offline cache check (`~/.gradle/caches/modules-2/files-2.1`):
  - `io.coil-kt.coil3` (`coil`, `coil-compose`, `coil-core`, `coil-network-ktor3`, Android variants) IS cached at `3.4.0` and `3.7.0`.
  - No `thumbhash` Maven artifact is cached offline (`repuestos-edge-insiders` implements a pure-Kotlin `ThumbHashDecoder` in `android/core/designsystem/.../ThumbHash.kt`).
- Consumer check across the 3 Android apps:
  - Only `repuestos-edge-insiders` uses Coil 3 (`3.4.0`), ThumbHash, or `ralvamedia` (`MediaPrefetchWorker`, `ThumbHash.kt`).
  - `ralvafi` and `ralvagym` have zero references to Coil, ThumbHash, or `ralvamedia`.
- Decision: **defer** extracting a shared Coil 3 + ThumbHash media cache module until a second consumer joins `ralvamedia` (per `AGENTS.md` rule to extract only when a second consumer needs it). When that happens, evaluate a dedicated `:shared-media` artifact with pure-Kotlin `ThumbHashDecoder` in `commonMain` and Coil 3 + Ktor helpers behind it.
