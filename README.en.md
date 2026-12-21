<h1 align="center">Cloud Item Edit</h1>

<p align="center">
  <img src="docs/assets/sky.png" width="680" alt="CloudItemEdit">
</p>

<p align="center"><strong>Item names, lore and NBT for Minecraft Java Edition · Fabric client</strong></p>

<p align="center">
  <img src="docs/assets/version.svg" alt="Version 1.0.3">
  <img src="docs/assets/license.svg" alt="License GPL-3.0-only">
  <img src="docs/assets/minecraft.svg" alt="Minecraft 26.3">
  <img src="docs/assets/loader.svg" alt="Fabric Loader ≥ 0.20.1">
  <img src="docs/assets/api.svg" alt="Fabric API 0.170.0">
  <img src="docs/assets/java.svg" alt="Java 25">
</p>

<p align="center"><a href="README.md">简体中文</a> · <strong>English</strong></p>

[Download 1.0.3](https://github.com/CloudXmc/CloudItemEdit/releases/tag/v1.0.3) · [Install](#installation) · [First item](#make-a-skyblade) · [Controls](#controls) · [Limitations](#limitations) · [Build](CONTRIBUTING.md) · [Issues](https://github.com/CloudXmc/CloudItemEdit/issues)

Hold a diamond sword and press <kbd>N</kbd>. Give it a sky-blue name, write a few lines of lore and drag its rarity to the top. Switch to the advanced editor to inspect individual NBT fields.

![CloudItemEdit settings with General, Keys, UI, Advanced and Debug tabs](docs/assets/settings-en.png)

*Captured in Minecraft 26.3. Select CloudItemEdit in Mod Menu to open these settings.*

## Installation

1. Use **Minecraft Java Edition 26.3**, **Java 25** and [Fabric Loader](https://fabricmc.net/use/installer/) **0.20.1 or later**.
2. Download `CloudItemEdit-Fabric-mc26.3-1.0.3.jar` from [Releases](https://github.com/CloudXmc/CloudItemEdit/releases/tag/v1.0.3). Put it and [Fabric API](https://modrinth.com/mod/fabric-api/versions?g=26.3) in the client instance's `mods` folder. The tested API version is `0.170.0+26.3`.
3. Optionally install [Mod Menu 21.0.3](https://modrinth.com/mod/modmenu/version/l3vdx2pJ). The <kbd>O</kbd> shortcut also opens settings in game.

To upgrade from 1.0.2, close the game, remove the old JAR and keep `config/clouditemedit.json`.

> [!IMPORTANT]
> **Saving item changes requires Creative mode.** Multiplayer servers decide whether to accept edits. Try a spare item first.

## Make a Skyblade

In **General → Item Name**, paste the line below and click **Apply**.

```text
&#23ABEE&lSkyblade
```

Open **Lore → Add Lore Line**. Paste all four lines, including the blank one.

```text
&6&lLegendary

&7Forged above the clouds
&#78D6FFThe edge still catches the first light of dawn.
```

Click **Apply**, then press <kbd>Ctrl</kbd> + <kbd>S</kbd> in the editor. Clear the name field and repeat to restore the default name.

## Controls

| Action | Default control |
| --- | --- |
| Edit a held item | Press <kbd>N</kbd>. An empty main hand selects the offhand. |
| Edit an inventory item | Hover over it in your own inventory and press <kbd>N</kbd>. |
| Format text | Choose a color, use `&#RRGGBB` or add `&l` for bold, `&o` for italics and `&r` to reset. Drag lore lines to reorder them. |
| Change item properties | Use the simple editor for durability, enchantments, attributes, appearance, food and potions. |
| Edit data components | Switch to the advanced NBT tree to search, edit, import or export. |
| Edit an entity or trade | Look at the entity or hold a spawn egg and press <kbd>,</kbd>. |
| Open settings | Press <kbd>O</kbd> or use Mod Menu. |
| Save or go back | Press <kbd>Ctrl</kbd> + <kbd>S</kbd> to save or <kbd>Esc</kbd> to return. |

## Limitations

- Back up items with translation keys, hover text or click events. The simple editor reconstructs common styles. Use the NBT tree for complex components.
- Lore supports up to 256 lines. The NBT importer has a 16 MiB read budget. Exports default to `clouditemedit-config/save-nbt` in the instance directory.
- Before a world loads, the item picker may show IDs without icons.
- Entity and villager operations can wait for the integrated server or read stale data. Check the result before retrying. See the [audit in Chinese](AUDIT-1.0.3.md).

## Development and license

[Build and contribute](CONTRIBUTING.md) · [Report an issue](https://github.com/CloudXmc/CloudItemEdit/issues/new)

Maintained by [xiaota888](https://github.com/xiaota888) at [CloudXmc](https://github.com/CloudXmc). Based on [AnkiNBT 2.0.0](https://github.com/omiyi/AnkiNBT) by Ankiw. Distributed under [GPL-3.0-only](LICENSE). Keep the [attribution](NOTICE.md) and [third-party notices](src/main/resources/THIRD-PARTY-NOTICES.txt) and provide the corresponding source when redistributing.
