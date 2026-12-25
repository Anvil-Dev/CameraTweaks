package dev.anvilcraft.rg.cameratweaks.camera;

import dev.anvilcraft.rg.api.client.hud.RGClientNotifier;
import dev.anvilcraft.rg.cameratweaks.CameraTweaksClientRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;

/**
 * Handles smooth zoom FOV + scroll adjustment, decoupled Elytra camera,
 * Aim Lock, Snap Aim (45°/90°/cardinal), and quick Spectator Teleport.
 */
public final class ZoomAndAimController {
    private static final ZoomAndAimController INSTANCE = new ZoomAndAimController();

    private boolean zoomHeld = false;
    private float currentZoomFov = 70.0F;
    private float lockedYaw = 0.0F;
    private float lockedPitch = 0.0F;
    private boolean aimLockCaptured = false;
    private float elytraCamYawOffset = 0.0F;
    private float elytraCamPitchOffset = 0.0F;
    private boolean initialized = false;

    private ZoomAndAimController() {
    }

    public static ZoomAndAimController getInstance() {
        return INSTANCE;
    }

    public void init() {
        if (this.initialized) return;
        this.initialized = true;
        NeoForge.EVENT_BUS.addListener(this::onComputeFov);
        NeoForge.EVENT_BUS.addListener(this::onComputeCameraAngles);
        NeoForge.EVENT_BUS.addListener(this::onMouseScroll);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    public void setZoomHeld(boolean held) {
        this.zoomHeld = held;
    }

    public boolean isZoomActive() {
        return this.zoomHeld || CameraTweaksClientRules.zoom;
    }

    public void spectatorTeleportToCrosshair() {
        if (!CameraTweaksClientRules.spectatorTeleport) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || !player.isSpectator() || player.connection == null) return;
        HitResult hit = player.pick(128.0, 0.0F, false);
        if (hit instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            Vec3 loc = bhr.getLocation();
            player.connection.sendCommand(String.format("tp @s %.2f %.2f %.2f", loc.x, loc.y + 1.0, loc.z));
            RGClientNotifier.actionBar(String.format("Spectator TP -> %.1f, %.1f, %.1f", loc.x, loc.y + 1.0, loc.z));
        }
    }

    private void onComputeFov(@NotNull ViewportEvent.ComputeFov event) {
        float baseFov = event.getFOV();
        float target = isZoomActive() ? (float) CameraTweaksClientRules.zoomFov : baseFov;
        this.currentZoomFov = Mth.lerp(0.28F, this.currentZoomFov, target);
        if (isZoomActive() || Math.abs(this.currentZoomFov - baseFov) > 0.2F) {
            event.setFOV(this.currentZoomFov);
        } else {
            this.currentZoomFov = baseFov;
        }
    }

    private void onMouseScroll(@NotNull InputEvent.MouseScrollingEvent event) {
        if (!isZoomActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null && mc.gui.screen() != null) return;
        double delta = event.getScrollDeltaY();
        if (delta == 0) return;
        CameraTweaksClientRules.zoomFov = Math.clamp(CameraTweaksClientRules.zoomFov - delta * 2.5, 5.0, 70.0);
        RGClientNotifier.actionBar(String.format("Zoom FOV: %.1f", CameraTweaksClientRules.zoomFov));
        event.setCanceled(true);
    }

    private void onComputeCameraAngles(@NotNull ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        if (FreeCameraController.getInstance().isActive()) {
            event.setYaw(FreeCameraController.getInstance().getYaw());
            event.setPitch(FreeCameraController.getInstance().getPitch());
            return;
        }

        if (CameraTweaksClientRules.elytraCamera && player.isFallFlying()) {
            event.setYaw(event.getYaw() + this.elytraCamYawOffset);
            event.setPitch(Math.clamp(event.getPitch() + this.elytraCamPitchOffset, -90.0F, 90.0F));
        } else {
            this.elytraCamYawOffset = 0.0F;
            this.elytraCamPitchOffset = 0.0F;
        }
    }

    private void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || FreeCameraController.getInstance().isActive()) {
            this.aimLockCaptured = false;
            return;
        }

        if (CameraTweaksClientRules.aimLock) {
            if (!this.aimLockCaptured) {
                this.lockedYaw = player.getYRot();
                this.lockedPitch = player.getXRot();
                this.aimLockCaptured = true;
            } else {
                player.setYRot(this.lockedYaw);
                player.setXRot(this.lockedPitch);
            }
            return;
        }
        this.aimLockCaptured = false;

        if (CameraTweaksClientRules.snapAim || CameraTweaksClientRules.snapAimLock) {
            float step = Math.max(1.0F, CameraTweaksClientRules.snapAimStep);
            float snappedYaw = Math.round(player.getYRot() / step) * step;
            float snappedPitch = Math.round(player.getXRot() / step) * step;
            player.setYRot(snappedYaw);
            player.setXRot(Math.clamp(snappedPitch, -90.0F, 90.0F));
        }
    }
}
