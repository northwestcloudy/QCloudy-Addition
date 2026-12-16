# QCloudy_Addition implementation and data-flow reference

Release `0.3.13` targets Minecraft 26.2 and 26.3. See the [installation table](../README.md#installation) for both sets of dependencies.

## External resource packs

**0.3.14-alpha16+26.3** supports two ZIP layouts for local files directly inside `resourcepacks`. Both use a root `pack.mcmeta` and an optional root `pack.png`. Minecraft validates the metadata and manages pack selection, order and reloads. QCA reads resources directly from the archive without extracting files to disk or executing code.

- Original `.qca` packs keep `assets/` at the root. QCA extends vanilla pack discovery to recognize the suffix.
- For `.qca.zip`, move the resource tree under `qca/assets/`, preserving all paths below `assets/`. Minecraft can list the ZIP from its root metadata. QCA reads the `qca/` overlay when the pack is selected. Without QCA, the overlay is inactive.

The following paths are relative to the resource root, which is `qca/` in the new layout.

- Optional `assets/qcloudy_addition/menus/skyblock.json` specifies which background column to sample and whether to hide decorative panes and unused slots. For example, the full path in a `.qca.zip` archive is `qca/assets/qcloudy_addition/menus/skyblock.json`. The rules affect only the upper panel of SkyBlock button menus. They preserve button icons, input slots, the player inventory, click handling and dungeon terminals.
  - The same pack must supply `minecraft:textures/gui/container/generic_54.png`. Set `backgroundColumn` to a clear column from 1 to 6 in its left margin.
  - Start with the [generic menu rules](examples/skyblock.json). A minimal `<name>.qca.zip` needs a compatible `pack.mcmeta` at the root, the rules above, and your own `qca/assets/minecraft/textures/gui/container/generic_54.png`. QCA reads both resources from the same active pack without checking its brand. If another pack overrides the panel, the empty-slot effect stops. Omit the rules if your panel has no clean margin. Renaming an ordinary ZIP alone does not convert it.
  - Earlier packs keep their `navigation` and `displayOnly` semantics. Since Alpha 12, `automatic` opts in to content recognition across one to six rows using navigation, `buttonHints` in lore or named controls and decorative panes. Titles matching `keepGrid` retain all slots. A `keepEmpty` title or `inputHints` in lore preserves empty slots. Title patterns support wildcards only at the ends.
  - `fillerPanes` lists panes with blank names. `automatic.hiddenPanes` maps title patterns to panes whose entire tooltip is hidden. Use `*` for all titles. These decorations can be hidden individually even without navigation. Named controls, nonblank lore, stacks, glint and SkyBlock IDs remain visible. Each screen rechecks its upper inventory when contents, title or active rules change.

- Place base definitions in `assets/qcloudy_addition/items/overrides/minecraft/<item>.json` and special definitions in `assets/qcloudy_addition/items/overrides/skyblock/<lowercase_id>.json`. Keep models and textures in the pack’s own namespace.
- Only the local render key changes. Paper, the three vanilla arrow types, SkyBlock arrows and drills keep their incoming model. QCA checks the drill ID or, if absent, the drill type line in lore. Remaining stacks use an exact SkyBlock match (such as a Katana), then the Minecraft registry ID. A missing model stays absent. Unmapped items keep the incoming model. Higher-priority vanilla overrides still win. Special-only packs leave ordinary items alone.
- Before matching either a special or base item, QCA preserves incoming `hypixel_skyblock:item/cosmetic/` models and the standalone item IDs `RUNE` and `UNIQUE_RUNE`. A visual effect may use a dyed item with no SkyBlock ID. A `runes` attribute on gear does not exempt it from texture matching.

- When the incoming model differs from the base item, generic rules skip icons without a SkyBlock ID, carriers such as maps and heads, models from other mods, and effects on item displays, armor stands, projectiles and item particles. Dropped equipment can still use the pack.
- At resource reload, QCA caches the state selectors in model definitions. The server model stays in use if the generic replacement lacks one of its selectors. Display context alone does not trigger this protection. The check compares properties and associated parameters without comparing every frame or numeric threshold.
- In 26.3, `assets/qcloudy_addition/sky/overworld.json` accepts up to eight layers. Each names a 3 × 2 atlas at `assets/qcloudy_addition/textures/sky/<file>.png` in the same archive. Set `start`, `full`, `fade` and `end` in minutes after midnight, `rotation` in turns per day and `additive` for additive blending. The client draws them before celestial bodies and releases the mesh when disabled. Reloading replaces both the sky and item rules.

## Hide regular mob nameplates

The independent `combat.hideOrdinaryMobTags` switch runs only in SkyBlock. Mobs, armor stands and text displays share one parser for single-line names with health. The name need not be known in advance. Levels, regular type glyphs and abbreviated health values are supported. Unrecognized symbols, stars, skulls, quest numbers, multiline text and incomplete prompts stay visible.

`ProtectedMobNames` covers bosses, minibosses, special encounters, summons and location-specific exceptions even without decorations. QCA reads active boss bar titles through `BossHealthOverlayAccessor` and compares whole names after removing levels and health. It checks sidebar and Tab objectives, skipping completed targets and locations. A separate quest or elite marker protects a matching name stack. A neighboring mob’s full health line does not count as a marker.

Only render state changes. Original names, entities, hitboxes, outlines and Slayer tracking are preserved.

## Wolf Slayer

**SLAYER → Wolf Slayer** has two independent settings. **Wolf Slayer Helper** uses `wolfSlayer.enabled`. On migration, either `bossHighlight` or `svenP2Solver` enables the full helper unless the old master switch was off. This includes possession checks for former boss-only configurations. New and HUD-only configurations default to off.

**Hide extra Wolf Slayer tags** uses `wolfSlayer.hideExtraTags` from `0.3.14-alpha8+26.3`. Missing values default to false, including when the helper is already enabled. In SkyBlock the renderer skips identified summoned wolf nameplates, regardless of owner. It skips a `SLAYER BOSS` line only if that line shares a nameplate stack with a wolf boss or summoned wolf. All boss names and health values, including those of T5 Packmaster Soul, remain visible. Unmatched owner lines, other Slayer types and player tags pass through. The filter leaves the original labels available for ownership and possession checks even when both options are on.

Wolf Slayer pairs a local owner tag and a boss nameplate every five ticks. The solver checks visible targets every tick. In a confirmed P2 encounter it retains the last public health and bound entities across nameplate gaps. Only previously owner-confirmed Chiefs can be highlighted during a gap. Encounter end, lost quest, conflicting ownership, disabling the solver or changing worlds clears tracking. See the [offline verification notes](WOLF_SLAYER_OVERHAUL_zh_CN.md).

The client also checks public label updates between scans. Each owner and boss pair is checked at its current location and at interpolation destinations. Foreign ownership vetoes a match. A verified T5 boss can override stale Tab progress only for the same T5 sidebar quest with an unreadable phase.

**Repeated cocoons.** The system message `YOU COCOONED YOUR SLAYER BOSS` (optionally ending in `!`) triggers `COCOON_WAIT` only if QCA confirmed your wolf boss in the past 15 seconds. QCA clears the previous boss and host highlights and tolerates a blank sidebar or stale `Boss slain!` during the transition. Each cocoon allows up to 15 seconds for a different visible wolf and a same-tier boss nameplate uniquely paired with your owner tag. If the nameplate is reused, the previous body must have left the client world. Tracking resumes as soon as these checks pass. Ordinary completion still blocks stale encounters.

**P1 (40M < HP ≤ 60M).** `SvenP1Solver` samples up to six visible positions of the bound, gravity-free Packmaster Soul. A horizontal glide of at least 0.3 blocks can preview a unique visible, active, owner-confirmed Chief with a direction cosine of at least 0.9. The preview applies only the vanilla outline. Hovering or a hidden shuffle cannot start a prediction. After the boss disappears, a unique 3D landing within 1 block takes precedence. A visible double-SOUL event can support an uncertain landing only when the heading and last visible contact agree on the same wolf.

**P2 (20M < HP ≤ 40M).** `SvenP2Solver` compares client movement destinations independently of P1 predictions. A unique entry within 1 block in the last two visible ticks can count on the first invisible tick if the same Chief still matches. The first visible position after a reveal starts a new baseline. A delayed HP update has a five-tick limit. A fresh entry must remain unique throughout the gap. A selected UUID can resume within 2 blocks after up to three ticks of cover or missing labels. The solver never draws an occluded host. At 20M HP or below, only the visible boss remains eligible.

Before that movement, a visible two-SOUL event requires a visible particle and a separate sight check to the center. Shared points and mixed UUIDs are rejected. Anger alone is insufficient. A confirmed landing overrides provisional cues immediately.

Both phases use empirical thresholds. Hypixel server timing has not been verified. Using the invisible boss’s position carries a server rules risk. QCA neither displays nor logs those coordinates. Gyro (Gyrokinetic Wand) can group wolves closely enough to make predictions unreliable.

The visible boss model receives a multiplicative cyan tint. The confirmed host in either phase uses a full-bright cyan tint and a lighter vanilla coat for known dark variants. Only P2 hosts contribute to the P2 render report. Only render state changes. The vanilla outline uses `outlineColor`. Obstruction at an eye or corner sample suppresses the whole outline. The tinted model retains terrain depth testing. The outline checks approximate visibility and cannot guarantee pixel-level clipping.

`MinecraftClientCompat.clientDestination` returns the movement target used for nameplate and host matching. Minecraft 26.2 reads the interpolation destination when available and falls back to the entity’s position. Minecraft 26.3 uses `Entity.getClientPosition()`.

Minecraft 26.3 uses SDL3 input through the target-specific `MinecraftInputCompat`. Saved QCA modifier bits are unchanged. The Terminal Mixin follows each target’s vanilla container-click path and keeps the Group Builder observer.

## 1. Runtime architecture

QCA is a Fabric client entrypoint. `QCloudyAdditionClient` performs six kinds of registration:

1. Loads normalized JSON settings and profile-aware inventory data.
2. Samples the vanilla Tab list and scoreboard once per second.
3. Receives normal and canceled-display game chat through Fabric message events.
4. Registers HUD and world-render callbacks.
5. Applies narrowly targeted Mixins for container input/rendering, chat peek, outlines, sound replacement, hotkeys, cursor memory, and connection screens.
6. Initializes the Release-only notification gate; Alpha ends at the local gate, while Beta/Release may schedule one bounded manifest request after the first world join.

The main tracking flow is:

```text
received Tab / scoreboard / chat / menu / title / entity / inventory / loaded blocks
                              ↓
                bounded parser or local-state filter
                              ↓
              session state or account/profile cache
                              ↓
        HUD, tooltip, outline, beacon, overlay, line, or sound
```

### 1.1 Optional unified-provider adapters

> **Experimental concept test:** Unified Settings Editor and Unified HUD Editor are both disabled by default and are not yet stable. Provider updates can invalidate previously recognised structures. Back up configuration files, verify important changes in the provider's native editor, and use these integrations cautiously.

`UnifiedModIntegration` recognises the provider IDs for SkyHanni, Skyblocker, Firmament, BabyZombieAddons, and Feesh, but does not reject an installed build because its version string is newer or differs from a whitelist. It has no compile-time dependency on them. Two independent `ModConfig.Integrations` gates default to false. Unless **Unified Settings Editor** is enabled, the normal settings catalog is built from QCA features only and no provider configuration is probed. Unless **Unified HUD Editor** is enabled, `externalHuds()` returns an empty list before provider discovery. Enabling only the HUD gate is valid and performs the minimum provider discovery needed for HUD ownership without exposing provider-setting cards. QCA-owned settings and HUDs bypass both gates.

The normal card path does not toggle a disabled integration master immediately when no valid session snapshot exists. It first opens `IntegrationScanConfirmScreen` with a settings- or HUD-specific explanation. Confirming toggles that one master, creates the `ScanJob`, and opens its progress page; cancelling returns to the catalog with the master still off and no job created. Each master page has a Refresh action, but it is unavailable while a job is running and otherwise opens the same second confirmation before requesting a replacement scan. Cancelling Refresh leaves the previous immutable `ScanSnapshot` live. An enabled master restored after restart does not create a scan on the first tick: `IntegrationScanService.tick()` only advances an already-confirmed job from detection through provider reading, classification, and validation. If both gates are disabled, QCA cancels pending work and releases the session snapshot. Opening an ordinary settings screen does not rescan.

The shared snapshot contains provider capabilities once, but `scanStatus(SETTINGS)` and `scanStatus(HUD)` calculate and display separate totals. Only installed providers that produced readable settings or HUD capabilities appear in the completed-provider summary. Provider absence is silent. One adapter failure is isolated as a partial scan and cannot discard valid results from another adapter.

Classification is deterministic and local. Provider-native paths and the verified rule table run first. Only a function that still has no category is passed to `LocalFeatureClassifier`, a small fixed weighted token classifier over its path, title, and description. A minimum score and winning-margin requirement reject uncertain results. The classifier may assign a category only; it cannot establish cross-mod equivalence, select or disable a provider, mutate a setting, move a HUD, or train at runtime.

The registry defensively walks the live provider configuration and exposes only readable/writable Boolean or enum toggles, annotated or otherwise bounded numeric values, and recognised HUD position structures. Exact `enabled` objects can expose their validated sibling settings; future prefixed layouts such as `enabledCommissions` can attach only settings sharing the `commissions` stem, including `commissionsX`, `commissionsY`, and `commissionsScale`. One inaccessible or unknown field is omitted without discarding unrelated recognised branches. Writes call the provider's own update/save/dirty mechanism and never edit another mod's JSON file directly. Exact cross-mod aliases merge one logical feature; enabling a selected provider first disables only bindings attached to that same alias. The provider choice is persisted in QCA config, while every provider's own values remain stored by that provider.

Feesh uses Kotlin delegated settings rather than public fields. Its adapter pairs public getters and setters, groups only deterministic settings under Boolean feature roots, invokes the live setter, and then calls Feesh's own `Settings.save()`. Orphan enum/numeric/compound settings that cannot be attached safely are reported as gaps instead of receiving a guessed feature card. Feesh HUDs are read from its live `FeeshGui` registry. QCA preserves Feesh's LEFT/CENTER/RIGHT anchor semantics when converting to Edit HUD's top-left coordinates and persists released changes through Feesh's `PersistentDataManager`; disabled, condition-failed, or empty-line overlays are not exposed as movable panels.

`HudLayoutScreen` combines QCA's currently loaded panels with enabled HUDs belonging to the selected external provider. Drag/resize uses a transient preview and writes native coordinates/scale only on mouse release. Capability discovery intentionally excludes opaque compound color/keybind/config-editor objects and new structures whose setter, range, or validation contract QCA cannot prove safe. Such options remain available in their original mod instead of being guessed by QCA.

`IntegrationCompatibilityScreen` is deliberately separate from `Feature` and `UnifiedFeature` toggles. It reads the latest completed snapshot and reports named features whose primary control, secondary setting, classification, or recognised HUD coordinate contract is unavailable, with independent Settings/HUD flags; supported features are filtered out. Empty or unreadable recognised provider roots become a provider-level configuration gap instead of a false all-supported result. The report never invokes a setter or save path. Provider grouping is computed once per opened report, and wrapped row geometry is cached until the content width changes instead of being rebuilt every render frame.

`HypixelSessionTracker` is the single environment authority. The official Hypixel Mod API `ClientboundHelloPacket` confirms the network independently of the server-list address; `ClientboundLocationPacket` authoritatively selects SkyBlock versus another game and supplies server, mode, map, and lobby context. A world change clears instance fields until the next Location event, while disconnect clears the whole session. Address text is never an activation gate. While Location is pending, an exact Hypixel proxy brand plus a strict `SKYBLOCK` sidebar title and a structural Profile/Purse/location/Dungeon/Rift row can temporarily allow passive rendering, but never command-sending features. Scoreboard and Tab parsing then enrich the confirmed session with Profile, subarea, Dungeon, Rift, task, powder, and pet state; loose substring presence can no longer establish server identity. Separately, `DungeonPartyAuthorityTracker` uses the same official implementation to send `ServerboundPartyInfoPacket` only for an active admission decision and consume `ClientboundPartyInfoPacket`; its fresh UUID-to-`PartyRole` map is a final action authority, never a substitute for Location or listing ownership.

### 1.2 Always-on Release notification

This is lifecycle infrastructure, not a configurable gameplay feature, so it has no `ModConfig` value and no feature card. `ReleaseBuildInfo` loads the build resource containing the QCA channel, version, Minecraft target, and positive Release-baseline sequence; Release 0.3.13 embeds stable-update baseline `3` on both targets. The client entrypoint registers the world-join listener for every channel, but Alpha returns from the local gate before scheduling a task or constructing an HTTP request. For Beta and Release, the atomic process guard in `ReleaseUpdateChecker` permits only one scheduled check for the lifetime of the client process. The first join schedules the check after five seconds; the network work runs away from the render/client thread.

`ReleaseUpdateChecker` attempts at most one HTTPS `GET` to `https://www.qcloudy.net/assets/data/release-manifest.json`, with a five-second connect timeout, ten-second request timeout, redirect policy `NEVER`, an HTTP-200 requirement, a `QCloudy_Addition/<version>` User-Agent, and a 128-KiB maximum response. `ReleaseManifest` parses schema version 1 and rejects the whole response unless `channel` is exactly `Release`, `releaseSequence` is a positive integer greater than the embedded baseline, the version is three numeric parts with an exact `v<version>` tag, and exactly one asset has the exact current-Minecraft playable filename `QCloudy_Addition-<version>+<minecraft>-Release.jar`. That asset must also contain a lowercase `sha256:<64 hex>` digest and an HTTPS URL whose host, repository, exact `v<version>` Release tag, and filename all match the official `northwestcloudy/QCloudy-Addition` GitHub asset path. Duplicate matches are invalid. The checker does not choose the first vaguely matching release or compare Alpha/Beta suffixes as if they were stable versions.

On failure, timeout, malformed data, an unsupported schema, a Beta/Alpha channel, missing or duplicate compatible asset, non-increasing sequence, Sources-only entry, redirect, or untrusted URL, the checker logs and stops without player-facing errors or retries during that process; the next launch may check again. On success it hands the immutable result back to the Minecraft client thread. If no player is available, the pending result remains in memory until the next world join. Presentation occurs at most once per process as a vanilla `SystemToast` through version-specific `MinecraftClientCompat.toastManager` and a local clickable chat message. The two user actions open `https://qcloudy.net/download/` and `https://qcloudy.net/changelog/`; neither action is a JAR URL, and QCA never downloads, installs, replaces, launches, or restarts anything.

No username, UUID, server address, SkyBlock profile, mod list, gameplay value, telemetry identifier, cookie, token, or authentication header is added to the request. Ordinary HTTPS transport still exposes the connecting IP address and `QCloudy_Addition/<version>` User-Agent to the destination. The manifest result is not written into account/profile persistence. `ReleaseBuildInfoTest`, `ReleaseManifestTest`, `ReleaseUpdateCheckerTest`, and `ReleaseUpdateStateTest` cover the build gate, embedded metadata, direct endpoint and transport bounds, strict stable-channel/sequence checks, exact asset selection, untrusted URLs, malformed input, duplicate matches, process-lifetime request gating, pending-result retention, and one-time notification consumption.

### 1.3 SkyBlock 0.27.2 evidence lifecycles

`SidebarScoreboardReader` follows vanilla visible-sidebar ordering and reads full team-decorated owner/display-name components, preserving Unicode weather symbols. `IslandWeatherScoreboardParser` accepts listed symbols only from SCOREBOARD evidence in a standalone-symbol or clock row and resolves them against the current `IslandArea`; cross-island or conflicting symbols are rejected. Received scoreboard evidence expires after 15 seconds without a valid refresh, bridging brief blinking without predicting a schedule. Normal clocks and unrelated text cannot renew it. Island/world changes and explicit ends clear immediately; symbols never invent a countdown. Existing explicit-text support remains. See [WEATHER_SCOREBOARD.md](WEATHER_SCOREBOARD.md) for the official 18-character font evidence and name-compatibility associations.

`SafariEagleTracker` is session-only and is wired only to a bounded Safari Essence Shop item or the local Safari widget. Its pure entity helper rejects input unless a caller has independently proved local ownership, so QCA never scans arbitrary nearby Eagles. Unlock, presence, and tier stay unknown when no accepted evidence exists, and leaving Safari or changing worlds resets them. `PetSkinTracker` separately reads received Pets-menu `petInfo`: tier controls the XP curve only when supported, UUID keys exact pet memory, and a Precursor Drone without a UUID cannot load or persist type-wide held-state. The three official Drone Mod IDs are bundled offline. World changes clear Tab, Hunting, weather, fishing, deployable, Dungeon listing, PartyInfo and membership tracking. The [Equipped Pet HUD](#10-equipped-pet-hud) can retain a live pet across transfers within the same profile.

## 2. Settings, localization, and HUD framework

### Purpose

Give every feature a clear single category and let players customize visual output without editing a file.

### Information and APIs used

- Local mouse/keyboard input through Minecraft input events and targeted input Mixins.
- `HudElementRegistry` for screen HUD submission.
- `GuiGraphicsExtractor` for Minecraft 26.2 and 26.3 text, item, panel, and texture rendering, with version-specific access isolated in `MinecraftClientCompat`.
- Local `qcloudy_addition.json` for settings and HUD layout.
- Bundled `en_us.json` and `zh_cn.json` for QCA-owned labels.

The screen layer derives inputs, buttons, lists, detail viewports, and click targets from shared layout records. Shard results and metadata have separate scroll state, rate controls are bottom-docked, narrow Planner/Settings layouts reflow before collision, and Fusion Lines use a canvas taller than the viewport when needed. Setting rows add hit targets only while intersecting the visible scissor rectangle. The main catalog, feature settings, compatibility report, and party whitelist share a browser-style vertical scrollbar: the thumb can be grabbed without jumping, dragging remains captured outside the track, clicking the track moves one page, and wheel input is held still while the thumb is captured.

### Implementation

- `ConfigScreen` owns one searchable Features page and preserves the required category order, but computes the visible sidebar from the currently available first-party and provider features. A category such as Dungeons is absent when it owns no visible feature. Fishing's sole first-party cue is placed under the `Bite Alerts` subgroup.
- Left-click changes a feature's primary state; right-click opens only settings specific to that feature.
- Boolean rows with a secondary editor display a localized inline right-click cue beside the visual switch; the cue does not create a second switch or alter the click targets.
- Every boolean in a secondary settings page uses the shared QCA cyan switch instead of ON/OFF text and toggles on left-click. Parent-gated switches are dimmed without falsifying their stored position. Right-click is reserved for switches with a real child editor; the Party Finder admission row uniquely owns its master while its per-floor rules remain editable even when that master is off.
- `HudLayoutScreen` lists only QCA HUDs currently loaded by location/state plus enabled HUDs from the selected compatible provider. Dragging changes position; dragging a border/corner changes that HUD's native scale when available.
- `PanelStyle` separately stores background color/alpha, border width/color, title color, bold state, shadow state, and scale for Map, Mining, Hunting, and Pet panels.
- `ColorPickerScreen` supplies RGB/HSV controls, brightness, presets, and transparent backgrounds.
- Key chords store a keyboard key or mouse button plus Ctrl/Shift/Alt/Super modifiers. `Esc` while listening clears the binding.

### Expected presentation

A compact dark BLC-inspired—not asset- or code-copied—settings window, blue enabled strip, searchable cards, smooth optional opening animation, and a separate direct-manipulation HUD editor. Positions and scales remain unchanged after restarting.

### Defaults and outbound behavior

English, animations on, Minecraft bitmap font, shadow on, one-pixel cyan border, partially transparent dark background. QCA UI translations never rename server-provided items, tasks, locations, pets, or HOTM presets. No outbound server action.

### Show Own Name Tag

`hudStyle.showOwnNameTag` defaults to off. When the rendered entity and the camera target are both the local player, `LivingEntityRendererMixin` relaxes only the camera comparison in `shouldShowName`. It leaves that comparison intact in first person, in container previews, while invisible or spectating, and when the team hides the name from its own members. Vanilla still handles F1, distance, the initial attachment point, `getDisplayName()` and the `BELOW_NAME` objective. QCA draws no extra HUD and never substitutes local health for a missing score.

### Player Appearance

In **0.3.14-alpha5+26.3**, `PlayerVisualSettings` stores independent model and first-person switches. Chibi (100% head, 35% body) and Small (65% each) change only the two size values. Each page resets its own secondary settings, preserving both switches and key bindings.

- `PlayerVisuals.scalesPlayer` checks entity type before choosing the local or other-player setting by ID. Mannequins share the player model but fail the type check.
- Before **0.3.14-alpha7+26.3**, turning off armor scaling left the armor skeleton at its original height, so the helmet could float and the other pieces could sit above or below their limbs. `PlayerArmorVisualsMixin` now records which equipment slot each model returned by `getArmorModel` belongs to. In `setupAnim`, `PlayerVisuals.applyModel` places the skin and armor around the same foot position. Both modes match the pivots and vertical scale of the corresponding head, torso and limbs. A worn `PLAYER_HEAD` follows the scaled head once through the vanilla head layer.
- **Scale armor thickness** preserves the `scaleArmor` key and its saved value. When enabled, the armor scales uniformly with each body part. When disabled, `retainArmorThickness` adjusts only X and Z. For part scale `s` and vanilla side padding `p`, each side retains `p × min(1, 2s)`. This limits the extra width below half size without changing height or moving the pivots.
- `PlayerHeldItemMixin` keeps the scaled arm through vanilla grip placement. When item scaling is off, it cancels the body scale just before `ItemStackRenderState.submit`, preserving the grip on either hand.
- `LivingEntityRendererMixin` adjusts an existing name tag only for an upright standing or crouching player outside spin attacks and death animations. It reads the entity’s crouch state before the avatar fields are populated and subtracts the vanilla 4.2-pixel crouch drop from the head pivot height.
- `FirstPersonViewMixin` isolates each hand’s transform. Scoping or holding a map in either hand bypasses custom transforms. The map setting can switch a two-handed grip to one hand only when vanilla allows the two-handed grip.
- The two appearance shortcuts require active gameplay with mouse look and no screen, overlay or open container. Opening the appearance group is independent of the switches. Toggling empty-hand visibility requires QCA’s first-person override and saves the result locally. A handled mouse binding takes priority over `/ld`.

#### Same-instance settings

`PlayerVisualMigration` reads `config/dynamic_player_model.json` in the current instance. If Dynamic Player Model is running, QCA validates the file when present and reads live settings before the other client registers its controls. It normalizes 26 values and saves them with a SHA-256 hash of the normalized settings in `config/qcloudy_addition.json`. A matching hash preserves edits made in QCA. A changed source can trigger another import. QCA leaves the source file intact.

After a successful transfer, QCA handles the controls and rendering and redirects the corresponding Mod Menu entry. If transfer fails, the existing renderer stays active. `scaleme` and `viewmodel` also take precedence for their respective rendering paths. During `Options.load`, QCA imports the two legacy shortcuts from `options.txt` once if present, valid and free. Existing QCA bindings take priority. When taking over the active renderer without a recorded appearance shortcut, QCA inherits its default F8. An explicit unbinding stays unbound. The legacy entries remain in the file without registering duplicate controls.

## 3. Manual reconnect

### Purpose

Let a player retry a failed or interrupted connection without returning through multiple menus.

### Information and APIs used

- Normal `ConnectScreen.startConnecting` arguments: server name, address, server type, and resource-pack preference.
- `DisconnectedScreen` and its vanilla `LinearLayout`.

### Implementation

`ConnectScreenMixin` records the last explicit connection target in memory for the current client process. `DisconnectedScreenMixin` appends one vanilla-width button before the original layout is arranged. Clicking it creates a fresh `ServerData` object and invokes the normal Minecraft connection screen once.

### Expected presentation

A `Reconnect`/`重新连接` button aligned with the existing disconnect-screen controls.

### Defaults and outbound behavior

On by default. One physical click starts one ordinary server connection. No saved address, countdown, retry loop, background connection, command, chat, or authentication bypass.

### 3.1 Fishing Bite Sound

- **Purpose:** replace a missed visual bite window with a short local audio cue, without automating fishing.
- **Inputs:** the directly owned `Player.fishing` hook when available; physical local fishing-rod use; already-loaded Fishing Hooks within a bounded association radius; entities inside the selected hook's bounding box expanded by four blocks; received ArmorStand metadata after vanilla applies it; and exact received name/visibility state.
- **Implementation:** directly owned water or lava hooks always win. `FishingHookResolver` records the hook IDs already present when the local player physically uses a fishing rod, then accepts only a newly loaded local-owned or ownerless candidate during the next 40 ticks; an explicit other-player owner is rejected. Packet-driven observation can associate that candidate without consuming the tick-based window when no candidate exists. The same resolver classifies another physical rod use while the direct or fallback hook is still active as reeling, not as a new cast. `ClientPacketListenerMixin` calls `FishingBiteAlert` at the tail of the received entity-data handler, after vanilla has applied the complete update; the existing tick scan remains a fallback. Both paths still require an invisible ArmorStand with a visible custom name exactly equal to `!!!` inside the selected hook's four-block box and share `FishingBiteSession`, keyed by hook entity ID. The supplied MP3 is converted before packaging to `assets/qcloudy_addition/sounds/fishing/ciallo.ogg` and registered by `sounds.json`.
- **Expected effect:** one Ciallo cue when the local hook becomes ready; no per-tick replay from a persistent marker.
- **Default/outbound:** feature off, volume64% on a 0–100% slider; local sound only. The rod-use callback always passes through and never casts, reels, clicks, moves, sends a packet, chat, or command. The wider hook lookup is inactive while idle.

## 4. Maps

### 4.1 Dwarven Mines

- **Purpose:** replace an unreadable route web with a compact regional overview.
- **Inputs:** local player X/Z/yaw and received scoreboard sub-location. Y is not read for this map.
- **Implementation:** `DwarvenMapProjection` exposes only `project(x, z)` and applies one clamped continuous transform across the supplied single-layer texture. It has no Y or location-name parameter, so vertically overlapping bridges and caverns cannot select different image regions. The result is deliberately approximate and stable rather than a precision cave survey.
- **Expected effect:** the supplied English-labelled regional map and a live red directional arrow that stays synchronized with its named region and local X/Z position.
- **Default/outbound:** on; render only.

### 4.2 Glacite Tunnels

- **Purpose:** keep a multi-height tunnel network readable.
- **Inputs:** local X/Y/Z/yaw.
- **Implementation:** `HudRenderer` selects low, middle, or high bundled map imagery at Y 126 and Y 143. All images use the same X/Z projection; generated label cards are collision-separated.
- **Expected effect:** the map changes layer as elevation changes while the red arrow does not jump horizontally. All point names remain English.
- **Default/outbound:** on; render only.

## 5. Mining and Crimson Isle tasks

### 5.1 Mining commissions, powders, and HOTM preset

- **Purpose:** show objectives without holding Tab open.
- **Inputs:** the received `Commissions:` and `Powders:` Tab widgets; exact `Heart of the Mountain Slot`/loadout menu contents.
- **Implementation:** `TabListTracker` extracts a maximum bounded widget block. Exact `current/target` wins. Percentage-only known commissions can use documented island targets; unknown tasks remain percentages. `HotmSlotTracker` caches only a menu row explicitly marked `SELECTED` or received `Current:` lore.
- **Expected effect:** every complete commission name above a separate progress bar; percentage by default or numeric mode; Mithril, Gemstone, and Glacite Powder rows; optional `HOTM: <original name>`.
- **Default/outbound:** tracker and HOTM row on; percentage mode; no command or menu click.

### 5.2 Crimson Isle Faction Quests

- **Purpose:** preserve the complete faction task list outside Tab.
- **Inputs:** bounded received `Faction Quests:` Tab widget.
- **Implementation:** each `✖`/`✔`, name, and optional amount is parsed by `TabListTracker` and rendered through the Mining HUD slot only on Crimson Isle.
- **Expected effect:** complete original English task names, amounts, and ready state without ellipses.
- **Default/outbound:** on; render only.

## 6. Torrhus and Foraging

### 6.1 Helia Chapter and resources

- **Purpose:** combine long-lived progression in one readable HUD.
- **Inputs:** separately bounded Tab and scoreboard blocks, a four-second/twelve-line Chapter chat block, and already-open Helia Chapter menus.
- **Implementation:** `HuntingTextParser` creates partial snapshots; `HuntingTracker` merges only nonblank fields and clears stale task state when an explicitly different Chapter is observed. Forest/Desert Whispers, Forest/Safari Essence, Sweep, and Forest Fortune accept absolute received snapshots; only exact gain chat is additive. Values are saved per Minecraft account and received SkyBlock profile.
- **Expected effect:** Chapter, complete task name, task progress, and six resources in the combined HUD. Completed count, total progress, and next unlock are optional and off by default. Safari Essence appears here, not in the Safari Dashboard.
- **Default/outbound:** base rows and resources on; no command or menu click.

### 6.2 Tree Critter Timer

- **Purpose:** display the server's actual Honeycomb attraction time without drift.
- **Inputs:** the nearest loaded entity/nameplate matching exact `Critter in: <duration>` text.
- **Implementation:** every ten client ticks, `HuntingTracker` chooses the nearest matching visible label. It does not infer which Pot was used or run an independent countdown.
- **Expected effect:** the exact received countdown inside the combined HUD, including any server-side speed or instant modifier.
- **Default/outbound:** on; read/render only.

### 6.3 Miria Contest

- **Purpose:** show the next useful target rather than duplicating the scoreboard timer.
- **Inputs:** received contest tier/score/requirement lines from Tab and scoreboard.
- **Implementation:** `HuntingTextParser.ContestSnapshot` computes the next bracket, remaining score, and ticket estimate only when an active contest snapshot is complete enough.
- **Expected effect:** next bracket, required remaining score, and expected Safari Ticket rows inside the combined HUD. No sidebar injection and no duplicate timer.
- **Default/outbound:** on; render only.

### 6.4 Benefactor

- **Purpose:** keep temple benefit status and expiry visible.
- **Inputs:** bounded Tab/scoreboard text, already-open Forest/Desert Temple menu, and exact received donation chat.
- **Implementation:** received donation data is briefly authoritative so an old open menu cannot overwrite it. Local arithmetic converts a received duration into an expiry timestamp. State is persisted per account/profile and expires locally.
- **Expected effect:** active/inactive status, remaining time, temple/effect, and donation rows.
- **Default/outbound:** all rows and its independent 64% alert on; no command, click, or donation action.

### 6.5 Rare Tree Gift

- **Purpose:** alert only for configured rare rewards that belong to the local player's Tree Gift.
- **Inputs:** raw received game-chat `Component`, including `SHOW_TEXT`, plus messages canceled from display by a compatible chat compactor.
- **Implementation:** `TreeGiftAlertSession` accepts normal or multi-line received components and expires an open block after 15 seconds. The player-only `+N rewards gained!` summary is the ownership proof and can reveal its attached `SHOW_TEXT` loot. Exact bonus/creature rows are buffered until that proof arrives, independent of line order. A proven gift retains a five-second post-border window only for the exact `-A wild <creature> appeared!` sentence; a public creature line without the personal summary is inert. Each loot remains deduplicated per gift.
- **Expected effect:** `RARE TREE GIFT` center title, loot subtitle, and independent sound for an enabled loot.
- **Default/outbound:** feature, all eleven configured rare loots (including Mango Dye), and sound on; volume 64%; no chat or command.

## 7. Hunting

### 7.1 Beeheemoth

- **Purpose:** make spawn location and audio easier to notice without interacting automatically.
- **Inputs:** already-loaded Bee entities, entity scale, positions, exact local capture confirmation, and spatial Bee sound instances.
- **Implementation:** the helper accepts only a Bee with scale approximately 9.0. `EntityRendererMixin` supplies the configured vanilla outline. The first observed position becomes a yellow beacon until the player enters ten blocks, the exact personal capture confirmation arrives, or the entity disappears. `BeeheemothSoundCustomizer` changes only non-relative Bee event/resolved sounds within 12 blocks of the loaded entity or a three-second last-known origin.
- **Expected effect:** configurable outline, temporary yellow beacon, and normal spawn/capture Bee sound at the selected volume.
- **Default/outbound:** helper, outline, beacon, and sound on; sound64%; no capture action.

### 7.2 Lasso REEL cue

- **Purpose:** notify the player when a locally held Lasso is ready to reel.
- **Inputs:** local player's visible leash relation and nearby exact `REEL` Armor Stand label.
- **Implementation:** `HuntingTracker` traverses the loaded entity view once, then checks nearby exact labels only when it found a locally leashed entity. It plays only on a false-to-true state transition.
- **Expected effect:** one short cue at readiness, not a sound every tick.
- **Default/outbound:** on at64%; no simulated input or reel action.

### 7.3 Critter Behavior Assistant

- **Purpose:** surface the documented special interaction state of Blue Jay, Goldolot, Dustybit, and Hideonsun.
- **Inputs:** loaded entity names, local movement, held capture-tool name, progress labels, and exact capture confirmation.
- **Implementation:** bounded nearest-entity selection and per-behavior state calculate stand-still or interaction readiness. After a received capture, only that Critter name is suppressed for three seconds to prevent a stale entity from replaying the alert.
- **Expected effect:** center titles such as stand-still, follow-jumps, return-projectile, or ready prompts.
- **Default/outbound:** all behavior helpers and independent sound on at64%; advisory only.

### 7.4 Fairy Souls

In 0.3.14-alpha1, the renderer and confirmation handler share one list per island in `FairySoulWaypoint`. The Mod API modes `hub`, `mining_1` and `mining_2` select the Hub, Golemforge and Deep Caverns. When island data is pending, only a recognized location row can select those islands. Shared names such as Rock Petting Zoo are insufficient.

The single optional Maps switch controls pink beacon rendering. The renderer skips beams outside the camera view. A found or already-found confirmation can hide a listed soul within ten blocks. A matching local click takes priority for 40 ticks on the same island and profile. Without it, QCA uses the nearest point unless multiple souls are within six blocks. The original profile and island-coordinate keys are preserved, with room for 512 records per profile.

## 8. Critter Safari

### 8.1 Dashboard and Critterdex

- **Purpose:** summarize the current Safari run and biome collection.
- **Inputs:** received capture/chat lines, scoreboard/Tab tier and biome text, and local session time.
- **Implementation:** a session accumulator counts only parsed capture results and Shards. The official 37-Critter table provides biome membership and Shard rarity; Loot Share can update Wumpa prerequisites without entering the personal Critterdex.
- **Expected effect:** run time, Shards, Ticket Tier, biome progress, and complete captured/missing names in the combined HUD. Safari Essence is deliberately absent here.
- **Default/outbound:** all dashboard/Critterdex rows on; read/render only.

### 8.2 Cold and campfire safety

- **Purpose:** warn before dangerous Cold and point to a nearby recovery source.
- **Inputs:** received Cold value and already-loaded campfire Block Entities.
- **Implementation:** ordered one-shot thresholds are strictly above80 and90 by default. On first threshold entry, QCA scans only already-loaded chunks within a bounded radius and chooses the nearest campfire. The beacon remains while Cold is high and not falling, and closes as soon as a lower received value establishes a falling state.
- **Expected effect:** two center warnings with independent sound and a red beacon above the nearest eligible campfire.
- **Default/outbound:** on; thresholds configurable; sound64%; no movement or block interaction.

### 8.3 Doomspiral and Warden readiness

- **Purpose:** show when the inventory meets the encounter requirement and when the visible Warden can be captured.
- **Inputs:** local inventory count of exact Soothing Incense, loaded Warden age/pose in the bounded arena, and local-player latency.
- **Implementation:** the incense alert is one-shot at four or more. `WardenCooldownSupport` applies the known 140-client-tick window with latency compensation and rejects emerging/digging poses.
- **Expected effect:** center readiness titles and independent sounds; each Warden alerts once per ready transition.
- **Default/outbound:** both on at64%; no item use or capture action.

### 8.4 Critter and Sparkling visibility

- **Purpose:** distinguish capturable entities and rare Sparkling events.
- **Inputs:** loaded real entities, visible entity names, received Sparkling chat, and official Shard rarity mapping.
- **Implementation:** `EntityRendererMixin` adds real non-Armor-Stand Critters to vanilla outline rendering. Capture props and their supporting Armor Stands are explicitly excluded. Sparkling can use its own configured outline color and center alert.
- **Expected effect:** rarity-colored real Critters, no full Armor Stand support body, and a configurable Sparkling prompt/outline.
- **Default/outbound:** on; Sparkling sound64%; rendering only.

### 8.5 Floor Drop and quest items

- **Purpose:** make already-visible nearby drops and required inventory items easier to track.
- **Inputs:** nearby already-loaded String block states, loaded names/entities, and local inventory.
- **Implementation:** bounded periodic scans update the nearest distance and exact quest-item counts. Persistent objects are deduplicated before alerting.
- **Expected effect:** center prompt and/or combined-HUD rows with distance and counts.
- **Default/outbound:** on at64%; no pickup, pathing, or interaction.

### 8.6 Wumpa

- **Purpose:** track party prerequisites and optionally preview the visible charge path.
- **Inputs:** exact personal capture and teammate `LOOT SHARE ... catching a <Critter>` chat, Wumpa spawn/phase text, loaded Wumpa name carrier, loaded Ravager body, movement, and local collision clipping.
- **Implementation:** eight Icy prerequisite names are stored separately from personal Critterdex state. At 8/8 or an exact spawn signal, the checklist becomes `Wumpa: Spawned`. Optional route logic follows the nearest matching Ravager body, confirms movement/stillness in short windows, and clips a red forward line against local collision data.
- **Expected effect:** check/cross prerequisite list before spawn, then one spawned/phase row; optional red charge line.
- **Default/outbound:** HUD and alerts on, route prediction off, sound64%; no movement or capture.

### 8.7 Snoozle breakable wall

- **Purpose:** mark plausible breakable wall surfaces without highlighting the entire cave.
- **Inputs:** only nearby already-loaded block states.
- **Implementation:** once per second, a bounded flood-fill accepts a small connected component only when it contains both Cobbled Deepslate and Tuff. Single-material and oversized terrain components are rejected. Only faces adjacent to air are submitted as translucent quads. `ClientLevel.hasChunk(chunkX, chunkZ)` prevents any chunk request.
- **Expected effect:** thin translucent color on exposed wall faces; green by default and RGB configurable.
- **Default/outbound:** on; local render only.

### 8.8 Safari Belt

- **Purpose:** keep all four milestone levels and actual received bonuses in the belt tooltip.
- **Inputs:** currently opened Safari Milestone menu and Safari Belt tooltip/lore.
- **Implementation:** `SafariMilestoneParser` accepts combined rows and split title/lore layouts, rejects locked/progress-fraction false levels, and updates Cavern, Forest, Haunted, and Icy independently only when a higher confirmed level is observed. Levels are cached per account/profile. `SafariBeltTooltip` reuses the item tooltip pipeline and reads bonus text instead of hard-coding potentially changing totals.
- **Expected effect:** four milestone rows plus received attribute bonuses embedded in the normal item tooltip.
- **Default/outbound:** on; no menu opening or click.

## 9. Combat

### Ender Dragon outline

- **Purpose:** make Ender Dragons easier to locate in The End.
- **Inputs:** loaded Ender Dragon entity and received scoreboard location classified as The End/Dragon's Nest.
- **Implementation:** `EntityRendererMixin` uses the vanilla glowing/outline pipeline and returns the configured RGB color.
- **Expected effect:** clean configurable dragon outline, not an altered model or hitbox.
- **Default/outbound:** on; local rendering only.

### Power Orb & SOS despawn alert

- **Purpose:** warn when the local player's temporary Power Orb or Flare has ended.
- **Inputs:** exact client-received Power Orb despawn chat lines; the exact `WARNING_FLARE`, `ALERT_FLARE`, or `SOS_FLARE` item ID used by the local player through either air-use or use-on-block; the exact Flare held in either hand; and the received successful Flare placement sound (`entity.firework_rocket.launch`, pitch 1, volume 3).
- **Implementation:** Power Orb formatting is stripped before an exact four-name full-line match. A Flare use creates only a two-second pending candidate; the matching placement sound confirms it and starts a three-minute monotonic timer. Every confirmed replacement overwrites the active Flare and expiry atomically, so the previous expiry cannot fire. If a use callback is missed, the placement sound can recover only from a recognised Flare currently held by the local player. World/server changes and disconnects clear state silently. Entity unload, distance, and buff range are not inputs. Duplicate presentation is suppressed.
- **Expected effect:** `<Deployable Name> Despawned!!!` appears once in large English center text when the Power Orb message is received or a confirmed Flare lifecycle reaches its end.
- **Default/outbound:** feature, Power Orb alerts, Flare alerts, center text, and sound on; volume 64%. No chat, command, packet, interaction, or network request.

### Century Cake effect expiry alert

- **Purpose:** retain the real expiry time of every Century Cake bonus through reconnects and offline periods, then present one unambiguous renewal reminder.
- **Inputs:** exact received first-activation `Yum! You gain <bonus> for 48 hours!` or refresh `Big Yum! You refresh <bonus> for 48 hours!` chat lines and the local wall clock. Formatting and private-use stat glyphs are normalized before catalog matching. The offline catalog contains exactly 20 verified cake/effect pairs and their item-head profiles.
- **Implementation:** the normalized bonus resolves to one catalog entry and writes an absolute `now + 48 hours` expiry under the active account/Profile. The once-per-second checker marks newly expired entries before presentation, merges entries found in the same pass, and never creates separate per-effect settings.
- **Expected effect:** one default-on master alert, a center title, an independently configured local sound at the shared 64% default, and a local chat component. `/cake` and `/centurycakeeffect` open a read-only effects-style screen with cake icons, bonus, rarity, and remaining time.
- **Default/outbound:** enabled. Nothing runs automatically. The underlined `Click Here For Cake Eating` component carries exactly `/visit northwestcloudy`; Minecraft executes it only after the player clicks the component.

## 10. Equipped Pet HUD

### Purpose

Show the equipped pet's identity and useful progression without opening the Pets menu.

### Information used

- Received summon, despawn, and Autopet chat.
- Received `Pet:` Tab widget as periodic source of truth.
- Already-open Pets menu and nearby rendered pet profile when they match.
- Bundled offline profile/skin/accessory metadata generated from the inspected NEU repository snapshot.

### Implementation

`PetTracker` maintains active pet identity, level, experience, authoritative tier, and optional instance UUID. `PetSkinTracker` confirms a matching profile/skin/held item without reusing a complete unrelated ItemStack, and parses tier/UUID only from received Pets-menu `petInfo`. `PetHeadResources` creates a normal player head and never attaches synthetic `petInfo`; exact and longest skin-family matches handle animated/dynamic frames. `PetLeveling` applies a curve only to supported tiers, leaving SPECIAL/VERY_SPECIAL Phoenix progress unknown rather than mapping the shared red color to Common. Golden/Jade/Rose Dragons retain their level-200 curves. Confirmed state is keyed by exact pet instance when a UUID exists; Precursor Drone state without one is session-only. The offline accessory table contains 90 entries, including Contraband, Grungle, and Mining Off Camera.

### Dungeon transfers and reconnects

`PetTracker` retains the active pet across same-profile Dungeon transfers. It buffers the most recent eligible pet change for up to 15 seconds while waiting for SkyBlock confirmation. A live update from Tab, a server message or a confirmed active entry in an already-open Pets menu supersedes the recovered snapshot.

`PetDungeonRejoinCache` keeps one local record. QCA requires confirmed SkyBlock mode `dungeon`, a matching Minecraft account UUID, instance ID and server environment, and a record less than 10 minutes old. It rejects conflicting known profiles. Dungeon Hub does not qualify. Only live selections refresh the record. A disconnect saves the current live state before reset. The HUD marks a restored snapshot **Pet (reconnect cache)**. An explicit despawn clears the selection.

### Expected presentation

A sharp 3D player-head icon, rarity-colored `[Lvl N] Pet Name`, current-level XP and percentage, optional XP to max, optional skin name, optional overflow level, and pet item as icon+name, icon-only, or name-only. Values use one decimal with `k/m/b/t`. No line is shortened with an ellipsis. At max level, only the redundant to-max line disappears; the held item remains.

### Defaults and outbound behavior

The HUD and information rows default to on, with an icon and name for accessories. Recovery uses local data. It never opens the Pets menu, selects a pet, or downloads a texture. Firmament is optional.

## 11. Chat Peek

- **Purpose:** inspect chat history temporarily without opening Chat.
- **Inputs:** a configured held key/mouse chord and mouse wheel.
- **Implementation:** `ChatComponentMixin` renders focused-height chat when `ChatPeekManager.active()` is true. `MouseHandlerMixin` routes wheel input to chat or leaves it for the hotbar according to the selected mode.
- **Expected effect:** chat expands only while the chord is held; wheel controls chat by default.
- **Default/outbound:** feature on, chord unbound, scroll target Chat; no message is sent.

### 11.1 Chat Channel Switcher

- **Purpose and presentation:** when the opt-in feature is enabled on an officially confirmed Hypixel connection, `ChatChannelSwitcher` adds real narratable widgets directly above the vanilla `ChatScreen` input. The default order is All, Party, Guild, Co-op; Officer is a separate default-off setting inserted between Guild and Co-op. Full localized labels compact to one-character labels only when required, and an impossibly narrow row is hidden instead of clipped. Co-op is disabled only when an authoritative Location packet confirms a non-SkyBlock game. The complete row hides while the input begins with `/`, leaving command suggestions unobstructed.
- **Click and draft safety:** `ChatScreenMixin` gives a visible button rectangle priority over command suggestions, clickable chat text, and other screen children, including when that button is already current, pending, or unavailable. A physical click sends one exact `sendCommand` payload without changing the input, cursor, selection, history, or focus. The state moves from unknown/confirmed to pending; only an exact received server acknowledgement confirms the new channel. While pending, Enter on ordinary chat is consumed before vanilla can send, clear, or close the screen. Slash commands remain available, and no draft is queued or sent automatically.
- **Tracking:** `ChatChannelTracker` consumes both normal and canceled-display game-message paths even while the feature toggle is off. It accepts only anchored English, Simplified Chinese, and known mixed-language channel acknowledgements, the exact forced-to-All messages, and a bounded set of exact request rejections. A rejection retains the previous confirmed channel. A three-second timeout clears both pending and previously confirmed state because delivery is uncertain. Physical join/disconnect resets session state; ordinary world changes do not persist or guess a channel.
- **Commands and defaults:** All → `chat all`; Party → `chat party`; Guild → `chat guild`; Officer → `chat officer`; Co-op → `chat coop`. The master and Officer option default off. The feature does not inspect membership, request rosters, send probes, write channel state to disk, or use `sendChat`.

### 11.2 Party and chat command utilities

- **Inputs and bounded parsing:** `PartyText` removes Minecraft formatting before parsing. `PartyChatLine` accepts only received English Party Chat lines, extracts the sender, and accepts only a recognized `!` alias with normalized whitespace. `PrivatePartyRequestCommands` accepts only exact received English private-message bodies `!p`, `!party`, or `!invite`. Public chat, guild chat, unrecognized Party Chat text, and nonmatching private messages do not select an action.
- **Roster and completion:** `PartyRosterTracker` observes the client-visible party roster and resolves a player argument by exact case-insensitive name first, then a unique case-insensitive prefix. Ambiguous prefixes produce no command; a syntactically valid full player name remains usable when it is not in the observed roster. `!pt`/`!ptme` transfer leadership to the Party Chat sender; `//pt`/`//ptme` transfer it to the local player. The same resolver supplies command suggestions for aliases and player arguments.
- **Fast Party Commands:** this parent switch defaults off. Its independent children for Warp, All Invite, Transfer, Kick, Coordinates, Promote, Stream, Dungeon, and Kuudra default on. The local player's own `!` messages use one separate Boolean. Non-self `!warp` uses one audience and every other non-self `!` command shares another: None, Party members, Friends, Guild members, or Guild members and friends. Because parsing accepts only Party Chat, those audiences narrow already-proven party members; an independent case-insensitive whitelist is the only explicit non-self override. Friend membership is proven by the complete paginated `/fl` transaction already used by Party Auto Accept. Guild membership is stored only after a `/g members` transaction contains both Online and Offline headings, consistent section/total counts, and its closing rule; partial/online-only output remains unknown. Neither list nor the state-changing `/g onlinemode` toggle is requested automatically. `!warp`/`!w` and `!allinvite`/`!all`/`!allinv` retain shared cooldowns of five seconds and two seconds respectively.
- **Party Commands:** the separate local `//` parent and all nine independent children default on. It shares the same parser and command mapping but has no sender scope because it is local input. Known malformed `//` commands are consumed with local feedback; unknown `//` commands are not intercepted and remain available to other client/server command handlers.
- **Private utilities:** Party Auto Accept remains a separately configured local friend/whitelist check. Its account-scoped friend cache accepts only structured `/friend list` rows whose visible name, `/viewprofile` UUID action, and profile hover name agree. Each verified row from the currently visible page is immediately usable; only a complete ordered `1..N` traversal may replace the authoritative snapshot and prune former friends. Streamed rows must also exactly match `<name> is currently offline` or `<name> is in <location>`, so interleaved public, guild, or party chat cannot contaminate the roster. Normal and bold special friends remain distinct, and pre-schema-3 caches are invalidated for a fresh structured verification. Private-message Party Request is off by default and sends `party invite <sender>` only for an exact allowed received keyword. Quick Private `!p` is off by default; local `//invited <player>`, `//invited by <player>`, and `//i <player>` send `msg <player> !p`.
- **Exact mapping:** Warp → `party warp`; All Invite → `party settings allinvite`; Transfer → `party transfer <player>`; Kick → `party kick <player>`; Coordinates → `pc x: <x>, y: <y>, z: <z>` using the local block position; Promote → `party promote <player>`; bare Stream → `stream`; Stream followed by any pure decimal `<n>` → `stream open <n>`; Stream followed by `c`, `close`, or `off` → `stream close`. `fe`/`f0` → `joininstance CATACOMBS_ENTRANCE`; `me`/`m0` → `joininstance MASTER_CATACOMBS_ENTRANCE`; `f1`–`f7` → `joininstance CATACOMBS_FLOOR_ONE` through `CATACOMBS_FLOOR_SEVEN`; `m1`–`m7` → `joininstance MASTER_CATACOMBS_FLOOR_ONE` through `MASTER_CATACOMBS_FLOOR_SEVEN`; `t1`–`t5` → `joininstance KUUDRA_NORMAL`, `KUUDRA_HOT`, `KUUDRA_BURNING`, `KUUDRA_FIERY`, and `KUUDRA_INFERNAL`.
- **Session boundaries:** message-command deduplication and private-request deduplication are short-lived local guards. Roster, deduplication, and cooldown state are reset when the client disconnects; neither stores chat history.

## 12. Inventory and menu tools

### 12.1 Item timestamps

- **Purpose:** show item creation time and supported completion countdowns.
- **Inputs:** item components/lore already present in the local ItemStack.
- **Implementation:** `ItemTimestampTooltip` formats received timestamps as local24-hour, local12-hour, ISO, or RFC text and appends tooltip rows.
- **Expected effect:** timestamp/countdown beneath the normal tooltip.
- **Default/outbound:** on; local tooltip only.

### 12.2 Cursor memory

- **Purpose:** return the pointer near its last useful position when reopening a compatible screen.
- **Inputs:** local screen identity, cursor coordinates, elapsed local time.
- **Implementation:** `CursorPositionSaver` records and restores within the configured tolerance; it does not synthesize a click.
- **Expected effect:** cursor returns to the saved position when the matching screen reopens soon enough.
- **Default/outbound:** on,500ms tolerance; local pointer positioning only.

### 12.3 AOTE/AOTV sound customization

- **Purpose:** replace, rather than indiscriminately mute, Instant Transmission and Etherwarp sounds.
- **Inputs:** held SkyBlock item ID, local sound event/resolved sound path, source coordinates, and selected sound settings.
- **Implementation:** `SoundEngineMixin` delegates only nearby matching sounds while an Aspect of the End/Void is held. `TeleportSoundCustomizer` preserves vanilla mode or plays one selected vanilla sound with independent volume/pitch, guarded against recursion.
- **Expected effect:** vanilla sound by default, or Chorus, Enderman, Amethyst, XP Orb, End Portal Fill, or Shulker sound at the chosen volume/pitch.
- **Default/outbound:** customization available but both modes remain vanilla; local sound only.

### 12.4 Attribute Shard Fusion Guide

- **Purpose:** provide a complete local answer for both reverse recipe lookup and forward uses lookup without guessing an order-sensitive Attribute Fusion pair.
- **Bundled inputs:** `assets/qcloudy_addition/data/shard_fusions.json` is a committed offline snapshot cross-checked against the [Hypixel SkyBlock Wiki Attributes](https://hypixelskyblock.minecraft.wiki/w/Attributes), [Attribute Fusion rules](https://hypixelskyblock.minecraft.wiki/w/Attribute_Fusion), [SkyShards](https://github.com/Campionnn/SkyShards) commit `7adf1a88b90b9ad1aeb45fa49087cdfc6694cb9f`, the [NotEnoughUpdates item repository](https://github.com/NotEnoughUpdates/NotEnoughUpdates-REPO), the 0.27.2 notes, and the [official Bazaar product list](https://api.hypixel.net/v2/skyblock/bazaar). All 324 item/model/PNG resources are bundled. The older bulk fusion-data generator remains a 320-source pipeline until its upstream inputs publish every 0.27.2 field and is not authoritative for this snapshot.
- **Data calibration:** the runtime catalog is required to contain exactly 324 official Bazaar-listed Shards. C48 Chocobun, R28 Folf, L52 Flora, and U73 Packrat are added; Quartzfang and King Minos use the corrected 0.27.2 effects. Packrat's verified Bazaar product is `SHARD_PACKRAT_SKULL`, while its unpublished client internal ID remains empty instead of being guessed. Rainbug remains excluded.
- **Implementation:** `ShardFusionCatalog` loads and validates the committed JSON once, including normalized rich-text effect spans, acquisition methods, mob types, and semantic colours. Its search index covers name/ID/attribute/effect/rarity/category/family/skill/mob type/acquisition; ordered-pair indexes serve both Recipes and Uses, so a Shard with natural sources (for example Queen Bee) still exposes every Fusion recipe. Special rules are checked symmetrically while remaining ID outputs retain first/second-input order. Chameleon follows numeric ID stepping and rarity rollover. `ShardItemResolver` keeps a session-wide native-ItemStack cache: a matching stack already received in an open menu/inventory overrides the bundled item model, while every unseen catalog entry resolves to its own offline Shard texture instead of amethyst. QCA performs no HTTP or texture request; an already-received player head continues through Minecraft's normal item renderer.
- **Recipe arithmetic:** Chameleon consumes `1`; Reptile, Amphibian, and Elemental consume `2`; all other Shards consume `5`. An ID/Chameleon result yields `1`, a special-rule result yields `2`, and Pure Reptile displays its received level's 2–20% double-output chance. Up to three selectable outputs are shown in their actual order and never equal either input.
- **Presentation:** `ShardFusionScreen` supplies Details/Recipes/Uses tabs, searchable result rows, Back/Forward history, page controls, item icons, input amounts, outputs, yields, and an explicit order note. Details presents exact effect and acquisition lines, explicitly labels Fusion-only Shards, and shows the verified Fusion-recipe count whenever nonzero. Epic is Minecraft `§5`; other rarity/stat/category/mob-type/acquisition text uses reviewed semantic colours. Hovering clickable Shard text darkens and underlines only the visible text. Clicking outside search, `Esc`, or `Tab` releases text focus; clicking search restores it. Input pairs and output candidates are measured as compact centered clusters, and hitboxes are derived from the same visible bounds. Text wraps or scales instead of using ellipses.
- **Entry points/default/outbound:** the feature is enabled by default. Its secondary setting contains **Open Guide** and an optional unbound keyboard/mouse chord. `/qshard [English query]` is a local client command that opens the same screen with the query prefilled. It sends no server command, chat, packet, menu input, Wiki request, Bazaar request, or other network traffic.

### 12.5 Shard Planner, price bridge, and Hunting Box warehouse

- **Purpose:** generate a bounded, cycle-safe multi-step route for a target Shard/quantity while preserving the original Guide as the exact direct-recipe reference.
- **Route engine:** `ShardFusionPlanner` performs depth-bounded dynamic relaxation over all catalog Shards and ordered output recipes. A route can terminate at a direct hunt rate, an optional Bazaar purchase, an already-observed warehouse quantity, or a further Fusion. The selected route is expanded into an immutable tree with candidate alternatives, craft count, estimated cost/time, and hunt/buy/inventory material maps. Expansion has cycle, depth, arithmetic, and node-count guards. Materials Only changes presentation, not the calculation.
- **Rates and Kraken:** `shard_rates.json` is a versioned offline baseline transformed from the reviewed SkyShards rate data and required to match all 324 catalog IDs. The Rabbit Mafioso/Cat/Neighbor/Godmother shop baselines use their 24/18/12/6 stock over 124 hours; Packrat uses 64/124. Fusion-only Chocobun/Folf and probability-per-Copper Flora remain `0` because no source-supported hourly throughput exists. A locally saved player rate overrides the baseline. Hunter Fortune scales positive hunt rates. For Kraken, the planner can derive a rate from selected Kuudra tier, completion seconds, coins/hour opportunity cost, key cost, the documented tier multiplier, and 25 seconds of downtime. The local Crocodile level controls the 2–20% Pure Reptile expected multiplier; integer material totals remain conservative.
- **Prices:** `ShardPriceService` delegates asynchronously to `ShardBazaarService`, which accepts only the schema-v1 Shard response from the fixed `QcaApiClient` origin. `instant_buy` maps to Hypixel Bazaar `quick_status.buyPrice`; `instant_sell` maps to `quick_status.sellPrice`. Values must be finite and positive, product IDs must be bounded `SHARD_*` identifiers, and a local result is cached for at most ten minutes without crossing server metadata. No SkyHanni/Skyblocker/Firmament reflection or hard dependency remains. Missing, stale-expired, malformed, or unavailable values fail closed while Ironman and rate-only planning remain independent.
- **Warehouse:** once per second, `ShardWarehouseManager` checks only the currently displayed received container. The exact English title must match `Hunting Box` or `(current/total) Hunting Box`; each recognized Shard must expose a catalog ID/name and exact `Owned: N Shards` lore. Only that visible page is updated. A frame with zero recognized entries is ignored. Pages merge by Shard ID for the current local profile and are stored in `config/qcloudy_addition_shard_warehouse.json` using temporary-file replacement. QCA never sends `/hb`, requests another page, clicks a slot, or reads hidden inventory.
- **Screen and persistence:** `ShardPlanningScreen` provides Plan, Recipes, Shards, Fusion Lines, Warehouse, and Settings pages. Direct recipe filters have separate input/output values; Fusion graph nodes use local drag positions; modes, target, quantity, custom rates, graph positions, price-side preference, Kuudra parameters, and Materials Only persist through normal QCA config. The planner only renders information and cannot execute any plan step.

## 13. Persistence

- `config/qcloudy_addition.json`: language, feature settings, the default-off Dungeon admission master and 14 independent F1–F7/M1–M7 rule sets, per-HUD appearance/position/scale, remembered pet details, Hunting resources/Chapter/Benefactor/Safari Belt state, collected Fairy Soul keys, and Shard Planner settings/rates/graph positions. The old `autumecloudyaddition.json` is read once for migration. Schema 30 creates rules format 1 with every rule disabled and no Entrance entry.
- `config/qcloudy_addition_shard_warehouse.json`: per-local-profile Shard counts from Hunting Box pages that the player actually opened, plus the last observation time. It contains no hidden inventory or server-fetched data.
- `config/qcloudy-pet-rejoin.json` stores the account UUID, Dungeon instance, Alpha server flag, known profile, pet snapshot and observation time locally. Expired records cannot restore a pet.
- Configuration writes use a temporary file followed by atomic replacement when supported.

QCA stores no password, access token, Hypixel API key, chat history, remote account data, or reconnect address on disk.

## Dungeon Player Quick View and QCloudy service

The generic QCA Profile Viewer has been removed: no `ProfileCommands`, `/qpv`, `//pv` handler, profile screen/model/cache, item-price hover client, `/v1/pv/*` route, or `/v1/market/tooltip-prices` route remains. Shard Bazaar transport types now live under `market.shard`, keeping the existing Shard Planner independent from the removed package.

`DungeonJoinParser` accepts the exact Dungeon Finder newcomer message as the only admission target and returns a structured player/class/level event. It separately recognizes the exact queue-confirmation line and ordinary party joins for lifecycle bookkeeping. `DungeonQuickViewManager` is reached only after an authoritative Mod API Location confirms SkyBlock and the independent default-on Dungeon Quick View setting is enabled; it deduplicates repeat admission lines for two seconds, cancels requests across session changes, and analyzes only the captured newcomer. An `AbstractContainerScreen` click-boundary mixin observes only left-button `PICKUP` input. At the click, `DungeonPartyFinderFloorTracker` requires the exact `Group Builder` title, the clicked emerald-block `Confirm Group` with `Click to confirm!` lore, and named `Select Dungeon Type`/`Select Floor` entries with `Currently Selected:` lore. Catacombs, Master Mode, Entrance, and I–VII are normalized to `F…`, `M…`, or `E`; Search Settings, malformed proof, and unrelated clicks fail closed. The result is an inert 15-second candidate until the exact queue-success line promotes it. That confirmation begins a new listing generation and emits a localized detected-floor or `Missing` chat status. The tracker separately accepts an already-open Party Finder container whose bottom row proves the local player's own listing through the delist control; this can confirm or replace the cached floor and supplies roster authority. Queue confirmation still clears all roster and DUPE authority. The first complete own-listing roster in the new generation freezes players already present as trusted, and later ordinary/manual joins are trusted too. Those players are never profiled, rejected, kicked, or printed by admission handling; their classes exist only as DUPE context. Exact Party Finder newcomers remain pending until their own decision passes. Exact leave/removal/offline/disband/local-kick/new-party/delist messages, rejected admissions, listing/floor changes, world/server changes, and disconnects remove the applicable state and Group Builder candidate. A pending newcomer that arrives before the initial GUI roster remains pending and cannot be folded into the trusted baseline. The queued scoreboard remains a request/display fallback, but it is never an automatic-action authority.

`DungeonQuickViewService` validates player names and floor IDs, coalesces an identical in-flight request, and keeps a successful process-only result for Profile display for 60 seconds. An enabled automatic admission decision bypasses that completed cache and uses a new acquisition (or the identical request already in flight); its response has a ten-second local monotonic decision window and a source-epoch sanity check matching the backend's longest fresh-source contract. `QcaApiClient` sends one fixed-route request to `/v1/dungeons/quick-view/{target}` with the optional floor query. Its HTTPS origin, no-redirect policy, five-second connection timeout, full fifteen-second headers-plus-body deadline, and non-blocking four-MiB-bounded body subscriber are shared with the still-independent Shard request. A never-ending body is cancelled and completes as a timeout. `DungeonQuickViewSnapshot` accepts only bounded quick-view schema 1. Optional requirements evidence versions 1 and 2 are bound to the query name, resolved UUID, selected Profile ID/certainty, requested and returned F1–F7/M1–M7 floor, freshness, and source coverage. Version 1 remains transition-compatible but its average-Secrets value is forced to UNKNOWN; version 2 proves the matching selected-Profile scope. A missing, malformed, unsupported, stale, identity-mismatched, floor-mismatched, or uncertain evidence block becomes UNKNOWN; it is never coerced to a failing zero. Equipment and pets likewise retain present/confirmed-absent/unknown states.

`ModConfig.PartyFinderAutoKick` is separate from the Profile display and defaults off. Enabling it opens `DungeonAutoKickConfirmScreen`. Its format-version-1 map contains exactly F1–F7 and M1–M7, each with a separately allocated `DungeonFloorRequirements`; normalization drops unknown/Entrance entries, repairs missing or aliased objects by deep copy, clamps invalid numeric values, and preserves a disabled rule's saved value. Four numeric toggle/value pairs cover minimum exact-floor completions, maximum fastest completion milliseconds, minimum average Secrets, and minimum historical-highest Magical Power. Five Boolean toggles cover duplicate-class rejection and required Wither Blade, Terminator, Golden Dragon, and Ender Dragon. Every rule defaults off. The settings screen selects one floor at a time, so editing F7 cannot alter M7 or any other floor. Entrance has no rule object or policy fallback. Any master, rule-toggle, threshold, or parent Quick View edit increments an in-memory policy revision and cancels active admissions; later restoring the old value cannot revive an asynchronous decision created under the earlier revision.

`DungeonRequirementEvaluator` is pure and processes enabled rules in a stable nine-item order. Minimum comparisons use `>=`, the fastest-time maximum uses `<=`, equipment/pets fail only on confirmed absence, and duplicate class fails only after complete roster/identity/class reconciliation finds a named conflict. A confirmed Mage newcomer omits average Secrets from the finding list entirely; an unavailable newcomer class makes that enabled rule UNKNOWN. No enabled rules means the ordinary Profile path. A result is FAIL when at least one rule is confirmed failed, otherwise UNKNOWN when at least one rule lacks authoritative evidence, otherwise PASS. Thus a confirmed failure may coexist with a different UNKNOWN rule; UNKNOWN itself never becomes a failure.

`DungeonQuickViewMessage` builds one colored multi-line Profile component. Catacombs attaches an exact-XP `SHOW_TEXT` hover. Average Secrets uses exactly one decimal on the compact Profile card; the snapshot and evaluator keep the original full-precision value, and requirement-failure details use round-trip-safe formatting so close actual/threshold values remain distinguishable. The class line follows Odin's compact presentation: Archer, Berserk, Healer, Mage, and Tank are rendered as class-colored one-decimal levels separated by `/`, with the class name and exact XP in each value's hover, followed by a one-decimal Class Average. Any missing class keeps the average `Missing`. Armor, recognized weapons, and recognized pets are converted into local ItemStacks and attached through `HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(...))`, preserving Minecraft's native item-tooltip arrangement. PASS emits only this Profile; it adds no PASS/no-kick line. UNKNOWN emits the same Profile followed by all localized unknown reasons and never sends a command. A request/transport failure with no snapshot emits the bounded unavailable notice and cannot enter evaluation. Profile cards retain the red, bold, underlined manual `/party kick <validated player>` click action.

For a policy-bearing own listing, the manager freezes the join event, queue/listing generations, exact floor policy and policy revision, the names observed in the immediately pre-join own-listing GUI roster, membership identity, and authority session, then requests an initial fresh PartyInfo packet. QCA serializes its own overlapping admissions and gives every refresh a unique monotonic ticket. PartyInfo itself has no request ID and `HypixelModAPI` is shared by other mods, so required mixins wrap the entire shared `sendPacket` call: every successful PartyInfo send is serialized and appended to a FIFO for the current physical connection as either an exact QCA `(authority session, ticket)` owner or a foreign marker. A PartyInfo packet or error consumes exactly the oldest marker at the shared API handler entry, before registered third-party callbacks can throw or return; only an exact active QCA owner can create a snapshot. The packet constructor carries its network-decode `nanoTime` into later client-thread handling, exact snapshots are bounded, and missing/unmatched/errored/foreign/old-world/evicted traffic cannot be replaced by a newer snapshot. Each ticket records its own physical dispatch `nanoTime`; its three-second response deadline begins there rather than at enqueue, while the admission separately caps unsent queue waiting at ten seconds. Finishing, replacing, or cancelling an admission deletes only its pending unsent tickets—an active marker remains in the connection ledger until its response consumes that exact FIFO position. Ambiguous attribution poisons automatic authority until the physical connection changes, including across ordinary world changes.

The scoreboard admission state separately distinguishes confirmed Hub/queue context from empty/partial, departed, and active-dungeon context. Strong in-run evidence wins over stale queue rows. QCA rereads the live vanilla scoreboard before asking for the final PartyInfo snapshot and again inside the final guard, rather than allowing the periodic cache alone to authorize an action. Chat-cached classes never authorize DUPE. DUPE takes the frozen active QCA class roster excluding the current newcomer, takes fresh PartyInfo membership excluding that newcomer, and maps every frozen name through the live Tab UUID. Count mismatch, exact identity-set mismatch, missing identity, missing/malformed/conflicting/stale class, or unknown newcomer class returns a concrete DUPE UNKNOWN. Only DUPE stops; all other enabled rules continue, and any confirmed failure remains eligible for the independent final action guard. If any rule is confirmed failed, the manager requests a second final PartyInfo snapshot, emits every still-confirmed failed rule plus concrete errors, and immediately adjacent in the same client-thread decision turn may call `sendCommand("party kick <validated newcomer>")` once. The final guard rechecks authoritative SkyBlock state, the same session/world, queue and cached ownership-proven listing generations/floor, unchanged policy revision and values, the exact second PartyInfo ticket, local `LEADER` role, target UUID/Tab membership, and a unique action key. A cleared/replaced listing context, Entrance or scoreboard-only floor, partial/departed/active-dungeon state, PartyInfo timeout or staleness, no party, lost leadership, absent target, config change, session/world change, duplicate delivery, or missing connection prevents the automatic command. The client never prints PASS, “no kick command was sent,” or “kick sent,” never counts down or warns Party Chat, and never claims the server actually removed the player.

The source FastAPI service exposes one bounded Dungeon response. It resolves the name, loads player and SkyBlock Profiles concurrently, and treats Profile selection as certain only when exactly one Profile is marked selected. With zero selected Profiles it displays the most recently saved visible Profile; with multiple selected Profiles it displays the most recently saved among those marked selected, but both cases leave all admission evidence UNKNOWN. It projects only Catacombs/class XP, the requested floor's completions/fastest time, the selected Profile's Dungeon Secrets and explicit F1–F7/M1–M7 completion sum, historical-highest Magical Power, four armor slots, selected weapon presence, and two dragon pets. Entrance `0`, aggregate `total`, account achievements, and blood-mob compensations do not enter the average. Bounded NBT decoding retains formatted name and at most 80 lore lines for native client hover construction. Player/Profile sources are fresh for two minutes with a ten-minute stale ceiling used only on technical failure. Private/missing/malformed values and zero completed runs stay unavailable. Requirements evidence version 2 includes numerator, denominator, the `SELECTED_PROFILE_SECRETS_F1_F7_M1_M7_RUNS` scope, and completeness. The server key remains environment-only and the endpoint is not a generic proxy. The backend is deployed and restarted separately from the mod; installing the JAR does not update the service. A production HTTP query on 2026-10-16 verified fresh version-2 evidence and the inventory-coverage fix. The complete authenticated in-game Party Finder/PartyInfo/automatic-command flow still requires live validation. A version-1 production response keeps average Secrets UNKNOWN, and a response without supported evidence remains display-only/UNKNOWN.

`MarketManager` remains for the Shard Planner and fixed market API. It refreshes Bazaar every 60 seconds, active AH every 120 seconds, ended auctions every 30 seconds, and static resources every six hours; Dungeon requests do not start or accelerate collectors.
Release-check state and a confirmed remote result are process-memory only; no update response, notification history, username, UUID, or server address is persisted.

## Terminal Middle Click

`dungeons.terminalMiddleClick` is an independent, default-off Dungeons → Terminals toggle, separate from Quick View. Each physical ordinary left click revalidates official Mod API SkyBlock authority, live F7/M7 sidebar evidence, the current screen and player's actual ChestMenu, exact title and upper-container size, an occupied upper slot, and an empty cursor. Order, Name, Panes, Same Color/Rubix, and Melody qualify; Select Color is explicitly excluded. Insufficient evidence preserves the original input. Right clicks, Shift input, player-inventory slots, and dragging are unchanged; the player chooses the target and Melody timing.

A `ModifyArgs` at the `mouseClicked` call to `slotClicked` replaces `(button=0, ContainerInput.PICKUP)` with `(button=2, ContainerInput.CLONE)` and clears that press's `doubleclick` marker. Vanilla `skipNextRelease` prevents a release-time `PICKUP_ALL`. This replaces the same physical click rather than sending an additional input; it adds no solution choice, timing queue, or repeat loop. The existing Group Builder `slotClicked` observation hook remains separate, and exact terminal matching never identifies Group Builder.

The replacement is a standard container input sent to the server and must not be described as wholly passive or packet-free. Other mods' custom Terminal GUIs are outside this vanilla ChestMenu path. Authenticated live acceptance and every-modpack compatibility remain unverified.

## 14. Complete outbound-action inventory

| Trigger | Exact action | Automatic? |
|---|---|---|
| Player ordinarily left-clicks an occupied upper slot in an eligible F7/M7 terminal with Terminal Middle Click enabled | Replace the same vanilla container input with button 2 + `ContainerInput.CLONE`; preserve Select Color, right/Shift clicks, inventory slots and dragging | No; the physical press is required, with no answer/timing selection, queue or repeat loop |
| `/qca`, `/qc` | Opens the local QCA settings screen | No server payload |
| `/qshard [English query]` | Opens the local offline Shard Fusion Guide and pre-fills its search | No server payload |
| `/cake`, `/centurycakeeffect` | Opens the local Century Cake effects/timer screen | No server payload |
| Exact Dungeon Finder line announces a new group member while Dungeon Quick View is enabled | Performs one bounded, coalesced HTTPS quick-view request for that newcomer and prints/evaluates the local result | Automatic QCloudy HTTPS read; normally no Minecraft command |
| The own F1–F7/M1–M7 listing has an enabled admission policy | Sends one official `ServerboundPartyInfoPacket`; after a confirmed FAIL it sends one second final packet, for at most two fresh PartyInfo UUID/role snapshots per admission | Automatic authority refresh; not chat or a gameplay command |
| At least one rule is confirmed FAIL and every final guard still passes | Prints all confirmed failure reasons, then `sendCommand("party kick <validated newcomer>")` in the same client-thread decision turn | Yes; only after the separately confirmed, default-off master, an enabled exact-floor rule, fresh local-leader/target membership, and unchanged own-listing/session/policy guards |
| Player hovers a Dungeon Quick View statistic or item | Shows already-loaded local XP text or a native ItemStack tooltip | No network or server payload |
| Player clicks the underlined Dungeon Quick View kick action | `sendCommand("party kick <validated newcomer>")` through Minecraft's `RUN_COMMAND` chat click event | No; physical click required |
| Player opens the Shard Planner and its price snapshot loads | Performs one bounded asynchronous HTTPS Shard-price read from fixed `api.qcloudy.net`; no market collector is started | No Minecraft server payload; explicit user action |
| Player types `/th` | `sendCommand("warp torrhus")` | No |
| Player types `/helia` | `sendCommand("chapter torrhus")` | No |
| Player types `/cave` or `/warp cave` | `MODIFY_COMMAND` replaces a full, case-insensitive match with `warp restless_cave` without registering the `/warp` root | No |
| Player presses the middle button with the shortcut enabled in confirmed SkyBlock gameplay, no menu open and no matching QCA shortcut | Call `sendCommand("ld")` once and consume the press | No |
| Player clicks the underlined Century Cake renewal text | `sendCommand("visit northwestcloudy")` through Minecraft's `RUN_COMMAND` chat click event | No |
| Player clicks Reconnect | One normal Minecraft server connection to the remembered in-memory target | No |
| Player clicks an enabled Chat Channel Switcher button | `sendCommand("chat all")`, `sendCommand("chat party")`, `sendCommand("chat guild")`, optional `sendCommand("chat officer")`, or `sendCommand("chat coop")` | No; one physical click, official Hypixel authority, no pending request, and a non-current target are required |
| First world join in a Beta/Release build | After five seconds, at most one HTTPS `GET` in the client process to the fixed stable Release manifest; Alpha performs none | Yes; metadata check only, with no download or installation |
| Enabled Party Auto Accept receives a qualifying invite | `sendCommand("party accept <sender>")` | Yes, only after its local sender check |
| Enabled Private-message Party Request receives exact `!p`, `!party`, or `!invite` | `sendCommand("party invite <sender>")` | Yes, only after its exact message match |
| Enabled Fast Party Commands receives an allowed recognized Party Chat alias | `sendCommand` with the documented Party/Stream/`joininstance` payload | Yes, only after parent, child, self/audience/whitelist authorization, parser, completion, and cooldown checks |
| Enabled Quick Private `!p` receives local `//invited …` or `//i …` input | `sendCommand("msg <player> !p")` | No; typed locally |
| Enabled Party Commands receives a recognized local `//` alias | `sendCommand` with the documented Party/Stream/`joininstance` payload | No; typed locally |

`sendChat` calls: none. Generated `sendCommand` payloads include the physically clicked channel switch, the separately enabled Quick Private `!p` message and, only under the admission conditions above, `party kick <validated newcomer>`. Automatic movement, combat, capture, item use, block interaction, or reconnect: none.

## 15. Expected validation boundary

Automated tests validate parsers, defaults, routing, persistence normalization, boundary calculations, and archive structure. Local launches validate initialization with Fabric alone and with reviewed reference-mod combinations. They do not prove every future Hypixel wording, live entity layout, user resource pack, GUI scale, latency condition, provider update, or policy interpretation. A production HTTP query on 2026-10-16 verified fresh version-2 backend evidence and the inventory-coverage fix; the complete authenticated in-game Party Finder/PartyInfo/automatic-command flow remains a separate, uncompleted validation boundary. Release `0.3.9` therefore keeps the unified settings and HUD editors explicitly experimental; authenticated Hypixel and real-modpack regression remains a separate validation boundary.
