package dev.anvilcraft.rg.cameratweaks.vision;

import dev.anvilcraft.rg.api.client.RGClientProfileStore;
import dev.anvilcraft.rg.api.client.render.RGWorldRenderHelper;
import dev.anvilcraft.rg.cameratweaks.CameraTweaks;
import dev.anvilcraft.rg.cameratweaks.CameraTweaksClientRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Vision &amp; render overrides: Fullbright gamma override (with clean restore),
 * lava/water/darkness fog clearing, entity render limiting, and selective block highlighting.
 */
public final class VisionOverrideController {
    private static final String SELECTIVE_BLOCKS_PROFILE = "selective_blocks";
    private static final VisionOverrideController INSTANCE = new VisionOverrideController();

    private @Nullable Double originalGamma;
    private int renderedLivingEntitiesThisFrame = 0;
    private final Set<String> selectiveBlockIds = new HashSet<>();
    private boolean initialized = false;

    private VisionOverrideController() {
    }

    public static VisionOverrideController getInstance() {
        return INSTANCE;
    }

    public void init() {
        if (this.initialized) return;
        this.initialized = true;
        loadSelectiveBlockList();
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onRenderFog);
        NeoForge.EVENT_BUS.addListener(this::onFramePre);
        NeoForge.EVENT_BUS.addListener(this::onRenderLivingPre);
        RGWorldRenderHelper.register(CameraTweaks.id("selective_blocks"), this::collectSelectiveBlocks);
    }

    public void loadSelectiveBlockList() {
        List<String> loaded = RGClientProfileStore.loadStringList(
            CameraTweaks.MODID,
            SELECTIVE_BLOCKS_PROFILE,
            List.of("minecraft:diamond_ore", "minecraft:deepslate_diamond_ore", "minecraft:ancient_debris", "minecraft:spawner")
        );
        this.selectiveBlockIds.clear();
        this.selectiveBlockIds.addAll(loaded);
    }

    public void saveSelectiveBlockList() {
        RGClientProfileStore.saveStringList(CameraTweaks.MODID, SELECTIVE_BLOCKS_PROFILE, List.copyOf(this.selectiveBlockIds));
    }

    public Set<String> getSelectiveBlockIds() {
        return this.selectiveBlockIds;
    }

    private void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;
        if (CameraTweaksClientRules.gammaOverride) {
            if (this.originalGamma == null) {
                this.originalGamma = mc.options.gamma().get();
            }
            double desired = CameraTweaksClientRules.gammaOverrideValue;
            if (Math.abs(mc.options.gamma().get() - desired) > 0.01) {
                // Clamp to option valid range if needed, or force via direct set
                mc.options.gamma().set(Math.min(desired, 1.0));
            }
        } else if (this.originalGamma != null) {
            mc.options.gamma().set(this.originalGamma);
            this.originalGamma = null;
        }
    }

    private void onRenderFog(@NotNull ViewportEvent.RenderFog event) {
        FogType type = event.getType();
        if (type == FogType.LAVA && CameraTweaksClientRules.lavaVisibility) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(192.0F);
        } else if (type == FogType.WATER && CameraTweaksClientRules.waterVisibility) {
            event.setNearPlaneDistance(-8.0F);
            event.setFarPlaneDistance(192.0F);
        } else if (type == FogType.ATMOSPHERIC && CameraTweaksClientRules.darknessVisibility) {
            event.setNearPlaneDistance(128.0F);
            event.setFarPlaneDistance(512.0F);
        }
    }

    private void onFramePre(@NotNull RenderFrameEvent.Pre event) {
        this.renderedLivingEntitiesThisFrame = 0;
    }

    private void onRenderLivingPre(@NotNull RenderLivingEvent.Pre<?, ?, ?> event) {
        if (CameraTweaksClientRules.renderInvisibleEntities && event.getRenderState().isInvisible) {
            event.getRenderState().isInvisible = false;
        }
        if (CameraTweaksClientRules.renderLimitEntities) {
            this.renderedLivingEntitiesThisFrame++;
            if (this.renderedLivingEntitiesThisFrame > CameraTweaksClientRules.renderLimitEntitiesMax) {
                event.setCanceled(true);
            }
        }
    }

    private void collectSelectiveBlocks(@NotNull RGWorldRenderHelper.RenderContext ctx) {
        if (!CameraTweaksClientRules.selectiveBlocksRendering || this.selectiveBlockIds.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = ctx.level();
        if (mc.player == null) return;
        BlockPos center = mc.player.blockPosition();
        int radius = 16;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        boolean whitelist = CameraTweaksClientRules.selectiveBlocksWhitelistMode;
        for (int y = -radius; y <= radius; y++) {
            for (int z = -radius; z <= radius; z++) {
                for (int x = -radius; x <= radius; x++) {
                    cursor.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    boolean listed = this.selectiveBlockIds.contains(id.toString());
                    if (whitelist == listed) {
                        ctx.drawBlockOutline(cursor.immutable(), 0xFF38BDF8, 1.5F);
                    }
                }
            }
        }
    }
}
