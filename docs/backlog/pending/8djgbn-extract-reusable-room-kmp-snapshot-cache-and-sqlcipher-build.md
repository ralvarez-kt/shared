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
