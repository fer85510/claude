# Totem Charm (Fabric, Minecraft 1.21.11)

Status: source only. It has NOT been compiled or run.

## Build the .jar

On GitHub: put the contents of this folder at the root of a new repository
(including the hidden `.github` folder), open the Actions tab, wait for the
"build" run, and download `totemcharm-jar`.

On your PC: install JDK 25 and Gradle 9.8.0, then run `gradle build` here.

The mod is `build/libs/totemcharm-1.0.0.jar` (not the `-sources` jar).

## Install

Install Fabric Loader for 1.21.11, then put this jar and Fabric API in `mods`.

## Use

- Hold a Totem of Undying in your offhand. Press N for settings.
- For your own icon, save a PNG with a transparent background as
  `.minecraft/config/totemcharm/totem.png`, then press "Reload totem.png".
  Images larger than 48 px are downscaled.
- Changes first person only; other players and F5 view show the normal totem.
