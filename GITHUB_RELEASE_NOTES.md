# Stacksmith 1.1.0

- Players now use the server's stack size and tool rules while they are on it, without copying the config. Their own settings come back when they leave. Both sides need this version for that. 1.0.0 can still connect and works as before.
- `enableModdedTools` and `allowToolClasses` now really turn off modded tools. Before, modded pickaxes, axes, shovels, hoes and swords kept stacking. If you have either one off, those tools stop stacking after this update. Stacks you already have are kept.
- The blacklist accepts `othermod:*` to block every tool from one mod.
- The log warns about items in the whitelist or blacklist that don't exist, so typos are easy to spot.
- `enableDebugLogging` now writes splits and refills to the log. It did nothing before.
- Reworded the config file. Your settings are kept.

