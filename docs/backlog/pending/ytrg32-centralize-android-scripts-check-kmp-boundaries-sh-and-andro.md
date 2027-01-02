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
- Remaining: optional CI/convention-plugin distribution of `check-kmp-boundaries.sh` and `config/android/.editorconfig`.
- Hardened [check-kmp-boundaries.sh](../../../scripts/check-kmp-boundaries.sh) (`--help`, reject unknown flags, reject extra positional args, verify target dir exists), added [test-check-kmp-boundaries.sh](../../../scripts/test-check-kmp-boundaries.sh) covering all forbidden import families, `androidx.room` allowlist, `--ban-material-icons`, and `config/android/.editorconfig` parity with root `.editorconfig`, and wired `tooling:check` into `Taskfile.yml` and `.github/workflows/ci.yml`.
- Read-only check confirmed `ralvafi`, `ralvagym`, and `repuestos-edge-insiders` already have byte-identical `android/.editorconfig` and delegate `check-kmp-boundaries.sh` here. Note: `ralvafi`'s local CI fallback regex already includes `Base64|SecureRandom|javax.crypto` (only its stderr message omits them).
