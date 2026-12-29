package dev.anvilcraft.rg.cameratweaks;

import com.mojang.blaze3d.platform.InputConstants;
import dev.anvilcraft.rg.api.RGRule;
import dev.anvilcraft.rg.api.client.gui.RGConfigScreen;
import dev.anvilcraft.rg.api.client.hud.RGClientNotifier;
import dev.anvilcraft.rg.api.client.keybind.ChordKeybind;
import dev.anvilcraft.rg.api.client.keybind.KeyContext;
import dev.anvilcraft.rg.api.client.keybind.RGKeybindManager;
import dev.anvilcraft.rg.api.client.keybind.TriggerMode;
import dev.anvilcraft.rg.cameratweaks.camera.FreeCameraController;
import dev.anvilcraft.rg.cameratweaks.camera.ZoomAndAimController;
import dev.anvilcraft.rg.cameratweaks.preview.InventoryPreviewHud;
import dev.anvilcraft.rg.cameratweaks.preview.TooltipPreviewHandler;
import dev.anvilcraft.rg.cameratweaks.vision.VisionOverrideController;
import dev.anvilcraft.rg.client.RollingGateClient;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.NotNull;

@Mod(value = CameraTweaks.MODID, dist = Dist.CLIENT)
public class CameraTweaksClient {
    public CameraTweaksClient(@NotNull IEventBus modEventBus, @NotNull ModContainer modContainer) {
        RGConfigScreen.registerForMod(modContainer, CameraTweaks.MODID);

        FreeCameraController.getInstance().init();
        ZoomAndAimController.getInstance().init();
        VisionOverrideController.getInstance().init();
        registerKeybinds();

        modEventBus.addListener(TooltipPreviewHandler::onRegisterTooltipFactories);
        modEventBus.addListener(this::onRegisterHudLayers);
        NeoForge.EVENT_BUS.addListener(TooltipPreviewHandler::onGatherTooltipComponents);
    }

    private void onRegisterHudLayers(@NotNull RegisterHudLayersEvent event) {
        event.registerAboveAll(InventoryPreviewHud.LAYER_ID, InventoryPreviewHud.getInstance());
    }

    @SuppressWarnings("unchecked")
    private static void toggleBooleanRule(@NotNull String ruleKey, @NotNull String fallbackLabel) {
        RGRule<?> rule = RollingGateClient.CLIENT_RULE_MANAGER.getRule(ruleKey);
        if (rule != null && rule.type() == Boolean.class) {
            boolean next = !Boolean.TRUE.equals(rule.getValue());
            RollingGateClient.CLIENT_RULE_MANAGER.setRuleValue((RGRule<Boolean>) rule, next);
            RGClientNotifier.notifyRule(rule, next);
            return;
        }
        RGClientNotifier.notifyToggle(fallbackLabel, false);
    }

    private static void registerKeybinds() {
        RGKeybindManager mgr = RGKeybindManager.getInstance();

        // Hold C to zoom (allowExtraKeys so walking/sneaking/sprinting while zooming works)
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":zoom")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.zoom", "Zoom (Hold)"))
            .defaultKeys(InputConstants.KEY_C)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.BOTH)
            .allowExtraKeys(true)
            .callback(kb -> {
                ZoomAndAimController.getInstance().setZoomHeld(kb.isActive());
                return true;
            })
            .build());

        // V to toggle Freecam
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":freecam")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.freecam", "Toggle Freecam"))
            .defaultKeys(InputConstants.KEY_V)
            .context(KeyContext.INGAME)
            .triggerMode(TriggerMode.PRESS)
            .onTrigger(() -> FreeCameraController.getInstance().toggle())
            .build());

        // X + C to open CameraTweaks Config
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":open_config")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.open_config", "Open CameraTweaks Config"))
            .defaultKeys(InputConstants.KEY_X, InputConstants.KEY_C)
            .context(KeyContext.INGAME)
            .ordered(true)
            .onTrigger(() -> Minecraft.getInstance().gui.setScreen(RGConfigScreen.openNamespace(null, CameraTweaks.MODID)))
            .build());

        // X + G to toggle Fullbright Gamma Override
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":toggle_gamma")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.toggle_gamma", "Toggle Gamma Override"))
            .defaultKeys(InputConstants.KEY_X, InputConstants.KEY_G)
            .context(KeyContext.INGAME)
            .ordered(true)
            .onTrigger(() -> toggleBooleanRule("gamma_override", "Gamma Override"))
            .build());

        // X + P to toggle Inventory Preview
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":toggle_inventory_preview")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.toggle_inventory_preview", "Toggle Inventory Preview"))
            .defaultKeys(InputConstants.KEY_X, InputConstants.KEY_P)
            .context(KeyContext.INGAME)
            .ordered(true)
            .onTrigger(() -> toggleBooleanRule("inventory_preview", "Inventory Preview"))
            .build());

        // X + I to toggle Player Inventory Peek
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":toggle_player_inv_peek")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.toggle_player_inv_peek", "Toggle Player Inventory Peek"))
            .defaultKeys(InputConstants.KEY_X, InputConstants.KEY_I)
            .context(KeyContext.INGAME)
            .ordered(true)
            .onTrigger(() -> toggleBooleanRule("player_inventory_peek", "Player Inventory Peek"))
            .build());

        // X + Z for Spectator Teleport
        mgr.register(ChordKeybind.builder(CameraTweaks.MODID + ":spectator_tp")
            .namespace(CameraTweaks.MODID)
            .displayName(Component.translatableWithFallback("camera_tweaks.keybind.spectator_tp", "Spectator Teleport"))
            .defaultKeys(InputConstants.KEY_X, InputConstants.KEY_Z)
            .context(KeyContext.INGAME)
            .ordered(true)
            .onTrigger(() -> ZoomAndAimController.getInstance().spectatorTeleportToCrosshair())
            .build());
    }
}
