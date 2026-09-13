package org.dioptase.gasworks.content.logistics.gas.debug;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.dioptase.gasworks.Gasworks;
import org.dioptase.gasworks.registry.GasworksGases;
import org.valkyrienskies.kelvin.api.DuctNetwork;
import org.valkyrienskies.kelvin.api.DuctNode;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.util.INodeBlockEntity;
import org.valkyrienskies.kelvin.util.KelvinExtensions;

public class BicyclePumpItem extends Item {
    public BicyclePumpItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!level.isClientSide() && player != null) {
            BlockEntity be = level.getBlockEntity(pos);
            DuctNodePos ductPos;
            if (be instanceof INodeBlockEntity nodeBE) {
                ductPos = nodeBE.getDuctNodePosition();
            } else {
                ductPos = KelvinExtensions.toDuctNodePos(pos, level.dimension().location());
            }

            var network = Gasworks.getKelvin(level);
            DuctNode node = network.getNodeAt(ductPos);
            DuctNetwork<?> kelvin = Gasworks.getKelvin(level);
            if (node != null) {
                kelvin.addGasAtTemperature(ductPos, GasworksGases.OXYGEN, 5.0, 300.0);
                player.sendSystemMessage(Component.literal("Node @ ")
                        .append(ductPos.toString()));
                player.sendSystemMessage(Component.literal("Pressure: ")
                        .append(String.format("%.2f kPa", network.getPressureAt(ductPos)/1000))
                        .withStyle(ChatFormatting.AQUA));
            } else {
                player.sendSystemMessage(Component.literal("Not a node!")
                        .withStyle(ChatFormatting.RED));
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.FAIL;
    }
}
