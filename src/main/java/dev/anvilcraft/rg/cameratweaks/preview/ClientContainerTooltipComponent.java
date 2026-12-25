package dev.anvilcraft.rg.cameratweaks.preview;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Renders a 9-column visual item grid inside tooltips for Shulker Boxes and Bundles.
 */
public final class ClientContainerTooltipComponent implements ClientTooltipComponent {
    private static final int SLOT_SIZE = 18;
    private static final int PADDING = 4;

    private final List<ItemStack> items;
    private final int columns;
    private final int rows;

    public ClientContainerTooltipComponent(@NotNull ContainerTooltipComponent data) {
        this.items = data.items();
        this.columns = Math.max(1, data.columns());
        this.rows = Math.max(1, (this.items.size() + this.columns - 1) / this.columns);
    }

    @Override
    public int getHeight(@NotNull Font font) {
        return this.rows * SLOT_SIZE + PADDING * 2 + 2;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        return this.columns * SLOT_SIZE + PADDING * 2;
    }

    @Override
    public void extractImage(@NotNull Font font, int x, int y, int width, int height, @NotNull GuiGraphicsExtractor graphics) {
        int boxW = this.columns * SLOT_SIZE + PADDING * 2;
        int boxH = this.rows * SLOT_SIZE + PADDING * 2;
        graphics.fill(x, y, x + boxW, y + boxH, 0xEE18202D);
        graphics.fill(x, y, x + boxW, y + 1, 0xFF475569);
        graphics.fill(x, y + boxH - 1, x + boxW, y + boxH, 0xFF475569);

        for (int i = 0; i < this.items.size(); i++) {
            int col = i % this.columns;
            int row = i / this.columns;
            int sx = x + PADDING + col * SLOT_SIZE;
            int sy = y + PADDING + row * SLOT_SIZE;
            graphics.fill(sx, sy, sx + 16, sy + 16, 0x88334155);
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                graphics.item(stack, sx, sy);
                graphics.itemDecorations(font, stack, sx, sy);
            }
        }
    }
}
