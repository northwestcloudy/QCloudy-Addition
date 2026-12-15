# QCloudy Addition 0.3.13 Release · 2026-12-15

Both client-only Fabric builds were produced in separate clean directories with Java 25, Gradle 9.6.1 and Loom 1.17.17.

| Minecraft | Fabric Loader | Fabric API | Automated tests | Isolated client scenarios |
| --- | --- | --- | --- | --- |
| 26.2 | 0.19.3 | 0.154.2+26.2 | 684 passed | 27 passed |
| 26.3 | 0.20.1 | 0.166.2+26.3 | 684 passed | 27 passed |

- Each target ran 89 test suites with zero failures, errors or skips. Coverage includes Dungeon pet transfers and rejoin caching, weather icons, terminal clicks and Wolf Slayer.
- Each client ran the final playable JAR with its SHA-256 verified. Accelerated and real-time cocoon tests each covered 11 bosses. P1 and P2 target choices matched Alpha 17. The model test checked 1,288 block states in each of three simulated locations. No bundled End pack remains.
- The 26.2 test harness was corrected for that version's ten-argument model submission method. Initial test launches with dummy credentials received authentication errors. Affected cases were rerun with external hostname resolution and proxy access restricted. The results here cover the final runs. No live Hypixel encounters or third-party mod combinations were tested.
- The packaged update checker accepted the matching playable asset for eligible older builds and ignored the current build, unsupported targets and Alpha. Both new builds embed stable sequence 3. Checks used a local manifest and nine JARs. The public manifest was not changed.
- All four JARs passed JDK archive validation, CRC, duplicate path, metadata, language and resource checks. Each build contains 324 matching Shard entries, 17 client Mixin registrations and the corresponding version-specific sources. The existing Hypixel Mod API version-format warning did not block either build.

| File | Bytes | SHA-256 |
| --- | ---: | --- |
| `QCloudy_Addition-0.3.13+26.2-Release.jar` | 4,207,474 | `f662d16a9b8482d08dc990be66b67f96b35c6218c3347f8aeefef20a9f4431fd` |
| `QCloudy_Addition-0.3.13+26.2-Release-sources.jar` | 3,293,279 | `f0106dd9fbd555685cfcba5e04dccf5adc3e877c1d840cc67dc6a3685b7d7fb4` |
| `QCloudy_Addition-0.3.13+26.3-Release.jar` | 4,207,720 | `3cd8b2cb9ee32bd5b1385099848b7dafe48df452ffffa04cc20bbd08aa48a2a8` |
| `QCloudy_Addition-0.3.13+26.3-Release-sources.jar` | 3,293,339 | `141bd4a2d73afbeff7903c245876981724c55cb271904c379cf0aafb5c789850` |

---

# QCloudy_Addition 0.3.12 Release · Minecraft 26.3 validation

2026-11-27. Minecraft 26.3 Release built with Java 25, Fabric Loader 0.20.1 and Fabric API 0.166.2+26.3.

- SDL3 key, modifier and mouse regressions passed. Fabric JUnit/Knot verified input hooks, Group Builder and the terminal conversion Mixin.
- Each of 26.3, 26.2 and 26.1.2 passed 74 suites and 547 tests, with zero failures, errors or skips. Only 26.3 release artifacts were regenerated in this delivery.
- The delivered 26.3 JAR initialized in an isolated client, reloaded resources and started the sound engine. No authenticated Hypixel gameplay was tested.
- Both 26.3 JARs passed archive, byte-for-byte copy and version metadata checks.

- `QCloudy_Addition-0.3.12+26.3-Release.jar` — SHA-256 `8aadfb85919e18e701457252296097301e0453df7418adc1555bb366f9e4048c`
- `QCloudy_Addition-0.3.12+26.3-Release-sources.jar` — SHA-256 `eea7313d54e562288a8fa841d25fa9eee6dc5ec0367964635b15774b5e22f797`

---

# QCloudy_Addition 0.3.12 Release validation

Date: 2026-11-16. Minecraft 26.1.2 and 26.2 were built separately with Java 25, Gradle 9.6.1, and their respective Fabric API dependencies.

- Preserve the Alpha3 scoreboard weather and terminal behavior. Team-color sidebar selection now uses each target's native Minecraft API. The shared priority and fallback tests pass on both targets.
- Each target passed 74 suites and 545 tests, with no failures, errors, or skips. Fabric JUnit/Knot verified both the terminal conversion and existing Group Builder Mixin on each target.
- All four JARs passed ZIP CRC, duplicate-entry, packaged JSON, JDK `jar --validate`, and `unzip -t` checks. The playable artifacts are client-only, include the weather and terminal changes, and declare their exact Minecraft versions. Release embeds stable baseline sequence 2.
- No installation or authenticated Hypixel gameplay was validated. The matching website files and update manifest are staged locally for deployment after the public assets are available.

- `QCloudy_Addition-0.3.12+26.1.2-Release.jar` — SHA-256 `3288b0bb87198601cf0fca23677464adbf6833873dda77dced62665007e9c0ad`
- `QCloudy_Addition-0.3.12+26.1.2-Release-sources.jar` — SHA-256 `8328006c05e7c4312b13fb0820d24aad8ac7879b7211ef66d949ab5fbf2e04cc`
- `QCloudy_Addition-0.3.12+26.2-Release.jar` — SHA-256 `18488caa63092fe121753a154df4f4197bf740a283e4261cec39edb900d79ebc`
- `QCloudy_Addition-0.3.12+26.2-Release-sources.jar` — SHA-256 `302eb446bb6753163ae01d1889c4200d3ef1623385c6aa1e5dbfc1e1ddde9ed4`

---

# QCloudy_Addition 0.3.11-alpha3+26.1.2 terminal-middle-click validation

Date: 2026-11-03; target: Minecraft 26.1.2 only; channel: Alpha.

- Add independent, default-off Dungeons → Terminals → Terminal Middle Click, persisted as `dungeons.terminalMiddleClick` independently of Dungeon Quick View.
- Require authoritative SkyBlock, a current live F7/M7 location row, the same ChestMenu/player container, exact title/upper-slot count, an occupied upper-container slot, and an empty cursor. Replace ordinary left PICKUP with button 2 / CLONE in Order, Name, Panes, Same Color, and Melody. Color, right/Shift clicks, carried items, player inventory, dragging, and uncertain contexts remain unchanged.
- Modify the existing `slotClicked` invocation inside `mouseClicked`, without an additional sender call. Clear doubleclick before vanilla sets skipNextRelease, preventing release-time PICKUP_ALL. There is no answer/timing judgement, queued clicking, or automatic repeated input.
- Java 25 offline `clean test build prepareRelease` passed: 74 suites / 545 tests, with no failures/errors/skips, 26 new cases over Alpha2. Two Fabric JUnit/Knot checks confirm the real Minecraft target contains both the conversion handler and existing Group Builder observer. These establish class transformation/signature validity, not live server packet counts.
- Both JARs pass ZIP CRC, duplicate-path, packaged-JSON, JDK `jar --validate`, and `unzip -t` checks. Release copies match build/terminal-alpha3/libs byte for byte. Playable contains 459 outer classes, all major 69, and a valid nested Hypixel Mod API. Version/channel/Minecraft/client metadata and both language resources match. The previous weather-icon repair remains packaged.

- `release/QCloudy_Addition-0.3.11-alpha3+26.1.2.jar` — 4,073,714 bytes — SHA-256 `22e804e6eba11f8318e0c9bb78a8d92a281b6e6b64831fa322ede7ab8e8834cc`
- `release/QCloudy_Addition-0.3.11-alpha3+26.1.2-sources.jar` — 3,244,806 bytes — SHA-256 `ebb0a5d3ac0527b0241ac7244e55e522e63dd6ea349b30c4e4b03a389285d1ba`

No installation, game launch, or authenticated Hypixel F7/M7 acceptance test was performed. Other mods' custom terminal GUIs are outside this vanilla ChestMenu click path. No JAR upload, public release/tag, website deployment, or backend deployment occurred. Earlier validation records follow.

---

# QCloudy_Addition 0.3.11-alpha2+26.1.2 weather-icon validation

Date: 2026-11-03; target: Minecraft 26.1.2 only; channel: Alpha.

- Match vanilla visible-sidebar name components/order and preserve weather Unicode. Resolve weather from the received symbol plus current island, without requiring an English sentence.
- The received official font verifies 18 weather characters. Sources and limits for the 11-island/22-record associations and name compatibility are in [WEATHER_SCOREBOARD.md](WEATHER_SCOREBOARD.md). Constructed regression rows are not captured remote-game fixtures.
- A 15-second scoreboard-evidence lifetime bridges brief blinking; only valid observations renew it. Unknown/conflicting/cross-island symbols cannot create weather; island/world changes and explicit ends clear it. Symbols invent no countdown.
- Java 25 completed offline `clean test build prepareRelease`; after adding day/night decoration compatibility, full `test build prepareRelease` passed again. Final result: 72 suites, 519 tests, no failures/errors/skips (36 new cases).
- Both JARs pass ZIP CRC, duplicate-path, packaged-JSON, JDK `jar --validate`, and `unzip -t` checks. Release copies match build/weather-alpha2/libs byte for byte. Playable contains 456 outer classes, all major 69, plus a valid nested Hypixel Mod API. Metadata is client-only, exact Minecraft 26.1.2, Java 25+, with matching Alpha/core/stable-baseline fields.

- `release/QCloudy_Addition-0.3.11-alpha2+26.1.2.jar` — 4,066,337 bytes — SHA-256 `c24d324367d43966fd0b1dd9575c270364edefa233acae6420cbad0fa1180a8a`
- `release/QCloudy_Addition-0.3.11-alpha2+26.1.2-sources.jar` — 3,242,116 bytes — SHA-256 `1163848e2003a26e153a91c1fab78c0eb8f5de229703abc33cfc9e89fdd2c302`

No installation, client launch, or authenticated remote-Hypixel acceptance test was performed. The new playable JAR still needs an in-game HUD check while a weather symbol is present. No tag, public release, JAR upload, website deployment, or backend deployment was performed. Earlier validation records follow unchanged.

---

# QCloudy_Addition 0.3.11 Beta validation status

Date: 2026-10-16<br>
Deliverable targets: Minecraft 26.1.2 and 26.2<br>
Java: 25.0.4; Gradle: 9.6.1; Fabric Loom: 1.17.17

## Scope

This output promotes the completed 0.3.10 Alpha development line to the next public-test core version, 0.3.11 Beta. It retains the existing client functionality and packaged data, updates current documentation, and makes the build-metadata test compare the actual Gradle channel/core/Minecraft/baseline values rather than a hard-coded Alpha version. The new core cycle resets `alpha_iteration` to 1; Beta filenames do not use that counter. Stable Release 0.3.9 and baseline sequence 1 remain unchanged.

## Automated and artifact verification

- Both targets completed Java 25 `clean test build prepareRelease`. Each target passed 70 suites / 483 tests, with 0 failures, errors, or skips: 966 passing client tests in total.
- Both playable JARs and both Sources JARs pass ZIP CRC integrity, duplicate-path checks, JDK 25 `jar --validate`, and `unzip -t`; each `release/` file is byte-identical to its corresponding `build/<minecraft>/libs/` file.
- Playable metadata declares `0.3.11-beta+<minecraft>`, exact target Minecraft, client-only environment, Java 25+, Fabric Loader 0.19.3+, matching Fabric API (0.155.2+26.1.2 or 0.154.2+26.2), and Hypixel Mod API. Homepage/source/issue metadata and Beta/core/baseline properties match. Each playable archive has 454 outer classes, all Java major version 69; the embedded Hypixel Mod API archive is present and passes CRC validation.
- The unchanged offline snapshot retains 324 Shards, rates, item definitions, models and textures, 11 weather islands, and 90 pet accessories. Packaged JSON parses successfully. Environment files, backend code, website files and Git internals are not present in the mod archives. The old 320-entry generator was not run.
- The build emitted the existing nonfatal Loom semantic-version warning for the nested Hypixel Mod API dependency's Maven version spelling; both builds and archive checks completed successfully.

## Local artifacts

- `release/QCloudy_Addition-0.3.11+26.1.2-Beta.jar` — 4,057,609 bytes — SHA-256 `7f8052a6f4529a7302fc57c5b90e49b0292b3043f49adbaf20bc24960e7fcf3a`
- `release/QCloudy_Addition-0.3.11+26.1.2-Beta-sources.jar` — 3,238,290 bytes — SHA-256 `ec3cb080ce3d5cabb636dafe0d07923d6b110753ad71e60fcc17d6d6f344f809`
- `release/QCloudy_Addition-0.3.11+26.2-Beta.jar` — 4,057,603 bytes — SHA-256 `6b1894553963e9e487e449863d0f0d49aa662fcf127164eb27a921b1c4d2bd41`
- `release/QCloudy_Addition-0.3.11+26.2-Beta-sources.jar` — 3,238,275 bytes — SHA-256 `b37b47b879d045839668d83b95a73416560e31ef74bc6fc9da9aa8df71090e4d`

## Backend, website and publication boundary

- The separate backend repair was validated earlier on 2026-10-16: 63 backend tests passed, and the production Quick View at 08:53:48 Asia/Shanghai returned HTTP 200, fresh player/Profile sources, evidence version 2, complete weapon coverage and no failed/missing containers. Those checks do not prove the authenticated in-game Party Finder/PartyInfo/automatic-command flow. Installing this JAR does not deploy the backend.
- This Beta task did not install a mod, launch a client, perform authenticated Hypixel gameplay, or validate every GUI scale or optional mod combination. Prior unauthenticated Alpha startup evidence is not Beta live-game validation.
- GitHub/Modrinth release files and bilingual upload copy are prepared for the user; this task does not create a tag or publish a public version. Matching local Beta website HTML is prepared separately, while the stable manifest and download script remain unchanged; no website deployment occurred.

---

# QCloudy_Addition 0.3.10-alpha13 SkyBlock 0.27.2 validation status

Date: 2026-10-08<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha13` adds evidence-bounded support for SkyBlock 0.27.2 without treating a schedule, nearby entity, formatting color, or incomplete third-party repository as authoritative state. It adds the 11-island Weather catalog and HUD, Safari Eagle observations, SPECIAL/VERY SPECIAL pet-tier handling, per-instance Precursor Drone metadata with all three Drone Mods, Mango Dye Tree Gift handling, bounded mob-level parsing, the four new Shards and reviewed rate/effect changes, plus regression coverage for Dungeon requirement boundaries, Group Builder freshness, and world-change invalidation.

## Automated/build status

- Minecraft 26.1.2/Java 25 `clean build prepareRelease` completed successfully: 70 test suites, 483 tests, 0 failures, 0 errors, and 0 skipped.
- Weather regressions cover the exact 11-island/22-weather table, explicit received timers, cross-island rejection, Mineshaft exclusion, explicit clear messages, and world/island invalidation. Safari Eagle and pet regressions cover bounded shop/widget evidence, owner binding, authoritative `petInfo` tier/UUID data, SPECIAL/VERY SPECIAL non-inference, and per-UUID Drone Mod isolation.
- The Shard catalog, rates, item definitions, models, and textures each contain 324 entries. C48 Chocobun, R28 Folf, L52 Flora, and U73 Packrat are included; Packrat's verified Bazaar ID is retained while its unpublished client internal ID remains intentionally empty. Rabbit shop rates use the documented stock over 124 hours, and source-supported upstream rate/effect changes are pinned with provenance.
- Both archives contain zero duplicate paths and pass JDK 25 `jar --validate` plus `unzip -t`. The playable JAR declares exact internal version `0.3.10-alpha13+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`. The `release/` copies are byte-identical to their `build/libs/` counterparts.
- A local target-stack startup loaded 94 mods, including BZA 3.4.1, Firmament 44.3, SkyHanni 7.41, SkyBlocker 6.8.2, Mod Menu 18, and QCA Alpha 13. QCA reached its client initialization log and resource reload with no QCA exception or crash report. The run was then stopped intentionally.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha13+26.1.2.jar` — 4,057,612 bytes — `e8701b4cda9b5c91af441aec9dfb844abf9effb9bf4e74e660393083ffa18a69`
- `release/QCloudy_Addition-0.3.10-alpha13+26.1.2-sources.jar` — 3,238,294 bytes — `4ed75c3db2724879474a4d1f4f195dbe950d5546f28fc7e3acbf17942e12dff5`

## Boundary

- The startup used an unauthenticated development account, so it does not prove live Hypixel weather/menu/widget wording, Eagle ownership, pet `petInfo` shapes, Party Finder behavior, or server-side command acceptance. No production backend, GitHub Release, or Modrinth version was deployed or published.
- The target stack exposed compatibility errors owned by its older third-party builds: SkyBlocker 6.8.2 rejected new `PHOENIX;7`/`PHOENIX;8` repository tiers, while SkyHanni 7.41 rejected new `HUNTING_FORTUNE`/`FISHING_NET` values and reported repository/network timing errors. These did not produce a QCA stack trace or terminate the client, and QCA does not patch another mod's private parsers.
- `tools/generate_shard_fusion_data.py` remains the older 320-source normalization pipeline because current SkyShards/NEU data still lacks some 0.27.2 fields. The committed 324-entry runtime snapshot is tested and source-pinned; rerunning that older generator is not part of this release validation.

---

# QCloudy_Addition 0.3.10-alpha12 overlapping-admission validation status

