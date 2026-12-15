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
Add a Command Reward such as `wtshop grant @s coins 100` or `wtshop unlock @s phase1`, with permission level 2. Verify execution as the claiming player, including non-operators, before deploying. Experimental native WT Currency reward is registered only with FTB Quests 2101.1.41 (both client and server must match). Select WT Currency in the reward editor, set the currency ID and amount, and test claiming as a non-operator. Earlier FTB versions retain command integration only. Build #70 passed all four CI configurations and the native reward has passed manual testing. Phase 2 introduces two additional native tasks and direct FTB quest requirements; these changes need their own CI and gameplay verification. FTB claim tracking and ledger persistence are separate and crash consistency is not guaranteed.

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
Further multiplayer and recovery testing, shared team wallets, physical currencies and expanded transaction recovery.


## Phase 2: currency presentation and native quests
- In /wtshop Edit mode > Currencies, select an existing currency or create one. Give it a display name, choose any installed vanilla or modded item with Pick item, and select a colour preset or enter a custom #RRGGBB value. The ID is the stable ledger key; editing presentation does not rename IDs, change existing balances or issue physical items. New players use the configured starting balance.
- Currency metadata is synchronized to matching clients at login and after currency edits. The shop header, prices, manager, currency selector and native FTB titles/icons use the definitions; the header tooltip shows every wallet. Native quest editors still accept the stable currency ID. FTB custom titles/icons override generated defaults.
- With FTB Quests 2101.1.41, add **WT Currency Balance** (click to verify the player's balance without consuming it) or **WT Currency Submission** (click to pay the configured full amount from the clicking player's wallet). Configure the currency ID and amount. Balance checks are completion-time snapshots, not continuous requirements; FTB team quest progress is shared, wallets remain personal. Dependencies and sequential task order are enforced. Submission does not support partial payment.
- Submission records a permanent receipt for each team/task in balances.json, atomically with the debit, before setting FTB progress. Repeated clicks, concurrent teammates and restart retries cannot charge the same receipt again. Repeatable submission quests are rejected. A reset or a crash after the debit but before FTB progress is saved requires operator review: do not remove receipts or refund blindly. Reconcile the FTB team save and ledger with a consistent backup; a receipt is not automatic quest completion. FTB reward claim tracking remains a separate save domain.
- For a direct quest-locked product, copy the FTB quest's hexadecimal ID and enter `quest:ABC123` (replace ABC123 with the actual ID) in the offer editor's Unlock / quest ID field. Both buy and sell are blocked until the player's current FTB team has completed that quest. Missing FTB, an unsupported FTB version, missing quests and missing team data fail closed. Existing manual unlock keys still work unchanged; a product uses either a manual key or a quest ID, not both. Refresh the shop after completing/resetting a quest. Templates preserve both kinds of lock.
- Use matching Phase 2 JARs on client and server when enabling the new FTB task types; old worlds and templates retain the existing JSON schema. Do not downgrade a world containing Phase 2 quest types to a build without their registrations.

## Phase 2 validation
CI runs standalone and FTB-installed dedicated-server tests on both loaders, including native task registration, currency presentation/config export, direct quest requirement syntax, balance arithmetic, submission receipt replay and existing recovery checks. Dedicated boot checks cannot prove actual player interactions. See the pull request checklist for gameplay and non-OP multiplayer tests.


## Phase 3 development preview
Phase 3 builds on the tested Phase 2 commit from build #101. Existing shop.json, currencies.json, balances.json, manual unlock keys and FTB quest data are unchanged in format. The optional world/wtquestshop/settings.json adds shop branding, category presentation, purchase rules and exchange rates. Schema-one exports can include settings; old templates still work. Never downgrade an active Phase 3 economy to older code: older builds will not enforce Phase 3 rules.

### In-game administration
Open /wtshop, enter Edit mode, select Settings to configure the title, icon, category name/icon/colour and exchange rates. Category keys stay stable; edit a product's category field to create another tab. Save a product before opening Advanced in its editor. Choose player, team or global scope, cooldown seconds (0–2592000), additional currency costs (0 removes), and an optional command reward. Costs are added to the base buy price; a repeated currency ID is summed. Only a single scope is selected per offer; limits retain the original daily/weekly/lifetime modes. Cooldowns use that scope and real UTC time. Team scope requires supported FTB Quests and current team data; otherwise purchases fail closed. Team membership changes and administrator changes to scope can change which counter applies; old counters remain stored.

Players can search by item name, ID, category or primary currency, sort by name or primary currency/price, and filter to available products. Hover over a product for the full cost and restriction details. Refresh the shop after cooldown expiry, quest completion, or external changes. Options includes exchange rates and recent transaction history. The available filter cannot determine whether a player has sufficient items to sell.

### Rewards and exchange safety
Only permission level 2 administrators can configure settings. A command reward is optional, runs as the purchasing player at permission level 2 after a committed purchase, and accepts a restricted grammar: give @s namespace:item [count], effect give @s namespace:effect seconds [amplifier] [hideParticles], or experience add @s amount [points|levels]. No nested commands, other targets or arbitrary command execution. A dispatched command is not a guaranteed successful reward; no automatic refund or retry is attempted. A purchase still delivers its configured item. Treat imported templates as trusted administrator configuration.

Each exchange rate is a fixed integer debit/credit pair, applied once per click with an atomic ledger update. Profitable exchange-only cycles are rejected using exact arithmetic. Administrators must still design item prices, rewards and external mod economies to avoid economic arbitrage.

### Persistence and recovery
All currency deltas, scoped counters and cooldowns are checked and applied together after inventory preflight; the full ledger is flushed and atomically replaced. Purchases still use the conservative pending-trade marker and synchronous Minecraft saves. New purchases, sales and exchanges append per-player JSON lines to world/wtquestshop/history/<UUID>.jsonl. /wtshop history shows the latest ten entries; operators may use /wtshop admin history <online player>. Existing transactions.log is preserved but not migrated into the new history. Command reward dispatch status is recorded; interrupted trades require offline reconciliation and are never replayed automatically. Crash consistency across inventory, FTB, external command effects and the filesystem is not guaranteed. Preserve a complete stopped-world backup.

### Test status
Phase 3 is a development branch (0.4.0-alpha.1). Use matching client/server builds: the shop payload is now shop_view_v3 and NeoForge protocol 3 to prevent older GUIs from showing incomplete multi-currency prices. Fabric without the matching GUI channel can still use the chat fallback with full prices. Automated tests cover atomic wallet changes, shared-scope keys, cooldown/reset boundaries, command grammar, exchange cycles, history persistence and marker blocking. Dedicated server checks round-trip settings and reject invalid rewards and rates. Search/filter/sort rules also have independent tests. Two simulated teammates contend for the last unit using the same atomic purchase logic as the server; real FTB team membership and quest resets still need in-game validation. Real client interactions, non-OP multiplayer, team membership changes, FTB quest resets and abrupt interruption require gameplay testing before release.
