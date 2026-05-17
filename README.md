# Stacksmith

Stacksmith reduces inventory clutter by letting identical tools stack while preserving vanilla durability behavior by splitting one tool out before use.

This project currently targets:

- Minecraft `1.20.1`
- Forge `47.x`
- Java `17`

Stacksmith is licensed under the MIT License and is created by GOGLEOX Foundry.

## What Stacksmith Does

- Lets compatible tools store as stacks instead of taking one slot each.
- Splits a single tool out before vanilla block use, mining, combat, or durability logic runs.
- Keeps unsupported items on normal vanilla behavior.
- Supports configurable tool categories and matching rules.

## Alpha Scope

This is an alpha release focused on the core storage and safety model:

- common config generation
- supported vanilla and modded tool detection
- compatibility-based stacking rules
- split-before-use safety hooks
- auto-refill when a supported tool breaks
- tooltip polish for stacked supported tools

## Compatibility Notes

Stacksmith is currently prepared and tested for Forge `1.20.1` only. No claims are made for other Minecraft versions, loaders, or modpacks until they are tested directly.

## Configuration Highlights

The common config includes controls for:

- enabled vanilla tool categories
- maximum tool stack size
- exact damage and NBT matching
- modded tool whitelist and blacklist entries
- tag-based and class-based modded tool support
- auto-refill behavior after tool break

## Development Status

Version `0.1.0-alpha` is intended as an early release for validation, compatibility testing, and feedback. Expect iteration as edge cases are verified in real modded environments.