Date: 2026-09-11<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha12` fixes overlapping Party Finder admissions whose later PartyInfo tickets previously spent their three-second response deadline while waiting behind another admission in QCA's single-flight FIFO. Each initial/final ticket now starts that response deadline only at physical dispatch, retains a separate bounded unsent wait, and is removed from the pending queue when its admission finishes, is replaced, or is cancelled. The Party Finder admission Boolean row also shows a localized inline right-click editing cue beside its visual toggle without changing the established left/right-click behavior.

## Automated/build status

- Minecraft 26.1.2/Java 25 `clean test build prepareRelease` completed successfully: 67 test suites, 455 tests, 0 failures, 0 errors, and 0 skipped.
- Deterministic regressions prove that a second admission ticket has no dispatch timestamp while queued, receives a new timestamp only when actually sent, and derives its response deadline from that timestamp. A cancelled pending ticket is skipped and does not block the next ticket; existing exact-ticket, foreign-marker, world/connection reset, error, bounded-history, and final-guard tests continue to pass.
- Responsive settings coverage confirms that only a Boolean row with a secondary editor owns the inline cue and that its width remains bounded at wide and narrow row sizes.
- Both archives have zero duplicate paths and pass JDK 25 `jar --validate` plus `unzip -t`. The playable JAR declares exact internal version `0.3.10-alpha12+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`. The `release/` copies are byte-identical to their `build/26.1.2/libs/` counterparts.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha12+26.1.2.jar` — 3,991,045 bytes — `ce0ae61df71d51e977e4e7b5adf03362b53fc265f52af98cf5e704698df6f85e`
- `release/QCloudy_Addition-0.3.10-alpha12+26.1.2-sources.jar` — 3,200,035 bytes — `9ea0cca447500f14ef09bab055450e6d57dfb75babc2f23d8d3701a47aa01569`

## Boundary

- Automated tests prove queue/deadline/cancellation behavior and UI layout logic at source level. They do not reproduce authenticated simultaneous Hypixel Party Finder joins, network timing, or prove that Hypixel accepted and completed every emitted `party kick` command.
- This Alpha output does not deploy the backend, install the mod into a game directory, publish a GitHub Release/Modrinth version, or claim authenticated live Hypixel validation. Public Beta 0.3.10 and stable Release/update baseline 0.3.9 remain unchanged.

---

# QCloudy_Addition 0.3.10-alpha11 Group Builder floor-capture validation status

Date: 2026-09-11<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha11` captures the selected Catacombs floor at the exact `Group Builder` confirmation click, promotes that short-lived candidate only after Hypixel's exact queue-success message, and immediately prints the resulting `F/M/E` floor or `Missing` in chat. The existing ownership-proven Party Finder parser remains the later floor/roster confirmation path. Search Settings, unrelated clicks, malformed menu proof, stale candidates, and reset state fail closed.

## Automated/build status

- Minecraft 26.1.2/Java 25 `clean build prepareRelease` completed successfully: 67 test suites, 453 tests, 0 failures, 0 errors, and 0 skipped.
- Regression coverage includes normal F7, Master Mode M6, Entrance, pre-confirmation inertness, exact queue promotion, Search Settings/wrong-slot/non-emerald/malformed-lore rejection, 15-second expiry, and reset clearing.
- All 511 compiled project/test class files use Java major version 69. No Finder-style duplicate class/test copy was found, and both archives contain zero duplicate paths.
- Both archives pass JDK 25 `jar --validate` and `unzip -t`. The playable JAR declares exact internal version `0.3.10-alpha11+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.
- The playable archive contains the new `AbstractContainerScreenMixin`, updated floor tracker, bilingual status strings, and mixin registration. The `release/` copies are byte-identical to their `build/libs/` counterparts.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha11+26.1.2.jar` — 3,990,021 bytes — `819c9f729ebe3a7c2cdaca42c756ef42c2f2e9b1723b91817d827486baba67c7`
- `release/QCloudy_Addition-0.3.10-alpha11+26.1.2-sources.jar` — 3,199,320 bytes — `9207a31f4187d25fce7ef117ec03a897062c6ce503c20d8d0b8fe917c920f6c5`

## Boundary

- Automated tests prove the parser/state/output wiring at source level, not the exact current live Hypixel `Group Builder` item names/lore or an authenticated end-to-end newcomer request. The new chat status is intentionally the live diagnostic for that boundary.
- This Alpha output does not deploy the backend, install the mod into a game directory, publish a GitHub Release/Modrinth version, or claim authenticated live Hypixel validation. Public Beta 0.3.10 and stable Release/update baseline 0.3.9 remain unchanged.

---

# QCloudy_Addition 0.3.10-alpha10 corrected-output validation status

Date: 2026-09-09<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha10` is the correctly incremented Alpha handoff for the latest source. It replaces the mistakenly reused `alpha9` handoff number without changing the floor-retention, one-decimal average-Secrets display, evidence-v2, chat-channel switcher, visual-toggle, or admission-safety behavior already present in the source. The project version rule now explicitly requires every new Alpha artifact handoff, including a corrected rebuild, to increment `alpha_iteration` exactly once before building.

## Automated/build status

- Minecraft 26.1.2/Java 25 `clean build prepareRelease` completed successfully: 67 test suites, 449 tests, 0 failures, 0 errors, and 0 skipped.
- All 510 compiled project/test class files use Java major version 69. No Finder-style duplicate class/test copy was found, and both archives contain zero duplicate paths.
- Both archives pass JDK 25 `jar --validate` and `unzip -t`. The playable JAR declares exact internal version `0.3.10-alpha10+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.
- The `release/` copies are byte-identical to their `build/libs/` counterparts.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha10+26.1.2.jar` — 3,986,535 bytes — `9725d9259033dcd2a500912108c08d4b9b738f9cfa524f13c188cf5e07b679c7`
- `release/QCloudy_Addition-0.3.10-alpha10+26.1.2-sources.jar` — 3,197,326 bytes — `313499c503b0477acf96bc1663b75d59d279f37adb1859a0d2c8870305b6e0f6`

## Boundary

- This corrected Alpha output does not create or deploy a backend package, install the mod into a game directory, publish a GitHub Release/Modrinth version, or claim authenticated live Hypixel validation. Public Beta 0.3.10 and stable Release/update baseline 0.3.9 remain unchanged.

---

# QCloudy_Addition 0.3.10-alpha9 roster and evidence-v2 validation status

Date: 2026-09-09<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha9` completes the requested Party Finder membership/class lifecycle and replaces the unsafe cross-scope average-Secrets evidence. It also retains the already ownership-proven advertised floor across Hypixel's queue-confirmation GUI close, so the next Profile request still carries its floor, and renders average Secrets with one decimal on the compact Profile card. Existing and ordinary/manual party members are trusted and never checked or kicked; only exact Party Finder newcomers enter admission. Average Secrets uses the exactly selected Profile's Dungeon Secrets over only that Profile's explicit F1–F7/M1–M7 completions, and a confirmed Mage skips that rule. Evidence advances to version 2 while the client safely reads version 1 with its average forced UNKNOWN. The existing 14 independent F1–F7/M1–M7 policies, no-Entrance boundary, default-off master/rules, nine rule switches, and tri-state output remain unchanged.

## Source and static verification completed

- Exact queue confirmation starts a new listing generation and clears roster/DUPE authority, but retains a floor already proven from the local player's own listing. The request therefore does not lose `?floor` merely because Hypixel closes the GUI. Without prior ownership proof, the listing and floor remain absent. The first complete, ownership-proven own-listing roster becomes the trusted baseline; ordinary/manual joins are trusted too. Exact Party Finder newcomers remain pending until their own admission passes. A pending newcomer arriving before the first roster read remains excluded from the trusted baseline.
- Exact leave, removal, offline kick, party disband, local kick, joining another party, delist, listing/floor replacement, world/server/session change, rejected admission, and cancellation clear the applicable tracked state. A failed or departed newcomer cannot remain in later DUPE checks.
- DUPE excludes the current newcomer from both the frozen QCA roster and fresh PartyInfo, maps every remaining name through live Tab UUIDs, and requires equal counts, identical membership, and complete classes. Count, identity, mapping, or class uncertainty creates a concrete DUPE UNKNOWN only. Other rules continue; confirmed failures remain visible and may reach the independent final action guard.
- Evidence version 2 returns the selected Profile's `member.dungeons.secrets`, explicit F1–F7/M1–M7 denominator, `SELECTED_PROFILE_SECRETS_F1_F7_M1_M7_RUNS` scope, and completeness. Entrance `0`, `total`, account achievements, and `bloodMobKills / 4` are excluded. Missing/malformed data and zero completed runs stay UNKNOWN. Confirmed Mage omits the average rule completely; unknown class makes it UNKNOWN.
- Version-1 responses remain parseable during deployment transition, but average Secrets is forced UNKNOWN. Profile and rule copy labels `highest_magical_power` as historical Highest Magical Power.
- Profile average Secrets is formatted with exactly one decimal; the parsed snapshot and evaluator retain full precision, and failure details keep round-trip-safe actual/threshold formatting.
- PASS emits only Profile. UNKNOWN-only emits Profile plus concrete reasons and does not kick. FAIL emits all confirmed failures and concurrent concrete errors before the adjacent guarded `party kick <validated newcomer>` command, with no PASS, no-kick, or kick-sent line.

## Automated/build status

- Minecraft 26.1.2/Java 25 final `clean build prepareRelease` completed successfully: 67 suites, 449 tests, 0 failures, 0 errors, and 0 skipped. The backend regression suite was not rerun because this fix changes only client tracking, display formatting, and their Java tests; its last recorded run remains 50 passing tests.
- All 510 compiled project/test class files use Java major version 69. No Finder-style `* 2.class` or `TEST-* 2.xml` conflict copy exists.
- Both archives pass JDK 25 `jar --validate` and `unzip -t`, contain zero duplicate paths, and the playable JAR declares exact version `0.3.10-alpha9+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha9+26.1.2.jar` — 3,986,534 bytes — `58ff12c72d5e69130c0d738be0f34e20d833e6f92354ca5a06f9418d02a13ecc`
- `release/QCloudy_Addition-0.3.10-alpha9+26.1.2-sources.jar` — 3,197,325 bytes — `86b4aa561b86f1fb22da0fab89d84195de436de0ecf8e683f767b909d4ee9804`
- `release/qcloudy-api-0.3.10-alpha9-evidence-v2-patch.zip` — 7,115 bytes — `aae79ce49fb8076f7842d58f430a81f0ba78a65ebc63725d768cbf25c04eb022`; contains only `app/dungeon_service.py` and passes `unzip -t`.

## Deployment and live-validation boundary

- Building the mod does not deploy the backend. The separately handed-off Alpha 9 patch ZIP must be uploaded/extracted at `/opt/qcloudy-api` and the service restarted; until then a version-1 response keeps average Secrets UNKNOWN, and a response without supported evidence keeps backend rules UNKNOWN/display-only. Exact BaoTa steps and rollback are recorded in `backend/qcloudy-api/deploy/README.md`.
- No authenticated live Hypixel run has exercised the full real own-listing → newcomer → PartyInfo → output → optional command sequence. Local tests do not prove live menu/chat wording, leadership races, server acceptance, successful removal, or absence of every future false positive.
- This section does not claim a Minecraft 26.2 Alpha artifact, game-directory installation, production deployment, GitHub Release, or Modrinth publication. Public Beta 0.3.10 and stable Release/update baseline 0.3.9 remain unchanged.

---

# QCloudy_Addition 0.3.10-alpha8 Dungeon admission rules validation status

Date: 2026-09-08<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha8` adds an explicitly confirmed, default-off Dungeon Party Finder admission-action master around the existing default-on Profile display. Configuration schema 30/rules version 1 contains exactly 14 mutually independent F1–F7/M1–M7 policies and no Entrance policy. Each floor owns nine switches: minimum exact-floor completions, no duplicate class, maximum fastest completion time, minimum average Secrets, minimum Magical Power, and required Wither Blade, Terminator, Golden Dragon, or Ender Dragon. Numeric rules retain a separate toggle and value. Disabling every rule still produces the normal Profile and does not disable Dungeon Quick View.

The intended output contract is tri-state. PASS prints only Profile. UNKNOWN prints Profile plus all unavailable-evidence reasons and never kicks; a transport failure with no snapshot prints the bounded unavailable notice. FAIL prints all confirmed failed rules first and may send `party kick <validated newcomer>` immediately afterward in the same client-thread decision turn. The red underlined manual kick action remains on Profile cards. No path prints a PASS, no-kick, or kick-sent line or claims the server accepted the command.

## Source and static verification completed

- Source inspection confirms the fixed F1–F7/M1–M7 floor enum/map, separately allocated per-floor objects, disabled defaults, explicit enable confirmation, toggle-plus-value numeric model, saved-value retention, and defensive normalization for missing, duplicated, unsupported, and out-of-range configuration. Entrance has no settings object or policy lookup.
- Source inspection confirms the exact join parser carries player/class/level; the ownership-proven Party Finder entry captures the advertised floor and existing player/class lore; the scoreboard is request/display fallback only and cannot authorize an action.
- The pure evaluator uses `>=` minimums, `<=` fastest-time maximum, confirmed-absence-only item/pet failure, and named-conflict-only duplicate-class failure. A confirmed failure may coexist with UNKNOWN, but UNKNOWN is never promoted to FAIL.
- Requirements evidence version 1 binds query/resolved identity, exactly-one-selected Profile certainty, request/response floor, freshness, and source coverage. Missing/private/stale/mismatched/unsupported evidence, zero or multiple selected Profiles, and incomplete inventory, pets, or class roster fail closed. Current average-Secrets evidence explicitly returns `SCOPE_MISMATCH` because its account-wide numerator and selected-Profile denominator do not align. Decimal threshold/result rendering preserves distinctions beyond one decimal place. The MP rule reads `highest_magical_power`, a historical maximum rather than a live-current total.
- Source inspection confirms a qualifying policy requests fresh PartyInfo through the official Hypixel Mod API. QCA serializes its own requests with unique tickets; required mixins serialize all successful shared-API PartyInfo sends, including other mods, into a per-physical-connection ownership FIFO. Every packet/error consumes one position before registered handlers run, only the exact QCA session/ticket is retained, and the timestamp comes from packet decoding rather than delayed main-thread handling. Missing, foreign, unmatched, errored, evicted, old-world, or poisoned attribution cannot substitute the latest response. Immediately before an automatic command, the final guard rereads the live scoreboard and rechecks the same authoritative SkyBlock session/world, queue and own-listing generation/floor, unchanged policy revision and values, exact-ticket deadlines, local `LEADER`, target UUID membership/Tab identity, live connection, and one-shot action key. Failure reasons are emitted before the adjacent command call.
- Admission decisions bypass the 60-second Profile-display cache while still coalescing the same in-flight acquisition. A returned evidence snapshot has a ten-second local monotonic decision window and an epoch check matching the backend's longest fresh-source contract; exceeding either becomes UNKNOWN. Exact departure handling clears join de-duplication and the old membership epoch, including the offline-kick line, so a rapid legitimate rejoin starts a new admission rather than being silently discarded.
- `QcaApiClient` now collects response buffers through a non-blocking four-MiB-bounded subscriber. Its fifteen-second deadline covers both headers and the complete body; a body that never finishes cancels the transport/subscription and completes as a service timeout instead of leaving an admission pending forever.
- English/Chinese current-state documentation and Alpha 8 changelog/validation sections were updated without rewriting the historical Alpha 7 and older sections. Repository whitespace validation is recorded by `git diff --check`; the local Markdown structural check found no unbalanced fenced block or heading without its required following blank line.

## Automated/build status

- The final Minecraft 26.1.2 Java 25 `clean test build prepareRelease` completed successfully: 65 suites, 422 tests, 0 failures, 0 errors, and 0 skipped. The backend regression suite also completed with 48 passing tests.
- All 496 compiled project/test class files in the clean `build/26.1.2` target use Java major version 69, with no Finder-style `* 2.class` or `TEST-* 2.xml` conflict copies in that target. Both archives pass JDK 25 `jar --validate` and `unzip -t`, contain zero duplicate paths, and the playable JAR declares exact version `0.3.10-alpha8+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha8+26.1.2.jar` — 3,955,675 bytes — `c094b444d423e1914e38a065d0112ae493bc437fff7ff840d6d2c0f8376dbc62`
- `release/QCloudy_Addition-0.3.10-alpha8+26.1.2-sources.jar` — 3,184,328 bytes — `458b505d329f386fe538dc9ac0d88cc760730c765db5678efc278693c6ab2847`

## Deployment and live-validation boundary

- The Alpha 8 requirements-evidence backend source has not been deployed to production. Until the deployed quick-view response includes supported evidence version 1, enabled rules resolve to UNKNOWN/display-only and cannot authorize automatic removal.
- No authenticated live Hypixel run has exercised a real own Party Finder listing, structured newcomer line, fresh PartyInfo response, PASS/UNKNOWN/FAIL presentation, leadership/target race, or actual `party kick` server response. Static/unit/build checks cannot prove server acceptance, successful removal, policy permission, live menu wording, latency behavior, or absence of every future false positive.
- A cleared/replaced own-listing context, Entrance or scoreboard-only floor, private/missing/stale/network/evidence uncertainty, PartyInfo timeout/staleness, no party, lost leadership, departed target, rule changes, session/world changes, duplicate delivery, and a missing connection are expected no-action cases and still require authenticated live/manual verification.
- No Minecraft 26.2 Alpha artifact, production deployment, installation into a game directory, Git commit/push, GitHub Release, or Modrinth publication is claimed by this section. Public Beta 0.3.10 and stable Release/update baseline 0.3.9 remain unchanged.

