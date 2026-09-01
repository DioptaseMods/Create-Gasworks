package org.dioptase.gasworks;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.dioptase.gasworks.registry.GasworksBlockEntityTypes;
import org.dioptase.gasworks.registry.GasworksBlocks;
import org.dioptase.gasworks.registry.GasworksItems;
import org.dioptase.gasworks.registry.GasworksSpriteShifts;
import org.slf4j.Logger;

@Mod(Gasworks.MOD_ID)
public class Gasworks {
    public static final String MOD_ID = "create_gasworks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final GasworksRegistrate REGISTRATE = GasworksRegistrate.create(MOD_ID);

    public Gasworks(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);

        modEventBus.addListener(this::commonSetup);

        GasworksBlocks.init();
        GasworksBlockEntityTypes.init();
        GasworksItems.init();
        GasworksSpriteShifts.init();

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.\n        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, GasworksConfig.SPEC);
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}
