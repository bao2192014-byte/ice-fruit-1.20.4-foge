# Ice Fruit (Forge 1.20.4 / 49.2.0, Java 17)

## Build and run
    ./gradlew runClient     # dev client (Windows: gradlew.bat runClient)
    ./gradlew runServer     # dev server (accept run/eula.txt first)
    ./gradlew build         # jar: build/libs/icefruit-1.0.0.jar

The first run downloads and decompiles Minecraft, so it needs internet.
To play, put the jar in the `mods` folder of a Forge 1.20.4 install.

## Controls
Z Ice Spears, X Ice Surge, C Ice Bird, V Glacial Epoch, F Ice Skating.
Sneak to stop water walking. F replaces "swap offhand" while you have the fruit
(rebind either one in Controls).

## Getting the fruit
Igloo, shipwreck treasure, buried treasure, End City and bastion chests, or the
world event near Frozen Peaks / Ice Spikes (coordinates are announced in chat).

## Unlocks
Z and F from the start, X at mastery 10, C at 25, V at 50. Every 3 hits = 1 mastery.
Turn off with `requireMastery=false` in config/icefruit-common.toml.

## Test commands (cheats on)
    /icefruit grant
    /icefruit mastery 50
    /icefruit remove
    /give @s icefruit:ice_fruit
    /loot give @s loot minecraft:chests/igloo_chest

## Test checklist
1. Eat the fruit; HUD appears on the right. F1 hides it.
2. Cast all five skills; timers count down and energy refills.
3. V near water and tall grass; after 6 s the terrain is as before.
4. V, then quit at once and reload; no ice remains.
5. Die; the power is still there.
6. Run a dedicated server and join, to check client/server separation.
