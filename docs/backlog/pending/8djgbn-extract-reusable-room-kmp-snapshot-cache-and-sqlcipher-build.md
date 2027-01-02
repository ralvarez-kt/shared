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
