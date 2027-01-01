package org.dioptase.gasworks.content.logistics.gas.canister;

import com.simibubi.create.foundation.block.IBE;
import cute.ame.celsius.Fluid.Data.SimpleGasContent;
import cute.ame.celsius.Fluid.Registry.FluidComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GasCanisterItem extends BlockItem {
    public GasCanisterItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        if (stack.get(FluidComponents.GAS_CONTENT.get()) == null) {
            return super.getMaxStackSize(stack);
        }
        return 1;
    }

    //TODO: Remove literal components for translatable ones.
    @Override
    public Component getName(ItemStack stack) {
        String name = super.getName(stack).getString();
        if (!stack.has(FluidComponents.GAS_CONTENT.get())) {
            return Component.literal("Empty " + name);
        }
        return Component.literal(name);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        MinecraftServer minecraftserver = level.getServer();
        if (minecraftserver == null)
            return false;
        CustomData blockEntityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (blockEntityData != null) {
            CompoundTag nbt = blockEntityData.copyTag();
            nbt.remove("node");
            nbt.remove("burst");
            BlockEntity.addEntityType(nbt, ((IBE<?>) this.getBlock()).getBlockEntityType());
            stack.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(nbt));
        }
        return super.updateCustomBlockEntityTag(pos, level, player, stack, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (!stack.getComponents().has(DataComponents.DYED_COLOR)) {
            tooltipComponents.add(Component.translatable("tooltip.gasworks.dyeable").withStyle(ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC));
        }
        if (stack.has(FluidComponents.GAS_CONTENT.get())) {
            SimpleGasContent gas = stack.get(FluidComponents.GAS_CONTENT.get());
            if (gas == null) {
                super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                return;
            }

            if (gas.isEmpty()) {
                super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                return;
            }

            float tempK = gas.temperatureK();
            double pressure = gas.pressure(1000.0f);
            float totalMoles = gas.totalMoles();

            tooltipComponents.add(Component.literal(String.format("Total Moles: %.1f moles", totalMoles)).withStyle(ChatFormatting.GRAY));
            tooltipComponents.add(Component.literal(String.format("Pressure: %.1f atm", pressure)).withStyle(ChatFormatting.GRAY));
            tooltipComponents.add(Component.literal(String.format("Temperature: %.1f K", tempK)).withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
