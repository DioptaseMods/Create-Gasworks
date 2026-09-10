package org.dioptase.gasworks.registry;

import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.dioptase.gasworks.Gasworks;

import static org.dioptase.gasworks.Gasworks.REGISTRATE;

public class GasworksCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, Gasworks.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> GASWORKS_TAB = CREATIVE_MODE_TAB.register("gasworks_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> GasworksBlocks.INDUSTRIAL_IRON_DUCT.asItem().getDefaultInstance())
                    .title(Component.translatable("creativetab.gasworks.gasworks_tab"))
                    .build());

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == GASWORKS_TAB.get()) {
            for (RegistryEntry<Item, ?> item : REGISTRATE.getAll(Registries.ITEM)) {
                event.accept(item.get(), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY);
            }
        }
    }

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }

}
