# Changelog

## 1.0.0

First full release.

- Tools now split off only when they are about to lose durability. Opening a chest or right-clicking a block no longer breaks up the stack.
- Creative mode no longer splits stacks.
- When your inventory is full, the leftover tools drop at your feet with a message and stay on the ground longer than usual.
- Fixed anvils using up or repairing a whole stack for the price of one tool. Repairs and enchanted books need a single tool now. Renaming a stack still works.
- Fixed Mending repairing a whole stack at once.
- Fixed machines, such as Create's deployer, turning a worn stack into fresh tools. A stack in a machine now shares the wear evenly.
- Tools that carry extra mod data, such as energy or upgrades, only stack when that data matches.
- Modded items that already stack on their own are left alone.
- Fixed slots showing the wrong damage when exact damage matching is turned off.
- The config file now explains what turning off exact matching does to merged tools.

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
