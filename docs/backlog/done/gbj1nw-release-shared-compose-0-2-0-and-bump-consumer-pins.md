---
title: Release shared/compose 0.2.0 and bump consumer pins
priority: p2
section: shared
topics:
    - shared
---
The 2026-12-22 contributions (`ServerUrl`, `RalvaFormat`, `AppError.NotFound`, pointer-array `ProblemParser`, and compose `rememberLargeFont`/`ralvaHeading`) are consumed locally via composite builds while versions remain `0.1.0`. Bump `shared` and `compose` to a released version (0.2.0), tag/publish to GitHub Packages, and update the pins in `ralvagym` and `ralvafi` Android so clean CI resolves the new APIs without the sibling checkout.

Progress 2026-12-22: bumped `shared` and `compose` to `0.2.0`, moved changelog entries under `[0.2.0] - 2026-12-22`, and updated the `ralvaShared`/`ralvaCompose` pins in ralvagym and ralvafi Android. Shared/compose `task check`, ralvagym `task android:check`, and ralvafi `EndpointConfigTest` pass locally through the composite builds. Publishing to GitHub Packages failed with HTTP 401 because the available `gh` OAuth token only has `gist`, `read:org`, `repo` (no `write:packages`); remaining: publish both modules with a token that has `write:packages` and verify a clean build without the sibling checkouts.

Published 2026-12-22 to GitHub Packages after the token gained `write:packages`: `dev.ralva:shared:0.2.0` and `dev.ralva:compose:0.2.0`; both POMs resolve from the registry, and the consumer pins are at `0.2.0`.
