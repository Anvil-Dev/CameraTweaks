package dev.anvilcraft.rg.cameratweaks.preview;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.NotNull;

/**
 * Renders a 64x64 filled map preview inside item tooltips.
 */
public final class ClientMapTooltipComponent implements ClientTooltipComponent {
    private static final int SIZE = 64;
    private static final int PADDING = 4;

    private final MapId mapId;

    public ClientMapTooltipComponent(@NotNull MapTooltipComponent data) {
        this.mapId = data.mapId();
    }

    @Override
    public int getHeight(@NotNull Font font) {
        return SIZE + PADDING * 2 + 2;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        return SIZE + PADDING * 2;
    }

    @Override
    public void extractImage(@NotNull Font font, int x, int y, int width, int height, @NotNull GuiGraphicsExtractor graphics) {
        int box = SIZE + PADDING * 2;
        graphics.fill(x, y, x + box, y + box, 0xFFD6C29C);
        graphics.fill(x + 1, y + 1, x + box - 1, y + box - 1, 0xFF8C7355);

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        MapItemSavedData data = MapItem.getSavedData(this.mapId, mc.level);
        if (data == null || data.colors == null) return;

        int ox = x + PADDING;
        int oy = y + PADDING;
        for (int py = 0; py < SIZE; py++) {
            int mapY = py * 2;
            for (int px = 0; px < SIZE; px++) {
                int mapX = px * 2;
                byte packed = data.colors[mapX + mapY * 128];
                int argb = MapColor.getColorFromPackedId(packed);
                if (argb != 0) {
                    graphics.fill(ox + px, oy + py, ox + px + 1, oy + py + 1, argb);
                }
            }
        }
    }
}
