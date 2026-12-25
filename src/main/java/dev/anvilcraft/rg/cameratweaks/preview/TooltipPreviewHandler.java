package dev.anvilcraft.rg.cameratweaks.preview;

import com.mojang.datafixers.util.Either;
import dev.anvilcraft.rg.cameratweaks.CameraTweaksClientRules;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Attaches visual Shulker Box, Bundle, and Filled Map preview components to tooltips.
 */
public final class TooltipPreviewHandler {
    private TooltipPreviewHandler() {
    }

    public static void onRegisterTooltipFactories(@NotNull RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(ContainerTooltipComponent.class, ClientContainerTooltipComponent::new);
        event.register(MapTooltipComponent.class, ClientMapTooltipComponent::new);
    }

    public static void onGatherTooltipComponents(@NotNull RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;

        if (CameraTweaksClientRules.shulkerBoxDisplay) {
            ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
            if (contents != null) {
                List<ItemStack> items = new ArrayList<>();
                contents.nonEmptyItems().forEach(t -> items.add(t.create()));
                if (!items.isEmpty()) {
                    event.getTooltipElements().add(Either.right(new ContainerTooltipComponent(items, 9)));
                }
            }
        }

        if (CameraTweaksClientRules.bundleDisplay) {
            BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
            if (bundle != null && !bundle.isEmpty()) {
                List<ItemStack> items = new ArrayList<>();
                bundle.items().forEach(t -> items.add(t.create()));
                event.getTooltipElements().add(Either.right(new ContainerTooltipComponent(items, Math.min(9, Math.max(4, items.size())))));
            }
        }

        if (CameraTweaksClientRules.mapPreview && stack.is(Items.FILLED_MAP)) {
            MapId mapId = stack.get(DataComponents.MAP_ID);
            if (mapId != null) {
                event.getTooltipElements().add(Either.right(new MapTooltipComponent(mapId)));
            }
        }
    }
}
