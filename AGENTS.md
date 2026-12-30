# The Everything Shop

Andrzej's Starsector mod: the Gate of Babylon, a nebula hidden in hyperspace whose stations sell
everything (every hull, weapon, wing, AI core, special item, blueprint, modspec and Exotica item).
It grew out of the Babylon edition of Massacre's Extra Submarkets and was released as its own mod
in 1.0.0 (before that, versions 3.1 to 3.2.1 were "Extra Submarkets - Oddisz+Babylon ED"). These
instructions apply to this repository, including when it is opened without the parent mod
workspace. The workspace `AGENTS.md` one folder up governs Git identity and communication.

## Venolio

Tasks and history: the mod's board in the author's Venolio app (space Local files, page Starsector
mods), database `8f200b04-6a93-4697-b36f-3d0934ed5cd9` (ticket ids still start with ESM). Working
rules and game API notes: **Claude Information** (database `403b0ef6-5c01-4432-a3d3-5e6384ec98c2`),
starting with "Start here: working on Starsector mods through Venolio". Read the board before
working, give every task a ticket and keep it current. Venolio shows no ticket numbers yet, so find
a ticket by its title. Notion is no longer used (since 2026-12-08). The Venolio tools
(`mcp__venolio__*`) are deferred: load them with ToolSearch first.

Update the board during the work, not only at release time. Before changing files, put the message
on its ticket: a new request gets a new ticket (In progress), and a problem the author reports on
Needs Human Test work moves that ticket to Changes Requested with the notes quoted. Before ending
the turn, update the ticket's body (What was done, How, Commits, Test list) and its Status, Version
and End date. Read the board with `query_database` on the database id above, and open a ticket with
`fetch` or `get_page`. The workspace `AGENTS.md` has the full routine.

## Essentials

- id `the_everything_shop`, Java package `theeverythingshop`, ids prefixed `tes_`. Build with
  `python build.py`: it compiles `jars/TheEverythingShop.jar` with `javac --release 17` against the
  game and the library mods in `D:\Games\StarSector0985\mods` (MagicLib, LazyLib, LunaLib, Nexerelin,
  and Exotica Technologies, Station Augments and Exiled Sector as compile-only), then stages `TheEverythingShop/` and writes
  `TheEverythingShop-<version>.zip` in the root. `--jar-only` stops after the jar.
- Release metadata: `mod_info.json`, `the_everything_shop.version` (registered in
  `data/config/version/version_files.csv`), `changelog.txt`. GitHub repo
  `andrzejsokolowski/starsector-the-everything-shop`. Forum topic 36286
  (https://fractalsoftworks.com/forum/index.php?topic=36286), `modThreadId` in both metadata files.
- The nebula and its stations are generated in `onNewGameAfterProcGen`. `GateOfBabylon.updateExistingSystem`
  runs on every load and brings older saves up to date: The Treasury (`tes_treasury`) circles the jump
  point in the middle, the RogueLike Shop (`tes_roguelike`) is built when Exiled Sector is on, and no
  station keeps an open or black market. Other changes to the nebula need a new save.
- The AI Cores shop (`tes_ai_cores`, `ExtraStoreAICores`) is a Treasury tab since 1.2.1 (it was on [REDACTED]). The tag v1.2.0
  points at the 1.1.0 commit by mistake and has no release; 1.2.1 is the first release with these changes.
- Chicken (from Chicken's Tech Shop) was removed in 1.0.0; nothing of that mod is left. Treasury
  prices follow the player's standing with the Independents (`TreasuryShopBase.getTariff`).
- The original stores (AI, Elite, General Trade) and the nebula generator started as Massacre's
  code; the mod_info author line credits him.
- Exotica Technologies is touched only by `theeverythingshop.compat.ExoticaBridge`, through
  `ExoticaCompat`, which catches `LinkageError` so a missing or different Exotica fork just closes
  the Exotica shops.
- Exiled Sector is touched only by `ExiledSectorBridge` through `ExiledSectorCompat` (same pattern,
  compile-only). Hull items, subroutines and star charts are rolled by Exiled Sector's own code
  (`ItemData.rolled`), so it always recognises them; its other items are plain and sorted into the
  RogueLike Shop's six tabs by id (`RoguelikeShopBase.kindOf`).
- Station Augments is touched only by `StationAugmentsBridge` through `StationAugmentsCompat` (same
  pattern), to hide Station Augment blueprints the player already knows. Compile-only too.
- 1.3.0: Home Furnishings (`tes_furnishings`, `GateOfBabylon.FURNISHINGS_ID`) is built when Landlordsector
  (`landlordsector`) is on, also in an older save (`updateExistingSystem`). Its one shop, Furniture
  (`tes_furniture`, `HomeFurnishings`, LunaLib `tes_enable_furniture`), sells every special item whose id starts
  with `lls_`, so new Landlordsector items show up without a change here. No code link to Landlordsector.
- Shops that are `EmptiedForSave` (Treasury, AI Cores, and since 1.3.1 the ship, AI ship, weapon and fighter procurement stations)
  are emptied in `beforeGameSave` and filled again on the next visit, so their stock never bloats a save. A new shop that only
  restocks fixed goods should be one too. Player storage is never emptied.
- Blueprints and Hullmod Specs sell one of each and remember what the player bought there
  (`TreasuryShopBase.boughtKeys`, saved with the game); every Treasury shop sorts by mod, then name.
- Which special items are sold: `theeverythingshop.items.SpecialItemRules` (plain items),
  `DataItemStock` (items that need data), `data/config/the_everything_shop/excluded_items.csv`
  (never sold).
- The shop tab pictures `graphics/factions/tes_shop_*.png` are drawn by `python tools/make_shop_icons.py`
  (gold on navy, like the mod icons). No Chicken's shop art is left. Exotica shops cost ten times the
  Treasury price (`TreasuryExotics.PRICE_MULT`).
- Andrzej installs releases through his mod manager. Do not copy into the game folder.
- In PowerShell, run any cleanup that uses `Remove-Item` as its own command, apart from commands
  naming `C:\Program...` paths (the sandbox blocks the combination).
