---
title: Extract Android storage primitives and generic outbox sync
priority: p2
section: shared
topics:
    - shared
---
Extract Android Keystore/DataStore primitives and the generic offline outbox contracts/syncer from ralvagym and ralvafi into a shared KMP/Android artifact.

Progress 2026-12-22: ServerUrl, RalvaFormat and ProblemParser improvements landed (`g2tajz`). Remaining: Android Keystore/DataStore artifact and generic outbox/sync extraction.


Progress 2026-12-22: Android storage primitives landed in `dev.ralva:shared:0.3.0` (`KeystoreCipher`, `DatabaseKeyStore`, `DataStoreStorage`) and both apps migrated; remaining is the generic outbox/syncer extraction.


Landed 2026-12-22: Android storage (`0.3.0`) and generic outbox/syncer (`0.4.0`) are both published; close this item.
