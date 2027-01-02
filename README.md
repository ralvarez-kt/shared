# dev.ralva:shared

Kotlin Multiplatform shared primitives for Ralva apps: typed results and RFC 9457 errors, exact
money and arbitrary-precision decimals, key-value/cache/outbox ports, HTTP and OAuth 2.1 protocol
defaults, URL validation, formatting, dates, theme modes, and Android Keystore/DataStore helpers.
Generic only: app-specific domain types and generated OpenAPI clients stay in their app repos.

Published to GitHub Packages at `https://maven.pkg.github.com/ralvarez-kt/shared` under `dev.ralva`
(current version in `build.gradle.kts`: `0.4.0`; `b55bcb1` is queued for `0.5.0`).

## Targets and layout

- **`commonMain`** (`src/commonMain/kotlin/dev/ralva/shared/`):
  - `AppResult.kt` / `ErrorMessages.kt` — `AppResult`, `AppError`, localized `toMessage()`.
  - `ProblemParser.kt` — RFC 9457 Problem+JSON mapping (`reference`, `request_id`, `correlation_id`,
    object/pointer field errors, `Retry-After`).
  - `Money.kt` — `CurrencyCode` and `Long` minor-unit `Money` (ISO 4217 scales 0/2/3).
  - `Decimal.kt` — pure KMP string-backed exact decimal (`NUMERIC(20,8)` rates/costs, no `BigDecimal`
    or floating point).
  - `ProtocolDefaults.kt` — `OAuthProtocol`, `NetworkDefaults`, `HttpStatus`, `ProblemFields`.
  - `OAuthModels.kt` — `PkceSession`, `OAuthTokenResponse`.
  - `KeyValueStorage.kt` / `CacheStore.kt` / `Outbox.kt` — storage ports and generic `OutboxSyncer`.
  - `ServerUrl.kt`, `Dates.kt`, `RalvaFormat.kt`, `ThemeMode.kt`.
- **`androidMain`** (`src/androidMain/kotlin/dev/ralva/shared/`):
  - `KeystoreCipher.kt` — Android Keystore AES-GCM envelope encryption (replaces deprecated
    `security-crypto`).
  - `DatabaseKeyStore.kt` — wrapped SQLCipher database key management.
  - `DataStoreStorage.kt` — `DataStore<Preferences>.asKeyValueStorage()`.
- **`jvmTest`** (`src/jvmTest/kotlin/dev/ralva/shared/`): JUnit 5 tests (`DecimalTest`, `MoneyTest`,
  `ProblemParserTest`, `OutboxSyncerTest`, `CacheEntryTest`, `RalvaFormatTest`, `ServerUrlTest`).

Desktop and iOS targets are deferred until a consumer needs them (`docs/backlog/pending/7yjzpe-*`).

## Consuming

```kotlin
// settings.gradle.kts (GitHub Packages fallback)
maven {
    name = "GitHubPackagesShared"
    url = uri("https://maven.pkg.github.com/ralvarez-kt/shared")
    credentials {
        username = providers.gradleProperty("gpr.user").orNull ?: System.getenv("GITHUB_ACTOR")
        password = providers.gradleProperty("gpr.token").orNull ?: System.getenv("GITHUB_TOKEN")
    }
}
```

```kotlin
// gradle/libs.versions.toml
ralvaShared = "0.4.0"
ralva-shared = { module = "dev.ralva:shared", version.ref = "ralvaShared" }
```

For local co-development, include the sibling checkout as a composite build:

```kotlin
file("../../../../libraries/ralvarez-kt/shared/settings.gradle.kts")
    .takeIf { it.exists() }
    ?.let { includeBuild(it.parentFile) }
```

Current consumers: `ralvafi`, `ralvagym`, `repuestos-edge-insiders`, and `ralvarez-kt/identity`.

## Develop

`mise install` pins Java 21, Task, Trivy, osv-scanner, act, and rsk; `rsk install` restores the
skills tracked in `.rsk/rsk.mod`.

```sh
task check         # ktlint, detekt, and JVM tests
task test          # JVM unit tests
task lint          # ktlint + detekt (task lint:fix formats)
task publish:local # publish to Maven Local
task scan          # osv-scanner + Trivy
task ci:local      # run ci.yml locally via act
```

Raw Gradle works too: `./gradlew ktlintFormat check --no-daemon` (note: run Gradle sequentially
when also building consumers via composite builds). `gradle.lockfile` locks the JVM classpaths;
update it with `task deps:lock` when changing dependencies.

## Shared Android tooling

Canonical scripts and config shared across `ralvafi`, `ralvagym`, and `repuestos-edge-insiders`:

- `scripts/check-kmp-boundaries.sh [--ban-material-icons] [repo_android_root]` — checks KMP-candidate
  modules for forbidden platform imports (consumer scripts delegate to it when the sibling checkout
  exists).
- `config/android/.editorconfig` — canonical Android `.editorconfig` mirrored into each app's
  `android/.editorconfig`.

## Publishing

CI publishes on a `vX.Y.Z` tag matching `version` in `build.gradle.kts` using `GITHUB_TOKEN`
(`packages: write`). Manual publish requires `GITHUB_ACTOR` / `GITHUB_TOKEN` (or `gpr.user` /
`gpr.token`) with `read:packages` and `write:packages`:

```sh
task publish
```

## Documentation

- `docs/backlog/` — `rbg` queue (`rbg check --root docs/backlog`).
- `CHANGELOG.md` — release history.
