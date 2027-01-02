# Stacksmith

Stacksmith reduces inventory clutter by letting identical tools stack while preserving vanilla durability behavior by splitting one tool out before use.

This project currently targets:

- Minecraft `1.20.1`
- Forge `47.x`
- Java `17`

Stacksmith is licensed under the MIT License and is created by GOGLEOX Foundry.

## What Stacksmith Does

- Lets compatible tools store as stacks instead of taking one slot each.
- Splits one tool off when it is about to lose durability, and puts the rest back in your inventory. If there is no room, they drop at your feet.
- Refills your hand with a matching spare when a tool breaks.
- Keeps unsupported items on normal vanilla behavior.
- Supports configurable tool categories and matching rules.

## Good to Know

- Tools stack only when they are identical: same damage, enchantments, name and repair cost.
- Anvils and Mending work on single tools. Split one off the stack first. Renaming a whole stack in an anvil works.
- A stack used by a machine stays together and shares the wear, so it lasts as long as its tools would one by one.
- `requireExactDamageMatch` and `requireExactNbtMatch` are on for a reason. With them off, merged tools take on the damage or data of the stack they join.

## Compatibility Notes

Stacksmith is made for Forge `1.20.1` only. Install it on both the server and the clients. Players use the server's stacking rules while they are on it.

Checked together with Create, Applied Energistics 2, Mekanism, Sophisticated Backpacks and Storage, Iron Chests, Functional Storage and Farmer's Delight. Other mods should work, but have not been tested one by one. If a modded tool misbehaves in a stack, add it to `moddedToolBlacklist` (or `othermod:*` for the whole mod) and open an issue.

## Configuration Highlights

The common config includes controls for:

- enabled vanilla tool categories
- maximum tool stack size
- exact damage and NBT matching
- modded tool whitelist and blacklist entries
- tag-based and class-based modded tool support
- auto-refill behavior after tool break
