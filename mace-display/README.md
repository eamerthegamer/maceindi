# Mace Display (Fabric 1.21.11)

Client-side HUD for mace PvP. Needs Fabric API and Cloth Config; Mod Menu is recommended (it opens the settings screen).

- **Line 1:** how far you have fallen, e.g. `[ 12.34 ]`, colored low / middle / high by height.
- **Line 2:** when you aim at a player while a smash is possible (fall over 1.5 blocks, mace in hand):
  - `[ POP 22.4 ]` the hit is lethal and they hold a totem (it will pop)
  - `[ KILL 22.4 ]` the hit is lethal and they have no totem
  - `[ NO POP 14.0 ]` the hit will not kill

The damage estimate uses: mace attack damage (including Strength/Weakness), the smash fall bonus (+4 per block for 3, +2 for the next 5, +1 after), Density, the target's armor and toughness, your Breach, the target's Resistance effect and their Protection enchantments, compared with their health + absorption.
It assumes a full-charge hit and ignores shields.

**Fall height** is read from the player's fall distance every tick (same source as SkyVision) and restarts from 0 when you land, enter water/lava, climb, glide, or stop moving downward (e.g. the top of a wind charge launch), and instantly when you land a mace smash.

**Totem pop prediction** can be switched off with *Totem pop prediction* in the General tab (the height line stays).

**Elytra pitch:** while gliding, your pitch in degrees (positive = looking down) is shown, e.g. `[ 40.0 ]`. The *Elytra Pitch* tab lets you toggle it and change brackets, color, size and X / Y position.

Settings are in Mod Menu, or `config/macedisplay.json`.

## Build with GitHub
Push to `main`, open the **Actions** tab, and download the **mace-display-jar** artifact from the finished run.
