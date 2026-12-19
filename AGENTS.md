# ralvarez-kt/shared — agent guide

Kotlin Multiplatform shared primitives for Ralva apps, published under `dev.ralva:shared`. Generic
only: app-specific domain models, generated OpenAPI clients, Android-only infrastructure
(Room/SQLCipher, Keystore, BiometricPrompt, Glance, WorkManager, DataStore), navigation, screens and
branding stay in their app repositories.

## Commands

- `task check` — ktlint, detekt and JVM tests (`./gradlew check --no-daemon`)
- `task build` — assemble the JVM publication artifacts
- `task lint` / `task lint:fix` — ktlint + detekt, and ktlint auto-format
- `task test` — JVM unit tests (the only test tier today)
- `task deps:lock` — refresh `gradle.lockfile` after a dependency change
- `task publish` — publish `dev.ralva:shared` to GitHub Packages (`ralvarez-kt/shared`)
- `task publish:local` — publish to Maven Local
- `task scan:deps` — osv-scanner over `gradle.lockfile`; `task scan:fs` / `task scan:secrets` —
  Trivy filesystem and secret scans; `task scan` runs all three. Run before every release; CI runs
  `task scan:deps` daily and on manual dispatch.
- `task ci:local` — run `.github/workflows/ci.yml` locally via act
- Backlog: `rbg list` / `rbg add` / `rbg done` / `rbg check --root docs/backlog` — Markdown
  backlog in `docs/backlog/` (local `rbg mcp --read-only` is registered in the project configs)

## Layout

- `src/commonMain/kotlin/dev/ralva/shared/` — pure Kotlin primitives (no `android.*`, `java.time`,
  `java.math.BigDecimal` or `java.util.*`)
- `src/jvmTest/kotlin/dev/ralva/shared/` — JVM tests (JUnit 5)
- `gradle/libs.versions.toml` — toolchain and dependency pins; `gradle.lockfile` — locked JVM
  compile/runtime/test dependencies
- `Taskfile.yml`, `mise.toml` — task runner and pinned tools
- `.rsk/` — project skill manifest and pins (rsk-guide, kotlin-architect, repo-tooling-architect,
  docs-architect, commit-author, token-economy, adhd-mode, comment-hygiene, test-designer,
  ralvabacklog)
- `docs/backlog/` — per-item Markdown backlog (`project.md`, `pending/`, `active/`, `done/`,
  `archive/`); manage with `rbg`, never hand-move states
- `docs/README.md`, `docs/templates/` — doc conventions and templates

## CI/CD

- `.github/workflows/ci.yml`: `check` on tag pushes and manual dispatch, `deps` scan on manual
  dispatch and a daily schedule, `publish` to GitHub Packages on `v*` tag pushes (the tag must
  match `version` in `build.gradle.kts`; uses the workflow `GITHUB_TOKEN` with `packages: write`).
- `renovate.json` groups minor/patch updates weekly; security alerts are labeled `security`.

## Publishing

Group `dev.ralva`, artifact `shared`, GitHub Packages endpoint
`https://maven.pkg.github.com/ralvarez-kt/shared`. Local publish credentials come from `GITHUB_ACTOR`
/ `GITHUB_TOKEN` or Gradle properties `gpr.user` / `gpr.token` — never commit them.

## Boundaries

- Keep the library slow-moving and generic; extract a primitive only when a second consumer needs it.
- `commonMain` stays free of platform APIs; put platform edges behind interfaces or in target
  source sets. Add Android/desktop/iOS targets only when a consumer needs them.
- Run `task scan` before every release.
- Keep `docs/backlog/` valid: `rbg check --root docs/backlog` before finishing backlog changes.
- Never commit tokens or auth values.
- Ask first before installing, pinning or unpinning rsk skills.

## Reference

- `README.md`
