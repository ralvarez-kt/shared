# dev.ralva:shared

Kotlin Multiplatform shared primitives for Ralva apps: typed results and RFC 9457 errors, exact
money, key-value/cache ports, protocol defaults, PKCE/OAuth models, time and theme primitives.
Generic only; app-specific domain and generated API clients stay in their app repositories.

Published to GitHub Packages under the `dev.ralva` group.

## Layout

- `src/commonMain/kotlin/dev/ralva/shared/` — pure Kotlin primitives (`AppError`, `Money`,
  `ProblemParser`, `KeyValueStorage`, `CacheStore`, `OAuthProtocol`, `ThemeMode`, dates)
- `src/jvmTest/kotlin/dev/ralva/shared/` — JVM tests

## Develop

```sh
./gradlew check
./gradlew publishToMavenLocal
```

The build currently declares the `jvm` target; Android/desktop/iOS targets are added when a
consumer needs them.

## Consuming

Published artifacts are versioned in `gradle/libs.versions.toml` of consumers:

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/ralvarez-kts/shared")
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
includeBuild("../../../../libraries/ralvarez-kts/shared")
```

## Publishing

Set a PAT with `read:packages` and `write:packages` as `GITHUB_ACTOR` / `GITHUB_TOKEN` (or Gradle
properties `gpr.user` / `gpr.token`) — never committed:

```sh
./gradlew publish
```
