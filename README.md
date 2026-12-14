# WT Quest Shop 0.2.0-alpha
Minecraft 1.21.1 / Java 21 / Fabric and NeoForge. Shared Mojang-mapped Java sources with two loader-specific Gradle builds. This is source, not an installable mod jar. No Minecraft runtime or dependency compilation has been performed.

## Build
Install JDK 21 and Gradle 8.13 (not bundled). In this directory run `gradle :fabric:build :neoforge:build`. Jars should appear in each loader's build/libs folder if compilation succeeds. Fabric requires Fabric API. Use only the jar matching the loader. Test in a disposable world first.

## Commands
- `/wtshop` opens the graphical shop (use `/wtshop chat` for the old chat view)
- `/wtshop balance coins`
- `/wtshop buy iron` / `/wtshop sell iron`
- `/wtshop grant @s coins 100` (permission level 2)

## FTB Quests
Add a Command Reward, set permission level 2, and configure `wtshop grant @s coins 100`. Confirm that the reward executes as the claiming player in your FTB Quests version; if not, use its documented player targeting option. Test as a non-OP and with two players. Do not give players access to grant. Native reward types and quest-book sidebar are not implemented yet.

## Configuration
Run `/wtshop` to generate `<world>/wtquestshop/shop.json`. Edit this JSON to add offers; each has id, item, count (1–64), currency, buy, sell, category. Zero disables that trade direction. IDs and currencies use lowercase letters, digits, underscores. Balances are per player UUID and currency in balances.json. Configuration is read each time. Back up both world and ledger; atomic replacement of the ledger is not an atomic commit with Minecraft player saves, so a hard crash can cause inventory/ledger mismatch. Do not deploy publicly before crash recovery and multiplayer tests. Selling currently accepts only default item components to avoid accidental sale of customized items.

## Not yet implemented
Native FTB reward/task registrations, sidebar button, graphical shop editor, quest locks, purchase limits, physical currencies, transaction journal, and automated Minecraft integration tests. This initial build uses existing FTB command rewards and an independent FTB-inspired GUI to avoid unverified FTB API hooks. No Architectury runtime is needed; shared sources are compiled independently by both loaders.

## Interface alpha
Dark chapter-style category sidebar, buy/sell tabs, search, paged item cards, real item icons/tooltips, currency summary and refresh. The server sends a bounded shop snapshot; purchase buttons execute the existing validated server commands. Both sides need matching builds on NeoForge. Fabric clients without the payload channel fall back to chat. No direct FTB sidebar registration yet. Test with a dedicated server, low GUI resolutions, multiple currencies and modded items.
