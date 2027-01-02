---
title: Extract reusable Room KMP snapshot cache and SQLCipher builder helper
priority: p3
section: shared
topics:
    - kmp
    - android
related:
    - repuestos-edge-insiders#1fytnc
---
`ralvafi` (`RoomCacheStore.kt`) and `ralvagym` (`RoomStores.kt`) duplicate the Room KMP snapshot cache and SQLCipher/Keystore setup, and `repuestos-edge-insiders` is about to add a third copy in `1fytnc` step 1c. Consider a reusable helper after Insiders Phase 1 proves the shared contract.

## Progress (2027-01-02)
- Extracted the byte-identical pure-KMP `EtagCachedEntry` and `EtagCacheStore` contracts (shared by `ralvafi` and `repuestos-edge-insiders`) into `dev.ralva.shared.CacheStore.kt` (`c517074`) and tagged/pushed `v0.8.0` (`0ab549f`, CI run `53238944164`).
- Migrated both consumers (`ralvafi` `c9b616d5`, `repuestos-edge-insiders` `0e5f426d`) onto `dev.ralva.shared.EtagCacheStore` / `EtagCachedEntry`.
- Note on Room/SQLCipher builders: keep Room and SQLCipher dependencies out of pure KMP `:shared`; if extracted further, put them in a dedicated optional `:shared-room` artifact (mirroring `:shared-ktor`).

## Evaluation (2027-01-02)
- Verified real 3-way SQLCipher opener duplication (`System.loadLibrary("sqlcipher")`, `loadOrCreateKey()`, `SupportOpenHelperFactory(key.copyOf())`, `finally { key.fill(0) }`):
  - `ralvafi`: `android/app/.../LazyRalvaFiDatabase.kt` (lazy `Mutex` + `Dispatchers.IO`)
  - `ralvagym`: `android/app/.../GymGraph.kt:111-135` (lazy `Mutex` + `Dispatchers.IO`)
  - `repuestos-edge-insiders`: `android/core/database/.../RoomCacheStore.kt` (`InsidersDatabaseFactory.openEncrypted`)
- Verified 2-way `RoomOutboxStore` duplication: `ralvagym` (`RoomStores.kt`) and `repuestos-edge-insiders` (`RoomOutboxStore.kt`) share the 8-field `OutboxEntity <-> OutboxRecord` mapping, while `ralvafi` uses a richer `OutboxOp` model (`seq`, `userId`, `profileId`, `baseVersion`, temp-id remapping, coalescing).
- Deferred `:shared-room` scaffold pending an explicit decision: unlike JVM-only `:shared-ktor`, `:shared-room` needs an Android target, pinned Room/SQLCipher versions aligned across all 3 apps (plus `gradle.lockfile` updates), and an `AGENTS.md` exception allowing optional Android infrastructure artifacts.
