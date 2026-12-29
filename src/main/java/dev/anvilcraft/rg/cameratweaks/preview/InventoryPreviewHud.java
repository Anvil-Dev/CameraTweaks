package dev.anvilcraft.rg.cameratweaks.preview;

import dev.anvilcraft.rg.cameratweaks.CameraTweaks;
import dev.anvilcraft.rg.cameratweaks.CameraTweaksClientRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.gui.HudLayer;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * HUD layer rendering:
 * <ul>
 *     <li>{@code f3Cursor}: compact XYZ axis crosshair indicator</li>
 *     <li>{@code inventoryPreview}: live slot grid of looked-at container / container entity</li>
 *     <li>{@code playerInventoryPeek}: compact on-screen preview of the player's main inventory</li>
 * </ul>
 */
public final class InventoryPreviewHud implements HudLayer {
    public static final Identifier LAYER_ID = CameraTweaks.id("preview_hud");
    private static final InventoryPreviewHud INSTANCE = new InventoryPreviewHud();

    private InventoryPreviewHud() {
    }

    public static InventoryPreviewHud getInstance() {
        return INSTANCE;
    }

    @Override
    public void render(@NotNull GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (mc.gui != null && mc.gui.screen() != null) return;

        int cx = graphics.guiWidth() / 2;
        int cy = graphics.guiHeight() / 2;

        if (CameraTweaksClientRules.f3Cursor) {
            renderF3Cursor(graphics, cx, cy);
        }

        if (CameraTweaksClientRules.inventoryPreview) {
            renderLookedAtInventory(graphics, mc, cx, cy + 16);
        }

        if (CameraTweaksClientRules.playerInventoryPeek) {
            int peekY = Math.max(8, graphics.guiHeight() - 144);
            renderPlayerInventoryPeek(graphics, mc, cx, peekY);
        }
    }

    private static void renderF3Cursor(GuiGraphicsExtractor graphics, int cx, int cy) {
        // X (red), Y (green), Z (blue) compact crosshair axis indicator
        graphics.fill(cx + 2, cy, cx + 12, cy + 1, 0xFFFF4444);
        graphics.fill(cx, cy - 12, cx + 1, cy - 2, 0xFF44FF44);
        graphics.fill(cx - 10, cy + 2, cx - 2, cy + 3, 0xFF4488FF);
    }

    private static void renderLookedAtInventory(GuiGraphicsExtractor graphics, Minecraft mc, int centerX, int topY) {
        HitResult hit = mc.hitResult;
        Container container = null;
        Component title = null;

        if (hit instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK && mc.level != null) {
            BlockEntity be = mc.level.getBlockEntity(bhr.getBlockPos());
            if (be instanceof Container c) {
                container = c;
                title = mc.level.getBlockState(bhr.getBlockPos()).getBlock().getName();
            }
        } else if (hit instanceof EntityHitResult ehr) {
            Entity entity = ehr.getEntity();
            if (entity instanceof Container c) {
                container = c;
                title = entity.getDisplayName();
            }
        }

        if (container == null) return;
        int size = Math.min(container.getContainerSize(), 54);
        List<ItemStack> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            items.add(container.getItem(i));
        }
        drawSlotGrid(graphics, mc.font, title, items, 9, centerX, topY);
    }

    private static void renderPlayerInventoryPeek(GuiGraphicsExtractor graphics, Minecraft mc, int centerX, int topY) {
        if (mc.player == null) return;
        Inventory inv = mc.player.getInventory();
        List<ItemStack> items = new ArrayList<>(27);
        for (int i = 9; i < 36; i++) {
            items.add(inv.getItem(i));
        }
        drawSlotGrid(graphics, mc.font, Component.literal("Inventory"), items, 9, centerX, topY);
    }

    private static void drawSlotGrid(
        GuiGraphicsExtractor graphics,
        Font font,
        Component title,
        List<ItemStack> items,
        int cols,
        int centerX,
        int topY
    ) {
        if (items.isEmpty()) return;
        int rows = (items.size() + cols - 1) / cols;
        int slotSize = 18;
        int pad = 4;
        int headerH = title != null ? 12 : 0;
        int boxW = cols * slotSize + pad * 2;
        int boxH = rows * slotSize + pad * 2 + headerH;
        int x = centerX - boxW / 2;
        int y = topY;

        graphics.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, 0xCC475569);
        graphics.fill(x, y, x + boxW, y + boxH, 0xCC10151E);
        if (title != null) {
            graphics.text(font, title, x + pad, y + 3, 0xFFF1F5F9, true);
        }
        int gridY = y + pad + headerH;
        for (int i = 0; i < items.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int sx = x + pad + col * slotSize;
            int sy = gridY + row * slotSize;
            graphics.fill(sx, sy, sx + 16, sy + 16, 0x66334155);
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                graphics.item(stack, sx, sy);
                graphics.itemDecorations(font, stack, sx, sy);
            }
        }
    }
}