---

# QCloudy_Addition 0.3.10-alpha7 floor, class, command authorization, and dropdown validation

Date: 2026-09-08<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha7` fixes the permanently missing Dungeon floor statistics by sourcing the floor from the local player's own proven Party Finder listing before queueing, adds the requested Class Average, and replaces per-command Fast Party sender scopes with the confirmed `!warp`/other-command audiences, independent self switch, command whitelist, complete friend/guild membership checks, and expandable multi-choice settings. This remains an unpublished Alpha; public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha7+26.1.2.jar` — 3,835,868 bytes — `f6ad6e1c136ce2a21f925c60c31515a91ad8510f3cb9c5ed8ba1ae0114a0685f`
- `release/QCloudy_Addition-0.3.10-alpha7+26.1.2-sources.jar` — 3,141,506 bytes — `7eae1eecbca327be263a2deb7bbd4b9f6ac6cba5b994051c2cca1cd99a4f94c2`

## Completed verification

- The final Minecraft 26.1.2 `clean test build prepareRelease` completed successfully with Java 25: 60 suites, 346 tests, 0 failures, 0 errors, and 0 skipped. All 364 project class files use Java major version 69 and both archives contain zero duplicate paths.
- Floor coverage accepts the local bottom-row Party Finder entry only when a delist bookshelf proves an active own listing, supports the local leader's matching search result while that control exists, parses normal/Master/Entrance lore, and rejects other listings, filter menus, and unproven results. The selected floor is passed to the unchanged bounded API request ahead of the queued-scoreboard fallback.
- Command coverage verifies independent warp/other audiences, the separate self switch, whitelist override for non-self party members, disabled-child precedence, conservative schema-29 migration, whitelist validation, complete/incomplete guild snapshots, online/offline section handling, account isolation, and persistence. Existing full paginated friend-list tests remain green.
- Chat-card coverage verifies the Odin class order, exact one-decimal Class Average, average `Missing` when any class is unavailable, exact separator endpoints, native item hovers, and the unchanged physical-click kick boundary.
- The settings implementation compiles the right-hand bordered current-value control and expandable list for every discrete multi-choice QCA setting and discovered provider enum; Boolean, slider, color, keybind, and action controls retain their existing interaction paths.
- Both JARs pass JDK 25 `jar --validate` and `unzip -t`. The playable JAR declares exact version `0.3.10-alpha7+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.

## Remaining live-validation boundary

- No authenticated live Hypixel Party Finder tooltip or newcomer join was exercised locally. Install this Alpha and verify one F/M listing so the real menu lore produces non-`Missing` Runs/Fastest values.
- No live multi-page `/fl`, complete online-plus-offline `/g members`, resource-pack/GUI-scale matrix, or physical dropdown interaction was exercised. Friend/guild permissions fail closed until the corresponding complete client-received list exists; QCA sends neither list command nor `/g onlinemode` automatically.
- No backend change or deployment is needed: the production quick-view route already accepts a floor and returns its statistics. No Minecraft 26.2 Alpha artifact, Git commit/push, GitHub Release, or Modrinth publication was performed by this build.

---

# QCloudy_Addition 0.3.10-alpha6 Dungeon Quick View presentation validation

Date: 2026-09-07<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha6` fixes the visible endpoint mismatch between Dungeon Quick View's upper and lower separators and changes only the class row's presentation to the compact Odin-style layout requested by the user. Archer/Berserk/Healer/Mage/Tank now appear as class-colored one-decimal values separated by `/`; each value retains a class-name and exact-XP hover, no class average is added, and unavailable class data remains `Missing`. The rest of the card, its one-click manual kick boundary, request/cache behavior, and every non-Dungeon feature remain unchanged. This is still an unpublished Alpha; public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha6+26.1.2.jar` — 3,802,669 bytes — `b09616947919dc1fc1568f3fd6c0955fe57c450fcb05f9366b28c01f46a82c3d`
- `release/QCloudy_Addition-0.3.10-alpha6+26.1.2-sources.jar` — 3,130,972 bytes — `63aa3934eed34bc1abc1627b1c0b880a66c4ac28b76accd1f4f2de090490286a`

## Completed verification

- The final Minecraft 26.1.2 `clean test build prepareRelease` completed successfully with Java 25: 59 suites, 333 tests, 0 failures, 0 errors, and 0 skipped.
- Class-row regression coverage verifies the exact compact text order, one-decimal values, Archer color, slash separators, removal of class underlining, class-name/XP hover, and explicit red `Missing` behavior. Existing manual kick, item hover, bounded schema, service/cache, session detection, fishing, and unrelated-feature suites remain green.
- Separator coverage includes a simulated font where the styled top line measures 331 pixels while each normal line glyph advances six pixels. The renderer selects one seven-pixel bold line glyph among normal glyphs, producing an exact 331-pixel lower line rather than rounding to 330 or 336.
- Both JARs pass JDK 25 `jar --validate` and `unzip -t`. The playable JAR declares exact version `0.3.10-alpha6+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.
- The playable JAR contains the dedicated Dungeon Quick View manager/message/snapshot classes and the independent `market/shard` implementation.

## Remaining live-validation boundary

- No authenticated Hypixel Dungeon Finder join or Minecraft chat render was exercised locally. The exact live font/resource-pack appearance, GUI scale, chat width, hover placement, and click behavior still require installing this Alpha and checking a real newcomer card.
- No server deployment is needed for this client-only presentation change; the QCloudy API schema and routes were not changed.
- No Minecraft 26.2 Alpha artifact or compatibility run was performed because this Alpha target is Minecraft 26.1.2 only. No Git commit, push, GitHub Release, Modrinth version, or server change was performed by this build.

---

# QCloudy_Addition 0.3.10-alpha5 Dungeon Quick View and fishing timing validation

Date: 2026-09-07<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha5` fixes two independent timing/failure defects without changing the successful Dungeon card contract or automating fishing. Dungeon Quick View now separates transport/service failure from real profile fields, suppresses repeated service-outage network requests for 30 seconds while still serving fresh session-cache hits, and refreshes the live queue scoreboard when a newcomer message arrives. Fishing Bite Sound now observes the final `!!!` ArmorStand metadata immediately after vanilla applies it while retaining the tick scan as a fallback. This remains an unpublished Alpha; public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha5+26.1.2.jar` — 3,800,065 bytes — `4b82e4faef72d19e1bf88d7126e1d801e736ce6821e26423db3040fb2fab8aa3`
- `release/QCloudy_Addition-0.3.10-alpha5+26.1.2-sources.jar` — 3,130,314 bytes — `b782694be9bc49ef5a257b8d174891d88647b32e516cf070ed89b893c546a790`

## Completed verification

- The final Minecraft 26.1.2 `clean test build prepareRelease` completed successfully with Java 25.0.4: 59 suites, 331 tests, 0 failures, 0 errors, and 0 skipped.
- Regression coverage distinguishes known player-specific 404 codes from an unknown route/service 404, verifies the 30-second outage gate, recovery, and cache-only fast path, rejects an all-`Missing` failure card and kick action, and preserves legitimate field-level missing data on successful snapshots.
- Queue-floor coverage verifies normal and Master Mode parsing, same-mode retention during a partial scoreboard update, immediate replacement by a complete new floor, and clearing on queue disappearance or incomplete mode change.
- Fishing coverage verifies event observation can immediately associate a new ownerless hook without consuming the tick-based association window on a miss. Existing direct-hook priority, old/other-player rejection, cast-versus-reel handling, and at-most-once playback tests remain green.
- Both JARs pass JDK 25 `jar --validate` and `unzip -t`. The playable JAR declares exact version `0.3.10-alpha5+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.
- The playable JAR contains `DungeonQuickViewFailureGate`, the dedicated Dungeon manager/message/service, `FishingBiteAlert`, `FishingBiteSession`, `FishingHookResolver`, and the registered `ClientPacketListenerMixin`. The independent `market/shard` implementation remains present.

## Remaining live-validation boundary

- No authenticated Hypixel Dungeon Finder newcomer or live water/lava bite was exercised locally. The exact live packet timing, profile privacy combinations, and one-sound behavior still require installing this Alpha and checking one real normal-floor join, one Master Mode join, one water bite, and one lava bite.
- The QCloudy API deployment was not performed by this local Mod build. The server checks supplied immediately before this pass reported local/public Quick View HTTP 200, local/public readiness HTTP 200, and the removed `/v1/pv` route HTTP 404.
- No Minecraft 26.2 Alpha artifact or compatibility run was performed because this Alpha target is Minecraft 26.1.2 only. No Git commit, push, GitHub Release, Modrinth version, server deployment, or API-key change was performed by this build.

---

# QCloudy_Addition 0.3.10-alpha4 Hypixel session detection validation

Date: 2026-09-07<br>
Deliverable target: Minecraft 26.1.2 only<br>
Compatibility test target: Minecraft 26.2<br>
Java: 25

## Scope

`0.3.10-alpha4` replaces every QCA server-address activation gate with one event-driven `HypixelSessionTracker`. The official Hypixel Mod API Hello packet confirms the network without relying on the address typed into Minecraft, and the official Location packet authoritatively identifies SkyBlock and supplies mode/map context. An exact Hypixel proxy brand plus a strict SkyBlock sidebar may bridge a delayed Location packet for passive display only; it cannot authorize a command. Dungeon Quick View requires an authoritative SkyBlock Location, while the existing Hypixel-wide party/chat command paths require official Hello confirmation. This remains an unpublished Alpha; public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Local build artifacts

- `release/QCloudy_Addition-0.3.10-alpha4+26.1.2.jar` — 3,793,719 bytes — `370a554d538334a81e6c93327dca60467b07c7515280091e50539d7e8462e87c`
- `release/QCloudy_Addition-0.3.10-alpha4+26.1.2-sources.jar` — 3,127,452 bytes — `577c1b371863bcb200b8b2ea8ee6b142b518de52fcb9ff5fe3994ad4967022c7`

## Completed verification

- The final Minecraft 26.1.2 `clean test build prepareRelease` completed successfully: 58 suites, 321 tests, 0 failures, and 0 errors.
- The same source compiled against Minecraft 26.2 and completed all 321 tests with 0 failures. No 26.2 Alpha artifact was produced because the Alpha policy remains Minecraft 26.1.2 only. The previously hard-coded build-metadata assertion now reads the active Gradle target, so it validates both supported targets instead of falsely failing on 26.2.
- Both 26.1.2 JARs pass JDK 25 `jar --validate` and `unzip -t`. The playable JAR declares exact version `0.3.10-alpha4+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, matching Fabric Loader/Fabric API requirements, and required `hypixel-mod-api >=1.0`.
- The playable JAR contains `HypixelSessionTracker` and the official `hypixel-mod-api-1.0.2+build.1+mc26.1` Fabric wrapper. That wrapper contains its MIT notice and the official `mod-api-1.0.2` core JAR.
- Source inspection finds no Hypixel/SkyBlock environment gate based on `ServerData.ip`, `hypixel.net`, or `hypixel.io`. The remaining `ServerAddress` use belongs only to Manual Reconnect, where preserving the address selected by the player is the intended behavior.
- Regression tests cover Hello-only confirmation, authoritative SkyBlock/other-game Location decisions, accelerator/proxy-style brand fallback, lookalike rejection, strict scoreboard structure, command fail-closed behavior, and world-change cleanup. Existing Dungeon Quick View, party, HUD, inventory, fishing, hunting, update, networking, and configuration suites remain green.
- Clean-JAR/source inspection still contains the dedicated `dungeon` and independent `market/shard` implementations and contains no removed generic Profile Viewer command or `cloudy/autume/addition/profile/` package.

## Remaining live-validation boundary

- No authenticated Hypixel session, accelerator endpoint, proxy that strips/preserves plugin messages, or real server transfer was exercised locally. Exact Hello/Location delivery timing and fallback duration still require an installed Alpha test on the live network.
- No live Dungeon Finder join, private-profile combination, resource-pack/GUI-scale matrix, or deployed QCloudy API was exercised in this pass. The previously validated Dungeon Quick View card implementation itself was not redesigned.
- No Git commit, push, GitHub Release, Modrinth version, server deployment, or API-key change was performed.

---

# QCloudy_Addition 0.3.10-alpha3 generic-PV removal and Dungeon Quick View validation

Date: 2026-09-04<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha3` removes the generic QCA `//pv` and `/qpv` feature, including its client source, tests, backend source, and routes, while preserving the independent Dungeon Player Quick View and Shard Planner. Dungeon Quick View reacts only to an exact Dungeon Finder newcomer message and never browses listings or kicks automatically. This remains an unpublished Alpha; public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Local build artifacts

- `build/libs/QCloudy_Addition-0.3.10-alpha3+26.1.2.jar` — 3,696,300 bytes — `fb8071730416cbbdcf79d576c1822149f94b0cb2bfcf4fbfe6f1c34d8188f2a7`
- `build/libs/QCloudy_Addition-0.3.10-alpha3+26.1.2-sources.jar` — 3,125,205 bytes — `070bf0fb3da4279de5e9d1be426301de0fd496f7a3e1931655d9b3aa0f16596f`

## Completed verification

- `./gradlew clean test build` completed successfully: 57 suites, 316 tests, 0 failures, 0 errors, and 0 skipped.
- The FastAPI backend completed Python compilation and 44 pytest cases. OpenAPI was regenerated with 6 fixed routes; it contains `/v1/dungeons/quick-view/{target}` and contains no `/v1/pv/*` or `/v1/market/tooltip-prices` route.
- Both JARs pass JDK 25 `jar --validate`. The playable JAR declares exact version `0.3.10-alpha3+26.1.2`, client-only environment, Minecraft 26.1.2, Java 25, and matching Fabric Loader/Fabric API requirements.
- Clean-JAR inspection contains the dedicated `dungeon` and independent `market/shard` classes and no `cloudy/autume/addition/profile/` entry or old Profile Viewer/command/service class.
- Regression tests cover exact Dungeon Finder join matching, ordinary-party/Kuudra rejection, queued-floor parsing, bounded schema/tri-state parsing, one-decimal levels, native underlining, aligned measured separators, click-only kick payload, hover attachment, request coalescing, transport cancellation, cache behavior, and Shard Bazaar independence.
- Backend tests cover selected-profile projection, the Catacombs level-50 cap, floor runs/fastest time, Secrets average, Magical Power, armor/weapon/pet extraction, bounded native lore, invalid floors, removed-route 404 behavior, cache and market regressions.

## Remaining live-validation boundary

- No authenticated Hypixel gameplay session, real Dungeon Finder party, real private-profile combination, resource-pack/GUI-scale matrix, or deployed QCloudy API was exercised in this local pass.
- Native item-hover construction is compiled and its attachment is regression-tested; exact in-game visual spacing, title-line appearance, and live item lore still require an installed Alpha pass.
- The backend changes have not been deployed, and no Git commit, push, GitHub Release, or Modrinth version was created.

---

# QCloudy_Addition 0.3.10-alpha2 visual profile and tooltip-price validation

Date: 2026-09-02<br>
Deliverable target: Minecraft 26.1.2 only<br>
Java: 25

## Scope

`0.3.10-alpha2` replaces the provisional recursive key/value Profile Viewer with a semantic graphical QCA screen and adds quantity-aware Bazaar/Auction House price rows to decoded PV item hovers. It remains read-only and client-only, opens only through `//pv [player or UUID]` or `/qpv [player or UUID]`, and still excludes Dungeon profile inspection. This is an unpublished Alpha; public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Deliverables

- `release/QCloudy_Addition-0.3.10-alpha2+26.1.2.jar` — 3,829,241 bytes — `ea13eab232746ac3c6e39ebad2144e7fb55a515121e611f74e81ca018c920813`
- `release/QCloudy_Addition-0.3.10-alpha2+26.1.2-sources.jar` — 3,173,162 bytes — `e1891e908b2fe718065d7c107e3dd075b72784142287c2448a01ea7786693a9c`
- `release/QCloudy_API-1.1.0+QCA-0.3.10-alpha2.zip` — 62,250 bytes — `5c5b7f0204a713cfd0a820af6e6f9687771b41de6a67ba47c6fbc70f3af37343`

## Completed verification

