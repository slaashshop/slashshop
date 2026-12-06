# SlashShop (Fabric, Minecraft 1.21.11)

DonutSMP gambling / economy / auction utility client with CPvP and PvP HUD tools. No hacks.

## Build
1. Install JDK 21.
2. Copy `gradlew`, `gradlew.bat` and the `gradle/` folder from the official Fabric example mod (1.21.11 branch) into this folder.
3. `./gradlew build`  ->  `build/libs/slashshop-1.0.0.jar`
4. Drop the JAR (plus Fabric API) into `.minecraft/mods`.

If Gradle reports a missing version, update `gradle.properties` from https://fabricmc.net/develop.

## Use
- Right Shift opens the GUI (rebind in Controls). Left click a card toggles it, right click opens settings.
- `/ss won 1.5k`, `/ss lost 500`, `/ss timer 1h30m My Listing`, `/ss reset`, `/ss debug`
- Chat auto-detection patterns are in `config/slashshop.json` (group 1 must capture the amount).
  Run `/ss debug`, play, then read the real chat lines from `logs/latest.log` and adjust the regexes.

## Offline tests
`java -m jdk.compiler/com.sun.tools.javac.Main -d /tmp/out src/main/java/dev/slashshop/core/*.java tools/CoreTest.java && java -cp /tmp/out CoreTest`

## Build without installing anything (GitHub Actions)
1. Create a new GitHub repo and upload this whole folder (including the hidden `.github` folder).
2. Open the repo's Actions tab, pick "Build SlashShop JAR" and wait for the green check.
3. Open the finished run, download the `SlashShop-jar` artifact, unzip it, and put the JAR in `.minecraft/mods` with Fabric API.
