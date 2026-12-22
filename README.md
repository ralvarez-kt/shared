# dev.ralva:shared

Kotlin Multiplatform shared primitives for Ralva apps: typed results and RFC 9457 errors, exact
money, key-value/cache ports, protocol defaults, PKCE/OAuth models, time and theme primitives.
Generic only; app-specific domain and generated API clients stay in their app repositories.

Published to GitHub Packages under the `dev.ralva` group.

## Layout

- `src/commonMain/kotlin/dev/ralva/shared/` — pure Kotlin primitives (`AppError`, `Money`,
  `ProblemParser`, `KeyValueStorage`, `CacheStore`, `OAuthProtocol`, `ThemeMode`, `ServerUrl`,
  `RalvaFormat`, `OutboxRecord`/`OutboxSyncer`, dates)
- `src/jvmTest/kotlin/dev/ralva/shared/` — JVM tests

## Develop

`mise install` pins Java 21, Task, Trivy, osv-scanner, act and rsk; `rsk install` links the skills
tracked in `.rsk/rsk.mod`. Then:

```sh
task check         # ktlint, detekt and JVM tests
task test          # JVM unit tests
task lint          # ktlint + detekt (task lint:fix formats)
task publish:local # publish to Maven Local
task scan          # osv-scanner + Trivy
task ci:local      # run ci.yml locally via act
```

Raw Gradle works too: `./gradlew check`, `./gradlew publishToMavenLocal`. `gradle.lockfile` locks
the JVM compile/runtime/test classpaths; refresh it with `task deps:lock` when bumping a dependency.

The build declares the `jvm` and `android` targets; Android storage primitives (`KeystoreCipher`,
`DatabaseKeyStore`, `DataStoreStorage`) live in `src/androidMain`. Desktop/iOS targets are added
when a consumer needs them.

## Consuming

Published artifacts are versioned in `gradle/libs.versions.toml` of consumers:

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/ralvarez-kt/shared")
        credentials {
            username = System.getenv("GITHUB_ACTOR")
            password = System.getenv("GITHUB_TOKEN")
        }
    }
}
```

```kotlin
dependencies {
    implementation("dev.ralva:shared:0.1.0")
}
```

For local development, use a composite build instead of publishing:

```kotlin
// settings.gradle.kts
includeBuild("../../../../libraries/ralvarez-kt/shared")
```

## Publishing

Releases publish from CI on a `vX.Y.Z` tag that matches `version` in `build.gradle.kts`; the
workflow uses the GitHub-hosted `GITHUB_TOKEN` with `packages: write`. To publish from a machine,
set a PAT with `read:packages` and `write:packages` as `GITHUB_ACTOR` / `GITHUB_TOKEN` (or Gradle
properties `gpr.user` / `gpr.token`) — never committed:

```sh
task publish
```

CI runs `task check` on tags/manual dispatch, `task scan:deps` daily and on manual dispatch, and
`task publish` on tags. Renovate groups weekly minor/patch updates; lockfile maintenance keeps
`gradle.lockfile` fresh.
