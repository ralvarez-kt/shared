# Changelog

All notable changes to this project are documented in this file. The format
follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the
project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.8.0] - 2027-01-01

### Added

- `EtagCachedEntry` and `EtagCacheStore` pure-KMP contracts in `CacheStore.kt` for conditional GET (`If-None-Match` / `304 Not Modified`) caching across `ralvafi` and `repuestos-edge-insiders` (`8djgbn`).

## [0.7.1] - 2027-01-01

### Fixed

- Added `maven-publish` and GitHub Packages repository configuration to `:shared-ktor` so `dev.ralva:shared-ktor` publishes alongside `dev.ralva:shared` on tag releases.

## [0.7.0] - 2027-01-01

### Added

- `DisplayHelpers`: locale-generic KMP display helpers (`displayCurrency`, `currencySymbol`, `formatAvatarInitials`, `humanizeLabel`, `countLabel`).
- Canonical `scripts/check-kmp-boundaries.sh` (with optional `--ban-material-icons` flag) and `config/android/.editorconfig` for consumer repos.

## [0.6.0] - 2026-12-31

### Added

- `:shared-ktor` module (`dev.ralva:shared-ktor`): optional Ktor `ApiRunner` that wraps Ktor calls into `AppResult` via `ProblemParser`, rethrows `CancellationException` and forwards `Retry-After`, keeping the core `shared` module Ktor-free.
- Generic `ApiRunner.execute`: one error, cancellation and retry-after mapping path shared by any response wrapper (plain Ktor `HttpResponse` or generated OpenAPI wrappers).
- `HttpStatus.PRECONDITION_FAILED` (412) and JVM expect/actual DNS error mapping (`PlatformError`).
- MIT `LICENSE` file.

### Changed

- The build lints `androidMain` and fails on warnings.

### Fixed

- `ProblemJson` serialization flags aligned with `IdentityJson`: `coerceInputValues` enabled, default and explicit-null fields omitted.
- `KeystoreCipher` and `DatabaseKeyStore` fail loudly on decrypt errors (`KeystoreDecryptionException`) instead of returning null or silently minting a new key; randomized encryption is required.

## [0.5.0] - 2026-12-25

### Added

- KMP-safe exact arbitrary-precision `Decimal` backed by normalized base-10 digits (for `NUMERIC(20,8)` rates, unit costs, and frozen USD amounts).
- Shared `HttpStatus` and `ProblemFields` constants in `ProtocolDefaults.kt`.
- `correlation_id` parsing in `ProblemParser`.

## [0.4.0] - 2026-12-22

### Added

- Generic offline outbox contracts and `OutboxSyncer` (`OutboxRecord`, `OutboxStore`, `OutboxPushOutcome`, `OutboxPusher`, `OutboxSyncReport`) with retry/rejection semantics and tests.

## [0.3.0] - 2026-12-22

### Added

- Android target and storage primitives: `KeystoreCipher`, `DatabaseKeyStore` and DataStore-backed `KeyValueStorage` (`DataStoreStorage` / `asKeyValueStorage`).

## [0.2.0] - 2026-12-22

### Added

- `ServerUrl` / `ServerUrlResult`: pure self-hosted server URL normaliser (defaults HTTPS, rejects `http://` unless cleartext is allowed, lowercases scheme/host, drops query/fragment/trailing slashes, keeps port and path prefix, validates hostname/IPv6/port).
- `RalvaFormat`: generic es-ES display formatting (`number`, `thousands`, `durationHm`, `ago`) shared with the Android clients.
- `AppError.NotFound` (HTTP 404) and `ProblemParser` support for 422 responses and RFC 9457 pointer-array `errors` in addition to object maps.
- rsk project setup (`.rsk/`): kotlin-architect, android-architect, repo-tooling-architect,
  ci-cd-architect, test-designer, logic-cleaner, docs-architect, commit-author, token-economy,
  adhd-mode, comment-hygiene, rsk-guide, guardrail-builder and blast-radius-reviewer, with
  auto-loaded pins for rsk-guide, kotlin-architect, repo-tooling-architect, docs-architect,
  commit-author, token-economy, adhd-mode, comment-hygiene and test-designer.
- `Taskfile.yml` (build, check, lint, test, deps:lock, publish, publish:local, scan:deps,
  scan:fs, scan:secrets, scan, ci:local), `mise.toml` pins (Java 21, Task, Trivy, osv-scanner,
  act, rsk, rbg), `renovate.json` and Gradle dependency locking (`gradle.lockfile`).
- CI/CD in `.github/workflows/ci.yml`: check on tags/manual dispatch, osv-scanner dependency scan
  daily/manual dispatch, and GitHub Packages publish on matching `vX.Y.Z` tags.
- Backlog workflow: `ralvabacklog` skill installed and pinned, `rbg mcp --read-only` registered in
  `.mcp.json`, `opencode.json` and `.agents/mcp_config.json`, `docs/README.md` + templates added, and
  initial items recorded (`cg1cb6` done, `7yjzpe` pending KMP targets).
- Corrected GitHub org references to `ralvarez-kt`.

## [0.1.0] - 2026-12-19

### Added

- Extracted the initial `dev.ralva.shared` primitives from ralvafi's
  `android/shared` module: `AppError` / `AppResult`, `Money` / `CurrencyCode`,
  `KeyValueStorage`, `CacheStore` / `CachedEntry`, `ProblemParser`,
  `currentLocalDateIso()`, `ThemeMode`, `OAuthProtocol`, `NetworkDefaults`,
  `PkceSession` and `OAuthTokenResponse`.
- Gradle publishing to GitHub Packages under `dev.ralva:shared`.
