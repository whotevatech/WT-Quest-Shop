# WT Quest Shop
A configurable virtual economy and item shop for Minecraft 1.21.1, Java 21, NeoForge and Fabric.

**Development preview — not production-ready.** Both loader builds and dedicated-server smoke tests passed CI in build #45; NeoForge single-player features have been manually tested. The new recovery changes still need verification. Fabric gameplay, multiplayer permissions and crash consistency still require verification.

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
Add a Command Reward such as `wtshop grant @s coins 100` or `wtshop unlock @s phase1`, with permission level 2. Verify execution as the claiming player, including non-operators, before deploying. Experimental native WT Currency reward is registered only with FTB Quests 2101.1.41 (both client and server must match). Select WT Currency in the reward editor, set the currency ID and amount, and test claiming as a non-operator. Earlier FTB versions retain command integration only. Native reward compilation, registration and gameplay must be verified before release; native tasks are not implemented. FTB claim tracking and ledger persistence are separate and crash consistency is not guaranteed.

## Shop templates
Configure the shop in-game, run `/wtshop admin export`, then distribute `config/wtquestshop/template.json` with your pack. Validate it with `/wtshop admin validate_template`. It seeds a new, unconfigured world; existing configurations are not overwritten. Player balances, unlock history and transactions are excluded.

## Storage and limitations
World data is in `<world>/wtquestshop/`: shop.json, currencies.json, balances.json and transactions.log. Back up the entire world, including player data, while the server is stopped. Configurations have at most 256 offers and 64 currencies. Only ordinary item stacks with default components can be sold. Missing configured items or currencies need correction before use.

Trades preflight inventory space/items, write a pending-trade marker before mutating inventory or balances, and request a synchronous Minecraft save before removing the marker. If the marker survives an interruption, further trades and balance changes are blocked. This is a conservative recovery aid, not an atomic inventory/ledger transaction; Minecraft save failures, power loss, or filesystem failures can still cause inconsistencies. Synchronous world saves may also cause noticeable lag. Do not deploy on a valuable production economy until crash recovery, performance and multiplayer tests are complete.

### Interrupted trade recovery
Run `/wtshop admin recovery_status` (permission level 2). If paused, stop the server, back up the entire world and inspect `<world>/wtquestshop/pending-trade.json`. The marker records the affected UUID, offer, item, currency, expected before/after balances, item counts and purchase counter. Compare saved player data and ledger against those values. Counts are evidence, not proof: other player actions or mods may have changed inventory. Prefer restoring a verified consistent full-world backup if uncertain. Only after reconciling the world and ledger offline, archive the marker outside the world folder and restart. Never delete the marker merely to bypass the pause. No automatic repair is attempted.

## Build
Use JDK 21 and Gradle 9.6.1 (Architectury Loom 1.17.495): `gradle :fabric:build :neoforge:build`. CI builds both loaders, runs ledger/progression tests and attempts dedicated-server startup using packaged JARs both standalone and alongside the pinned FTB stack. The FTB smoke check asserts native reward registration. Download the matching loader artifact from GitHub Actions. A successful startup test is not a multiplayer gameplay test.

## Roadmap
Native FTB reward testing and tasks, direct quest requirements, shared team wallets, physical currencies and expanded transaction recovery.
