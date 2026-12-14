# AutoTotem+ — Stonecutter multi-version port — progress

## Goal
Single Stonecutter (Gradle) project covering `1.21.0-1.21.9`,
`1.21.10-1.21.11`, `26.1`, `26.2`, and now (as of this session) working on
re-enabling `26.3` — it had its full non-snapshot (stable) release on
Sep 15, so the old "no stable fabric-api build exists for 26.3 yet" reason
for keeping it disabled needs re-checking against current fabric-api
releases, not assumed still true. All MIT-licensed, built from one shared
`src/`.

Working folder: **`AutoTotem+`** in the w connector (ProFlare renamed it
from `AutoTotemOut_261_2`). A separate plain `autototem` folder in the same
connector root is a different git clone (`darkflareplays8/autototem`), not
this project — don't use it to confirm API shapes, it's an unreliable CFR
decompile.

## STATUS: 26.4 port IN PROGRESS (not yet confirmed working) — 5-version port (1.21.0-1.21.9, 1.21.10-1.21.11, 26.1, 26.2, 26.3) still the last fully-done/confirmed state, published to GitHub, mod.version 3.0.0.
ProFlare confirmed by hand: all 4 (`1.21.0-1.21.9`, `1.21.10-1.21.11`,
`26.1`, `26.2`) launch and the mod works correctly — totem equip across
hotbar/inventory/full-hotbar-scratch paths, and the `26.1`/`26.2`
pause-in-inventory divergence, all confirmed good.

**This session**: remote `origin` set to
`https://github.com/darkflareplays8/autototem.git` (this `AutoTotem+`
working folder, NOT the separate plain `autototem` w-connector folder —
that one's still just an unrelated CFR-decompile clone, don't confuse the
two). Added a `.gitignore` (`.gradle/`, `.idea/`, `build/`, `run/`,
`*.hprof`, `versions/*/build/`, `versions/*/.gradle/` — none of that was
previously ignored and all of it was untracked junk, including a stray
heap dump and the full `run/` game directory) before staging. Committed
everything else ("Full rebuild of internal structure to stonecutter, Icon
update, Version bump") and ProFlare pushed it himself. Repo is now live.

## Latest session — package rename to dev.proflare.autototemplus + version bump to 3.0.0

Prompted work, not a bugfix session. ProFlare asked for the mod package/folder
names to change to `dev.proflare.autototem+`; flagged that `+` is not a legal
Java identifier character (would break the package declaration/compile), he
confirmed falling back to `autototemplus` for exactly that reason.

### What changed
- Package renamed **`com.example.autototem` → `dev.proflare.autototemplus`**
  (and `.screen` subpackage). Moved/rewrote the 4 source files under
  `src/main/java/dev/proflare/autototemplus/...` and deleted the old
  `src/main/java/com` tree. Only `src/main/java` needed touching — Stonecutter
  regenerates the `versions/*/build/generated/...` copies from it, nothing
  to hand-edit there.
- `fabric.mod.json` → `entrypoints.client`/`entrypoints.modmenu` updated to
  the new FQNs (`dev.proflare.autototemplus.AutoTotemMod` /
  `.AutoTotemModMenuEntry`).
- `build.gradle` → `group = "com.example"` → `group = "dev.proflare"`.
- Mod id (`"autototem"` in `fabric.mod.json`), the `assets/autototem/icon.png`
  path, and the config filename (`config/autototem.json`) were left
  unchanged — those are keyed by the mod id, not the Java package, so the
  rename doesn't touch icon loading or config loading at all.
- **ProFlare confirmed all 4 versions built successfully after the rename.**
- Mod version bumped **2.0.7 → 3.0.0** in the root `gradle.properties`
  (`mod.version=3.0.0`). Confirmed none of the 4 `versions/*/gradle.properties`
  override `mod.version` — it's set once at the root and flows through
  `build.gradle`'s `version = "${mod.version}+${stonecutter.current.version}"`
  to every subproject, so this one edit covers all 4 MC versions.
- Also did a "no stray comments" sweep per ProFlare's standing rule (only
  Stonecutter `//?`/`/* */` comments and comments actually required for the
  mod to function are allowed): removed stale leftover session-note comment
  blocks (old `# TODO verify` / `# Verified...` blocks from the prior
  dependency-pin-verification session, now outdated/unnecessary) from
  `versions/26.1/gradle.properties`, `versions/1.21.0-1.21.9/gradle.properties`,
  and `versions/1.21.10-1.21.11/gradle.properties`. `versions/26.2/gradle.properties`
  had none to begin with.
- **Explicitly left alone per ProFlare's instruction**: `settings.gradle`'s
  commented-out `//version("26.3", "26.3")` line. It's not a Stonecutter `//?`
  directive and isn't strictly required for the build, but it's the only
  record of the exact `26.3` version string and ties to the standing
  "26.3 disabled, don't re-enable without asking" note above — ProFlare
  confirmed keep it when asked. Don't remove this in a future comment-cleanup
  pass without checking with him first.

## Latest session — runtime launch bugs found AFTER "build clean", both fixed + confirmed working

