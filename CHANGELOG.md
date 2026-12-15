# Development preview — release preparation
- Add validated portable shop template export and automatic seeding of unconfigured worlds.
- Add custom currency definitions and starting balances, in-game offer/currency editors, item picker, unlock keys and lifetime/daily/weekly purchase limits.
- Distinguish quest locks from purchase limits in the shop.
- Add progression unit tests and dedicated server boot/command smoke checks for both packaged loader builds.
- Validate currencies and offers on the server; reject undefined currencies and atomically write initial shop configuration.
- Allow administrative configuration commands from console without client GUI calls.
- Known limitations: native FTB types, multiplayer gameplay, Fabric gameplay and crash recovery still pending. No public stable release yet.

# 0.2.0-alpha
- Added FTB-inspired graphical shop with category navigation, search, buy/sell tabs, item previews, paging and live balance snapshots.
- Added Fabric and NeoForge clientbound networking.
- Retained `/wtshop chat` fallback and server-validated trades.
- Rewrote command registration to fix the 0.1.0 compiler syntax error.
- Added bounded configuration and snapshot sizes.
- Native FTB quest-book button and editor remain future work. Compilation and gameplay testing pending.
