# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Updated to OneConfig 1.12.1
- Raised the minimum Fabric Loader version to 0.19.5 (0.20.1 on Minecraft 26.4)
- Required OSL's executors module on 1.8.9

### Fixed

- Fixed macros not sending when their key was tapped quickly, and sending twice on a quick mouse click
- Fixed macros getting lost on 1.8.9 when no other mod brings a newer Gson
- Opening the OneConfig menu no longer rebuilds its pages and search index because of Auto Text

## [0.1.3] - 2026-12-24

### Added

- Added support for Minecraft 26.4.1

### Fixed

- Prefilled macros now keep a trailing space, so `/r ` opens chat ready to type
- Fixed macros bound with Ctrl, Alt or Shift not firing on 1.8.9 and 26.3+

## [0.1.2] - 2026-12-09

### Added

- Added support for Minecraft 26.4

### Changed

- Updated to OneConfig 1.11.2

### Removed

- Dropped support for Minecraft 1.21.4–1.21.10

## [0.1.1] - 2026-11-21

### Changed

- Updated to OneConfig 1.9.0, which needs PolyCompose installed

## [0.1.0] - 2026-11-03

### Added

- Up to 100 macros, each with its own keybind
- Macros can be bound to a key, a combo with Ctrl, Shift or Alt, or a mouse button
- "Send immediately" or "Prefill chat" for each macro
- A single macro can be turned off without deleting it, or all of them switched off at once
- Macros can be reordered by dragging
- Macros can be duplicated to make a variant of them
