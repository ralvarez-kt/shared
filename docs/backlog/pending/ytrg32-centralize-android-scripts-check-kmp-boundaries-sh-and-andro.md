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

## Progress (2027-01-02)
- Switched all three consumer repos to delegate `android/scripts/check-kmp-boundaries.sh` to the canonical shared script (with local fallback rules kept for CI checkouts without the sibling repo):
  - `ralvafi` `90ded00d`
  - `repuestos-edge-insiders` `d8585706` (`--ban-material-icons`)
  - `ralvagym` `2a505c3`
- Verified all three scripts pass cleanly. Verified all three consumer `android/.editorconfig` files are byte-identical to `config/android/.editorconfig`.
- Documented both canonical artifacts in `README.md` (`Shared Android tooling`).
- Remaining: optional CI/convention-plugin distribution of `check-kmp-boundaries.sh` and `config/android/.editorconfig` (note: `ralvafi`'s local CI fallback regex omits `Base64|SecureRandom|javax.crypto`).
