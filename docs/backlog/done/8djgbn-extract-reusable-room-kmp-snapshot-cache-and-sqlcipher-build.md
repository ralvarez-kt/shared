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

## Extraction (2027-01-02)
- Added optional `:shared-room` subproject (`dev.ralva:shared-room`, keeping Room/SQLCipher out of root `:shared` and leaving root `gradle.lockfile` unchanged) pinned to the exact versions shared across all 3 apps (`room = "2.8.5"`, `sqlcipher = "4.22.0"`, `sqlite = "2.7.0"`):
  - `shared-room/src/commonMain/kotlin/dev/ralva/shared/room/SnapshotCacheStore.kt`: `SnapshotCacheRecord`, `SnapshotCacheDao`, and lazy `SnapshotCacheStore` implementing `EtagCacheStore`.
  - `shared-room/src/commonMain/kotlin/dev/ralva/shared/room/LazyDatabaseOpener.kt`: `LazyDatabaseOpener<T>` (`@Volatile` + `Mutex` + dispatcher) and `withZeroedDatabaseKeyCopy`.
  - `shared-room/src/androidMain/kotlin/dev/ralva/shared/room/SqlCipherDatabaseBuilder.kt`: `openEncryptedRoomDatabase` and `lazyEncryptedRoomDatabase`.
- Added JVM unit tests in `shared-room/src/jvmTest/kotlin/dev/ralva/shared/room/{SnapshotCacheStoreTest,LazyDatabaseOpenerTest}.kt`.
- Note: update `AGENTS.md` when standardizing optional Android infrastructure artifacts; Room/SQLCipher consumer migrations remain in app repos (`ralvafi`, `ralvagym`, `repuestos-edge-insiders`).

**2027-01-02 done:** Added `:shared-room` module (`SnapshotCacheStore`, `LazyDatabaseOpener`, `SqlCipherDatabaseBuilder`) with JVM unit tests. `./gradlew check --offline --no-daemon` (48 tasks) and `test-check-kmp-boundaries.sh` pass.
