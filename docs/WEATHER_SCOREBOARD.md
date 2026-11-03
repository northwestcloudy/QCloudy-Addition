# Weather scoreboard evidence

Verified on 2026-11-03. The Weather HUD accepts the weather symbol received in the local SkyBlock sidebar and resolves it only within the currently identified island. It does not require an English weather name in that sidebar.

## Official font evidence

The local Minecraft download record identifies this [official Hypixel resource pack](https://resourcepacks.hypixel.net/SkyBlock/1b5b3899-cdc3-4c90-ac57-7d3867e099d5/84.zip), received again on 2026-11-03 at 02:52:20 UTC:

```text
Pack SHA-1: 5a79711e084ac6da613fb1195c4e69117566a528
Font: assets/minecraft/font/default.json
Bitmap: assets/hypixel_skyblock/textures/gui/weather.png
Bitmap SHA-256: fd48539441f77ae762fc689d07d781c794ec34c75021fd1819f557b64563ee7c
```

The pack file's SHA-1 matches the download record. Its default-font bitmap provider names `hypixel_skyblock:gui/weather.png`, with ascent 7, height 7, and this exact character grid:

```text
U+E090 U+E091 U+E092 U+E093 U+E094
U+E095 U+E096 U+E097 U+E098 U+E099
U+E09A U+E09B U+E09C U+E09D U+E09E
U+E09F U+E100 U+E101 U+0000 U+0000
```

This directly verifies the 18 weather code points and their bitmap positions. The resource pack does not contain an English weather-name table or establish which island currently emits each symbol. The official bitmap is inspected for provenance only; QCA does not bundle it or download it at runtime.

## Island and name association

The original island records, effects, IDs, and legacy names follow the [official SkyBlock 0.27.2 announcement](https://hypixel.net/threads/hypixel-skyblock-0-27-2-the-minister-update-greenhouse-qol-and-more.6159904/). Symbol-to-name associations are cross-checked with the [community Weather page, revision 865520](https://hypixelskyblock.minecraft.wiki/w/Weather?oldid=865520). These are separate evidence sources: the official font confirms characters, while the community table supplies current name and island associations.

The packaged catalog retains 11 islands and 22 weather records. A shared glyph is resolved within the current island, so, for example, Breeze on a mining island does not acquire Jerry's Workshop effects.

| Island | Mild record and glyph | Extreme record and glyph |
|---|---|---|
| Crimson Isle | `crimson_isle.ashfall`: Ashfall, U+E091 | `crimson_isle.hellstorm`: Hellstorm, U+E097 |
| Spider's Den | `spiders_den.rain`: Rain, U+E09A | `spiders_den.thunderstorm`: Thunderstorm, U+E100 |
| Moonglade Marsh | `moonglade_marsh.moonfall`: Moonfall, U+E099 | `moonglade_marsh.fog`: Fog, U+E09F; Thunderstorm display alias, U+E100 |
| Dwarven Mines | `dwarven_mines.breeze`: Breeze, U+E094 | `dwarven_mines.mist`: Mist, U+E098 |
| Crystal Hollows | `crystal_hollows.breeze`: Breeze, U+E094 | `crystal_hollows.rockfall`: Rockfall, U+E09C |
| Glacite Tunnels | `glacite_tunnels.breeze`: Breeze, U+E094 | `glacite_tunnels.snowstorm`: Snowstorm, U+E09E |
| The End | `the_end.wispful`: Wispful / Wispfall display alias, U+E096 | `the_end.void_storm`: Void Storm / Voidstorm display alias, U+E095 |
| Backwater Bayou | `backwater_bayou.smog`: Smog, U+E09D | `backwater_bayou.acid_rain`: Acid Rain, U+E090 |
| Lotus Atoll | `lotus_atoll.tropical_rain`: Tropical Rain, U+E101 | `lotus_atoll.blossoming`: Blossoming, U+E093 |
| The Garden | `garden.rain`: Rain, U+E09A | `garden.blooming`: Blooming, U+E09B |
| Jerry's Workshop | `jerrys_workshop.breeze`: Breeze, U+E094 | `jerrys_workshop.blizzard`: Blizzard, U+E092 |

The announcement uses Fog, Wispful, and Void Storm; the cited community revision uses Thunderstorm for Moonglade Marsh and Wispfall / Voidstorm for The End. The implementation preserves the original record IDs and legacy text names, adds compatible text aliases, and uses the received glyph's display alias. Thus Marsh U+E100 displays Thunderstorm, while legacy U+E09F remains Fog. The existence of U+E09F in the font does not prove that the live server still emits it. These name differences have not been independently confirmed from a fresh remote weather-menu capture.

## Parsing and freshness

Glyph recognition is limited to the `SCOREBOARD` evidence source. Only listed weather characters in a standalone symbol row or an accepted SkyBlock clock row can establish weather. Ordinary sun and moon symbols, unrelated player or event text, unknown islands, cross-island weather, and conflicting weather symbols do not establish a current snapshot.

The tracker keeps accepted scoreboard evidence for at most 15 seconds without a refresh. This short freshness bound bridges the server's alternating clock/weather display; it is not a weather duration or a prediction. Once evidence expires, the HUD hides the unconfirmed weather. Island/world changes clear the previous island's state immediately. An explicit recognized weather-clear message also clears state. A weather glyph alone supplies no remaining-time value, and the HUD does not manufacture a countdown from it or from a published weather schedule.

## Validation boundary

The user's live report establishes that the affected sidebar contains a weather icon rather than an English weather sentence. The official cached font verifies the supported characters, and regression checks can exercise their parsing, island scoping, conflicts, freshness, and invalidation.

No raw scoreboard packet/component capture from the user's remote game has been obtained, and no authenticated live-Hypixel acceptance test of this fix has been performed. Constructed scoreboard test inputs must not be presented as captured server fixtures. Build and automated-test success do not prove live timing, every sidebar layout, or successful rendering in the user's remote modpack.