- `tools/build_all_versions.sh` completed `clean test build prepareRelease` for Minecraft 26.1.2. The Alpha-channel guard produced no Minecraft 26.2 artifact.
- The Mod completed 64 suites and 345 tests with 0 failures and 0 errors. The backend completed 61 tests; OpenAPI was regenerated and contains 9 fixed routes.
- Both JARs are byte-identical to their target-specific `build/26.1.2/libs/` outputs, contain 0 duplicate entries, and pass JDK 25 `jar --validate` plus `unzip -t`. Compiled classes use Java major version 69.
- The playable JAR declares exact version `0.3.10-alpha2+26.1.2`, `environment: client`, Java 25, Fabric Loader 0.19.3+, Minecraft 26.1.2, and the matching Fabric API dependency.
- The backend archive passes `unzip -t`, begins directly at `app/`/`deploy/`, and contains no `.env`, API key, SQLite data, tests, fixture data, Python bytecode, or cache directory.
- Regression coverage verifies semantic cards/progress instead of raw JSON trees, real inventory slot preservation, item ID/variant/count hover identity, local projection-limit notices, exact AH/BZ row ordering and wording, optional-value omission, full comma-grouped Coin formatting, quantity totals plus per-unit suffixes, measured pixel columns, strict response echo validation, 60-second tooltip caching, request coalescing, and cancellation isolation.
- Backend coverage verifies clean/base-only Low BIN, actual-variant Item NW Value, NPC/Bazaar totals, persistent clean-LBIN history, continuous 72-hour time-weighted averaging, coverage-gap rejection, bounded request batches, independent section projection budgets, and fail-closed missing/non-positive prices.
- Source/document whitespace checks, backend archive hygiene, Fabric metadata inspection, OpenAPI regeneration, and the absence of a 26.2 Alpha artifact passed.

## Deployment and manual-validation boundary

- The new `POST /v1/market/tooltip-prices` contract requires deploying the supplied QCloudy API 1.1.0 package and restarting the service; installing only the client JAR cannot provide the new hover-price rows.
- `3 Day Avg. Price` intentionally remains absent until the server has accumulated one continuous valid 72-hour clean-LBIN window. A collector coverage gap starts a new valid window instead of displaying a misleading average.
- This local validation did not claim an authenticated Hypixel in-game visual pass, every GUI scale/resource pack, every private-profile combination, or live deployment of API 1.1.0. The semantic UI and request paths are covered by compilation and regression tests, but final visual spacing and real account data still require an in-game Alpha pass.
- `0.3.10-alpha2` is not a GitHub Release, tag, Modrinth version, or stable update target.

---

# QCloudy_Addition 0.3.10-alpha1 profile and market validation

Date: 2026-09-01<br>
Deliverable target: Minecraft 26.1.2<br>
Java: 25

## Scope

`0.3.10-alpha1` adds the QCA-hosted read-only Player Profile Viewer and Bazaar/Auction House data path. It intentionally excludes Dungeon party profile inspection. The viewer is opened only through `//pv [player or UUID]` or `/qpv [player or UUID]`; QCA does not register ordinary `/pv`. This Alpha was built and tested only for Minecraft 26.1.2 and remains unpublished: public Beta 0.3.10 and stable Release/update baseline 0.3.9 are unchanged.

## Deliverables

- `release/QCloudy_Addition-0.3.10-alpha1+26.1.2.jar` — 3,737,569 bytes — `6c2c53d80a2c2ec7a0cf09dd3150aa3b0cc5183fdd00342f3cac0d085aff4fa2`
- `release/QCloudy_Addition-0.3.10-alpha1+26.1.2-sources.jar` — 3,142,983 bytes — `fa1c8f051cc45f5a1c68c82038e2003c90d71e4c505aec4efc6baea4c58d33f9`
- `release/QCloudy_API-1.0.0+QCA-0.3.10-alpha1.zip` — 56,597 bytes — `6df7c1f69ec9abd02e7fa3442f373c5c3845ea6f1048c79a1a487cdd9d4cfb41`

## Completed verification

- Minecraft 26.1.2 completed 59 suites and 331 tests with 0 failures, 0 errors, and 0 skipped tests. Minecraft 26.2 was not built or tested for this Alpha.
- The backend completed 56 tests, Python compilation, OpenAPI regeneration, and validation of all 8 documented routes.
- Both JARs passed `jar --validate` and `unzip -t`; the backend archive passed `unzip -t`, starts directly at `app/`/`deploy/`, and contains no `.env`, API key, SQLite database, test fixture, bytecode, or cache directory.
- The playable JAR declares the exact version `0.3.10-alpha1+26.1.2`, client-only environment, Java 25, Fabric Loader 0.19.3+, Minecraft 26.1.2, and its exact Fabric API dependency. Packaged release metadata remains Alpha with stable Release baseline sequence 1.
- Command registration, profile switching, 17 non-Dungeon sections, lazy Museum/Garden loading, cancellable bounded HTTP, draggable profile scrollbars, and the Shard Planner's QCA Bazaar snapshot path are covered by source and regression checks.
- Market regressions cover AH snapshot rollback prevention, ended-generation gaps, deduplication, stack unit pricing, bounded collectors, set-based sales queries, unknown/low-confidence fail-closed behavior, and the complete-estimate gate.
- Cache policy is bounded at 72 hours for player-name UUID mappings, 1 hour for complete SkyBlock profiles, 6 hours for Museum, 12 hours for Garden, 60 seconds for Bazaar, 120 seconds for active AH, and 30 seconds for ended-auction polling.
- Source and documentation whitespace checks passed.

## Deployment and manual-validation boundary

- At validation time, `https://api.qcloudy.net/health` returned `{"status":"ok"}`, while `/openapi.json` returned 404. Therefore the newly packaged backend has not yet been deployed; installing only the JAR will show the service-unavailable state for profile/market data.
- Public deployment requires a reviewed Hypixel Production application/key. The key belongs only in `/etc/qcloudy-api.env`; it is never packaged into or returned to the client.
- A new deployment needs seven continuous days of ended-auction collection before a net-worth estimate can be marked complete. Until then, or when any source is private/incomplete/low-confidence, QCA deliberately shows a partial lower bound or unknown value.
- No authenticated Hypixel session, live Production key, in-game visual pass, complete provider modpack, every GUI scale, or every private-profile combination was independently exercised in this local validation.
- `0.3.10-alpha1` is not a GitHub Release, tag, Modrinth version, or stable update target.

---

# QCloudy_Addition 0.3.10 Beta dual-target validation

Date: 2026-08-31

## Scope

Beta 0.3.10 promotes the complete Alpha 37 implementation for public testing and adds only release-channel/version documentation plus the previously missing Mod Menu Source Code link. It contains every completed player-facing change since stable Release 0.3.9.

## Final artifacts

- `release/QCloudy_Addition-0.3.10+26.1.2-Beta.jar` — 3,631,856 bytes — `61f9ddd64905d4d64e75183c035d8de018e762a81e20aa9691e42da7811c9733`
- `release/QCloudy_Addition-0.3.10+26.1.2-Beta-sources.jar` — 3,102,801 bytes — `161bfe36ea4253d18d141736d441be1274fabdb9a38165852004508e8c719ded`
- `release/QCloudy_Addition-0.3.10+26.2-Beta.jar` — 3,631,850 bytes — `47cdd80e3599f8eb587a3e7825e230f7b210edc250d00cfe8ab49cd364528f18`
- `release/QCloudy_Addition-0.3.10+26.2-Beta-sources.jar` — 3,102,787 bytes — `f9c0537ff92b686b502f229fe4c5b878032455351911eae3ffc0b5859c87cd2f`

## Completed verification

- Java `25.0.4` ran `clean test build prepareRelease` independently for Minecraft 26.1.2 and 26.2.
- Each target completed 293 tests with 0 failures, 0 errors, and 0 skipped tests.
- `jar --validate` and `unzip -t` passed for all four exact Beta archives.
- Both playable JARs use class major version 69, declare `environment: client`, Java 25, Fabric Loader 0.19.3+, the exact Minecraft target, and the matching Fabric API dependency.
- Expanded metadata versions are `0.3.10-beta+26.1.2` and `0.3.10-beta+26.2`.
- Packaged release metadata declares channel `Beta`, core version `0.3.10`, the exact Minecraft target, and stable Release baseline sequence `1`.
- Packaged launcher metadata contains homepage, sources, and issues. Mod Menu contains Website, Downloads, and Source Code links.
- The targeted sensitive-operation scan found only the documented user-entered `/th` and `/helia` payloads plus the shared gated party/private-message command dispatcher. No new movement, click, combat, item-use, packet, or telemetry path was added for the Beta promotion.
- Source and documentation diffs passed `git diff --check` before the build.

## Remaining manual validation boundary

- This audit does not claim a fresh authenticated Hypixel regression for the upgraded Bonzo message, all `/friend list` pages, Party Auto Accept, or live Party commands.
- It does not claim a fresh HMCL visual check of the Official Page action, a real Mod Menu inspection of all three links, full provider-modpack testing, or every GUI scale/OS/resource-pack combination.
- Beta is a public testing channel and remains a pre-release; it is not the stable Release and is not Hypixel endorsement.

# QCloudy_Addition 0.3.9 Alpha 37 current validation

Date: 2026-08-30<br>
Deliverable Alpha target: Minecraft 26.1.2<br>
Compatibility-only target: Minecraft 26.2<br>
Java: 25

Final deliverable artifacts and SHA-256:

- `release/QCloudy_Addition-0.3.9+26.1.2-Alpha-37.jar` — 3,631,814 bytes — `cb8c923d4e2d333b5001dfec068ab6a4cd40c24afa81731f7847b725b0f7a765`
- `release/QCloudy_Addition-0.3.9+26.1.2-Alpha-37-sources.jar` — 3,102,759 bytes — `30da6186f5effec7dde02865ad65959cc0f8c33e88f5835a8aacbd4c81a50215`

Alpha 37 repairs friend-list synchronization for Party Auto Accept and makes QCA's settings scrollbars directly interactive. `/friend list` headers, structured friend rows, and footers may now arrive as separate chat components. Each row whose visible name, `/viewprofile` UUID action, and profile hover agree is usable immediately; only a complete ordered traversal may prune the authoritative cache. Independent streamed rows are additionally restricted to exact offline or location status lines, preventing interleaved public, guild, or party chat from entering the roster. The friend-cache schema is now 3, so older potentially empty or over-trusted caches require one fresh structured verification. The main settings catalog, feature settings, compatibility report, and party whitelist now share a browser-style scrollbar with thumb dragging, out-of-track capture, track page clicks, and a wider input target.

Verified in this workspace:

- Minecraft 26.1.2 independently ran 293 tests in 51 suites with 0 failures, 0 errors, and 0 skipped tests.
- Minecraft 26.2 independently ran 293 tests in 51 suites with 0 failures, 0 errors, and 0 skipped tests as a compatibility check only; no 26.2 Alpha artifact is published or delivered.
- Friend-roster regression coverage includes the supplied page-one names and online/offline status forms, streamed and aggregate components, immediate current-page authorization, normal/bold classification, ordered full-snapshot pruning, structured public/guild lookalike rejection, session reset, and schema-2 invalidation.
- Scrollbar regression coverage includes proportional/minimum geometry, exact top/bottom mapping, grab-offset preservation, dragging beyond the track, track paging and end clamping, hidden-state inertness, wheel suppression while grabbed, post-release wheel recovery, and the main-catalog gutter.
- The packaged playable JAR declares `0.3.9-alpha.37+26.1.2`, requires Java 25, targets Minecraft 26.1.2, and contains the compiled `VerticalScrollbar`, `FriendRoster`, and schema-3 store implementation.
- The playable and Sources JARs are byte-identical to their target-specific `build/26.1.2/libs/` outputs and pass both JDK 25 `jar --validate` and `unzip -t`.
- Archive inspection found 0 duplicate entries and no conflict-suffixed class entries in either deliverable.
- Alpha 37 is an unpublished Alpha build. These checks do not convert it into a Beta or Release and do not authorize a GitHub Release, tag, or Modrinth version publication.

Outstanding live regression boundary:

- Automated components model Hypixel's structured click/hover rows, but this build was not independently launched in an authenticated Hypixel session. Run `/fl`, verify a visible normal and bold special friend can trigger the selected auto-accept mode, and browse every page once to confirm stale entries are pruned.
- Drag each new scrollbar thumb, move the pointer outside the track while held, and click above/below the thumb in the full modpack. The first 180 ms opening animation retains the pre-existing visual/input scaling mismatch, so this check should also be repeated after the animation completes.

---

# QCloudy_Addition 0.3.9 Alpha 36 validation

Date: 2026-08-30<br>
Deliverable Alpha target: Minecraft 26.1.2<br>
Compatibility-only target: Minecraft 26.2<br>
Java: 25

Final deliverable artifacts and SHA-256:

- `release/QCloudy_Addition-0.3.9+26.1.2-Alpha-36.jar` — 3,622,011 bytes — `928ca6ec4b47c621845506ff50ef25fdb22374df9bbc23cd7c14575a3fcf1869`
- `release/QCloudy_Addition-0.3.9+26.1.2-Alpha-36-sources.jar` — 3,099,291 bytes — `864262c8a46ad4669a5e01f2ce874b4ff6e7b8d0e70c68be86adf9acf5c1dfae`

Alpha 36 fixes upgraded Bonzo's Mask activation detection. QCA now accepts both exact confirmed server messages—`Your Bonzo's Mask saved your life!` and `Your <U+E068> Bonzo's Mask saved your life!`—as the same Bonzo cooldown activation. The private-use upgraded-item glyph is preserved during normalization; unrelated or incorrect private-use glyphs still fail closed.

Verified in this workspace:

- Minecraft 26.1.2 independently ran 278 tests with 0 failures, 0 errors, and 0 skipped tests.
- Minecraft 26.2 independently ran 278 tests with 0 failures, 0 errors, and 0 skipped tests as a compatibility check only; no 26.2 Alpha artifact is published or delivered.
- Regression coverage confirms the ordinary and upgraded Bonzo messages share one 360-second cooldown and one two-second duplicate window, accept embedded Minecraft formatting codes, and reject the wrong private-use glyph or near-match text.
- The packaged playable JAR declares `0.3.9-alpha.36+26.1.2` and contains the exact upgraded Bonzo server message.
- The final playable and Sources JARs pass both JDK 25 `jar --validate` and `unzip -t`.
- Archive inspection found no duplicate or conflicting class entry.
- Alpha 36 is an unpublished Alpha build. These checks do not convert it into a Beta or Release and do not authorize a GitHub Release, tag, or Modrinth version publication.

Outstanding live regression boundary:

- The exact upgraded line was copied from the player's live Hypixel chat, but this local build was not independently launched in an authenticated Hypixel session. Install Alpha 36 and trigger the upgraded Bonzo's Mask once to confirm the title and cooldown HUD appear in the full live modpack.

---

# QCloudy_Addition 0.3.9 Alpha 35 validation

Date: 2026-08-29<br>
Deliverable Alpha target: Minecraft 26.1.2<br>
Compatibility-only target: Minecraft 26.2<br>
Java: 25

Final deliverable artifacts and SHA-256:

- `release/QCloudy_Addition-0.3.9+26.1.2-Alpha-35.jar` — 3,621,965 bytes — `31f22a427bce1472660512942cbfb6c0cc7c676569f9938f52b793743cc54939`
- `release/QCloudy_Addition-0.3.9+26.1.2-Alpha-35-sources.jar` — 3,099,206 bytes — `3d97118ddb63930937697cf90553aa29a8c57fdcf858434b2167dae59cbbfbc2`

Verified in this workspace:

- Minecraft 26.1.2 ran 277 tests with 0 failures, 0 errors, and 0 skipped tests.
- Minecraft 26.2 independently ran 277 tests with 0 failures, 0 errors, and 0 skipped tests as a compatibility check only; no 26.2 Alpha artifact is published or delivered.
- The final playable and Sources JARs pass both JDK 25 `jar --validate` and `unzip -t`.
- Archive inspection found no duplicate or conflicting class entry.
- Alpha 35 is an unpublished Alpha build. These checks do not convert it into a Beta or Release and do not authorize a GitHub Release, tag, or Modrinth version publication.

---

# QCloudy_Addition 0.3.9 Release dual-target validation

Date: 2026-08-25<br>
Minecraft: 26.1.2 and 26.2<br>
Java: 25

Validated artifacts and SHA-256:

- `release/QCloudy_Addition-0.3.9+26.1.2-Release.jar` — 3,509,330 bytes — `bd6c986fbed65d2fe0368e275efd72996b48ad420550ead82c67c19b79b608cb`
- `release/QCloudy_Addition-0.3.9+26.1.2-Release-sources.jar` — 3,058,260 bytes — `e72e00f402fb7a8e60e2830cf556172f508c25f7e9a99c2461706de4a080beb5`
- `release/QCloudy_Addition-0.3.9+26.2-Release.jar` — 3,509,334 bytes — `bb3273bb3eb4135ff60c7c647e75f2ade86ca5c967e99b39311e179cc0368e97`
- `release/QCloudy_Addition-0.3.9+26.2-Release-sources.jar` — 3,058,249 bytes — `e6d8ee0d00498102826816e8f688bdc730bbfb1133dc4e66ed120de82f6d5891`
- `release/QCloudy_Addition_Website-0.3.9-20260825.zip` — 1,525,939 bytes — `0b6a640a770a7f02a141d13dc1c37ee288e0f37ee472adb1e6c6c19957f194a3`

Verified in this workspace:

- `tools/build_all_versions.sh` completed `clean test build prepareRelease` successfully for both Minecraft targets.
- Each target ran 197 tests with 0 failures and 0 errors.
- Expanded metadata declares `0.3.9+26.1.2` or `0.3.9+26.2`, the exact Minecraft target, its matching Fabric API dependency, Java 25, and `environment: client`.
- All inspected class files use Java major version 69 (Java 25).
- English and Simplified Chinese each contain 534 language keys, and both key sets are identical.
- Both playable JARs contain exactly 320 per-ID Shard item definitions, 320 models, and 320 textures.
- All four artifacts pass JDK 25 `jar --validate` and `unzip -t`. Every file is byte-identical to its corresponding copy under the target-specific `build/*/libs/` directory.
- Release 0.3.9 preserves the client-only behavior boundary and adds no autonomous movement, menu clicking, combat, fishing, fusion, or server-command loop.
- Unified settings management and unified HUD management remain separate, default-off experimental concept tests. Passing local contract tests does not establish compatibility with future provider updates.
- The website deployment archive passes `unzip -t`, contains no outer wrapper directory, excludes the preserved historical website ZIP, and has valid local links across all six HTML pages. Its bundled JavaScript passes Node syntax checks.

