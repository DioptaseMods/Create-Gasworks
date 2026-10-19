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
import org.dioptase.gasworks.content.logistics.gas.tank.GasTankBlockEntity;

public class NodeInspectorItem extends Item {
    public NodeInspectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (level instanceof ServerLevel serverLevel && player != null) {
            BlockEntity be = serverLevel.getBlockEntity(pos);

            if (be instanceof GasTankBlockEntity tankBE) {
                if (!tankBE.isController()) {
                    GasTankBlockEntity ctrl = tankBE.getControllerBE();
                    if (ctrl != null) {
                        player.sendSystemMessage(Component.literal(String.format("Gas Tank Part @ %s (Controller @ %s, Size: %dx%dx%d)",
                                pos.toShortString(), ctrl.getBlockPos().toShortString(), ctrl.getWidth(), ctrl.getWidth(), ctrl.getHeight()))
                                .withStyle(ChatFormatting.GOLD));
                        be = ctrl;
                        pos = ctrl.getBlockPos();
                    } else {
                        player.sendSystemMessage(Component.literal("Gas Tank Part @ " + pos.toShortString() + " (Controller: disconnected)")
                                .withStyle(ChatFormatting.GOLD));
                    }
                } else if (tankBE.getWidth() > 1 || tankBE.getHeight() > 1) {
                    player.sendSystemMessage(Component.literal(String.format("Gas Tank Controller @ %s (Size: %dx%dx%d)",
                            pos.toShortString(), tankBE.getWidth(), tankBE.getWidth(), tankBE.getHeight()))
                            .withStyle(ChatFormatting.GOLD));
                } else {
                    player.sendSystemMessage(Component.literal("Gas Tank @ " + pos.toShortString())
                            .withStyle(ChatFormatting.GOLD));
                }
            } else if (be instanceof IFluidVesselBlockEntity) {
                player.sendSystemMessage(Component.literal("Node @ " + pos.toShortString()));
            }

            if (be instanceof IFluidVesselBlockEntity vessel) {
                FluidLevelData data = FluidLevelData.get(serverLevel);
                int nodeId = data.store().resolve(vessel.getNodeHandle());
                if (nodeId != FluidNodeStore.INVALID) {
                    float tempK = data.store().temperature(nodeId);
                    double pressureAtm = data.store().pressure(nodeId);
                    double pressureKPa = pressureAtm * 101.325;
                    float volumeL = data.store().volume(nodeId);
                    float moles = data.store().moles(nodeId);

                    player.sendSystemMessage(Component.literal(String.format("Temperature: %.1f K (%.1f °C)", tempK, tempK - 273.15f))
                            .withStyle(ChatFormatting.RED));
                    player.sendSystemMessage(Component.literal(String.format("Pressure: %.2f kPa (%.4f atm)", pressureKPa, pressureAtm))
                            .withStyle(ChatFormatting.AQUA));
                    player.sendSystemMessage(Component.literal(String.format("Volume: %.1f L (%.2f m³)", volumeL, volumeL / 1000.0f))
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                    player.sendSystemMessage(Component.literal(String.format("Moles: %.3f mol", moles))
                            .withStyle(ChatFormatting.YELLOW));

                    SpeciesTable table = FluidSpecies.active();
                    for (int s = 0; s < table.size(); s++) {
                        float amount = data.store().amount(nodeId, s);
                        if (amount > 0.0001f) {
                            player.sendSystemMessage(Component.literal(String.format("  - %s: %.3f mol (%.1f%%)",
                                    table.key(s), amount, data.store().fraction(nodeId, s) * 100.0f))
                                    .withStyle(ChatFormatting.GRAY));
                        }
                    }
                    return InteractionResult.SUCCESS;
                }
            }

            player.sendSystemMessage(Component.literal("Not a node!")
                    .withStyle(ChatFormatting.RED));
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.SUCCESS;
    }
}
