<h1 align="center">AutoSwap</h1>

<p align="center">
  Switch gear with a keybind or pick an offhand item from a radial menu.<br>
  <strong>Fabric</strong> · Client-side · English / Русский
</p>

<p align="center">
  <a href="https://modrinth.com/mod/autoswap-qol/versions"><strong>Download on Modrinth</strong></a> ·
  <a href="https://github.com/Somik077/autoswap-source/actions/workflows/build.yml">Builds</a> ·
  <a href="https://github.com/Somik077/autoswap-source/issues/new?template=bug.yml">Report a bug</a> ·
  <a href="README.ru.md">Русский</a>
</p>

<p align="center"><img src="docs/media/04-multi-swap.gif" width="820" alt="One key swaps a sword, a bow and a totem for a mace, a crossbow and a shield"></p>

## One key, three swaps

In the clip above, pressing **K** switches three slots. Pressing it again restores the original loadout. Create a swap and use **Add Pair** to group items under a single key. Each pair has its own target slot.

| Example bind | Items | Target |
| :---: | --- | --- |
| <kbd>G</kbd> | Totem ↔ Shield | Offhand |
| <kbd>R</kbd> | Elytra ↔ Chestplate | Chest |
| <kbd>V</kbd> | Sword ↔ Mace | Hotbar 1 |

## Getting started

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) and [Fabric API](https://modrinth.com/mod/fabric-api) for your Minecraft version.
2. Download the matching JAR below and put it in your client’s `mods` folder.
3. In a world, press <kbd>Right Shift</kbd>. Choose two items, a target slot and a key. The binds above are examples.

Check your server’s rules before using AutoSwap in multiplayer.

| Minecraft | JDK | Source | Release |
| --- | :---: | --- | --- |
| 1.21 | 21 | [versions/1.21](versions/1.21/) | [AutoSwap 1.21](https://modrinth.com/mod/autoswap-qol/version/eOEPLble) |
| 1.21.4 | 21 | [Repository root](./) | [AutoSwap 1.21.4](https://modrinth.com/mod/autoswap-qol/version/ceXXGnq7) |
| 1.21.8 | 21 | [versions/1.21.8](versions/1.21.8/) | [AutoSwap 1.21.8](https://modrinth.com/mod/autoswap-qol/version/gRVUEeBL) |
| 1.21.11 | 21 | [versions/1.21.11](versions/1.21.11/) | [AutoSwap 1.21.11](https://modrinth.com/mod/autoswap-qol/version/Kwr58coc) |
| 26.1 | 25 | [versions/26.1](versions/26.1/) | [AutoSwap 26.1](https://modrinth.com/mod/autoswap-qol/version/qWidQIx6) |

## Radial menu

Assign **3–6 items** to the wheel. Hold the radial key, point at an item and release to equip it in your offhand. Release in the center to cancel.

<p align="center"><img src="docs/media/03-radial-menu.gif" width="700" alt="The wheel highlights each item as the pointer moves"></p>

## Build your loadout

Keep separate profiles for combat, travel and mining. Search by item name, ID or keybind. Bind swaps to the keyboard or mouse, with optional Shift, Ctrl or Alt modifiers.

<p align="center"><img src="docs/media/01-main-menu.gif" width="700" alt="Profiles and item search in the main menu"></p>

<details>
<summary><strong>Item filters</strong></summary>

Choose a sword with Sharpness V and at least 75% durability. You can also filter by partial name or Custom Model Data.

<p align="center"><img src="docs/media/06-item-filters.gif" width="660" alt="Item filters"></p>

</details>

<details>
<summary><strong>Quick Swap</strong></summary>

Start with the item in your hand. AutoSwap suggests a slot. Choose armor, offhand, a specific hotbar slot or the currently selected slot.

<p align="center"><img src="docs/media/05-quick-swap.gif" width="660" alt="Quick Swap"></p>

</details>

<details>
<summary><strong>HUD notifications</strong></summary>

The HUD shows what changed and how many items remain. You can reposition it or turn it off.

<p align="center"><img src="docs/media/02-offhand-swap.gif" width="660" alt="HUD notifications"></p>

</details>

<details>
<summary><strong>Colors and sound</strong></summary>

Pick an accent color, adjust the gradient and choose a sound theme and volume.

<p align="center"><img src="docs/media/07-customization.gif" width="660" alt="Colors and sound"></p>

</details>

## Development

The default branch contains all five targets. Each project has its own Gradle wrapper. For one build, open its source directory with the JDK listed above and run `./gradlew build` (Windows: `.\gradlew.bat build`).

To build every target from the repository root, install Python 3.9+ and set `JAVA_21_HOME` and `JAVA_25_HOME` to the two JDK directories.

```sh
python scripts/build.py
```

Pass a version such as `1.21.8` to build only that target. Verified JARs go to `build/releases/`. GitHub Actions runs these packaging checks for pushes and pull requests to `main`. Test gameplay separately with `./gradlew runClient` in the target directory.

[Report a bug](https://github.com/Somik077/autoswap-source/issues/new?template=bug.yml) · [Suggest a feature](https://github.com/Somik077/autoswap-source/issues/new?template=feature.yml) · [Modrinth gallery](https://modrinth.com/mod/autoswap-qol/gallery)
