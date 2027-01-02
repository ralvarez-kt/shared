---
title: Centralize android/scripts/check-kmp-boundaries.sh and android/.editorconfig
priority: p2
section: shared
topics:
    - android
    - kmp
    - reuse
---
114-repo duplication audit 2027-01-01 found across Android repos (`ralvafi`, `ralvagym`, `repuestos-edge-insiders`):

- `android/scripts/check-kmp-boundaries.sh`: 3 copies, 3 drifted variants
- `android/.editorconfig`: 3 exact copies

Move boundary checks into a shared Gradle convention plugin / task or one shared script in `ralvarez-kt/shared`.

## Progress (2027-01-01)
- Added canonical [check-kmp-boundaries.sh](../../../scripts/check-kmp-boundaries.sh) (union of `insiders` and `ralvafi` rules, optional `--ban-material-icons` flag, accepts `[repo_android_root]`) and [config/android/.editorconfig](../../../config/android/.editorconfig).
- Remaining: switch consumer repos (`ralvafi`, `ralvagym`, `repuestos-edge-insiders`) to invoke the shared script/config once released or via convention plugin.