Outstanding live regression boundary:

- Automated tests and archive checks do not replace an authenticated Hypixel session or a full current provider-mod pack. Natural Power Orb/Flare expiry, SOS replacement timing, Century Cake activation/expiry, Tree Gift ownership signals, and provider-backed setting/HUD writes still require live regression before compatibility can be treated as confirmed.
- The website package, GitHub Release, Modrinth entry, and GitHub Wiki were prepared locally but were not deployed or published by this validation run.

---

# QCloudy_Addition 0.2.9 Alpha 30 single-target validation

Date: 2026-08-21<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-0.2.9+26.1.2-Alpha-30.jar`
- `release/QCloudy_Addition-0.2.9+26.1.2-Alpha-30-sources.jar`

SHA-256:

- 26.1.2 playable: `731ba81dfd0d0c55263aaf682be4adf2ce4325bbb3c401c3163e8097761ac319`
- 26.1.2 sources: `ffc4576997997017c720d5d728d381cb3792608745d0ee272ee88fd93ce3b402`
Version 0.2.9 Alpha 30 fixes replacement Flare lifecycles. Using a recognised Warning, Alert, or SOS Flare while one is already active immediately replaces the active Flare and expiry, so the prior three-minute deadline cannot survive even when a replacement omits the initial placement-confirmation signal. Use-on-block placement is observed, and an exact placement sound can recover a missed use callback only while the local player holds a recognised Flare.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully for Minecraft 26.1.2.
- The test suite ran 197 tests in 37 suites with 0 failures, 0 errors, and 0 skips.
- Regression coverage confirms that replacing the same SOS at two minutes immediately restarts a complete three-minute timer without requiring a second confirmation signal, a missed second use callback is recovered from the exact held SOS plus placement sound, and an unrelated held item cannot reset the active lifecycle.
- **General -> Supported Mods** opens with both independent controls visible: **Manage Other Mod Settings** and **Manage Other Mod HUDs**. Regression coverage requires both entries to remain registered, and both persisted defaults remain off.
- Expanded metadata declares `0.2.9-alpha.30+26.1.2`, the matching Minecraft target, required Fabric API version, and a client-only environment.
- All class files use Java major version 69 (Java 25).
- English and Simplified Chinese each contain 534 language keys, and both key sets are identical.
- The playable JAR contains the complete 20-cake catalog. Starborn resolves to `Hunting Fortune` and `+1 Hunting Fortune`.
- Both artifacts pass JDK 25 `jar --validate` and `unzip -t`. Every release artifact is byte-identical to its corresponding copy under `build/libs/`.
- The playable artifacts retain the client-only behavior boundary: no autonomous movement, menu clicking, fusion, combat, fishing, or server-command loop was added.

Outstanding live regression boundary:

- Automated tests and archive checks do not replace an authenticated Hypixel session. Replacing SOS before its previous three-minute deadline must still be verified live: the old deadline should remain silent and only the replacement deadline should alert. Natural Power Orb and Warning/Alert/SOS Flare expiry, Century Cake expiry/renewal interaction, and provider-backed settings/HUD discovery also remain live checks.

---

# QCloudy_Addition Alpha 2.8.28 single-target validation

Date: 2026-08-18<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.28+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.28+26.1.2-sources.jar`

Playable SHA-256: `c83c60bc9c07126481f893b512d0747ee0f70998e0b17d8eca45bae5ed6d7d95`<br>
Sources SHA-256: `90d1b43d0d35e7a7790eff6b32263913354a7858bd409964072f60d50c87b792`

Alpha 2.8.28 fixes Starborn Century Cake remaining inactive after the exact real refresh message. The catalog now uses Hypixel's canonical `Hunting Fortune` name instead of the incorrect `Hunter Fortune` label.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully: 192 current tests in 37 suites, 0 failures, 0 errors, and 0 skips.
- The parser accepts the exact line `Big Yum! You refresh +1<private stat glyph> Hunting Fortune for 48 hours!` after removing formatting and the private-use stat glyph.
- Exact first activation with `Yum! You gain +1<private stat glyph> Hunting Fortune for 48 hours!` remains supported.
- The old incorrect `Hunter Fortune` spelling is explicitly rejected so it cannot silently re-enter the catalog.
- Starborn Century Cake now displays `Hunting Fortune` and `+1 Hunting Fortune` in the effects screen and tooltip.
- Century Cake state remains keyed by `EPOCH_CAKE_STARBORN`; correcting the display/match name requires no persisted-data migration.
- The existing 20-cake catalog, absolute real-world expiry persistence, unified alert switch, effects screen, expiry title/sound, merged chat notification, and click-only `/visit northwestcloudy` renewal action are unchanged.
- Alpha 2.8.26's Power Orb and confirmed Flare lifecycle remain present and unchanged.
- English and Simplified Chinese each contain 534 identical language keys.
- Expanded metadata declares `2.8.28-alpha+26.1.2`, Minecraft 26.1.2 and a client-only environment.
- The playable JAR contains the corrected Starborn catalog entry. Binary and Sources artifacts in `build/libs/` are byte-identical to their `release/` copies, and both release artifacts pass JDK 25 `jar --validate` and `unzip -t`.
- No Alpha 2.8.28 artifact for Minecraft 26.2 was produced; current Alpha policy targets only Minecraft 26.1.2.

Outstanding Alpha regression boundary:

- Automated parser, catalog, state, archive, and metadata checks do not replace an authenticated Hypixel test. Install 2.8.28, refresh or eat Starborn Century Cake again, and confirm that `/cake` changes it from inactive to a running 48-hour timer.
- A Starborn activation or refresh missed by an older build cannot be recovered retrospectively from chat history. The player must trigger the message again while 2.8.28 is running.
- Natural Power Orb and Warning/Alert/SOS Flare expiry still require the live regression recorded under Alpha 2.8.26.

---

# QCloudy_Addition Alpha 2.8.27 single-target validation

Date: 2026-08-17<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.27+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.27+26.1.2-sources.jar`

Playable SHA-256: `7fab6015f1ccfdeea55cc5b3cc6cf3905448e5faa38f3b563edb4b59fb8a863a`<br>
Sources SHA-256: `84b181de1a42a409f3bb1008b2eab9c3beb4455d8b6d70a0b2673f248852a226`

Alpha 2.8.27 fixes first-time Century Cake activation tracking. The real first-use message now starts the 48-hour timer immediately, including Starborn Century Cake's private-use Hunter Fortune stat glyph, while the existing exact refresh path remains intact.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully: 191 current tests in 37 suites, 0 failures, 0 errors, and 0 skips.
- The parser accepts the exact first-activation form `Yum! You gain <known bonus> for 48 hours!` and the exact refresh form `Big Yum! You refresh <known bonus> for 48 hours!`.
- Formatting codes and the private-use glyph embedded in `+1 Hunter Fortune` are normalized before catalog matching, so Starborn Century Cake resolves to the existing Hunter Fortune entry.
- Invented combinations such as `Big Yum! You gain ...` and `Yum! You refresh ...`, unknown effects, unrelated lines, and non-48-hour durations fail closed.
- The existing 20-cake catalog, absolute real-world expiry persistence, unified alert switch, effects screen, expiry title/sound, merged chat notification, and click-only `/visit northwestcloudy` renewal action are unchanged.
- Alpha 2.8.26's Power Orb and confirmed Flare lifecycle remain present and unchanged.
- English and Simplified Chinese each contain 534 identical language keys.
- Expanded metadata declares `2.8.27-alpha+26.1.2`, Minecraft 26.1.2 and a client-only environment. Class files use Java major version 69.
- Binary and Sources artifacts in `build/libs/` are byte-identical to their `release/` copies. Both release artifacts pass JDK 25 `jar --validate` and `unzip -t`.
- No Alpha 2.8.27 artifact for Minecraft 26.2 was produced; current Alpha policy targets only Minecraft 26.1.2.

Outstanding Alpha regression boundary:

- Automated parser, state, archive, and metadata checks do not replace an authenticated Hypixel test. After installing 2.8.27, eat one currently inactive cake—especially Starborn Century Cake—and confirm that `/cake` immediately changes it from inactive to a running 48-hour timer. Then refresh an already-active cake and confirm that its expiry is replaced.
- A first-activation message missed by an older build cannot be recovered retrospectively from chat history. The player must eat or refresh that cake again while 2.8.27 is running.
- Natural Power Orb and Warning/Alert/SOS Flare expiry still require the live regression recorded under Alpha 2.8.26.

---

# QCloudy_Addition Alpha 2.8.26 single-target validation

Date: 2026-08-17<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.26+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.26+26.1.2-sources.jar`

Playable SHA-256: `265d271600603b433ac4560a2d576397979056c21590c6595290bcb32043e7e6`<br>
Sources SHA-256: `42b4ef983a94d3a83245bb71f5a5c6d030e23c49cbeefff1660244c26ead53b4`

Alpha 2.8.26 replaces the incomplete Flare chat assumption with a confirmed local lifecycle while preserving exact player-owned Power Orb despawn chat alerts. The feature is explicitly named **Power Orb & SOS Despawn Alert**.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully: 190 current tests in 37 suites, 0 failures, 0 errors, and 0 skips.
- The parser accepts only the four exact received Power Orb lines and explicitly rejects the former `Your Warning/Alert/SOS Flare despawned.` assumptions.
- Warning, Alert, and SOS Flare use their exact SkyBlock item IDs. An item-use attempt opens only a two-second candidate window; the exact successful Firework Rocket launch sound at the reviewed pitch and volume must confirm placement before the three-minute monotonic lifecycle begins.
- Failed or cooldown-blocked Flare uses cannot start a timer. A confirmed new Flare silently replaces the previous lifecycle. World/server changes and disconnects clear active and pending state without an alert.
- Entity unload, render distance, player distance, buff range, and an 80-block threshold are absent from the decision path. A confirmed lifecycle produces one alert at expiry and is then cleared.
- Power Orb, Flare, center-screen text, local sound, and 0–100% volume are separate secondary settings. The feature and sound default on, and sound volume defaults to 64%.
- English and Simplified Chinese each contain 534 identical language keys.
- Expanded metadata declares `2.8.26-alpha+26.1.2`, Minecraft 26.1.2 and a client-only environment. Class files use Java major version 69.
- The playable JAR contains the three deployable-expiry classes, the Sound Engine hook, exactly 320 catalog Shards, 320 Shard item definitions, 320 Shard models, and 320 Shard textures.
- Binary and Sources artifacts in `build/libs/` are byte-identical to their `release/` copies. Both release artifacts pass JDK 25 `jar --validate` and `unzip -t`.
- No Alpha 2.8.26 artifact for Minecraft 26.2 was produced; current Alpha policy targets only Minecraft 26.1.2.

Outstanding Alpha regression boundary:

- Automated state, parser, configuration, archive, and static data-flow checks do not replace an authenticated Hypixel test. Before wider publication, let one Power Orb and each of Warning, Alert, and SOS Flare expire naturally. Confirm that successful placement starts one lifecycle, failed/cooldown-blocked use starts none, replacement is silent, and expiry creates exactly one configured title/sound.
- The exact successful-placement sound signature is based on the reviewed SkyHanni implementation and current client behavior. If Hypixel changes that signal, QCA fails closed instead of starting an unconfirmed timer.

---

# QCloudy_Addition Alpha 2.8.25 single-target validation

Date: 2026-08-17<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.25+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.25+26.1.2-sources.jar`

Playable SHA-256: `74dd1e2ccedebb93ee4ac02d75057ddc77548fc47ba4b3f2d94e2f8b1d4f4f69`<br>
Sources SHA-256: `b9fafaee07402d20bb578b0259807c874bd2417c62512cec593a6c6b58c9226c`

Alpha 2.8.25 is intentionally built only for Minecraft 26.1.2. It adds one unified Century Cake expiry-alert switch for all twenty effects, persists absolute 48-hour real-world expiry times across offline periods, and preserves the Power Orb/Flare expiry work from Alpha 2.8.24.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully: 186 current tests in 36 suites, 0 failures, 0 errors, and 0 skips.
- The committed Century Cake catalog contains exactly 20 unique internal IDs and 20 unique effects. Every entry has the expected `UNCOMMON` rarity, bonus text, and a cake-head texture property.
- The parser accepts exact formatted or unformatted `Big Yum! You refresh/gain <known bonus> for 48 hours!` lines and rejects unknown effects and non-48-hour durations.
- One default-on `expiryAlerts` field controls every cake expiry. There is no per-cake or per-effect alert switch. Its separate local sound is enabled by default at the project-standard 64% volume.
- Timers store an absolute expiry timestamp, so offline real-world time continues to count. A refresh replaces the saved expiry for that account/profile and effect.
- Expiries discovered in one tick are collected once and merged. The single message is exactly `[QC] Century Cake <Effect> Expired! Click Here For Cake Eating`; a batch uses `[QC] <count> Century Cake Effect Expired! Click Here For Cake Eating`.
- Tests verify that `Click Here For Cake Eating` is underlined and carries exactly one Minecraft `RUN_COMMAND` click action for `/visit northwestcloudy`. The timer never executes that command automatically.
- `/cake` and `/centurycakeeffect` are collision-guarded local client commands that only open the effects-style timer screen. They send no chat or server command.
- English and Simplified Chinese each contain 531 identical language keys.
- Expanded metadata declares `2.8.25-alpha+26.1.2` and a client-only environment. Class files use Java major version 69.
- Binary and Sources artifacts in `build/libs/` are byte-identical to their `release/` copies. All four copies pass JDK 25 `jar --validate` and `unzip -t`.
- The playable JAR contains `CenturyCakeManager`, the committed Century Cake data resource, and the expected Fabric metadata.
- No Alpha 2.8.25 artifact for Minecraft 26.2 was produced; current Alpha policy targets only Minecraft 26.1.2.

Outstanding Alpha regression boundary:

- Automated tests and archive validation do not replace an authenticated Hypixel test. Before wider publication, refresh at least one real Century Cake effect, verify its saved remaining time after reconnect/restart, and use a controlled expired test profile to confirm the title, local sound, tooltip, single/batch chat wording, underline, and clicked `/visit northwestcloudy` behavior.
- Hypixel-visible cake refresh wording may change. The parser deliberately fails closed instead of guessing an unknown message.
- The Power Orb/Flare expiry feature also still needs a natural in-game expiry regression as recorded under Alpha 2.8.24.

---

# QCloudy_Addition Alpha 2.8.24 single-target validation

Date: 2026-08-16<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.24+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.24+26.1.2-sources.jar`

Playable SHA-256: `12d511b898c43d066b9dd498162fd0e33a7c167440cfb8499af175321d1919c8`<br>
Sources SHA-256: `7fb0fa2ed9bd0f78a7a153663be8e409e2e61b0e209e8f0affee45fada5d732c`

Alpha 2.8.24 is an archived historical build for Minecraft 26.1.2. Its Power Orb chat path was valid, but its original Flare chat assumption was incomplete and has been removed and replaced in Alpha 2.8.26.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully: 179 current tests in 32 suites, 0 failures, 0 errors, and 0 skips.
- The parser reliably accepted the four exact Power Orb lines. The former test-only Warning/Alert/SOS Flare chat assertions did not represent a confirmed live server signal and are not part of the current implementation.
- Configuration migration version 22 enables the feature and its sound for existing installs, gives the sound the project-standard 64% default, and keeps sound/volume on the feature's own **Combat → Deployables** secondary settings page.
- Static data-flow review confirms that the new handler only reads received game chat, displays a local title, and plays a local client sound. It sends no chat, command, packet, interaction, or network request.
- The playable JAR contains exactly 320 catalog Shards, 320 Shard item-model definitions, and 320 Shard textures. English and Simplified Chinese each contain 518 identical language keys.
- Expanded metadata declares `2.8.24-alpha+26.1.2`, Minecraft 26.1.2, Fabric API 0.155.2+26.1.2, Fabric Loader 0.19.3+, Java 25+, and a client-only environment. Class files use major version 69.
- Binary and Sources artifacts in `build/26.1.2/libs/` are byte-identical to their `release/` copies. Both pass JDK 25 `jar --validate` and `unzip -t`.
- No Alpha 2.8.24 artifact for Minecraft 26.2 was produced. `tools/build_all_versions.sh` skips 26.2 whenever the release channel is Alpha.

Outstanding Alpha regression boundary:

- Do not use this historical artifact to validate Flare expiry behavior. Alpha 2.8.26 replaces the invalid Flare chat branch with a confirmed local placement lifecycle and requires a fresh natural-expiry regression.
- The current fixed Power Orb allow-list deliberately fails closed. If Hypixel adds or renames a Power Orb, it will not trigger until the client-visible name is reviewed and added.

---

# QCloudy_Addition Alpha 2.8.23 single-target validation

