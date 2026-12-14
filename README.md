# WT Quest Shop 0.1.0-alpha
Minecraft 1.21.1 / Java 21 / Fabric and NeoForge. Shared Mojang-mapped sources. Source only; Minecraft compilation and runtime testing are pending.

## Build
Install JDK 21 and Gradle 8.13. Run `gradle :fabric:build :neoforge:build`. Jars appear in each loader's build/libs if successful. Fabric requires Fabric API.

## Commands
- `/wtshop` clickable chat shop
- `/wtshop balance coins`
- `/wtshop buy iron` / `/wtshop sell iron`
- `/wtshop grant @s coins 100` (permission level 2)

## FTB Quests
Use a Command Reward with permission level 2 and `wtshop grant @s coins 100`. Verify claiming-player targeting and non-OP behavior.

## Configuration
Run `/wtshop` to generate `<world>/wtquestshop/shop.json`. Offers contain id, item, count (1–64), currency, buy, sell, category. Zero disables that direction. Balances are per player UUID in balances.json. Back up world and ledger; crashes can cause inventory/ledger mismatch. Test before public deployment.

## Pending
Native FTB reward/task types, sidebar, GUI/editor, quest locks, purchase limits, physical currency, transaction journal and integration tests.
