package dev.anvilcraft.rg.cameratweaks.mixin;

import dev.anvilcraft.rg.cameratweaks.preview.TooltipPreviewHandler;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

/**
 * Attaches CameraTweaks visual tooltip previews (Shulker Box, Bundle, Filled Map) to
 * {@link Tooltip#createForItem(List, Component, ItemStack)} used by MC 26.4.1 {@code SlotWidget}s,
 * which bypass {@code RenderTooltipEvent.GatherComponents}.
 */
@Mixin(Tooltip.class)
public abstract class TooltipMixin {
    @Inject(
        method = "createForItem(Ljava/util/List;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void cameraTweaks$attachCustomTooltip(
        List<Component> lines,
        @Nullable Component narration,
        ItemStack item,
        CallbackInfoReturnable<Tooltip> cir
    ) {
        Optional<TooltipComponent> custom = TooltipPreviewHandler.resolveCustomTooltipComponent(item);
        if (custom.isPresent()) {
            cir.setReturnValue(Tooltip.createForItem(lines, narration, item, custom));
        }
    }
}
