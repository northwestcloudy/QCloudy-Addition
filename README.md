# QCloudy_Addition

QCloudy_Addition is a client-only Fabric mod focused on readable SkyBlock maps, compact objective HUDs, client-side visual helpers, pet information, inventory quality-of-life tools, and opt-in party/chat utilities. The mod is bilingual, English-first, and keeps Hypixel-provided names in their original form. **Release 0.3.13** targets Minecraft 26.2 and 26.3.

## Changes since 0.3.12

- [Wolf Slayer Helper](docs/FEATURES.md#wolf-slayer) highlights your visible boss, previews Sven T5 P1 targets and marks the confirmed host in P1 and P2. After each cocoon from The Primordial, QCA checks ownership again. Find the switch under **SLAYER → Wolf Slayer → Wolf Slayer Helper**. It defaults to off. Upgrading from an Alpha with either highlight active enables the full helper, including possession checks.
- The [Equipped Pet HUD](docs/FEATURES.md#71-equipped-pet-hud) keeps your pet visible during Dungeon transfers. Rejoining the same run on the same account can restore the last confirmed pet from a local record less than 10 minutes old. You can leave the Pets menu closed.

**Using the invisible boss’s position to identify a visible host may violate server rules.** Grouping wolves with Gyro can make predictions unreliable. These features have not been verified on a live Hypixel server.

## Quick links

- [Feature list](docs/FEATURES.md)
- [Implementation notes](docs/IMPLEMENTATION.md)
- [Modrinth description](docs/MODRINTH_DESCRIPTION.md)
- [Changelog for Release 0.3.13 and earlier versions](CHANGELOG.md)
- [Version and artifact naming](docs/VERSIONING.md)
- [Validation](docs/VALIDATION.md)
- [Compliance](docs/COMPLIANCE.md)
- [Dungeon quick-view and market privacy](docs/PRIVACY.md)

Default language: English. Press `O` (rebindable under Controls → Key Binds → QCloudy_Addition) or use `/qca` or `/qc` to open the client-side settings, then switch to Simplified Chinese at any time. These settings aliases are registered only when their client-command names are free, open a local screen, and send nothing. The separately configured party/chat aliases are documented below.

The language option translates QCA interface labels only. Hypixel location names, task names, pets, skins, accessories, items, and player-renamed HOTM slots remain in their original client-received form.

## Release-only update notice

QCA's update notice is always enabled and deliberately has no settings card. Alpha builds never schedule or perform an update request. Beta and Release builds make at most one asynchronous HTTPS `GET` per client process, after the first world join, to `https://www.qcloudy.net/assets/data/release-manifest.json`. The response is accepted only when it is a valid stable `Release` manifest with a higher monotonic release sequence and exactly one playable Release JAR for the running Minecraft version. Beta, Alpha, malformed, wrong-version, Sources-only, duplicate, or untrusted-URL results fail closed and never become an update target.

When a newer Release is confirmed, QCA shows one vanilla toast and one local clickable chat message linking to `https://qcloudy.net/download/` and `https://qcloudy.net/changelog/`. It never downloads, replaces, or launches a JAR. The request includes no Minecraft username, UUID, server address, profile, mod list, gameplay state, telemetry identifier, or authentication token. As with any ordinary HTTPS request, the web server can observe the connecting IP address and the `QCloudy_Addition/<version>` HTTP User-Agent.

## Unified SkyBlock mod controls — experimental concept test

> **Caution:** The Unified Settings Editor and Unified HUD Editor are concept tests. They are disabled by default, are not yet stable, and can stop recognising individual fields after a provider mod updates. Enable them cautiously, keep configuration backups, and verify every write in the provider mod's own settings or HUD editor. The provider-native editor remains authoritative.

QCA can act as one function-first settings and HUD editor for its own features and installed builds of **SkyHanni**, **Skyblocker**, **Firmament**, **BabyZombieAddons**, and **Feesh**. The separate **Unified Settings Editor** and **Unified HUD Editor** master switches are both disabled by default and can be enabled independently. Every provider scan requires a second confirmation: the first enable without a valid session snapshot and every **Refresh** action open a scope-specific dialog before any work starts. Cancelling the first dialog leaves that master off; cancelling Refresh preserves the last validated snapshot. Restoring an enabled master after restart never starts a silent scan. Confirmed scans open a live progress page. The settings page reports only manageable settings, while the HUD page reports only manageable HUDs. Opening the normal settings menu does not rescan, uninstalled providers are not listed, and disabling both switches cancels pending work and releases the session snapshot. QCA probes live provider capabilities rather than enforcing an exact-version whitelist, so recognised compatible branches can remain available after a provider update while unknown or changed branches are omitted.

Native paths and verified classification rules run first. Only provider functions that are still uncategorised are passed to a small deterministic local metadata classifier. It uses fixed weights and a confidence threshold, runs without a model download or network connection, and never decides that two functions are equivalent or writes a provider value.

When several supported mods implement the same exact function, QCA shows one card. Right-clicking that card puts the provider selector first and then shows the safely editable native settings of the selected provider. Enabling the card enables the selected implementation and disables only its exact equivalents; nearby price, profit, tooltip, or tracker features with different purposes are not merged. Values are written to the provider's live configuration and saved through that mod's own save path. QCA never edits an unloaded mod's configuration file.

The existing **Edit HUD** screen also includes enabled HUDs owned by the selected compatible provider. External panels are labelled with the provider name; dragging or resizing writes the native position/scale only when the mouse is released. This experimental editor exposes validated Boolean, enum, bounded numeric, position, and scale values. Provider-specific compound color/keybind objects remain in their native editors until a safe adapter is implemented.

The top-level order is **General, Maps, Items & Menus, Combat, Dungeons, Slayer, Mining, Farming, Foraging, Fishing, Hunting, Rift, Events**, but a category is hidden when no QCA or discovered provider feature belongs to it. Safari is a Hunting subgroup, Garden is a Farming subgroup, Crimson Isle/Kuudra are Combat subgroups, and Fishing's bite cue is grouped under **Bite Alerts** rather than a duplicate Fishing heading. Every feature has one owner and appears once.

## Feature categories

### General

- **Show Own Name Tag** (from **0.3.14-alpha3+26.3**) is off by default. Enable it under **General → HUD** to see your name in both third-person views, with the colors, prefix, suffix and below-name score supplied by the server.
- [**Player Appearance**](docs/FEATURES.md#player-appearance) (from **0.3.14-alpha4+26.3**) lets you adjust third-person proportions and each first-person hand under **General**. **0.3.14-alpha5+26.3** adds Chibi and Small presets, per-page resets and shortcut controls. It also fixes armor scaling, item grip and name tag height while crouching.
- **Middle Click /ld** (from **0.3.14-alpha2+26.3**) is off by default. Enable it under **General → Commands** to use the mouse wheel button for `/ld` in place of Pick Block while all menus and chat are closed in Hypixel SkyBlock.
- **Manual Reconnect** — adds one vanilla-sized `Reconnect` button to connection-failed and disconnected screens. The target is captured when the normal connection attempt begins, so the button also works after an initial failure. It reconnects only after the player clicks it; there is no timer, loop, retry counter, command, or automatic join.
- **Dungeon Player Quick View and admission rules** — when the exact Dungeon Finder message reports that a new player joined the dungeon group, QCA analyzes only that newcomer and prints a colored chat card. It shows Catacombs level, total Secrets and one-decimal average Secrets, all five class levels plus a one-decimal Class Average, the advertised floor's run count and fastest completion, four armor slots, Wither Blade/Terminator and Golden Dragon/Ender Dragon presence, and historical-highest Magical Power. The class row follows Odin's compact visual order—Archer/Berserk/Healer/Mage/Tank—as class-colored numeric levels separated by `/`; hovering a number identifies the class and shows exact XP. At the exact left-click on `Group Builder`'s emerald-block `Confirm Group`, QCA reads that same menu's `Select Dungeon Type` and `Select Floor` selections. The result remains an inert 15-second candidate until Hypixel sends the exact queue-success line, then QCA prints the detected `F/M/E` floor—or `Missing`—in chat immediately. A later own Party Finder listing, proven by its delist control, can confirm or replace the cached floor; search settings and unrelated menus are rejected. A scoreboard floor is display-only fallback and cannot authorize an automatic action. Players already present when the listing is created and ordinary/manual party joins are trusted: QCA never profiles, rejects, kicks, or prints them, but tracks their classes for DUPE. Exact Party Finder newcomers remain pending until they pass. F1–F7 and M1–M7 have 14 separate policies with no inheritance and no Entrance policy. Each floor can independently enable minimum floor completions, no duplicate class, maximum fastest completion time, minimum average Secrets, minimum historical-highest Magical Power, and requirements for a Wither Blade, Terminator, Golden Dragon, or Ender Dragon. Numeric rules have their own toggle and value; every rule and the automatic-action master default off, and enabling that master requires confirmation. A confirmed Mage skips average Secrets. Turning off Dungeon Quick View stops both the Profile and admission paths; leaving admission off or all rules off still prints the ordinary Profile. Entrance likewise stays Profile-only. A pass prints only the Profile card. An UNKNOWN-only outcome prints the Profile plus concrete reasons without a kick. An unknown/private/stale/incomplete rule cannot authorize a failure, but can coexist with an independent confirmed failure. A confirmed failure first lists every failed rule and any simultaneous evidence errors, then—in the same client-thread decision turn—sends `party kick <validated player>` only if a fresh official PartyInfo snapshot still proves the local player is leader, the target UUID is present, and the same own listing, floor, rules, session, world, and one-shot action remain valid. When admissions overlap, the per-ticket response timeout starts at physical PartyInfo dispatch instead of enqueue, and cancelled unsent tickets are removed. The red underlined manual kick action remains available on Profile cards.

The quick view contacts only `https://api.qcloudy.net`; the mod never contains or receives the private Hypixel API key and never connects directly to authenticated Hypixel profile endpoints. One bounded response supplies the whole card. The client coalesces identical requests and caches successful results for Profile display for 60 seconds; enabled automatic decisions bypass that completed cache and use a separate ten-second local evidence window. The service caches player/Profile sources for two minutes with a ten-minute stale-on-technical-failure ceiling so repeat joins appear quickly without silently turning absent data into zero. Evidence version 2 computes average Secrets from the selected Profile's own `dungeons.secrets` divided by exactly its F1–F7 and M1–M7 completions; Entrance and aggregate counters are excluded. A confirmed Mage skips that rule. During deployment transition, evidence version 1 remains readable but its average is forced to UNKNOWN. The backend is deployed separately from the mod. A production query on 2026-10-16 verified fresh version-2 evidence and the inventory-coverage fix; the complete authenticated in-game Party Finder, PartyInfo, and automatic-command flow remains a separate validation step. The MP rule uses the selected Profile's reported historical-highest MP because the source does not expose a trustworthy live-current total.

### Maps

- **Fairy Soul Waypoints** under **Maps → Waypoints** shows pink beams in Torrhus Canyon and Critter Safari. Starting with **0.3.14-alpha1+26.3**, the same switch also covers the Hub, Golemforge and Deep Caverns. QCA remembers confirmed finds per profile.
- **Dwarven Mines Map** — the supplied single-layer overview with 12 individually shaped region blocks and a live red player arrow. One continuous approximate transform maps the local player's real-time X/Z across the complete background; Y and scoreboard sub-location names are deliberately excluded, so bridges above The Mist cannot make the marker jump between regions. Point-of-interest labels remain English.
- **Glacite Tunnels Layer Map** — low, middle, and high tunnel images share one coordinate system. The displayed layer changes at Y 126 and Y 143; the live arrow remains spatially consistent between layers. Generated English point-of-interest cards use collision avoidance so nearby locations never overlap.

### External resource packs

**0.3.14-alpha11+26.3** supports `.qca.zip` packs and keeps support for the original `.qca` format introduced in **0.3.14-alpha9+26.3**. Put the pack directly in your instance’s `resourcepacks` folder and enable it under **Options → Resource Packs**. Keep the file intact. If your file manager hides known extensions, `Example.qca.zip` appears as `Example.qca` with the ZIP icon.

Packs are distributed separately and apply globally while selected. In **0.3.14-alpha12+26.3**, compatible packs can recognize SkyBlock chest menus by their contents regardless of title and hide unused slots while keeping buttons, input slots and the player inventory. See [external resource packs](docs/FEATURES.md#external-resource-packs).

**0.3.14-alpha10+26.3** matches textures by Minecraft item ID. Paper, arrows and drills keep their original models, and Katana mappings still apply.

In **0.3.14-alpha13+26.3**, rune effects such as the flowers from Flowing Fall keep their original models. Equipment with a rune still uses the selected pack.

In **0.3.14-alpha15+26.3**, menu icons, explorer maps and item particles keep their distinct models. Shortbows show cooldowns, daggers show their attunement and watering cans show when they are empty.

### Slayer

Under [**SLAYER → Wolf Slayer**](docs/FEATURES.md#wolf-slayer), **Wolf Slayer Helper** controls your boss and possession highlights. From **0.3.14-alpha8+26.3**, you can enable **Hide extra Wolf Slayer tags** independently. It hides summoned wolves’ nameplates and the `SLAYER BOSS` owner lines attached to wolf bosses or summons in SkyBlock. This applies to your encounters and other players’ encounters. You still see each boss’s name and health, including Packmaster Soul in T5. Both settings default to off.

### Mining

- **Mining Tasks & Powders** — displays the `Commissions:` and `Powders:` widgets already received in the player list. Every task uses its full, untruncated name and a separate progress bar. A bar ends at approximately the widest complete task name instead of stretching across the fixed panel; normal and bold styles are measured exactly, with enough room reserved for the full progress value. Progress defaults to one-decimal percentage mode and can be changed to current/target mode in the feature settings. Exact server-provided counts take priority; otherwise known targets are derived from the documented commission definition, while unknown future tasks safely remain percentages. An optional, default-on `HOTM: <slot name>` line caches the selected Heart of the Mountain loadout name observed in the slot/loadout menu. It supports Dwarven Mines, Crystal Hollows, Glacite Tunnels, and Glacite Mineshafts and separately shows Mithril, Gemstone, and Glacite Powder.

### Crimson Isle

- **Faction Task Tracker** — while on Crimson Isle, reads only the received `Faction Quests:` Tab widget and shows every original quest name, required amount, and the server's `✖`/`✔` status without shortening or translating it. It is a separate, default-on feature and shares the mutually exclusive task HUD position/style with the mining tracker.

### Foraging

- **Torrhus Chapter & Resources** — one wrapped, non-truncating HUD for the current Helia Chapter/task/progress plus Forest Whispers, Desert Whispers, Forest Essence, Safari Essence, Sweep, and Forest Fortune. Tab and scoreboard are parsed as separate bounded sources so a later `SB Level` fraction cannot become the Chapter task. The real `Helia's Chapters` overview and chapter-detail inventory layouts are supported, as are short split chat blocks. Confirmed absolute values are cached separately for each Minecraft account and received SkyBlock profile, survive reconnects, and change only when the client observes a newer value; stale non-Chapter tasks from older configs are repaired on load. Chat gain messages remain bounded additive updates. Safari Essence is intentionally not repeated inside Critter Safari. Optional completed-count, total-progress, and next-unlock rows default off.
- **Tree Critter Timer** — default-on and independently switchable. It reads the nearest visible `Critter in: 26m 47s` Tree Protection Order nameplate and adds that exact countdown to the combined Hunting HUD. It does not start a guessed local timer, so Fun-Sized (60m), Family-Sized (30m), Jumbo (15m), Behemoth (instant), Honeycomb Artifact acceleration, Honey Serendipity instant procs, and future server-side modifiers remain accurate.
- **Miria Contest** — parses received scoreboard/Tab tier lines such as `COMMON with 151` and `Uncommon requires +99`, then shows the next bracket, exact remaining score, and estimated Safari Ticket only in the combined Hunting HUD. It does not inject into the right sidebar or duplicate its contest timer.
- **Benefactor & Tree Gifts** — Benefactor state is merged from bounded Tab/scoreboard blocks, the already-open Forest/Desert Temple menu, and the player's exact received donation message. Multi-day donations, countdowns, temple-specific effects, expiration, and account/profile persistence are supported; a newly received donation is protected from a briefly stale open menu. Rare Tree Gift rewards are read from the player's exact personal reward-summary hover and from exact bonus rows inside that same bounded, ownership-proven gift block. This also consumes raw client-received messages canceled by compatible chat compactors; a nearby player's public drop line by itself never arms an alert.
- **0.27.2 reward/text compatibility** — Mango Dye is a default-on, individually switchable rare Tree Gift reward. A strict helper also recognizes only a leading `[Lv N]` mob tag, including comma-separated levels, so new Hunting entities can expose their received level without treating free-form `Level` text as evidence.

### Fishing

- **Fishing Bite Sound** — an opt-in local cue for Hypixel's short bite window in water or lava. It prefers the local player's directly owned Fishing Hook and uses a short post-cast association window for Hypixel lava hooks whose owner link is absent, then requires the exact visible `!!!` marker beside that hook. QCA observes the received marker metadata immediately and retains a tick scan as fallback, so a short-lived final marker is not lost between ticks. It plays the bundled Ciallo OGG once per hook and has an independent 0–100% volume slider at the 64% default. It never casts or reels automatically. Its collapsible subgroup is named **Bite Alerts**, avoiding a redundant `Fishing → Fishing` hierarchy.

### Hunting

- **Beeheemoth & Lasso cues** — detects only the reference-mod signature of a scale-9 Bee. Its vanilla outline is default-on with the shared RGB/HSV color picker, while a yellow beacon marks the first visible spawn position until the player comes within 10 blocks, receives their own Beeheemoth capture confirmation, or the entity disappears. Bee sounds spatially associated with that scale-9 entity—including its short spawn/capture window—have their own default-on 64% volume control; ordinary Bee sounds elsewhere are untouched. A separate default-on, 64%-volume cue plays once when the local player's visible Lasso state changes to the exact `REEL` label.
- **Critter Behavior Assistant** — center-screen prompts for documented special Critter mechanics, with bounded suppression after the received capture confirmation.

### Safari

- **Safari Run Dashboard & Critterdex** — session Shards, timer, Ticket Tier, four-biome progress, and complete current-biome captured/missing lists across the official 37 Critters.
- **Cold, Doomspiral, Critter, Snoozle, and Wumpa helpers** — two configurable Cold warnings (80/90 by default), an immediate red nearest-loaded-campfire beacon above the first threshold that closes once Cold begins falling, a 4-Soothing-Incense warning, a dedicated Doomspiral Warden capture-ready alert, official Shard-rarity real-entity Critter outlines, and an optional red Wumpa motion/collision projection. The Wumpa HUD accepts personal and teammate Loot Share captures for its eight Icy party prerequisites, then replaces the checklist with `Wumpa: Spawned`; projection follows the real Ravager body. A separate default-green RGB option overlays only nearby exposed `Cobbled Deepslate + Tuff` Snoozle wall faces. Armor Stand capture props are excluded from highlighting to prevent support-body outlines. Wumpa route prediction defaults off; the remaining helpers default on.
- **Sparkling, Floor Drop, and Quest Item assistants** — center alerts and read-only HUD state from received chat, visible names/entities, nearby already-loaded String blocks, and local inventory. Sparkling outline color is editable.
- **Safari Belt details** — embeds all four locally observed Cavern/Forest/Haunted/Icy milestone levels and received attribute bonuses in the actual belt tooltip. Split title/lore menu layouts are supported; confirmed levels are saved per account/profile and only increase when a higher observed level is received.
- **Eagle status** — an optional section of the Safari HUD shows unlock, presence, and tier only after the client directly observes them in the Safari Essence Shop or bounded Safari widget text. It does not infer ownership from an arbitrary nearby Eagle, and the state clears with the Safari/world session.

Foraging and Hunting are separate top-level settings categories, while Safari is a collapsible subgroup owned only by Hunting; Fairy Soul waypoints live only under Maps. Every feature card has exactly one owner. All related warnings use center titles. Every alert feature owns its own default-on 64% sound and continuous 0–100% volume slider; General also has a master mute. The combined HUD has its own persisted appearance, scale, and position in **Edit HUD**.

### Events

- **Island Weather HUD** — reads the received scoreboard weather symbol together with the current island. It supports all 11 weather islands, keeps the panel through brief icon blinking, and expires missing scoreboard evidence after 15 seconds. Island/world changes clear it immediately; unknown symbols and Glacite Mineshafts never receive guessed weather. A symbol does not supply a remaining-time countdown.

### Combat

- **0.3.14-alpha12+26.3** Turn on **Hide regular mob nameplates** under **Combat → Combat Visibility** to reduce clutter from mob names and health in SkyBlock. It defaults to off. Bosses, minibosses, special mobs, recognized quest targets and unknown labels keep their original appearance. **0.3.14-alpha15+26.3** also recognizes regular mobs with type icons before their names.

- **Ender Dragon Highlight** — puts Hypixel Ender Dragons in the vanilla outline pipeline while the scoreboard location is The End or Dragon's Nest. The outline color is selectable from red, yellow, cyan, green, purple, and white.
- **Power Orb & SOS Despawn Alert** — the four Power Orbs use exact player-owned despawn chat lines. Warning/Alert/SOS Flares use exact item IDs plus the successful placement sound to start a three-minute local lifecycle. Replacing a Flare resets the complete three-minute timer and invalidates the old expiry. Failed uses, entity unload, distance, and buff range do not trigger an alert. Power Orb, Flare, center text, sound, and volume are independently configurable; sound defaults to 64%.
- **Century Cake Effect Expiry Alert** — one default-on master switch tracks all 20 received cake refreshes for 48 real-world hours, merges simultaneous expiries, and shows a center title plus an underlined chat action. `/cake` and `/centurycakeeffect` open the local timer screen; clicking the chat action runs `/visit northwestcloudy`.

### Pets

- **Equipped Pet HUD** — uses summon/despawn/Autopet chat notices for immediate state changes, then treats the received `Pet:` Tab widget as the source of truth. It constructs a plain player head from QCA's bundled verified profile and never adds synthetic `petInfo`, so another mod cannot replace the HUD icon with an unrelated item model. Dynamic skin-family frames—including all published Baby Spinosaurus variants—map back to their real skin. The HUD never shortens a pet, skin, XP, or accessory line with an ellipsis; bold text is measured before sizing. Current-level and max-level XP lines are independently switchable and default to on, while the max-level line is automatically hidden for a maxed pet without hiding its held item. A held item confirmed through the Pets menu, Tab, or received chat is retained locally across reconnects. Optional skin-name and cosmetic-overflow-level display are enabled by default. Ancient Golden Dragon overflow levels are derived only from received total/overflow XP. Received Pets-menu `petInfo` now supplies the authoritative tier and concrete pet UUID. SPECIAL/VERY_SPECIAL Phoenix tiers stay distinct without an invented XP curve; Precursor Drone memory is isolated by instance, and an unknown-UUID Drone is session-only. Contraband, Grungle, and Mining Off Camera are bundled as the three Drone Mods. The held item can be shown as icon + name (default), icon only, or name only. Standard pets use their rarity-adjusted level-100 curve; Golden, Jade, and Rose Dragons use their level-200 curve.

### Items & Menus

- **Attribute Shard Fusion Guide** — a JEI-inspired, completely offline browser for all 324 current Bazaar-listed Attribute Shards, including 0.27.2's Chocobun, Folf, Flora, and Packrat. Search by original English name, Shard ID, attribute/effect, rarity, category, family, skill, mob type, or acquisition text. **Details** shows the reviewed effect and documented natural/Fusion acquisition methods; **Recipes** shows every ordered input pair that can produce the selected Shard, including Queen Bee and other Shards that also have natural sources; **Uses** shows what the selected Shard can make. Recipe cards preserve input order and show quantities, selectable outputs, normal/special yield, and Pure Reptile. Epic uses Minecraft dark purple (`§5`), while rarity, stats, categories, mob types, and acquisition methods retain semantic game colours. Clickable Shard text darkens and underlines on hover. The catalog and 324 Shard-specific icons are generated offline from reviewed sources and committed into the mod; Packrat's verified Bazaar identity is retained without inventing an unpublished client internal ID. A matching native `ItemStack` already received by the client still takes priority for resource-pack presentation. Local `/qshard [English query]` opens the screen without sending chat or a server command. QCA makes no runtime Wiki, API, or icon request and never performs a Fusion.
- **Shard Planner** — keeps the original Guide intact and adds target quantity, complete multi-step Fusion trees, alternative routes, Materials Only summaries, separate input/output recipe filtering, editable Shards-per-hour rates, per-Shard details, a draggable Fusion Lines view, and a locally saved Hunting Box warehouse. Ironman uses hunting rates only. Normal Fastest can compare hunting time and buying time, while Cheapest reads the bounded QCloudy market snapshot. Opening the Planner performs one bounded asynchronous HTTPS read when its price snapshot is loaded; acquisition cost uses Bazaar instant-buy prices, while liquidation/net-worth uses instant-sell prices. The service refreshes Bazaar about once per minute and serves a labelled stale snapshot for at most ten minutes after a technical failure. No compatible price mod is required; unavailable prices remain explicitly unknown and every offline/rate-based feature remains usable.

### Chat

- **Chat Peek** — hold a user-defined key or modifier combination to temporarily render the focused-height chat history without opening Chat. While peeking, the mouse wheel defaults to scrolling chat; the secondary setting can leave it controlling the hotbar instead. The peek key is intentionally unbound by default to avoid conflicts.
- **Chat Channel Switcher** — an opt-in row above the vanilla chat input for All, Party, Guild, and SkyBlock Co-op; Officer is an independently enabled advanced button. A click preserves the complete draft and waits for an exact Hypixel acknowledgement before marking the channel active. While that acknowledgement is pending, another button command and ordinary-chat submission are blocked, but slash commands remain available. Timeout makes the channel unknown instead of trusting stale state, and no channel is persisted across connections.
- **Party Auto Accept** — optionally accepts qualifying party invitations from the configured friend category or a 16-player whitelist. The master switch is off by default; the whitelist overrides the friend-category choice.
- **Private-message Party Request** — when enabled, an exact received private-message keyword `!p`, `!party`, or `!invite` sends `party invite <sender>`. It is off by default and ignores unrelated private messages.
- **Quick Private `!p`** — when enabled, local `//invited <player>`, `//invited by <player>`, and `//i <player>` send `msg <player> !p`. It is off by default.
- **Fast Party Commands** — an opt-in Party Chat interpreter. It only handles recognized `!` aliases sent in Party Chat, never public or guild chat. The master switch is off by default and its nine independent child switches default on. `!warp` has one audience setting; every other `!` command shares a second. Each audience is **None**, **Party members only**, **Friends only**, **Guild members only**, or **Guild members and friends**. A separate switch controls the local player's own `!` messages, and an independent case-insensitive whitelist explicitly allows named non-self party members. Friend membership comes from a complete client-received `/fl` snapshot; guild membership is trusted only after received `/g members` output includes both online and offline sections and consistent summary counts. Incomplete or online-only lists fail closed and QCA sends no list-refresh or `/g onlinemode` command automatically. `!warp`/`!w` sends `party warp` with a shared five-second cooldown, while `!allinvite`/`!all`/`!allinv` sends `party settings allinvite` with a shared two-second cooldown. The remaining aliases are listed in [the implementation notes](docs/IMPLEMENTATION.md). Multi-choice settings use a bordered current-value box and an expandable option list instead of click-cycling.
- **Party Commands** — local double-slash equivalents such as `//m7` and `//pt <player>`. This master and all of its independent child switches are on by default. Known commands are handled locally; unknown `//` commands are left untouched. Player arguments accept exact names or a unique party-member prefix.

### HUD appearance

- Left-click a feature card to toggle it; the blue strip on its left is the only enabled-state indicator. Right-click still opens that feature's complete secondary settings page, without a redundant on-card hint.
- Per-HUD background opacity/color, border visibility/width/color, title color, bold text, and text shadow
- A shared RGB/HSV color picker with a wheel, brightness and R/G/B sliders, color presets, and a Transparent choice for every background color
- Per-HUD 50–200% scale; drag a loaded HUD's border or corner like a desktop window to resize it
- The bottom-left **Edit HUD** button opens an editor containing only HUDs currently loaded by the player's location/state; drag to reposition and use each panel's small gear for its settings
- Positions and individual scales are saved on mouse release and persist across restarts
- UI opening animations are enabled by default and can be disabled
- Optional Mod Menu integration opens QCA's settings directly when Mod Menu is installed

The configuration screen uses a compact BLC-inspired information hierarchy—not copied assets or layout code—with one **Features** tab, ordered available categories, collapsible subgroups, and searchable function cards. A category with no available QCA or provider feature is removed from the sidebar instead of opening an empty page. Fishing uses the **Bite Alerts** subgroup, avoiding the redundant “Fishing → Fishing” hierarchy. HUD position editing remains available from the bottom-left **Edit HUD** button. Feature cards do not repeat a top-right switch or bottom-right right-click hint, and secondary pages do not repeat the primary enable switch. There is deliberately no catch-all `ALL` category.

Inventory and menu tools include the Attribute Shard Fusion Guide, item timestamps, cursor position memory, configurable AOTE/AOTV sounds, and Chat Peek. Every QCA hotkey is edited inline on its existing secondary-settings page instead of opening a separate capture screen. Keyboard keys, mouse buttons 1–5/side buttons, and Ctrl/Shift/Alt/Cmd-Super combinations are supported; while a row is listening, `Esc` clears it to unbound.

**AOTE/AOTV sound settings** never silence teleport tools by default. Instant Transmission and Etherwarp each default to their original sound and can independently use Chorus Teleport, Enderman Teleport, Amethyst Chime, Experience Orb, End Portal Fill, or Shulker Teleport. Custom volume and pitch are continuous 10–200% and 50–200% sliders. Other broad numeric settings—including HUD opacity/scale and cursor-memory duration—use Windows-style draggable sliders and save on release; short discrete choices remain buttons.

## Terminal Middle Click

**Dungeons → Terminals → Terminal Middle Click** is independent and off by default; it does not depend on Dungeon Quick View. When enabled in confirmed Hypixel SkyBlock F7/M7, an ordinary left click on an occupied upper-menu slot becomes one middle click in the vanilla Order, Name, Panes, Same Color/Rubix, or Melody chest menu. Select Color remains unchanged, as do right clicks, Shift clicks, player-inventory slots, and dragging. Each physical press sends one standard container click; the player chooses the slot and Melody timing.

This is an active replacement container input sent to the server, not a display-only feature. It neither solves a terminal nor chooses timing or repeats clicks. Other mods' custom Terminal GUIs are outside this vanilla ChestMenu path; compatibility with every mod is not claimed, and authenticated live acceptance remains unverified.

## Installation

| Minecraft | Minimum Fabric Loader | Minimum Fabric API | Playable JAR |
| --- | --- | --- | --- |
| 26.2 | 0.19.3 | 0.154.2+26.2 | `QCloudy_Addition-0.3.13+26.2-Release.jar` |
| 26.3 | 0.20.1 | 0.166.2+26.3 | `QCloudy_Addition-0.3.13+26.3-Release.jar` |

Both builds require Java 25. Mod Menu is optional. Replace the old QCA JAR in `mods` with the playable JAR for your Minecraft version. Keep the `-sources.jar` outside `mods`. Open settings with `O`, `/qca` or `/qc`.

## Building from source

Install JDK 25 and run `bash tools/build_all_versions.sh`. The script reads the channel from `gradle.properties`. By default it tests and builds Minecraft 26.3 for Alpha, or both 26.2 and 26.3 for Beta and Release. Each target produces a playable JAR and a source JAR in `release/`. To build a single target, run `bash tools/build_all_versions.sh 26.3` or replace `26.3` with `26.2`.

The repository includes its own pinned Gradle 9.6.1 Wrapper and Fabric Loom 1.17.17 configuration. The five inspected feature-provider mods remain optional and are not build or runtime dependencies; QCA bundles the official Hypixel Mod API Fabric runtime for Hello/Location session authority and fresh PartyInfo membership/role checks. Pet profile metadata, Shard recipes, Wiki-derived summaries, icons, and rate baselines are generated offline and committed into QCA resources. Dungeon newcomer checks and explicit Shard Planner price loads use the bounded `https://api.qcloudy.net` routes disclosed above; the separate Release-only manifest check uses the fixed QCloudy website URL. QCA runs without Firmament.

## Safety boundary

The release contains no `sendChat`, WebSocket, telemetry, macro, automatic movement, or chunk-request code. It uses the official Hypixel Mod API shared implementation for Hello/Location session authority. An enabled Dungeon admission decision requests one fresh PartyInfo snapshot containing server-supplied party UUIDs and roles; only after a confirmed FAIL does it request a second final snapshot, so one admission sends at most two PartyInfo requests. It does not use the Public API, a client API key, a custom protocol implementation, or automatic `/locraw`. QCA-owned web access is limited to fixed, bounded HTTPS routes: Dungeon newcomer and explicit Shard Planner reads from `api.qcloudy.net`, plus the once-per-process Release-manifest check in Beta/Release builds. The manifest path cannot download or install an update, and Alpha builds return before scheduling it. Normal HUD features consume only client-received state. `/qshard`, `/cake`, and `/centurycakeeffect` are local screen commands and send nothing. The always-available local `/th` and `/helia` shortcuts send exactly `warp torrhus` and `chapter torrhus`, equivalent to entering `/warp torrhus` and `/chapter torrhus`; they run only when the player types the corresponding shortcut. QCA converts `/cave` and `/warp cave` to `/warp restless_cave`. The underlined Century Cake renewal action sends exactly `/visit northwestcloudy`, but only after the player physically clicks it. The documented opt-in party/chat utilities can additionally send their listed server-command payloads after their own configured triggers. Dungeon admission auto-kick is separately default-off and confirmation-gated; only a confirmed rule failure plus every fresh PartyInfo and own-listing final guard can send `party kick <validated newcomer>`. These tools never simulate a click, move the player, or use an item.

Hypixel states that all modifications are used at the player's own risk and that an unlisted feature is not guaranteed to be allowed. Review [docs/COMPLIANCE.md](docs/COMPLIANCE.md) and the current [Hypixel Allowed Modifications guide](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) before use.

Chinese documentation: [README_zh_CN.md](README_zh_CN.md)

Detailed feature specification: [docs/FEATURES.md](docs/FEATURES.md)

Implementation and data flow: [docs/IMPLEMENTATION.md](docs/IMPLEMENTATION.md)

Modrinth-ready description: [docs/MODRINTH_DESCRIPTION.md](docs/MODRINTH_DESCRIPTION.md)

[Changes in Release 0.3.13](CHANGELOG.md)

[Historical publishing checklist for Release 0.3.9](docs/PUBLISHING_CHECKLIST.md)

Changelog: [CHANGELOG.md](CHANGELOG.md)

Release validation: [docs/VALIDATION.md](docs/VALIDATION.md)

2026-08-04 crash analysis: [docs/CRASH_ANALYSIS_2026-08-04.md](docs/CRASH_ANALYSIS_2026-08-04.md)
