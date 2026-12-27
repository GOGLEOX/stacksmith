# Stacksmith 1.0.0

The first full release. Identical tools stack, one splits off when you use it, and a spare takes over when it breaks. This version closes the gaps where a stack could be lost or repaired for free.

## Changes

- A stack stays together until a tool actually loses durability. Opening a chest or right-clicking a block no longer splits it, and neither does creative mode.
- With a full inventory, the leftover tools drop at your feet with a message and stay on the ground longer than usual.
- Modded items that already stack on their own are left alone, and tools with extra mod data only stack when that data matches.

## Fixes

- Anvils no longer use up or repair a whole stack for the price of one tool. Split one off to repair or enchant it. Renaming a whole stack still works.
- Mending no longer repairs a whole stack at once. It works on single tools.
- Machines, such as Create's deployer, no longer turn a worn stack into fresh tools. A stack in a machine shares the wear evenly.
- Slots show the right damage when exact damage matching is turned off.

## Also new if you are coming from 0.1.0-alpha

- Auto-refill works with default settings. When a tool breaks, a matching spare takes its place, even if the spare has a different damage value.

## Updating

- Replace the old jar with the new one, on the server and on the clients. Existing stacks and your config carry over.
- Requires Minecraft `1.20.1`, Forge `47.2.0` or newer `47.x`, and Java `17`.

If something breaks, please open an issue.
