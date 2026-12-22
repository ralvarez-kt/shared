---
title: Release shared/compose 0.2.0 and bump consumer pins
priority: p2
section: shared
topics:
    - shared
---
The 2026-12-22 contributions (`ServerUrl`, `RalvaFormat`, `AppError.NotFound`, pointer-array `ProblemParser`, and compose `rememberLargeFont`/`ralvaHeading`) are consumed locally via composite builds while versions remain `0.1.0`. Bump `shared` and `compose` to a released version (0.2.0), tag/publish to GitHub Packages, and update the pins in `ralvagym` and `ralvafi` Android so clean CI resolves the new APIs without the sibling checkout.