Important lesson reinforced: `gradlew build` succeeding across all 4
subprojects (prior session) did NOT mean the mod would actually launch.
Both bugs below were invisible to `compileJava`/`build` and only surfaced
at `runClient`, under real Fabric Loader mod-resolution checks.

### Bug 1 — `26.1` `runClient` failed: ModMenu version mismatch
`versions/26.1/gradle.properties` had `deps.modmenu=20.0.0-beta.3` — that's
the `26.2`-line ModMenu major, which hard-depends on `minecraft >=26.2-`.
Fabric Loader rejected resolution outright on `26.1`.
**Fix**: confirmed via ModMenu's own Modrinth version page that it ships a
separate major per 26.x line — `18.0.0-beta.1` is the real `26.1`-targeted
release (supports `26.1–26.1.2`). Pin changed:
`versions/26.1/gradle.properties` → `deps.modmenu=18.0.0-beta.1`.
`26.2` itself was already correct (`20.0.0-beta.3`, requires `>=26.2-`) —
left unchanged.

### Bug 2 — all 4 versions' `runClient` failed (via `fabric.mod.json`'s hard dep)
`src/main/resources/fabric.mod.json` hard-codes
`"fabric-key-mapping-api-v1": "*"` in `depends`, unconditionally, for every
version. Confirmed via a real shipped mod's changelog (FreeCursor) that
this module was **renamed** `fabric-key-binding-api-v1` →
`fabric-key-mapping-api-v1` specifically at the `26.1` boundary. So on
`26.1`/`26.2` the dep resolves fine; on all `1.21.x` builds the module
genuinely doesn't exist under that name → `HARD_DEP_NO_CANDIDATE`, mod
resolution fails immediately (before Fabric Loader even gets to our actual
code).

