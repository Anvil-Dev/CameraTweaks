package dev.anvilcraft.rg.cameratweaks.mixin;

import dev.anvilcraft.rg.cameratweaks.camera.FreeCameraController;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "update", at = @At("TAIL"))
    private void cameraTweaks$applyFreeCamera(DeltaTracker deltaTracker, CallbackInfo ci) {
        FreeCameraController fc = FreeCameraController.getInstance();
        if (fc.isActive()) {
            float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
            Vec3 pos = fc.getInterpolatedPos(partialTick);
            this.setPosition(pos.x, pos.y, pos.z);
            this.setRotation(fc.getYaw(), fc.getPitch());
        }
    }

    @Inject(method = "isDetached", at = @At("HEAD"), cancellable = true)
    private void cameraTweaks$detachedInFreeCam(CallbackInfoReturnable<Boolean> cir) {
        if (FreeCameraController.getInstance().isActive()) {
            cir.setReturnValue(true);
        }
    }
}