Date: 2026-08-16<br>
Minecraft: 26.1.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.23+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.23+26.1.2-sources.jar`

Playable SHA-256: `36fa8ddee7900758ea29f4a4932fd029d3207d0cd38e82dd150ec4735b37ac5b`<br>
Sources SHA-256: `0d6afd54988ea346f1cc5870b0b374063a02b7bd9baad9d9f50d9a6ed4dd5a0b`

Alpha 2.8.23 is intentionally built only for Minecraft 26.1.2. It fixes the false mining HUD on The Park's `Jungle Island`, removes unavailable settings categories from the sidebar, and renames the redundant Fishing subgroup to `Bite Alerts` / `咬钩提示`.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully: 176 current tests in 31 suites, 0 failures, 0 errors, and 0 skips.
- Location parsing treats exact `Jungle` as Crystal Hollows while rejecting `Jungle Island`, so Park evidence no longer enables the mining tracker.
- Settings category availability is derived from the actual feature set; empty categories such as Dungeons are hidden instead of opening an empty page.
- The Fishing top-level category remains, while its nested group uses the distinct `Bite Alerts` / `咬钩提示` label.
- The playable JAR contains exactly 320 catalog Shards, 320 Shard item-model definitions, and 320 Shard textures. English and Simplified Chinese each contain 515 identical language keys.
- Expanded metadata declares Minecraft 26.1.2, Fabric API 0.155.2+26.1.2, Fabric Loader 0.19.3+, Java 25+, and a client-only environment.
- Binary and Sources artifacts in `build/26.1.2/libs/` are byte-identical to their `release/` copies. Both pass JDK 25 `jar --validate` and `unzip -t`.
- No Alpha 2.8.23 artifact for Minecraft 26.2 was produced. `tools/build_all_versions.sh` skips 26.2 whenever the release channel is Alpha.

Outstanding Alpha regression boundary:

- Automated tests and archive checks do not replace authenticated in-game visual testing. Verify The Park/Jungle Island, an actually empty provider category, and the Fishing page at the GUI scales used by the target modpack before wider publication.
- Capability-detected provider integration remains best-effort compatibility. Future provider changes may stay unclassified or appear in the compatibility gaps report until QCA can identify them safely.

---

# QCloudy_Addition Alpha 2.8.22 dual-version validation

Date: 2026-08-15<br>
Minecraft: 26.1.2 and 26.2<br>
Java: 25

Validated artifacts:

- `release/QCloudy_Addition-Alpha-2.8.22+26.1.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.22+26.1.2-sources.jar`
- `release/QCloudy_Addition-Alpha-2.8.22+26.2.jar`
- `release/QCloudy_Addition-Alpha-2.8.22+26.2-sources.jar`

26.1.2 playable SHA-256: `dd578074410305767e04be06b4550b981440c90095a3435c5169c44130bedf83`<br>
26.1.2 Sources SHA-256: `58504336df7878ee9b1b9f0c5949db3a96e2ab37e4a6cea1c9d11ede195bd96d`<br>
26.2 playable SHA-256: `bf4402961f8ca489e5b9f026d954da5ca3128de90a94bd3f509986886324a76c`<br>
26.2 Sources SHA-256: `d0d738c4d3fbdb38b6dcebcb8ad90c465ffb73e5395f55fc18fb5488342ef45a`

Alpha 2.8.22 preserves the five optional capability-detected providers and adds an explicit second confirmation before every provider scan. First enable without a valid session snapshot and every Refresh identify their Settings or HUD scope before a job can be created. Cancelling initial confirmation leaves the master off; cancelling Refresh preserves the previous validated snapshot; restoring an enabled master after restart does not silently scan. Provider discovery remains staged, deterministic, local, and read-only.

Verified in this workspace:

- Java 25 `clean test build prepareRelease` completed successfully for both targets: 175 current tests in 31 suites per target, 0 failures, 0 errors, 0 skips.
- Both playable JARs contain exactly 320 catalog Shards, 320 Shard item-model definitions, and 320 Shard textures; English and Simplified Chinese each contain 515 identical language keys.
- Dwarven projection tests cover continuous one-axis movement, identical X/Z on The Mist and an overhead bridge, representative overview areas, and safe edge clamping. The official `C&C Minecarts Co.` sub-location is also classified as Dwarven Mines.
- Deterministic geometry tests cover wide and narrow Shard detail columns, separated rate controls, compact Plan controls, narrow Settings stacking and safe short-screen fallback, Recipe field widths, Fusion Lines canvas growth, secondary-setting sliders, RGB bars, and preset swatches.
- Main and test compilation completed from a clean output directory.
- Expanded metadata declares the exact target in each artifact: 26.1.2 uses Fabric API 0.155.2+26.1.2; 26.2 uses Fabric API 0.154.2+26.2. Both remain client-only and require Fabric Loader 0.19.3+ and Java 25+.
- Binary and Sources artifacts in `build/<target>/libs/` are byte-identical to the corresponding `release/` artifacts.
- All four JARs pass JDK 25 `jar --validate` and `unzip -t`; English and Chinese language files remain shared between targets.
- Static interface inspection of the supplied latest MC 26.1.2 provider JARs confirmed the recognised entry contracts used by this build: SkyHanni 7.45.0 exposes `SkyHanniMod.feature` and `SkyHanniConfig.saveNow()`; Skyblocker 6.9.1 exposes `SkyblockerConfigManager.get()` and `update(Consumer)`; BabyZombieAddons 3.5.1 exposes `ModConfigManager.get()` and `save()`; Firmament 44.3.0 exposes the ManagedConfig registry/options path. This verifies entry contracts, not every individual setting or visual HUD behavior.
- Static inspection of official Feesh source commit `9a5f9e074492a0f6c0eb4f6251ac361b7afb3992` confirms the public `Settings` singleton/save method, seven category singletons, `FeeshGui.getAllRegisteredGuis()`, overlay visibility/content accessors, native alignment recalculation, and `PersistentDataManager.updateOverlayCoordsData(...)`. QCA copies no Feesh code or resource and has no Feesh compile/runtime dependency.
- Focused tests verify deterministic Feesh secondary-setting grouping, exclusion of unrelated setting names, removal of implementation-only `Overlay` suffixes, and exact LEFT/CENTER/RIGHT anchor round trips. The adapter uses public accessors instead of generated delegate fields, saves after a successful setting write, and reports unsupported non-toggle or complex values rather than inventing enable cards.
- Capability tests cover prefixed future-version toggle names, semantic association of only same-function settings, prefixed X/Y/scale recognition, and deterministic merging of Settings/HUD gaps for one provider function while filtering fully supported and QCA-owned rows. Source/resource checks confirm that `/qca` and `/qc` are the only QCA settings-command aliases.
- Configuration and feature tests verify that both provider-integration masters default off, remain independently toggleable, and are the only feature cards that can open the initial scan confirmation. Confirmation-copy tests distinguish Settings from HUD scope and allow only Enter/Numpad Enter as keyboard confirmation. Their separate secondary pages expose only their own total, current scan activity and manual Refresh action.
- Static UI/data-flow inspection confirms that the Compatibility Gaps card is separate from the feature enum and normal toggle path, both left and right click open the same report, report rows are provider-grouped, and the report path invokes neither value setters nor provider save/update methods.
- Static and test review confirms the cached report layout is invalidated when its content width changes. The report reads the latest completed immutable snapshot and does not silently rescan or write provider state when opened.
- Classifier tests confirm that verified native/path classification has priority, an unknown fishing-like option can be classified locally, and ambiguous low-confidence text remains unclassified. Static data-flow review confirms that the only job-creation calls are inside callbacks reached from the confirmation screen for initial enable or Refresh. `IntegrationScanService.tick()` only advances an existing job and never bootstraps one, so startup does not scan even when a master was restored as enabled. Opening ordinary settings pages does not scan.
- Shard reverse-index tests still verify exact/output/input consistency after removal of the unused duplicate all-recipes list. Lasso detection retains the same local leash, exact `REEL` label, two-block association, and false-to-true sound gate while using one loaded-entity traversal.
- Both clean target builds completed without a Gradle deprecation warning from the project script. Both resource-processing tasks explicitly exclude `.DS_Store`.
- The optional integration has no compile-time dependency on any provider and adds no HTTP client, packet, chat command, container click, gameplay input, or server-data request. QCA does not invoke Feesh API, chat, command, sharing, or gameplay actions. Normal opt-in editor writes use only the selected installed provider's live object and own save/update path; the report is read-only and QCA does not edit provider configuration files directly.
- Static matrix/scissor review confirms balanced push/pop and enable/disable pairs in the edited configuration and inventory screens.

Outstanding Alpha regression boundary:

- Geometry tests and archive checks do not replace visual testing in a live Minecraft renderer. Before wider publication, open the main and secondary settings pages and HUD editor with each installed provider at every GUI Scale used by the target modpack; verify both languages, resize/re-init, long names, mouse hitboxes, native persistence, and scrolling.
- Feesh was inspected from its official source contract but was not loaded into an authenticated Minecraft/Hypixel session during this build. Before wider publication, test representative Boolean/enum/numeric Feesh settings and several LEFT/CENTER/RIGHT overlays, then reopen Feesh's native editor and restart the client to confirm identical values and persistence.
- Capability discovery is best-effort structural compatibility, not proof that every future provider release is compatible. Readable but low-confidence structures remain out of functional categories and appear as classification gaps; completely unreadable structures can produce only a generic provider-level integration gap until QCA learns a safe named structure.
- The supplied provider JARs are MC 26.1.x builds. The MC 26.2 QCA artifact is compiled and archive-validated, but third-party editing on 26.2 still requires separate provider builds for 26.2 and an authenticated in-game test with those builds. No 26.1 provider JAR should be installed into a 26.2 instance merely to exercise this adapter.

---

# QCloudy_Addition Beta 2.6.12 Fishing cue and settings validation

Validation date: 2026-08-11

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.12+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.12+26.1.2-sources.jar`

## Result

Beta 2.6.12 prevents the Ciallo bite cue from replaying during the player's reel action. The physical rod-use path now distinguishes a confirmed new cast from reeling an active directly owned or associated fallback hook; only the new-cast path re-arms `FishingBiteSession`. The exact nearby `!!!` requirement and once-per-hook gate remain unchanged. Fishing is now an independent top-level settings category between Foraging and Hunting, and the eight-category sidebar adapts its row spacing on short layouts.

## Automated and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 27 suites and 149 tests, with 0 failures, 0 errors, and 0 skips.
- Focused state tests confirm that an already-played hook remains blocked after a reel use, a confirmed new cast re-arms playback, a directly owned active hook is classified as reeling, and an active ownerless fallback hook is not mistaken for another cast.
- Settings tests confirm the exact eight-category order and verify that the compressed minimum-height sidebar keeps every category above the footer controls.
- English and Simplified Chinese resources each contain 450 keys with identical key sets and valid JSON.
- Expanded Fabric metadata declares `Beta-2.6.12+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+; class files use major version 69.
- The binary still contains exactly 320 Shard textures, 320 Shard model definitions, and 320 Shard item definitions.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- Static review confirms that the changed callback still returns the original use unchanged and contains no automatic cast/reel, input cancellation, click, movement, chat send, command, HTTP, or additional packet path.

## Validation boundary

This audit verifies compilation, the covered cast-versus-reel state transitions, settings ownership/order, short-layout geometry, language parity, client-only metadata, archive integrity, filenames, checksums, and build/release identity. It does not claim an authenticated Hypixel timing regression. Before wider publication, test one real water bite and one real lava bite: each should play once at `!!!`, remain silent on reeling, and re-arm on the next cast.

## SHA-256

- Binary JAR: `843787db14501266f0be693be62be6b894998a6b1b2ea6edb3f9daca78fef06b`
- Sources JAR: `8e73bcfb22040584738328df309c63c7fb127061411c236fc119ddbeb442e2d4`

---

# QCloudy_Addition Beta 2.6.11 Shard planner validation

Validation date: 2026-08-11

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.11+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.11+26.1.2-sources.jar`

## Result

Beta 2.6.11 preserves the original 320-Shard recipe guide and adds a fully local multi-step planner. It provides fastest and cheapest route modes, Fusion Trees, Materials Only totals, alternative direct recipes, per-Shard acquisition-rate editing, a draggable Fusion Lines view, Kraken/Kuudra inputs, and a profile-scoped Shard warehouse assembled only from Hunting Box pages the player actually opens.

Normal-mode Bazaar calculations are optional. This build contains no Bazaar HTTP client and currently reads prices only through Skyblocker's public `ItemUtils.getItemPrice` API when a compatible Skyblocker version is already loaded. SkyHanni and Firmament are not dependencies and are not accessed through private fields; if no compatible public provider is present, price-based routes are visibly unavailable while Ironman and rate-based planning remain functional.

## Automated, data, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 27 suites and 146 tests, with 0 failures, 0 errors, and 0 skips.
- The packaged catalog contains 320 unique Shard IDs and 320 unique Bazaar IDs. Its 320 acquisition-rate entries match the catalog ID set exactly; all values are finite and non-negative.
- The binary contains 320 per-ID item models and 320 Shard texture resources. No stale suffixed duplicate resource survives the clean build.
- English and Simplified Chinese resources each contain 449 keys with identical key sets and valid JSON.
- Expanded Fabric metadata declares `Beta-2.6.11+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+; class files use major version 69.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- Static data-flow review confirms that the planner performs no HTTP request, automatic `/hb`, inventory click, Fusion, chat send, command, movement, packet, or hidden-server-data request. The warehouse parser accepts only exact visible `Owned: N Shard(s)` lore inside a screen titled `Hunting Box`.

## Validation boundary

This audit verifies compilation, planner calculations covered by tests, catalog/rate/resource completeness, language parity, client-only data flow, archive integrity, metadata, filenames, checksums, and build/release identity. It does not claim an authenticated Hypixel Hunting Box regression, visual approval at every GUI scale, compatibility with every future Skyblocker price API, or a full installed-modpack performance run. Before wider publication, open every `/hb` page on a real profile, compare several recorded counts, compare representative multi-step routes with the live Fusion preview, and test Normal mode once with and once without a compatible Skyblocker build.

## SHA-256

- Binary JAR: `12044c22054f9af08038e6569d95e043e013fc47f39621ec4b98b4a531f3a0a2`
- Sources JAR: `21b33ca81ae0d3359591a07c5c82b5805736c1ad2bd5d1e56cb2259aaca32fb2`

---

# QCloudy_Addition Beta 2.6.10 Tree Gift creature-alert validation

Validation date: 2026-08-11

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.10+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.10+26.1.2-sources.jar`

## Result

Beta 2.6.10 fixes Tree Gift creature lines that were correctly recognized but discarded by the old ownership gate. The player-only `+N rewards gained!` summary now proves ownership without requiring one legacy contribution sentence. Exact creature rows are supported before or after that summary, in a single multi-line component, and for five seconds after a proven block's closing border. A nearby player's public creature line remains inert without the local player's summary.

## Automated and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 25 suites and 137 tests, with 0 failures, 0 errors, and 0 skips.
- Eight focused session tests cover the normal personal block, nearby public rejection, buffered rewards, post-border creature delivery, post-border expiry, missing legacy contribution text, a complete multi-line block, and a compacted borderless multi-line value.
- Expanded Fabric metadata declares `Beta-2.6.10+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- Static data-flow review confirms the changed session only consumes received chat components and hover text, deduplicates each loot within the bounded session, and contains no packet, chat send, command, click, movement, HTTP, or server-query path.

## Validation boundary

This audit verifies compilation, state-machine behavior, false-positive rejection in the covered message orders, metadata, archive integrity, filenames, checksums, and build/release identity. It does not claim an authenticated Hypixel Tree Gift regression. The remaining acceptance check is to earn a real Tree Gift creature and confirm one center-screen alert and one configured local sound, then stand beside another player's Tree Gift and confirm their public creature line stays silent.

## SHA-256

- Binary JAR: `25382321625a5be940e97ab0e42cd36d6a41ed6366f69f354170f979bb67ad99`
- Sources JAR: `3d6b8c8cf171e21e75be01e79965cd1124117ea0b90d73253d2693e12bc4a2cd`

---

# QCloudy_Addition Beta 2.6.9 lava-fishing sound validation

Validation date: 2026-08-11

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.9+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.9+26.1.2-sources.jar`

## Result

Beta 2.6.9 fixes the missing bite cue on Hypixel lava-fishing casts whose Fishing Hook does not populate the local player's direct owner link. Directly owned water/lava hooks still take priority. A physical local fishing-rod use now opens a bounded 40-tick association window for one newly loaded local-owned or ownerless hook, while excluding every hook already present and every hook explicitly owned by another player. The existing exact nearby `!!!` marker and once-per-hook sound gate remain unchanged.

