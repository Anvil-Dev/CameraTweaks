package dev.anvilcraft.rg.cameratweaks.preview;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Tooltip data component holding items for visual Shulker Box / Bundle grid display.
 */
public record ContainerTooltipComponent(@NotNull List<ItemStack> items, int columns) implements TooltipComponent {
}
