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
