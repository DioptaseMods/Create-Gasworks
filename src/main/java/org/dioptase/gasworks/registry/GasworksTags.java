package org.dioptase.gasworks.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.dioptase.gasworks.Gasworks;

public class GasworksTags {
    public static final TagKey<Item> GAS_CANISTERS = TagKey.create(Registries.ITEM, Gasworks.asResource("gas_canisters"));
}
