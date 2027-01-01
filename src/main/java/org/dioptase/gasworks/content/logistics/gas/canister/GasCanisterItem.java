package org.dioptase.gasworks.content.logistics.gas.canister;

import cute.ame.celsius.Fluid.Data.SimpleGasContent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class GasCanisterItem extends BlockItem {
    public GasCanisterItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        //Gas Data Components will be checked here
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }
}
