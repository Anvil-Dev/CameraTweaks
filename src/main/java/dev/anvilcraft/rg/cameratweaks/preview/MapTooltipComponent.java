package dev.anvilcraft.rg.cameratweaks.preview;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.level.saveddata.maps.MapId;
import org.jetbrains.annotations.NotNull;

/**
 * Tooltip data component carrying a filled map's {@link MapId} for visual map preview.
 */
public record MapTooltipComponent(@NotNull MapId mapId) implements TooltipComponent {
}
