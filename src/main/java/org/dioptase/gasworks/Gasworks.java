package org.dioptase.gasworks;

import com.mojang.logging.LogUtils;
import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.apache.commons.lang3.NotImplementedException;
import org.dioptase.gasworks.registry.*;
import org.slf4j.Logger;
import org.valkyrienskies.kelvin.KelvinMod;
import org.valkyrienskies.kelvin.api.DuctNetwork;
import org.valkyrienskies.kelvin.impl.DuctNetworkServer;

@Mod(Gasworks.MOD_ID)
public class Gasworks {
    public static final String MOD_ID = "create_gasworks";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final GasworksRegistrate REGISTRATE = GasworksRegistrate.create(MOD_ID);

    public Gasworks(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(GasworksCreativeModeTabs::addCreative);

        GasworksBlocks.init();
        GasworksBlockEntityTypes.init();
        GasworksItems.init();
        GasworksGases.init();
        GasworksSpriteShifts.init();
        GasworksCreativeModeTabs.register(modEventBus);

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

    public static DuctNetwork<?> getKelvin(Level level) {
        if (level instanceof PonderLevel) {
            throw new NotImplementedException();
        }

        return KelvinMod.getKelvin();
    }
}
