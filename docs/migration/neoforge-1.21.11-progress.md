# NeoForge 1.21.11 migration status

Updated 2026-11-28. The migration is **not fully verified**. Compilation is not a gameplay acceptance result.

## Baseline and scope

- Original behavior: Git base 3448cb8 (Fabric 1.21.4).
- Target: Minecraft 1.21.11, NeoForge 21.11.48, Java 25, Windows x64.
- Preserve native login before any loading/game window is created, before protected initialization, and preserve original UI/module behavior.
- User explicitly waived automatic switching to protocol 1.20.6. Existing Codexus relay plugins remain.
- No server deployment, obfuscated release, commit or push is part of this verification batch.

## Actually observed

- The packaged full JAR was loaded from an isolated mods directory through FML's normal Client entrypoint (development Minecraft/NeoForge libraries remained on the launcher classpath). Native login appeared alone before the new game window. At 07:44:36 it blocked in AuthenticationBootstrap; authentication completed at 07:44:49, then FML started its ImmediateWindowProvider. Southside initialized once and reached the main menu at 07:45:20. Times are November 28, 2026, Asia/Shanghai.
- Native login and the game reuse the same authenticated JNI/session object across FML's early and transforming loaders. The packaged main menu displayed fonts, translucent buttons, sun and island. No GL_INVALID_OPERATION was recorded in this bounded main-menu run. This does not verify the prior world-rendering error scenario.
- The main menu visibly leaked ArrayList and the HUD's bottom-right Player label. This was traced to the migrated Render2DEvent position and corrected below; the desktop-control interruption occurred before restarting that correction.
- Main menu Chinese/English text, translucent buttons and additive sun display were visually checked.
- Menu island alternating dark/normal frames was reproduced. Synchronizing the active texture cache in GlStateBackup fixed it; the user confirmed the island no longer flickers.
- Existing development logs show a local-world join. This does not verify all modules.
- The previous runtime emitted GL_INVALID_OPERATION (uniform is a matrix) repeatedly while in a world. The later source corrections below have not yet been exercised in that same scenario.

## Corrections in this batch

- Startup: register the official GraphicsBootstrapper service, which blocks before ImmediateWindowProvider initialization. The separate bootstrap source set owns the native connection and a shutdown hook; development loads it as a small early-service JAR, while the full release contains it in the same distribution JAR. ClientRuntimeLocator exposes only the game portion to the transforming loader. Game initialization checks and reuses the existing native session instead of opening another login window. Native capabilities remain enforced; canceled/failed login throws before window creation and releases its connection (cancel-path code inspected, not manually exercised).
- HUD event scope/order: the original 1.21.4 GameRenderer bytecode places the second RenderSystem.clear inside the world-HUD branch, after vanilla HUD and before screen rendering. Replace the unconditional end-of-GUI Render2DEvent with a wrapper around Gui.render; preserve the existing world/render-ready conditions and explicit GUI strata. This removes ArrayList/Player and other world HUD consumers from title/NEL/server-list screens without disabling HUD in gameplay. Compiled, but its final visual check is pending restart.

- GL state: synchronize active texture on capture; synchronize blend, color mask and scissor changes; preserve the depth function. Reset the GPU encoder's cached shader program when beginning a pass after possible raw rendering. Repeated custom-uniform binds retain the caller's previous program.
- BrokenClouds: replace the approximate frozen-column mesh with the original 12-block rows, 48-block subdivisions, far-plane-derived radius/stretch and original cloud resource column colors. Use the current cloud fog shader and cloud output target.
- Menu island: preserve preloading completion notifications and server setup when skipping initial chunks. If disconnected before a play connection exists, request temporary-server shutdown before Minecraft waits for it. Publish island state across client/server threads.
- Disconnect: hook the actual three-argument NeoForge implementation so all callers trigger skin cleanup and the original disconnect event once.
- HUD: route the existing status-bar layout through NeoForge's active health layer and suppress duplicate vanilla armor/food/air draws. The old aggregate health wrapper is not called by NeoForge's HUD layer manager.
- Modern progress overlay: use the shared synchronous NanoVG capture path, preserving coordinates while supporting sampler isolation and deferred composition.
- Packaging: give the classified NanoVG native library its explicit module identity. Package inspection confirmed 18 nested libraries with 18 distinct identifiers and both Java/native NanoVG artifacts.

## Still required

- Restart to load the HUD-event correction; verify no ArrayList/Player on menus, and HUD remains visible in worlds with correct screen layering. Then verify world rendering produces no shader/GL errors; check health/armor/food/air and experience.
- Verify BrokenClouds visually at multiple distances, toggling it, resource reload and world switching. Shader/geometry source and compilation are checked; visual equivalence is not yet established.
- Verify entering/leaving the menu island and closing during loading, including temporary-world cleanup.
- Finish actual NEL/ClickGUI/input, skins, IRC and gameplay/module coverage. No renewed visual checks after the user interrupted desktop control with Escape.
- Complete packaged-JAR validation with a clean production launcher dependency set. The full JAR, native extraction and nested NanoVG loading have run through the normal Client entrypoint; the verification still used available development Minecraft/NeoForge launcher libraries. Verify the development early-bootstrap path separately as well.
- Migrate and validate the cloud-runtime split and obfuscation release tools, which still contain Fabric metadata assumptions. Do not treat the current normal JAR as a verified cloud/obfuscated release.

