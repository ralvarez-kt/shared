# ralvarez-kts/shared — agent guide

Kotlin Multiplatform shared primitives for Ralva apps, published under `dev.ralva:shared`. Generic
only: app-specific domain models, generated OpenAPI clients, Android-only infrastructure
(Room/SQLCipher, Keystore, BiometricPrompt, Glance, WorkManager, DataStore), navigation, screens and
branding stay in their app repositories.

## Commands

- `./gradlew check` — ktlint, detekt and JVM tests
- `./gradlew publishToMavenLocal` — publish the snapshot locally
- `./gradlew publish` — publish to GitHub Packages (`ralvarez-kts/shared`)

## Layout

- `src/commonMain/kotlin/dev/ralva/shared/` — pure Kotlin primitives (no `android.*`, `java.time`,
  `java.math.BigDecimal` or `java.util.*`)
- `src/jvmTest/kotlin/dev/ralva/shared/` — JVM tests (JUnit 5)
- `gradle/libs.versions.toml` — toolchain and dependency pins

## Publishing

Group `dev.ralva`, artifact `shared`, GitHub Packages endpoint
`https://maven.pkg.github.com/ralvarez-kts/shared`. Credentials come from `GITHUB_ACTOR` /
`GITHUB_TOKEN` or Gradle properties `gpr.user` / `gpr.token` — never commit them.

## Boundaries

- Keep the library slow-moving and generic; extract a primitive only when a second consumer needs it.
- `commonMain` stays free of platform APIs; put platform edges behind interfaces or in target
  source sets.
- Never commit tokens or auth values.

## Reference

- `README.md`
