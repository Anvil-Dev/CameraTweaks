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

        int screenH = graphics.guiHeight();
        boolean showPeek = CameraTweaksClientRules.playerInventoryPeek;
        boolean drewContainer = false;

        if (CameraTweaksClientRules.inventoryPreview) {
            ContainerTarget target = resolveLookedAtContainer(mc);
            if (target != null) {
                int containerH = computeGridHeight(target.items().size(), 9, target.title() != null);
                int topY;
                if (showPeek) {
                    // Place container preview cleanly above the crosshair so it never overlaps playerInventoryPeek
                    topY = Math.max(4, cy - 10 - containerH);
                } else {
                    topY = Math.min(Math.max(4, screenH - 42 - containerH), cy + 16);
                }
                drawSlotGrid(graphics, mc.font, target.title(), target.items(), 9, cx, topY);
                drewContainer = true;
            }
        }

        if (showPeek && mc.player != null) {
            Inventory inv = mc.player.getInventory();
            List<ItemStack> items = new ArrayList<>(27);
            for (int i = 9; i < 36; i++) {
                items.add(inv.getItem(i));
            }
            Component title = Component.translatableWithFallback("camera_tweaks.hud.player_inventory", "Inventory");
            int peekH = computeGridHeight(items.size(), 9, true);
            int peekY = drewContainer
                ? Math.min(screenH - 26 - peekH, cy + 10)
                : Math.max(8, screenH - 42 - peekH);
            drawSlotGrid(graphics, mc.font, title, items, 9, cx, peekY);
        }
    }

    private record ContainerTarget(Component title, List<ItemStack> items) {
    }

    private static void renderF3Cursor(GuiGraphicsExtractor graphics, int cx, int cy) {
        // X (red), Y (green), Z (blue) compact crosshair axis indicator
        graphics.fill(cx + 2, cy, cx + 12, cy + 1, 0xFFFF4444);
        graphics.fill(cx, cy - 12, cx + 1, cy - 2, 0xFF44FF44);
        graphics.fill(cx - 10, cy + 2, cx - 2, cy + 3, 0xFF4488FF);
    }

    private static ContainerTarget resolveLookedAtContainer(Minecraft mc) {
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

        if (container == null) return null;
        int size = Math.min(container.getContainerSize(), 54);
        List<ItemStack> items = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            items.add(container.getItem(i));
        }
        return new ContainerTarget(title, items);
    }

    private static int computeGridHeight(int itemCount, int cols, boolean hasTitle) {
        int rows = Math.max(1, (itemCount + cols - 1) / cols);
        return rows * 18 + 8 + (hasTitle ? 12 : 0);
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

        graphics.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, 0xF5475569);
        graphics.fill(x, y, x + boxW, y + boxH, 0xF20F172A);
        if (title != null) {
            graphics.text(font, title, x + pad, y + 3, 0xFFF1F5F9, true);
        }
        int gridY = y + pad + headerH;
        for (int i = 0; i < items.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int sx = x + pad + col * slotSize;
            int sy = gridY + row * slotSize;
            graphics.fill(sx, sy, sx + 16, sy + 16, 0xBB263244);
            ItemStack stack = items.get(i);
            if (!stack.isEmpty()) {
                graphics.item(stack, sx, sy);
                graphics.itemDecorations(font, stack, sx, sy);
            }
        }
    }
}
