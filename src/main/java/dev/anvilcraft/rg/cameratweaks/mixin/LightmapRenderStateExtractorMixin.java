package dev.anvilcraft.rg.cameratweaks.mixin;

import dev.anvilcraft.rg.cameratweaks.CameraTweaksClientRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies unclamped fullbright gamma override and darkness lightmap suppression
 * directly to {@link LightmapRenderState} without mutating {@code mc.options.gamma()}.
 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapRenderStateExtractorMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extract", at = @At("RETURN"))
    private void cameraTweaks$overrideLightmap(LightmapRenderState renderState, float partialTicks, CallbackInfo ci) {
        if (!renderState.needsUpdate) {
            return;
        }
        if (CameraTweaksClientRules.gammaOverride) {
            renderState.brightness = (float) CameraTweaksClientRules.gammaOverrideValue;
            Vector3fc ambient = renderState.ambientColor;
            if (ambient.x() < 0.04F || ambient.y() < 0.04F || ambient.z() < 0.04F) {
                renderState.ambientColor = new Vector3f(
                    Math.max(ambient.x(), 0.04F),
                    Math.max(ambient.y(), 0.04F),
                    Math.max(ambient.z(), 0.04F)
                );
            }
            if (CameraTweaksClientRules.darknessVisibility) {
                renderState.darknessEffectScale = 0.0F;
            }
        } else if (CameraTweaksClientRules.darknessVisibility) {
            renderState.darknessEffectScale = 0.0F;
            if (this.minecraft != null && this.minecraft.options != null) {
                renderState.brightness = this.minecraft.options.gamma().get().floatValue();
            }
        }
    }
}
