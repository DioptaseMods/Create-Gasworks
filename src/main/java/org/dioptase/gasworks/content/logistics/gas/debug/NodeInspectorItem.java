package org.dioptase.gasworks.content.logistics.gas.debug;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.dioptase.gasworks.Gasworks;
import org.valkyrienskies.kelvin.api.DuctNode;
import org.valkyrienskies.kelvin.api.DuctNodePos;
import org.valkyrienskies.kelvin.util.KelvinExtensions;

public class NodeInspectorItem extends Item {
    public NodeInspectorItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();

        if (!level.isClientSide() && player != null) {
            DuctNodePos ductPos = KelvinExtensions.toDuctNodePos(pos);
            var network = Gasworks.getKelvin(level);
            DuctNode node = network.getNodeAt(ductPos);
            if (node != null) {
                player.sendSystemMessage(Component.literal("Node @ ")
                        .append(ductPos.toString()));
                player.sendSystemMessage(Component.literal("Temperature: ")
                        .append(String.valueOf(network.getTemperatureAt(ductPos)))
                        .append(" K")
                        .withStyle(ChatFormatting.RED));
                player.sendSystemMessage(Component.literal("Pressure: ")
                        .append(String.valueOf(network.getPressureAt(ductPos)))
                        .append(" Pa")
                        .withStyle(ChatFormatting.AQUA));
                player.sendSystemMessage(Component.literal("Volume: ")
                        .append(String.valueOf(node.getVolume()))
                        .append(" m³")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            } else {
                player.sendSystemMessage(Component.literal("Not a node!")
                        .withStyle(ChatFormatting.RED));
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.FAIL;
    }
}
