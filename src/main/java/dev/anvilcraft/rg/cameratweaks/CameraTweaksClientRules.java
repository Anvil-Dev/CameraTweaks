package dev.anvilcraft.rg.cameratweaks;

import dev.anvilcraft.rg.api.RGEnvironment;
import dev.anvilcraft.rg.api.Rule;
import dev.anvilcraft.rg.api.client.RGClientRules;

@RGClientRules(CameraTweaks.MODID)
public class CameraTweaksClientRules {
    // Camera & Aim
    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"})
    public static boolean freeCamera = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"}, min = "0.05", max = "5.0")
    public static double freeCameraSpeed = 0.6;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"})
    public static boolean freeCameraPlayerInputs = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"})
    public static boolean zoom = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"}, min = "5.0", max = "70.0")
    public static double zoomFov = 22.0;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"})
    public static boolean elytraCamera = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"aim"})
    public static boolean aimLock = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"aim"})
    public static boolean snapAim = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"aim"})
    public static boolean snapAimLock = false;

    @Rule(
        env = RGEnvironment.CLIENT,
        categories = {"aim"},
        onlyAllowed = true,
        allowed = {"45", "90", "15", "30"}
    )
    public static int snapAimStep = 45;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"})
    public static boolean f3Cursor = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"camera"})
    public static boolean spectatorTeleport = true;

    // Vision & Render Overrides
    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean gammaOverride = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"}, min = "1.0", max = "16.0")
    public static double gammaOverrideValue = 15.0;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean lavaVisibility = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean waterVisibility = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean darknessVisibility = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean renderInvisibleEntities = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean renderLimitEntities = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"}, min = "1", max = "256")
    public static int renderLimitEntitiesMax = 32;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean selectiveBlocksRendering = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"vision"})
    public static boolean selectiveBlocksWhitelistMode = true;

    // Previews
    @Rule(env = RGEnvironment.CLIENT, categories = {"preview"})
    public static boolean shulkerBoxDisplay = true;

    @Rule(env = RGEnvironment.CLIENT, categories = {"preview"})
    public static boolean bundleDisplay = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"preview"})
    public static boolean mapPreview = true;

    @Rule(env = RGEnvironment.CLIENT, categories = {"preview"})
    public static boolean inventoryPreview = false;

    @Rule(env = RGEnvironment.CLIENT, categories = {"preview"})
    public static boolean playerInventoryPeek = false;
}
