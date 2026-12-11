# Minecraft 26.1.2 runtime port

This is an unfinished, unofficial compatibility port of Create: Steam 'n' Rails by The Railways Team. Original source and attribution links are in the repository's LICENSE.md; upstream license terms remain in LICENSE.

Use Java 25 and the wrapper in this directory. JAVA21_HOME must point to an installed Java 21 runtime for the asset helper. Supply Create Adapted with `-PcreateAdaptedJar=<create-adapted.jar>` and its matching Registrate, Catnip, Flywheel and Ponder dependencies in the ignored `.local-deps` directory. The current compile checks also use matching JEI and Simple Voice Chat dependencies; these integrations remain optional at runtime.

The runtime target is Minecraft 26.1.2 with NeoForge 26.1.2.122. Full builds and the focused checks pass. Dedicated-server creation and reopening pass with zero recipe/loot parse errors and zero empty-ingredient warnings. The isolated client reaches a singleplayer world and renders a disposable fixture containing Railways blocks and a conductor entity. Train assembly, movement, multiplayer gameplay and optional integrations remain unverified; this is an experimental build.

## Runtime sources and resources

`runtime-sources.gradle` prepares the game sources while excluding legacy data-generation tooling. It removes build-time model, blockstate, recipe and loot generation callbacks from registry builders. Legacy terrain `addLayer` callbacks are also omitted: the native renderer selects chunk layers from quad material transparency. Runtime block and item model factories use native model events, and block entity renderers use native render-state provider registration. Runtime properties, registrations and behavior callbacks remain included. Original generator sources remain in the repository for later migration. The processed sources retain source line numbers to support compiler diagnostics.

`resource-migration.gradle` packages the checked-in upstream resources, including `common/src/generated/resources`. It migrates datapack paths, ingredients, fluid units, component-aware paint ingredients and common-tag namespaces, and creates modern inventory item definitions. These resource tasks do not establish that all resources load in-game.

## Checks

- `verifyCorePort`: executes isolated tests of the production handcar synchronization codec, typed NBT/UUID/position compatibility, authoritative interaction fallback, frozen vertex replay, track slope geometry, fluent buffer transform order and pivots, and verified moving-container factory bytecode branches.
- `verifyNativeModels`: compiles the native casing-model and partial-model cache integration against current Minecraft and Flywheel APIs.
- `verifyNativeUi`: compiles the current input-event and isolated bogey-preview rendering integration.
- `verifyModelRegistration`: compiles the native block/item model registration adapters.
- `verifyBlockEntityBridge`: compiles the native block entity geometry extraction and deferred submission bridge.
- `processResources`: generates the migrated resources without requiring the unfinished runtime classes to compile.

These checks verify portions of the migration. They do not substitute for a successful full build, dedicated-server startup, client loading or gameplay tests. An experimental JAR is produced in the build output. Startup and fixture rendering are smoke checks, not proof that every gameplay feature works.

## Native runtime adaptations

Train synchronization uses the current AddTrain/RemoveTrain payloads and the registry-aware train stream codec. Custom packet buffers carry the active connection or server registry access. Paint pitcher transfers use transactional item exchange, preserving colour and whole-level fluid amounts. Item metadata uses data components with explicit writes after mutation.

Vent, crossing, buffer and tilted track models use native block model parts; fuel tanks use native connected texture remapping and internal-face culling. Headstock models and worn cap rendering have native implementations. Broad visual verification and interactive gameplay checks remain necessary; the fixture covers only a subset of renderers.

The old manual developer debug renderer injection was retired. Its enabled-renderer set was empty, and its render entry point has been replaced by the game's native debug gizmo pipeline. This does not remove gameplay rendering.

## Runtime smoke checks

The test client uses a separate game directory and a disposable copy of the test world. An optional `-PportQuickPlayWorld=<test-world-folder>` selects that local world. The fixture is local test data and is not packaged. It places a fuel tank, semaphore, track coupler, bogeys and a folding door, and spawns a conductor. No live server changes are part of these checks.

Create Adapted still emits its upstream `@OnlyIn` warning. The isolated client also reports an unavailable optional Linux speech library; graphical world loading proceeds. Complete train gameplay, conductor possession, cap variants, reloads, optional JEI/voice chat integration and multiplayer require further verification.
