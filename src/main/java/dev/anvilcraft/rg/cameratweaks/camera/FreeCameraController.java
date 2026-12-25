package dev.anvilcraft.rg.cameratweaks.camera;

import dev.anvilcraft.rg.api.client.hud.RGClientNotifier;
import dev.anvilcraft.rg.cameratweaks.CameraTweaksClientRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;

/**
 * Decoupled free-flying camera (Freecam) controller with smooth interpolation,
 * configurable speed, optional player-input forwarding, and clean restoration.
 */
public final class FreeCameraController {
    private static final FreeCameraController INSTANCE = new FreeCameraController();

    private boolean active = false;
    private Vec3 prevPos = Vec3.ZERO;
    private Vec3 pos = Vec3.ZERO;
    private float yaw = 0.0F;
    private float pitch = 0.0F;
    private float savedPlayerYaw = 0.0F;
    private float savedPlayerPitch = 0.0F;
    private boolean initialized = false;

    private FreeCameraController() {
    }

    public static FreeCameraController getInstance() {
        return INSTANCE;
    }

    public void init() {
        if (this.initialized) return;
        this.initialized = true;
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onMovementInput);
        NeoForge.EVENT_BUS.addListener(this::onLoggingOut);
    }

    public boolean isActive() {
        return this.active;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public Vec3 getPosition() {
        return this.pos;
    }

    public Vec3 getInterpolatedPos(float partialTick) {
        return new Vec3(
            Mth.lerp(partialTick, this.prevPos.x, this.pos.x),
            Mth.lerp(partialTick, this.prevPos.y, this.pos.y),
            Mth.lerp(partialTick, this.prevPos.z, this.pos.z)
        );
    }

    public void toggle() {
        CameraTweaksClientRules.freeCamera = !CameraTweaksClientRules.freeCamera;
        if (CameraTweaksClientRules.freeCamera) {
            this.enable();
        } else {
            this.disable();
        }
        RGClientNotifier.notifyToggle("Freecam", this.active);
    }

    public void enable() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            CameraTweaksClientRules.freeCamera = false;
            return;
        }
        this.pos = player.getEyePosition();
        this.prevPos = this.pos;
        this.yaw = player.getYRot();
        this.pitch = player.getXRot();
        this.savedPlayerYaw = this.yaw;
        this.savedPlayerPitch = this.pitch;
        this.active = true;
    }

    public void disable() {
        if (!this.active) return;
        this.active = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !CameraTweaksClientRules.freeCameraPlayerInputs) {
            mc.player.setYRot(this.savedPlayerYaw);
            mc.player.setXRot(this.savedPlayerPitch);
        }
    }

    private void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            if (this.active) {
                this.active = false;
                CameraTweaksClientRules.freeCamera = false;
            }
            return;
        }

        // Sync rule toggled from GUI
        if (CameraTweaksClientRules.freeCamera && !this.active) {
            this.enable();
        } else if (!CameraTweaksClientRules.freeCamera && this.active) {
            this.disable();
        }
        if (!this.active) return;

        this.prevPos = this.pos;
        if (!CameraTweaksClientRules.freeCameraPlayerInputs) {
            // Transfer mouse delta from player rotation into freecam yaw/pitch and lock player rotation
            float dYaw = player.getYRot() - this.savedPlayerYaw;
            float dPitch = player.getXRot() - this.savedPlayerPitch;
            this.yaw += dYaw;
            this.pitch = Math.clamp(this.pitch + dPitch, -90.0F, 90.0F);
            player.setYRot(this.savedPlayerYaw);
            player.setXRot(this.savedPlayerPitch);
            player.yRotO = this.savedPlayerYaw;
            player.xRotO = this.savedPlayerPitch;

            double forward = (mc.options.keyUp.isDown() ? 1.0 : 0.0) - (mc.options.keyDown.isDown() ? 1.0 : 0.0);
            double strafe = (mc.options.keyLeft.isDown() ? 1.0 : 0.0) - (mc.options.keyRight.isDown() ? 1.0 : 0.0);
            double vertical = (mc.options.keyJump.isDown() ? 1.0 : 0.0) - (mc.options.keyShift.isDown() ? 1.0 : 0.0);
            double speed = CameraTweaksClientRules.freeCameraSpeed * (mc.options.keySprint.isDown() ? 2.2 : 1.0);

            if (forward != 0.0 || strafe != 0.0 || vertical != 0.0) {
                float radYaw = this.yaw * Mth.DEG_TO_RAD;
                double sin = Math.sin(radYaw);
                double cos = Math.cos(radYaw);
                double dx = (-sin * forward + cos * strafe) * speed;
                double dz = (cos * forward + sin * strafe) * speed;
                double dy = vertical * speed;
                this.pos = this.pos.add(dx, dy, dz);
            }
        }
    }

    private void onMovementInput(@NotNull MovementInputUpdateEvent event) {
        if (this.active && !CameraTweaksClientRules.freeCameraPlayerInputs) {
            event.getInput().keyPresses = Input.EMPTY;
        }
    }

    private void onLoggingOut(@NotNull ClientPlayerNetworkEvent.LoggingOut event) {
        this.active = false;
        CameraTweaksClientRules.freeCamera = false;
    }
}
