---
title: Add Android/desktop/iOS KMP targets when a consumer needs them
priority: p3
section: shared
topics:
    - kmp
    - android
    - desktop
    - ios
---
The build currently declares only the `jvm` target. Add source sets and publication wiring (`shared-android`, desktop, iOS) only when a consumer needs them; keep `commonMain` platform-free and put platform edges behind ports.


Progress 2026-12-22: the `android` KMP target landed in `574c7c2` (shared 0.3.0, Android storage primitives); desktop/iOS targets remain unneeded.


Deferred by owner 2026-12-23: desktop/iOS targets are not needed now; revisit when a consumer requires them.
