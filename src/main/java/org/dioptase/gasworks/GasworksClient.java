package org.dioptase.gasworks;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.dioptase.gasworks.content.logistics.gas.canister.GasCanisterBlockEntity;
import org.dioptase.gasworks.registry.GasworksBlocks;
import org.dioptase.gasworks.registry.GasworksPartialModels;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Gasworks.MOD_ID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = Gasworks.MOD_ID, value = Dist.CLIENT)
public class GasworksClient {
    public GasworksClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        GasworksPartialModels.init();
    }

    @SubscribeEvent
    public static void registerItemColorHandlers(RegisterColorHandlersEvent.Item event) {
        event.getItemColors().register((stack, tintIndex) -> {
            if (stack.getComponents().get(DataComponents.DYED_COLOR) != null && tintIndex == 1) {
                return FastColor.ARGB32.opaque(stack.getComponents().get(DataComponents.DYED_COLOR).rgb());
            }
            return GasCanisterBlockEntity.DEFAULT_COLOR;
        },  GasworksBlocks.GAS_CANISTER.get());
    }

    @SubscribeEvent
    public static void registerBlockColorHandlers(RegisterColorHandlersEvent.Block event) {
        event.getBlockColors().register((state, level, pos, tintIndex) -> tintIndex == 1 ? FastColor.ARGB32.opaque(GasCanisterBlockEntity.getColor(level, pos)) : GasCanisterBlockEntity.DEFAULT_COLOR, GasworksBlocks.GAS_CANISTER.get());
    }
}
