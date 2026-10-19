package org.dioptase.gasworks.content.logistics.gas.debug;

import cute.ame.celsius.Fluid.BlockEntity.IFluidVesselBlockEntity;
import cute.ame.celsius.Fluid.Data.FluidNodeStore;
import cute.ame.celsius.Fluid.Data.SpeciesTable;
import cute.ame.celsius.Fluid.Level.FluidLevelData;
import cute.ame.celsius.Fluid.Registry.FluidSpecies;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class HandPumpItem extends Item {
    public HandPumpItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (level instanceof ServerLevel serverLevel && player != null) {
            BlockEntity be = serverLevel.getBlockEntity(pos);
            if (be instanceof IFluidVesselBlockEntity vessel) {
                FluidLevelData data = FluidLevelData.get(serverLevel);
                FluidNodeStore store = data.store();
                int nodeId = store.resolve(vessel.getNodeHandle());
                if (nodeId != FluidNodeStore.INVALID) {
                    SpeciesTable table = FluidSpecies.active();
                    int oxygenIndex = table.indexOf("o2");
                    if (table.isValid(oxygenIndex)) {
                        float addedMoles = 10.0f;
                        float injectedTemp = 300.0f;

                        float existingMoles = store.moles(nodeId);
                        float currentTemp = store.temperature(nodeId);

                        float newTemp = existingMoles <= 0.0001f
                                ? injectedTemp
                                : (currentTemp * existingMoles + injectedTemp * addedMoles) / (existingMoles + addedMoles);

                        store.add(nodeId, oxygenIndex, addedMoles);
                        store.setTemperature(nodeId, newTemp);
                        data.touch(nodeId);

                        player.sendSystemMessage(Component.literal("Injected 10 mol O2 @ 300K into node!")
                                .withStyle(ChatFormatting.GREEN));
                        return InteractionResult.SUCCESS;
                    }
                }
            }

            player.sendSystemMessage(Component.literal("Not a node!")
                    .withStyle(ChatFormatting.RED));
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.FAIL;
    }
}