## Automated, resource, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 25 suites and 132 tests, with 0 failures, 0 errors, and 0 skips.
- Focused resolver tests cover direct-water-hook priority, a newly loaded ownerless lava hook, preference for a locally owned candidate, rejection of pre-cast and other-player hooks, reel/reset behavior, the 40-tick expiry, and the no-idle-scan state.
- English and Simplified Chinese resources each contain 378 keys with identical key sets and valid JSON.
- Expanded Fabric metadata declares `Beta-2.6.9+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- The binary JAR contains `FishingBiteAlert`, `FishingBiteSession`, `FishingHookResolver`, `assets/qcloudy_addition/sounds.json`, and `assets/qcloudy_addition/sounds/fishing/ciallo.ogg`.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- Static data-flow review confirms that the item-use callback returns `PASS`, the broader hook query is inactive while idle, and the feature contains no automatic cast/reel, click, movement, command, chat, packet, HTTP, or audio-download path.

## Validation boundary

This audit verifies compilation, resolver behavior, resource presence, bilingual configuration, archive integrity, metadata, filenames, checksums, and build/release identity. It does not claim an authenticated Hypixel lava-fishing regression. Before wider publication, the owner should test one real water bite and one real lava bite, confirm the Ciallo cue occurs once in each case, and confirm redistribution rights for the supplied recording.

## SHA-256

- Binary JAR: `b3ebf47ef848f629782784b22ef14e6d7e03fb9bbe86bb0222a8ab725518e3e9`
- Sources JAR: `3d79108989509ffa1c02f4e663d33c067d1082f74b52741c2c52b4fb24e42e3f`

---

# QCloudy_Addition Beta 2.6.8 Fishing Bite Sound validation

Validation date: 2026-08-11

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.8+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.8+26.1.2-sources.jar`

## Result

Beta 2.6.8 adds an opt-in Fishing Bite Sound under General > Fishing. It watches only the local player's own loaded Fishing Hook for Hypixel's exact nearby visible `!!!` ArmorStand and plays the bundled Ciallo OGG at most once per hook. The feature defaults off and has an independent continuous 0–100% volume slider at the project-wide 64% default.

## Automated, resource, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 24 suites and 127 tests, with 0 failures, 0 errors, and 0 skips; class files use major version 69.
- Focused tests verify once-per-hook playback gating, re-arming after the hook is gone or its entity ID changes, the `sounds.json` registration, and the bundled resource's OggS signature.
- English and Simplified Chinese resources each contain 378 keys with identical key sets and valid JSON.
- Expanded Fabric metadata declares `Beta-2.6.8+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- The binary JAR contains `assets/qcloudy_addition/sounds.json`, `assets/qcloudy_addition/sounds/fishing/ciallo.ogg`, and both fishing detector/session classes. The packaged audio is Ogg Vorbis stereo at 44.1 kHz and is loaded from QCA's own client resource pack; no separate pack or runtime download is required.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- Static data-flow review confirms the detector scans only the four-block neighborhood of `Player.fishing`, plays a local sound, and contains no cast, reel, click, movement, command, chat, packet, HTTP, or texture/audio download path.

## Validation boundary

This audit verifies compilation, automated behavior, resource presence and format, bilingual configuration, archive integrity, metadata, filenames, checksums, and build/release identity. It does not claim an authenticated Hypixel timing/audio regression. Before wider publication, the owner should test one real bite at the intended GUI/audio settings and confirm redistribution rights for the supplied `Ciallo.mp3` recording.

## SHA-256

- Binary JAR: `e8806bfd92c6b4629e968dc636d3fc5e4af546d3b6361cb3a1237be83fdeb4e7`
- Sources JAR: `aa9491473810f148f7cb15522e2119317416b922ec59477213bdfd8f634abb01`

---

# QCloudy_Addition Beta 2.6.7 Dwarven map validation

Validation date: 2026-08-10

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.7+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.7+26.1.2-sources.jar`

## Result

Beta 2.6.7 replaces the Dwarven Mines texture with the supplied one-layer 12-region map and recalibrates the marker projection to its image geometry. Dwarven projection now reads X/Z, yaw, and the already-visible sub-location only; Y is absent from both the projection API and fallback calculation.

## Automated, coordinate, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 123 tests, 0 failures, 0 errors, and 0 skips; class files use major version 69.
- The supplied `2000×2000` PNG (`cb714dc325ae4971088ade84846d9ad97af0e3966553d7d1f63931c3be1ef15a`) was resampled to the HUD's native `200×200` RGBA texture. The packaged texture hash is `639492c458d4acd232cf57fd250cf1d2548f4c07f95ca48bcc83a96417fb85c0` in source, binary JAR, and Sources JAR.
- Projection tests cover all 12 named regions on the replacement image, explicit sub-location selection, X/Z-only generic-location fallback between Royal Mines and Royal Palace, clamping at region bounds, and a coordinate grid that confirms every calibrated marker centre remains on opaque map content. Each region uses an inset bilinear X/Z calibration rather than a Y layer or a single global rectangle.
- Resource tests verify the 200×200 texture dimensions, transparent outside corner, and the exact fill colours for Village, Upper Mines, Rampart Quarry, Forge, Lava Springs, Cliffside, Far Reserve, Goblin Burrows, The Mist, Ice Wall, Royal Mines, and Royal Palace.
- Expanded Fabric metadata declares `Beta-2.6.7+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- The Dwarven map path remains `assets/qcloudy_addition/textures/gui/dwarven_mines.png`; the map generator deliberately leaves this maintained supplied asset untouched.

## Validation boundary

This audit verifies source/configuration consistency, all 12 projection calibrations, automated behavior, archive integrity, metadata, filenames, checksums, and build/release identity. It does not claim an authenticated Hypixel visual regression. The replacement should still be checked in-game at the user's GUI scale and in each named region; any real-server offset report should include the displayed sub-location and player X/Z.

## SHA-256

- Binary JAR: `97d7a9df937075eb071a77bb80c700cf865a91eac909a8b7982aac4e57c895ef`
- Sources JAR: `55bc0b309c7faafab5f19bcbb434e22f0f69da70607b404083f826b9deea8905`

---

# QCloudy_Addition Beta 2.6.6 promotion validation

Validation date: 2026-08-10

Validated artifacts:

- `release/QCloudy_Addition-Beta-2.6.6+26.1.2.jar`
- `release/QCloudy_Addition-Beta-2.6.6+26.1.2-sources.jar`

## Result

Beta 2.6.6 promotes the reviewed Alpha 2.5.6 implementation without changing Java feature behavior. The pre-promotion Alpha 2.5.6 baseline and the renamed Beta 2.6.6 build both completed the full Java 25 test/build pipeline. The Beta change is limited to the release channel, version, artifact naming, and publication documentation.

## Automated, data, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully for the original Alpha 2.5.6 baseline and again after the Beta promotion. The final XML reports 120 tests, 0 failures, 0 errors, and 0 skips; class files use major version 69.
- The final playable artifact is exactly `QCloudy_Addition-Beta-2.6.6+26.1.2.jar`; the source artifact is exactly `QCloudy_Addition-Beta-2.6.6+26.1.2-sources.jar`.
- Expanded Fabric metadata declares `Beta-2.6.6+26.1.2`, client-only environment, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- The binary includes `LICENSE_QCloudy_Addition`, `THIRD_PARTY_NOTICES.md`, and `SHARD_DATA_NOTICE.txt`.
- The binary contains exactly 320 Shard PNGs, 320 item definitions, and 320 item-model definitions. The catalog/resource invariants remain covered by the passing test suite.
- English and Simplified Chinese resources each contain 373 keys with identical key sets and valid JSON.
- No Java source or runtime resource behavior changed between Alpha 2.5.6 and this Beta; required and optional dependencies remain unchanged.

## Validation boundary

This audit verifies source/configuration consistency, automated behavior, generated data invariants, archive integrity, metadata, filenames, checksums, and build/release identity. It does not claim a fresh authenticated Hypixel regression or pixel-level visual acceptance with every GUI scale, resource pack, operating system, and modpack. Beta status is an owner-approved testing channel, not a claim of official Hypixel approval or stable-release completeness.

## SHA-256

- Binary JAR: `0871774cfa47641d220d18d53f9235ee1b02ff2abfc9ac586dd2a55a0adbc2fd`
- Sources JAR: `2baa8c557826d2bdf69816576ba7891261d7cde48bdeb12fcf6ebcc480f75137`

---

# QCloudy_Addition Alpha 2.5.6 Shard details and semantic-colour validation

Validation date: 2026-08-10

Validated artifacts:

- `release/QCloudy_Addition-alpha-2.5.6-26.1.2.jar`
- `release/QCloudy_Addition-alpha-2.5.6-26.1.2-sources.jar`

## Result

Alpha 2.5.6 adds a dedicated Details view to all 320 Shards. It shows the Wiki-listed effect, semantic classification, and documented acquisition methods without replacing missing facts with guesses. Epic uses Minecraft's `§5` dark purple; stats, categories, mob types, acquisition methods, and rarities use their corresponding semantic colours. Clickable Shard names darken and underline only while the visible text is hovered. Recipes remain indexed independently from natural acquisition: Queen Bee, for example, keeps its Honeyhive/Honeycomb Collection acquisition details and also exposes every verified ordered Fusion recipe that can produce it.

## Automated, data, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 120 tests, 0 failures, 0 errors, and 0 skips; class files use major version 69.
- The catalog contains 320 unique Shard IDs, names, Bazaar IDs, internal IDs, detail records, and Shard-specific icon resource sets. Rainbug/L49 is absent.
- Every Shard has a non-empty effect and acquisition display. The current Wiki tables provide a documented acquisition for 319 catalog Shards; Wild Hog is the only current table gap and is explicitly labelled as not documented instead of receiving a fabricated source.
- Gemzie is regression-tested as Epic, with `+0.25–2.5 Gemstone Spread`, a yellow Gemstone Spread label, and the Critter Capsule/Cavern Biome capture source. Defense and Animal/Aquatic semantic colours are covered by catalog tests.
- Pandarai is regression-tested as Fusion-only. Queen Bee is regression-tested as having both natural acquisition data and non-empty reverse Fusion recipes. The same reverse index powers the Recipes view for every possible output Shard.
- Search is regression-tested across canonical name, ID, family/category metadata, effect text, acquisition text, and mob type. Generated detail text contains no residual Wiki templates, links, HTML tags, or bold markers.
- English and Simplified Chinese resources each contain 373 keys with identical key sets. The bundled `SHARD_DATA_NOTICE.txt` and third-party notices document the Wiki-data and icon-source licences.
- Both binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`; their `release` copies are byte-identical to `build/libs`.
- Metadata is client-only and declares `alpha-2.5.6-26.1.2`, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- Static inspection finds no Shard-guide runtime HTTP/API client, packet send, chat/command send, inventory click, Fusion action, or automation. Wiki/API data generation happens offline before packaging.

## Validation boundary

This pass validates source, generated data, unit tests, build outputs, archive integrity, and static client-only boundaries. It does not claim an authenticated Hypixel regression or pixel-level acceptance at every GUI scale/resource pack. Those live checks remain required before promoting this alpha to beta or release. The 2.5.5 report below remains historical evidence only.

## SHA-256

- Binary JAR: `d4ed9ba609a64787b4de247f6561c1e5d1961f8359bdf9f25df3ba053a9b82ce`
- Sources JAR: `13251eaafe50c00ab4f10554dd8ca1b78dca6d65ca011191d5d5f7ffbf41fca0`

---

# QCloudy_Addition Alpha 2.5.5 Shard icon and interaction validation

Validation date: 2026-08-10

Validated artifacts:

- `release/QCloudy_Addition-alpha-2.5.5-26.1.2.jar`
- `release/QCloudy_Addition-alpha-2.5.5-26.1.2-sources.jar`

## Scope

Alpha 2.5.5 replaces the amethyst fallback with a bundled, Shard-specific icon for every one of the 320 catalog IDs, while keeping an already-received native ItemStack as the session-cached priority. It also releases search focus on outside click, `Esc`, or `Tab`, restores focus on a direct search-field click, and centers each input pair/output set as a compact group whose hitboxes follow the rendered bounds. Six pairs intentionally share the same PNG because the reviewed upstream Shard icon set gives those Shards the same in-game appearance.

## Automated, data, and artifact checks

- Java 25 `clean test build prepareRelease` completed successfully. Fresh XML reports 116 tests, 0 failures, 0 errors, and 0 skips across 22 suites; class files use major version 69.
- The 320 catalog IDs, 320 bundled Shard PNGs, 320 item models, and 320 item definitions have exactly equal ID sets. Every PNG decoded successfully, every dimension is between 16 and 64 pixels with alpha, and Rainbug/L49 is absent.
- The generic amethyst fallback was removed. Static inspection confirms that an already-received native Shard ItemStack is cached by Shard ID for the session and takes priority over the bundled local model; the fallback itself is a Shard-specific `PLAYER_HEAD` with an overrideable `qcloudy_addition:shards/<id>` model.
- Regression tests cover search-focus exit keys, compact input/output geometry at wide and constrained widths, catalog/icon completeness, recipe invariants, and responsive-layout bounds. The outside-click/refocus branches and rendered-hitbox wiring were also inspected directly.
- Both renumbered binary and Sources JARs pass JDK 25 `jar --validate` and `unzip -t`. A full extracted-payload comparison against the corresponding pre-renumbering archives confirms that only `fabric.mod.json` version metadata changed.
- Metadata is client-only and declares `alpha-2.5.5-26.1.2`, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- English and Simplified Chinese resources both contain 362 keys with identical key sets. `git diff --check`, JSON parsing, and a static scan of the Shard package for network clients, packets, commands, chat, inventory clicks, fusion automation, and the removed amethyst fallback found no match.
- A fresh combined development-client smoke launch initialized QCloudy_Addition alongside BabyzombieAddons, Firmament, Skyblocker, SkyHanni, and Mod Menu, completed the combined resource reload, created the item atlas, and started the sound engine. The log contains no missing or failed `qcloudy_addition:shards/*` model/texture load and no QCloudy exception. The observed errors came from the unauthenticated development account and SkyHanni rejecting current NEU constants (`HUNTING_FORTUNE` and `FISHING_NET`), not from QCloudy_Addition.

## Validation boundary

This pass includes a fresh combined initialization/resource smoke launch, but it does not claim an authenticated Hypixel regression or an in-game pixel-level acceptance check at every GUI scale/resource pack. Those live visual and server checks remain required before promoting this alpha to beta or release. The 2.5.4 report below remains historical evidence only.

## SHA-256

- Binary JAR: `b7ca1fa7477e31f86bd4f97c045e17238d3a7920138ebe6364d1a63689042f56`
- Sources JAR: `ba050233e7dabe0ee8c65d5784f38ca40fec8ca00e6aac446a0c33d539f09095`

---

# QCloudy_Addition Alpha 2.5.4 Shard Fusion validation addendum

Validation date: 2026-08-10

Validated artifacts:

- `release/QCloudy_Addition-alpha-2.5.4-26.1.2.jar`
- `release/QCloudy_Addition-alpha-2.5.4-26.1.2-sources.jar`

## Result

The standalone, client-only Shard Fusion guide is included in Alpha 2.5.4. It provides JEI-inspired search, Recipes and Uses views, ordered-input swapping, one-to-three output slots, responsive narrow-screen layouts, bilingual UI labels, and resource-pack-aware observed item icons without depending on JEI or another SkyBlock mod. The runtime reads only its bundled, versioned catalog and client-visible item data; it performs no Wiki/API request, packet send, inventory click, chat send, command send, or fusion automation.

## Automated, data, and artifact checks

- Java 25 clean testing passed 108 tests with zero failures, errors, or skips.
- Java 25 `./gradlew clean build prepareRelease` completed successfully; the new class files use major version 69.
- The catalog contains 320 unique Shard IDs, names, and Bazaar IDs and exactly matches the 320 `SHARD_*` products in the reviewed official Bazaar snapshot. Anteater, Zombuddy, Troodon, Goldolot (`R92`), and Ghost Crab are present; Rainbug is absent.
- Fusion invariants, ordered input behavior, first-input quantities, Chameleon stepping/exclusions, reverse Recipes/Uses indexes, shared recipe-instance indexing, and separate same-Shard ID/Special output slots are covered by tests.
- Both renumbered JARs pass JDK 25 `jar --validate` and `unzip -t`. A full extracted-payload comparison against the corresponding pre-renumbering archives confirms that only `fabric.mod.json` version metadata changed.
- Metadata is client-only and declares `alpha-2.5.4-26.1.2`, Minecraft 26.1.2, Fabric Loader 0.19.3+, Fabric API 0.155.2+26.1.2+, and Java 25+.
- English and Simplified Chinese resources both contain 362 keys with identical key sets.
- `git diff --check`, JSON parsing, and static scans of the new Shard code completed without an error.

## Validation boundary

This addendum does not claim an authenticated Hypixel regression, pixel-level acceptance at every GUI scale/resource pack, or a fresh combined launch with all four supplied reference mods. Those live checks remain required before promoting the alpha to beta or release. The older 1.5.1 report below is retained as historical evidence and must not be read as a 2.5.4 live-test result.

## SHA-256

- Binary JAR: `4a26801c3d63cfb2cf4ae10f0249efd761fe6e1264caedb239133e9a698fb773`
- Sources JAR: `a2a3232c5d6342da89037225e3ec78302d8a0910a72c3cbe56a313f409720025`

---

# QCloudy_Addition 1.5.1 release validation

Validation date: 2026-08-06

Validated artifacts:

- `release/QCloudy_Addition-1.5.1+26.1.2.jar`
- `release/QCloudy_Addition-1.5.1+26.1.2-sources.jar`

## Result

The 1.5.1 release adds a player-clicked reconnect button, spatial Beeheemoth sound controls, and a bounded personal Tree Gift alert state machine that remains observable when a chat-compaction mod cancels normal display. It passes local source, unit-test, archive, reproducibility, standalone initialization, and a fresh supplied-reference-mod compatibility launch for Minecraft 26.1.2. This is a release-readiness result, not a claim that every live Hypixel entity, message, sound, or screen was exercised on an authenticated account.

