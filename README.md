# WT Quest Shop
A configurable virtual economy and item shop for Minecraft 1.21.1, Java 21, NeoForge and Fabric.

**Development preview — not production-ready.** Both loader builds passed CI through build #36; NeoForge single-player features have been manually tested. Dedicated-server smoke checks have been added but must pass. Fabric gameplay, multiplayer permissions and crash consistency still require verification.

## Installation
Install the matching loader JAR on both client and server. Fabric also requires Fabric API. FTB Quests and FTB Library are optional for the sidebar shortcut and command-reward integration. Use matching versions on all clients. Test in a disposable world and back up your world before upgrading.

## Features
- Searchable item shop with categories, buy/sell views, modded item icons and an in-game administrator editor.
- Custom virtual currencies, icons, colours and starting balances.
- Per-player unlock keys and unlimited, lifetime, daily or weekly purchase limits (UTC resets).
- Portable shop templates for modpack authors.
- FTB Library sidebar shortcut with FTB Quests installed; existing FTB command rewards.
- Server-authoritative transactions, balance bounds and inventory rollback on ordinary transaction failure.

## Commands
Players: `/wtshop`, `/wtshop chat`, `/wtshop refresh`, `/wtshop balance [currency]`, `/wtshop buy <offer>`, `/wtshop sell <offer>`.

Operators (permission level 2): `/wtshop grant <player> <currency> <amount>`, `/wtshop charge <player> <currency> <amount>`, `/wtshop unlock <player> <key>`, `/wtshop lock <player> <key>`, `/wtshop admin export`, `/wtshop admin validate_template`. Edit offers and currencies via the in-game Edit mode. IDs use lowercase letters, digits and underscores.

## FTB Quests
Add a Command Reward such as `wtshop grant @s coins 100` or `wtshop unlock @s phase1`, with permission level 2. Verify execution as the claiming player, including non-operators, before deploying. Native reward/task types are not yet implemented.

## Shop templates
Configure the shop in-game, run `/wtshop admin export`, then distribute `config/wtquestshop/template.json` with your pack. Validate it with `/wtshop admin validate_template`. It seeds a new, unconfigured world; existing configurations are not overwritten. Player balances, unlock history and transactions are excluded.

## Storage and limitations
World data is in `<world>/wtquestshop/`: shop.json, currencies.json, balances.json and transactions.log. Back up the entire world, including player data, while the server is stopped. Configurations have at most 256 offers and 64 currencies. Only ordinary item stacks with default components can be sold. Missing configured items or currencies need correction before use.

Ledger updates are atomically replaced on supported filesystems, but Minecraft player inventory saves and ledger saves are separate operations. An abrupt crash can leave them inconsistent. Do not deploy on a valuable production economy until crash recovery and multiplayer tests are complete.

## Build
Use JDK 21 and Gradle 8.13: `gradle :fabric:build :neoforge:build`. CI builds both loaders, runs ledger/progression tests and attempts dedicated-server startup using packaged JARs. Download the matching loader artifact from GitHub Actions. A successful startup test is not a multiplayer gameplay test.

## Roadmap
Native FTB rewards and tasks, direct quest requirements, shared team wallets, physical currencies and expanded transaction recovery.
