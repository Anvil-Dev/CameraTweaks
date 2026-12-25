# CameraTweaks

Tweakeroo **Camera, Freecam, Aim, Vision & Preview** port for Minecraft **26.4.1** / NeoForge **26.4.1.5-beta**, built on **RollingGate 1.2.0** and **AnvilLib 2.0.1** with only **1 minimal Mixin** (`CameraMixin` for Freecam position/detached state).

## Features
- **Camera & Aim**: Decoupled `freeCamera` (with speed + `freeCameraPlayerInputs` + `MovementInputUpdateEvent` input decoupling), smooth `zoom` + scroll FOV adjustment, `elytraCamera`, `aimLock`, `snapAim` / `snapAimLock` (15°/30°/45°/90°), `f3Cursor` axis crosshair, `spectatorTeleport`.
- **Vision & Render Overrides**: `gammaOverride` (with clean original-gamma restore), `lavaVisibility` / `waterVisibility` / `darknessVisibility` via `ViewportEvent.RenderFog`, `renderInvisibleEntities`, `renderLimitEntities`, and `selectiveBlocksRendering` (persistent block list via `RGClientProfileStore` + 3D highlight via `RGWorldRenderHelper`).
- **Container & Item Previews**: Visual tooltip grids for Shulker Boxes (`shulkerBoxDisplay`) and Bundles (`bundleDisplay`), 64x64 `mapPreview` tooltip renderer, plus `inventoryPreview` and `playerInventoryPeek` HUD overlays.

## Default Hotkeys
- `C` (hold): Zoom (scroll to adjust FOV)
- `V`: Toggle Freecam
- `X + C`: Open CameraTweaks Config (`RGConfigScreen`)
- `X + G`: Toggle Gamma Override
- `X + P`: Toggle Inventory Preview HUD
- `X + I`: Toggle Player Inventory Peek HUD
- `X + T`: Spectator Teleport to crosshair
