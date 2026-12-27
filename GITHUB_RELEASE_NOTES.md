# Stacksmith 0.1.1-alpha

This update fixes auto-refill. In 0.1.0-alpha it didn't work with default settings.

## Fixes

- When a tool breaks, a matching spare from your inventory now takes its place. Before, the spare had to have the same damage as the tool that broke, so a fresh one never counted.
- A replacement is no longer lost when a weapon breaks in combat.

Refill still only uses matching tools. A spare with different enchantments or a different name stays where it is. Stacking works the same as before, and your config carries over.

## Updating

- Replace the old jar with the new one. On a server, the fix runs on the server side, but use the same version on clients too.
- Requires Minecraft `1.20.1`, Forge `47.2.0` or newer `47.x`, and Java `17`.

This is still an alpha. If something breaks, please open an issue.