## Exact environment

- Minecraft 26.1.2
- Fabric Loader 0.19.3
- Fabric API 0.155.2+26.1.2
- Eclipse Temurin Java 25.0.4; class-file major version 69
- Gradle Wrapper 9.6.1
- Fabric Loom 1.17.17

## Automated and artifact checks

- 98 JUnit tests passed across 23 suites, including the real Helia overview/detail layouts, bounded Tab/scoreboard Chapter parsing, rejection and repair of cached `SB Level` false tasks, official multi-day Benefactor donation chat, Tab countdown and inactive Temple menu blocks, strict local-player Tree Gift ownership and bonus-block buffering, personal-versus-teammate Loot Share Wumpa capture policy, Snoozle mixed-material/size boundaries, all four Safari Milestone layouts, account/profile normalization, Chapter-switch isolation, Cold campfire eligibility, the complete 37-Critter rarity table, all eight Wumpa prerequisites, Warden cooldown boundaries, Tree Protection Order countdown, Lasso REEL parsing, Beeheemoth sound-path isolation, manual reconnect address reconstruction, the scale-9 Beeheemoth signature, unique category ownership, Hunting defaults/settings routing, and all 16 official Fairy Soul coordinates.
- Java compilation enables deprecation lint and completes without a warning; the Snoozle scanner uses `ClientLevel.hasChunk(chunkX, chunkZ)` so it retains the already-loaded-chunk boundary without the retired `hasChunkAt` API.
- Two final Java 25 `clean test build` runs produced byte-identical binary and Sources JARs.
- JDK 25 `jar --validate` and `unzip -t` passed for both final artifacts.
- Binary and Sources metadata contain version `1.5.1+26.1.2`.
- The release-directory copies are byte-identical to the final `build/libs` artifacts.
- Both artifacts contain `LICENSE_QCloudy_Addition` and `THIRD_PARTY_NOTICES.md`.
- No reference-mod class, test class, legacy pet-icon PNG directory, `PetIconRegistry`, or removed lair-finder implementation is present in either release JAR.
- Static inspection found no `sendChat`, HTTP, WebSocket, packet-sender, automatic movement, or chunk-request code.
- The only outbound command payloads are the documented, physically user-triggered Storage navigation commands (`storage`, `enderchest <1-9>`, and `backpack <1-18>`), `/th` payload `warp torrhus`, and `/helia` payload `chapter torrhus`.

## Launch and compatibility matrix

| Instance | Result |
|---|---|
| QCA 1.4.6 + Fabric/API only | Standalone Loom launch loaded 51 modules, initialized QCA, reloaded resources, and started the sound engine without Firmament or another SkyBlock mod |
| QCA 1.4.6 + four supplied reference mods | A fresh 94-mod launch with BabyzombieAddons 3.4.1, SkyHanni 7.41.0, Skyblocker 6.8.2, Firmament 44.3.0, and Mod Menu 18.0 initialized QCA, all reference mods, combined resources, and the sound engine without a QCA exception |
| QCA 1.4.9 transparent-icon delta | The selected original emblem was retained, converted to 128×128 RGBA with transparent corners, and included in two byte-identical clean builds; metadata, class version 69, archive integrity, tests, and release-copy hashes passed |
| QCA 1.5.0 + Fabric/API | Standalone Loom loaded 51 modules; QCA initialized, resources and sound engine completed, and no QCA exception appeared before the client was intentionally stopped after the main-menu load |
| QCA 1.5.1 + Fabric/API | Standalone Loom loaded 51 modules; QCA initialized, resources and the sound engine completed, and no QCA exception appeared before the client was intentionally stopped after the main-menu load |
| QCA 1.5.1 + four supplied reference mods | A fresh 94-mod launch with BabyzombieAddons 3.4.1, SkyHanni 7.41.0, Skyblocker 6.8.2, Firmament 44.3.0, and Mod Menu 18.0 initialized QCA, combined resources, and the sound engine; it remained alive for about 33 minutes and stopped cleanly. A second launch after the final loaded-chunk API cleanup reached the same initialization boundary. Neither run reported a QCA or mixin-injection exception |

The combined instance warnings/errors concerned reference-mod refmaps/resources, an optional ModernUI class, missing BabyzombieAddons custom-disc files, SkyHanni/Skyblocker remote-repository requests, unauthenticated profile/Realms activity, and SkyHanni 7.41.0 rejecting the current NEU-repository constants `HUNTING_FORTUNE` and `FISHING_NET`. They were not thrown from QCA and did not stop client/resource/sound initialization. QCA has no Firmament runtime dependency. Item timestamps and cursor memory remain controlled only by their own QCA feature switches and are not disabled merely because Firmament is installed.

## Final integrity fixes

- Replaced the previous mod icon with the selected original cloud-ring/orange-core/cyan-locator emblem. Only the background was converted to alpha; the subject was not redrawn. The shipped PNG is 128×128 RGBA, all four corner alpha values are zero, and a 32×32/checkerboard preview remains legible without a black square.
- Added the categorized Torrhus Canyon and Critter Safari module: combined Chapter/resource HUD, Miria Contest calculations inside that HUD, Critter behavior guidance, Benefactor status, configurable Tree Gift alerts, Safari run/biome Critterdex dashboard, Sparkling alerts/highlight, Floor Drop and Quest Item assistance, Wumpa encounter state, and Safari Belt milestone tooltip rows. QCA neither modifies the right scoreboard nor duplicates its contest timer.
- Added a default-on, separately switchable Tree Critter Timer to the combined Torrhus HUD. Every 10 client ticks it strictly parses the nearest loaded `Critter in: <duration>` entity display name, following SkyHanni's passive tree-progress acquisition pattern; it never guesses which Pot was used or starts a synthetic timer. This covers all four currently indexed Pot of Honeycomb sizes and server-applied speed/instant-attraction modifiers without hard-coded drift.
- Removed Safari Critter/Sparkling outline assignment from Armor Stand backed capture props. The prior marker-state workaround still allowed the support body to enter the outline pass on this renderer version; the safe fallback now excludes those stands entirely while preserving rarity/configured outlines for real non-Armor-Stand Critter entities. The entity itself remains untouched.
- Fixed intermittent Critter Behavior replay after a Lasso capture. Removed entities are excluded, and an exact received `CAPTURE! You caught ...` confirmation now suppresses only that captured behavior-Critter name for three seconds; other Critter types remain promptable and normal same-type behavior resumes after the bounded window.
- Added a default-on Beeheemoth helper using the supplied BabyzombieAddons scale-9 Bee signature. Its vanilla outline color uses QCA's RGB/HSV picker; a fixed yellow first-observed-position beacon dismisses on a 10-block approach, the player's exact capture confirmation, or entity disappearance and cannot respawn for the same UUID after dismissal.
- Added a separate default-on Beeheemoth sound control with a 64% default volume. It scales only non-relative Bee event/resolved sounds within 12 blocks of the loaded scale-9 Beeheemoth or its just-observed position; unrelated Bees and all other sounds are unchanged. Disabling this sub-option makes only matching Beeheemoth sounds silent.
- Added a separate default-on Lasso REEL sound at 64% volume. It uses SkyHanni's local-player leash plus nearby exact-ArmorStand relation and plays only on the false-to-true REEL transition; the secondary settings page exposes a continuous 0–100% volume slider without a redundant enable switch.
- The Hunting parser uses anchored or bounded formats and only locally received scoreboard, Tab, chat, title, entity-name, inventory, and already-loaded block-state data. The module contains no new command, chat, network, inventory-click, movement, combat, or interaction sender.
- All Hunting alerts use the shared center-title rendering path, while each alert feature owns its own sound switch and continuous 0–100 volume slider defaulting to 64%. The General sound switch is master mute only. Long task and Critter names wrap; no ellipsis fallback exists in the Hunting renderer.
- The official list of 37 Safari Critters, quest items, contest thresholds, ticket tiers, and documented behavior were covered by local parser/config tests. Safari Belt bonus values are deliberately read from received lore instead of hard-coded totals.
- Fixed Safari Belt Milestones by using one contextual parser for the already-open Milestone menu and the belt tooltip. Combined rows and split title/lore rows now populate Cavern, Forest, Haunted, and Icy independently; locked entries and capture fractions are rejected. The four confirmed levels are stored per Minecraft account/SkyBlock Profile and update only on a higher observed level.
- Added account/profile-scoped persistence for received Forest/Desert Whispers, Forest/Safari Essence, Forest Fortune, Sweep, Helia Chapter/task/progress, and Safari Belt Milestones. Repeated Tab, scoreboard, and menu snapshots are treated as absolute values and do not accumulate; only exact received chat gain messages are additive. Switching to a newly observed Chapter clears stale previous-task fields.
- Repaired Helia Chapter acquisition by parsing Tab and scoreboard independently, recognizing the actual Chapter overview/detail inventory shapes, joining only a four-second/12-line received-chat block, and removing previously cached non-Chapter tasks such as `SB Level`. Repaired Benefactor acquisition from bounded Tab/scoreboard blocks, Forest/Desert Temple menus, and the official donation chat form; day units, same-temple extension, cross-temple replacement, stale-menu protection, expiration, and account/profile persistence are covered.
- Safari Essence was removed from the Safari Dashboard and is now shown only in the Torrhus resource section, with an independent Torrhus toggle.
- Added ordered, configurable Cold warnings (strictly above 80/90 by default), a dedicated default-on 64% Cold-alert sound setting, and a nearest-loaded-campfire red beacon. The first above-threshold observation now triggers an immediate scan and the active state refreshes every 40 ticks; the beacon stops immediately when the next received Cold value falls.
- Added a one-shot Doomspiral readiness warning at the Wiki-documented requirement of at least four `Soothing Incense`, default-off red Wumpa motion/collision projection, default-off pink beams at the 12 Torrhus and four Safari Fairy Soul coordinates, and default-on outlines for all 37 capturable Critters using their official Shard rarity colors.
- Added a default-on Warden capture-ready alert in the bounded Doomspiral arena. It follows the supplied BabyzombieAddons 140-client-tick rule, compensates with received local-player latency, rejects emerging/digging poses, and uses a dedicated center alert plus default-on 64% sound without sending a capture action.
- Split Wumpa party prerequisites from the personal Safari Critterdex. Anchored personal captures and received `LOOT SHARE ... catching a <Critter>` teammate confirmations update the eight-item Wumpa set, while Loot Share remains excluded from personal Critterdex rows. Once spawned, the checklist is replaced by `Wumpa: Spawned` plus live phase. Movement/projection resolves the actual Ravager body near the Wumpa label and uses short movement/stillness confirmation windows; 8/8 and massive-footsteps/awoken still share one per-run alert flag.
- Added a separate default-on Snoozle Wall Overlay feature in the Safari category. A once-per-second bounded scan checks only already-loaded nearby blocks, accepts small connected components containing both Wiki-documented `Cobbled Deepslate` and `Tuff`, and submits translucent quads only on air-exposed faces. Oversized formations and single-material patches are rejected; the default green color uses the standard RGB/HSV picker.

- The two supplied 2026-08-04 crash ZIPs were byte-identical (`8abff84c45b6b2ecb8ffada8de514a446755c70fc2d1ff6f853d47a24811a5d7`) and identify one QCA 1.2.5 Storage-cache failure: a cached Efficiency enchantment Holder belonged to an older dynamic registry set and was serialized on the render thread without an exception boundary. QCA now detects registry replacement, rebinds normal/stored enchantments by resource key, isolates load/search/hash/encode/write failures per item, preserves a failed item's slot as empty, and prevents any Storage snapshot encoding failure from escaping to the render thread. See `CRASH_ANALYSIS_2026-08-04.md`.
- Removed the catch-all `ALL` settings category. Foraging, Hunting, and Safari now have separate sidebar categories with a single enum owner for every card: Torrhus/tree progression lives in Foraging, cross-island capture utilities live in Hunting, and Critter Safari systems live in Safari. No feature is registered in more than one category. The combined HUD gear routes to Foraging in Torrhus, Safari in Critter Safari, and Hunting elsewhere.
- Collapsed the old two-tab header into one `Features` tab. `General` is now the first sidebar category and contains `UI animations` plus the alert-sound master mute; the old appearance/layout sidebar and duplicate layout card were removed because the bottom-left `Edit HUD` button already opens the loaded-HUD editor.
- Removed secondary-page feature switches and empty secondary pages. Left-click on a feature card is the only feature toggle; right-click opens only meaningful feature-specific settings.
- Every HUD background color picker now has an explicit Transparent preset in addition to RGB selection.
- Registered `/th` as a client command with no setting or disable path; a physical `/th` input sends exactly `warp torrhus` unless another client command already owns the root name.
- Registered `/helia` as a client command with no setting; a physical `/helia` input sends exactly `chapter torrhus` unless another client command already owns the root name.
- Reworked Tree Gift alerts into a 15-second, border-bounded received-chat block. The local player's exact `+N rewards gained! (hover)` summary remains sufficient for its own `SHOW_TEXT`; separate percentage and `A <loot> fell from the Tree!` bonus rows become eligible only when the same block also contains the Tree Gift header, the local `You helped cut...` contribution line, and the personal reward summary. Early bonus rows are buffered until that ownership proof arrives, duplicate loot is emitted once, public/nearby-player blocks and lasso messages are rejected, and `GAME_CANCELED` observation preserves the parser when another client mod compacts the visible chat.
- Added a default-on manual reconnect card in General and a vanilla-width button on the disconnect screen. It remembers only the current session's last explicit multiplayer target and resource-pack preference; one physical button click starts one normal Minecraft connection attempt. It has no timer, automatic loop, server bypass, persisted address, chat payload, or command payload.
- Fairy Soul success and already-found confirmations now hide the nearest listed Soul within 10 blocks immediately and persist that island-coordinate key per received SkyBlock profile. A failed/unconfirmed click does not hide a waypoint.
- Removed every feature card's duplicate top-right switch and bottom-right right-click label. Left-click still toggles the feature, the left blue strip remains the enabled-state indicator, and right-click still opens the complete secondary settings page.
- The custom search frame and vanilla borderless `EditBox` now use separate but shared geometry: the editable text baseline is vertically centered from the real font line height, horizontal padding is symmetric, the complete visible frame remains clickable, and navigation tabs shrink before they can overlap the field on narrow GUI widths.
- QCA hotkeys now edit inline on their existing feature-settings page. Keyboard and mouse buttons, including buttons 1–5/side buttons, support modifier chords. `Esc` clears the active row to unbound, and the removed `KeyChordScreen` is absent from the source and release. Runtime paths were kept for mouse-bound Open Settings and Chat Peek.
- Completely removed the Golden Dragon/Dragon's Lair finder from config, feature cards, HUD types, renderer, scanner, translations, and release artifacts. The text `Dragon's Lair` may still occur only as an ordinary Crystal Hollows location name used by island classification.
- Pet held-item details confirmed from the received Pets menu, Tab widget, or chat are retained per pet in QCA's own config. A max-level pet hides only the redundant progress-to-max line; it does not suppress the held-item row.
- Replaced the generated PNG fallback path with normal verified player-head profiles. QCA writes no synthetic `petInfo`, so external item-model predicates cannot replace the HUD icon with an unrelated orb or pet model.
- Generated metadata contains 88 base profiles, 352 skin profiles, 5,422 pet-owned current/animated texture mappings, and 87 accessory definitions. Baby Spinosaurus has 60 recognized current/animation textures assigned to its exact skin family.
- Legacy pet PNG folders and `PetIconRegistry` are excluded from both binary and Sources JARs and cannot be selected at runtime.
- Pet text, held-item text, commission names, and progress values use complete measured width, including bold style; no ellipsis fallback is used.
- All adjacent UI, map, Storage, key-chord, middle-click, Chat Peek, teleport sound, and slider behavior remains covered by the existing test/build and launch checks.

## Remaining live-test boundary

No authenticated Hypixel account was available in the local instance, and SkyBlock was under maintenance during this validation. The desktop UI controller also could not attach to Loom's unbundled Java process, so the reconnect button was verified against the exact 26.1.2 `DisconnectedScreen` layout and mixin target, configuration/unit tests, archive contents, and client initialization, but not by an automated pixel-level click-through. Real Torrhus/Safari messages and entity states, Tree Gift ownership/order variants, Beeheemoth spawn/capture sound events, teammate Loot Share capture sequencing, Wumpa Ravager/name-carrier association and projected line accuracy, the exact Snoozle wall component geometry/overlay appearance, Armor Stand capture-prop suppression, Tree countdown labels, Lasso timing and sound feel, Cold text variants and campfire selection, Doomspiral Warden timing, Fairy Soul beams, live widgets, the user's resource pack, pet transitions, Ender Dragon outlines, GUI-scale combinations, reconnect-screen appearance, and physical input feel still need an in-game user regression. The launch check establishes initialization, not screenshot-level correctness or a zero-bug/zero-anti-cheat-risk guarantee. See `COMPLIANCE.md`.

## SHA-256

- Binary JAR: `e3d3131d4f1d40e7859b655aed56aa72ef9a5dae2bd045710d4bde9daf705536`
- Sources JAR: `ab825c382b6f672cfc6ce2381db0a904ea60b23e593fa5254bd7e87722442ada`
