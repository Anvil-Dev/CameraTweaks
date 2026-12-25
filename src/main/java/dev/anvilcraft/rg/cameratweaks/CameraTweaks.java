package dev.anvilcraft.rg.cameratweaks;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@Mod(CameraTweaks.MODID)
public class CameraTweaks {
    public static final String MODID = "camera_tweaks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CameraTweaks() {
    }

    public static @NotNull Identifier id(@NotNull String path) {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }
}