## Verification records

Local staging logs are under F:/SouthsideNeoForge. build4.log verifies the first packaging changes; build5.log verifies shader/HUD/progress changes before the final GL-state cleanup. The final batch is checked again in build6.log.

The compiled declaration audit covers 118 Mixins. Its six known unmatched declarations are inherited Screen event methods (five) and the injected culling-frustum field (one); these are not evidence of six runtime failures. Required injections remain enabled.

Startup/HUD follow-up: build8.log compiled and packaged the early authentication changes; auth-order-visible.log records the real packaged startup and native-to-game handoff. The verification directory is F:/SouthsideNeoForge/auth-order-run. build9.log passed after the world-HUD event-scope fix and locator rename. The already-running verification client (PID 14544 at verification time) predates build9; the original development client PID 24380 was preserved. User Escape stopped desktop control before restarting build9, so no claim of visual verification is made for that correction.

## Global overlays and input follow-up (November 28)

- Notifications and ClickGUI closing animation use OneConfig RenderEvent.POST, a different event from the world-only Render2DEvent. The port still dispatched POST after GameRenderer.render returned, after NanoVgGuiLayers.end and GuiRenderer.render/reset. Their NanoVG calls therefore bypassed the stencil-backed GUI capture/composition path. Move POST to the final GUI-extraction point, after screens/toasts and before GuiRenderer submits the frame. Remove the former POST dispatch to keep one notification/fade update per rendered GUI frame. PRE, notification durations, settings, and the original Notification.show eligibility check are unchanged.
- Remove the newly duplicated MixinMultiLineEditBox. Both it and the original MixinEditBoxWidget targeted MultiLineEditBox, supplied commitText, and registered focus/caret callbacks. The original handler already uses the editor's getLineAtCursor/getLineView and respects active/visible state; retain that handler. The duplicate selected the first matching wrapped line with inclusive endpoints, potentially overwriting the caret area at a soft-wrap boundary.
- build10.log: BUILD SUCCESSFUL (55 tasks). The full JAR from build10 was started from the isolated mods directory using the existing FML launcher arguments. overlay-launch.log shows native authentication, loader startup, client initialization, and resource loading completed without ERROR/GL_INVALID_OPERATION at the time of inspection. Desktop control was stopped by the user's physical Escape key before a notification screenshot could be captured. Notification appearance, fade-out appearance and multi-line IME behavior are therefore pending visual verification.

## World-marker layering follow-up (November 28)

- Compare NameTags and ESP2D against 3448cb8 and the original GameRenderer bytecode. The old shared Render2DEvent runs after vanilla HUD; the deferred NanoVG port turns each callback into an explicitly later GUI stratum, so using that same pass for world markers lets them cover both vanilla and client HUD.
- Add RenderWorldOverlayEvent before Gui.render and put a stratum boundary between world markers and HUD. Move NameTags, ESP2D, ItemTag, Detector, BedShow, IronESP labels, TNTips and Trajectories landing labels to this pass. Preserve their styles, projection math, scales and filtering. Keep fixed client HUD in the existing post-vanilla Render2DEvent and notifications/ClickGUI fade in RenderEvent.POST. EventBus dispatches by exact event class, so each handler runs once and fixed HUD is not invoked by the earlier event.
- Verify build-hud-layers.log reports BUILD SUCCESSFUL (55 tasks). Inspect the packaged JAR bytecode to confirm world markers, a stratum boundary, vanilla HUD, another boundary, and client HUD execute in that order. The declaration audit still reports the same six known unmatched declarations across 117 Mixins, with no newly unmatched target. In-game overlap, zoom/scaling, and screen transitions still require visual verification after restarting with this JAR.

## NoteBot transport and concurrent tuning (November 28)

- The development runtime log repeatedly reaches song loading and note mapping, then reports an interaction timeout about five seconds later. The local 1.21.11 Connection.doSendPacket implementation uses Channel.write/writeAndFlush(Object, ChannelPromise) with voidPromise for sends without a callback. The migrated NoteBot mixin only observed the one-argument overloads, so normal interaction writes never cleared pendingWrites; normal movement writes were also invisible to pose tracking.
- Observe both promise overloads as well as the original overloads. While NoteBot is tracking, use promise.unvoid() to obtain an observable completion while retaining Netty's error propagation. Keep server acknowledgement and actual pitch checks distinct from successful transport writes.
- Add the English Tune Blocks Per Tick setting (1-32, default 1), visible with Auto Tune enabled and Look At Note Blocks disabled. Track each outstanding block's expected pitch, sequence, acknowledgement, state update and timeout separately. Bound both requests per tick and simultaneous outstanding blocks; require confirmation before incrementing the same block again. Turning rotation back on drains existing requests before serial tuning resumes. Consume completed responses in the tick handler even while interaction is paused by an open screen, and distinguish write timeouts from missing server confirmation in logs.
- build-notebot-transport.log reports BUILD SUCCESSFUL (55 tasks). Inspect the packaged hook for all four channel-write targets, and the packaged module for the new setting and per-block request state. The existing declaration audit remains at 117 Mixins and the same six known unmatched declarations. Live server tuning/playback and the visible setting have not been verified with the new JAR yet.
