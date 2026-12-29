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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Vision &amp; render overrides: lava/water/darkness fog clearing,
 * entity render limiting, and cached selective block highlighting.
 * Fullbright gamma override is applied directly via {@code LightmapRenderStateExtractorMixin}.
 */
public final class VisionOverrideController {
    private static final String SELECTIVE_BLOCKS_PROFILE = "selective_blocks";
    private static final int SELECTIVE_SCAN_RADIUS = 16;
    private static final int SELECTIVE_SCAN_INTERVAL_TICKS = 10;
    private static final int MAX_SELECTIVE_BLOCKS = 2048;
    private static final VisionOverrideController INSTANCE = new VisionOverrideController();

    private int renderedLivingEntitiesThisFrame = 0;
    private final Set<String> selectiveBlockIds = new HashSet<>();
    private final List<BlockPos> cachedSelectiveBlocks = new ArrayList<>();
    private @Nullable BlockPos lastScanCenter;
    private @Nullable Identifier lastScanDimension;
    private boolean lastWhitelistMode = true;
    private int ticksSinceScan = SELECTIVE_SCAN_INTERVAL_TICKS;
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
        NeoForge.EVENT_BUS.addListener(this::onLoggingOut);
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
        this.invalidateSelectiveCache();
    }

    public void saveSelectiveBlockList() {
        RGClientProfileStore.saveStringList(CameraTweaks.MODID, SELECTIVE_BLOCKS_PROFILE, List.copyOf(this.selectiveBlockIds));
        this.invalidateSelectiveCache();
    }

    public Set<String> getSelectiveBlockIds() {
        return this.selectiveBlockIds;
    }

    public void invalidateSelectiveCache() {
        this.cachedSelectiveBlocks.clear();
        this.lastScanCenter = null;
        this.ticksSinceScan = SELECTIVE_SCAN_INTERVAL_TICKS;
    }

    private void onLoggingOut(@NotNull ClientPlayerNetworkEvent.LoggingOut event) {
        this.invalidateSelectiveCache();
        this.lastScanDimension = null;
    }

    private void onClientTick(@NotNull ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (!CameraTweaksClientRules.selectiveBlocksRendering || this.selectiveBlockIds.isEmpty()
            || mc.player == null || level == null) {
            if (!this.cachedSelectiveBlocks.isEmpty()) {
                this.invalidateSelectiveCache();
            }
            return;
        }

        this.ticksSinceScan++;
        BlockPos center = mc.player.blockPosition();
        Identifier dim = level.dimension().identifier();
        boolean whitelist = CameraTweaksClientRules.selectiveBlocksWhitelistMode;

        boolean movedFar = this.lastScanCenter == null || this.lastScanCenter.distSqr(center) > 4.0;
        boolean contextChanged = !dim.equals(this.lastScanDimension) || whitelist != this.lastWhitelistMode;

        if (movedFar || contextChanged || this.ticksSinceScan >= SELECTIVE_SCAN_INTERVAL_TICKS) {
            this.rescanSelectiveBlocks(level, center, dim, whitelist);
        }
    }

    private void rescanSelectiveBlocks(ClientLevel level, BlockPos center, Identifier dim, boolean whitelist) {
        this.cachedSelectiveBlocks.clear();
        this.lastScanCenter = center.immutable();
        this.lastScanDimension = dim;
        this.lastWhitelistMode = whitelist;
        this.ticksSinceScan = 0;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = -SELECTIVE_SCAN_RADIUS; y <= SELECTIVE_SCAN_RADIUS; y++) {
            for (int z = -SELECTIVE_SCAN_RADIUS; z <= SELECTIVE_SCAN_RADIUS; z++) {
                for (int x = -SELECTIVE_SCAN_RADIUS; x <= SELECTIVE_SCAN_RADIUS; x++) {
                    cursor.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    BlockState state = level.getBlockState(cursor);
                    if (state.isAir()) continue;
                    Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                    boolean listed = this.selectiveBlockIds.contains(id.toString());
                    if (whitelist == listed) {
                        this.cachedSelectiveBlocks.add(cursor.immutable());
                        if (this.cachedSelectiveBlocks.size() >= MAX_SELECTIVE_BLOCKS) {
                            return;
                        }
                    }
                }
            }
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
        } else if (CameraTweaksClientRules.darknessVisibility) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null
                && (mc.player.hasEffect(MobEffects.DARKNESS) || mc.player.hasEffect(MobEffects.BLINDNESS))) {
                event.setNearPlaneDistance(128.0F);
                event.setFarPlaneDistance(512.0F);
            }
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
        if (!CameraTweaksClientRules.selectiveBlocksRendering || this.cachedSelectiveBlocks.isEmpty()) {
            return;
        }
        for (BlockPos pos : this.cachedSelectiveBlocks) {
            ctx.drawBlockOutline(pos, 0xFF38BDF8, 1.5F);
        }
    }
}
