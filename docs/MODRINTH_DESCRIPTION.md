# QCloudy_Addition

**A bilingual, client-only Hypixel SkyBlock utility mod for Fabric.**

QCloudy_Addition combines readable maps, content-aware HUDs, fishing and hunting alerts, pet information, Century Cake timers, deployable expiry warnings, and a complete offline Attribute Shard guide and planner in one function-first interface.

> **Release 0.3.13** targets Minecraft 26.2 and 26.3. Choose the file for your exact Minecraft version and check the [installation requirements](#installation).

## Experimental unified editors

> **Caution: Unified Settings Editor and Unified HUD Editor are concept tests. They are disabled by default and are not yet stable.** Provider updates can change internal configuration or HUD structures without notice. Enable them cautiously, keep configuration backups, and verify every change in the provider mod's own settings/HUD editor. The provider's native editor remains authoritative.

When explicitly enabled and confirmed, QCA can discover recognised capabilities from installed SkyHanni, Skyblocker, Firmament, BabyZombieAddons, and Feesh builds. Settings and HUD scanning are separate, every scan or refresh requires a second confirmation, unknown branches fail closed, empty categories stay hidden, and a read-only Compatibility Gaps page lists recognised features QCA could not safely manage. These mods are optional and are never required for QCA to start.

## Highlights

### Changes since 0.3.12

- **SLAYER → Wolf Slayer → Wolf Slayer Helper** highlights your visible boss in cyan. In Sven T5 P1, an outline previews the target. The helper tints the confirmed host in P1 and P2 and checks ownership again after each cocoon from The Primordial. Use `/qcawolf status` for local diagnostics.
- The helper defaults to off. Upgrading from an Alpha with either highlight active enables the full helper, including possession checks. A disabled legacy master switch or a HUD-only setup keeps it off.
- **ITEMS & MENUS → Pets → Equipped Pet HUD** keeps the active pet across Dungeon transfers. If you rejoin the same run on the same account, QCA can restore a local record less than 10 minutes old without opening the Pets menu. The HUD labels it **Pet (reconnect cache)** until a live update takes over or the record expires.

> **Using the invisible boss’s position to identify a visible wolf may violate server rules.** Gyrokinetic Wand can group wolves too closely for reliable predictions. These changes have not been verified on a live Hypixel server.

### Attribute Shard Lab

- Offline catalog for all 324 Bazaar-listed Attribute Shards, including Chocobun, Folf, Flora, and Packrat, with per-ID icons, rarity and semantic game colours.
- Details include effect, family, skill, mob type, natural acquisition, capture/kill requirements, reviewed drop information, and Fusion-only status.
- Ordered Recipes and Uses pages, reverse relationships, clickable navigation, Special Fusion yields, Chameleon behavior, and alternative routes.
- Multi-step Fusion Tree, Materials Only totals, editable Shards/hour rates, Ironman planning, draggable Fusion Lines, and a per-profile Hunting Box warehouse.
- Bazaar-aware routes use QCloudy's bounded market snapshot. Opening the Planner performs one bounded asynchronous HTTPS read when prices are loaded. Acquisition cost uses instant-buy and liquidation uses instant-sell; unavailable prices remain unknown. Ironman and offline planning continue without the service.

### Dungeon Player Quick View

> **Validation boundary:** the backend is deployed separately from the mod. Fresh version-2 responses and the inventory-coverage fix were verified through a production query on 2026-10-16. The complete authenticated in-game Party Finder, PartyInfo, and automatic-command flow remains a separate validation step. Admission actions and every rule default off.

- When a new player joins the Dungeon Finder group, QCA analyzes that newcomer only and prints a colored Profile card; it does not scan other groups or profile existing party members. At the exact `Group Builder` confirmation click, it captures the selected Catacombs type/floor as a 15-second candidate and commits it only after Hypixel's exact queue-success line. QCA immediately prints the detected `F/M/E` floor or `Missing` so capture can be diagnosed before a newcomer joins. The card shows Catacombs, selected-Profile Secrets/average, five class levels plus Class Average, advertised-floor completions/fastest time, armor, selected weapons/pets, and historical-highest Magical Power. XP and native item details appear on hover; missing data is labelled.
- F1–F7 and M1–M7 have 14 fully independent policies; Entrance has none. Each floor can separately enable minimum completions, no duplicate class, maximum fastest time, minimum average Secrets, minimum historical-highest Magical Power, and required Wither Blade, Terminator, Golden Dragon, or Ender Dragon. Numeric rules keep an independent toggle and value. Every rule and the automatic-action master default off; enabling the master requires confirmation.
- Players already present at queue creation and ordinary/manual joins are trusted and never checked or kicked; their classes are used only for DUPE. Count, identity, or class uncertainty stops only DUPE with a concrete error while other rules continue. Departed/rejected players are removed from the tracked roster.
- PASS prints only Profile. An UNKNOWN-only outcome prints Profile plus reasons without a kick. An unavailable rule cannot authorize failure; a separate confirmed FAIL can still qualify while other rules are UNKNOWN. FAIL lists every confirmed failure and concurrent concrete error first, then may send `party kick <validated player>` only while fresh official PartyInfo proves local-leader role and target UUID membership and the own listing, floor, rules, session, and one-shot action are unchanged. Overlapping admissions use dispatch-based response deadlines and discard cancelled unsent requests. A scoreboard-only floor, Entrance, uncertain PartyInfo, or network failure cannot authorize a kick. The red underlined manual action remains on Profile cards.
- Evidence version 2 computes average Secrets from only the selected Profile's Dungeon Secrets and explicit F1–F7/M1–M7 completions. Entrance, totals, account achievements, and blood-mob compensation are excluded; confirmed Mage newcomers skip this rule. Older version-1 responses remain readable but keep this rule UNKNOWN. The service's inventory-coverage fix prevents ordinary inventory metadata from falsely marking weapon coverage incomplete; a missing or damaged real container still leaves absence unknown.
- The mod provides no generic `//pv` or `/qpv` Profile Viewer.

- Optional F7/M7 Terminal Middle Click defaults off. It replaces a normal left click with one middle click in Order, Name, Panes, Same Color and Melody. Select Color is unchanged. The player chooses the slot and timing.

### Chat and party controls

- Optional All/Party/Guild/Co-op channel buttons preserve the full draft and wait for Hypixel's acknowledgement before marking the channel active. Officer has a separate advanced switch; timeout leaves the channel unknown.
- Fast Party Commands give `!warp` and other commands separate audiences, an independent self-trigger switch, and a case-insensitive party-member whitelist. Friend/guild permissions require complete received lists; QCA does not refresh those lists automatically.
- Multi-value settings use expandable dropdowns instead of repeated click-cycling.

### HUDs, pets, and timers

- Equipped Pet HUD with authoritative received `petInfo` tier/UUID, SPECIAL/VERY_SPECIAL-safe Phoenix display, per-instance Precursor Drone state, verified pet/skin head, XP progress, skin, and held pet item.
- The Island Weather HUD recognizes received scoreboard icons on 11 supported islands using the current island. An icon alone supplies no countdown. Bounded Safari Eagle observations and Mango Dye Tree Gift alerts are also available.
- Mining tasks and powders, Torrhus and Galatea resources, Safari progress, Crimson Isle faction quests, and other panels render only when they have useful content.
- Century Cake menu via `/cake` or `/centurycakeeffect`, real-world 48-hour timers, grouped expiry notifications, and a directly clicked renewal action.
- Power Orb and Flare despawn alerts. Replacing a Flare resets its complete lifecycle; range, entity unloading, and failed uses are not treated as despawns.
- Fishing Ciallo cue for the local player's confirmed water or lava bite, disabled by default and deduplicated per hook.

### Maps and visual helpers

- Dwarven Mines overview with a continuous approximate X/Z projection. Y and scoreboard sub-location names are deliberately ignored, so bridges above The Mist do not switch layers or hide the marker.
- Three coordinate-aligned Glacite maps selected by elevation.
- Optional Fairy Soul waypoints, Ender Dragon outlines, Beeheemoth helper, Lasso REEL cue, Warden readiness, Tree Gift alerts, and other passive client-visible helpers.


## Installation

| Minecraft | Minimum Fabric Loader | Minimum Fabric API | Playable JAR |
| --- | --- | --- | --- |
| 26.2 | 0.19.3 | 0.154.2+26.2 | `QCloudy_Addition-0.3.13+26.2-Release.jar` |
| 26.3 | 0.20.1 | 0.166.2+26.3 | `QCloudy_Addition-0.3.13+26.3-Release.jar` |

Both builds require Java 25. Mod Menu is optional. Replace the old QCA JAR in `mods` with the playable JAR for your Minecraft version. Keep the `-sources.jar` outside `mods`.

Open QCA with `O`, Mod Menu, `/qca`, or `/qc`. `/qca`, `/qc`, `/qshard`, `/cake`, and `/centurycakeeffect` are local client commands.

## Release update notice

Beta 0.3.10 is the first published build containing this checker. The Release update notice is always enabled and is not a settings card. Alpha builds never contact the update endpoint. Beta and Release builds make at most one asynchronous HTTPS request per client process to QCloudy's stable Release manifest after the first world join. Only a newer stable Release with an exact JAR for the running Minecraft version can trigger one toast and one local chat message; Alpha and Beta builds are never offered as update targets. The message links to QCloudy's download and changelog pages. QCA does not download, install, replace, or launch a mod file.

The request sends no Minecraft username, UUID, server address, profile, mod list, gameplay data, telemetry identifier, token, or cookie. Normal HTTPS still exposes the connecting IP address and `QCloudy_Addition/<version>` HTTP User-Agent to the website server. Network or validation failure is silent and is not retried during that client process.

## Client-only boundary

QCA reads information already delivered to the client plus bounded Dungeon-newcomer and Shard-price requests to its fixed transformed-data origin. It does not automate movement, clicks, combat, fishing, captures, Fusions, or reconnect loops; it has no telemetry, automatic downloader/updater, or hidden chunk request. The mod has no client Hypixel API key and never directly calls authenticated Hypixel profile routes. It uses only fixed `https://api.qcloudy.net` routes (no redirects, bounded response), the official Mod API's Hello/Location and admission-only PartyInfo packets, and the stable Release-manifest request disclosed above. A Dungeon request reveals the connecting IP, QCA User-Agent, newcomer name, and optional advertised/queued floor to QCloudy's server, but sends no Minecraft session credential, server address, mod list, chat, coordinates, cookie, party roster, or telemetry identifier. The separately opt-in admission rule is the documented exception to otherwise manual party removal: after confirmed FAIL and all final guards, it can send one `party kick <validated newcomer>` to the Minecraft server.

Terminal Middle Click replaces an eligible physical click with one standard container action. It does not choose answers, time Melody, or repeat clicks.

The always-available local `/th` and `/helia` shortcuts send `warp torrhus` and `chapter torrhus` only when the player enters those shortcuts; the Century Cake renewal action sends `visit northwestcloudy` only when its chat action is clicked. Separately enabled party/chat tools can send their documented Party, private-message, Stream, coordinate, Dungeon, and Kuudra command payloads only after their own master/child switches, sender scope, exact parser, player resolution, and cooldown gates permit them. These tools never simulate a click, move the player, or use an item.

## Compatibility and disclaimer

QCloudy_Addition runs without SkyHanni, Skyblocker, Firmament, BabyZombieAddons, Feesh, JEI, or Mod Menu. Optional adapters use capability discovery instead of an exact-version whitelist, but this cannot make undocumented third-party internals stable; unsupported structures are omitted.

All Minecraft modifications are used at the player's own risk. QCloudy_Addition is an independent community project and is not affiliated with or endorsed by Hypixel Studios, Mojang Studios, or Microsoft.

- Website: [qcloudy.net](https://qcloudy.net/)
- Downloads: [qcloudy.net/download](https://qcloudy.net/download/)
- Source: [GitHub](https://github.com/northwestcloudy/QCloudy-Addition)
- Issues: [GitHub Issues](https://github.com/northwestcloudy/QCloudy-Addition/issues)
- Wiki: [GitHub Wiki](https://github.com/northwestcloudy/QCloudy-Addition/wiki)
