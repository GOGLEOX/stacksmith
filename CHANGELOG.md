# Changelog

## 0.1.1-alpha

- Fixed auto-refill so a worn-out tool is replaced by a fresh matching one. Before, the spare had to have the same damage as the tool that broke.
- Auto-refill now runs just after the break is handled, so a replacement is not lost when a weapon breaks in combat.

## 0.1.0-alpha

Initial alpha release.

- Added the Forge 1.20.1 / Java 17 mod skeleton and metadata.
- Added common config generation for supported tool types, matching rules, modded tool controls, and auto-refill settings.
- Added tool eligibility and compatibility rules for vanilla and modded tools.
- Added stack-size support for eligible tools through a narrow Stacksmith patch.
- Added split-before-use safety hooks so supported stacked tools are separated before vanilla use and durability handling.
- Added auto-refill support when a compatible tool breaks.
- Added tooltip polish for stacked supported tools.
- Added release-facing metadata, logo support, and packaging updates for alpha distribution.