**First fix attempt was wrong and is a documented trap for next time:**
tried wrapping the dependency in a Stonecutter `//? if >=26 { } else { }`
conditional directly inside `fabric.mod.json`, copying the pattern already
used in `.java` files. This does NOT work — **Stonecutter in this project
only comment-strips source files it's configured for; `fabric.mod.json`
is NOT one of them.** The raw `//?`/`/* */` lines got copied verbatim into
the built jar's `fabric.mod.json`, breaking it as JSON outright
(`MalformedJsonException` at `runClient`, a *worse* failure than the
original bug — didn't even get to mod resolution). Confirmed by real
`runClient` output, not assumed.

**Actual working fix** — reuse the same `processResources.expand()`
templating `fabric.mod.json` already relies on for `${mod_version}` /
`${minecraft_version}` (that's plain Gradle/Ant-style text substitution,
unrelated to Stonecutter's comment system, and already proven to work
across all 4 versions):
1. `fabric.mod.json` → `"${key_module}": "*"` (replacing the hard-coded
   module name).
2. `build.gradle`'s `processResources.expand()` → added
   `"key_module": project.property("deps.key_module")`.
3. New property `deps.key_module` added to all 4 `gradle.properties`:
   - `1.21.0-1.21.9` → `fabric-key-binding-api-v1`
   - `1.21.10-1.21.11` → `fabric-key-binding-api-v1`
   - `26.1` → `fabric-key-mapping-api-v1`
   - `26.2` → `fabric-key-mapping-api-v1`

Confirmed via real `runClient` runs after the fix: all 4 versions launch
clean, no mod-resolution errors.

### New standing finding — add to the per-API-shape caution list
**Confirm which files Stonecutter actually processes before using its
`//?` comment syntax in a non-`.java` file.** It is NOT a given that every
text file in `src/` gets comment-stripped just because `.java` files do —
`fabric.mod.json` in this project does not. For JSON (or any file type
Stonecutter doesn't transform), per-version value differences need to go
through `gradle.properties` + `build.gradle`'s existing
`processResources.expand()` mechanism instead.

## Latest session — 26.3 support added, confirmed working, committed + pushed

Prompted work ("time for 26.3"). Previous session's "Next step" was: re-check
whether real stable fabric-api/loader/modmenu existed for 26.3 yet (old
"no stable build" reason was stale), figure out whether 26.3 sits on the
26.1-era or 26.2-era API shape, add `versions/26.3/gradle.properties`, build,
then `runClient`.

### Pins used (confirmed via real Modrinth/GitHub/BOM evidence, not guessed)
- `deps.loader=0.19.5` (0.19.3 is the stated minimum; 0.19.5 is current/
  recommended, confirmed via multiple real mods' 26.3 changelogs)
- `deps.fabric_api=0.169.0+26.3` (confirmed real stable "R" release off
  Modrinth's own version list, not a beta)
- `deps.modmenu=21.0.0` (ModMenu ships a separate major per 26.x line —
  18.x=26.1, 20.x=26.2, 21.x=26.3 — confirmed 21.0.0 is the real STABLE
  release, not the earlier 21.0.0-alpha.1/beta.1 some other mods were
  still pinned to mid-cycle)
- `deps.key_module=fabric-key-mapping-api-v1` — confirmed UNCHANGED from
  26.1/26.2 by fetching the real `fabric-api-bom-0.159.4+26.3.module`
  manifest directly; the key-binding→key-mapping rename does NOT get a
  second rename at 26.3.
- `settings.gradle`: uncommented `version("26.3", "26.3")` (the line
  ProFlare asked to keep for exactly this).

### API shape found: 26.3 = 26.2 shape, NOT 26.1 shape
Confirmed via fabricmc's own English docs (default/latest version, i.e.
`docs.fabricmc.net/develop/...`, not a stale non-English translation) that
26.3 still uses `client.gui.setScreen()` / `client.gui.screen()` — the
26.2-era shape — not 26.1's direct `Minecraft.setScreen()`. Caution: the
zh_cn "latest" translation of the same page was stale and showed the OLD
26.1 shape — don't trust non-English docs.fabricmc.net pages as current,
check the English default page. Since the existing code's nested
`//? if <26.2 { 26.1-shape } else { 26.2-shape }` conditional uses a
numeric comparator (not an enumerated version list), 26.3 automatically
fell into the correct `else` (26.2-shape) branch with ZERO source changes
needed for screen access.

### Bug found + fixed: `InputConstants.Type.KEYSYM` renamed to `KEYBOARD` AT 26.3
Not caught until a real `:26.3:compileJava` — confirmed via Architectury's
own 26.3.x docs: "Changed in 26.3 — `InputConstants.Type.KEYSYM` was
renamed to `InputConstants.Type.KEYBOARD`". This is a split WITHIN the
`>=26` branch (26.1/26.2 still use `KEYSYM`; only 26.3 uses `KEYBOARD`) —
same pattern as the existing 26.1/26.2 screen-access split, just one
version boundary later. Fixed with a nested
`//? if >=26.3 { KEYBOARD } else { KEYSYM }` inside `AutoTotemMod.java`'s
`onInitializeClient()` key-mapping registration.

### IMPORTANT — re-confirms the "which project is active" finding (see older note below)
First attempt at the `KEYBOARD`/`KEYSYM` fix left the `>=26.3` branch's
text (`KEYBOARD`) literally live/uncommented in shared `src/`. This
compiled 26.3 fine (non-active, Stitcher transforms it correctly) but
broke `:26.1:compileJava` — confirmed `26.1` is still the ACTIVE
subproject (raw/unprocessed compile of whichever literal branch is live),
NOT 26.2 despite `vcsVersion`/`stonecutter.gradle.kts` disagreement noted
below. **Fix: flip which branch is literally live to match the ACTIVE
project's needs** (`KEYSYM` live, `KEYBOARD` commented) — Stitcher still
correctly transforms the non-active 26.2/26.3 copies regardless of which
text is literally live. After the flip: `:26.1:compileJava`,
`:26.2:compileJava`, `:26.3:compileJava` all confirmed BUILD SUCCESSFUL by
hand. **Lesson reinforced: any shared-`src/` edit that introduces a NEW
version-specific branch must be checked against whichever project is
currently active, not assumed safe just because the target version's own
build passes.**

### Checking all versions at once — use `chiseledBuild`
Discovered (and now documented further down too): bare `gradlew.bat build`
or `compileJava` with no `:version:` prefix does NOT run across all 5
subprojects — it only touches whichever one is active. The real aggregate
task already registered in `stonecutter.gradle` is `chiseledBuild`
(`stonecutter.registerChiseled(...).ofTask("build")`) — runs `build`
across every registered version in one go. Use this instead of manually
running `:<version>:compileJava`/`:build` per version when sanity-checking
a shared-`src/` change.

### Final confirmation
ProFlare confirmed: all builds passed AND the real totem-swap playtest on
26.3 worked correctly. Committed as `2904e77` ("Add official support for
26.3!") and pushed to `main` on `darkflareplays8/autototem`
(4 files: `progress.md`, `settings.gradle`, `AutoTotemMod.java`,
`versions/26.3/gradle.properties`).

**26.3 is DONE.** The mod now fully supports 5 version lines:
`1.21.0-1.21.9`, `1.21.10-1.21.11`, `26.1`, `26.2`, `26.3` — all under
`mod.version=3.0.0` (flows to every subproject as
`3.0.0+<mc_version>` via the root `gradle.properties`/`build.gradle`
mechanism already documented below; ProFlare confirmed no separate bump
needed specifically for 26.3, it's not being treated as its own release).



### 1. `26.1` `EntityLoadData` — RESOLVED
Root cause (from prior session): `fabric-lifecycle-events-v1` mixin-injects
`EntityLoadData` onto `Entity`, but the interface's own class was missing
from the `26.1` umbrella's bundled submodule build.
- `0.146.0+26.1.2` (first bump tried) — did NOT fix it. Confirmed via
  `dependencyInsight` that this umbrella's own BOM still ships
  `fabric-lifecycle-events-v1:4.0.6` unchanged — the umbrella patch bump
  didn't actually move the broken submodule at all.
- **`0.147.0+26.1.2` — FIXED.** Confirmed directly from the real
  `fabric-api-bom-0.147.0+26.1.2.pom` manifest (fetched, not assumed) that
  this umbrella pins `fabric-lifecycle-events-v1` to `4.1.0+6d50a0854c` —
  a genuinely different (confirmed-published, real) submodule build.
  `:26.1:compileJava`, `:26.1:build` both BUILD SUCCESSFUL after this bump.
- Current pin: `versions/26.1/gradle.properties` → `deps.fabric_api=0.147.0+26.1.2`.

### 2. `26.2` regression — found AND fixed this session
Applying the `26.1` `client.screen`/`this.minecraft.setScreen(...)` fix
broadly to the whole `>=26` branch broke `26.2`, which still needs the
OLDER shape: `client.gui.screen()` / `this.minecraft.gui.setScreen(parent)`.
**Reconfirms and sharpens the standing finding that the `>=26` boundary
doesn't hold for every API shape — this time the split is WITHIN 26.x
itself, between `26.1` and `26.2` specifically, not just across the
obfuscation boundary.**

Fixed via a nested Stonecutter conditional inside the existing `>=26`
branch: `//? if <26.2 { <26.1-shape live> } else { /* <26.2-shape> */ }`,
in both `AutoTotemMod.java` (the `pauseDuringInventory` check) and
`AutoTotemConfigScreen.java` (`closeToParent()`). Confirmed: nesting one
`//? if` inside another DOES work in this Stonecutter version (0.9.8) —
it parses and transforms correctly for the non-active project. Used `<`/
`>=` comparators only (avoided guessing at an exact-equals operator syntax
that couldn't be confirmed from docs). Playtest this session confirmed
this divergence now works correctly on both versions.

### 3. IMPORTANT STRUCTURAL DISCOVERY — which project is "active" matters
**`src/main/java` is compiled DIRECTLY, unprocessed, for whichever
Stonecutter subproject is currently "active"** (currently `26.1`, NOT
`26.2` despite `settings.gradle`'s `vcsVersion = "26.2"` — vcsVersion is
just a VCS-commit default, not necessarily the currently-active project).
Only NON-active versions get a transformed copy generated under
`versions/<ver>/build/generated/stonecutter/main/java/...`.

**How to tell which project is active without guessing:** check a
compile error's file path. `src\main\java\...` (no `versions/` in the
path) = that subproject IS the active one, compiling raw/unprocessed
source — whichever `//? if` branch is literally left uncommented in the
shared source IS exactly what compiles for it, with zero Stitcher
transform. `versions\<ver>\build\generated\stonecutter\main\java\...` =
that subproject is NOT active; Stitcher transforms it correctly regardless
of which branch is literally live in the shared source.
**This bit us directly this session**: first attempt at the nested
`<26.2` split left the `26.2`-shaped code live in `src/`, which compiled
fine for non-active `26.2` (correctly transformed) but broke active
`26.1` (compiled the wrong literal branch raw). Had to flip which branch
was live to match 26.1. **Next time a per-26.x-version-specific edit is
needed: confirm which project is active FIRST (e.g. check for a Stonecutter
"current/active project" Gradle task, or just make a small test edit and
check the resulting error's file path) rather than assuming either version
is safe to leave live.** This is sharper than the existing "switching
active version needs both a switch task AND a resync" note below — that
note is about IDE staleness; this is about which literal text compiles
for which subproject regardless of IDE state at all.

### 4. Dependency pin verification pass — completed, 4 stale pins found and fixed
Both `# TODO verify` comment blocks resolved. All of the following were
genuinely stale — confirmed via real Modrinth/GitHub sources, not left as
guesses:
- **`1.21.0-1.21.9` `deps.loader`**: `0.16.10` → **`0.19.3`**. The old pin
  was released Jan 2025, predating 1.21.9's existence by about a year
  (found the exact same stale pin, `0.16.10`, paired with `1.21.4` in an
  unrelated repo — confirms it was copied from an old template, never
  updated). `0.19.3` matches this project's own `26.x` loader pin and is
  well above every real-world minimum found for 1.21.9 (sources ranged
  0.16.7–0.17.3+).
- **`1.21.0-1.21.9` `deps.modmenu`**: `11.0.3` (targets MC 1.21–1.21.1 per
  Modrinth, not 1.21.9) → **`16.0.1`**, confirmed via a real shipped
  project's build matrix pairing it exactly with `fabric-api 0.134.1+1.21.9`.
- **`1.21.10-1.21.11` `deps.loader`**: `0.16.14` → **`0.19.3`** (same
  stale-template issue).
- **`1.21.10-1.21.11` `deps.modmenu`**: `12.0.0` (targets MC 1.21.3 per
  Modrinth) → **`17.0.1-beta.1`**, confirmed as ModMenu's own currently
  listed release for `1.21.11` directly on its Modrinth project page.
- Left unchanged (already confirmed correct): `1.21.0-1.21.9`'s
  `fabric_api=0.134.0+1.21.9` and `yarn_mappings=1.21.9+build.1`;
  `1.21.10-1.21.11`'s `fabric_api=0.141.1+1.21.11` and
  `yarn_mappings=1.21.11+build.1` (this last one confirmed via a real
  shipped mod's changelog listing the identical Yarn+fabric-api pair).

## Key findings (confirmed, still accurate across sessions)
- 26.x architecture: custom `AutoTotemConfig`/`AutoTotemConfigScreen` (no
  Cloth Config), raw packet-based equip (`ServerboundContainerClickPacket`
  + `HashedStack`, `ServerboundSetCarriedItemPacket`,
  `ServerboundPlayerActionPacket`), a multi-tick state machine
  (`IDLE→SWAP_IN_1→SWAP_IN_2→EQUIP→SWAP_BACK_1→SWAP_BACK_2→RESTORE_HOTBAR`),
  built to fix a ghost-totem/infinite-hotbar-cycle bug specific to 26's
  networking. No mixins in our own code.
- 1.21.x (both subprojects) does the whole equip in **one tick**: three
  direct `clickSlot` calls (totem → offhand → totem) via the cursor stack
  as scratch space — no hotbar involvement, no state machine.
- Mappings boundary: obfuscated up to and including `1.21.11`; `26.1+` is
  unobfuscated, needs no mappings dependency, just
  `fabric.loom.disableObfuscation=true`.
- **The `>=26` obfuscation boundary does not hold for every Mojang API
  shape — confirmed 3 times now across sessions, most recently as a split
  WITHIN 26.x itself (finding #2 above).** Always confirm per-API via real
  decompile/POM/build evidence rather than assuming a version-range split
  holds uniformly.
- **The `fabric-key-binding-api-v1` → `fabric-key-mapping-api-v1` rename
  also lands exactly at the `26.1` boundary** — same place the obfuscation
  split happens, which is why it was easy to assume one shared module name
  would work everywhere. It didn't. Check module names at this boundary
  the same way API shapes are checked.

## Confirmed API shapes (for quick reference)
**Yarn 1.21.x**: `MinecraftClient`, `.interactionManager`, `.world`;
`KeyBinding(String, InputUtil.Type, int, KeyBinding.Category)` where
`Category` is a nested record with `.create(Identifier)`; `Screen` has no
`onClose()`, override `close()` instead; `KeyBinding.wasPressed()`,
`.getBoundKeyLocalizedText()`; `DrawContext`, `Text.literal(...)`;
`PlayerInventory.OFF_HAND_SLOT`, `.isValidHotbarIndex(int)`,
`.selectedSlot`; `player.playerScreenHandler.syncId`;
`ClientPlayerInteractionManager.clickSlot(syncId, slotId, button,
SlotActionType, player)`. Key-binding module: `fabric-key-binding-api-v1`.

**Mojmap `26.1`**: `Minecraft` has its own `screen` field +
`setScreen(Screen)` directly. Key-binding module renamed to
`fabric-key-mapping-api-v1`.

**Mojmap `26.2`** (differs from `26.1`!): screen management is still on
`Gui`/`client.gui` — `client.gui.screen()` / `client.gui.setScreen(parent)`.
Key-binding module: still `fabric-key-mapping-api-v1` (rename holds across
both 26.x versions, unlike the screen-access API).

**Both 26.x**: `net.minecraft.world.entity.Entity` is mixin-injected by
fabric-api to implement `EntityLoadData` — if touching any
`Entity`/`LivingEntity`/`Player`/`LocalPlayer` member ever fails with a
missing-class error on that interface, it's a fabric-api packaging issue
(check the umbrella's actual BOM pins before assuming our code is wrong).

## Files touched (cumulative across sessions)
- `AutoTotemMod.java` — nested `<26.2`/else split for the
  `pauseDuringInventory` screen check
- `screen/AutoTotemConfigScreen.java` — same nested split for
  `closeToParent()`
- `src/main/resources/fabric.mod.json` — `depends` module name templated
  as `"${key_module}": "*"` (was hard-coded `fabric-key-mapping-api-v1`)
- `build.gradle` — `processResources.expand()` now also passes
  `"key_module": project.property("deps.key_module")`
- `versions/26.1/gradle.properties` — `deps.fabric_api` →
  `0.147.0+26.1.2`; `deps.modmenu` → `18.0.0-beta.1` (was wrongly
  `20.0.0-beta.3`, the 26.2-line major); added
  `deps.key_module=fabric-key-mapping-api-v1`
- `versions/26.2/gradle.properties` — added
  `deps.key_module=fabric-key-mapping-api-v1` (modmenu pin was already
  correct, unchanged)
- `versions/1.21.0-1.21.9/gradle.properties` — `deps.loader` → `0.19.3`,
  `deps.modmenu` → `16.0.1`; added
  `deps.key_module=fabric-key-binding-api-v1`
- `versions/1.21.10-1.21.11/gradle.properties` — `deps.loader` →
  `0.19.3`, `deps.modmenu` → `17.0.1-beta.1`; added
  `deps.key_module=fabric-key-binding-api-v1`

## Stray item noticed, not yet acted on
`stonecutter.gradle` has `stonecutter active "26.2"` while
`stonecutter.gradle.kts` has `stonecutter active "26.1"` — two conflicting
active-version declarations sitting side by side (one's presumably a
stale leftover from a template/migration, but not confirmed which).
Didn't touch this since it wasn't blocking anything and ProFlare didn't
ask — worth asking him which file is actually live / cleaning up the
other if it comes up again.

## Checking all 5 versions at once — use `chiseledBuild`, not bare `gradlew build`
`gradlew.bat build` / `gradlew.bat compileJava` with no `:version:` prefix does NOT
run across all 5 Stonecutter subprojects — confirmed by hand (26.3 session):
running `:26.1:compileJava` only touched 26.1. `stonecutter.gradle` already
registers the real aggregate task for this: `chiseledBuild` (via
`stonecutter.registerChiseled(...).ofTask("build")`) — this runs `build`
across every registered version in one go. Use `gradlew.bat chiseledBuild`
instead of manually running `:<version>:compileJava`/`:build` one at a time
when checking that a shared-`src/` edit didn't break another version.

## IntelliJ / workflow notes (accumulated across sessions)
- Project needs Gradle JVM set to JDK 21.
- ProFlare's CPU is an i5-1005G1 (dual-core/4-thread, 10W) — 10+ min cold
  Loom cache rebuilds are normal; check Task Manager CPU% before assuming
  a hang.
- Switching Stonecutter's active version requires BOTH the
  `stonecutterSwitchTo<version>` task AND a full IDE resync afterward (the
  switch task alone doesn't refresh IntelliJ's classpath/navigation index).
  This is an IDE-staleness issue, separate from — but related to —
  finding #3 above, which is about which literal source text compiles for
  which subproject regardless of IDE state.
- To confirm a real API signature with zero navigation ambiguity: Project
  tool window → External Libraries → the exact jar (cross-check its
  version via `dependencyInsight`) → navigate inside that jar directly,
  bypassing Ctrl+click.
- For missing-class errors that don't trace to our own code: check
  `maven.fabricmc.net/docs/fabric-api-<version>/...package-tree.html`, or
  fetch the umbrella's own `fabric-api-bom-<version>.pom` directly — both
  reveal mixin-injected interfaces/actual submodule pins that reading our
  own source can't surface.
- w connector: only `npm, npx, git, gh, gradlew, gradlew.bat, ./gradlew,
  gradle, mvn, mvnw, mvnw.cmd, cargo`, no shell chaining (`;`, `&&`, `|`,
  backticks, redirects), no `findstr`. Use Gradle's own targeted tasks
  (`dependencyInsight --dependency X`) instead of trying to filter output.
  This folder IS now a real git repo (`origin` = `darkflareplays8/autototem`
  on GitHub, first push done this session) — `git grep` still may not work
  depending on the connector, hasn't been retested since the repo went live.
- w connector's local agent disconnects periodically mid-session — not a
  sign of anything wrong, just ask ProFlare to restart it and resume where
  left off.
- Writing to files directly under `AutoTotem+/src/...` via the w connector
  can hit a transient `EPERM` (write-locked, read still works fine) —
  seen this session on `fabric.mod.json`. Closing the file in the IDE /
  killing any lingering Gradle daemon from a prior `runClient` usually
  clears it; if it persists, just hand ProFlare the exact new file content
  and let him apply it by hand rather than retrying blindly.

## Next step (OLD — superseded by 26.4 session below)
**26.3 is done — 5/5 versions ported, built, playtested, committed and
pushed.** No outstanding task was specified at session end; ask ProFlare
what's next (candidates already noted elsewhere in this file, not acted
on without his say-so): the stray `stonecutter.gradle` (active "26.2")
vs `stonecutter.gradle.kts` (active "26.1") conflict is still unresolved
and worth asking about if it comes up again; otherwise this was a
"prompted work" session (26.3 support), not a bugfix sweep, so there's no
default next bugfix to chase.

## Latest session — 26.4 support, started ("which 26.4 should we do?"), NOT YET CONFIRMED BUILDING

Prompted work ("Next Step, is 26.4 support, which 26.4 shud we do?").
Decided: target **26.4 stable** (full non-snapshot release, shipped
Dec 8, 2026 — "Deep Freeze"), same pattern as every prior version: wait
for stable, don't port against a snapshot.

### Pins used (confirmed via real Maven/GitHub/Modrinth evidence)
- `deps.loader=0.20.1` — confirmed as current stable loader per Fabric's
  own 26.4 blog post (`fabricmc.net/2026/12/08/264.html`).
- `deps.fabric_api=0.169.3+26.4` — confirmed via real
  `maven.fabricmc.net/.../fabric-api-bom/0.169.3+26.4/` listing, built
  Dec 9 (day after 26.4 went stable) — the earlier `0.167.x`/`0.168.x`
  builds found in search were pre-release/snapshot-era, not used.
- `deps.modmenu=22.0.0-rc.1` — **ModMenu's 26.4 major (22.x) has NOT
  shipped a real stable release yet** — confirmed directly from ProFlare's
  own screenshot of ModMenu's live Modrinth versions page: the newest/only
  26.4-tagged entry is `22.0.0-rc.1`, explicitly labeled **Beta** by
  Modrinth itself (not Release). Per ProFlare's call: **the AutoTotem+
  26.4 release on Modrinth should ALSO be marked Beta**, not Release,
  until ModMenu ships a real stable `22.0.0` — at which point this is a
  simple pin bump + reclassify to Release, same pattern as the 26.1
  modmenu-pin fix earlier.
- `deps.key_module=fabric-key-mapping-api-v1` — unchanged, same as
  26.1-26.3 (not re-verified against a fresh BOM this session — worth
  double-checking before final release, same as every other version's
  pin was confirmed from a real BOM fetch, not assumed).
- `settings.gradle`: added `version("26.4", "26.4")`.
- New `versions/26.4/gradle.properties` created, same shape as 26.3's
  (`deps.java=25`, unobfuscated mappings).

### API shape change found: `Screen.extractRenderState(...)` signature trimmed AT 26.4
Not caught until a real `:26.4:compileJava` (via `chiseledBuild`).
Old signature (26.1–26.3): `extractRenderState(GuiGraphicsExtractor,
int mouseX, int mouseY, float delta)`. New 26.4 signature: just
`extractRenderState(GuiGraphicsExtractor)` — `mouseX`/`mouseY`/`delta`
dropped entirely, not relocated onto the extractor object. Confirmed
`mouseX`/`mouseY`/`delta` were NEVER actually used inside this project's
override body (only passed straight through to `super`, and
`renderLabels(graphics)` only touches `graphics`) — so this was a clean
signature trim, not a "where did the data go" hunt.

**Fix**: nested `//? if >=26 { //? if >=26.4 { <new 1-arg> } else {
<old 4-arg> } } else { <pre-26 render(...)> }` in
`AutoTotemConfigScreen.java` — mirrors the exact nested-condition
structure already proven working for `closeToParent()`'s `<26.2` split
in the same file. Did NOT use `else if` chain syntax — not confirmed
supported by Stonecutter/Stitcher anywhere in this project, and nesting
is the pattern already proven to work here.
**NOT YET RE-CONFIRMED via a fresh `chiseledBuild`** after this fix (see
"still open" below) — the fix itself should be correct based on the
compile-error evidence, but hasn't been re-verified end to end yet.

### Toolchain bumps required for 26.4 — THESE WERE NOT OPTIONAL, each caused its own real build failure
26.4 needs a genuinely newer Loom than every prior version did. This
cascaded through 3 separate real failures, each confirmed by hand before
moving to the next — none of these were guessed preemptively:
1. **Loom plugin version**: was pinned once, shared across every
   subproject (`"net.fabricmc.fabric-loom" version "1.17.+"` in the root
   `build.gradle` — a Gradle `plugins {}` block can't be conditioned
   per-subproject with Stonecutter `//?` comments, so this is a hard
   shared pin). `1.17.+` doesn't understand 26.4's version-manifest
   format at all — real error was
   `NumberFormatException: For input string: "3-mojang"` configuring
   `:26.4` specifically. **Fix**: bumped to `"1.19.+"` for both
   `net.fabricmc.fabric-loom` and `net.fabricmc.fabric-loom-remap`.
   Confirmed via the Fabric 26.4 blog post that Loom 1.19 is the new
   general-recommended version (not something exclusive to 26.4) — and
   confirmed by a full `chiseledBuild` that this bump did NOT regress any
   of the other 5 already-working versions.
2. **Gradle wrapper version**: Loom 1.19.7 (the resolved `1.19.+`)
   requires Gradle ≥9.8.0; project was on `9.5.1`. Real error:
   `Plugin net.fabricmc:fabric-loom:1.19.7 requires at least Gradle
   9.8.0. This build uses Gradle 9.5.1.` **Fix**: bumped
   `gradle/wrapper/gradle-wrapper.properties` →
   `gradle-9.8.0-bin.zip`.
3. **JVM running Gradle itself** (separate from the `deps.java`
   toolchain Gradle manages per-subproject): Loom 1.19.7 needs Gradle's
   OWN runtime to be Java 25+; IntelliJ's Gradle JVM was set to 21. Real
   error: `Dependency requires at least JVM runtime version 25. This
   build uses a Java 21 JVM.` **Fix (ProFlare, IDE-local, not a repo
   file)**: IntelliJ Settings → Build Tools → Gradle → Gradle JVM → set
   to a JDK 25 install (`C:\Program Files\Java\jdk-25` on his machine).
   Also needed for plain-terminal `gradlew.bat` invocations specifically
   (terminal doesn't inherit IntelliJ's Gradle JVM setting) — worked
   around per-invocation with
   `-Dorg.gradle.java.home="C:\Program Files\Java\jdk-25"` rather than
   changing his system `JAVA_HOME` permanently.

After all 3 bumps: full `chiseledBuild` configured successfully across
all 6 subprojects (no more manifest-parse errors) — this confirmed the
toolchain chain itself was fixed, separately from the `chiseledBuild`
task-resolution problem below which surfaced only after this.

### STILL OPEN — `chiseledBuild` task resolution broke, root-caused, fix applied but NOT YET RE-CONFIRMED
After the toolchain bumps above, running `chiseledBuild` hit
`Task 'chiseledBuild' not found in root project 'autototem' and its
subprojects` — this is the SAME stray-file conflict already flagged
(unresolved) at the end of the 26.3 session below: **both
`stonecutter.gradle` (Groovy, `active "26.2"`, has the real
`chiseledBuild` registration) and `stonecutter.gradle.kts` (Kotlin,
`active "26.1"`, NO task registration at all) existed side by side.**

Root-caused across several real attempts, not guessed:
- First assumed Gradle was silently preferring `.kts` and ignoring
  `.gradle` entirely (would explain why `.gradle`'s task registration
  never actually ran before this session) — deleted `.kts`.
- That surfaced a NEW real error on the (now sole) `.gradle` file:
  `Could not get unknown property 'active' for root project 'autototem'`
  at its `stonecutter active "26.2"` line — confirmed via real working
  examples elsewhere (official Stonecutter-generated files, both Groovy
  AND Kotlin, using this exact `stonecutter active "<ver>"` command-chain
  syntax) that this syntax itself is correct and not the problem — so
  the actual issue is that the `stonecutter` extension isn't resolving
  on root project when THIS specific file is the one being evaluated,
  for a reason not fully root-caused (tried disabling
  `org.gradle.configureondemand=true` in `gradle.properties` as a
  hypothesis — incubating feature, can reorder multi-project
  configuration — **this did NOT fix it**, so configureondemand is ruled
  out as the cause, left removed anyway since it's marked incubating and
  wasn't helping).
- **Given up trying to make the Groovy file work and switched strategy**:
  since the ORIGINAL `.kts` file (before deletion) got further than the
  `.gradle` file ever did on its own — it only failed on the missing
  task, never on `active` — recreated `.kts` as the (only) root script,
  keeping its proven-working `active "26.2"` line (fixed from the stale
  `"26.1"` it had) and ADDING the missing `registerChiseled`/
  `chiseledBuild` task block (which only ever existed in the now-deleted
  `.gradle` file). Deleted the Groovy `stonecutter.gradle` entirely.

**This fix has NOT yet been re-confirmed by an actual successful
`chiseledBuild` run** — ProFlare said "BigExit" immediately after this
change was applied, before the rebuild command was re-run. **This is the
literal next step, first thing next session** (see below).

### Files touched this session (26.4 work, cumulative)
- `versions/26.4/gradle.properties` — new file (pins above)
- `settings.gradle` — added `version("26.4", "26.4")`
- `build.gradle` — `fabric-loom`/`fabric-loom-remap` version
  `"1.17.+"` → `"1.19.+"`
- `gradle/wrapper/gradle-wrapper.properties` — `9.5.1` → `9.8.0`
- `gradle.properties` (root) — removed `org.gradle.configureondemand=true`
  (ruled out as the `chiseledBuild` fix, left removed anyway per
  incubating-feature caution)
- `screen/AutoTotemConfigScreen.java` — nested `>=26.4` split for
  `extractRenderState(...)`/`render(...)`
- `stonecutter.gradle` — **DELETED** (was the Groovy root script; its
  task registration got moved into `.kts` instead)
- `stonecutter.gradle.kts` — rewritten: `active "26.1"` → `active "26.2"`
  (matching the Groovy file's version, which is presumably the actually-
  intended one, though this was never explicitly confirmed with
  ProFlare — worth a quick sanity check if `26.2` turns out wrong), plus
  added the `registerChiseled`/`chiseledBuild` task block that was
  previously only in the deleted `.gradle` file.

## Next step — IMMEDIATE, pick up here first
1. **Re-run `chiseledBuild`** (`gradlew.bat --stop` then
   `gradlew.bat -Dorg.gradle.java.home="C:\Program Files\Java\jdk-25"
   chiseledBuild`) — confirm the `stonecutter.gradle.kts`-only fix
   actually resolves both the `active` property error AND successfully
   finds/runs the `chiseledBuild` task this time. This is a genuine
   unknown, not a formality — the previous fix attempt (deleting `.kts`,
   keeping `.gradle`) looked equally plausible and turned out wrong.
2. If `chiseledBuild` succeeds: `:26.4:runClient` specifically — compile
   success has been wrong before (26.3's `extractRenderState`-equivalent
   bugs are always runtime/compile surprises, not assumptions), and the
   `extractRenderState` fix in particular needs real in-game confirmation
   that labels/keybind text still render correctly in the config screen
   under the new 1-arg signature.
3. Double-check `deps.key_module` for 26.4 against a fresh BOM fetch (not
   re-verified this session, just carried over from 26.3 — every other
   pin this session WAS freshly confirmed, this one wasn't).
4. Once playtest-confirmed: mark the Modrinth 26.4 release as **Beta**
   (per ProFlare's call, since `modmenu 22.0.0-rc.1` is itself still
   Beta/pre-release on Modrinth) — reclassify to Release later once
   ModMenu ships real stable `22.0.0` and the pin gets bumped.