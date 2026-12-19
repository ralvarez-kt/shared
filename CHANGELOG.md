# Changelog

All notable changes to this project are documented in this file. The format
follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the
project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.1.0] - 2026-12-19

### Added

- Extracted the initial `dev.ralva.shared` primitives from ralvafi's
  `android/shared` module: `AppError` / `AppResult`, `Money` / `CurrencyCode`,
  `KeyValueStorage`, `CacheStore` / `CachedEntry`, `ProblemParser`,
  `currentLocalDateIso()`, `ThemeMode`, `OAuthProtocol`, `NetworkDefaults`,
  `PkceSession` and `OAuthTokenResponse`.
- Gradle publishing to GitHub Packages under `dev.ralva:shared`.
