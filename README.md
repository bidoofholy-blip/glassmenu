# Glass Menu (Minecraft 26.3, Fabric, client-side)

A utility menu with an iOS 26 "Liquid Glass" look, for private servers where everyone has agreed to allow cheats.

| Module | What it does |
| --- | --- |
| Xray | Hides every block except ores, so you see them through the rock (auto-enables Fullbright) |
| Freecam | Detached camera with momentum and per-frame smoothing; your player stays put |
| Fullbright | Client-side infinite Night Vision |
| Auto Totem | Keeps a Totem of Undying in your off hand, re-equips right after a pop |
| Block Highlight | Coloured see-through boxes over ores within 24 blocks |

**Open the menu:** press `/` (rebind in Options > Controls > Glass Menu).
Vanilla also uses `/` for "open chat with a command". Minecraft gives the key to only one of them,
so either rebind one, or open chat with `T` and type the slash yourself.

## Build with GitHub only (no installs)

1. Make a free repo on github.com and upload the contents of this folder (keep the `.github` folder).
2. Open the repo's **Actions** tab. The "Build mod" job runs by itself on every upload
   (or press **Run workflow**). It takes a few minutes.
3. Open the finished run and download **glassmenu-mod** from "Artifacts". Unzip it to get the jar.
4. If the job fails, open the red step: it shows the exact line to fix.

## Build on your own computer


You need **JDK 25** (Gradle must run on Java 25 for 26.x).

```
./gradlew build          # Windows: gradlew.bat build
```

The jar is `build/libs/glassmenu-1.0.0.jar` (ignore the `-sources` jar).

## Install (you and each friend)

1. Install Fabric Loader 0.20.1 or newer for Minecraft 26.3 (https://fabricmc.net/use/installer/).
2. Put **Fabric API for 26.3** in your `mods` folder.
3. Put `glassmenu-1.0.0.jar` in your `mods` folder.

It is client-only: nothing needs installing on the server.

## If the build fails

This was written against the 26.3 API names but could not be compiled where it was written.
If Gradle reports a method or class it cannot find, the error will point at the exact line.
The usual suspects are in `mixin/` (method names being injected into) and `render/BlockHighlightRenderer.java`
(the see-through renderer, which follows the official Fabric docs page "Rendering in the World").
If Gradle cannot resolve `fabric_api_version`, pick the current one for 26.3 at https://fabricmc.net/develop/ and
update `gradle.properties`.

## Tweaks

* Ore list and highlight colours: `module/Targets.java`
* Freecam feel (speed, momentum, look smoothing): constants at the top of `module/Freecam.java`
* Highlight range: `RADIUS` in `module/BlockHighlight.java`
